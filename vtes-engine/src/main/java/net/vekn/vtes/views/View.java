package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.BurnPermanentEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.*;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.utils.UuidCsv;

import java.util.*;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * Base abstract view representing a typed domain projection over an underlying
 * {@link Entity}.
 * Provides property conversions, attached view tracking, and an attribute
 * modifier evaluation pipeline.
 */
public abstract class View implements AttributeProvider, IdProvider, GameProvider, LoggerProvider {
    private static final Logger LOG = Logger.getLogger(View.class.getName());
    private static final String DEFAULT_USAGE_KEY = "*";

    private final Game game;
    private final UUID entityId;
    private final List<View> attachedViews = new ArrayList<>();
    private final AttributeEffectPipeline attributeEffectPipeline;
    private final GameActionAssigner gameActionAssigner;

    /**
     * Constructs a view for the given game and entity identifier, asserting that
     * the entity type matches.
     *
     * @param game     the game instance, must not be null
     * @param entityId the UUID of the entity, must not be null
     * @throws EngineInvalidArgumentException if {@code game} or {@code entityId} is
     *                                        null,
     *                                        or if the underlying entity type does
     *                                        not match
     *                                        this view
     */
    @SuppressWarnings("this-escape")
    protected View(Game game, UUID entityId) {
        this.game = game;
        this.entityId = entityId;
        this.attributeEffectPipeline = new AttributeEffectPipeline(this);
        this.gameActionAssigner = new GameActionAssigner(this);

        TraceContext context = TraceContext.of(this, "constructor")
                .requireNonNull(game, "game")
                .requireNonNull(entityId, "entityId");
        context.require(this::typeAssert, "Incorrect type");
        gameActionAssigner.assignSelf();
    }

    /**
     * Returns the UUID of the underlying entity.
     *
     * @return the entity ID
     */
    @Override
    public UUID id() {
        return entityId;
    }

    /**
     * Returns the logger associated with this view.
     *
     * @return the logger
     */
    @Override
    public Logger logger() {
        return LOG;
    }

    /**
     * Returns the {@link EntityType} of the underlying entity.
     *
     * @return the entity type
     */
    public EntityType type() {
        return getEntity().type();
    }

    void markDirty() {
        game.markDirty(entityId);
    }

    /**
     * Returns the game instance associated with this view.
     *
     * @return the game
     */
    @Override
    public Game game() {
        return game;
    }

    /**
     * Sets a string attribute on the underlying entity, marking the entity dirty if
     * changed.
     *
     * @param attribute the attribute name, must not be null
     * @param value     the string value to set, or {@code null} to remove
     * @throws EngineInvalidArgumentException if {@code attribute} is null
     */
    public void set(String attribute, String value) {
        TraceContext.of(this, "set")
                .argument("attribute", attribute)
                .requireNonNull(attribute, "attribute is null");
        String current = get(attribute);
        if (this instanceof PlayerView pv && Attributes.POOL.equals(attribute)
                && current != null && value != null) {
            try {
                if (Integer.parseInt(value) > Integer.parseInt(current)
                        && net.vekn.vtes.cards.library.event.EventCardHelpers
                                .isPoolGainBlockedByTheRising(game, pv)) {
                    return;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric pool value falls through
            }
        }
        if (Attributes.LIFE.equals(attribute) && current != null && value != null
                && isInPlay() && !isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), this)
                && booleanValue(Attributes.CANNOT_GAIN_LIFE, false).value()) {
            try {
                if (Integer.parseInt(value) > Integer.parseInt(current)) {
                    return;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric life value falls through
            }
        }
        if (Attributes.BLOOD.equals(attribute) && current != null && value != null
                && isInPlay() && !isAnyContested()
                && (attachedViews.stream().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                && "101518".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                || booleanValue(Attributes.CANNOT_GAIN_BLOOD, false).value())) {
            try {
                if (Integer.parseInt(value) > Integer.parseInt(current)) {
                    return;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric blood value falls through
            }
        }
        if (!Objects.equals(current, value)) {
            if (!Attributes.INDEX.equals(attribute)) {
                game.recordDirtyOrigin(this);
            }
            getEntity().set(attribute, value);
            markDirty();
            onAttributeChanged(attribute, value);
            if (this instanceof PlayerView pv && Attributes.POOL.equals(attribute)
                    && current != null && value != null) {
                try {
                    int oldPool = Integer.parseInt(current);
                    int newPool = Integer.parseInt(value);
                    if (newPool < oldPool) {
                        net.vekn.vtes.effects.standard.StandardGameActions.applyPreyPoolLossArchetypes(game, pv);
                    }
                } catch (NumberFormatException ignored) {
                    // Non-numeric pool values are ignored.
                }
            }
            if (Attributes.BLOOD.equals(attribute) && current != null && value != null && isInPlay()) {
                try {
                    int oldBlood = Integer.parseInt(current);
                    int newBlood = Integer.parseInt(value);
                    if (newBlood > oldBlood) {
                        set(Attributes.LAST_BLOOD_GAINED, newBlood - oldBlood);
                    } else if (newBlood < oldBlood) {
                        // The Return to Innocence (101620): burn if attached vampire loses any blood.
                        attachedViews.stream()
                                .filter(att -> att.isInPlay()
                                        && !att.isAnyContested()
                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                                        && "101620".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                .toList()
                                .forEach(rti -> net.vekn.vtes.effects.standard.StandardGameActions
                                        .burnPermanentToAshHeap(game, rti));
                    }
                } catch (NumberFormatException ignored) {
                    // Non-numeric blood values are ignored.
                }
            }
        }
    }

    /**
     * Sets an integer attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the integer value
     */
    public void set(String attribute, int value) {
        set(attribute, String.valueOf(value));
    }

    /**
     * Sets a boolean attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the boolean value
     */
    public void set(String attribute, boolean value) {
        if (Attributes.LOCKED.equals(attribute) && !value && game() != null
                && net.vekn.vtes.cards.CardRequirements.isMinion().test(game(), this)
                && game().view().currentAction()
                .map(a -> a.optionalBoolean(Attributes.MINIONS_CANNOT_UNLOCK, false))
                .orElse(false)) {
            return;
        }
        boolean wasLocked = Attributes.LOCKED.equals(attribute) && !value
                && optionalBoolean(Attributes.LOCKED, false);
        set(attribute, String.valueOf(value));
        // Vampiric Disease (102088) [ANK 20170227] [ANK 20180702] [ANK 20221210-2]:
        // Whenever a locked vampire with a disease counter unlocks, burn 1 blood or burn the disease counter.
        if (wasLocked && game() != null && isInPlay()
                && optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0
                && net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), this)) {
            if (optionalInteger(Attributes.BLOOD, 0) >= 1) {
                net.vekn.vtes.effects.standard.StandardGameActions.payBlood(this, 1);
            } else {
                set(Attributes.DISEASE_COUNTERS, (String) null);
            }
        }
        // Anima Gathering (100068) [LSJ 20060808-2]: burn this card if the attached minion unlocks while in play.
        if (wasLocked && game() != null && isInPlay()) {
            attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && "100068".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(att -> net.vekn.vtes.effects.standard.StandardGameActions
                            .burnPermanentToAshHeap(game(), att));
        }
    }

    /**
     * Sets a UUID attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the UUID value, or {@code null} to remove
     */
    public void set(String attribute, UUID value) {
        set(attribute, value != null ? value.toString() : null);
    }

    /**
     * Sets an enum attribute on the underlying entity by storing its name.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param value     the enum value, or {@code null} to remove
     */
    public <E extends Enum<E>> void set(String attribute, E value) {
        set(attribute, value != null ? value.name() : null);
    }

    /**
     * Casts this view to the specified target view class.
     *
     * @param <U>       the target view type
     * @param javaClass the class of the target view, must not be null
     * @return this view cast to {@code U}
     * @throws EngineInvalidArgumentException if {@code javaClass} is null or if
     *                                        this view
     *                                        cannot be cast to the specified class
     */
    public <U extends View> U as(Class<U> javaClass) {
        if (javaClass != null && javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        TraceContext context = TraceContext.of(this, "as")
                .argument("targetClass", javaClass != null ? javaClass.getName() : null)
                .requireNonNull(javaClass, "Target class is null");
        throw context.invalidArgument("Cannot cast to ${targetClass}")
                .build();
    }

    /**
     * Returns the mandatory {@link Region} where this entity currently resides.
     *
     * @return the region
     * @throws EngineNoSuchElementException   if the region attribute is missing
     * @throws EngineInvalidArgumentException if the region attribute is invalid
     */
    public Region region() {
        return mandatoryEnum(Attributes.REGION, Region.class);
    }

    /**
     * Moves this entity to the specified game region.
     *
     * @param region the target region, must not be null
     * @throws EngineInvalidArgumentException if {@code region} is null
     */
    public void moveTo(Region region) {
        TraceContext context = TraceContext.of(this, "moveTo")
                .argument("region", region)
                .requireNonNull(region, "Region is null")
                .enter();
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if ((region == Region.ASH_HEAP || region == Region.LIBRARY)
                && currentRegion != region
                && optionalId(Attributes.OWNER).isPresent()) {
            UUID ownerId = optionalId(Attributes.OWNER).get();
            if (!ownerId.equals(optionalId(Attributes.CONTROLLER).orElse(null))) {
                set(Attributes.CONTROLLER, ownerId);
            }
        }
        if (currentRegion == Region.TORPOR && region != Region.TORPOR
                && optionalInteger(Attributes.NO_UNLOCK_IN_TORPOR, 0) > 0) {
            set(Attributes.NO_UNLOCK_IN_TORPOR, (String) null);
        }
        if (currentRegion == Region.TORPOR && region == Region.READY
                && game() != null
                && optionalCard().map(Card::isVampire).orElse(false)) {
            net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                    game(), net.vekn.vtes.cards.library.event.EventCardHelpers.COND_TORPOR_TO_READY);
        }
        if (currentRegion != null && currentRegion != Region.TORPOR && region == Region.TORPOR
                && game() != null
                && optionalCard().map(Card::isVampire).orElse(false)
                && net.vekn.vtes.cards.CardRequirements.isTitled().test(game(), this)) {
            // The New Inquisition (101279) [LSJ 20100527]: replaced before any other effect (e.g. Fame).
            net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                    game(), net.vekn.vtes.cards.library.event.EventCardHelpers.COND_TITLED_TO_TORPOR);
        }
        if (currentRegion == Region.HAND && region != Region.HAND
                && optionalBoolean("agaitasFaceUp", false)) {
            set("agaitasFaceUp", (String) null);
        }
        // Anarch Convert (200076): arm "as enters play" removal window upon entering READY region
        if (region == Region.READY && currentRegion != Region.READY
                && "200076".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            set(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.ANARCH_CONVERT_ENTER_PLAY_PENDING, true);
        }
        // Dr. Solomon Grey (200383): [LSJ 20080526] burn 1 pool before entering contest
        if (region == Region.READY && currentRegion != Region.READY
                && "200383".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && !optionalBoolean(Attributes.SOLOMON_ENTER_PLAY_PAID, false)
                && game() != null) {
            set(Attributes.SOLOMON_ENTER_PLAY_PAID, true);
            UUID ctrlId = optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId != null) {
                PlayerView ctrl = game().view().player(ctrlId);
                if (ctrl != null && !ctrl.isOusted()) {
                    net.vekn.vtes.effects.standard.StandardGameActions.payPool(game(), ctrl, 1);
                    if (ctrl.pool() <= 0) {
                        game().queue().pushFirst(net.vekn.vtes.events.Events.checkGameState());
                    }
                }
            }
        }
        // Sonja Blue (201306): when moved to ready region during controller's influence phase,
        // controller gains 4 pool (even if immediately contested per [LSJ 20070829-2]).
        // If Sonja leaves play (including contesting), remove her from the game.
        if ("201306".equals(optionalString(Attributes.CARD_ID).orElse(null)) && game() != null) {
            if (currentRegion == Region.UNCONTROLLED && region == Region.READY
                    && game().view().phase() == net.vekn.vtes.enums.Phase.INFLUENCE) {
                UUID ctrlId = optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId != null && ctrlId.equals(game().view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                    PlayerView ctrl = game().view().player(ctrlId);
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 4);
                    }
                }
            }
            if ((currentRegion == Region.READY || currentRegion == Region.TORPOR)
                    && region != Region.READY && region != Region.TORPOR && region != Region.REMOVED) {
                region = Region.REMOVED;
                if (optionalBoolean(Attributes.LOCKED, false)) {
                    set(Attributes.LOCKED, false);
                }
                if (optionalInteger(Attributes.BLOOD, 0) != 0) {
                    set(Attributes.BLOOD, 0);
                }
                for (View stale : List.copyOf(attachedViews())) {
                    detachView(stale);
                    stale.burn(Region.ASH_HEAP);
                }
                revokeProvidedGameActions();
            }
        }
        // Seterpenre (201269): arm enter-play Discipline placement (including contested per [LSJ 20080526])
        // and reset tracking whenever Seterpenre leaves play.
        if ("201269".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            boolean enteringFromOutOfPlay = region == Region.READY
                    && currentRegion != Region.READY
                    && currentRegion != Region.TORPOR
                    && currentRegion != Region.CONTESTED;
            boolean leavingPlay = region != Region.READY
                    && region != Region.TORPOR
                    && region != Region.CONTESTED;
            if (enteringFromOutOfPlay && !optionalBoolean(Attributes.SETERPENRE_ENTER_SEEN, false)) {
                set(Attributes.SETERPENRE_ENTER_SEEN, true);
                set(Attributes.SETERPENRE_ENTER_PENDING, true);
            } else if (leavingPlay) {
                set(Attributes.SETERPENRE_ENTER_SEEN, (String) null);
                set(Attributes.SETERPENRE_ENTER_PENDING, (String) null);
            }
        }
        // Victor Pelletier (201440): [LSJ 20080526] arm enter-play title purchase BEFORE contest
        if ("201440".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            boolean enteringFromOutOfPlay = (region == Region.READY || region == Region.TORPOR || region == Region.CONTESTED)
                    && currentRegion != Region.READY
                    && currentRegion != Region.TORPOR
                    && currentRegion != Region.CONTESTED;
            boolean leavingPlay = region != Region.READY
                    && region != Region.TORPOR
                    && region != Region.CONTESTED;
            if (enteringFromOutOfPlay && !optionalBoolean(Attributes.VICTOR_PELLETIER_ENTER_SEEN, false)) {
                set(Attributes.VICTOR_PELLETIER_ENTER_SEEN, true);
                set(Attributes.VICTOR_PELLETIER_ENTER_PENDING, true);
            } else if (leavingPlay) {
                set(Attributes.VICTOR_PELLETIER_ENTER_SEEN, (String) null);
                set(Attributes.VICTOR_PELLETIER_ENTER_PENDING, (String) null);
            }
        }
        // Synner-G (201332), Topaz (201382), & Vulture (201460): mark equipment cards moving from
        // HAND/AS_IS_PLAYED to IN_PLAY so attachView attributes both standard and non-normal hand equips ([PIB 20150105-2]).
        if ((currentRegion == Region.HAND || currentRegion == Region.AS_IS_PLAYED)
                && region == Region.IN_PLAY
                && game() != null
                && game().hasView(game().id())
                && optionalCard()
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false)) {
            if (optionalCard().map(c -> c.isElectronic() || c.isVehicle()
                    || net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB
                    .isBritishMuseumEligibleEquipment(c)).orElse(false)) {
                game().view().currentAction()
                        .ifPresent(act -> set(Attributes.EQUIPPED_FROM_HAND_ACTION_ID, act.id()));
            }
            if (!optionalBoolean("topazSwappedIn", false)) {
                UUID handCtrl = optionalId(Attributes.CONTROLLER)
                        .or(() -> optionalId(Attributes.OWNER))
                        .orElse(null);
                if (handCtrl != null) {
                    set(Attributes.EQUIPPED_FROM_HAND_CONTROLLER, handCtrl);
                }
            }
        }
        // Erlik (200434): [LSJ 20080526] arm enter-play pre-contest blood distribution
        if (region == Region.READY && currentRegion != Region.READY
                && "200434".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && !optionalBoolean(Attributes.ERLIK_ENTER_PLAY_PENDING, false)
                && optionalInteger("erlikDistributedTotal", 0) == 0) {
            set(Attributes.ERLIK_ENTER_PLAY_PENDING, true);
        }
        // Grotesque (200541): [LSJ 20091216] arm mandatory location bind or auto-remove if 0 eligible locations
        if (region == Region.READY && currentRegion != Region.READY
                && currentRegion != Region.TORPOR
                && "200541".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && optionalId(Attributes.GROTESQUE_LOCATION).isEmpty()
                && game() != null) {
            boolean hasEligibleLocation = net.vekn.vtes.cards.crypt.CryptCardsG
                    .hasEligibleGrotesqueLocation(game(), this);
            if (hasEligibleLocation) {
                set(Attributes.GROTESQUE_BIND_PENDING, true);
            } else {
                set(Attributes.GROTESQUE_BIND_PENDING, (String) null);
                set(Attributes.REGION, Region.REMOVED);
                context.leave();
                return;
            }
        }
        if (region != Region.READY && region != Region.TORPOR
                && optionalBoolean(Attributes.GROTESQUE_BIND_PENDING, false)) {
            set(Attributes.GROTESQUE_BIND_PENDING, (String) null);
        }
        if (region == Region.UNCONTROLLED && currentRegion != Region.UNCONTROLLED
                && optionalBoolean(Attributes.SOLOMON_ENTER_PLAY_PAID, false)) {
            set(Attributes.SOLOMON_ENTER_PLAY_PAID, (String) null);
        }
        if (region == Region.UNCONTROLLED && currentRegion != Region.UNCONTROLLED
                && "200434".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            set(Attributes.ERLIK_ENTER_PLAY_PENDING, (String) null);
            set("erlikDistributedTotal", (String) null);
        }
        // Kanimana Belghazi (200751): clear research counters whenever leaving play.
        if ("200751".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && region != Region.READY && region != Region.TORPOR
                && region != Region.INCAPACITATED && region != Region.IN_PLAY
                && optionalInteger(net.vekn.vtes.cards.crypt.CryptCardsK.KANIMANA_RESEARCH_COUNTERS, 0) > 0) {
            set(net.vekn.vtes.cards.crypt.CryptCardsK.KANIMANA_RESEARCH_COUNTERS, (String) null);
        }
        // Jack Dawson (200653): arm optional weapon equip ONLY on UNCONTROLLED -> READY
        if ("200653".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            if (currentRegion == Region.UNCONTROLLED && region == Region.READY) {
                set(net.vekn.vtes.cards.crypt.CryptCardsJ.JACK_DAWSON_EQUIP_READY, true);
            } else if (region == Region.UNCONTROLLED || region == Region.ASH_HEAP || region == Region.REMOVED) {
                set(net.vekn.vtes.cards.crypt.CryptCardsJ.JACK_DAWSON_EQUIP_READY, (String) null);
                set(net.vekn.vtes.cards.crypt.CryptCardsJ.JACK_DAWSON_EQUIP_HANDLED, (String) null);
            }
        }
        // Jimmy Dunn (200705): assign monotonic entry sequence on entering play (excluding
        // non-contesting Illusions of the Kindred copies per [LSJ 19991110]), clear on leaving play.
        if ("200705".equals(optionalString(Attributes.CARD_ID).orElse(null))) {
            boolean enteringPlay = (region == Region.READY || region == Region.TORPOR)
                    && currentRegion != Region.READY && currentRegion != Region.TORPOR;
            boolean leavingPlay = region != Region.READY && region != Region.TORPOR
                    && region != Region.INCAPACITATED && region != Region.IN_PLAY;
            if (enteringPlay && game() != null
                    && !"illusionRemoveAfterCombat".equals(optionalString(Attributes.OPTION).orElse(null))) {
                int nextSeq = game().view().optionalInteger(
                        net.vekn.vtes.cards.crypt.CryptCardsJ.JIMMY_DUNN_SEQ_COUNTER, 0) + 1;
                game().view().set(net.vekn.vtes.cards.crypt.CryptCardsJ.JIMMY_DUNN_SEQ_COUNTER, nextSeq);
                set(net.vekn.vtes.cards.crypt.CryptCardsJ.JIMMY_DUNN_ENTER_SEQ, nextSeq);
            } else if (leavingPlay) {
                set(net.vekn.vtes.cards.crypt.CryptCardsJ.JIMMY_DUNN_ENTER_SEQ, (String) null);
            }
        }
        // Jack Drake (200655): when controller moves a younger vampire from uncontrolled to ready,
        // arm that vampire to optionally burn 1 blood to become Anarch.
        if (currentRegion == Region.UNCONTROLLED && region == Region.READY
                && game() != null
                && optionalCard().map(Card::isVampire).orElse(false)) {
            UUID ctrlId = optionalId(Attributes.CONTROLLER).orElse(null);
            int cap = integerValue(Attributes.CAPACITY, 0).value();
            if (ctrlId != null && cap > 0) {
                game().views()
                        .filter(v -> !v.id().equals(id()))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "200655".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .filter(v -> cap < v.integerValue(Attributes.CAPACITY, 0).value())
                        .forEach(drake -> drake.set(Attributes.JACK_DRAKE_ANARCH_TARGET, id()));
            }
        }
        // Joseph DiGiaccomo (200722): unlock after any Methuselah puts a master location in play
        if ((region == Region.IN_PLAY || region == Region.READY)
                && currentRegion != Region.IN_PLAY && currentRegion != Region.READY
                && currentRegion != Region.CONTESTED
                && game() != null
                && optionalCard()
                .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)) && c.isLocation())
                .orElse(false)) {
            game().views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200722".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(joseph -> joseph.set(Attributes.LOCKED, false));
        }
        if (region == Region.CRYPT && optionalBoolean(Attributes.PROGENY_VAMPIRE, false)) {
            // Trophy: Progeny (102035) [LSJ 20041201-2]: if moved to crypt, burn to ash heap instead.
            region = Region.ASH_HEAP;
        }
        if ((region == Region.ASH_HEAP || region == Region.LIBRARY) && game() != null) {
            UUID ownerId = optionalId(Attributes.OWNER).orElse(null);
            UUID ctrlId = optionalId(Attributes.CONTROLLER).orElse(null);
            if (ownerId != null && !ownerId.equals(ctrlId)) {
                set(Attributes.CONTROLLER, ownerId);
            }
        }
        // [LSJ 20041201-2]: Library cards that became vampires are burned if moved to the crypt.
        if (region == Region.CRYPT && optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                && optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
            region = Region.ASH_HEAP;
        }
        // [LSJ 20090625]: The Becoming (100147) is a 1-capacity vampire if moved to uncontrolled.
        if (region == Region.UNCONTROLLED
                && optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                && "100147".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && optionalInteger(Attributes.CAPACITY, 0) <= 0) {
            set(Attributes.CAPACITY, 1);
        }
        if (currentRegion == Region.ASH_HEAP && region != Region.ASH_HEAP
                && optionalBoolean(Attributes.BURNED_FROM_PLAY, false)) {
            set(Attributes.BURNED_FROM_PLAY, (String) null);
        }
        // Consignment to Duat [SER] (100415): burn if the acting minion leaves the ready region.
        // Dual Form [PRO] (100592) [LSJ 20050117]: if any member of the Dual Form chain leaves
        // the ready region, burn all other members without recursive burning.
        if (currentRegion == Region.READY && region != Region.READY && region != Region.CONTESTED
                && game() != null) {
            game().views()
                    .filter(v -> v.isInPlay()
                            && "100415".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && Optional.of(id()).equals(v.optionalId(Attributes.ACTING_MINION)))
                    .toList()
                    .forEach(duat -> net.vekn.vtes.effects.standard.StandardGameActions
                            .burnPermanentToAshHeap(game(), duat));
            String dualFormGroup = optionalString(Attributes.DUAL_FORM_GROUP).orElse("");
            if (!dualFormGroup.isBlank() && !optionalBoolean("dualFormBurning", false)) {
                set(Attributes.DUAL_FORM_GROUP, (String) null);
                List<View> chainPeers = game().views()
                        .filter(v -> !v.id().equals(id())
                                && v.isInPlay()
                                && dualFormGroup.equals(v.optionalString(Attributes.DUAL_FORM_GROUP).orElse(null)))
                        .toList();
                for (View peer : chainPeers) {
                    peer.set("dualFormBurning", true);
                    peer.set(Attributes.DUAL_FORM_GROUP, (String) null);
                }
                for (View peer : chainPeers) {
                    try {
                        net.vekn.vtes.effects.standard.StandardGameActions
                                .burnPermanentToAshHeap(game(), peer);
                    } finally {
                        peer.set("dualFormBurning", (String) null);
                    }
                }
            }
        }
        // Bauble (100142): record when the equipped minion leaves the controlled region.
        if ((currentRegion == Region.READY || currentRegion == Region.TORPOR)
                && region != Region.READY && region != Region.TORPOR && region != Region.CONTESTED
                && game() != null) {
            game().views()
                    .filter(v -> v.isInPlay()
                            && "100142".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && Optional.of(id()).equals(v.optionalId(Attributes.BAUBLE_EQUIPPED_MINION)))
                    .forEach(bauble -> bauble.set(Attributes.BAUBLE_LEFT_CONTROLLED, true));
        }
        if ((region == Region.ASH_HEAP || region == Region.REMOVED
                || region == Region.HAND || region == Region.LIBRARY)
                && optionalString(Attributes.DESCENT_PRIOR_REGION).isEmpty()) {
            if (optionalBoolean(Attributes.PROGENY_VAMPIRE, false)) {
                set(Attributes.PROGENY_VAMPIRE, (String) null);
            }
            if (optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
                set(Attributes.SHOCK_TROOPS_VAMPIRE, (String) null);
                set(Attributes.SHOCK_TROOPS_MUST_HUNT_TURN, (String) null);
            }
            if (optionalBoolean(Attributes.BECAME_VAMPIRE, false)) {
                set(Attributes.BECAME_VAMPIRE, (String) null);
            }
            if (optionalBoolean(Attributes.NON_CONTESTING, false)) {
                set(Attributes.NON_CONTESTING, (String) null);
            }
            if (optionalId(Attributes.LEGION_CREATOR_ID).isPresent()) {
                set(Attributes.LEGION_CREATOR_ID, (String) null);
            }
            if (optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)) {
                set(Attributes.KHAZAR_WRAITH_ALLY, (String) null);
                set(Attributes.STRENGTH, (String) null);
                set(Attributes.BLEED_AMOUNT, (String) null);
                set(Attributes.LIFE, (String) null);
                set(Attributes.STARTING_LIFE, (String) null);
            }
            if (optionalBoolean(Attributes.SETS_CURSE_ALLY, false)) {
                set(Attributes.SETS_CURSE_ALLY, (String) null);
                set(Attributes.STRENGTH, (String) null);
                set(Attributes.BLEED_AMOUNT, (String) null);
                set(Attributes.LIFE, (String) null);
                set(Attributes.STARTING_LIFE, (String) null);
                set(Card.SUBTYPE, (String) null);
            }
            if (optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)) {
                set(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, (String) null);
                set(Attributes.STRENGTH, (String) null);
                set(Attributes.BLEED_AMOUNT, (String) null);
                set(Attributes.LIFE, (String) null);
                set(Attributes.STARTING_LIFE, (String) null);
                set(Card.SUBTYPE, (String) null);
            }
            if (optionalId(Attributes.SPIRIT_MARIONETTE_RETURN_TO).isPresent()
                    || optionalId(Attributes.SPIRIT_MARIONETTE_STEALER).isPresent()
                    || optionalBoolean(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, false)) {
                set(Attributes.SPIRIT_MARIONETTE_RETURN_TO, (UUID) null);
                set(Attributes.SPIRIT_MARIONETTE_STEALER, (UUID) null);
                set(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, (String) null);
            }
            if (optionalId(Attributes.PRIVATE_PEEK_VIEWER).isPresent()
                    && region != Region.HAND && region != Region.LIBRARY) {
                set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
            }
            if (optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).isPresent()) {
                set(Attributes.CHAIN_OF_COMMAND_GROUP, (String) null);
                set(Attributes.CHAIN_OF_COMMAND_BLED, (String) null);
            }
            if (optionalString(Attributes.DUAL_FORM_GROUP).isPresent()) {
                set(Attributes.DUAL_FORM_GROUP, (String) null);
            }
            if (optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS).isPresent()) {
                set(Attributes.GRASP_THE_GHOSTLY_PATHOS, (String) null);
            }
            if (optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false) && region != Region.REMOVED) {
                set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
            }
        }
        if (region == Region.ASH_HEAP && currentRegion != Region.ASH_HEAP && game() != null) {
            UUID ownerId = optionalId(Attributes.OWNER)
                    .or(() -> optionalId(Attributes.CONTROLLER))
                    .orElse(null);
            int nextIndex = ownerId == null ? 0
                    : game().views()
                    .filter(v -> !v.id().equals(id()))
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                    .filter(v -> v.optionalId(Attributes.OWNER)
                            .or(() -> v.optionalId(Attributes.CONTROLLER))
                            .map(ownerId::equals)
                            .orElse(false))
                    .mapToInt(v -> v.optionalInteger(Attributes.INDEX, -1))
                    .max()
                    .orElse(-1) + 1;
            set(Attributes.INDEX, nextIndex);
        }
        set(Attributes.REGION, region);
        if (region != Region.CONTESTED && optionalBoolean(Attributes.CONTESTED, false)) {
            set(Attributes.CONTESTED, false);
        }
        if (region != Region.READY && region != Region.TORPOR && region != Region.INCAPACITATED
                && region != Region.IN_PLAY && optionalBoolean(Attributes.CONTESTED_IN_PLAY, false)) {
            set(Attributes.CONTESTED_IN_PLAY, false);
        }
        if (region == Region.UNCONTROLLED && currentRegion != Region.UNCONTROLLED && game() != null) {
            List<View> attachedToMove = game().views()
                    .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.ATTACHED_TO)))
                    .toList();
            for (View attached : attachedToMove) {
                if (attached.optionalBoolean(Attributes.REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED, false)
                        || "100245".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                    continue;
                }
                if (attached.optionalBoolean(Attributes.LOCKED, false)) {
                    attached.set(Attributes.LOCKED, false);
                }
                if (attached.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                    attached.moveTo(Region.UNCONTROLLED);
                }
            }
        } else if (currentRegion == Region.UNCONTROLLED && region != Region.UNCONTROLLED && game() != null) {
            List<View> attachedLeavingUncontrolled = game().views()
                    .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.ATTACHED_TO)))
                    .toList();
            for (View attached : attachedLeavingUncontrolled) {
                if ("100780".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                    net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), attached);
                    continue;
                }
                if (isInPlay() && attached.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED) {
                    attached.moveTo(Region.IN_PLAY);
                }
            }
        }
        boolean wasInPlay = currentRegion == Region.READY || currentRegion == Region.TORPOR
                || currentRegion == Region.INCAPACITATED || currentRegion == Region.IN_PLAY;
        if (!wasInPlay && isInPlay() && currentRegion != Region.CONTESTED
                && game() != null && game().hasView(game().id())) {
            set(Attributes.ENTERED_PLAY_TURN, game().view().turnNumber());
            if ((region == Region.READY || region == Region.TORPOR)
                    && optionalString(Attributes.DESCENT_PRIOR_REGION).isEmpty()
                    && net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), this)) {
                GameView.recordVampireEnteredPlaySinceMinionPhase(game(), id());
            }
        }
        if (wasInPlay && !isInPlay() && region != Region.CONTESTED
                && optionalString(Attributes.DESCENT_PRIOR_REGION).isEmpty()
                && game() != null) {
            // The Eternal Mask [SER] (100665) [LSJ 20040726] [ANK 20191031]: once the brought-back
            // vampire leaves play, the optional unlock-phase burn link is permanently severed.
            game().views()
                    .filter(v -> v.isInPlay()
                            && "100665".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && Optional.of(id()).equals(v.optionalId(Attributes.ETERNAL_MASK_TARGET_VAMPIRE)))
                    .forEach(mask -> mask.set(Attributes.ETERNAL_MASK_TARGET_VAMPIRE, (UUID) null));
            List<View> storedRemoved = game().views()
                    .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.ATTACHED_TO))
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED)
                    .toList();
            for (View stored : storedRemoved) {
                detachView(stored);
                UUID storedOwnerId = stored.optionalId(Attributes.OWNER).orElse(null);
                if (storedOwnerId != null) {
                    stored.set(Attributes.CONTROLLER, storedOwnerId);
                }
                stored.moveTo(Region.ASH_HEAP);
                if (storedOwnerId != null && game().hasView(storedOwnerId)) {
                    game().view().player(storedOwnerId).reconcile();
                }
            }
        }
        context.fine("Moved to region " + region);
        context.leave();
    }

    /**
     * Returns {@code true} if this entity is currently in play (READY, TORPOR,
     * INCAPACITATED,
     * or IN_PLAY).
     *
     * @return {@code true} if in play; {@code false} otherwise
     */
    public boolean isInPlay() {
        Region r = optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR || r == Region.INCAPACITATED || r == Region.IN_PLAY;
    }

    /**
     * Returns {@code true} if this entity is contested (either in the CONTESTED
     * region or marked contested).
     *
     * @return {@code true} if contested; {@code false} otherwise
     */
    public boolean isContested() {
        return optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED
                || optionalBoolean(Attributes.CONTESTED, false);
    }

    /**
     * Returns {@code true} if this entity is a contested vampire remaining in play
     * under the 2-player variant rule.
     *
     * @return {@code true} if contested in play; {@code false} otherwise
     */
    public boolean isContestedInPlay() {
        return optionalBoolean(Attributes.CONTESTED_IN_PLAY, false);
    }

    /**
     * Returns {@code true} if this entity is contested either out of play
     * ({@link #isContested()}) or in play ({@link #isContestedInPlay()}).
     *
     * @return {@code true} if contested in any form; {@code false} otherwise
     */
    public boolean isAnyContested() {
        return isContested() || isContestedInPlay();
    }

    /**
     * Marks this entity as contested and moves it to {@link Region#CONTESTED}.
     */
    public void contest() {
        TraceContext context = TraceContext.of(this, "contest").enter();
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion != null && currentRegion != Region.CONTESTED) {
            set(Attributes.PRE_CONTEST_REGION, currentRegion);
        }
        if (optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            set(Attributes.CONTESTED_TITLE, false);
        }
        set(Attributes.EVER_CONTESTED, true);
        boolean wasHighMuseumInPlay = currentRegion == Region.IN_PLAY
                && !isAnyContested()
                && !"ENTERING".equals(optionalString(Attributes.OPTION).orElse(null))
                && "100926".equals(optionalString(Attributes.CARD_ID).orElse(null))
                && game() != null && game().hasView(game().id())
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), this);
        UUID prevCtrlId = wasHighMuseumInPlay ? optionalId(Attributes.CONTROLLER).orElse(null) : null;
        moveTo(Region.CONTESTED);
        if (optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED) {
            set(Attributes.CONTESTED, true);
        }
        if (wasHighMuseumInPlay && prevCtrlId != null && game().hasView(prevCtrlId)) {
            // High Museum of Art, Atlanta (100926): burn 4 pool when it becomes contested.
            PlayerView prevCtrl = game().view().player(prevCtrlId);
            if (prevCtrl != null && !prevCtrl.isOusted()) {
                net.vekn.vtes.effects.standard.StandardGameActions.payPool(game(), prevCtrl, 4);
                net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game());
            }
        }
        context.fine("Marked as contested");
        context.leave();
    }

    /**
     * Marks this vampire as contested while remaining in play (2-player variant
     * exception).
     */
    public void contestInPlay() {
        TraceContext context = TraceContext.of(this, "contestInPlay").enter();
        if (optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            set(Attributes.CONTESTED_TITLE, false);
        }
        set(Attributes.EVER_CONTESTED, true);
        set(Attributes.CONTESTED_IN_PLAY, true);
        context.fine("Marked as contested in play");
        context.leave();
    }

    /**
     * Initiates burning this view into {@link Region#ASH_HEAP}.
     * <p>
     * First recursively initiates burning all attached views, then pushes a
     * {@link BurnPermanentEvent}
     * for this entity onto the game event queue.
     */
    public void burn() {
        burn(Region.ASH_HEAP);
    }

    /**
     * Initiates burning this view into {@code targetRegion}.
     * <p>
     * Attached views are burned recursively before this view so their burn events
     * strictly precede
     * this entity's burn event on the queue. Duplicate burn events for the same
     * permanent ID are not
     * queued twice, and views already in {@link Region#ASH_HEAP},
     * {@link Region#REMOVED}, or
     * {@code targetRegion} are ignored.
     *
     * @param targetRegion destination region for this entity
     *                     ({@link Region#ASH_HEAP} or {@link Region#REMOVED})
     * @throws EngineInvalidArgumentException if {@code targetRegion} is null
     */
    public void burn(Region targetRegion) {
        TraceContext context = TraceContext.of(this, "burn")
                .argument("targetRegion", targetRegion)
                .enter();
        if (targetRegion == null) {
            throw context.invalidArgument("Target region must not be null").build();
        }
        if (targetRegion == Region.ASH_HEAP && optionalBoolean(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, false)) {
            targetRegion = Region.REMOVED;
        }
        // The Name Forgotten (101263) [LSJ 20050611]: if attached vampire is burned, remove it from
        // the game instead and purge all same-name copies from all players' crypt/uncontrolled/ash heap.
        if (targetRegion == Region.ASH_HEAP && game() != null && hasActiveNameForgottenAttached(game(), this)) {
            targetRegion = Region.REMOVED;
            purgeSameNameCopiesForNameForgotten(game(), this);
        }
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion == Region.ASH_HEAP || currentRegion == Region.REMOVED || currentRegion == targetRegion) {
            context.leave();
            return;
        }
        if (interceptBurnReplacement(targetRegion)) {
            context.leave();
            return;
        }
        UUID pendingPromptSubjectId = game().hasView(game().id())
                ? game().view().currentGameAction().flatMap(GameActionView::subjectId).orElse(null)
                : null;
        if (targetRegion == Region.ASH_HEAP && game() != null) {
            net.vekn.vtes.cards.library.action.ActionShard2StubHelpersD
                    .reattachDeathPactOnHostBurnIfApplicable(game(), this);
        }
        for (View attached : List.copyOf(attachedViews())) {
            if (attached.id().equals(pendingPromptSubjectId)) {
                // Attached card opened a leave-ready/leave-play prompt (e.g. Priority Contract 101487);
                // keep it in play until the prompt resolves (decline will burn it if host left play).
                continue;
            }
            if (net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                    .shouldSkipAttachedBurnForSoulGem(game(), this, attached, targetRegion)) {
                continue;
            }
            Region attachedRegion = attached.optionalEnum(Attributes.REGION, Region.class, null);
            if (attachedRegion == Region.REMOVED) {
                // [LSJ 20021128]: Cards stored out of play on a permanent (e.g. Shilmulo Tarot)
                // are burned to their owner's Ash Heap when the host leaves play.
                detachView(attached);
                attached.moveTo(Region.ASH_HEAP);
                attached.optionalId(Attributes.OWNER)
                        .filter(game()::hasView)
                        .map(id -> game().view().player(id))
                        .ifPresent(PlayerView::reconcile);
            } else {
                Region attachedTarget = resolveAttachedBurnRegion(attached, targetRegion);
                attached.burn(attachedTarget);
            }
        }
        boolean alreadyQueued = game().queue().stream()
                .anyMatch(existing -> existing instanceof BurnPermanentEvent burnEvent
                        && burnEvent.permanentId().equals(id()));
        if (!alreadyQueued) {
            game().queue().push(Events.burnPermanent(id(), targetRegion));
            context.fine("Queued burn event");
        }
        context.leave();
    }

    /**
     * Checks and applies a burn-replacement effect on this entity (e.g., {@code Byzar}
     * ({@code 200229}), whose burn is replaced by adding 1 burn counter and moving to torpor,
     * or removing from the game at 3 burn counters).
     * <p>
     * Applies only when {@code targetRegion == Region.ASH_HEAP}, this entity is in play
     * ({@link Region#READY} or {@link Region#TORPOR}), uncontested, and controlled by a
     * non-ousted Methuselah ({@code [LSJ 20100423]}). Because the replacement intercepts before
     * attached cards are burned or {@link BurnPermanentEvent} is queued, attached equipment and
     * retainers remain on the vampire and post-burn triggers do not fire ({@code [LSJ 20091217]}).
     *
     * @param targetRegion requested destination region
     * @return {@code true} if the burn was replaced and callers must abort normal burning
     */
    public boolean interceptBurnReplacement(Region targetRegion) {
        if (targetRegion != Region.ASH_HEAP || isContested()) {
            return false;
        }
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion != Region.READY && currentRegion != Region.TORPOR) {
            return false;
        }
        boolean hasBurnReplacement = optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.BURN_REPLACES_WITH_TORPOR_AND_COUNTERS)))
                .orElse(false);
        if (!hasBurnReplacement) {
            return false;
        }
        boolean controllerOusted = optionalId(Attributes.CONTROLLER)
                .map(cid -> game().view().player(cid))
                .map(PlayerView::isOusted)
                .orElse(true);
        if (controllerOusted) {
            return false;
        }
        int nextCounters = optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0) + 1;
        set(Attributes.BYZAR_BURN_COUNTERS, nextCounters);
        if (nextCounters >= 3) {
            burn(Region.REMOVED);
            return true;
        }
        if (currentRegion == Region.READY) {
            CombatView activeCombat = game().view().currentCombat()
                    .filter(c -> c.isCombatant(id())
                            && c.step() != net.vekn.vtes.enums.CombatStep.END_OF_COMBAT)
                    .orElse(null);
            if (activeCombat != null) {
                activeCombat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                        id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
            } else {
                game().queue().push(Events.changeMinionRegion(
                        id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
            }
        }
        return true;
    }

    private Region resolveAttachedBurnRegion(View attached, Region hostTargetRegion) {
        if (hostTargetRegion != Region.REMOVED) {
            return Region.ASH_HEAP;
        }
        boolean controlledByOusted = attached.optionalId(Attributes.CONTROLLER)
                .flatMap(controllerId -> game().views()
                        .filter(v -> controllerId.equals(v.id()))
                        .filter(PlayerView.class::isInstance)
                        .map(PlayerView.class::cast)
                        .findFirst())
                .map(PlayerView::isOusted)
                .orElse(false);
        return controlledByOusted ? Region.REMOVED : Region.ASH_HEAP;
    }

    /**
     * Returns the mandatory card definition identifier associated with this entity.
     *
     * @return the card ID string
     * @throws EngineNoSuchElementException if the cardId attribute is missing
     */
    public String cardId() {
        return mandatoryString(Attributes.CARD_ID);
    }

    /**
     * Returns the mandatory owner player UUID.
     *
     * @return the owner UUID
     * @throws EngineNoSuchElementException   if the owner attribute is missing
     * @throws EngineInvalidArgumentException if the owner attribute is invalid
     */
    public UUID ownerId() {
        return mandatoryId(Attributes.OWNER);
    }

    /**
     * Returns the mandatory controller player UUID.
     *
     * @return the controller UUID
     * @throws EngineNoSuchElementException   if the controller attribute is missing
     * @throws EngineInvalidArgumentException if the controller attribute is invalid
     */
    public UUID controllerId() {
        return mandatoryId(Attributes.CONTROLLER);
    }

    /**
     * Resolves and returns the owning view for this entity.
     *
     * @return the owner view
     */
    public abstract View owner();

    /**
     * Resolves and returns the controlling view for this entity.
     *
     * @return the controller view
     */
    public abstract View controller();

    /**
     * Returns the optional effect level marker stored on this entity (e.g.
     * {@link Attributes#EFFECT_LEVEL_INFERIOR} or
     * {@link Attributes#EFFECT_LEVEL_SUPERIOR}).
     *
     * @return optional effect level marker
     */
    public Optional<String> effectLevel() {
        return optionalString(Attributes.EFFECT_LEVEL);
    }

    /**
     * Sets the effect level marker on the underlying entity.
     *
     * @param effectLevel the effect level marker, or {@code null} to clear
     */
    public void setEffectLevel(String effectLevel) {
        set(Attributes.EFFECT_LEVEL, effectLevel);
    }

    /**
     * Returns the ordered list of 3-letter discipline codes chosen when this action or effect
     * was played (e.g. {@code ["dom"]}, {@code ["DOM"]}, or {@code ["DOM", "FOR"]}).
     *
     * @return unmodifiable list of chosen discipline codes, or an empty list when none are recorded
     */
    public List<String> effectDisciplines() {
        String raw = optionalString(Attributes.EFFECT_DISCIPLINES).orElse(null);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.isEmpty() ? List.of() : List.copyOf(result);
    }

    /**
     * Persists the ordered list of 3-letter discipline codes chosen for this action or effect
     * onto the underlying entity.
     *
     * @param disciplines discipline codes to store, or {@code null}/empty to clear
     */
    public void setEffectDisciplines(List<String> disciplines) {
        if (disciplines == null || disciplines.isEmpty()) {
            set(Attributes.EFFECT_DISCIPLINES, (String) null);
            return;
        }
        List<String> cleaned = disciplines.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        set(Attributes.EFFECT_DISCIPLINES, cleaned.isEmpty() ? null : String.join(",", cleaned));
    }

    /**
     * Returns an unmodifiable list of views currently attached to this entity.
     *
     * @return list of attached views
     */
    public List<View> attachedViews() {
        return Collections.unmodifiableList(attachedViews);
    }

    /**
     * Returns the optional UUID of the entity that this view is attached to.
     *
     * @return optional attached-to UUID
     */
    public Optional<UUID> attachedToId() {
        return optionalId(Attributes.ATTACHED_TO);
    }

    /**
     * Resolves and returns the view that this entity is attached to, if any.
     *
     * @return optional attached-to view
     */
    public Optional<View> attachedTo() {
        return attachedToId().map(game::getView);
    }

    /**
     * Attaches another view to this entity.
     *
     * @param view the view to attach, must not be null
     * @throws EngineInvalidArgumentException if {@code view} is null
     */
    public void attachView(View view) {
        TraceContext context = TraceContext.of(this, "attachView")
                .argument("view", view)
                .requireNonNull(view, "View is null")
                .enter();
        UUID previousHostId = view.optionalId(Attributes.ATTACHED_TO).orElse(null);
        view.set(Attributes.ATTACHED_TO, id());
        if (previousHostId != null && !previousHostId.equals(id())
                && "101703".equals(view.optionalString(Attributes.CARD_ID).orElse(null))) {
            view.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0);
        }
        if (game() != null && game().hasView(game().id())) {
            int nextSeq = game().view().optionalInteger(Attributes.NEXT_ATTACH_SEQUENCE, 0) + 1;
            game().view().set(Attributes.NEXT_ATTACH_SEQUENCE, nextSeq);
            view.set(Attributes.ATTACHED_SEQUENCE, nextSeq);
        }
        if (!attachedViews.contains(view)) {
            attachedViews.add(view);
        }
        if (game() != null) {
            view.optionalId(Attributes.EQUIPPED_FROM_HAND_ACTION_ID).ifPresent(equipActionId -> {
                view.set(Attributes.EQUIPPED_FROM_HAND_ACTION_ID, (String) null);
                game().view().currentAction()
                        .filter(act -> equipActionId.equals(act.id()) && id().equals(act.actingMinionId()))
                        .ifPresent(act -> {
                            if (view.optionalCard().map(Card::isElectronic).orElse(false)) {
                                act.set(Attributes.SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND, true);
                            }
                            if (view.optionalCard().map(Card::isVehicle).orElse(false)) {
                                act.set(Attributes.VULTURE_VEHICLE_EQUIP_FROM_HAND, true);
                            }
                            if (view.optionalCard()
                                    .map(net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB::isBritishMuseumEligibleEquipment)
                                    .orElse(false)) {
                                act.set(net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB.BRITISH_MUSEUM_EQUIP_FROM_HAND,
                                        true);
                            }
                        });
            });
            view.optionalId(Attributes.EQUIPPED_FROM_HAND_CONTROLLER).ifPresent(equipCtrlId -> {
                view.set(Attributes.EQUIPPED_FROM_HAND_CONTROLLER, (String) null);
                if ("201382".equals(optionalString(Attributes.CARD_ID).orElse(null))
                        && optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), this)
                        && equipCtrlId.equals(controllerId())) {
                    PlayerView ctrl = game().view().player(equipCtrlId);
                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                    if (prey != null && !prey.isOusted()) {
                        set(Attributes.TOPAZ_EQUIP_ORIGINAL_CARD, view.id());
                    }
                }
            });
        }
        view.gameActionAssigner().assignProvided();
        gameActionAssigner.refresh();
        view.registerTriggers();
        markDirty();
        context.fine("Attached view " + view.id());
        context.leave();
    }

    /**
     * Detaches a view from this entity.
     *
     * @param view the view to detach, must not be null
     * @throws EngineInvalidArgumentException if {@code view} is null
     */
    public void detachView(View view) {
        TraceContext context = TraceContext.of(this, "detachView")
                .argument("view", view)
                .requireNonNull(view, "View is null")
                .enter();
        if (Optional.of(id()).equals(view.optionalId(Attributes.ATTACHED_TO))) {
            view.set(Attributes.ATTACHED_TO, (String) null);
            view.set(Attributes.ATTACHED_SEQUENCE, (String) null);
            if ("101703".equals(view.optionalString(Attributes.CARD_ID).orElse(null))) {
                view.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0);
            }
        }
        attachedViews.remove(view);
        removeGameActionsFrom(view.id());
        view.revokeProvidedGameActions();
        gameActionAssigner.refresh();
        view.registerTriggers();
        markDirty();
        context.fine("Detached view " + view.id());
        context.leave();
    }

    /**
     * Registers an attribute effect directly on this view.
     *
     * @param effect the attribute effect to add, must not be null
     * @throws EngineInvalidArgumentException if {@code effect} is null
     */
    public void addAttributeEffect(AttributeEffect effect) {
        TraceContext.of(this, "addAttributeEffect")
                .argument("effect", effect)
                .requireNonNull(effect, "effect is null");
        attributeEffectPipeline.add(effect);
        gameActionAssigner.refreshAffected();
        markDirty();
        markHostDirty();
    }

    /**
     * Removes an attribute effect from this view.
     *
     * @param effect the attribute effect to remove, must not be null
     * @throws EngineInvalidArgumentException if {@code effect} is null
     */
    public void removeAttributeEffect(AttributeEffect effect) {
        TraceContext.of(this, "removeAttributeEffect")
                .argument("effect", effect)
                .requireNonNull(effect, "effect is null");
        attributeEffectPipeline.remove(effect);
        gameActionAssigner.refreshAffected();
        markDirty();
        markHostDirty();
    }

    /**
     * Clears all direct attribute effects registered on this view.
     */
    public void clearAttributeEffects() {
        attributeEffectPipeline.clear();
        gameActionAssigner.refreshAffected();
        markDirty();
        markHostDirty();
    }

    /**
     * Returns an unmodifiable list of attribute effects directly attached to this
     * view.
     *
     * @return list of direct attribute effects
     */
    public List<AttributeEffect> attributeEffects() {
        return attributeEffectPipeline.directEffects();
    }

    /**
     * Returns the list of attribute effects provided by this view to a host view
     * (e.g. when attached).
     * Returns an empty list if this view is out of play or contested.
     *
     * @param host the host view receiving the effects
     * @return list of provided attribute effects
     */
    public List<AttributeEffect> providedAttributeEffects(View host) {
        return attributeEffectPipeline.providedEffects(host);
    }

    /**
     * Returns an unmodifiable list of all attribute effects applicable to this
     * view,
     * including direct effects and effects provided by attached views.
     *
     * @return list of all applicable attribute effects
     */
    public List<AttributeEffect> allAttributeEffects() {
        return attributeEffectPipeline.allEffects();
    }

    /**
     * Resolves the buried base {@link Card} when this view is a merged advanced vampire
     * ({@link Attributes#MERGED_CARD_ID}), or empty otherwise.
     *
     * @return optional merged base card definition
     */
    public Optional<Card> optionalMergedCard() {
        return optionalString(Attributes.MERGED_CARD_ID)
                .filter(id -> !id.isBlank() && game != null && game.cards() != null)
                .map(id -> {
                    try {
                        return game.cards().byId(id);
                    } catch (RuntimeException ignored) {
                        return null;
                    }
                });
    }

    /**
     * Evaluates the string value of an attribute through the attribute modifier
     * pipeline.
     *
     * @param attribute the attribute name, must not be null
     * @return the evaluated {@link Value}
     */
    public Value<String> value(String attribute) {
        return value(attribute, null);
    }

    /**
     * Evaluates the string value of an attribute through the modifier pipeline with
     * a fallback default.
     *
     * @param attribute    the attribute name, must not be null
     * @param defaultValue the fallback value if the attribute is absent
     * @return the evaluated {@link Value}
     * @throws EngineInvalidArgumentException if {@code attribute} is null
     */
    public Value<String> value(String attribute, String defaultValue) {
        if (Attributes.TITLE.equals(attribute)
                && !isContested()
                && (optionalBoolean(Attributes.CANNOT_RECEIVE_TITLE, false)
                || optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_RECEIVE_TITLE)))
                .orElse(false))) {
            return Value.of(defaultValue);
        }
        return attributeEffectPipeline.evaluate(attribute, defaultValue);
    }

    /**
     * Returns additional {@link AttributeEffect}s gathered from non-attached
     * sources
     * (such as ready minions granting {@link Attributes#HAND_SIZE} to their
     * controller).
     *
     * @return extra attribute effects for this view
     */
    protected List<AttributeEffect> extraAttributeEffects() {
        return List.of();
    }

    /**
     * Checks whether {@code vampire} has an active, uncontested, unsuppressed
     * {@code The Name Forgotten} ({@code 101263}) attached.
     *
     * @param game    current game instance
     * @param vampire candidate vampire view
     * @return {@code true} if active {@code The Name Forgotten} is attached
     */
    public static boolean hasActiveNameForgottenAttached(Game game, View vampire) {
        if (game == null || vampire == null || !vampire.isInPlay()) {
            return false;
        }
        return vampire.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101263".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Executes the mandatory table-wide purge of {@code The Name Forgotten} ({@code 101263},
     * {@code [LSJ 20050611]}): removes all other vampires with the same name as {@code victim}
     * from every Methuselah's crypt, uncontrolled region, and ash heap, and shuffles all crypts.
     *
     * @param game   current game instance
     * @param victim vampire being removed from the game by {@code The Name Forgotten}
     */
    public static void purgeSameNameCopiesForNameForgotten(Game game, View victim) {
        if (game == null || victim == null) {
            return;
        }
        Card victimCard = victim.optionalCard().orElse(null);
        if (victimCard == null) {
            return;
        }
        for (View candidate : game.views().toList()) {
            if (candidate.id().equals(victim.id())) {
                continue;
            }
            Region region = candidate.optionalEnum(Attributes.REGION, Region.class, null);
            if (region != Region.CRYPT && region != Region.UNCONTROLLED && region != Region.ASH_HEAP) {
                continue;
            }
            Card candCard = candidate.optionalCard().orElse(null);
            if (candCard != null && Game.isSameUniqueCard(victimCard, candCard)) {
                candidate.set(Attributes.BLOOD, 0);
                candidate.moveTo(Region.REMOVED);
            }
        }
        for (PlayerView player : game.view().players()) {
            player.reconcile();
            player.shuffle(player.crypt());
        }
        game.reconcile();
    }

    /**
     * Evaluates an integer attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default integer value
     * @return the evaluated integer {@link Value}
     */
    public Value<Integer> integerValue(String attribute, int defaultValue) {
        Value<Integer> evaluated = attributeEffectPipeline.evaluateInteger(attribute, defaultValue);
        if (Attributes.CAPACITY.equals(attribute)) {
            int permDelta = optionalInteger(Attributes.PERMANENT_CAPACITY_DELTA, 0);
            int baseCap = optionalInteger(Attributes.CAPACITY, 0);
            if (baseCap == 0) {
                baseCap = optionalCard().map(c -> {
                    String raw = c.get(Card.CAPACITY);
                    if (raw == null || raw.isBlank()) {
                        return 0;
                    }
                    try {
                        return Integer.parseInt(raw.trim());
                    } catch (NumberFormatException ignored) {
                        return 0;
                    }
                }).orElse(0);
            }
            if (permDelta != 0 && evaluated.value() > 0) {
                return evaluated.alter(Math.max(1, evaluated.value() + permDelta),
                        "Permanent capacity modifier (" + permDelta + ")");
            }
            if (baseCap > 0 && evaluated.value() < 1) {
                return evaluated.alter(1, "Minimum capacity 1");
            }
        }
        if (Attributes.STRENGTH.equals(attribute)) {
            int alvusiaBonus = game() != null && game().hasView(game().id())
                    ? net.vekn.vtes.cards.library.master.MasterShard1StubHelpersA
                    .alvusiaBurnedActionStrengthBonus(game(), this)
                    : 0;
            if (alvusiaBonus > 0) {
                evaluated = evaluated.alter(evaluated.value() + alvusiaBonus, "+" + alvusiaBonus + " strength from Alvusia");
            }
            if (optionalBoolean(Attributes.DEMDEMEH_CONVERTED_ALLY, false)
                    && optionalInteger(Attributes.LIFE, 0) >= 3) {
                return evaluated.alter(evaluated.value() + 1, "Demdemeh animal ally (+1 strength at 3+ life)");
            }
        }
        return evaluated;
    }

    /**
     * Evaluates an enum attribute through the modifier pipeline.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return the evaluated enum {@link Value}
     */
    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass) {
        return enumValue(attribute, enumClass, null);
    }

    /**
     * Evaluates an enum attribute through the modifier pipeline with a default
     * value.
     *
     * @param <E>          the enum type
     * @param attribute    the attribute name
     * @param enumClass    the enum class, must not be null
     * @param defaultValue default enum constant
     * @return the evaluated enum {@link Value}
     * @throws EngineInvalidArgumentException if {@code enumClass} is null
     */
    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass, E defaultValue) {
        if (Attributes.TITLE.equals(attribute)
                && !isContested()
                && (optionalBoolean(Attributes.CANNOT_RECEIVE_TITLE, false)
                || optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_RECEIVE_TITLE)))
                .orElse(false))) {
            return Value.of(defaultValue);
        }
        Value<E> evaluated = attributeEffectPipeline.evaluateEnum(attribute, enumClass, defaultValue);
        if (Attributes.TITLE.equals(attribute)
                && evaluated.value() instanceof net.vekn.vtes.enums.Title title
                && title.sect() != net.vekn.vtes.enums.Sect.INDEPENDENT
                && (type() == EntityType.MINION || optionalCard().map(Card::isVampire).orElse(false))) {
            // [LSJ 20060904]: A vampire whose sect was changed to one inappropriate for their title
            // loses the title's benefits while retaining TITLE/CITY until their sect is appropriate again.
            boolean hasAttachedSectOverride = attachedViews().stream()
                    .anyMatch(att -> att.providedAttributeEffects(this).stream()
                            .anyMatch(eff -> Attributes.SECT.equals(eff.attribute())
                                    && eff.appliesTo(Attributes.SECT, att, this)));
            String rawEntitySect = getEntity().get(Attributes.SECT);
            String printedSect = optionalCard().map(c -> c.get(Card.SECT)).orElse(null);
            boolean sectChangedFromPrinted = rawEntitySect != null && !rawEntitySect.isBlank()
                    && (printedSect == null || printedSect.isBlank()
                    || !rawEntitySect.equalsIgnoreCase(printedSect));
            if (hasAttachedSectOverride || sectChangedFromPrinted) {
                net.vekn.vtes.enums.Sect effectiveSect = attributeEffectPipeline
                        .evaluateEnum(Attributes.SECT, net.vekn.vtes.enums.Sect.class, null)
                        .value();
                if (effectiveSect != null && title.sect() != effectiveSect) {
                    return Value.of(defaultValue, "Title " + title + " inappropriate for sect " + effectiveSect);
                }
            }
        }
        return evaluated;
    }

    /**
     * Evaluates a boolean attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default boolean value
     * @return the evaluated boolean {@link Value}
     */
    public Value<Boolean> booleanValue(String attribute, boolean defaultValue) {
        return attributeEffectPipeline.evaluateBoolean(attribute, defaultValue);
    }

    /**
     * Returns the raw {@link Entity} backing this view.
     *
     * @return the entity
     */
    protected Entity getEntity() {
        return game.getEntity(entityId);
    }

    @Override
    public String get(String attribute) {
        Entity entity = getEntity();
        String entityValue = entity.get(attribute);
        if (entityValue != null) {
            return entityValue;
        }
        String cardId = entity.get(Attributes.CARD_ID);
        if (cardId != null && game != null && game.cards() != null) {
            Card card = game.cards().byId(cardId);
            if (card != null) {
                return card.get(attribute);
            }
        }
        return null;
    }

    /**
     * Resolves the static {@link Card} definition associated with this view's card
     * ID.
     *
     * @return the card definition
     */
    public Card card() {
        return game.cards().byId(cardId());
    }

    /**
     * Resolves and returns the optional static {@link Card} definition associated
     * with this view's card ID, if {@code cardId} is present.
     *
     * @return optional card definition
     */
    public Optional<Card> optionalCard() {
        if (game == null || game.cards() == null) {
            return Optional.empty();
        }
        return optionalString(Attributes.CARD_ID).map(game.cards()::byId);
    }

    GameActionAssigner gameActionAssigner() {
        return gameActionAssigner;
    }

    /**
     * Extension hook allowing subclasses to supply dynamically computed game actions
     * (beyond statically assigned actions in {@link #gameActionAssigner}).
     *
     * @return list of dynamic game action definitions, empty by default
     */
    protected List<GameActionDefinition> dynamicGameActions() {
        return List.of();
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * this view (including any subclass-provided {@link #dynamicGameActions()}).
     *
     * @return list of assigned game action definitions
     */
    public List<GameActionDefinition> gameActions() {
        List<GameActionDefinition> base = gameActionAssigner.gameActions();
        List<GameActionDefinition> extras = dynamicGameActions();
        if (extras.isEmpty()) {
            return base;
        }
        List<GameActionDefinition> extended = new ArrayList<>(base);
        extended.addAll(extras);
        return Collections.unmodifiableList(extended);
    }

    /**
     * Returns an unmodifiable list of assigned game action entries preserving their
     * originating provider entity UUID alongside each definition (including any
     * subclass-provided {@link #dynamicGameActions()}).
     *
     * @return list of provider-action entries assigned to this view
     */
    public List<GameActionMap.GameActionEntry> gameActionEntries() {
        List<GameActionMap.GameActionEntry> base = gameActionAssigner.gameActionEntries();
        List<GameActionDefinition> extras = dynamicGameActions();
        if (extras.isEmpty()) {
            return base;
        }
        List<GameActionMap.GameActionEntry> extended = new ArrayList<>(base);
        for (GameActionDefinition def : extras) {
            extended.add(new GameActionMap.GameActionEntry(id(), def));
        }
        return Collections.unmodifiableList(extended);
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * this view that are usable in the current game state.
     *
     * @return list of usable game action definitions
     */
    public List<GameActionDefinition> usableGameActions() {
        return gameActionAssigner.usableGameActions();
    }

    /**
     * Removes all game actions assigned to this view by the specified provider
     * entity UUID.
     *
     * @param providerId the UUID of the provider entity, must not be null
     * @throws EngineInvalidArgumentException if {@code providerId} is null
     */
    public void removeGameActionsFrom(UUID providerId) {
        gameActionAssigner.removeFrom(providerId);
    }

    /**
     * Synchronizes game actions provided by this view to eligible targets and
     * game actions received by this view from active in-play providers.
     */
    public void syncProvidedGameActions() {
        gameActionAssigner.syncProvided();
    }

    /**
     * Revokes all game actions provided by this view across all other views in
     * the game.
     */
    public void revokeProvidedGameActions() {
        gameActionAssigner.revokeProvided();
    }

    private boolean hasGameViews() {
        return game != null && game.views() != null;
    }

    private void markHostDirty() {
        attachedToId().ifPresent(hostId -> {
            if (hasGameViews() && game.views().anyMatch(v -> hostId.equals(v.id()))) {
                game.markDirty(hostId);
            }
        });
    }

    /**
     * Returns the list of standard/intrinsic game action definition identifiers
     * belonging directly to this view type even without a static {@link Card}
     * backing.
     * Subclasses such as {@link PlayerView} may override this hook.
     *
     * @return unmodifiable list of intrinsic game action IDs
     */
    protected List<String> intrinsicGameActionIds() {
        return List.of();
    }

    /**
     * Returns {@code true} if this view is eligible to receive game actions
     * provided
     * by in-play cards (an uncontested in-play entity or an active non-ousted
     * player).
     *
     * @return {@code true} if this view can receive provided game actions;
     * {@code false} otherwise
     */
    protected boolean canReceiveProvidedGameActions() {
        return (isInPlay() && !isContested())
                || (this instanceof PlayerView player && !player.isOusted());
    }

    /**
     * Synchronizes transient triggers originating from this view with
     * {@link GameView}.
     * Clears any stale triggers previously registered by this view and registers
     * all declared
     * card triggers whose {@link Attributes#EFFECT_LEVEL} and
     * {@link TriggerSubjectScope}
     * resolve cleanly while this entity is in an uncontested in-play region.
     */
    public void registerTriggers() {
        if (game == null || !game.hasView(game.id())) {
            return;
        }
        GameView gameView = game.view();
        gameView.removeTriggersBySource(entityId);
        boolean eligibleRegion = isInPlay()
                || isAnyContested()
                || optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED;
        if (!eligibleRegion) {
            return;
        }
        optionalCard().ifPresent(card -> registerCardTriggers(gameView, card));
        optionalMergedCard().ifPresent(mergedCard -> registerCardTriggers(gameView, mergedCard));
    }

    private void registerCardTriggers(GameView gameView, Card card) {
        String currentEffectLevel = get(Attributes.EFFECT_LEVEL);
        UUID controllerId = optionalId(Attributes.CONTROLLER).orElse(null);
        card.triggers(game).forEach(def -> {
            if (!def.registrationScope().matches(this)) {
                return;
            }
            if (def.effectLevel().isPresent()
                    && !def.effectLevel().get().equalsIgnoreCase(currentEffectLevel)) {
                return;
            }
            resolveTriggerSubjectId(def.subjectScope())
                    .ifPresent(subjectId -> gameView.registerTrigger(
                            Trigger.create(entityId, subjectId, controllerId, def)));
        });
    }

    private Optional<UUID> resolveTriggerSubjectId(TriggerSubjectScope scope) {
        return switch (scope) {
            case SELF -> Optional.of(entityId);
            case CONTROLLER -> Optional.of(optionalId(Attributes.CONTROLLER).orElse(entityId));
            case ATTACHED_HOST -> resolveValidTriggerHost().map(View::id);
            case ATTACHED_HOST_CONTROLLER -> resolveValidTriggerHost()
                    .flatMap(host -> host.optionalId(Attributes.CONTROLLER));
        };
    }

    private Optional<View> resolveValidTriggerHost() {
        return attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> host.isInPlay() && !host.isContested());
    }

    private void refreshAttachedTriggers() {
        if (game == null || !hasGameViews()) {
            return;
        }
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .toList()
                .forEach(View::registerTriggers);
    }

    private void onAttributeChanged(String attribute, String value) {
        if (Attributes.INDEX.equals(attribute)) {
            return;
        }
        if (Attributes.CARD_ID.equals(attribute)
                || Attributes.MERGED_CARD_ID.equals(attribute)
                || Attributes.REGION.equals(attribute)
                || Attributes.CONTESTED.equals(attribute)
                || Attributes.EFFECT_LEVEL.equals(attribute)) {
            gameActionAssigner.refreshAffected();
            registerTriggers();
            refreshAttachedTriggers();
            markHostDirty();
        } else if (Attributes.ATTACHED_TO.equals(attribute)) {
            if (value != null) {
                gameActionAssigner.assignProvided();
            } else {
                revokeProvidedGameActions();
            }
            registerTriggers();
        } else if (Attributes.CONTROLLER.equals(attribute)) {
            if (isInPlay() && !isContested()) {
                gameActionAssigner.refresh();
            }
            registerTriggers();
            refreshAttachedTriggers();
        } else if (Attributes.OUSTED.equals(attribute)) {
            registerTriggers();
        } else if (isInPlay() && !isContested()) {
            gameActionAssigner.refresh();
        }
    }

    private <T> T convert(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            throw TraceContext.of(this, "convert")
                    .argument("attribute", attribute)
                    .noSuchElement("Conversion failed for attribute '${attribute}'")
                    .build();
        }
        try {
            return converter.apply(raw);
        } catch (ValueFormatException e) {
            throw TraceContext.of(this, "convert")
                    .argument("attribute", attribute)
                    .invalidArgument("Conversion failed for attribute '${attribute}'")
                    .cause(e)
                    .build();
        }
    }

    private <T> Optional<T> convertOptional(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(converter.apply(raw));
        } catch (ValueFormatException e) {
            throw TraceContext.of(this, "convertOptional")
                    .argument("attribute", attribute)
                    .invalidArgument("Conversion failed for attribute '${attribute}'")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Retrieves a mandatory string attribute, throwing an exception if absent.
     *
     * @param attribute the attribute name
     * @return the string value
     * @throws EngineNoSuchElementException if absent
     */
    public String mandatoryString(String attribute) {
        return convert(attribute, Function.identity());
    }

    /**
     * Retrieves a mandatory integer attribute, throwing an exception if absent or
     * invalid.
     *
     * @param attribute the attribute name
     * @return the integer value
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if not an integer
     */
    public Integer mandatoryInteger(String attribute) {
        return convert(attribute, Conversions::toInteger);
    }

    /**
     * Retrieves a mandatory UUID attribute, throwing an exception if absent or
     * invalid.
     *
     * @param attribute the attribute name
     * @return the UUID value
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if not a UUID
     */
    public UUID mandatoryId(String attribute) {
        return convert(attribute, Conversions::toId);
    }

    /**
     * Retrieves a mandatory enum attribute, throwing an exception if absent or
     * invalid.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return the enum constant
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if invalid
     */
    public <E extends Enum<E>> E mandatoryEnum(String attribute, Class<E> enumClass) {
        return convert(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    /**
     * Retrieves a mandatory boolean attribute.
     *
     * @param attribute the attribute name
     * @return the boolean value
     * @throws EngineNoSuchElementException if absent
     */
    public Boolean mandatoryBoolean(String attribute) {
        return convert(attribute, Boolean::valueOf);
    }

    /**
     * Retrieves an optional string attribute directly from the underlying entity without
     * falling back to static {@link Card} metadata.
     *
     * @param attribute the attribute name
     * @return optional raw entity string value
     */
    public Optional<String> optionalEntityString(String attribute) {
        String raw = getEntity().get(attribute);
        return (raw == null || raw.isEmpty()) ? Optional.empty() : Optional.of(raw);
    }

    /**
     * Retrieves an optional string attribute.
     *
     * @param attribute the attribute name
     * @return optional string value
     */
    public Optional<String> optionalString(String attribute) {
        return convertOptional(attribute, Function.identity());
    }

    /**
     * Retrieves an optional integer attribute.
     *
     * @param attribute the attribute name
     * @return optional integer value
     */
    public Optional<Integer> optionalInteger(String attribute) {
        return convertOptional(attribute, Conversions::toInteger);
    }

    /**
     * Retrieves an optional UUID attribute.
     *
     * @param attribute the attribute name
     * @return optional UUID value
     */
    public Optional<UUID> optionalId(String attribute) {
        return convertOptional(attribute, Conversions::toId);
    }

    /**
     * Retrieves an optional enum attribute.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return optional enum value
     */
    public <E extends Enum<E>> Optional<E> optionalEnum(String attribute, Class<E> enumClass) {
        return convertOptional(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    /**
     * Retrieves an optional boolean attribute.
     *
     * @param attribute the attribute name
     * @return optional boolean value
     */
    public Optional<Boolean> optionalBoolean(String attribute) {
        return convertOptional(attribute, Conversions::toBoolean);
    }

    /**
     * Retrieves an optional string attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default value
     * @return the string value or default
     */
    public String optionalString(String attribute, String defaultValue) {
        return optionalString(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional integer attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default integer value
     * @return the integer value or default
     */
    public Integer optionalInteger(String attribute, int defaultValue) {
        return optionalInteger(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional UUID attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default UUID
     * @return the UUID value or default
     */
    public UUID optionalId(String attribute, UUID defaultValue) {
        return optionalId(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional enum attribute with a fallback default.
     *
     * @param <E>          the enum type
     * @param attribute    the attribute name
     * @param enumClass    the enum class
     * @param defaultValue default enum value
     * @return the enum value or default
     */
    public <E extends Enum<E>> E optionalEnum(String attribute, Class<E> enumClass, E defaultValue) {
        return optionalEnum(attribute, enumClass).orElse(defaultValue);
    }

    /**
     * Retrieves an optional boolean attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default boolean value
     * @return the boolean value or default
     */
    public Boolean optionalBoolean(String attribute, boolean defaultValue) {
        return optionalBoolean(attribute).orElse(defaultValue);
    }

    /**
     * Returns whether this view's default once-per-turn usage slot has already been consumed this turn.
     *
     * @return {@code true} if marked used this turn
     */
    public boolean isUsedThisTurn() {
        return isUsedThisTurn(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-turn usage {@code key} has already been consumed on this view this turn.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used this turn
     */
    public boolean isUsedThisTurn(String key) {
        String normalized = validateUsageKey(key);
        return containsUsageToken(optionalString(Attributes.USED_THIS_TURN).orElse(""), normalized);
    }

    /**
     * Marks this view's default once-per-turn usage slot as consumed for the current turn.
     */
    public void markUsedThisTurn() {
        markUsedThisTurn(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-turn usage {@code key} as consumed on this view for the current turn.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedThisTurn(String key) {
        String normalized = validateUsageKey(key);
        String existing = optionalString(Attributes.USED_THIS_TURN).orElse("");
        if (containsUsageToken(existing, normalized)) {
            return;
        }
        set(Attributes.USED_THIS_TURN, existing.isEmpty() ? normalized : existing + "," + normalized);
    }

    /**
     * Sets a self-describing temporary marker to {@code value}.
     *
     * @param key   typed marker key encoding its expiration lifetime, must not be null
     * @param value string value to set, or {@code null} to clear
     */
    public void setMarker(MarkerKey key, String value) {
        set(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), value);
    }

    /**
     * Sets a self-describing temporary boolean marker.
     *
     * @param key   typed marker key encoding its expiration lifetime, must not be null
     * @param value boolean value to set
     */
    public void setMarker(MarkerKey key, boolean value) {
        set(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), value);
    }

    /**
     * Sets a self-describing temporary integer marker.
     *
     * @param key   typed marker key encoding its expiration lifetime, must not be null
     * @param value integer value to set
     */
    public void setMarker(MarkerKey key, int value) {
        set(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), value);
    }

    /**
     * Sets a self-describing temporary UUID marker.
     *
     * @param key   typed marker key encoding its expiration lifetime, must not be null
     * @param value UUID value to set, or {@code null} to clear
     */
    public void setMarker(MarkerKey key, UUID value) {
        set(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), value);
    }

    /**
     * Clears a self-describing temporary marker from this view.
     *
     * @param key typed marker key, must not be null
     */
    public void clearMarker(MarkerKey key) {
        set(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), (String) null);
    }

    /**
     * Reads a self-describing temporary string marker.
     *
     * @param key typed marker key, must not be null
     * @return optional string value
     */
    public Optional<String> markerString(MarkerKey key) {
        return optionalString(Objects.requireNonNull(key, "MarkerKey is null").attributeKey());
    }

    /**
     * Reads a self-describing temporary boolean marker with a fallback default.
     *
     * @param key          typed marker key, must not be null
     * @param defaultValue fallback value when absent
     * @return boolean value
     */
    public boolean markerBoolean(MarkerKey key, boolean defaultValue) {
        return optionalBoolean(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), defaultValue);
    }

    /**
     * Reads a self-describing temporary integer marker with a fallback default.
     *
     * @param key          typed marker key, must not be null
     * @param defaultValue fallback value when absent
     * @return integer value
     */
    public int markerInteger(MarkerKey key, int defaultValue) {
        return optionalInteger(Objects.requireNonNull(key, "MarkerKey is null").attributeKey(), defaultValue);
    }

    /**
     * Reads a self-describing temporary UUID marker.
     *
     * @param key typed marker key, must not be null
     * @return optional UUID value
     */
    public Optional<UUID> markerId(MarkerKey key) {
        return optionalId(Objects.requireNonNull(key, "MarkerKey is null").attributeKey());
    }

    /**
     * Clears all once-per-turn usage markers on this view.
     */
    public void clearUsedThisTurn() {
        set(Attributes.USED_THIS_TURN, (String) null);
    }

    /**
     * Returns whether this view's default once-per-game-round usage slot was consumed in the current round.
     *
     * @return {@code true} if marked used in the current game round
     */
    public boolean isUsedInRound() {
        return isUsedInRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-game-round usage {@code key} was consumed in the current round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current game round
     */
    public boolean isUsedInRound(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_ROUND, currentRoundStamp(), key);
    }

    /**
     * Marks this view's default once-per-game-round usage slot as consumed in the current round.
     */
    public void markUsedInRound() {
        markUsedInRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-game-round usage {@code key} as consumed in the current round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInRound(String key) {
        markScopedUsage(Attributes.USED_IN_ROUND, currentRoundStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-action usage slot was consumed in the current action.
     *
     * @return {@code true} if marked used in the current action
     */
    public boolean isUsedInAction() {
        return isUsedInAction(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-action usage {@code key} was consumed in the current action.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current action
     */
    public boolean isUsedInAction(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_ACTION, currentActionStamp(), key);
    }

    /**
     * Marks this view's default once-per-action usage slot as consumed in the current action.
     */
    public void markUsedInAction() {
        markUsedInAction(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-action usage {@code key} as consumed in the current action.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInAction(String key) {
        markScopedUsage(Attributes.USED_IN_ACTION, currentActionStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-combat usage slot was consumed in the current combat.
     *
     * @return {@code true} if marked used in the current combat
     */
    public boolean isUsedInCombat() {
        return isUsedInCombat(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-combat usage {@code key} was consumed in the current combat.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current combat
     */
    public boolean isUsedInCombat(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_COMBAT, currentCombatStamp(), key);
    }

    /**
     * Marks this view's default once-per-combat usage slot as consumed in the current combat.
     */
    public void markUsedInCombat() {
        markUsedInCombat(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-combat usage {@code key} as consumed in the current combat.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInCombat(String key) {
        markScopedUsage(Attributes.USED_IN_COMBAT, currentCombatStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-combat-round usage slot was consumed in the current combat round.
     *
     * @return {@code true} if marked used in the current combat round
     */
    public boolean isUsedInCombatRound() {
        return isUsedInCombatRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-combat-round usage {@code key} was consumed in the current combat round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current combat round
     */
    public boolean isUsedInCombatRound(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_COMBAT_ROUND, currentCombatRoundStamp(), key);
    }

    /**
     * Marks this view's default once-per-combat-round usage slot as consumed in the current combat round.
     */
    public void markUsedInCombatRound() {
        markUsedInCombatRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-combat-round usage {@code key} as consumed in the current combat round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInCombatRound(String key) {
        markScopedUsage(Attributes.USED_IN_COMBAT_ROUND, currentCombatRoundStamp(), key);
    }

    private String currentRoundStamp() {
        return String.valueOf(game.view().optionalInteger(Attributes.ROUND, 1));
    }

    private String currentActionStamp() {
        if (this instanceof ActionView av) {
            return av.id().toString();
        }
        return game.view().currentAction().map(a -> a.id().toString()).orElse(null);
    }

    private CombatView resolveActiveCombat() {
        if (this instanceof CombatView cv) {
            return cv;
        }
        return game.view().currentCombat().orElse(null);
    }

    private String currentCombatStamp() {
        CombatView combat = resolveActiveCombat();
        return combat == null ? null : combat.id().toString();
    }

    private String currentCombatRoundStamp() {
        CombatView combat = resolveActiveCombat();
        return combat == null ? null : combat.id() + ":" + combat.round();
    }

    private boolean isScopedUsageMarked(String attribute, String stamp, String key) {
        String normalized = validateUsageKey(key);
        if (stamp == null) {
            return false;
        }
        String raw = optionalString(attribute).orElse("");
        String prefix = stamp + "|";
        if (!raw.startsWith(prefix)) {
            return false;
        }
        return containsUsageToken(raw.substring(prefix.length()), normalized);
    }

    private void markScopedUsage(String attribute, String stamp, String key) {
        String normalized = validateUsageKey(key);
        if (stamp == null) {
            return;
        }
        String raw = optionalString(attribute).orElse("");
        String prefix = stamp + "|";
        if (!raw.startsWith(prefix)) {
            set(attribute, prefix + normalized);
            return;
        }
        String existingKeys = raw.substring(prefix.length());
        if (containsUsageToken(existingKeys, normalized)) {
            return;
        }
        set(attribute, existingKeys.isEmpty() ? prefix + normalized : raw + "," + normalized);
    }

    private static boolean containsUsageToken(String csv, String token) {
        if (csv == null || csv.isEmpty()) {
            return false;
        }
        for (String part : csv.split(",")) {
            if (token.equals(part)) {
                return true;
            }
        }
        return false;
    }

    private String validateUsageKey(String key) {
        boolean valid = key != null && !key.isBlank() && key.indexOf(',') < 0 && key.indexOf('|') < 0;
        TraceContext.of(this, "validateUsageKey").require(() -> valid, "Invalid usage key: " + key);
        return key;
    }

    /**
     * Returns {@code true} if this view is in play, not contested (nor attached to a contested
     * host), and not permanently suppressed.
     *
     * @return {@code true} when this view is an active in-play entity
     */
    public boolean isActiveInPlay() {
        return isInPlay()
                && !isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, this);
    }

    /**
     * Returns {@code true} if this view is active in play and currently unlocked.
     *
     * @return {@code true} when active in play and unlocked
     */
    public boolean isActiveUnlocked() {
        return isActiveInPlay() && !optionalBoolean(Attributes.LOCKED, false);
    }

    /**
     * Returns {@code true} if this view is active in play and controlled by {@code playerId}.
     *
     * @param playerId controller UUID, may be {@code null}
     * @return {@code true} when active in play and controlled by {@code playerId}
     */
    public boolean isActiveControlledBy(UUID playerId) {
        return playerId != null && isActiveInPlay() && isControlledBy(playerId);
    }

    /**
     * Returns {@code true} if this view is active in play, unlocked, and controlled by
     * {@code playerId}.
     *
     * @param playerId controller UUID, may be {@code null}
     * @return {@code true} when active in play, unlocked, and controlled by {@code playerId}
     */
    public boolean isActiveUnlockedControlledBy(UUID playerId) {
        return playerId != null && isActiveUnlocked() && isControlledBy(playerId);
    }

    /**
     * Returns an unmodifiable list of attached views that are currently active in play.
     *
     * @return active attached views
     */
    public List<View> activeAttachedViews() {
        return attachedViews.stream().filter(View::isActiveInPlay).toList();
    }

    /**
     * Returns {@code true} if this view has an active attached card with {@code cardId}.
     *
     * @param cardId KRCG card ID to match, may be {@code null}
     * @return {@code true} when a matching active attached card is present
     */
    public boolean hasActiveAttachedCard(String cardId) {
        return cardId != null && attachedViews.stream().anyMatch(v -> v.isActiveInPlay() && v.hasCardId(cardId));
    }

    /**
     * Returns the static {@link Card} definitions active on this view: its primary card plus its
     * distinct merged base card (if merged), in that order.
     *
     * @return immutable list of 0, 1, or 2 effective card definitions
     */
    public List<Card> effectiveCards() {
        Card primary = optionalCard().orElse(null);
        Card merged = optionalMergedCard().orElse(null);
        if (primary == null) {
            return merged != null ? List.of(merged) : List.of();
        }
        if (merged == null || merged.id().equals(primary.id())) {
            return List.of(primary);
        }
        return List.of(primary, merged);
    }

    /**
     * Returns the optional {@link Region} of this entity.
     *
     * @return optional region
     */
    public Optional<Region> optionalRegion() {
        return Optional.ofNullable(optionalEnum(Attributes.REGION, Region.class, null));
    }

    /**
     * Returns {@code true} if this entity's {@link Attributes#REGION} equals {@code region}.
     *
     * @param region target region, may be {@code null}
     * @return {@code true} if in {@code region}
     */
    public boolean isInRegion(Region region) {
        return region != null && optionalEnum(Attributes.REGION, Region.class, null) == region;
    }

    /**
     * Returns {@code true} if this entity is in {@link Region#READY}.
     *
     * @return {@code true} if in the ready region
     */
    public boolean isInReadyRegion() {
        return isInRegion(Region.READY);
    }

    /**
     * Returns {@code true} if this entity is in {@link Region#TORPOR}.
     *
     * @return {@code true} if in torpor
     */
    public boolean isInTorpor() {
        return isInRegion(Region.TORPOR);
    }

    /**
     * Returns the optional {@link Attributes#CARD_ID} string on this entity.
     *
     * @return optional card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns {@code true} if this entity's {@link Attributes#CARD_ID} equals {@code cardId}.
     *
     * @param cardId expected KRCG card ID, may be {@code null}
     * @return {@code true} when matching
     */
    public boolean hasCardId(String cardId) {
        return cardId != null && cardId.equals(optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Returns the optional {@link Attributes#CONTROLLER} UUID on this entity.
     *
     * @return optional controller UUID
     */
    public Optional<UUID> optionalControllerId() {
        return optionalId(Attributes.CONTROLLER);
    }

    /**
     * Returns {@code true} if this entity is controlled by {@code playerId}.
     *
     * @param playerId player UUID, may be {@code null}
     * @return {@code true} when controlled by {@code playerId}
     */
    public boolean isControlledBy(UUID playerId) {
        return playerId != null && playerId.equals(optionalId(Attributes.CONTROLLER).orElse(null));
    }

    /**
     * Returns the evaluated {@link Attributes#CAPACITY} of this entity, defaulting to {@code 0}.
     *
     * @return evaluated capacity
     */
    public int capacity() {
        return integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Marks this entity as locked ({@link Attributes#LOCKED} = {@code true}).
     */
    public void lock() {
        set(Attributes.LOCKED, true);
    }

    /**
     * Marks this entity as unlocked ({@link Attributes#LOCKED} = {@code false}).
     */
    public void unlock() {
        set(Attributes.LOCKED, false);
    }

    /**
     * Parses a comma-separated UUID list stored in {@code attribute}.
     *
     * @param attribute attribute name
     * @return immutable list of UUIDs
     */
    public List<UUID> uuidList(String attribute) {
        return UuidCsv.parseList(optionalString(attribute).orElse(null));
    }

    /**
     * Stores a comma-separated UUID list in {@code attribute} (clears the attribute when empty).
     *
     * @param attribute attribute name
     * @param ids       UUID collection to store
     */
    public void setUuidList(String attribute, Collection<UUID> ids) {
        set(attribute, UuidCsv.encodeOrNull(ids));
    }

    /**
     * Appends {@code id} to the comma-separated UUID list stored in {@code attribute} if not
     * already present.
     *
     * @param attribute attribute name
     * @param id        UUID to add, ignored if {@code null}
     */
    public void addUuidToList(String attribute, UUID id) {
        if (id != null) {
            set(attribute, UuidCsv.appendUnique(optionalString(attribute).orElse(null), id));
        }
    }

    /**
     * Parses a {@code key=int} CSV map stored in {@code attribute}.
     *
     * @param attribute attribute name
     * @return mutable ordered map of parsed entries
     */
    public Map<String, Integer> intMap(String attribute) {
        return UuidCsv.parseIntMap(optionalString(attribute).orElse(null));
    }

    /**
     * Stores a {@code key=int} CSV map in {@code attribute} (clears the attribute when empty).
     *
     * @param attribute attribute name
     * @param map       map to serialize
     */
    public void setIntMap(String attribute, Map<String, Integer> map) {
        set(attribute, UuidCsv.encodeIntMap(map));
    }

    /**
     * Adjusts {@code key} inside the {@code key=int} CSV map stored in {@code attribute} by
     * {@code delta}, removing the key when the resulting value is {@code 0}.
     *
     * @param attribute attribute name
     * @param key       entry key
     * @param delta     signed delta
     * @return updated value for {@code key}
     */
    public int incrementIntMap(String attribute, String key, int delta) {
        Map<String, Integer> map = intMap(attribute);
        int updated = map.getOrDefault(key, 0) + delta;
        if (updated == 0) {
            map.remove(key);
        } else {
            map.put(key, updated);
        }
        setIntMap(attribute, map);
        return updated;
    }

    /**
     * Returns {@code true} if this card is stored out-of-play with a "play as if from hand" marker
     * (Hukros, Fleshforge, Erciyes Fragments, or Gift of Proteus).
     *
     * @return {@code true} when marked as a stored play-from-hand card
     */
    public boolean isStoredPlayFromHandCard() {
        return optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)
                || optionalBoolean(Attributes.FLESHFORGE_STORED_CARD, false)
                || optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                || optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false);
    }

    /**
     * Resolves a mandatory static definition referenced by string ID in {@code attribute},
     * failing fast with {@link EngineNoSuchElementException} if blank or missing from the
     * repository.
     *
     * @param <T>       definition type
     * @param attribute entity attribute holding the definition ID
     * @param typeName  human-readable definition type label for error reporting
     * @param lookup    repository lookup function (expected to throw {@link NoSuchElementException}
     *                  when absent)
     * @return resolved static definition
     */
    protected <T> T resolveMandatoryDefinition(
            String attribute, String typeName, Function<String, T> lookup) {
        String defId = mandatoryString(attribute);
        TraceContext context = TraceContext.of(this, "resolveDefinition")
                .argument("definitionId", defId);
        if (defId.isBlank()) {
            throw context.noSuchElement(typeName + " ID attribute is blank").build();
        }
        try {
            return lookup.apply(defId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement(typeName + " '${definitionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Asserts that the underlying entity matches the expected entity type for this
     * view subclass.
     *
     * @return {@code true} if type assertion succeeds; {@code false} otherwise
     */
    protected abstract boolean typeAssert();

    /**
     * Reconciles transient view references and attached views from current game
     * state.
     */
    public void reconcile() {
        TraceContext context = TraceContext.of(this, "reconcile").enter();
        attachedViews.clear();
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .forEach(attachedViews::add);
        gameActionAssigner.refresh();
        registerTriggers();
        context.leave();
    }
}
