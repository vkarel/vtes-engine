package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerRegistrationScope;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canReceiveContract;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Standalone H-range Master card implementations and audit remediations for
 * {@link MasterCardsEtoH} ({@code 100876 Hackerspace} through {@code 100946 The Hunt Club}).
 * <p>
 * Covers all 17 H-range Master cards (#62–#78 in the Master Shard 3 audit):
 * {@code 100876}, {@code 100880}, {@code 100883}, {@code 100884}, {@code 102226}, {@code 100895},
 * {@code 100897}, {@code 100906}, {@code 100908}, {@code 100926}, {@code 100938}, {@code 100939},
 * {@code 100940}, {@code 100942}, {@code 100943}, {@code 100945}, and {@code 100946}.
 */
public final class MasterShard3StubHelpersH {

    /**
     * Follow-up prompt game action identifier used for open-bidding rounds of
     * {@code Hostile Takeover} ({@code 100939}, {@code [LSJ 19990104]}).
     */
    public static final String HOSTILE_TAKEOVER_BID = "100939:bid";

    private static final String CLAN_DAUGHTER_OF_CACOPHONY = "Daughter of Cacophony";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String SUBTYPE_CONTRACT = "Contract";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_EQUIPMENT = "Equipment";

    private MasterShard3StubHelpersH() {
    }

    /**
     * Builds {@code Hackerspace} ({@code 100876}): non-unique location; enters play with 1 counter
     * for each Anarch you control, gains 1 counter whenever an Anarch enters play under your
     * control or a vampire you control becomes Anarch ({@code [ANK 20210410]}), and lets Anarchs
     * you control spend counters to pay some or all of the blood or pool cost of equipment they
     * equip.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hackerspace(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Hackerspace")
                .type(MasterCardHelpers.MASTER_TYPE)
                .location()
                .usesCounters()
                .alternateCostSource(hackerspaceAlternateCostSource(id))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> initialAnarchs = controlledInPlayAnarchIds(game, ctrl.id());
                            av.provider().or(av::subject).ifPresent(card -> {
                                if (!initialAnarchs.isEmpty()) {
                                    card.set(Attributes.COUNTERS, initialAnarchs.size());
                                    card.set(Attributes.HACKERSPACE_SEEN_ANARCHS, encodeUuidList(initialAnarchs));
                                } else {
                                    card.set(Attributes.COUNTERS, (String) null);
                                    card.set(Attributes.HACKERSPACE_SEEN_ANARCHS, (String) null);
                                }
                            });
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":anarch_enter_play")
                        .name("Hackerspace: Add Counter When Anarch Enters Play")
                        .onCardEnterPlay()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .filter(src -> !src.id().equals(context.subjectId()))
                                .ifPresent(src -> syncHackerspaceAnarchs(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":anarch_state_check")
                        .name("Hackerspace: Add Counter When Controlled Vampire Becomes Anarch")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> syncHackerspaceAnarchs(game, src))))
                .providedGameAction(hackerspacePayAction(
                        id + ":pay_blood", "Hackerspace: Pay Equipment Blood Cost", true))
                .providedGameAction(hackerspacePayAction(
                        id + ":pay_pool", "Hackerspace: Pay Equipment Pool Cost", false));
    }

    /**
     * Builds {@code Hand Contract} ({@code 100880}): contract, trifle; put on any ready minion and
     * choose a Black Hand vampire; that Black Hand vampire may enter combat with the attached
     * minion as a {@code +1 stealth (D)} action unless controlled by the same Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder handContract(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> blackHandVampire = allOf(isVampire(), isBlackHand());
        BiPredicate<Game, View> readyMinionHost = allOf(isMinion(), isReady(), canReceiveContract());
        return CardBuilder.create(id)
                .name("Hand Contract")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_CONTRACT)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game.views().anyMatch(
                                v -> v.isInPlay() && !v.isAnyContested() && readyMinionHost.test(game, v))
                                && game.views().anyMatch(
                                v -> v.isInPlay() && !v.isAnyContested() && blackHandVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to receive Hand Contract")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && readyMinionHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a Black Hand vampire for Hand Contract")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && blackHandVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> v.isInPlay() && !v.isAnyContested() && readyMinionHost.test(game, v))
                                    .orElse(null);
                            View chosen = av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .filter(v -> v.isInPlay() && !v.isAnyContested() && blackHandVampire.test(game, v))
                                    .orElse(null);
                            if (host == null || chosen == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            av.provider().or(av::subject)
                                    .ifPresent(card -> card.set(Attributes.OPTION, chosen.id().toString()));
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.contractEnterCombatAction(
                        id + ":enter_combat",
                        "Hand Contract: Enter Combat",
                        blackHandVampire,
                        true,
                        true));
    }

    /**
     * Builds {@code Hanging Fermata} ({@code 100883}): Daughter of Cacophony, out-of-turn master;
     * only usable during your influence phase and not usable if you played a {@code Hanging Fermata}
     * during your last turn; prevents {@code Choir} ({@code 100345}) cards from burning during this
     * influence phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hangingFermata(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Hanging Fermata")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .clan(CLAN_DAUGHTER_OF_CACOPHONY)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_DAUGHTER_OF_CACOPHONY),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                (game, subject) -> subject instanceof PlayerView player
                                        && canPlayHangingFermataThisTurn(game, player)))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!canPlayHangingFermataThisTurn(game, ctrl)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            int currentRound = game.view().optionalInteger(Attributes.ROUND, 1);
                            ctrl.set(Attributes.HANGING_FERMATA_LAST_TURN, currentRound);
                            game.view().set(Attributes.HANGING_FERMATA_PROTECTED, true);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Haqim's Law: Judgment} ({@code 100884}): Banu Haqim contract, trifle; lock a
     * ready Independent or Anarch Banu Haqim you control to attach to a younger vampire; any
     * Independent or Anarch Banu Haqim may enter combat with the attached vampire as a
     * {@code +1 stealth (D)} action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haqimsLawJudgment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> indOrAnarchBanu = allOf(
                isVampire(),
                hasClan(MasterCardHelpers.CLAN_BANU_HAQIM),
                anyOf(hasSect(Sect.INDEPENDENT), hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Haqim's Law: Judgment")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_CONTRACT)
                .trifle()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !eligibleJudgmentLockers(game, p.id(), indOrAnarchBanu).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready Independent or Anarch Banu Haqim you control to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleJudgmentLockers(
                                        av.game(), av.controllerId(), indOrAnarchBanu))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger vampire to receive Haqim's Law: Judgment")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    int lockerCap = av.optionalId(Attributes.TARGET_MINION_2)
                                            .flatMap(lid -> MasterCardHelpers.findView(av.game(), lid))
                                            .map(MasterCardHelpers::capacityOf)
                                            .orElse(0);
                                    return youngerContractableVampires(av.game(), lockerCap);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View locker = av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(lid -> MasterCardHelpers.findView(game, lid))
                                    .filter(v -> ctrlId.equals(v.controllerId())
                                            && v.isInPlay() && !v.isAnyContested()
                                            && isReadyAndUnlocked().test(game, v)
                                            && indOrAnarchBanu.test(game, v))
                                    .orElse(null);
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isVampire().test(game, v)
                                            && canReceiveContract().test(game, v))
                                    .orElse(null);
                            if (locker == null || host == null
                                    || MasterCardHelpers.capacityOf(host) >= MasterCardHelpers.capacityOf(locker)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            locker.set(Attributes.LOCKED, true);
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.contractEnterCombatAction(
                        id + ":enter_combat",
                        "Haqim's Law: Judgment: Enter Combat",
                        indOrAnarchBanu,
                        false,
                        false,
                        MasterCardHelpers.CLAN_BANU_HAQIM,
                        Sect.INDEPENDENT,
                        Sect.ANARCH));
    }

    /**
     * Builds {@code Haqim's Law: Retribution} ({@code 102226}): Banu Haqim; put in play; once per
     * bleed action before Action Resolution ({@code [ANK 20221102-2]}, {@code [ANK 20220502]},
     * {@code [ANK 20231124]}), an acting bleeding Banu Haqim you control may discard a combat card
     * from hand for {@code +1 bleed}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haqimsLawRetribution(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Haqim's Law: Retribution")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM))
                        .evaluate((game, av) -> StandardGameActions.putPlayedMasterInPlay(
                                game, av, game.view().player(av.controllerId()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Haqim's Law: Retribution: Discard Combat Card for +1 Bleed")
                        .use()
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM))
                        .usable(allOf(
                                hasActiveAction(),
                                hasImpulse(),
                                isActingMinion(),
                                isBleedAction(),
                                noActiveGameAction(),
                                inActionState(
                                        ActionState.DECLARED,
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && isNotInCancelOrPayCost(game)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId())
                                && !provider.isUsedInAction()
                                && !StandardGameActions.eligibleCombatCardsInHand(
                                game, provider.controllerId()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a combat card in hand to discard for +1 bleed")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.provider()
                                        .map(p -> StandardGameActions.eligibleCombatCardsInHand(
                                                av.game(), p.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(provider -> isActiveInPlayPermanent(game, provider)
                                        && !provider.isUsedInAction())
                                .ifPresent(provider -> {
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED) {
                                        return;
                                    }
                                    UUID cardToDiscard = av.mandatoryId(Attributes.TARGET_CARD);
                                    if (!StandardGameActions.eligibleCombatCardsInHand(
                                            game, provider.controllerId()).contains(cardToDiscard)) {
                                        return;
                                    }
                                    StandardGameActions.discardCardFromHandWithoutDraw(
                                            game, provider.controllerId(), cardToDiscard);
                                    provider.markUsedInAction();
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                    action.reconcile();
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Haven Affinity} ({@code 100895}): unique, Tzimisce, cost 1 pool; put on any
     * Tzimisce vampire (ready or in torpor); when this Tzimisce blocks, combat cards may be played
     * during the resulting combat as if superior in all their Disciplines (wired in
     * {@link CardRequirements#hasSuperiorDiscipline}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder havenAffinity(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> tzimisceVampire = allOf(
                isVampire(),
                hasClan(CLAN_TZIMISCE),
                anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Haven Affinity")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_TZIMISCE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(CLAN_TZIMISCE),
                                (game, subject) -> game.views().anyMatch(
                                        v -> v.isInPlay() && !v.isAnyContested()
                                                && tzimisceVampire.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tzimisce vampire to receive Haven Affinity")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && tzimisceVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(target -> target.isInPlay() && !target.isAnyContested()
                                        && tzimisceVampire.test(game, target))
                                .ifPresentOrElse(
                                        target -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Haven Uncovered} ({@code 100897}): put on any ready vampire; other minions
     * controlled by a different Methuselah may enter combat with this vampire as a
     * {@code +1 stealth (D)} action; this vampire may burn this card as a {@code +1 stealth (D)}
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder havenUncovered(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyVampire = allOf(isVampire(), isReady());
        return CardBuilder.create(id)
                .name("Haven Uncovered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game.views().anyMatch(
                                v -> v.isInPlay() && !v.isAnyContested() && readyVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to receive Haven Uncovered")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && readyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && readyVampire.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Haven Uncovered: Enter Combat")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .enterCombat()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || subject == null || subject.isAnyContested()) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null
                                    && host.isInPlay()
                                    && !host.isAnyContested()
                                    && isReady().test(game, host)
                                    && !host.id().equals(subject.id())
                                    && !Objects.equals(host.controllerId(), subject.controllerId());
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the vampire with Haven Uncovered to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .filter(p -> isActiveInPlayPermanent(av.game(), p))
                                        .flatMap(View::attachedTo)
                                        .filter(h -> h.isInPlay() && !h.isAnyContested()
                                                && isReady().test(av.game(), h))
                                        .map(h -> List.of(h.id()))
                                        .orElse(List.of()))
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Haven Uncovered: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(c -> isActiveInPlayPermanent(game, c))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c)))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && Optional.of(subject.id()).equals(provider.attachedToId())));
    }

    /**
     * Builds {@code Heartblood of the Clan} ({@code 100906}): Banu Haqim unique location, cost 1
     * pool; any Banu Haqim may add 1 blood from the blood bank to this card as an undirected action
     * ({@code [LSJ 20080604]}); during your influence phase, move any amount of blood from this
     * card to a Banu Haqim in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heartbloodOfTheClan(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Heartblood of the Clan")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Heartblood of the Clan: Add 1 Blood")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .requiredClans(MasterCardHelpers.CLAN_BANU_HAQIM)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .or(() -> action.optionalId(Attributes.PROVIDER)
                                                .flatMap(lid -> MasterCardHelpers.findView(game, lid)))
                                        .filter(loc -> isActiveInPlayPermanent(game, loc))
                                        .ifPresent(loc -> {
                                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null && !subject.isAnyContested()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_to_uncontrolled")
                        .name("Heartblood of the Clan: Move Blood to Uncontrolled Banu Haqim")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && isNotInCancelOrPayCost(game)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && !MasterCardHelpers.uncontrolledMatching(
                                        game,
                                        player.id(),
                                        v -> vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(game, v))
                                .isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled Banu Haqim to receive blood")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> MasterCardHelpers.uncontrolledMatching(
                                        av.game(),
                                        av.controllerId(),
                                        v -> vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(av.game(), v)))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to move from Heartblood of the Clan")
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.provider()
                                        .map(p -> p.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(1)))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isActiveInPlayPermanent(game, loc))
                                .ifPresent(loc -> {
                                    int avail = loc.optionalInteger(Attributes.BLOOD, 0);
                                    if (avail <= 0) {
                                        return;
                                    }
                                    int move = Math.min(avail, Math.max(1, av.optionalInteger(Attributes.AMOUNT, avail)));
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                            .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.UNCONTROLLED
                                                    && av.controllerId().equals(unc.controllerId())
                                                    && vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(game, unc))
                                            .ifPresent(unc -> {
                                                int remaining = avail - move;
                                                loc.set(Attributes.BLOOD, remaining > 0 ? String.valueOf(remaining) : null);
                                                unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + move);
                                                game.reconcile();
                                            });
                                })));
    }

    /**
     * Builds {@code Heidelberg Castle, Germany} ({@code 100908}): unique location, cost 2 pool;
     * lock outside an action to transfer blood, equipment, and/or retainers (including simultaneous
     * swaps) between any two ready vampires you control ({@code [LSJ 19980831]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heidelbergCastleGermany(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.transferBetweenReadyVampiresLocation(
                id,
                "Heidelberg Castle, Germany",
                true,
                2,
                isVampire(),
                false,
                true);
    }

    /**
     * Builds {@code High Museum of Art, Atlanta} ({@code 100926}): unique location; gain 4 pool
     * when put into play or gaining control; burn 4 pool when losing control (including when burned
     * or becoming contested); any vampire may steal it as a {@code (D)} action. Contest and
     * control-transfer pool hooks are handled centrally by {@code View.contest()},
     * {@code StandardTriggers}, and {@code StandardGameActions.transferPermanentControl(...)}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highMuseumOfArtAtlanta(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("High Museum of Art, Atlanta")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().or(av::subject).ifPresent(loc -> {
                                loc.set(Attributes.OPTION, "ENTERING");
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                loc.set(Attributes.OPTION, (String) null);
                                if (isActiveInPlayPermanent(game, loc) && !ctrl.isOusted()) {
                                    ctrl.set(Attributes.POOL, ctrl.pool() + 4);
                                    ctrl.reconcile();
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal High Museum of Art, Atlanta")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .or(() -> action.optionalId(Attributes.PROVIDER)
                                                .flatMap(lid -> MasterCardHelpers.findView(game, lid)))
                                        .filter(loc -> isActiveInPlayPermanent(game, loc))
                                        .filter(loc -> !Objects.equals(loc.controllerId(), action.actingPlayerId()))
                                        .ifPresent(loc -> StandardGameActions.transferPermanentControl(
                                                game, loc, action.actingPlayer()))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

    /**
     * Builds {@code Hospital Food} ({@code 100938}): unique location, requires a ready Anarch;
     * lock when an Anarch announces a hunt action ({@link ActionState#AS_THE_ACTION_IS_ANNOUNCED});
     * if that hunt action succeeds, the Anarch gains {@code +1} additional blood
     * ({@code [RTR 20030519]}, {@code [LSJ 20050720-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hospitalFood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Hospital Food")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .sect(Sect.ANARCH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyVampireOfSect(Sect.ANARCH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bonus_hunt")
                        .name("Hospital Food: Lock for +1 Hunt Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && isNotInCancelOrPayCost(game)
                                && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.HUNT)
                                .map(ActionView::actingMinion)
                                .filter(actor -> actor != null && !actor.isAnyContested()
                                        && isMinion().test(game, actor)
                                        && hasSect(Sect.ANARCH).test(game, actor))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p)
                                        && !p.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(p -> game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                && a.actionKind() == ActionKind.HUNT)
                                        .ifPresent(action -> {
                                            View actor = action.actingMinion();
                                            if (actor == null || actor.isAnyContested()
                                                    || !isMinion().test(game, actor)
                                                    || !hasSect(Sect.ANARCH).test(game, actor)) {
                                                return;
                                            }
                                            p.set(Attributes.LOCKED, true);
                                            action.set(Attributes.HUNT_AMOUNT,
                                                    action.optionalInteger(Attributes.HUNT_AMOUNT, 0) + 1);
                                            action.reconcile();
                                            game.reconcile();
                                        }))));
    }

    /**
     * Builds {@code Hostile Takeover} ({@code 100939}): Ventrue, cost 1 pool; choose a vampire
     * with capacity 6 or less and conduct an open-format pool auction ({@code [LSJ 19990104]},
     * {@code [LSJ 19990825]}): the controller may bid up to {@code 2×} their pool and pays
     * {@code ceil(bid / 2)} to the blood bank if they win; any other Methuselah may bid up to
     * their pool and pays the winning bid to the vampire's controller before taking control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hostileTakeover(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> cap6OrLessVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && MasterCardHelpers.capacityOf(v) <= 6;
        return CardBuilder.create(id)
                .name("Hostile Takeover")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_VENTRUE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_VENTRUE),
                                (game, subject) -> game.views().anyMatch(v -> cap6OrLessVampire.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity 6 or less for Hostile Takeover")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> cap6OrLessVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            UUID conductorId = av.controllerId();
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> cap6OrLessVampire.test(game, v))
                                    .orElse(null);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (target == null) {
                                return;
                            }
                            GameView gv = game.view();
                            gv.set(Attributes.HOSTILE_TAKEOVER_TARGET, target.id());
                            gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BID, 0);
                            gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BIDDER, (String) null);
                            gv.set(Attributes.HOSTILE_TAKEOVER_PASSERS, "");
                            advanceHostileTakeoverAuction(game, conductorId, true);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(HOSTILE_TAKEOVER_BID)
                        .name("Hostile Takeover: Bid Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose your pool bid for Hostile Takeover (0 to pass)")
                                .min(0)
                                .max(av -> hostileTakeoverMaxBid(av.game(), av.controllerId()))
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> resolveHostileTakeoverBid(game, av)));
    }

    /**
     * Builds {@code Houngan} ({@code 100940}): unique, Samedi, cost 1 pool; attach to a ready
     * Samedi you control; during your unlock phase this Samedi gains 1 blood from the bank and may
     * lock once per turn for an additional blood; any other Samedi may move this card to self as a
     * {@code +1 stealth} action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder houngan(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockGainId = id + ":unlock_gain";
        String lockExtraId = id + ":lock_extra_blood";
        return CardBuilder.create(id)
                .name("Houngan")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_SAMEDI)
                .poolCost(1)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 1, MasterCardHelpers.CLAN_SAMEDI,
                        allOf(isReady(), vampireOfClan(MasterCardHelpers.CLAN_SAMEDI)), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockGainId)
                        .name("Houngan: Attached Samedi Gains 1 Blood")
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
                                && isNotInCancelOrPayCost(game)
                                && !provider.isUsedThisTurn(unlockGainId)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.attachedTo()
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && isReady().test(game, host))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(src -> isActiveInPlayPermanent(game, src)
                                        && !src.isUsedThisTurn(unlockGainId))
                                .ifPresent(src -> {
                                    src.markUsedThisTurn(unlockGainId);
                                    src.attachedTo()
                                            .filter(host -> host.isInPlay() && !host.isAnyContested()
                                                    && isReady().test(game, host))
                                            .ifPresent(samedi -> StandardGameActions.gainBloodCapped(samedi, 1));
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(lockExtraId)
                        .name("Houngan: Lock Samedi for +1 Blood")
                        .use()
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_SAMEDI))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && isNotInCancelOrPayCost(game)
                                && !provider.isUsedThisTurn(lockExtraId)
                                && subject != null
                                && !subject.isAnyContested()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && Optional.of(subject.id()).equals(provider.attachedToId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(src -> isActiveInPlayPermanent(game, src)
                                        && !src.isUsedThisTurn(lockExtraId))
                                .ifPresent(src -> av.subject()
                                        .filter(samedi -> samedi.isInPlay() && !samedi.isAnyContested()
                                                && isReadyAndUnlocked().test(game, samedi)
                                                && Optional.of(samedi.id()).equals(src.attachedToId()))
                                        .ifPresent(samedi -> {
                                            src.markUsedThisTurn(lockExtraId);
                                            samedi.set(Attributes.LOCKED, true);
                                            StandardGameActions.gainBloodCapped(samedi, 1);
                                            game.reconcile();
                                        }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move")
                        .name("Houngan: Move to Self (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredClans(MasterCardHelpers.CLAN_SAMEDI)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor == null || !actor.isInPlay() || actor.isAnyContested()
                                            || !isReady().test(game, actor)) {
                                        return;
                                    }
                                    action.sourceCard()
                                            .or(() -> action.optionalId(Attributes.PROVIDER)
                                                    .flatMap(pid -> MasterCardHelpers.findView(game, pid)))
                                            .filter(card -> isActiveInPlayPermanent(game, card))
                                            .filter(card -> !Optional.of(actor.id()).equals(card.attachedToId()))
                                            .ifPresent(card -> {
                                                card.set(Attributes.CONTROLLER, actor.controllerId());
                                                actor.attachView(card);
                                                card.syncProvidedGameActions();
                                                game.reconcile();
                                            });
                                }))
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_SAMEDI))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !Optional.of(subject.id()).equals(provider.attachedToId())));
    }

    /**
     * Builds {@code House of Sorrow} ({@code 100942}): unique location, cost 1 pool; lock to
     * unlock any locked non-minion card you control (excluding cards attached to torpor or
     * incapacitated minions); neither card unlocks as normal during your next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder houseOfSorrow(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("House of Sorrow")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_card")
                        .name("House of Sorrow: Lock to Unlock Non-Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && isNotInCancelOrPayCost(game)
                                && !eligibleLockedNonMinionCards(game, subject.id(), provider.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a locked non-minion card you control to unlock")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> eligibleLockedNonMinionCards(
                                        av.game(),
                                        av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p)
                                        && !p.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(p -> av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                        .filter(c -> isEligibleHouseOfSorrowTarget(game, c, av.controllerId(), p.id()))
                                        .ifPresent(target -> {
                                            p.set(Attributes.LOCKED, true);
                                            p.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            target.set(Attributes.LOCKED, false);
                                            target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            game.reconcile();
                                        }))));
    }

    /**
     * Builds {@code Humanitas} ({@code 100943}): unique master; attach to a ready vampire you
     * control; grants passive {@code +1 stealth} and {@code -1} rescue blood cost
     * ({@code [PIB 20110918]}, {@code [LSJ 20020304-2]}) when attempting to rescue a vampire from
     * torpor; attached vampire cannot commit diablerie.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder humanitas(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyVampire = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("Humanitas")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action == null || actingMinion == null) {
                            return 0;
                        }
                        if (action.actionKind() != ActionKind.RESCUE
                                || StandardGameActions.RESCUE_SELF.equals(action.definition().id())) {
                            return 0;
                        }
                        return isReady().test(game, actingMinion)
                                && Optional.of(actingMinion.id()).equals(source.attachedToId())
                                ? 1 : 0;
                    }

                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (actingMinion == null
                                || !Optional.of(actingMinion.id()).equals(source.attachedToId())) {
                            return Optional.empty();
                        }
                        boolean isDiablerie = StandardGameActions.DIABLERIE.equals(actionDefId)
                                || (actionDefId != null && game.actionDefinitions().findById(actionDefId)
                                .map(ad -> ad.actionKind() == ActionKind.DIABLERIE)
                                .orElse(false));
                        return isDiablerie
                                ? Optional.of("This vampire cannot commit diablerie (Humanitas)")
                                : Optional.empty();
                    }

                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (action != null && actingMinion != null
                                && action.actionKind() == ActionKind.DIABLERIE
                                && Optional.of(actingMinion.id()).equals(source.attachedToId())) {
                            return Optional.of("This vampire cannot commit diablerie (Humanitas)");
                        }
                        return Optional.empty();
                    }
                })
                .rescueCostModifier((game, source, actor, target) ->
                        actor != null && target != null
                                && !actor.id().equals(target.id())
                                && isReady().test(game, actor)
                                && Optional.of(actor.id()).equals(source.attachedToId())
                                ? -1 : 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView p
                                && game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                && p.id().equals(v.controllerId())
                                && readyVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to receive Humanitas")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && readyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && av.controllerId().equals(host.controllerId())
                                        && readyVampire.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code The Hungry Coyote} ({@code 100945}): unique location, cost 2 pool; Sabbat
     * vampires you control get {@code +1 hunt} ({@code [RTR 20030519]}, {@code [RTR 20180511]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theHungryCoyote(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Hungry Coyote")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .actionModifier(LibraryActionModifiers.hungryCoyoteHuntBonus())
                .gameAction(StandardGameActions.locationPlay(2, null));
    }

    /**
     * Builds {@code The Hunt Club} ({@code 100946}): unique master; put on any ready vampire;
     * grants passive {@code +1 stealth} when attempting diablerie; forbids this vampire from
     * casting votes or ballots during a Blood Hunt referendum called on this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theHuntClub(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyVampire = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("The Hunt Club")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action != null && actingMinion != null
                                && action.actionKind() == ActionKind.DIABLERIE
                                && Optional.of(actingMinion.id()).equals(source.attachedToId())) {
                            return 1;
                        }
                        return 0;
                    }
                })
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public boolean isMinionForbiddenFromVoting(
                            Game game, ReferendumView referendum, View source, View minion) {
                        if (referendum == null || source == null || minion == null
                                || !isActiveInPlayPermanent(game, source)) {
                            return false;
                        }
                        boolean isBloodHunt = referendum.isBloodHunt()
                                || StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(referendum.definition().id());
                        if (!isBloodHunt) {
                            return false;
                        }
                        return Optional.of(minion.id()).equals(source.attachedToId())
                                && referendum.optionalId(Attributes.TARGET_MINION)
                                .map(minion.id()::equals)
                                .orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game.views().anyMatch(
                                v -> v.isInPlay() && !v.isAnyContested() && readyVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to receive The Hunt Club")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && readyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && readyVampire.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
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

    private static boolean isNotInCancelOrPayCost(Game game) {
        GameWindow window = game.view().currentWindow();
        return window != GameWindow.CANCEL_WINDOW && window != GameWindow.PAY_COST;
    }

    private static boolean isEquipmentCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        return type != null && List.of(type.split("/")).contains(TYPE_EQUIPMENT);
    }

    private static boolean isControlledInPlayAnarch(Game game, UUID controllerId, View minion) {
        return game != null
                && controllerId != null
                && minion != null
                && minion.isInPlay()
                && !minion.isAnyContested()
                && controllerId.equals(minion.controllerId())
                && isMinion().test(game, minion)
                && hasSect(Sect.ANARCH).test(game, minion);
    }

    private static List<UUID> controlledInPlayAnarchIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isControlledInPlayAnarch(game, controllerId, v))
                .map(View::id)
                .toList();
    }

    private static String encodeUuidList(List<UUID> ids) {
        return ids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }

    private static void syncHackerspaceAnarchs(Game game, View hackerspace) {
        UUID ctrlId = hackerspace.controllerId();
        if (ctrlId == null) {
            return;
        }
        List<UUID> currentIds = controlledInPlayAnarchIds(game, ctrlId);
        Set<UUID> seen = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(
                hackerspace.optionalString(Attributes.HACKERSPACE_SEEN_ANARCHS).orElse("")));
        int added = 0;
        for (UUID anarchId : currentIds) {
            if (!seen.contains(anarchId)) {
                added++;
            }
        }
        if (added > 0) {
            hackerspace.set(Attributes.COUNTERS, hackerspace.optionalInteger(Attributes.COUNTERS, 0) + added);
        }
        hackerspace.set(Attributes.HACKERSPACE_SEEN_ANARCHS,
                currentIds.isEmpty() ? null : encodeUuidList(currentIds));
    }

    private static CostModifier.AlternateCostSource hackerspaceAlternateCostSource(String cardId) {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return availableCounters(context);
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return availableCounters(context);
            }

            private int availableCounters(CostModifier.CostContext context) {
                if (context == null
                        || context.game() == null
                        || context.payingPlayer() == null
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || (context.actionType() != null && context.actionType() != GameActionType.ACTION)
                        || !isEquipmentCard(context.card())) {
                    return 0;
                }
                Game game = context.game();
                UUID ctrlId = context.payingPlayer().id();
                if (context.payingMinion() != null) {
                    if (!isControlledInPlayAnarch(game, ctrlId, context.payingMinion())) {
                        return 0;
                    }
                } else if (game.views().noneMatch(v -> isControlledInPlayAnarch(game, ctrlId, v))) {
                    return 0;
                }
                return game.views()
                        .filter(v -> isActiveInPlayPermanent(game, v)
                                && ctrlId.equals(v.controllerId())
                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                        .sum();
            }
        };
    }

    private static GameActionDefinitionBuilder hackerspacePayAction(String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && isEligibleHackerspacePayCost(game, subject.id(), remAttr))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how many Hackerspace counters to spend")
                        .min(av -> 1)
                        .max(av -> {
                            int counters = av.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(av.game())
                                    .map(pay -> pay.optionalInteger(remAttr, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, av) -> av.provider()
                        .filter(provider -> isActiveInPlayPermanent(game, provider)
                                && isEligibleHackerspacePayCost(game, av.controllerId(), remAttr))
                        .ifPresent(provider -> {
                            int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                            int rem = CardCostCalculator.findActivePayCostView(game)
                                    .map(pay -> pay.optionalInteger(remAttr, 0))
                                    .orElse(0);
                            int amount = Math.min(rem, av.optionalInteger(Attributes.AMOUNT, 0));
                            if (amount <= 0 || amount > counters) {
                                return;
                            }
                            int remaining = counters - amount;
                            provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                            CardCostCalculator.reduceRemainingCost(game, blood ? amount : 0, blood ? 0 : amount);
                            game.reconcile();
                        }));
    }

    private static boolean isEligibleHackerspacePayCost(Game game, UUID playerId, String remAttr) {
        return CardCostCalculator.findActivePayCostView(game)
                .filter(pay -> playerId.equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                        .flatMap(mid -> MasterCardHelpers.findView(game, mid))
                        .filter(m -> isControlledInPlayAnarch(game, playerId, m))
                        .isPresent())
                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                .filter(cardView -> !cardView.isInPlay())
                .flatMap(View::optionalCard)
                .filter(MasterShard3StubHelpersH::isEquipmentCard)
                .isPresent();
    }

    private static boolean canPlayHangingFermataThisTurn(Game game, PlayerView player) {
        if (game == null || player == null) {
            return false;
        }
        int lastRound = player.optionalInteger(Attributes.HANGING_FERMATA_LAST_TURN, Integer.MIN_VALUE);
        if (lastRound == Integer.MIN_VALUE) {
            return true;
        }
        int currentRound = game.view().optionalInteger(Attributes.ROUND, 1);
        int activePlayers = Math.max(1, (int) game.view().players().stream()
                .filter(p -> !p.isOusted())
                .count());
        int delta = currentRound - lastRound;
        return delta <= 0 || delta > activePlayers;
    }

    private static List<UUID> youngerContractableVampires(Game game, int maxExclusiveCapacity) {
        if (maxExclusiveCapacity <= 0) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && canReceiveContract().test(game, v)
                        && MasterCardHelpers.capacityOf(v) < maxExclusiveCapacity)
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleJudgmentLockers(
            Game game, UUID playerId, BiPredicate<Game, View> indOrAnarchBanu) {
        int minTargetCap = game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && canReceiveContract().test(game, v))
                .mapToInt(MasterCardHelpers::capacityOf)
                .min()
                .orElse(Integer.MAX_VALUE);
        if (minTargetCap == Integer.MAX_VALUE) {
            return List.of();
        }
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay() && !v.isAnyContested()
                        && isReadyAndUnlocked().test(game, v)
                        && indOrAnarchBanu.test(game, v)
                        && MasterCardHelpers.capacityOf(v) > minTargetCap)
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleHouseOfSorrowTarget(
            Game game, View candidate, UUID controllerId, UUID excludeId) {
        if (candidate == null
                || !(candidate instanceof CardView)
                || !candidate.isInPlay()
                || candidate.isAnyContested()
                || !controllerId.equals(candidate.controllerId())
                || Objects.equals(candidate.id(), excludeId)
                || isMinion().test(game, candidate)
                || !candidate.optionalBoolean(Attributes.LOCKED, false)) {
            return false;
        }
        Optional<View> attachedHost = candidate.attachedTo();
        if (attachedHost.isPresent() && isMinion().test(game, attachedHost.get())) {
            View host = attachedHost.get();
            return host.isInPlay() && !host.isAnyContested() && isReady().test(game, host);
        }
        return true;
    }

    private static List<View> eligibleLockedNonMinionCards(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> isEligibleHouseOfSorrowTarget(game, v, controllerId, excludeId))
                .toList();
    }

    private static int hostileTakeoverMaxBid(Game game, UUID bidderId) {
        if (game == null || bidderId == null || !game.hasView(bidderId)) {
            return 0;
        }
        PlayerView bidder = game.view().player(bidderId);
        if (bidder == null || bidder.isOusted()) {
            return 0;
        }
        View target = game.view().optionalId(Attributes.HOSTILE_TAKEOVER_TARGET)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .orElse(null);
        int pool = Math.max(0, bidder.pool());
        boolean isTargetController = target != null && bidderId.equals(target.controllerId());
        return isTargetController ? pool * 2 : pool;
    }

    private static List<UUID> clockwiseActivePlayers(Game game, UUID startPlayerId) {
        List<UUID> order = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        PlayerView current = startPlayerId != null && game.hasView(startPlayerId)
                ? game.view().player(startPlayerId)
                : game.view().activePlayer();
        while (current != null && visited.add(current.id())) {
            if (!current.isOusted()) {
                order.add(current.id());
            }
            current = current.prey();
        }
        for (PlayerView pv : game.view().players()) {
            if (!pv.isOusted() && visited.add(pv.id())) {
                order.add(pv.id());
            }
        }
        return order;
    }

    private static void resolveHostileTakeoverBid(Game game, GameActionView av) {
        GameView gv = game.view();
        UUID bidderId = av.controllerId();
        int highBid = gv.optionalInteger(Attributes.HOSTILE_TAKEOVER_HIGH_BID, 0);
        int maxBid = hostileTakeoverMaxBid(game, bidderId);
        int submitted = Math.min(maxBid, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
        if (submitted > highBid) {
            gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BID, submitted);
            gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BIDDER, bidderId);
            gv.set(Attributes.HOSTILE_TAKEOVER_PASSERS, "");
        } else {
            Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(
                    gv.optionalString(Attributes.HOSTILE_TAKEOVER_PASSERS).orElse("")));
            passers.add(bidderId);
            gv.set(Attributes.HOSTILE_TAKEOVER_PASSERS, encodeUuidList(new ArrayList<>(passers)));
        }
        advanceHostileTakeoverAuction(game, bidderId, false);
    }

    private static void advanceHostileTakeoverAuction(Game game, UUID fromPlayerId, boolean includeFromPlayer) {
        GameView gv = game.view();
        View target = gv.optionalId(Attributes.HOSTILE_TAKEOVER_TARGET)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .orElse(null);
        if (target == null) {
            clearHostileTakeoverState(gv);
            return;
        }
        int highBid = gv.optionalInteger(Attributes.HOSTILE_TAKEOVER_HIGH_BID, 0);
        UUID highBidderId = gv.optionalId(Attributes.HOSTILE_TAKEOVER_HIGH_BIDDER).orElse(null);
        Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(
                gv.optionalString(Attributes.HOSTILE_TAKEOVER_PASSERS).orElse("")));
        List<UUID> order = clockwiseActivePlayers(game, fromPlayerId);
        int startIndex = includeFromPlayer ? 0 : 1;
        for (int i = startIndex; i < order.size(); i++) {
            UUID candidateId = order.get(i);
            if (candidateId.equals(highBidderId) || passers.contains(candidateId)) {
                continue;
            }
            if (hostileTakeoverMaxBid(game, candidateId) <= highBid) {
                passers.add(candidateId);
                continue;
            }
            gv.set(Attributes.HOSTILE_TAKEOVER_PASSERS, encodeUuidList(new ArrayList<>(passers)));
            StandardGameActions.openFollowUpPrompt(game, HOSTILE_TAKEOVER_BID, candidateId, candidateId, null);
            return;
        }
        finalizeHostileTakeoverAuction(game, target, highBid, highBidderId);
    }

    private static void finalizeHostileTakeoverAuction(
            Game game, View target, int highBid, UUID highBidderId) {
        GameView gv = game.view();
        clearHostileTakeoverState(gv);
        if (highBidderId == null || highBid <= 0 || !game.hasView(highBidderId)) {
            game.reconcile();
            return;
        }
        PlayerView winner = gv.player(highBidderId);
        if (winner == null || winner.isOusted()) {
            game.reconcile();
            return;
        }
        UUID currentCtrlId = target.controllerId();
        PlayerView currentCtrl = currentCtrlId != null && game.hasView(currentCtrlId)
                ? gv.player(currentCtrlId)
                : null;
        if (currentCtrl != null && winner.id().equals(currentCtrl.id())) {
            int discountedCost = (highBid + 1) / 2;
            StandardGameActions.payPool(game, winner, discountedCost);
            GameEventHandler.enqueueCheckGameState(game);
            game.reconcile();
            return;
        }
        StandardGameActions.payPool(game, winner, highBid);
        if (currentCtrl != null && !currentCtrl.isOusted()) {
            currentCtrl.set(Attributes.POOL, currentCtrl.pool() + highBid);
            currentCtrl.reconcile();
        }
        if (!winner.isOusted()) {
            StandardGameActions.transferPermanentControl(game, target, winner);
        }
        GameEventHandler.enqueueCheckGameState(game);
        game.reconcile();
    }

    private static void clearHostileTakeoverState(GameView gv) {
        gv.set(Attributes.HOSTILE_TAKEOVER_TARGET, (String) null);
        gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BID, (String) null);
        gv.set(Attributes.HOSTILE_TAKEOVER_HIGH_BIDDER, (String) null);
        gv.set(Attributes.HOSTILE_TAKEOVER_PASSERS, (String) null);
    }
}
