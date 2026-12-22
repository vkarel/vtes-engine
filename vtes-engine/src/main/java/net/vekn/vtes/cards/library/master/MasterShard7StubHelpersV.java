package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Full implementations for all 15 V-letter Master cards of Masters Shard 7
 * ({@code 102088 Vampiric Disease} through {@code 102134 Vulnerability}).
 */
public final class MasterShard7StubHelpersV {

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";

    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_DEFENDER = "Defender";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String CLAN_VENTRUE = "Ventrue";
    private static final String CLAN_VENTRUE_ANTITRIBU = "Ventrue antitribu";

    private static final String DISC_VICISSITUDE = "vic";

    private MasterShard7StubHelpersV() {
    }

    /**
     * Registers all 15 V-letter Master cards of Shard 7 into {@code cards}.
     *
     * @param cards destination card map keyed by KRCG card ID
     */
    public static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards map is null");
        add(cards, vampiricDisease("102088"));
        add(cards, vastWealth("102092"));
        add(cards, ventrueDirectorateAssembly("102108"));
        add(cards, ventrueHeadquarters("102109"));
        add(cards, ventrueInvestment("102110"));
        add(cards, vessel("102113"));
        add(cards, vicissitude("102116"));
        add(cards, vicissitudePoisoning("102117"));
        add(cards, vigilTheThinLine("102119"));
        add(cards, villein("102121"));
        add(cards, virolaxFacility("102123"));
        add(cards, visitFromTheCapuchin("102126"));
        add(cards, voxDomini("102132"));
        add(cards, voxSenis("102133"));
        add(cards, vulnerability("102134"));
    }

    // =========================================================================
    // 1. 102088 Vampiric Disease
    // =========================================================================

    /**
     * Builds {@code Vampiric Disease} ({@code 102088}): Master, 0 cost; put 1 disease counter
     * on any in-play uncontested vampire (ready or in torpor, capped at 1 counter per vampire).
     * Close-range combat spread, zero-blood hunt suppression, and locked-to-unlocked blood-or-counter
     * burn are handled by the engine's {@link CombatStateSupport},
     * {@code StandardMinionLifecycleActions}, and {@link View} unlock hooks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vampiricDisease(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vampiric Disease")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !inPlayVampireIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to receive a disease counter")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayVampireIds(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayVampire(game, v))
                                    .ifPresent(target -> target.set(Attributes.DISEASE_COUNTERS, 1));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 2. 102092 Vast Wealth
    // =========================================================================

    /**
     * Builds {@code Vast Wealth} ({@code 102092}): Master, 0 cost; attach to a ready uncontested
     * minion you control; while Vast Wealth and the attached minion share the same controller
     * ({@code [RTR 19951017]}), the minion gains a {@code +1} stealth undirected equip action
     * ({@code 102092:equip}) that equips the first equipment found from the top of the library
     * without locking Vast Wealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vastWealth(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String equipActionId = id + ":equip";
        return CardBuilder.create(id)
                .name("Vast Wealth")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !controlledReadyMinionIds(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion you control to receive Vast Wealth")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> controlledReadyMinionIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isControlledReadyMinion(game, ctrlId, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.VAST_WEALTH_PLACER, ctrlId));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(equipActionId)
                        .name("Vast Wealth: Equip from Library")
                        .action(ActionDefinition.builder(equipActionId)
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveVastWealthEquip))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // 3. 102108 Ventrue Directorate Assembly
    // =========================================================================

    /**
     * Builds {@code Ventrue Directorate Assembly} ({@code 102108}): Ventrue, 2 pool; each ready
     * uncontested Ventrue receives {@code +1} vote during referendums of political actions
     * (excluding Blood Hunts); any minion may burn this card as a {@code (D)} action, with Brujah
     * receiving {@code +1} stealth on that burn action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ventrueDirectorateAssembly(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ventrue Directorate Assembly")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_VENTRUE)
                .poolCost(2)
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
                        return isActiveInPlayPermanent(game, provider)
                                && !host.isAnyContested()
                                && isReady().test(game, host)
                                && vampireOfClan(CLAN_VENTRUE).test(game, host)
                                && game.view().currentReferendum()
                                        .flatMap(ReferendumView::action)
                                        .filter(a -> a.actionKind() == ActionKind.POLITICAL)
                                        .isPresent();
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Ventrue Directorate Assembly");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(2, controlsReadyClan(CLAN_VENTRUE)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Ventrue Directorate Assembly",
                        isMinion(),
                        0,
                        (game, action) -> hasClan(CLAN_BRUJAH).test(game, action.actingMinion()) ? 1 : 0));
    }

    // =========================================================================
    // 4. 102109 Ventrue Headquarters
    // =========================================================================

    /**
     * Builds {@code Ventrue Headquarters} ({@code 102109}): unique Ventrue location, 1 pool;
     * lock during the polling step of any referendum (while holding impulse) to cast {@code 3}
     * direct votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ventrueHeadquarters(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ventrue Headquarters")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_VENTRUE)
                .poolCost(1)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_VENTRUE)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Ventrue Headquarters: Cast 3 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .isPresent()))
                        .usable(MasterShard7StubHelpersV::isUnlockedActivePermanentControlledBy)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to cast the 3 votes from Ventrue Headquarters")
                                .options(voteSideOptions())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, av.controller())) {
                                return;
                            }
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> r.state() == ReferendumState.POLLING
                                            && !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                                    .orElse(null);
                            if (ref == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            VoteSide side = VoteSide.valueOf(
                                    av.mandatoryString(Attributes.VOTE_SIDE).toUpperCase(Locale.ROOT));
                            ref.castDirectVotes(av.controllerId(), provider.id(), side, 3);
                        })));
    }

    // =========================================================================
    // 5. 102110 Ventrue Investment
    // =========================================================================

    /**
     * Builds {@code Ventrue Investment} ({@code 102110}): Investment requiring a ready Ventrue
     * antitribu; enters play with 1 blood for each uncontested Ventrue antitribu you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ventrueInvestment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.investmentMaster(
                id,
                "Ventrue Investment",
                0,
                CLAN_VENTRUE_ANTITRIBU,
                (game, av) -> {
                    UUID ctrlId = av.controllerId();
                    return (int) game.views()
                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> isVampire().test(game, v)
                                    && hasClan(CLAN_VENTRUE_ANTITRIBU).test(game, v))
                            .count();
                });
    }

    // =========================================================================
    // 6. 102113 Vessel
    // =========================================================================

    /**
     * Builds {@code Vessel} ({@code 102113}): Trifle, 1 pool; delegates to
     * {@link StandardGameActions#vesselMaster()}, {@link StandardGameActions#vesselBloodToPool()},
     * and {@link StandardGameActions#vesselPoolToBlood()}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vessel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vessel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .poolCost(1)
                .gameAction(StandardGameActions.vesselMaster())
                .providedGameAction(StandardGameActions.vesselBloodToPool())
                .providedGameAction(StandardGameActions.vesselPoolToBlood());
    }

    // =========================================================================
    // 7. 102116 Vicissitude
    // =========================================================================

    /**
     * Builds {@code Vicissitude} ({@code 102116}): standard Discipline Master granting {@code +1}
     * level of Vicissitude ({@code [vic]}) and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vicissitude(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vicissitude")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects(DISC_VICISSITUDE)
                .gameAction(StandardGameActions.disciplineMaster(DISC_VICISSITUDE));
    }

    // =========================================================================
    // 8. 102117 Vicissitude Poisoning
    // =========================================================================

    /**
     * Builds {@code Vicissitude Poisoning} ({@code 102117}): Master, 0 cost; attach to any in-play
     * uncontested Tzimisce (ready or in torpor) with {@code 0} poison counters
     * ({@code SURVIVES_ZERO_COUNTERS}). Playing {@code [vic]} cards increments
     * {@link Attributes#POISON_COUNTERS} and end-of-action/combat burn when counters exceed
     * capacity is handled by the engine's {@code GameEventHandler} and {@link CombatStateSupport}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vicissitudePoisoning(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vicissitude Poisoning")
                .type(MasterCardHelpers.MASTER_TYPE)
                .usesCounters(Attributes.POISON_COUNTERS)
                .survivesZeroCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !inPlayTzimisceIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tzimisce to receive Vicissitude Poisoning")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayTzimisceIds(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayTzimisce(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.POISON_COUNTERS, 0));
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 9. 102119 Vigil: The Thin Line
    // =========================================================================

    /**
     * Builds {@code Vigil: The Thin Line} ({@code 102119}): unique Defender Hunter-list Master,
     * 0 cost; put in play; lock to give any blocking Defender {@code +1} intercept when a monster
     * is acting (via own-minion reaction {@code 102119:intercept} or controller-impulse
     * {@code 102119:intercept_other} for another Methuselah's blocking Defender).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vigilTheThinLine(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String interceptId = id + ":intercept";
        String interceptOtherId = id + ":intercept_other";
        return CardBuilder.create(id)
                .name("Vigil: The Thin Line")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .hunterList()
                .clan(CLAN_DEFENDER)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(allOf(isReady(), isImbued(), hasClan(CLAN_DEFENDER))))
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(interceptId)
                        .name("Vigil: The Thin Line: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Vigil: The Thin Line"))
                        .inPlayProvidedAbility()
                        .assignable(allOf(isMinion(), isImbued(), hasClan(CLAN_DEFENDER)))
                        .usable(allOf(
                                isBlockingMinion(),
                                canGainIntercept(),
                                isImbued(),
                                hasClan(CLAN_DEFENDER),
                                (game, subject) -> isMonsterActing(game)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p)
                                        && !p.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(interceptOtherId)
                        .name("Vigil: The Thin Line: +1 Intercept (Other Defender)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT
                                                && a.stealth() > a.intercept()
                                                && a.impulsePlayerId().map(subject.id()::equals).orElse(false)
                                                && isMonsterActing(game)
                                                && a.blockingMinion()
                                                        .filter(b -> !subject.id().equals(b.controllerId())
                                                                && !b.isAnyContested()
                                                                && isImbued().test(game, b)
                                                                && hasClan(CLAN_DEFENDER).test(game, b))
                                                        .isPresent())
                                        .isPresent()))
                        .usable(MasterShard7StubHelpersV::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView owner)
                                    || !isUnlockedActivePermanentControlledBy(game, provider, owner)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || !isMonsterActing(game)) {
                                return;
                            }
                            View blocker = action.blockingMinion()
                                    .filter(b -> !owner.id().equals(b.controllerId())
                                            && !b.isAnyContested()
                                            && isImbued().test(game, b)
                                            && hasClan(CLAN_DEFENDER).test(game, b))
                                    .orElse(null);
                            if (blocker == null) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            ActionEffectView eff = ActionEffectView.builder(game)
                                    .actionId(action.id())
                                    .actionEffectDefinitionId(interceptId)
                                    .cardId(id)
                                    .effectKind(GameActionType.REACTION)
                                    .subjectId(blocker.id())
                                    .effectPlayerId(owner.id())
                                    .blockAttempt(action.blockAttempt())
                                    .index(action.attachedEffects().size())
                                    .build();
                            eff.set(Attributes.SOURCE_CARD, provider.id());
                            action.reconcile();
                            action.onEffectAttached(eff);
                        })));
    }

    // =========================================================================
    // 10. 102121 Villein
    // =========================================================================

    /**
     * Builds {@code Villein} ({@code 102121}): Trifle; delegates to
     * {@link StandardGameActions#villeinMaster()}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder villein(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Villein")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(StandardGameActions.villeinMaster());
    }

    // =========================================================================
    // 11. 102123 Virolax Facility
    // =========================================================================

    /**
     * Builds {@code Virolax Facility} ({@code 102123}): unique location, 0 cost; when a vampire
     * you control with capacity above 7 is burned while Virolax Facility is in play, uncontested,
     * and unsuppressed, burn Virolax Facility and search your crypt for a vampire with capacity
     * below 5, placing that vampire in your ready region with 1 blood and unable to act this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder virolaxFacility(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String searchCryptId = id + ":search_crypt";
        return CardBuilder.create(id)
                .name("Virolax Facility")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .trigger(TriggerDefinitionBuilder.create(id + ":on_vampire_burned")
                        .name("Virolax Facility: Burn and Retrieve Small Vampire from Crypt")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    if (!context.wasVampire()) {
                                        return;
                                    }
                                    Region fromRegion = context.fromRegion().orElse(null);
                                    if (fromRegion != Region.READY && fromRegion != Region.TORPOR) {
                                        return;
                                    }
                                    UUID ctrlId = src.controllerId();
                                    if (!context.previousControllerId().map(ctrlId::equals).orElse(false)) {
                                        return;
                                    }
                                    UUID burnedId = context.subjectId();
                                    if (burnedId == null || !game.hasView(burnedId)) {
                                        return;
                                    }
                                    View burned = game.getView(burnedId);
                                    int printedCap = MasterCardHelpers.capacityOf(burned);
                                    int actionBurnedCap = game.view().currentAction()
                                            .filter(a -> burnedId.equals(
                                                    a.optionalId(Attributes.BURNED_MINION_ID).orElse(null)))
                                            .map(a -> a.optionalInteger(Attributes.BURNED_MINION_CAPACITY, 0))
                                            .orElse(0);
                                    if (Math.max(printedCap, actionBurnedCap) <= 7) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    if (game.hasView(ctrlId)) {
                                        PlayerView ctrl = game.view().player(ctrlId);
                                        if (ctrl != null
                                                && !ctrl.isOusted()
                                                && !eligibleVirolaxCryptVampires(game, ctrl).isEmpty()) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game,
                                                    searchCryptId,
                                                    ctrlId,
                                                    ctrlId,
                                                    null);
                                        }
                                    }
                                })))
                .gameAction(StandardGameActions.locationPlay(0, null))
                .gameAction(GameActionDefinitionBuilder.create(searchCryptId)
                        .name("Virolax Facility: Place Crypt Vampire with Capacity Below 5")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire with capacity below 5 from your crypt to place in your ready region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(1, 1)
                                .candidates(av -> av.controller() instanceof PlayerView ctrl
                                        ? eligibleVirolaxCryptVampires(av.game(), ctrl)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> {
                            if (!(av.controller() instanceof PlayerView ctrl) || ctrl.isOusted()) {
                                return;
                            }
                            UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (chosenId == null) {
                                return;
                            }
                            CardView vamp = ctrl.crypt().stream()
                                    .filter(c -> chosenId.equals(c.id())
                                            && isVampire().test(game, c)
                                            && MasterCardHelpers.capacityOf(c) < 5)
                                    .findFirst()
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            vamp.set(Attributes.CONTROLLER, ctrl.id());
                            vamp.set(Attributes.LOCKED, false);
                            vamp.set(Attributes.BLOOD, 1);
                            vamp.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                            vamp.moveTo(Region.READY);
                            game.checkContest(vamp);
                            vamp.syncProvidedGameActions();
                            ctrl.reconcile();
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 12. 102126 Visit from the Capuchin
    // =========================================================================

    /**
     * Builds {@code Visit from the Capuchin} ({@code 102126}): unique Master, 0 cost; cannot be
     * played if you already control a copy ({@code [PIB 20121031]}); enters play with 4 counters
     * granting {@code +1} hand size per counter; replaces card-play and discard replacements (not
     * hand-size refills or replacing itself) by burning 1 counter and burning this card when its
     * counters reach {@code 0}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder visitFromTheCapuchin(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Visit from the Capuchin")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .usesCounters()
                .attributeEffect(LibraryActionModifiers.visitFromTheCapuchinHandSize())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(doesNotControlCardId(id))
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            av.provider().ifPresent(card -> card.set(Attributes.COUNTERS, 4));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":replace_draw")
                        .name("Visit from the Capuchin: Burn Counter Instead of Replacing")
                        .use()
                        .replacementDraw()
                        .drawCauses(DrawCause.CARD_PLAY_REPLACEMENT, DrawCause.DISCARD_REPLACEMENT)
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!(subject instanceof PlayerView player)) {
                                return false;
                            }
                            View cap = provider != null
                                    ? provider
                                    : findActiveCapuchin(game, id, player.id());
                            if (!isActiveInPlayPermanent(game, cap)
                                    || !player.id().equals(cap.controllerId())
                                    || cap.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                return false;
                            }
                            boolean replacingSelf = player.activeDrawContext()
                                    .map(ctx -> cap.id().equals(ctx.sourceCardId()))
                                    .orElse(false);
                            return !replacingSelf;
                        })
                        .evaluate((game, av) -> {
                            View cap = av.provider()
                                    .orElseGet(() -> findActiveCapuchin(game, id, av.controllerId()));
                            if (!isActiveInPlayPermanent(game, cap)
                                    || cap.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                return;
                            }
                            int remaining = cap.optionalInteger(Attributes.COUNTERS, 0) - 1;
                            if (remaining <= 0) {
                                cap.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, cap);
                            } else {
                                cap.set(Attributes.COUNTERS, remaining);
                            }
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 13. 102132 Vox Domini
    // =========================================================================

    /**
     * Builds {@code Vox Domini} ({@code 102132}): out-of-turn Master, 1 pool; usable only during
     * the referendum ({@code PRE_POLLING} or {@code POLLING}) of a political action that is not
     * automatically passing; causes the referendum to fail; each Methuselah may play at most one
     * Vox Domini per game (also recorded on cancellation in {@code GameEventHandler}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder voxDomini(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vox Domini")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && !player.optionalBoolean(Attributes.VOX_DOMINI_PLAYED, false)
                                        && isEligibleVoxDominiReferendum(game)))
                        .evaluate((game, av) -> {
                            if (av.controller() instanceof PlayerView player) {
                                player.set(Attributes.VOX_DOMINI_PLAYED, true);
                            }
                            game.view().currentReferendum()
                                    .filter(ref -> (ref.state() == ReferendumState.PRE_POLLING
                                            || ref.state() == ReferendumState.POLLING)
                                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                            && ref.action()
                                                    .filter(a -> a.actionKind() == ActionKind.POLITICAL)
                                                    .isPresent())
                                    .ifPresent(ReferendumView::failFromEffect);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // 14. 102133 Vox Senis
    // =========================================================================

    /**
     * Builds {@code Vox Senis} ({@code 102133}): unique Master, 0 cost; Mode 1 puts Vox Senis in
     * play granting every unousted Methuselah {@code +1} vote during each referendum; Mode 2
     * ({@code 102133:oot_votes}) plays out of turn during the polling step of any referendum to
     * cast {@code 3} direct votes and discard Vox Senis to the ash heap (subject to cancellation
     * as played per {@code [LSJ 20031201]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder voxSenis(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vox Senis")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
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
                        if (provider == null || provider.game() == null || !(host instanceof PlayerView player)) {
                            return false;
                        }
                        Game game = provider.game();
                        return isActiveInPlayPermanent(game, provider)
                                && !player.isOusted()
                                && game.view().currentReferendum().isPresent();
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Vox Senis");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            game.reconcile();
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":oot_votes")
                        .name("Vox Senis: Gain 3 Votes (Out-of-Turn)")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .isPresent()))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to cast the 3 votes from Vox Senis")
                                .options(voteSideOptions())
                                .build())
                        .evaluate((game, av) -> {
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> r.state() == ReferendumState.POLLING
                                            && !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                                    .orElse(null);
                            if (ref != null) {
                                VoteSide side = VoteSide.valueOf(
                                        av.mandatoryString(Attributes.VOTE_SIDE).toUpperCase(Locale.ROOT));
                                UUID sourceId = av.provider().map(View::id).orElse(av.id());
                                ref.castDirectVotes(av.controllerId(), sourceId, side, 3);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // 15. 102134 Vulnerability
    // =========================================================================

    /**
     * Builds {@code Vulnerability} ({@code 102134}): Master, 1 pool; burn an in-play uncontested
     * vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vulnerability(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Vulnerability")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> !inPlayTorporVampireIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in torpor to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> inPlayTorporVampireIds(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayTorporVampire(game, v))
                                    .ifPresent(target -> game.queue().push(
                                            Events.changeMinionRegion(
                                                    target.id(),
                                                    Region.ASH_HEAP,
                                                    RegionChangeCause.CARD_EFFECT)));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private static List<ArgumentPromptSpec.OptionItem> voteSideOptions() {
        return List.of(
                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against"));
    }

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
                && player.id().equals(provider.controllerId());
    }

    private static boolean isInPlayVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v);
    }

    private static List<UUID> inPlayVampireIds(Game game) {
        return game.views()
                .filter(v -> isInPlayVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isControlledReadyMinion(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReady().test(game, v)
                && isMinion().test(game, v);
    }

    private static List<UUID> controlledReadyMinionIds(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isControlledReadyMinion(game, ctrlId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isInPlayTzimisce(Game game, View v) {
        return isInPlayVampire(game, v) && hasClan(CLAN_TZIMISCE).test(game, v);
    }

    private static List<UUID> inPlayTzimisceIds(Game game) {
        return game.views()
                .filter(v -> isInPlayTzimisce(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isInPlayTorporVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isInTorpor().test(game, v)
                && isVampire().test(game, v);
    }

    private static List<UUID> inPlayTorporVampireIds(Game game) {
        return game.views()
                .filter(v -> isInPlayTorporVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isMonsterActing(Game game) {
        return game != null
                && game.view().currentAction()
                        .map(ActionView::actingMinion)
                        .filter(actor -> isMonster().test(game, actor))
                        .isPresent();
    }

    private static List<UUID> eligibleVirolaxCryptVampires(Game game, PlayerView ctrl) {
        if (game == null || ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> isVampire().test(game, c) && MasterCardHelpers.capacityOf(c) < 5)
                .map(View::id)
                .toList();
    }

    private static View findActiveCapuchin(Game game, String cardId, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return null;
        }
        return game.views()
                .filter(v -> isActiveInPlayPermanent(game, v))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
    }

    private static boolean isEligibleVoxDominiReferendum(Game game) {
        if (game == null) {
            return false;
        }
        return game.view().currentReferendum()
                .filter(ref -> (ref.state() == ReferendumState.PRE_POLLING
                        || ref.state() == ReferendumState.POLLING)
                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                        && ref.action()
                                .filter(a -> a.actionKind() == ActionKind.POLITICAL)
                                .isPresent())
                .isPresent();
    }
}
