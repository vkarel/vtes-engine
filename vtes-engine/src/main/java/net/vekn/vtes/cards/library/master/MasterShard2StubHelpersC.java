package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.reaction.ReactionShard1StubHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Factory and helper definitions for all 29 {@code C}-cards needing stub implementation or
 * remediation from Master Shard 2 ({@link MasterCardsCtoD}), covering {@code 100275 Cadet}
 * through {@code 100483 Curse of Nitocris}.
 */
public final class MasterShard2StubHelpersC {

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String CLAN_DAUGHTER = "Daughter of Cacophony";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MALKAVIAN_ANTITRIBU = "Malkavian antitribu";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_SALUBRI_ANTITRIBU = "Salubri antitribu";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_VENTRUE = "Ventrue";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";

    private static final String OPT_UNLOCK = "UNLOCK";
    private static final String OPT_LOCK = "LOCK";
    private static final String OPT_DECLINE = "DECLINE";
    private static final String OPT_STEALTH = "STEALTH";
    private static final String OPT_MINUS_VOTE = "MINUS_VOTE";
    private static final String OPT_BLEED = "BLEED";
    private static final String OPT_INTERCEPT = "INTERCEPT";
    private static final String OPT_VOTES = "VOTES";
    private static final String OPT_POOL = "POOL";
    private static final String OPT_BLOOD = "BLOOD";
    private static final String OPT_ROCK = "ROCK";
    private static final String OPT_PAPER = "PAPER";
    private static final String OPT_SCISSORS = "SCISSORS";

    private static final String KEY_BURN_HOSTAGE = "burn_hostage";
    private static final String KEY_GAIN_BLOOD = "gain_blood";
    private static final String KEY_UNLOCK_BURN = "unlock_burn";

    private static final List<ArgumentPromptSpec.OptionItem> RPS_OPTIONS = List.of(
            new ArgumentPromptSpec.OptionItem(OPT_ROCK, "Rock"),
            new ArgumentPromptSpec.OptionItem(OPT_PAPER, "Paper"),
            new ArgumentPromptSpec.OptionItem(OPT_SCISSORS, "Scissors"));

    /**
     * Verified KRCG minion card IDs whose reaction/effect unconditionally redirects a bleed target:
     * {@code 102218} Bait and Switch, {@code 100518} Deflection, {@code 101126} Lost in Translation,
     * {@code 101578} Redirection.
     */
    private static final Set<String> UNCONDITIONAL_BLEED_REDIRECT_CARD_IDS = Set.of(
            "102218",
            "100518",
            "101126",
            "101578");

    /**
     * Verified KRCG minion card IDs that redirect a bleed target only in their bleed-redirect
     * reaction mode (i.e., during {@link ActionState#BLOCKS_DECLINED} as a {@link GameActionType#REACTION}):
     * {@code 100534} Determine, {@code 101256} Murmur of the False Will {@code [DOM]},
     * {@code 101259} My Enemy's Enemy {@code [AUS]}, {@code 101949} Telepathic Misdirection {@code [AUS]}.
     */
    private static final Set<String> CONDITIONAL_BLEED_REDIRECT_CARD_IDS = Set.of(
            "100534",
            "101256",
            "101259",
            "101949");

    private MasterShard2StubHelpersC() {
    }

    // =========================================================================
    // Card Builders (29 Cards — Alphabetical Order)
    // =========================================================================

    /**
     * Builds {@code Cadet} ({@code 100275}): Master, Trifle; put on a non-Black Hand Sabbat
     * vampire in your uncontrolled region (max 1 Cadet); while controlled and Sabbat, that vampire
     * is Black Hand ({@code [LSJ 20070322]}); remains in play even when host is uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cadet(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Cadet")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Card.BLACK_HAND;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || host.game() == null) {
                            return false;
                        }
                        Game game = host.game();
                        return isActiveInPlayPermanent(game, provider)
                                && host.isInPlay()
                                && !host.isAnyContested()
                                && hasSect(Sect.SABBAT).test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current != null
                                ? current.alter(Boolean.TRUE.toString(), "Black Hand from Cadet")
                                : Value.of(Boolean.TRUE.toString(), "Black Hand from Cadet");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject != null
                                && !eligibleCadetTargets(game, subject.id(), id).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-Black Hand Sabbat vampire in your uncontrolled region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> eligibleCadetTargets(av.game(), av.controllerId(), id))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            View target = findViewSafe(game, targetId).orElse(null);
                            if (target == null || !eligibleCadetTargets(game, av.controllerId(), id).contains(target.id())) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card ->
                                    card.set(Attributes.REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED, true));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Cairo Int'l Airport} ({@code 100277}): unique location, 2 pool; any minion you
     * control may burn 1 blood on an uncontrolled minion in your prey's uncontrolled region as a
     * {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cairoIntlAirport(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Cairo Int'l Airport")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_uncontrolled_blood")
                        .name("Cairo Int'l Airport: Burn 1 Blood on Prey's Uncontrolled Minion")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView prey = nonOustedPreyOf(game, action.actingPlayerId()).orElse(null);
                                    if (prey == null) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findViewSafe(game, cid))
                                            .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.UNCONTROLLED
                                                    && prey.id().equals(unc.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .ifPresent(unc -> {
                                                int cur = unc.optionalInteger(Attributes.BLOOD, 0);
                                                if (cur > 0) {
                                                    unc.set(Attributes.BLOOD, cur - 1);
                                                    game.reconcile();
                                                }
                                            });
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> activeInPlayControlledByMinion(game, provider, subject)
                                && !preyUncontrolledWithBlood(game, subject.controllerId()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled minion controlled by your prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> preyUncontrolledWithBlood(av.game(), av.controllerId()))
                                .build()));
    }

    /**
     * Builds {@code Camarilla Conclave} ({@code 102269}): unique master requiring a ready Justicar
     * or Inner Circle member; enters play with 4 counters in {@link Attributes#COUNTERS}; during a
     * political action performed by a Camarilla vampire you control or its polling step, burn 1
     * counter for {@code +1 stealth} or to record {@code -1 vote} against each non-Camarilla
     * vampire via {@link ReferendumView#addCamarillaConclavePenalty}; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camarillaConclave(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> req = controlsMinionMatching(
                allOf(isReady(), isVampire(), hasAnyTitle(Title.JUSTICAR, Title.INNER_CIRCLE)));
        return CardBuilder.create(id)
                .name("Camarilla Conclave")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .usesCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(req)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.COUNTERS, 4);
                                game.reconcile();
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Camarilla Conclave: Burn Counter (+1 Stealth or -1 Non-Camarilla Votes)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && !camarillaConclaveOptions(game, subject.id()).isEmpty())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose an effect for Camarilla Conclave")
                                .options(av -> camarillaConclaveOptions(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, card, ctrl)) {
                                return;
                            }
                            int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (counters <= 0) {
                                return;
                            }
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                            ActionView action = resolveCamarillaConclaveAction(game);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (OPT_MINUS_VOTE.equals(mode)) {
                                View scope = ref != null ? ref : action;
                                if (scope == null) {
                                    return;
                                }
                                game.views()
                                        .filter(v -> v.isInPlay()
                                                && isVampire().test(game, v)
                                                && !hasSect(Sect.CAMARILLA).test(game, v))
                                        .forEach(v -> ReferendumView.addCamarillaConclavePenalty(scope, v.id(), 1));
                            } else if (OPT_STEALTH.equals(mode)) {
                                if (action == null) {
                                    return;
                                }
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            } else {
                                return;
                            }
                            int nextCounters = counters - 1;
                            if (nextCounters <= 0) {
                                card.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, nextCounters);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Carnivale} ({@code 100299}): unique master; put on any ready Toreador;
     * Carnivale's controller may burn it (broadcast via global attached provided actions) to give
     * that Toreador {@code +1 stealth} for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carnivale(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.TOREADOR).test(game, v)
                && isReady().test(game, v);
        return CardBuilder.create(id)
                .name("Carnivale")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Toreador to receive Carnivale")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Carnivale: Burn for +1 Stealth")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> {
                            if (!activeInPlayControlledBy(game, provider, subject)) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !isReady().test(game, host) || host.isAnyContested()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !host.id().equals(action.actingMinionId())) {
                                return false;
                            }
                            return action.state() == ActionState.BLOCK_ATTEMPT
                                    && action.blockingMinionId().isPresent()
                                    && action.intercept() >= action.stealth();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, card, ctrl)) {
                                return;
                            }
                            View host = card.attachedTo().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (host == null || action == null || !host.id().equals(action.actingMinionId())) {
                                return;
                            }
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Carver's Meat Packing and Storage} ({@code 100303}): unique location, 1 pool;
     * places 1 hostage counter on capacity-3-or-less vampires entering torpor; lock during master
     * phase to add X blood to a ready vampire you control (where X is in-play vampires with hostage
     * counters); once per turn ({@code [ANK 20200729]}) during any unlock phase a ready vampire
     * may burn 2 blood to burn any vampire's hostage counters; clears all hostage counters when
     * leaving play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carversMeatPackingAndStorage(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Carver's Meat Packing and Storage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters()
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Carver's Meat Packing: Add X Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && countInPlayHostageVampires(game) > 0
                                && !readyControlledUncontestedVampires(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to gain blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyControlledUncontestedVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, provider, ctrl)) {
                                return;
                            }
                            int hostageVamps = countInPlayHostageVampires(game);
                            if (hostageVamps <= 0) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReadyUncontestedVampire(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            StandardGameActions.gainBloodCapped(target, hostageVamps);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_hostage")
                        .name("Carver's Meat Packing: Burn 2 Blood to Clear Hostage Counters")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isReady(),
                                canPayBlood(2),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(KEY_BURN_HOSTAGE)
                                && subject != null
                                && !subject.isAnyContested()
                                && countInPlayHostageVampires(game) > 0)
                        .variableBloodCost((game, av) -> 2)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire whose hostage counters to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR, Region.READY)
                                .candidates(av -> inPlayHostageVampireIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || provider.isUsedThisTurn(KEY_BURN_HOSTAGE)) {
                                return;
                            }
                            View payer = av.subject()
                                    .filter(s -> isReadyUncontestedVampire(game, s) && canPayBlood(2).test(game, s))
                                    .orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay() && v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                    .orElse(null);
                            if (payer == null || target == null) {
                                return;
                            }
                            provider.markUsedThisTurn(KEY_BURN_HOSTAGE);
                            StandardGameActions.payBlood(payer, 2);
                            target.set(Attributes.HOSTAGE_COUNTERS, (String) null);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":hostage_on_torpor")
                        .name("Carver's Meat Packing: Place Hostage Counter")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(ignored -> {
                                    UUID minionId = context.subjectId();
                                    View minion = findViewSafe(game, minionId).orElse(null);
                                    if (minion != null
                                            && minion.isInPlay()
                                            && isVampire().test(game, minion)
                                            && minion.integerValue(Attributes.CAPACITY, 0).value() <= 3) {
                                        minion.set(Attributes.HOSTAGE_COUNTERS,
                                                minion.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) + 1);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_hostages")
                        .name("Carver's Meat Packing: Clear Hostage Counters")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> game.views()
                                .filter(v -> v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                .forEach(v -> v.set(Attributes.HOSTAGE_COUNTERS, (String) null))));
    }

    /**
     * Builds {@code Cavalier} ({@code 100310}): Master: archetype; once each turn, the attached
     * vampire's controller may choose ({@code [ANK 20210309-3]}) to burn 1 blood to unlock after
     * performing a successful action costing blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cavalier(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Cavalier")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_choice")
                        .name("Cavalier: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to unlock with Cavalier")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPT_UNLOCK, "Burn 1 blood to unlock"),
                                        new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline (do not unlock)")))
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse(OPT_DECLINE);
                            if (!OPT_UNLOCK.equalsIgnoreCase(choice)) {
                                return;
                            }
                            View arch = av.provider().orElse(null);
                            View actor = av.subject().orElse(null);
                            if (arch == null
                                    || actor == null
                                    || !isActiveInPlayPermanent(game, arch)
                                    || arch.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                                    || !isReadyUncontestedVampire(game, actor)
                                    || !actor.optionalBoolean(Attributes.LOCKED, false)
                                    || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            actor.set(Attributes.LOCKED, false);
                            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Cave of Apples} ({@code 100311}): unique location, Ministry, 3 pool; Ministries
     * you control can put 1 corruption counter on an ally (ready) or younger vampire (ready or in
     * torpor) controlled by your prey as a {@code (D)} action requiring Ministry
     * ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder caveOfApples(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Cave of Apples")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MINISTRY)
                .poolCost(3)
                .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan(Clan.MINISTRY)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":corrupt")
                        .name("Cave of Apples: Place Corruption Counter")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredClan(CLAN_MINISTRY)
                                .resolveAction(StandardGameActions::resolveCaveOfApplesAction))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && !subject.isAnyContested()
                                        && !eligibleCaveOfApplesTargets(game, subject).isEmpty()))
                        .usable(MasterShard2StubHelpersC::activeInPlayControlledByMinion)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an ally or younger vampire controlled by your prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleCaveOfApplesTargets(
                                        av.game(), av.subject().orElse(null)))
                                .build()));
    }

    /**
     * Builds {@code Census Taker} ({@code 100314}): unique master, 1 pool; put on any ready Black
     * Hand vampire; during an action, bearer can lock to grant another Sabbat vampire
     * {@code +1 bleed} (pre-resolution bleed action per {@code [ANK 20231124]}) or
     * {@code +2 votes} (political action / polling), or another Black Hand vampire
     * {@code +1 intercept} (during {@link ActionState#BLOCK_ATTEMPT}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder censusTaker(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && isBlackHand().test(game, v);
        return CardBuilder.create(id)
                .name("Census Taker")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .actionEffectDefinition(ActionEffectDefinition.modifier(id + ":votes_eff").build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Black Hand vampire to receive Census Taker")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Census Taker: Lock to Grant +1 Bleed, +2 Votes, or +1 Intercept")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                isVampire(),
                                isBlackHand(),
                                hasActiveAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !censusTakerModes(game, subject).isEmpty())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to use Census Taker")
                                .options(av -> censusTakerModes(av.game(), av.subject().orElse(null)))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another vampire to receive the Census Taker bonus")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> censusTakerTargetCandidates(
                                        av.game(),
                                        av.subject().orElse(null),
                                        av.optionalString(Attributes.OPTION).orElse("")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(bearer -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || !validHost.test(game, bearer)
                                    || bearer.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            List<UUID> legalTargets = censusTakerTargetCandidates(game, bearer, mode);
                            if (targetId == null || !legalTargets.contains(targetId)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            bearer.set(Attributes.LOCKED, true);
                            if (OPT_BLEED.equals(mode)) {
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            } else if (OPT_INTERCEPT.equals(mode)) {
                                action.set(Attributes.INTERCEPT,
                                        action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            } else if (OPT_VOTES.equals(mode)) {
                                ReferendumView ref = game.view().currentReferendum().orElse(null);
                                if (ref != null) {
                                    ref.addMinionBonusVotes(targetId, 2);
                                } else {
                                    attachVoteBonusEffect(
                                            game, action, av.controllerId(), id, id + ":votes_eff", targetId, 2);
                                }
                            }
                            game.reconcile();
                        }))));
    }

    /**
     * Builds {@code Chanjelin Ward} ({@code 100326}): Kiasyd, Burn Option; attach to a vampire you
     * control (ready or torpor, max 1); other Methuselahs' actions targeting this vampire cost
     * {@code +1 blood} across all target attributes ({@code [LSJ 20080809-2]}); attached ready
     * vampire can burn this card to cause an action targeting them to fail (not during block
     * attempt, action blocked, or referendum per {@code [ANK 20260316]}, {@code [LSJ 20041022]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chanjelinWard(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReadyOrTorpor(v)
                && notHasAttachedCard(id).test(game, v);
        return CardBuilder.create(id)
                .name("Chanjelin Ward")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_KIASYD)
                .burnOption()
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (context == null || context.game() == null || source == null
                                || context.actionType() != GameActionType.ACTION
                                || !isActiveInPlayPermanent(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        Game game = context.game();
                        View host = source.attachedTo().orElse(null);
                        if (host == null || !host.isInPlay() || host.isAnyContested()
                                || !isVampire().test(game, host)) {
                            return CostDelta.ZERO;
                        }
                        UUID payerCtrlId = context.payingPlayer() != null
                                ? context.payingPlayer().id()
                                : (context.payingMinion() != null ? context.payingMinion().controllerId() : null);
                        if (payerCtrlId == null || payerCtrlId.equals(host.controllerId())) {
                            return CostDelta.ZERO;
                        }
                        GameActionView currentGa = game.view().currentGameAction().orElse(null);
                        boolean targetsHost = currentGa != null
                                && currentGa.actionType() == GameActionType.ACTION
                                && viewTargetsEntity(currentGa, host.id());
                        if (!targetsHost) {
                            ActionView currentAction = game.view().currentAction().orElse(null);
                            targetsHost = currentAction != null
                                    && payerCtrlId.equals(currentAction.actingPlayerId())
                                    && viewTargetsEntity(currentAction, host.id());
                        }
                        return targetsHost ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.KIASYD),
                                (game, subject) -> subject != null
                                        && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && validHost.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to receive Chanjelin Ward")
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
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Chanjelin Ward: Burn to Cause Action Targeting Host to Fail")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View ward = eff.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> eff.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findViewSafe(game, cid))
                                            .filter(View::isInPlay)
                                            .orElseGet(() -> eff.subject()
                                                    .stream()
                                                    .flatMap(s -> s.attachedViews().stream())
                                                    .filter(att -> att.isInPlay()
                                                            && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                                    .findFirst()
                                                    .orElse(null));
                                    if (ward != null) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ward);
                                    }
                                    action.failFromEffect();
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), notAnyContested()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                .filter(a -> isChanjelinFailState(a.state())
                                        && viewTargetsEntity(a, subject.id()))
                                .isPresent()));
    }

    /**
     * Builds {@code Chantry} ({@code 100329}): Tremere unique location; during your master phase,
     * lock and burn 1 pool or 1 blood from a ready Tremere you control to move a Tremere (without
     * hostage counters) from torpor to their controller's ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chantry(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTorporTremere = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.TREMERE).test(game, v)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !StandardGameActions.hasHostageCounters(v);
        return CardBuilder.create(id)
                .name("Chantry")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TREMERE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.TREMERE)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Chantry: Rescue Tremere from Torpor")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && game.views().anyMatch(v -> validTorporTremere.test(game, v))
                                && !chantryPaymentOptions(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tremere in torpor to move to the ready region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validTorporTremere.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to pay for Chantry")
                                .options(av -> chantryPaymentOptions(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready Tremere you control to burn 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> OPT_BLOOD.equalsIgnoreCase(
                                        av.optionalString(Attributes.OPTION).orElse(""))
                                        ? readyTremereWithBlood(av.game(), av.controllerId())
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validTorporTremere.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            String mode = av.optionalString(Attributes.OPTION).orElse(OPT_POOL).toUpperCase(Locale.ROOT);
                            if (OPT_BLOOD.equals(mode)) {
                                View payer = av.optionalId(Attributes.TARGET_MINION_2)
                                        .flatMap(pid -> findViewSafe(game, pid))
                                        .filter(m -> ctrl.id().equals(m.controllerId())
                                                && isReadyUncontestedVampire(game, m)
                                                && hasClan(Clan.TREMERE).test(game, m)
                                                && canPayBlood(1).test(game, m))
                                        .orElse(null);
                                if (payer == null) {
                                    return;
                                }
                                loc.set(Attributes.LOCKED, true);
                                StandardGameActions.payBlood(payer, 1);
                            } else {
                                if (ctrl.pool() < 1) {
                                    return;
                                }
                                loc.set(Attributes.LOCKED, true);
                                StandardGameActions.payPool(game, ctrl, 1);
                            }
                            target.moveTo(Region.READY);
                            target.optionalId(Attributes.CONTROLLER)
                                    .flatMap(cid -> findViewSafe(game, cid))
                                    .filter(PlayerView.class::isInstance)
                                    .map(PlayerView.class::cast)
                                    .ifPresent(PlayerView::reconcile);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Children of Osiris} ({@code 100339}): Master, 2 pool; put in play; Ministries
     * do not unlock as normal ({@code [LSJ 20050114]} compatible with Infernal); each Ministry may
     * burn 1 blood to unlock during their controller's unlock phase; any vampire may burn this card
     * as a {@code (D)} action (Ministries get {@code -1 stealth}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder childrenOfOsiris(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Children of Osiris")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.DOES_NOT_UNLOCK;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || host.game() == null) {
                            return false;
                        }
                        Game game = host.game();
                        return isActiveInPlayPermanent(game, provider)
                                && host.isInPlay()
                                && isVampire().test(game, host)
                                && hasClan(Clan.MINISTRY).test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int next = Conversions.optionalInteger(current.value()).orElse(0) + 1;
                        return current.alter(String.valueOf(next), "Children of Osiris");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_ministry")
                        .name("Children of Osiris: Burn 1 Blood to Unlock Ministry")
                        .use()
                        .assignable(allOf(isVampire(), hasClan(Clan.MINISTRY)))
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction(),
                                canPayBlood(1),
                                (game, subject) -> subject != null
                                        && subject.isInPlay()
                                        && !subject.isAnyContested()
                                        && subject.optionalBoolean(Attributes.LOCKED, false)
                                        && isActivePlayerController(game, subject)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(vamp -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || !vamp.isInPlay()
                                    || vamp.isAnyContested()
                                    || !vamp.optionalBoolean(Attributes.LOCKED, false)
                                    || !canPayBlood(1).test(game, vamp)) {
                                return;
                            }
                            StandardGameActions.payBlood(vamp, 1);
                            vamp.set(Attributes.LOCKED, false);
                            game.reconcile();
                        }))))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Children of Osiris",
                        isVampire(),
                        0,
                        (game, action) -> hasClan(Clan.MINISTRY).test(game, action.actingMinion()) ? -1 : 0));
    }

    /**
     * Builds {@code Church of the Order of St. Blaise} ({@code 100347}): unique location requiring
     * a ready Sabbat vampire; lock during your master phase to add 1 counter to another location
     * you control that uses counters (including blood or pool counters and counter-using locations
     * currently at {@code 0} via {@link Attributes#CARD_COUNTER_ATTRIBUTE}, per
     * {@code [PIB 20110712-1]}, {@code [LSJ 20040518-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder churchOfTheOrderOfStBlaise(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Church of the Order of St. Blaise")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .sect(Sect.SABBAT)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyVampireOfSect(Sect.SABBAT)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Church of the Order of St. Blaise: Add 1 Counter to Location")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && !eligibleCounterLocations(game, subject.id(), provider.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location you control that uses counters")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.provider()
                                        .map(p -> eligibleCounterLocations(av.game(), av.controllerId(), p.id()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, provider, ctrl)) {
                                return;
                            }
                            View loc = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findViewSafe(game, cid))
                                    .filter(v -> !v.id().equals(provider.id())
                                            && ctrl.id().equals(v.controllerId())
                                            && v.isInPlay()
                                            && !v.isAnyContested()
                                            && v.optionalCard().map(Card::isLocation).orElse(false))
                                    .orElse(null);
                            if (loc == null) {
                                return;
                            }
                            String counterAttr = resolveLocationCounterAttribute(loc);
                            if (counterAttr == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            loc.set(counterAttr, loc.optionalInteger(counterAttr, 0) + 1);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code The Church of Vindicated Faith} ({@code 100348}): unique location, 1 pool,
     * requires a ready imbued; when an imbued successfully performs an action, lock this card
     * (via optional follow-up prompt) to move 1 blood from the blood bank to an imbued in your
     * uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder churchOfVindicatedFaith(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String promptId = id + ":add_blood";
        GameActionDefinition addBloodPrompt = GameActionDefinitionBuilder.create(promptId)
                .name("The Church of Vindicated Faith: Lock to Move 1 Blood to Uncontrolled Imbued")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an imbued in your uncontrolled region to receive 1 blood (or decline)")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(0, 1)
                        .candidates(av -> uncontrolledImbuedIds(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (targetId == null) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View loc = av.provider()
                            .or(() -> av.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findViewSafe(game, cid)))
                            .orElse(null);
                    View target = findViewSafe(game, targetId).orElse(null);
                    if (!unlockedActiveControlledBy(game, loc, ctrl)
                            || target == null
                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                            || !ctrl.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !isImbued().test(game, target)) {
                        return;
                    }
                    loc.set(Attributes.LOCKED, true);
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("The Church of Vindicated Faith")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsMinionMatching(allOf(isReady(), isImbued()))))
                .providedGameAction(addBloodPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":on_imbued_action")
                        .name("The Church of Vindicated Faith: Move Blood After Imbued Action")
                        .onActionResolved()
                        .effect((game, trigger, context) -> {
                            if (context.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            ActionView action = context.actionViewId()
                                    .flatMap(aid -> findViewSafe(game, aid))
                                    .filter(ActionView.class::isInstance)
                                    .map(ActionView.class::cast)
                                    .orElse(null);
                            if (action == null || !isImbued().test(game, action.actingMinion())) {
                                return;
                            }
                            trigger.source(game).ifPresent(loc -> {
                                UUID ctrlId = loc.controllerId();
                                if (ctrlId == null || !game.hasView(ctrlId)) {
                                    return;
                                }
                                PlayerView ctrl = game.view().player(ctrlId);
                                if (!unlockedActiveControlledBy(game, loc, ctrl)
                                        || uncontrolledImbuedIds(game, ctrlId).isEmpty()) {
                                    return;
                                }
                                StandardGameActions.openFollowUpPrompt(
                                        game,
                                        promptId,
                                        ctrlId,
                                        ctrlId,
                                        action.id(),
                                        Map.of(
                                                Attributes.PROVIDER, loc.id().toString(),
                                                Attributes.SOURCE_CARD, loc.id().toString()));
                            });
                        }));
    }

    /**
     * Builds {@code City Gangrel Connections} ({@code 100351}): Gangrel antitribu unique location;
     * controller gets {@code +1 vote} during each political action (not during Blood Hunts).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cityGangrelConnections(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("City Gangrel Connections")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_GANGREL_ANTITRIBU)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || host.game() == null) {
                            return false;
                        }
                        Game game = host.game();
                        return isActiveInPlayPermanent(game, provider)
                                && (game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.POLITICAL)
                                .isPresent()
                                || game.view().currentReferendum()
                                .filter(r -> !r.isBloodHunt())
                                .isPresent());
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from City Gangrel Connections");
                    }
                })
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.GANGREL_ANTITRIBU)));
    }

    /**
     * Builds {@code Club Illusion} ({@code 100366}): unique location, 1 pool; an Anarch can burn
     * 1 blood once as they announce a bleed action ({@link ActionState#AS_THE_ACTION_IS_ANNOUNCED})
     * to get {@code +1 bleed} during that action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clubIllusion(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Club Illusion")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Club Illusion: Burn 1 Blood for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Club Illusion"))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                                hasNoBlockingMinion(),
                                canPayBlood(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && game.view().currentAction()
                                .map(a -> !a.isUsedInAction(id))
                                .orElse(false))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            game.view().mandatoryCurrentAction().markUsedInAction(id);
                        }));
    }

    /**
     * Builds {@code Club Zombie} ({@code 100367}): unique location, 4 pool; lock for
     * {@code +1 intercept}; if unlocked, uncontested, and unsuppressed at the start of your turn,
     * a ready vampire you control gains 1 blood during your unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clubZombie(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Club Zombie")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(4)
                .gameAction(StandardGameActions.locationPlay(4, null))
                .providedGameAction(StandardGameActions.clubZombieIntercept())
                .providedGameAction(StandardGameActions.clubZombieGainBlood())
                .trigger(TriggerDefinitionBuilder.create(id + ":record_unlock_eligibility")
                        .name("Club Zombie: Record Start-of-Turn Unlock Eligibility")
                        .onPhaseBegin(Phase.UNLOCK)
                        .priority(TriggerPriority.BEFORE_STANDARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(v -> v.set(
                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                        isActiveInPlayPermanent(game, v)
                                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                                ? Boolean.TRUE.toString()
                                                : null))))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_unlock_eligibility")
                        .name("Club Zombie: Clear Unlock Eligibility")
                        .onPhaseEnd(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(v -> v.set(
                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                        (String) null))));
    }

    /**
     * Builds {@code Code of Samiel} ({@code 100372}): unique, Salubri antitribu, 2 pool, Burn
     * Option; put in play; during your unlock phase, a ready Salubri antitribu you control can
     * gain 1 blood (once per turn, optional); after the end of the minion phase
     * ({@link Phase#INFLUENCE}), any ready locked Salubri antitribu marked
     * {@link Attributes#CODE_OF_SAMIEL_UNLOCK_ELIGIBLE} may unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder codeOfSamiel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String promptId = id + ":post_minion_unlock_prompt";
        GameActionDefinition nonActiveUnlockPrompt = GameActionDefinitionBuilder.create(promptId)
                .name("Code of Samiel: Unlock Eligible Salubri antitribu")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose Salubri antitribu you control to unlock with Code of Samiel (or decline)")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 20)
                        .candidates(av -> eligibleCodeOfSamielUnlockTargets(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    List<UUID> chosen = MasterCardHelpers.parseUuidList(
                            av.optionalString(Attributes.TARGET_MINION).orElse(""));
                    UUID ctrlId = av.controllerId();
                    boolean changed = false;
                    for (UUID vid : chosen) {
                        View v = findViewSafe(game, vid).orElse(null);
                        if (isEligibleCodeOfSamielUnlock(game, ctrlId, v)) {
                            v.set(Attributes.LOCKED, false);
                            v.set(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, (String) null);
                            changed = true;
                        }
                    }
                    if (changed) {
                        game.reconcile();
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Code of Samiel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_SALUBRI_ANTITRIBU)
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.SALUBRI_ANTITRIBU)))
                .providedGameAction(nonActiveUnlockPrompt)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Code of Samiel: Salubri antitribu Gains 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(KEY_GAIN_BLOOD)
                                && !readyControlledSalubriAntitribu(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Salubri antitribu you control to gain 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyControlledSalubriAntitribu(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, card, ctrl)
                                    || card.isUsedThisTurn(KEY_GAIN_BLOOD)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReadyUncontestedVampire(game, v)
                                            && hasClan(Clan.SALUBRI_ANTITRIBU).test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            card.markUsedThisTurn(KEY_GAIN_BLOOD);
                            StandardGameActions.gainBloodCapped(target, 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":post_minion_unlock")
                        .name("Code of Samiel: Unlock Salubri antitribu After Minion Phase")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && !eligibleCodeOfSamielUnlockTargets(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Salubri antitribu you control to unlock with Code of Samiel")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleCodeOfSamielUnlockTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActiveInPlayPermanent(game, card)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isEligibleCodeOfSamielUnlock(game, av.controllerId(), v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            target.set(Attributes.LOCKED, false);
                            target.set(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, (String) null);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_unlock")
                        .name("Code of Samiel: Post-Minion-Phase Unlock Opportunity")
                        .onPhaseBegin(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                                    for (PlayerView player : activePlayersList(game)) {
                                        if (Objects.equals(activeId, player.id())) {
                                            continue;
                                        }
                                        if (!eligibleCodeOfSamielUnlockTargets(game, player.id()).isEmpty()) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game,
                                                    promptId,
                                                    player.id(),
                                                    player.id(),
                                                    null,
                                                    Map.of(Attributes.PROVIDER, src.id().toString()));
                                        }
                                    }
                                })));
    }

    /**
     * Builds {@code Command Performance} ({@code 100383}): Daughter of Cacophony, unique, 2 pool,
     * Burn Option; lock during your minion phase to unlock a ready Daughter of Cacophony; titled
     * vampires can call a {@code +1 stealth} political referendum (requiring titled per
     * {@code [LSJ 20080604]}) to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder commandPerformance(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> lockedReadyDaughter = (game, v) -> isReadyUncontestedVampire(game, v)
                && v.optionalBoolean(Attributes.LOCKED, false)
                && hasClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v);
        return CardBuilder.create(id)
                .name("Command Performance")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_DAUGHTER)
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.DAUGHTER_OF_CACOPHONY)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Command Performance: Unlock Daughter of Cacophony")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                MasterShard2StubHelpersC::hasOpportunity))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && game.views().anyMatch(v -> lockedReadyDaughter.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready locked Daughter of Cacophony to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> lockedReadyDaughter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, provider, ctrl)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> lockedReadyDaughter.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            target.set(Attributes.LOCKED, false);
                            game.reconcile();
                        })))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(id + ":burn:ref", 0))
                .providedGameAction(MasterCardHelpers.referendumBurnMasterAction(
                        id + ":burn",
                        "Call Referendum to Burn Command Performance",
                        allOf(isVampire(), isTitled()),
                        true));
    }

    /**
     * Builds {@code Conductor} ({@code 100402}): Daughter of Cacophony unique master, 1 pool; put
     * on a Daughter of Cacophony; while this ready uncontested Daughter of Cacophony is unlocked
     * or acting/calling, each ready uncontested unlocked or acting/calling Daughter of Cacophony
     * gets {@code +1 vote}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conductor(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v)
                && isReadyOrTorpor(v);
        return CardBuilder.create(id)
                .name("Conductor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_DAUGHTER)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        if (!isActiveInPlayPermanent(game, provider)) {
                            return false;
                        }
                        View attachedHost = provider.attachedTo().orElse(null);
                        if (attachedHost == null
                                || !isReady().test(game, attachedHost)
                                || attachedHost.isAnyContested()
                                || !isUnlockedOrActingOrCalling(game, attachedHost)) {
                            return false;
                        }
                        return isReady().test(game, host)
                                && !host.isAnyContested()
                                && vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, host)
                                && isUnlockedOrActingOrCalling(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Conductor");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(Clan.DAUGHTER_OF_CACOPHONY),
                                existsViewMatching(validHost)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Daughter of Cacophony to receive Conductor")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Conniver} ({@code 100407}): Master: archetype; when your prey loses pool on
     * neither your turn nor your prey's turn, prompts controller to optionally lock Conniver to
     * gain 1 blood ({@code [ANK 20210309-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conniver(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Conniver")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, false))
                .providedGameAction(archetypeOptionalLockPrompt(
                        id + ":lock_choice",
                        "Conniver: Lock to Gain 1 Blood",
                        "Choose whether to lock Conniver to gain 1 blood"));
    }

    /**
     * Builds {@code Contingency Planning} ({@code 100419}): Master: out-of-turn, 1 pool, playable
     * on your own turn; only usable when a minion you control is bleeding; cancels a minion card
     * that would change the target of the bleed as it is played (no cost paid) and caps the bleed
     * to at most 1 pool via {@link Attributes#CONTINGENCY_PLANNING_BLEED_CAP}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder contingencyPlanning(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Contingency Planning")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                MasterShard2StubHelpersC::isContingencyPlanningTarget))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.set(Attributes.COST_STILL_PAID, false);
                                av.cancelParent();
                            }
                            game.view().currentAction()
                                    .ifPresent(a -> a.set(Attributes.CONTINGENCY_PLANNING_BLEED_CAP, true));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Convento da Penha, Vila Velha} ({@code 102375}): unique location, 1 pool;
     * during a political action, any Methuselah can lock this location to give an acting vampire
     * they control {@code +1 stealth} (other Methuselahs give the controller 1 pool).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conventoDaPenha(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Convento da Penha, Vila Velha")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Convento da Penha: Lock for +1 Stealth on Political Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> canUseConventoDaPenha(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView user = game.view().player(av.controllerId());
                            if (!canUseConventoDaPenha(game, loc, user)) {
                                return;
                            }
                            UUID locCtrlId = loc.controllerId();
                            if (locCtrlId != null && !locCtrlId.equals(user.id())) {
                                MasterCardHelpers.burnPool(game, user, 1);
                                MasterCardHelpers.gainPool(game.view().player(locCtrlId), 1);
                            }
                            loc.set(Attributes.LOCKED, true);
                            ActionView action = game.view().mandatoryCurrentAction();
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Corporal Reservoir} ({@code 100425}): Master: trifle; put on any Black Hand
     * vampire (ready or torpor); does not unlock as normal ({@link Attributes#DOES_NOT_UNLOCK});
     * host may lock it in combat damage resolution to prevent 1 normal damage, or lock it to gain
     * 1 blood, or burn 1 blood during their unlock phase to unlock it ({@code [ANK 20210309-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder corporalReservoir(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isBlackHand().test(game, v)
                && isReadyOrTorpor(v);
        return CardBuilder.create(id)
                .name("Corporal Reservoir")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Black Hand vampire to receive Corporal Reservoir")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.DOES_NOT_UNLOCK, 1));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_damage")
                        .name("Corporal Reservoir: Lock to Prevent 1 Normal Damage")
                        .combat(CombatEffectDefinition.builder(id + ":prevent_damage_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> {
                                    View card = eff.sourceCardId()
                                            .or(() -> eff.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findViewSafe(game, cid))
                                            .filter(v -> isActiveInPlayPermanent(game, v)
                                                    && !v.optionalBoolean(Attributes.LOCKED, false))
                                            .orElse(null);
                                    UUID bearerId = eff.subjectId().orElse(null);
                                    if (card == null || bearerId == null) {
                                        return;
                                    }
                                    DamagePacket pkt = firstPreventableNormalPacket(combat, bearerId);
                                    if (pkt != null) {
                                        card.set(Attributes.LOCKED, true);
                                        combat.applyExternalPrevention(pkt.packetId(), 1);
                                        game.reconcile();
                                    }
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReady(), notAnyContested()))
                        .usable((game, provider, subject) -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null
                                    && combat.step() == CombatStep.DAMAGE_RESOLUTION
                                    && firstPreventableNormalPacket(combat, subject.id()) != null;
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Corporal Reservoir: Lock to Gain 1 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                notAnyContested(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                noActiveGameAction(),
                                MasterShard2StubHelpersC::hasOpportunity))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(host -> {
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.optionalBoolean(Attributes.LOCKED, false)
                                    || !isReadyUncontestedVampire(game, host)
                                    || !card.attachedToId().map(host.id()::equals).orElse(false)) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            StandardGameActions.gainBloodCapped(host, 1);
                            game.reconcile();
                        }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Corporal Reservoir: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                notAnyContested(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction(),
                                canPayBlood(1),
                                MasterShard2StubHelpersC::isActivePlayerController))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(host -> {
                            if (!isActiveInPlayPermanent(game, card)
                                    || !card.optionalBoolean(Attributes.LOCKED, false)
                                    || !isReadyUncontestedVampire(game, host)
                                    || !canPayBlood(1).test(game, host)) {
                                return;
                            }
                            StandardGameActions.payBlood(host, 1);
                            card.set(Attributes.LOCKED, false);
                            game.reconcile();
                        }))));
    }

    /**
     * Builds {@code The Coven} ({@code 100435}): unique, trifle; put in play without duplicate
     * contest checks; lock to add 2 blood to a ready vampire you control; at end of your discard
     * phase ({@code [LSJ 20100723]}, {@code [PIB 20111002]}), your predator takes control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCoven(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Coven")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(StandardGameActions.theCovenAddBlood())
                .trigger(TriggerDefinitionBuilder.create(id + ":handoff")
                        .name("The Coven (Discard Handoff)")
                        .onPhaseEnd(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.subject(game)
                                .filter(PlayerView.class::isInstance)
                                .map(PlayerView.class::cast)
                                .ifPresent(ctrl -> trigger.source(game)
                                        .filter(coven -> isActiveInPlayPermanent(game, coven))
                                        .ifPresent(coven -> ctrl.optionalId(Attributes.PREDATOR)
                                                .flatMap(pid -> findViewSafe(game, pid))
                                                .filter(PlayerView.class::isInstance)
                                                .map(PlayerView.class::cast)
                                                .filter(p -> !p.isOusted())
                                                .ifPresent(predator -> {
                                                    StandardGameActions.transferPermanentControl(game, coven, predator);
                                                    game.reconcile();
                                                })))));
    }

    /**
     * Builds {@code Cracking the Wall} ({@code 100438}): Malkavian antitribu, 1 pool; do not
     * replace until your next discard phase; play Rock-Paper-Scissors with another Methuselah
     * (tie: each discards 1 random card from hand; otherwise loser discards their entire hand).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crackingTheWall(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String rpsPromptId = id + ":rps_target";
        GameActionDefinition targetPrompt = GameActionDefinitionBuilder.create(rpsPromptId)
                .name("Cracking the Wall: Rock-Paper-Scissors")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose Rock, Paper, or Scissors for Cracking the Wall")
                        .options(RPS_OPTIONS)
                        .build())
                .evaluate((game, av) -> {
                    PlayerView hostPlayer = av.optionalId(Attributes.TARGET_PLAYER)
                            .flatMap(pid -> findViewSafe(game, pid))
                            .filter(PlayerView.class::isInstance)
                            .map(PlayerView.class::cast)
                            .orElse(null);
                    PlayerView targetPlayer = game.view().player(av.controllerId());
                    String hostChoice = av.optionalString(Attributes.CRACKING_THE_WALL_HOST_CHOICE)
                            .orElse("")
                            .toUpperCase(Locale.ROOT);
                    String targetChoice = av.optionalString(Attributes.OPTION)
                            .orElse("")
                            .toUpperCase(Locale.ROOT);
                    if (hostPlayer == null || hostChoice.isBlank() || targetChoice.isBlank()) {
                        return;
                    }
                    if (hostChoice.equals(targetChoice)) {
                        discardOneRandomHandCard(hostPlayer);
                        discardOneRandomHandCard(targetPlayer);
                    } else if (rpsBeats(hostChoice, targetChoice)) {
                        discardEntireHand(targetPlayer);
                    } else {
                        discardEntireHand(hostPlayer);
                    }
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Cracking the Wall")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_MALKAVIAN_ANTITRIBU)
                .poolCost(1)
                .providedGameAction(targetPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(Clan.MALKAVIAN_ANTITRIBU),
                                (game, subject) -> subject != null
                                        && !otherNonOustedPlayers(game, subject.id()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose another Methuselah to play Rock-Paper-Scissors")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> otherNonOustedPlayers(av.game(), av.controllerId()))
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose Rock, Paper, or Scissors")
                                .options(RPS_OPTIONS)
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView targetPlayer = av.optionalId(Attributes.TARGET_PLAYER)
                                    .flatMap(pid -> findViewSafe(game, pid))
                                    .filter(PlayerView.class::isInstance)
                                    .map(PlayerView.class::cast)
                                    .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                    .orElse(null);
                            String hostChoice = av.optionalString(Attributes.OPTION)
                                    .orElse("")
                                    .toUpperCase(Locale.ROOT);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (targetPlayer != null && !hostChoice.isBlank()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game,
                                        rpsPromptId,
                                        targetPlayer.id(),
                                        targetPlayer.id(),
                                        null,
                                        Map.of(
                                                Attributes.TARGET_PLAYER, av.controllerId().toString(),
                                                Attributes.CRACKING_THE_WALL_HOST_CHOICE, hostChoice));
                            }
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code The Crocodile Temple} ({@code 100449}): unique location, Ministry; lock after
     * resolution of a successful action directed at you (or a card you control) to inflict 1
     * environmental damage on the acting minion (not usable if ousted per {@code [ANK 20180326]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCrocodileTemple(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Crocodile Temple")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MINISTRY)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.MINISTRY)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":smite")
                        .name("The Crocodile Temple: Lock for 1 Environmental Damage")
                        .use()
                        .postActionUse()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.POST_ACTION),
                                inActionState(ActionState.POST_ACTION),
                                noActiveGameAction(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.pool() > 0
                                && isCrocodileTempleEligibleAction(game, player.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)
                                    || ctrl.isOusted()
                                    || ctrl.pool() <= 0
                                    || !isCrocodileTempleEligibleAction(game, ctrl.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            View actor = action != null ? action.actingMinion() : null;
                            if (actor == null || !actor.isInPlay()) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            ReactionShard1StubHelpers.applyPreventableEnvironmentalDamage(game, loc, actor, 1);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Cultivated Blood Shortage} ({@code 100480}): Master; put in play; each Ventrue
     * (ready or in torpor) burns 1 blood during their controller's unlock phase or locks instead;
     * any vampire can burn this card as a {@code +1 stealth (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cultivatedBloodShortage(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockBurnId = id + ":" + KEY_UNLOCK_BURN;
        return CardBuilder.create(id)
                .name("Cultivated Blood Shortage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockBurnId)
                        .name("Cultivated Blood Shortage: Ventrue Burn 1 Blood or Lock")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(unlockBurnId)
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && game.views().anyMatch(v -> isControlledInPlayVentrue(game, active.id(), v)))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            if (!isActiveInPlayPermanent(game, src) || src.isUsedThisTurn(unlockBurnId)) {
                                return;
                            }
                            src.markUsedThisTurn(unlockBurnId);
                            UUID activeId = av.controllerId();
                            game.views()
                                    .filter(v -> isControlledInPlayVentrue(game, activeId, v))
                                    .toList()
                                    .forEach(v -> {
                                        if (v.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(v, 1);
                                        } else {
                                            v.set(Attributes.LOCKED, true);
                                        }
                                    });
                            game.reconcile();
                        })))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(
                        id, "Cultivated Blood Shortage", 1, true, isVampire()));
    }

    /**
     * Builds {@code Curmudgeon} ({@code 100482}): Master: archetype, trifle; during your prey's
     * unlock phase choose a prey minion; if that minion is blocked this turn, prompts controller
     * to optionally lock Curmudgeon to gain 1 blood ({@code [ANK 20210309-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder curmudgeon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Curmudgeon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, true, false))
                .providedGameAction(StandardGameActions.curmudgeonChooseTarget())
                .providedGameAction(archetypeOptionalLockPrompt(
                        id + ":lock_choice",
                        "Curmudgeon: Lock to Gain 1 Blood",
                        "Choose whether to lock Curmudgeon to gain 1 blood"));
    }

    /**
     * Builds {@code Curse of Nitocris} ({@code 100483}): unique master; choose any Methuselah and
     * put this card in play under their control (with contest check); controller burns 1 pool
     * during each of their unlock phases; each time a new Methuselah gains the Edge
     * ({@code [LSJ 19971006]}), current controller chooses any Methuselah to take control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder curseOfNitocris(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Curse of Nitocris")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game != null && !nonOustedPlayers(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah to take control of Curse of Nitocris")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> nonOustedPlayers(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView target = av.optionalId(Attributes.TARGET_PLAYER)
                                    .flatMap(pid -> findViewSafe(game, pid))
                                    .filter(PlayerView.class::isInstance)
                                    .map(PlayerView.class::cast)
                                    .filter(p -> !p.isOusted())
                                    .orElse(null);
                            View card = av.provider()
                                    .filter(v -> v.type() == EntityType.CARD)
                                    .or(() -> av.subject().filter(v -> v.type() == EntityType.CARD))
                                    .orElse(null);
                            if (target == null || card == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            card.set(Attributes.CONTROLLER, target.id());
                            card.set(Attributes.LOCKED, false);
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.checkContest(card);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":" + KEY_UNLOCK_BURN)
                        .name("Curse of Nitocris: Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(KEY_UNLOCK_BURN))
                        .evaluate((game, av) -> av.provider().ifPresent(curse -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, curse, ctrl)
                                    || curse.isUsedThisTurn(KEY_UNLOCK_BURN)) {
                                return;
                            }
                            curse.markUsedThisTurn(KEY_UNLOCK_BURN);
                            StandardGameActions.payPool(game, ctrl, 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":edge_transfer")
                        .name("Curse of Nitocris: Choose Methuselah to Take Control")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && provider.optionalBoolean(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, false)
                                && !nonOustedPlayers(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah to take control of Curse of Nitocris")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> nonOustedPlayers(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(curse -> {
                            curse.set(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, (String) null);
                            if (!isActiveInPlayPermanent(game, curse)) {
                                return;
                            }
                            PlayerView target = av.optionalId(Attributes.TARGET_PLAYER)
                                    .flatMap(pid -> findViewSafe(game, pid))
                                    .filter(PlayerView.class::isInstance)
                                    .map(PlayerView.class::cast)
                                    .filter(p -> !p.isOusted())
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            StandardGameActions.transferPermanentControl(game, curse, target);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // Private Shared Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder archetypeOptionalLockPrompt(
            String actionId, String name, String promptDescription) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description(promptDescription)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_LOCK, "Lock to gain 1 blood"),
                                new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline (do not lock)")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OPT_DECLINE);
                    if (!OPT_LOCK.equalsIgnoreCase(choice)) {
                        return;
                    }
                    View arch = av.provider().orElse(null);
                    View host = av.subject().orElse(null);
                    if (arch == null
                            || host == null
                            || !isActiveInPlayPermanent(game, arch)
                            || arch.optionalBoolean(Attributes.LOCKED, false)
                            || !isReadyUncontestedVampire(game, host)) {
                        return;
                    }
                    arch.set(Attributes.LOCKED, true);
                    StandardGameActions.gainBloodCapped(host, 1);
                    game.reconcile();
                });
    }

    private static boolean isActiveInPlayPermanent(Game game, View v) {
        return game != null
                && v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, v);
    }

    private static boolean activeInPlayControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static boolean unlockedActiveControlledBy(Game game, View provider, View subject) {
        return activeInPlayControlledBy(game, provider, subject)
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    private static boolean activeInPlayControlledByMinion(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && subject != null
                && Objects.equals(provider.controllerId(), subject.controllerId());
    }

    private static boolean isReadyOrTorpor(View v) {
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR;
    }

    private static boolean isReadyUncontestedVampire(Game game, View v) {
        return v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && isVampire().test(game, v);
    }

    private static boolean isActivePlayerController(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        UUID ctrlId = subject instanceof PlayerView ? subject.id() : subject.controllerId();
        return ctrlId != null && game.view().optionalId(Attributes.ACTIVE_PLAYER).map(ctrlId::equals).orElse(false);
    }

    private static boolean hasOpportunity(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        UUID playerId = subject instanceof PlayerView ? subject.id() : subject.controllerId();
        if (playerId == null) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            return gv.currentCombat().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            return gv.currentReferendum().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            return gv.currentAction().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(playerId::equals).orElse(true);
    }

    private static Optional<View> findViewSafe(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static Optional<PlayerView> nonOustedPreyOf(Game game, UUID playerId) {
        return MasterCardHelpers.preyOf(game, playerId).filter(p -> !p.isOusted());
    }

    private static List<PlayerView> activePlayersList(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .toList();
    }

    private static List<UUID> nonOustedPlayers(Game game) {
        return activePlayersList(game).stream().map(View::id).toList();
    }

    private static List<UUID> otherNonOustedPlayers(Game game, UUID selfId) {
        if (game == null || selfId == null) {
            return List.of();
        }
        return activePlayersList(game).stream()
                .filter(p -> !selfId.equals(p.id()))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleCadetTargets(Game game, UUID controllerId, String cardId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v)
                        && hasSect(Sect.SABBAT).test(game, v)
                        && not(isBlackHand()).test(game, v))
                .filter(v -> v.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay()
                                && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(View::id)
                .toList();
    }

    private static List<UUID> preyUncontrolledWithBlood(Game game, UUID playerId) {
        PlayerView prey = nonOustedPreyOf(game, playerId).orElse(null);
        if (prey == null) {
            return List.of();
        }
        return MasterCardHelpers.uncontrolledMatching(
                game, prey.id(), v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
    }

    private static ActionView resolveCamarillaConclaveAction(Game game) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            action = game.view().currentReferendum().flatMap(ReferendumView::action).orElse(null);
        }
        return action;
    }

    private static List<ArgumentPromptSpec.OptionItem> camarillaConclaveOptions(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        ActionView action = resolveCamarillaConclaveAction(game);
        if (action == null || action.actionKind() != ActionKind.POLITICAL) {
            return List.of();
        }
        View actor = action.actingMinion();
        if (actor == null
                || !playerId.equals(actor.controllerId())
                || !vampireOfSect(Sect.CAMARILLA).test(game, actor)) {
            return List.of();
        }
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
        if (action.state() == ActionState.BLOCK_ATTEMPT
                && action.blockingMinionId().isPresent()
                && action.intercept() >= action.stealth()) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_STEALTH, "+1 stealth"));
        }
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        boolean inPreResolutionPolitical = isPreResolutionActionState(action.state());
        boolean inPolling = ref != null
                && ref.state() == ReferendumState.POLLING
                && !ref.optionalBoolean(Attributes.AUTO_PASSED, false);
        if (inPreResolutionPolitical || inPolling) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_MINUS_VOTE, "-1 vote to each non-Camarilla vampire"));
        }
        return items;
    }

    private static boolean isPreResolutionActionState(ActionState state) {
        return state == ActionState.DECLARED
                || state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

    private static int countInPlayHostageVampires(Game game) {
        return (int) game.views()
                .filter(v -> v.isInPlay() && v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0)
                .count();
    }

    private static List<UUID> inPlayHostageVampireIds(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0)
                .map(View::id)
                .toList();
    }

    private static List<UUID> readyControlledUncontestedVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isReadyUncontestedVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleCaveOfApplesTargets(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        PlayerView prey = nonOustedPreyOf(game, actor.controllerId()).orElse(null);
        if (prey == null) {
            return List.of();
        }
        int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> (isAlly().test(game, v) && isReady().test(game, v))
                        || (isVampire().test(game, v)
                        && isReadyOrTorpor(v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap))
                .map(View::id)
                .toList();
    }

    private static List<ArgumentPromptSpec.OptionItem> censusTakerModes(Game game, View bearer) {
        if (game == null || bearer == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return List.of();
        }
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
        if (!censusTakerTargetCandidates(game, bearer, OPT_BLEED).isEmpty()) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_BLEED, "+1 bleed"));
        }
        if (!censusTakerTargetCandidates(game, bearer, OPT_VOTES).isEmpty()) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_VOTES, "+2 votes"));
        }
        if (!censusTakerTargetCandidates(game, bearer, OPT_INTERCEPT).isEmpty()) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_INTERCEPT, "+1 intercept"));
        }
        return items;
    }

    private static List<UUID> censusTakerTargetCandidates(Game game, View bearer, String modeRaw) {
        if (game == null || bearer == null || modeRaw == null || modeRaw.isBlank()) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return List.of();
        }
        String mode = modeRaw.toUpperCase(Locale.ROOT);
        if (OPT_BLEED.equals(mode)) {
            if (action.actionKind() != ActionKind.BLEED || !isPreResolutionActionState(action.state())) {
                return List.of();
            }
            View actor = action.actingMinion();
            if (actor != null
                    && !actor.id().equals(bearer.id())
                    && isReadyUncontestedVampire(game, actor)
                    && hasSect(Sect.SABBAT).test(game, actor)) {
                return List.of(actor.id());
            }
            return List.of();
        }
        if (OPT_INTERCEPT.equals(mode)) {
            if (action.state() != ActionState.BLOCK_ATTEMPT
                    || action.blockingMinionId().isEmpty()
                    || action.stealth() <= action.intercept()) {
                return List.of();
            }
            View blocker = action.blockingMinion().orElse(null);
            if (blocker != null
                    && !blocker.id().equals(bearer.id())
                    && isReadyUncontestedVampire(game, blocker)
                    && isBlackHand().test(game, blocker)) {
                return List.of(blocker.id());
            }
            return List.of();
        }
        if (OPT_VOTES.equals(mode)) {
            if (action.actionKind() != ActionKind.POLITICAL) {
                return List.of();
            }
            ReferendumView ref = game.view().currentReferendum().orElse(null);
            boolean polling = ref != null
                    && ref.state() == ReferendumState.POLLING
                    && !ref.optionalBoolean(Attributes.AUTO_PASSED, false);
            if (!isPreResolutionActionState(action.state()) && !polling) {
                return List.of();
            }
            return game.views()
                    .filter(v -> !v.id().equals(bearer.id())
                            && isReadyUncontestedVampire(game, v)
                            && hasSect(Sect.SABBAT).test(game, v))
                    .map(View::id)
                    .toList();
        }
        return List.of();
    }

    private static void attachVoteBonusEffect(
            Game game,
            ActionView action,
            UUID controllerId,
            String cardId,
            String effectDefId,
            UUID targetMinionId,
            int votes) {
        ActionEffectView.Builder eb = ActionEffectView.builder(game)
                .actionEffectDefinitionId(effectDefId)
                .actionId(action.id())
                .effectKind(GameActionType.MODIFIER)
                .effectPlayerId(controllerId)
                .subjectId(targetMinionId)
                .attribute(Attributes.TARGET_MINION, targetMinionId.toString())
                .attribute(Attributes.VOTES, String.valueOf(votes));
        if (cardId != null) {
            eb.cardId(cardId);
        }
        eb.build();
    }

    private static boolean isChanjelinFailState(ActionState state) {
        return state == ActionState.DECLARED
                || state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCKS_DECLINED;
    }

    private static boolean viewTargetsEntity(View actionOrGameAction, UUID entityId) {
        if (actionOrGameAction == null || entityId == null) {
            return false;
        }
        if (actionOrGameAction.optionalId(Attributes.TARGET_MINION).map(entityId::equals).orElse(false)
                || actionOrGameAction.optionalId(Attributes.TARGET_MINION_2).map(entityId::equals).orElse(false)
                || actionOrGameAction.optionalId(Attributes.TARGET).map(entityId::equals).orElse(false)
                || actionOrGameAction.optionalId(Attributes.TARGET_CARD).map(entityId::equals).orElse(false)) {
            return true;
        }
        String multi = actionOrGameAction.optionalString(Attributes.TARGET_MINIONS).orElse("");
        if (!multi.isBlank()) {
            for (UUID uid : MasterCardHelpers.parseUuidList(multi)) {
                if (entityId.equals(uid)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<ArgumentPromptSpec.OptionItem> chantryPaymentOptions(Game game, UUID playerId) {
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
        PlayerView player = game.view().player(playerId);
        if (player != null && player.pool() >= 1) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_POOL, "Burn 1 pool"));
        }
        if (!readyTremereWithBlood(game, playerId).isEmpty()) {
            items.add(new ArgumentPromptSpec.OptionItem(OPT_BLOOD, "Burn 1 blood from a ready Tremere you control"));
        }
        return items;
    }

    private static List<UUID> readyTremereWithBlood(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isReadyUncontestedVampire(game, v)
                        && hasClan(Clan.TREMERE).test(game, v)
                        && canPayBlood(1).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleCounterLocations(Game game, UUID controllerId, UUID selfId) {
        return game.views()
                .filter(v -> !v.id().equals(selfId)
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && v.optionalCard().map(Card::isLocation).orElse(false)
                        && resolveLocationCounterAttribute(v) != null)
                .map(View::id)
                .toList();
    }

    private static String resolveLocationCounterAttribute(View loc) {
        if (loc == null) {
            return null;
        }
        String declared = loc.optionalCard()
                .map(c -> c.get(Attributes.CARD_COUNTER_ATTRIBUTE))
                .filter(s -> s != null && !s.isBlank())
                .orElse(null);
        if (declared != null) {
            return declared;
        }
        if (loc.optionalInteger(Attributes.COUNTERS, 0) > 0) {
            return Attributes.COUNTERS;
        }
        if (loc.optionalInteger(Attributes.BLOOD, 0) > 0) {
            return Attributes.BLOOD;
        }
        if (loc.optionalInteger(Attributes.POOL, 0) > 0) {
            return Attributes.POOL;
        }
        return null;
    }

    private static List<UUID> uncontrolledImbuedIds(Game game, UUID controllerId) {
        return MasterCardHelpers.uncontrolledMatching(game, controllerId, v -> isImbued().test(game, v));
    }

    private static List<UUID> readyControlledSalubriAntitribu(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isReadyUncontestedVampire(game, v)
                        && hasClan(Clan.SALUBRI_ANTITRIBU).test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleCodeOfSamielUnlock(Game game, UUID controllerId, View v) {
        return v != null
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReadyUncontestedVampire(game, v)
                && v.optionalBoolean(Attributes.LOCKED, false)
                && hasClan(Clan.SALUBRI_ANTITRIBU).test(game, v)
                && v.optionalBoolean(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, false);
    }

    private static List<UUID> eligibleCodeOfSamielUnlockTargets(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> isEligibleCodeOfSamielUnlock(game, controllerId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isUnlockedOrActingOrCalling(Game game, View minion) {
        if (!minion.optionalBoolean(Attributes.LOCKED, false)) {
            return true;
        }
        boolean acting = game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(a -> a.id().equals(minion.id()))
                .orElse(false);
        if (acting) {
            return true;
        }
        return game.view().currentReferendum()
                .flatMap(ReferendumView::callingMinion)
                .map(c -> c.id().equals(minion.id()))
                .orElse(false);
    }

    private static boolean isContingencyPlanningTarget(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.BLEED
                || !player.id().equals(action.actingPlayerId())) {
            return false;
        }
        GameActionView targetGa = game.view().currentGameAction().orElse(null);
        if (targetGa == null || targetGa.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return false;
        }
        GameActionType gaType = targetGa.actionType();
        if (gaType == GameActionType.MASTER || gaType == GameActionType.EVENT || gaType == GameActionType.USE) {
            return false;
        }
        return isBleedRedirectGameAction(game, targetGa, action);
    }

    private static boolean isBleedRedirectGameAction(Game game, GameActionView targetGa, ActionView action) {
        if (game.actionEffectDefinitions()
                .findById(targetGa.definition().id())
                .map(ActionEffectDefinition::changesBleedTarget)
                .orElse(false)) {
            return true;
        }
        String cid = targetGa.definition().cardId().orElse("");
        if (UNCONDITIONAL_BLEED_REDIRECT_CARD_IDS.contains(cid)) {
            return true;
        }
        if (CONDITIONAL_BLEED_REDIRECT_CARD_IDS.contains(cid)
                && targetGa.actionType() == GameActionType.REACTION
                && action.state() == ActionState.BLOCKS_DECLINED) {
            if ("101259".equals(cid) || "101949".equals(cid) || "101256".equals(cid)) {
                return targetGa.optionalString(Attributes.EFFECT_LEVEL)
                        .map("superior"::equalsIgnoreCase)
                        .orElse(true);
            }
            return true;
        }
        return false;
    }

    private static boolean canUseConventoDaPenha(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.optionalBoolean(Attributes.LOCKED, false)
                || !(subject instanceof PlayerView player)
                || player.isOusted()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.POLITICAL
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()
                || action.intercept() < action.stealth()) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null
                || !player.id().equals(actor.controllerId())
                || !isVampire().test(game, actor)) {
            return false;
        }
        return player.id().equals(provider.controllerId()) || player.pool() >= 1;
    }

    private static DamagePacket firstPreventableNormalPacket(CombatView combat, UUID bearerId) {
        if (combat == null || bearerId == null) {
            return null;
        }
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && p.damageType() == DamageType.NORMAL
                        && bearerId.equals(p.targetMinionId()))
                .findFirst()
                .orElse(null);
    }

    private static boolean rpsBeats(String a, String b) {
        return (OPT_ROCK.equals(a) && OPT_SCISSORS.equals(b))
                || (OPT_SCISSORS.equals(a) && OPT_PAPER.equals(b))
                || (OPT_PAPER.equals(a) && OPT_ROCK.equals(b));
    }

    private static void discardOneRandomHandCard(PlayerView player) {
        List<CardView> hand = List.copyOf(player.hand());
        if (hand.isEmpty()) {
            return;
        }
        CardView chosen = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
        player.discardCard(chosen);
    }

    private static void discardEntireHand(PlayerView player) {
        List<CardView> hand = List.copyOf(player.hand());
        for (CardView c : hand) {
            player.discardCard(c);
        }
    }

    private static boolean isCrocodileTempleEligibleAction(Game game, UUID playerId) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                || !action.isDirected()
                || !Optional.of(playerId).equals(action.effectiveTargetPlayerId())) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null && actor.isInPlay();
    }

    private static boolean isControlledInPlayVentrue(Game game, UUID controllerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && controllerId.equals(v.controllerId())
                && isVampire().test(game, v)
                && isReadyOrTorpor(v)
                && hasClan(Clan.VENTRUE).test(game, v);
    }
}
