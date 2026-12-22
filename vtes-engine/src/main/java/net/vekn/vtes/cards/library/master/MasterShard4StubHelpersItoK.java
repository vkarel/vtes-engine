package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerRegistrationScope;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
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
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Standalone I–K Master card implementations and audit remediations for
 * {@link MasterCardsItoO} ({@code 100951 Illegal Search and Seizure} through
 * {@code 101068 Kumpania}).
 * <p>
 * Covers all 26 I–K Master cards (#1–#26 in the Master Shard 4 audit):
 * {@code 100951}, {@code 100967}, {@code 100968}, {@code 100969}, {@code 100975},
 * {@code 100976}, {@code 100979}, {@code 100984}, {@code 100985}, {@code 100993},
 * {@code 100996}, {@code 100997}, {@code 101000}, {@code 101012}, {@code 101013},
 * {@code 101019}, {@code 101024}, {@code 101030}, {@code 101036}, {@code 101042},
 * {@code 101048}, {@code 101054}, {@code 101059}, {@code 101060}, {@code 101067},
 * and {@code 101068}.
 */
public final class MasterShard4StubHelpersItoK {

    private static final String CLAN_AKUNANSE = "Akunanse";
    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_ISHTARRI = "Ishtarri";
    private static final String CLAN_MALKAVIAN_ANTITRIBU = "Malkavian antitribu";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_PANDER = "Pander";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TREMERE_ANTITRIBU = MasterCardHelpers.CLAN_TREMERE_ANTITRIBU;
    private static final String CLAN_VENTRUE = MasterCardHelpers.CLAN_VENTRUE;

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String MODE_BLEED = "BLEED";
    private static final String MODE_BURN_BLOOD = "BURN_BLOOD";
    private static final String MODE_MOVE = "MOVE";
    private static final String MODE_STRENGTH = "STRENGTH";
    private static final String OPT_NO = "NO";
    private static final String OPT_YES = "YES";
    private static final String KSG_PAID_KEY = "ksg_paid";
    private static final String JOSEPH_CHOOSE_KEY = "choose_pander";
    private static final String JOSEPH_RUSH_KEY = "rush_used";

    private MasterShard4StubHelpersItoK() {
    }

    /**
     * Builds {@code Illegal Search and Seizure} ({@code 100951}): burn a weapon whose effective
     * pool cost exceeds 2 ({@code [ANK 20181215]} / {@code [LSJ 20080125]}) or that inflicts
     * aggravated damage or more than 3 damage on a regular strike ({@code [RTR 19980623]}); the
     * bearer takes 1 unpreventable damage (using {@code LIFE} for allies/Imbued).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder illegalSearchAndSeizure(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Illegal Search and Seizure")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !heavyWeaponsInPlay(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a weapon to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> heavyWeaponsInPlay(av.game()).stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findViewSafe(game, cid))
                                    .filter(w -> isHeavyWeaponInPlay(game, w))
                                    .ifPresent(w -> {
                                        Optional<View> bearer = w.attachedTo()
                                                .filter(b -> b.isInPlay() && !b.isAnyContested());
                                        StandardGameActions.burnPermanentToAshHeap(game, w);
                                        bearer.filter(b -> b.isInPlay() && !b.isAnyContested())
                                                .ifPresent(b -> MasterCardHelpers.applyUnpreventableDamage(
                                                        game, b, 1));
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code In Memory of the Two Lands} ({@code 100967}): unique master using
     * {@link Attributes#COUNTERS}; enters play with 1 counter for each Ministry and mummy you
     * control; during an action, burn 1 counter to give a mummy you control {@code +1 bleed}
     * (only during a pre-resolution bleed action by that acting mummy per {@code [ANK 20231124]} /
     * {@code [LSJ 19970718]}) or {@code +1 strength} (persisted on the action so burning the last
     * counter preserves the strength bonus); burns when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inMemoryOfTheTwoLands(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("In Memory of the Two Lands")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .usesCounters()
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_empty")
                        .name("In Memory of the Two Lands: Burn When Out of Counters")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src)
                                        && src.optionalInteger(Attributes.COUNTERS, 0) <= 0)
                                .ifPresent(src -> {
                                    src.set(Attributes.COUNTERS, (String) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int count = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && v.isInPlay()
                                            && !v.isAnyContested()
                                            && (vampireOfClan(Clan.MINISTRY).test(game, v) || isMummy(v)))
                                    .count();
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().or(av::subject).ifPresent(card -> {
                                if (count <= 0) {
                                    card.set(Attributes.COUNTERS, (String) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.COUNTERS, count);
                                }
                            });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":buff")
                        .name("In Memory of the Two Lands: Burn Counter for Mummy +1 Bleed or +1 Strength")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard4StubHelpersItoK::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && !controlledInPlayMummies(game, player.id()).isEmpty())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose +1 bleed or +1 strength")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    if (isPreResolutionBleedByControlledMummy(av.game(), av.controllerId())) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(MODE_BLEED, "+1 bleed"));
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem(MODE_STRENGTH, "+1 strength"));
                                    return opts;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a mummy you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    String mode = av.optionalString(Attributes.OPTION)
                                            .orElse(MODE_STRENGTH)
                                            .toUpperCase(Locale.ROOT);
                                    if (MODE_BLEED.equals(mode)) {
                                        return preResolutionBleedActingMummy(av.game(), av.controllerId())
                                                .map(v -> List.of(v.id()))
                                                .orElse(List.of());
                                    }
                                    return controlledInPlayMummies(av.game(), av.controllerId());
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            int rem = card.optionalInteger(Attributes.COUNTERS, 0);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (rem <= 0
                                    || action == null
                                    || !isActiveInPlayPermanent(game, card)
                                    || !ctrlId.equals(card.controllerId())) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && ctrlId.equals(v.controllerId())
                                            && isMummy(v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            String mode = av.optionalString(Attributes.OPTION)
                                    .orElse(MODE_STRENGTH)
                                    .toUpperCase(Locale.ROOT);
                            if (MODE_BLEED.equals(mode)) {
                                if (!isPreResolutionBleedState(action)
                                        || !target.id().equals(action.actingMinionId())) {
                                    return;
                                }
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            } else {
                                action.addActionStrengthBonus(target.id(), 1);
                            }
                            if (rem - 1 <= 0) {
                                card.set(Attributes.COUNTERS, (String) null);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, rem - 1);
                            }
                        })));
    }

    /**
     * Builds {@code Inbase Discotek, Frankfurt} ({@code 100968}): unique location, cost 2 pool;
     * triggers on {@code HUNT_BLOOD_GAINED} when a vampire successfully hunts ({@code huntBloodGained > 0}
     * per {@code [LSJ 20050720-2]} and {@code [RTR 20030519]}), opening an optional follow-up
     * prompt ({@code 100968:add_blood}) to lock this location and give that hunter {@code +1 blood}
     * from the blood bank (capped at capacity).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inbaseDiscotekFrankfurt(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String promptId = id + ":add_blood";
        GameActionDefinition addBloodPrompt = GameActionDefinitionBuilder.create(promptId)
                .name("Inbase Discotek, Frankfurt: Lock to Add 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Inbase Discotek, Frankfurt for +1 blood")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_YES,
                                        "Lock Inbase Discotek, Frankfurt (+1 blood)"),
                                new ArgumentPromptSpec.OptionItem(OPT_NO, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OPT_NO).trim();
                    if (!OPT_YES.equalsIgnoreCase(choice)) {
                        return;
                    }
                    UUID ctrlId = av.controllerId();
                    View loc = av.provider()
                            .or(() -> av.optionalId(Attributes.SOURCE_CARD)
                                    .flatMap(cid -> findViewSafe(game, cid)))
                            .orElse(null);
                    View hunter = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(hid -> findViewSafe(game, hid))
                            .orElse(null);
                    if (!isActiveUnlockedControlledBy(game, loc, ctrlId)
                            || hunter == null
                            || !hunter.isInPlay()
                            || hunter.isAnyContested()
                            || !isVampire().test(game, hunter)) {
                        return;
                    }
                    loc.set(Attributes.LOCKED, true);
                    StandardGameActions.gainBloodCapped(hunter, 1);
                })
                .build();

        return CardBuilder.create(id)
                .name("Inbase Discotek, Frankfurt")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(addBloodPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":hunt_trigger")
                        .name("Inbase Discotek, Frankfurt: Optional +1 Blood on Successful Hunt")
                        .onHuntBloodGained()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            if (context.huntBloodGained() <= 0) {
                                return;
                            }
                            UUID hunterId = context.subjectId();
                            if (hunterId == null || !game.hasView(hunterId)) {
                                return;
                            }
                            View hunter = game.getView(hunterId);
                            if (!hunter.isInPlay()
                                    || hunter.isAnyContested()
                                    || !isVampire().test(game, hunter)) {
                                return;
                            }
                            trigger.source(game)
                                    .filter(loc -> isActiveInPlayPermanent(game, loc)
                                            && !loc.optionalBoolean(Attributes.LOCKED, false))
                                    .ifPresent(loc -> {
                                        UUID ctrlId = loc.controllerId();
                                        if (ctrlId == null || !game.hasView(ctrlId)) {
                                            return;
                                        }
                                        PlayerView ctrl = game.view().player(ctrlId);
                                        if (ctrl == null || ctrl.isOusted()) {
                                            return;
                                        }
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                promptId,
                                                ctrlId,
                                                ctrlId,
                                                context.actionViewId().orElse(null),
                                                Map.of(
                                                        Attributes.PROVIDER, loc.id().toString(),
                                                        Attributes.SOURCE_CARD, loc.id().toString(),
                                                        Attributes.TARGET_MINION, hunter.id().toString()));
                                    });
                        }));
    }

    /**
     * Builds {@code Inceptor} ({@code 100969}): unique master; put on a vampire of capacity 1 and
     * put three cards from your hand, ash heap, or library on this card face up but out of play
     * ({@link Region#REMOVED}); that vampire may play other copies of those cards as though they
     * had the required Discipline at superior (wired via {@link Attributes#INCEPTOR_CARDS} in
     * {@link CardRequirements}). If {@code Inceptor} leaves play, the cards on it are burned
     * ({@code [LSJ 20021128]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inceptor(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> capOneVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && MasterCardHelpers.capacityOf(v) == 1;

        return CardBuilder.create(id)
                .name("Inceptor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Inceptor: Burn Imprinted Cards on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(inceptor -> {
                            inceptor.set(Attributes.INCEPTOR_CARDS, (String) null);
                            for (View att : List.copyOf(inceptor.attachedViews())) {
                                if (att.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED) {
                                    inceptor.detachView(att);
                                    burnOutOfPlayCardToOwnerAshHeap(game, att);
                                }
                            }
                            game.reconcile();
                        })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> capOneVampire.test(game, v))
                                && eligibleInceptorImprintCards(game, player.id(),
                                        provider != null ? provider.id() : null).size() >= 3)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire of capacity 1 to receive Inceptor")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> capOneVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 3 cards from your hand, ash heap, or library to put on Inceptor")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.ASH_HEAP, Region.LIBRARY)
                                .selections(3, 3)
                                .candidates(av -> {
                                    UUID excludeId = av.provider()
                                            .or(av::subject)
                                            .map(View::id)
                                            .orElse(null);
                                    return eligibleInceptorImprintCards(av.game(), av.controllerId(), excludeId);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            UUID selfId = av.provider().or(av::subject).map(View::id).orElse(null);
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> capOneVampire.test(game, v))
                                    .orElse(null);
                            List<CardView> chosen = resolveValidInceptorCards(game, ctrl, selfId,
                                    av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            if (host == null || chosen.size() < 3) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            View inceptor = av.provider().or(av::subject).orElse(null);
                            if (inceptor == null || !inceptor.isInPlay()) {
                                return;
                            }
                            boolean tookFromLibrary = false;
                            List<String> cardDefIds = new ArrayList<>(3);
                            for (int i = 0; i < 3; i++) {
                                CardView imprinted = chosen.get(i);
                                if (imprinted.optionalEnum(Attributes.REGION, Region.class, null)
                                        == Region.LIBRARY) {
                                    tookFromLibrary = true;
                                }
                                imprinted.moveTo(Region.REMOVED);
                                imprinted.set(Attributes.CONTROLLER, ctrl.id());
                                inceptor.attachView(imprinted);
                                imprinted.optionalString(Attributes.CARD_ID).ifPresent(cardDefIds::add);
                            }
                            inceptor.set(Attributes.INCEPTOR_CARDS, String.join(",", cardDefIds));
                            if (tookFromLibrary) {
                                ctrl.shuffle(ctrl.library());
                            }
                            ctrl.reconcile();
                            inceptor.syncProvidedGameActions();
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Infamous Insurgent} ({@code 100975}): unique master; put on a ready or torpor
     * Red List Anarch vampire (evaluated without play-as-sect aliases per {@code [ANK 20220718]});
     * grants Infernal, Bahari, and {@code +2 votes} via non-mutating attribute effects; once per
     * turn during that vampire's minion phase (without locking this card), their controller may
     * unlock a ready Anarch they control ({@code [ANK 20210309-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infamousInsurgent(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isRedList().test(game, v)
                && CardRequirements.evaluateWithoutPlayAsAliases(() -> hasSect(Sect.ANARCH).test(game, v));

        return CardBuilder.create(id)
                .name("Infamous Insurgent")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(Card.INFERNAL, "Infamous Insurgent (Infernal)"))
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(Attributes.BAHARI, "Infamous Insurgent (Bahari)"))
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 2, "Infamous Insurgent (+2 votes)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Red List Anarch vampire to receive Infamous Insurgent")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Infamous Insurgent: Unlock a Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                inPhase(Phase.MINION),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard4StubHelpersItoK::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView player
                                && hostControlledBy(provider, player.id())
                                && !lockedReadyControlledAnarchs(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked ready Anarch you control to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> lockedReadyControlledAnarchs(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.isUsedThisTurn()
                                    || !hostControlledBy(card, ctrlId)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isLockedReadyControlledAnarch(game, ctrlId, v))
                                    .ifPresent(v -> {
                                        card.markUsedThisTurn();
                                        v.set(Attributes.LOCKED, false);
                                    });
                        })));
    }

    /**
     * Builds {@code Infamous Warlock} ({@code 100976}): master; put on a titled Tremere antitribu
     * (ready or torpor, evaluated without play-as-title aliases); attached vampire cannot cast
     * votes or ballots (via {@link Attributes#CANNOT_CAST_VOTES_OR_BALLOTS} attribute effect).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infamousWarlock(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.TREMERE_ANTITRIBU).test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && CardRequirements.evaluateWithoutPlayAsAliases(() -> isTitled().test(game, v));

        return CardBuilder.create(id)
                .name("Infamous Warlock")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, "Infamous Warlock"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a titled Tremere antitribu to receive Infamous Warlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Infernal Pact} ({@code 100979}): Tremere antitribu unique master, cost 1 pool;
     * put on a Tremere antitribu you control and choose a Discipline stored in
     * {@link Attributes#INFERNAL_PACT_DISCIPLINE}; that vampire can play cards requiring that
     * Discipline as though they have it at superior without actually possessing the Discipline
     * ({@code [LSJ 19980303]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infernalPact(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && vampireOfClan(Clan.TREMERE_ANTITRIBU).test(game, v);

        return CardBuilder.create(id)
                .name("Infernal Pact")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_TREMERE_ANTITRIBU)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(controlsReadyClan(Clan.TREMERE_ANTITRIBU))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tremere antitribu you control to receive Infernal Pact")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose a Discipline")
                                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                                .build())
                        .evaluate((game, av) -> {
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && validHost.test(game, v))
                                    .orElse(null);
                            String discipline = av.optionalString(Attributes.OPTION).orElse("").trim();
                            if (host == null || discipline.isBlank()) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            av.provider().or(av::subject).ifPresent(card -> {
                                card.set(Attributes.INFERNAL_PACT_DISCIPLINE, discipline);
                                card.set(Attributes.OPTION, discipline);
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Information Highway} ({@code 100984}): unique location granting
     * {@code +2 transfers}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder informationHighway(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Information Highway")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2)
                .gameAction(StandardGameActions.locationPlay(0, null));
    }

    /**
     * Builds {@code Information Network} ({@code 100985}): Nosferatu antitribu unique master,
     * cost 1 pool; put in play; lock to give a Nosferatu antitribu you control {@code +1 intercept}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder informationNetwork(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Information Network")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_NOSFERATU_ANTITRIBU)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Information Network: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Information Network"))
                        .inPlayProvidedAbility()
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> subject != null
                                && !subject.isAnyContested()
                                && isActiveUnlockedControlledBy(game, provider, subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveUnlockedControlledBy(game, p, av.controllerId()))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Instability} ({@code 100993}): master, once per turn (cancel-safe via
     * {@link CardBuilder#oncePerTurn()} per {@code [ANK 20190104]}); only usable if your prey
     * controls the Edge or the Edge is uncontrolled; you gain 2 pool, and if the Edge is
     * uncontrolled your prey is prompted via {@code 100993:prey_edge} to optionally take the Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder instability(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String preyPromptId = id + ":prey_edge";
        GameActionDefinition preyEdgePrompt = GameActionDefinitionBuilder.create(preyPromptId)
                .name("Instability: Optionally Take the Edge")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to take the Edge")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_YES, "Take the Edge"),
                                new ArgumentPromptSpec.OptionItem(OPT_NO, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OPT_NO).trim();
                    if (!OPT_YES.equalsIgnoreCase(choice)) {
                        return;
                    }
                    if (game.view().edgeHolderId().isPresent()) {
                        return;
                    }
                    PlayerView prey = game.view().player(av.controllerId());
                    if (prey != null && !prey.isOusted()) {
                        game.view().setEdgeHolder(prey.id());
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Instability")
                .type(MasterCardHelpers.MASTER_TYPE)
                .oncePerTurn()
                .providedGameAction(preyEdgePrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView ctrl) || wasPlayedOncePerTurn(game, id)) {
                                return false;
                            }
                            Optional<PlayerView> preyOpt = MasterCardHelpers.preyOf(game, ctrl.id())
                                    .filter(p -> !p.isOusted());
                            if (preyOpt.isEmpty()) {
                                return false;
                            }
                            Optional<UUID> holder = game.view().edgeHolderId();
                            return holder.isEmpty() || holder.get().equals(preyOpt.get().id());
                        })
                        .evaluate((game, av) -> {
                            markPlayedOncePerTurn(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            MasterCardHelpers.gainPool(ctrl, 2);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (game.view().edgeHolderId().isEmpty()) {
                                MasterCardHelpers.preyOf(game, ctrl.id())
                                        .filter(prey -> !prey.isOusted())
                                        .ifPresent(prey -> StandardGameActions.openFollowUpPrompt(
                                                game,
                                                preyPromptId,
                                                prey.id(),
                                                prey.id(),
                                                null));
                            }
                        }));
    }

    /**
     * Builds {@code Institution Hunting Ground} ({@code 100996}): Malkavian antitribu unique
     * hunting ground location, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder institutionHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Institution Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_MALKAVIAN_ANTITRIBU)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_MALKAVIAN_ANTITRIBU, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Insurance Scam} ({@code 100997}): master; put in play; during your turn, lock
     * this card and burn {@code X} locations you control to gain {@code X} pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder insuranceScam(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Insurance Scam")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_locations")
                        .name("Insurance Scam: Lock & Burn Locations for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard4StubHelpersItoK::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveUnlockedControlledBy(game, provider, player.id())
                                && !controlledLocations(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose locations you control to burn for pool")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(1, 20)
                                .candidates(av -> controlledLocations(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl == null
                                    || ctrl.isOusted()
                                    || !isActiveUnlockedControlledBy(game, card, ctrl.id())) {
                                return;
                            }
                            Set<UUID> uniqueTargets = new LinkedHashSet<>(
                                    MasterCardHelpers.parseUuidList(
                                            av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            List<View> toBurn = new ArrayList<>();
                            for (UUID tid : uniqueTargets) {
                                findViewSafe(game, tid)
                                        .filter(loc -> loc.isInPlay()
                                                && !loc.isAnyContested()
                                                && ctrl.id().equals(loc.controllerId())
                                                && loc.optionalCard().map(Card::isLocation).orElse(false))
                                        .ifPresent(toBurn::add);
                            }
                            if (toBurn.isEmpty()) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            for (View loc : toBurn) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                            MasterCardHelpers.gainPool(ctrl, toBurn.size());
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Into the Fire} ({@code 101000}): trifle master; choose a ready non-Sabbat
     * vampire you control to become Sabbat, enqueuing a state check so any sect-inappropriate title
     * is non-destructively suspended ({@code [LSJ 20060904]} / {@code [LSJ 20100811]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder intoTheFire(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTarget = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && hasNotSect(Sect.SABBAT).test(game, v);

        return CardBuilder.create(id)
                .name("Into the Fire")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && validTarget.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready non-Sabbat vampire you control to become Sabbat")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && validTarget.test(game, v))
                                    .ifPresent(v -> {
                                        v.set(Attributes.SECT, Sect.SABBAT);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Ishtarri Warlord} ({@code 101012}): Ishtarri master, cost 1 pool; put on an
     * Ishtarri you control (ready or in torpor, max 1 per minion); grants an optional maneuver or
     * press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ishtarriWarlord(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ishtarri Warlord")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_ISHTARRI)
                .poolCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id,
                        1,
                        CLAN_ISHTARRI,
                        allOf(anyOf(isReady(), isInTorpor()), vampireOfClan(Clan.ISHTARRI)),
                        1));
    }

    /**
     * Builds {@code Island of Yiaros} ({@code 101013}): Ventrue unique location, cost 2 pool; lock
     * (usable after both combatants choose their strikes via
     * {@link GameActionDefinitionBuilder#preStrikeResolutionUse()}) to give a striking vampire you
     * control {@code +X strength} for that strike ({@link CombatEffectDuration#STRIKE}, stored in
     * {@link Attributes#STRIKE_STRENGTH_BONUS}), where {@code X} is the vampire's votes (including
     * uncontested title votes, excluding Priscus ballots per {@code [RTR 19970630]} and
     * No Confidence-suppressed titles).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder islandOfYiaros(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Island of Yiaros")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_VENTRUE)
                .poolCost(2)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.VENTRUE)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote_strength")
                        .name("Island of Yiaros: Lock for +X Strength (X = Votes)")
                        .preStrikeResolutionUse()
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":str_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> {
                                    View loc = eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findViewSafe(game, cid))
                                            .orElse(null);
                                    View vamp = eff.subjectId()
                                            .flatMap(sid -> findViewSafe(game, sid))
                                            .orElse(null);
                                    if (loc == null
                                            || vamp == null
                                            || !isActiveUnlockedControlledBy(game, loc, vamp.controllerId())
                                            || !vamp.isInPlay()
                                            || vamp.isAnyContested()
                                            || !isVampire().test(game, vamp)) {
                                        return;
                                    }
                                    loc.set(Attributes.LOCKED, true);
                                    int votes = vampireVotesForIslandOfYiaros(vamp);
                                    if (votes > 0) {
                                        eff.set(Attributes.STRIKE_STRENGTH_BONUS, votes);
                                    }
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat(),
                                hasCombatImpulse()))
                        .usable((game, provider, subject) -> {
                            if (subject == null
                                    || subject.isAnyContested()
                                    || !isActiveUnlockedControlledBy(game, provider, subject.controllerId())) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            return combat.step() == CombatStep.BEFORE_STRIKES
                                    || combat.step() == CombatStep.CHOOSE_STRIKES
                                    || (combat.step() == CombatStep.RESOLVE_STRIKES
                                            && combat.actingDeclaredStrike().isPresent()
                                            && combat.defendingDeclaredStrike().isPresent());
                        }));
    }

    /**
     * Builds {@code Jake Washington} ({@code 101019}): unique master; enters play as a unique
     * mortal ally with 1 life ({@code STARTING_LIFE = 1} per {@code [LSJ 20030520-2]}), 0 strength,
     * and 0 bleed (not an ally in the ash heap per {@code [LSJ 20071014]}); during your unlock
     * phase, burn Jake to add up to 4 blood to a ready vampire with no blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jakeWashington(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> emptyReadyVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && v.optionalInteger(Attributes.BLOOD, 0) == 0;

        return CardBuilder.create(id)
                .name("Jake Washington")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().or(av::subject).ifPresent(card -> {
                                card.set(Card.TYPE, "Ally");
                                card.set(Card.SUBTYPE, "Mortal");
                                card.set(Attributes.LIFE, 1);
                                card.set(Attributes.STARTING_LIFE, 1);
                                card.set(Attributes.STRENGTH, 0);
                                card.set(Attributes.BLEED_AMOUNT, 0);
                                card.set(Attributes.CONTROLLER, ctrl.id());
                                card.set(Attributes.LOCKED, false);
                                card.moveTo(Region.READY);
                                game.checkContest(card);
                                card.syncProvidedGameActions();
                                ctrl.reconcile();
                                game.reconcile();
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_for_blood")
                        .name("Jake Washington: Burn to Add Up to 4 Blood to Empty Ready Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> emptyReadyVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with no blood to receive blood from Jake Washington")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> emptyReadyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of blood to add (up to 4)")
                                .min(0)
                                .max(4)
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(jake -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, jake)
                                    || jake.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !ctrlId.equals(jake.controllerId())) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> emptyReadyVampire.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            int amount = Math.min(4, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 4)));
                            StandardGameActions.burnPermanentToAshHeap(game, jake);
                            if (amount > 0) {
                                StandardGameActions.gainBloodCapped(target, amount);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Joseph Pander} ({@code 101024}): Pander unique master; put in play; lock and
     * burn 1 pool to have an action directed at a Pander you control fail; during your master
     * phase choose a Pander who may once this turn enter combat with a minion as a directed action
     * ({@code [LSJ 20100909]} / {@code [LSJ 20080604]}); Sabbat vampires can burn this card as a
     * directed action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder josephPander(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String rushActionId = id + ":enter_combat";
        return CardBuilder.create(id)
                .name("Joseph Pander")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_PANDER)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.PANDER)))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_chosen_pander")
                        .name("Joseph Pander: Clear Chosen Pander at End of Turn")
                        .onTurnEnd()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(jp -> jp.set(Attributes.OPTION, (String) null))))
                .trigger(TriggerDefinitionBuilder.create(id + ":track_rush_use")
                        .name("Joseph Pander: Record Once-Per-Turn Rush Announcement")
                        .onActionDeclared()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> context.actionViewId()
                                .flatMap(aid -> findViewSafe(game, aid))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .filter(a -> rushActionId.equals(a.definition().id()))
                                .ifPresent(a -> trigger.source(game)
                                        .filter(src -> src.id().equals(
                                                a.optionalId(Attributes.SOURCE_CARD)
                                                        .or(() -> a.optionalId(Attributes.PROVIDER))
                                                        .orElse(null)))
                                        .ifPresent(src -> src.markUsedThisTurn(JOSEPH_RUSH_KEY)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Joseph Pander: Lock & Burn 1 Pool to Fail Action Directed at Pander")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                canPayPool(1),
                                MasterShard4StubHelpersItoK::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveUnlockedControlledBy(game, provider, player.id())
                                && isActionDirectedAtControlledPander(game, player.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(jp -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl == null
                                    || ctrl.isOusted()
                                    || ctrl.pool() < 1
                                    || !isActiveUnlockedControlledBy(game, jp, ctrl.id())
                                    || !isActionDirectedAtControlledPander(game, ctrl.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            jp.set(Attributes.LOCKED, true);
                            StandardGameActions.payPool(game, ctrl, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            action.fail();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_pander")
                        .name("Joseph Pander: Choose a Pander to Enter Combat This Turn")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !provider.isUsedThisTurn(JOSEPH_CHOOSE_KEY)
                                && !inPlayPanders(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Pander to allow entering combat once this turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayPanders(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(jp -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, jp)
                                    || !ctrlId.equals(jp.controllerId())
                                    || jp.isUsedThisTurn(JOSEPH_CHOOSE_KEY)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && anyOf(isReady(), isInTorpor()).test(game, v)
                                            && vampireOfClan(Clan.PANDER).test(game, v))
                                    .ifPresent(pander -> {
                                        jp.markUsedThisTurn(JOSEPH_CHOOSE_KEY);
                                        jp.set(Attributes.OPTION, pander.id().toString());
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(rushActionId)
                        .name("Joseph Pander: Chosen Pander Enter Combat")
                        .action(ActionDefinition.builder(rushActionId)
                                .enterCombat()
                                .directed(true)
                                .requiredClans(CLAN_PANDER)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(vampireOfClan(Clan.PANDER))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(JOSEPH_RUSH_KEY)
                                && subject != null
                                && !subject.isAnyContested()
                                && subject.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(""))
                                && !eligibleOtherReadyMinions(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> eligibleOtherReadyMinions(av.game(), s.id()))
                                        .orElse(List.of()))
                                .build()))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Joseph Pander",
                        vampireOfSect(Sect.SABBAT),
                        0,
                        false,
                        false,
                        null,
                        Sect.SABBAT));
    }

    /**
     * Builds {@code Jungle Hunting Ground} ({@code 101030}): Akunanse unique hunting ground
     * location using {@link Attributes#BLOOD} counters, cost 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jungleHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Jungle Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_AKUNANSE)
                .poolCost(1)
                .unique()
                .location()
                .huntingGround()
                .usesCounters(Attributes.BLOOD)
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_AKUNANSE, 1))
                .providedGameAction(StandardGameActions.jungleHuntingGroundAddBlood())
                .providedGameAction(StandardGameActions.jungleHuntingGroundMoveBlood());
    }

    /**
     * Builds {@code Kaymakli Nightmares} ({@code 101036}): master, once per game (cancel-safe via
     * {@link CardBuilder#oncePerGame()} per {@code [ANK 20190104]}); all Methuselahs return crypt
     * cards ({@link Card#isCrypt()} only per {@code [LSJ 20041201]}) from their uncontrolled
     * regions to their crypts (moving blood counters to pool and burning attached cards), always
     * shuffle their crypts, and move that many cards back to uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kaymakliNightmares(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Kaymakli Nightmares")
                .type(MasterCardHelpers.MASTER_TYPE)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !wasPlayedOncePerGame(game, id))
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            for (PlayerView player : game.view().players()) {
                                if (player.isOusted()) {
                                    continue;
                                }
                                List<View> uncontrolledCrypt = game.views()
                                        .filter(v -> player.id().equals(v.controllerId())
                                                && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                        == Region.UNCONTROLLED
                                                && v.optionalCard().map(Card::isCrypt).orElse(false))
                                        .toList();
                                int count = uncontrolledCrypt.size();
                                int refunded = 0;
                                for (View unc : uncontrolledCrypt) {
                                    refunded += unc.optionalInteger(Attributes.BLOOD, 0);
                                    unc.set(Attributes.BLOOD, 0);
                                    for (View att : List.copyOf(unc.attachedViews())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, att);
                                    }
                                    unc.moveTo(Region.CRYPT);
                                }
                                if (refunded > 0) {
                                    MasterCardHelpers.gainPool(player, refunded);
                                }
                                player.reconcile();
                                player.shuffle(player.crypt());
                                if (count > 0) {
                                    List<CardView> crypt = player.crypt();
                                    int toMove = Math.min(count, crypt.size());
                                    for (int i = 0; i < toMove; i++) {
                                        crypt.get(i).moveTo(Region.UNCONTROLLED);
                                    }
                                    player.reconcile();
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code The Khabar: Community} ({@code 101042}): Banu Haqim unique master, cost 2 pool;
     * Banu Haqim get {@code +1 stealth} when bleeding; any minion can burn this card as a directed
     * action (Tremere get {@code +1 stealth} during that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theKhabarCommunity(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Khabar: Community")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_BANU_HAQIM)
                .poolCost(2)
                .actionModifier(LibraryActionModifiers.khabarCommunityStealth())
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.BANU_HAQIM)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "The Khabar: Community (Burn)",
                        isMinion(),
                        0));
    }

    /**
     * Builds {@code Khobar Towers, Al-Khubar} ({@code 101048}): Ministry unique location, cost 2
     * pool; during your unlock phase, lock to remove a ready minion you control from the game (via
     * {@link Events#changeMinionRegion}) and gain {@code X} pool, where {@code X} is their capacity
     * (vampires and Imbued) or recruited/printed cost ({@code [ANK 20170716]} /
     * {@code [RTR 20020501]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder khobarTowersAlKhubar(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Khobar Towers, Al-Khubar")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MINISTRY)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.MINISTRY)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_for_pool")
                        .name("Khobar Towers: Remove Ready Minion for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveUnlockedControlledBy(game, provider, player.id())
                                && !controlledReadyMinions(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion you control to remove from the game for pool")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> controlledReadyMinions(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveUnlockedControlledBy(game, loc, ctrlId)) {
                                return;
                            }
                            View minion = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(m -> ctrlId.equals(m.controllerId())
                                            && isReady().test(game, m)
                                            && !m.isAnyContested()
                                            && isMinion().test(game, m))
                                    .orElse(null);
                            if (minion == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            int poolGain = khobarTowersPoolValue(game, minion);
                            game.queue().push(Events.changeMinionRegion(
                                    minion.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                            if (poolGain > 0) {
                                MasterCardHelpers.gainPool(game.view().player(ctrlId), poolGain);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Kindred Society Games} ({@code 101054}): Toreador master; put on a ready
     * vampire; attached vampire does not unlock as normal ({@link Attributes#SKIP_NORMAL_UNLOCK});
     * during its controller's unlock phase, prompts to either burn 1 blood to unlock or move this
     * card to a younger locked vampire (burning this card if none exists), operating independently
     * per attached copy ({@code [RTR 19951017]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kindredSocietyGames(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String promptId = id + ":unlock_choice";
        GameActionDefinition unlockChoicePrompt = GameActionDefinitionBuilder.create(promptId)
                .name("Kindred Society Games: Burn 1 Blood to Unlock or Move to Younger Locked Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood to unlock or move Kindred Society Games")
                        .options(av -> {
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(hid -> findViewSafe(av.game(), hid))
                                    .orElse(null);
                            if (host != null && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem(
                                        MODE_BURN_BLOOD, "Burn 1 blood to unlock"));
                            }
                            opts.add(new ArgumentPromptSpec.OptionItem(
                                    MODE_MOVE, "Move to a younger locked vampire (or burn if none)"));
                            return opts;
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a younger locked vampire to receive Kindred Society Games")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(0, 1)
                        .candidates(av -> {
                            String mode = av.optionalString(Attributes.OPTION)
                                    .orElse(MODE_MOVE)
                                    .toUpperCase(Locale.ROOT);
                            if (!MODE_MOVE.equals(mode)) {
                                return List.of();
                            }
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(hid -> findViewSafe(av.game(), hid))
                                    .orElse(null);
                            return host == null ? List.of() : youngerLockedVampires(av.game(), host);
                        })
                        .build())
                .evaluate((game, av) -> {
                    View card = av.provider()
                            .or(() -> av.optionalId(Attributes.SOURCE_CARD)
                                    .flatMap(cid -> findViewSafe(game, cid)))
                            .orElse(null);
                    if (!isActiveInPlayPermanent(game, card)) {
                        return;
                    }
                    View host = card.attachedTo()
                            .filter(h -> h.isInPlay() && !h.isAnyContested())
                            .orElse(null);
                    if (host == null) {
                        return;
                    }
                    String mode = av.optionalString(Attributes.OPTION)
                            .orElse(MODE_MOVE)
                            .toUpperCase(Locale.ROOT);
                    if (MODE_BURN_BLOOD.equals(mode) && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(host, 1);
                        card.markUsedThisTurn(KSG_PAID_KEY);
                        unlockIfAllKindredSocietyGamesPaid(game, host, id);
                        game.reconcile();
                        return;
                    }
                    List<UUID> youngerIds = youngerLockedVampires(game, host);
                    if (youngerIds.isEmpty()) {
                        StandardGameActions.burnPermanentToAshHeap(game, card);
                        unlockIfAllKindredSocietyGamesPaid(game, host, id);
                        game.reconcile();
                        return;
                    }
                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD)
                            .filter(youngerIds::contains)
                            .orElse(youngerIds.getFirst());
                    findViewSafe(game, chosenId).ifPresent(newHost -> {
                        host.detachView(card);
                        newHost.attachView(card);
                        card.syncProvidedGameActions();
                    });
                    unlockIfAllKindredSocietyGamesPaid(game, host, id);
                    game.reconcile();
                })
                .build();

        BiPredicate<Game, View> readyVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v);

        return CardBuilder.create(id)
                .name("Kindred Society Games")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TOREADOR)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.SKIP_NORMAL_UNLOCK, "Kindred Society Games"))
                .providedGameAction(unlockChoicePrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_trigger")
                        .name("Kindred Society Games: Unlock Phase Choice")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActiveInPlayPermanent(game, card))
                                .ifPresent(card -> card.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && !host.isAnyContested()
                                                && host.controllerId() != null
                                                && host.controllerId().equals(game.view().activePlayerId()))
                                        .ifPresent(host -> StandardGameActions.openFollowUpPrompt(
                                                game,
                                                promptId,
                                                host.controllerId(),
                                                host.controllerId(),
                                                null,
                                                Map.of(
                                                        Attributes.PROVIDER, card.id().toString(),
                                                        Attributes.SOURCE_CARD, card.id().toString(),
                                                        Attributes.TARGET_MINION, host.id().toString()))))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.TOREADOR),
                                existsViewMatching(readyVampire)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to receive Kindred Society Games")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> readyVampire.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code King's Rising} ({@code 101059}): master; gain 3 pool if you have 5 or fewer
     * pool (otherwise gain 1 pool) and put this card in play; prevents transfers to or from
     * uncontrolled minions (enforced in
     * {@link net.vekn.vtes.effects.standard.StandardMinionLifecycleActions}); burns if you control
     * the Edge during your unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kingsRising(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("King's Rising")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_edge_burn")
                        .name("King's Rising: Burn When Controlling the Edge in Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> shouldBurnKingsRising(game, card))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .trigger(TriggerDefinitionBuilder.create(id + ":state_edge_burn")
                        .name("King's Rising: Burn If Edge Gained During Unlock Phase")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> shouldBurnKingsRising(game, card))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int gain = ctrl.pool() <= 5 ? 3 : 1;
                            MasterCardHelpers.gainPool(ctrl, gain);
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Kingston Penitentiary, Ontario} ({@code 101060}): unique hunting ground
     * location, cost 4 pool; controller feeds a ready vampire 1 blood during their unlock phase;
     * any other Methuselah may pay the controller 1 pool during their unlock phase to lock this
     * card and give a ready vampire they control 1 blood (respecting the one hunting ground per
     * turn limit).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kingstonPenitentiaryOntario(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Kingston Penitentiary, Ontario")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(4)
                .gameAction(MasterLocationActions.huntingGroundPlay(4, null))
                .providedGameAction(MasterLocationActions.huntingGroundGainBlood())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rent")
                        .name("Kingston Penitentiary: Pay 1 Pool to Controller for 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView payer
                                && !payer.id().equals(provider.controllerId())
                                && payer.pool() >= 1
                                && !eligibleHuntingGroundRentTargets(game, payer.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to gain 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleHuntingGroundRentTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView payer = game.view().player(av.controllerId());
                            UUID ownerId = provider.controllerId();
                            PlayerView owner = ownerId != null && game.hasView(ownerId)
                                    ? game.view().player(ownerId)
                                    : null;
                            if (payer == null
                                    || payer.isOusted()
                                    || owner == null
                                    || owner.isOusted()
                                    || payer.id().equals(owner.id())
                                    || payer.pool() < 1
                                    || !isActiveInPlayPermanent(game, provider)
                                    || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isEligibleHuntingGroundTarget(game, payer.id(), v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            StandardGameActions.payPool(game, payer, 1);
                            MasterCardHelpers.gainPool(owner, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                        })));
    }

    /**
     * Builds {@code KRCG News Radio} ({@code 101067}): unique location, cost 2 pool; lock to give
     * a minion you control {@code +1 intercept}, or lock and burn 1 pool on your impulse to give a
     * minion controlled by another Methuselah {@code +1 intercept} ({@code [ANK 20200607]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder krcgNewsRadio(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("KRCG News Radio")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(MasterLocationActions.krcgIntercept())
                .providedGameAction(MasterLocationActions.krcgInterceptOther());
    }

    /**
     * Builds {@code Kumpania} ({@code 101068}): Ravnos unique master, cost 1 pool; put in play;
     * lock to give a blocking Ravnos with capacity 5 or more you control {@code +1 intercept}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kumpania(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Kumpania")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_RAVNOS)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.RAVNOS)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Kumpania: Lock for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Kumpania"))
                        .inPlayProvidedAbility()
                        .assignable(allOf(vampireOfClan(Clan.RAVNOS), hasMinCapacity(5)))
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> subject != null
                                && !subject.isAnyContested()
                                && isActiveUnlockedControlledBy(game, provider, subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveUnlockedControlledBy(game, p, av.controllerId()))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static Optional<View> findViewSafe(Game game, UUID id) {
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    private static Optional<CardView> findCardViewSafe(Game game, UUID id) {
        return findViewSafe(game, id)
                .filter(CardView.class::isInstance)
                .map(CardView.class::cast);
    }

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isActiveUnlockedControlledBy(Game game, View view, UUID controllerId) {
        return controllerId != null
                && isActiveInPlayPermanent(game, view)
                && !view.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(view.controllerId());
    }

    private static boolean hasOpportunityForPlayerUse(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            CombatView combat = gv.currentCombat().get();
            return combat.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            ReferendumView ref = gv.currentReferendum().get();
            return ref.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            ActionView act = gv.currentAction().get();
            return act.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(player.id()::equals).orElse(true);
    }

    private static List<View> heavyWeaponsInPlay(Game game) {
        return game.views()
                .filter(v -> isHeavyWeaponInPlay(game, v))
                .toList();
    }

    private static boolean isHeavyWeaponInPlay(Game game, View weaponView) {
        if (weaponView == null || !weaponView.isInPlay() || weaponView.isAnyContested()) {
            return false;
        }
        Card card = weaponView.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        WeaponDefinition wd = card.weaponDefinition().orElse(null);
        if (wd == null) {
            return false;
        }
        if (CardCostCalculator.effectiveEquipmentPoolCost(game, weaponView) > 2) {
            return true;
        }
        StrikeDefinition sd = wd.strike();
        if (sd.damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)) {
            return true;
        }
        View bearer = weaponView.attachedTo()
                .filter(b -> b.isInPlay() && !b.isAnyContested())
                .orElse(null);
        int damage = regularWeaponStrikeDamage(game, weaponView, wd, bearer);
        return damage > 3;
    }

    private static int regularWeaponStrikeDamage(
            Game game, View weaponView, WeaponDefinition wd, View bearer) {
        StrikeDefinition sd = wd.strike();
        int base;
        if (sd.fixedDamage().isPresent()) {
            base = sd.fixedDamage().getAsInt();
        } else {
            int strength = bearer != null
                    ? Math.max(0, bearer.integerValue(Attributes.STRENGTH, 1).value())
                    : 1;
            if (sd.bonusDamage().isPresent()) {
                base = strength + sd.bonusDamage().getAsInt();
            } else if (wd.weaponType() == WeaponDefinition.WeaponType.MELEE) {
                base = strength;
            } else {
                base = 0;
            }
        }
        int modDelta = bearer != null
                ? CombatModifier.weaponStrikeDamageBonus(game, null, bearer, weaponView, wd)
                : 0;
        return Math.max(0, base + modDelta);
    }

    private static boolean isMummy(View v) {
        return v != null && v.optionalCard()
                .map(c -> "Mummy".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static List<UUID> controlledInPlayMummies(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isMummy(v))
                .map(View::id)
                .toList();
    }

    private static boolean isPreResolutionBleedState(ActionView action) {
        if (action == null || action.actionKind() != ActionKind.BLEED) {
            return false;
        }
        ActionState st = action.state();
        return st == ActionState.DECLARED
                || st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS
                || st == ActionState.BLOCK_ATTEMPT
                || st == ActionState.BLOCKS_DECLINED;
    }

    private static Optional<View> preResolutionBleedActingMummy(Game game, UUID playerId) {
        ActionView action = game.view().currentAction().orElse(null);
        if (!isPreResolutionBleedState(action)) {
            return Optional.empty();
        }
        View actor = action.actingMinion();
        if (actor != null
                && actor.isInPlay()
                && !actor.isAnyContested()
                && playerId.equals(actor.controllerId())
                && isMummy(actor)) {
            return Optional.of(actor);
        }
        return Optional.empty();
    }

    private static boolean isPreResolutionBleedByControlledMummy(Game game, UUID playerId) {
        return preResolutionBleedActingMummy(game, playerId).isPresent();
    }

    private static List<UUID> eligibleInceptorImprintCards(Game game, UUID playerId, UUID excludeId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        collectEligibleImprintCards(player.hand(), excludeId, result);
        collectEligibleImprintCards(player.ashHeap(), excludeId, result);
        collectEligibleImprintCards(player.library(), excludeId, result);
        return result;
    }

    private static void collectEligibleImprintCards(
            List<CardView> zone, UUID excludeId, List<UUID> dest) {
        for (CardView cv : zone) {
            if (!cv.id().equals(excludeId)
                    && cv.optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
                dest.add(cv.id());
            }
        }
    }

    private static List<CardView> resolveValidInceptorCards(
            Game game, PlayerView ctrl, UUID excludeId, String rawIds) {
        Set<UUID> unique = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(rawIds));
        List<CardView> valid = new ArrayList<>();
        for (UUID cid : unique) {
            if (cid.equals(excludeId)) {
                continue;
            }
            findCardViewSafe(game, cid)
                    .filter(cv -> ctrl.id().equals(cv.ownerId())
                            && cv.optionalCard().map(c -> !c.isCrypt()).orElse(false)
                            && isInceptorSourceRegion(cv.optionalEnum(Attributes.REGION, Region.class, null)))
                    .ifPresent(valid::add);
        }
        return valid;
    }

    private static boolean isInceptorSourceRegion(Region region) {
        return region == Region.HAND || region == Region.ASH_HEAP || region == Region.LIBRARY;
    }

    private static void burnOutOfPlayCardToOwnerAshHeap(Game game, View card) {
        UUID ownerId = card.ownerId();
        PlayerView owner = ownerId != null && game.hasView(ownerId)
                ? game.view().player(ownerId)
                : null;
        if (owner != null) {
            card.set(Attributes.CONTROLLER, owner.id());
            card.set(Attributes.INDEX, owner.ashHeap().size());
        }
        card.moveTo(Region.ASH_HEAP);
        if (owner != null) {
            owner.reconcile();
        }
    }

    private static boolean hostControlledBy(View attachment, UUID playerId) {
        return attachment.attachedTo()
                .filter(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && playerId.equals(host.controllerId()))
                .isPresent();
    }

    private static boolean isLockedReadyControlledAnarch(Game game, UUID playerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && playerId.equals(v.controllerId())
                && isReady().test(game, v)
                && vampireOfSect(Sect.ANARCH).test(game, v)
                && v.optionalBoolean(Attributes.LOCKED, false);
    }

    private static List<UUID> lockedReadyControlledAnarchs(Game game, UUID playerId) {
        return game.views()
                .filter(v -> isLockedReadyControlledAnarch(game, playerId, v))
                .map(View::id)
                .toList();
    }

    private static boolean wasPlayedOncePerTurn(Game game, String cardId) {
        String played = game.view().optionalString(Attributes.PLAYED_ONCE_PER_TURN_CARDS).orElse("");
        return MasterCardHelpers.containsToken(played, cardId);
    }

    private static void markPlayedOncePerTurn(Game game, String cardId) {
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_TURN_CARDS).orElse("");
        if (!MasterCardHelpers.containsToken(existing, cardId)) {
            game.view().set(Attributes.PLAYED_ONCE_PER_TURN_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
    }

    private static boolean wasPlayedOncePerGame(Game game, String cardId) {
        String played = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return MasterCardHelpers.containsToken(played, cardId)
                || MasterCardHelpers.wasPlayedOncePerGame(game, cardId);
    }

    private static void markPlayedOncePerGame(Game game, String cardId) {
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!MasterCardHelpers.containsToken(existing, cardId)) {
            game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
        MasterCardHelpers.markPlayedOncePerGame(game, cardId);
    }

    private static List<UUID> controlledLocations(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    private static int vampireVotesForIslandOfYiaros(View vamp) {
        int titleVotes = 0;
        if (!vamp.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !CardRequirements.hasTwoNoConfidence(vamp)) {
            Title title = vamp.enumValue(Attributes.TITLE, Title.class, null).value();
            if (title != null && title != Title.PRISCUS) {
                titleVotes = title.votes();
            }
        }
        int bonusVotes = vamp.integerValue(Attributes.VOTES, 0).value();
        return Math.max(0, titleVotes + bonusVotes);
    }

    private static boolean isActionDirectedAtControlledPander(Game game, UUID playerId) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || !action.isDirected()) {
            return false;
        }
        ActionState st = action.state();
        boolean failableState = st == ActionState.DECLARED
                || st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS
                || st == ActionState.BLOCK_ATTEMPT
                || st == ActionState.ACTION_BLOCKED
                || st == ActionState.BLOCKS_DECLINED;
        if (!failableState) {
            return false;
        }
        View targetMinion = action.targetMinion().orElse(null);
        if (isControlledPanderInPlay(game, playerId, targetMinion)) {
            return true;
        }
        View cardHost = action.targetCard().flatMap(View::attachedTo).orElse(null);
        return isControlledPanderInPlay(game, playerId, cardHost);
    }

    private static boolean isControlledPanderInPlay(Game game, UUID playerId, View view) {
        return view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && playerId.equals(view.controllerId())
                && vampireOfClan(Clan.PANDER).test(game, view);
    }

    private static List<UUID> inPlayPanders(Game game) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && vampireOfClan(Clan.PANDER).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleOtherReadyMinions(Game game, UUID actorId) {
        return game.views()
                .filter(v -> !v.id().equals(actorId)
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledReadyMinions(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static int khobarTowersPoolValue(Game game, View minion) {
        if (isVampire().test(game, minion) || isImbued().test(game, minion)) {
            return Math.max(0, minion.integerValue(Attributes.CAPACITY, 0).value());
        }
        int recruitedCost = Math.max(
                minion.optionalInteger(Attributes.RECRUITED_POOL_COST, 0),
                minion.optionalInteger(Attributes.RECRUITED_BLOOD_COST, 0));
        if (recruitedCost > 0) {
            return recruitedCost;
        }
        return minion.optionalCard()
                .map(c -> Math.max(
                        CardCostCalculator.parsePrintedCost(c, Card.POOL_COST),
                        CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(0);
    }

    private static List<UUID> youngerLockedVampires(Game game, View host) {
        int hostCap = MasterCardHelpers.capacityOf(host);
        return game.views()
                .filter(v -> !v.id().equals(host.id())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && MasterCardHelpers.capacityOf(v) < hostCap)
                .map(View::id)
                .toList();
    }

    private static void unlockIfAllKindredSocietyGamesPaid(Game game, View host, String ksgCardId) {
        boolean hasUnpaidCopy = host.attachedViews().stream()
                .filter(att -> isActiveInPlayPermanent(game, att)
                        && ksgCardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .anyMatch(att -> !att.isUsedThisTurn(KSG_PAID_KEY));
        if (!hasUnpaidCopy) {
            host.set(Attributes.LOCKED, false);
        }
    }

    private static boolean shouldBurnKingsRising(Game game, View card) {
        if (!isActiveInPlayPermanent(game, card) || game.view().phase() != Phase.UNLOCK) {
            return false;
        }
        UUID ctrlId = card.controllerId();
        return ctrlId != null
                && ctrlId.equals(game.view().activePlayerId())
                && ctrlId.equals(game.view().edgeHolderId().orElse(null));
    }

    private static boolean isEligibleHuntingGroundTarget(Game game, UUID playerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && playerId.equals(v.controllerId())
                && isVampire().test(game, v)
                && v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0;
    }

    private static List<UUID> eligibleHuntingGroundRentTargets(Game game, UUID playerId) {
        return game.views()
                .filter(v -> isEligibleHuntingGroundTarget(game, playerId, v))
                .map(View::id)
                .toList();
    }
}
