package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.AllocationArgument;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerRegistrationScope;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasNoArchetype;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Complete Master card implementations and audit remediations for all G-range Master cards in
 * {@link MasterCardsEtoH} ({@code 100798 Galaric's Legacy} through {@code 100872 Guru}).
 * <p>
 * Covers all 6 G-range stub implementations ({@code 100799 Gambit Accepted},
 * {@code 100830 Giovanni Discrimination}, {@code 100837 Glass Walker Pact},
 * {@code 100848 Grand Temple of Set}, {@code 100869 Guide and Mentor},
 * {@code 100870 Guinea-Bissau Carnival}) and all G-range audit remediations across all 24 cards.
 */
public final class MasterShard3StubHelpersG {

    private static final String CARD_ID_AYE = "100120";
    private static final String CLAN_BRUJAH_ANTITRIBU = "Brujah antitribu";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_ISHTARRI = "Ishtarri";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String TYPE_RETAINER = "Retainer";

    private MasterShard3StubHelpersG() {
    }

    /**
     * Builds {@code Galaric's Legacy} ({@code 100798}): trifle master; put on a ready non-titled,
     * non-Anarch vampire you control to change their actual sect to Anarch ({@code [LSJ 20100811]}).
     * Sect-change burn enforcement is handled by
     * {@link GameEventHandler} state checks without an overriding {@code SECT} attribute effect.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder galaricsLegacy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Galaric's Legacy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .makesAnarch()
                .trifle()
                .gameAction(StandardGameActions.galaricsLegacyMaster());
    }

    /**
     * Builds {@code Gambit Accepted} ({@code 100799}): master; requires at least 1 victory point;
     * lose 1 victory point and put in play; during your unlock phase, move 1 pool from your prey
     * to your pool. Predator {@code +1} VP on oust/withdrawal ({@code [RTR 20040501]}) and
     * surviving-controller {@code +1} VP on game end are handled in {@link GameView}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gambitAccepted(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Gambit Accepted")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.victoryPoints() >= 1)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl == null || ctrl.isOusted() || ctrl.victoryPoints() < 1) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            ctrl.set(Attributes.VICTORY_POINTS, ctrl.victoryPoints() - 1);
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_pool")
                        .name("Gambit Accepted: Move 1 Pool from Prey")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    if (ctrl == null || ctrl.isOusted()) {
                                        return;
                                    }
                                    PlayerView prey = ctrl.prey();
                                    if (prey == null || prey.isOusted()
                                            || prey.id().equals(ctrl.id())
                                            || prey.pool() <= 0) {
                                        return;
                                    }
                                    StandardGameActions.payPool(game, prey, 1);
                                    ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                    GameEventHandler.enqueueCheckGameState(game);
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Game of Malkav} ({@code 100800}): Malkavian master; each Methuselah secretly
     * chooses a number (1–6 for controller, 1–5 for others) and gains or burns that amount of pool
     * depending on whether another Methuselah chose exactly 1 less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gameOfMalkav(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Game of Malkav")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan(Clan.MALKAVIAN))
                        .evaluate(StandardGameActions::resolveGameOfMalkav));
    }

    /**
     * Builds {@code Gang Territory} ({@code 100803}): Brujah antitribu unique location, cost 2
     * pool; during your influence phase, lock to add 1 blood to a Brujah antitribu in your
     * uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangTerritory(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.uncontrolledBloodLocation(
                id, "Gang Territory", CLAN_BRUJAH_ANTITRIBU, 2, CLAN_BRUJAH_ANTITRIBU, null, true);
    }

    /**
     * Builds {@code Gangrel Atavism} ({@code 100804}): master; attach to a Gangrel vampire in play
     * (ready or in torpor); attached vampire gets {@code -1} bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangrelAtavism(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTarget = (game, v) -> isInPlayUncontestedVampire(game, v)
                && hasClan(Clan.GANGREL).test(game, v);
        return CardBuilder.create(id)
                .name("Gangrel Atavism")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.BLEED_AMOUNT, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validTarget))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Gangrel vampire to receive Gangrel Atavism")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> validTarget.test(game, target))
                                .ifPresentOrElse(
                                        target -> StandardGameActions.putPlayedMasterInPlay(game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Gangrel Conspiracy} ({@code 100805}): Gangrel antitribu out-of-turn master
     * (playable on your own turn); cancel a Blood Hunt referendum that passed on a Gangrel
     * antitribu after votes and ballots have been cast ({@code [LSJ 20081203-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangrelConspiracy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Gangrel Conspiracy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_GANGREL_ANTITRIBU)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(
                                controlsReadyClan(Clan.GANGREL_ANTITRIBU),
                                (game, subject) -> isGangrelAntitribuBloodHuntBurnPending(game)))
                        .evaluate((game, av) -> {
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> isGangrelAntitribuBloodHuntBurnPending(game, r))
                                    .orElse(null);
                            if (ref != null) {
                                ref.set(Attributes.BLOOD_HUNT_BURN_PENDING, false);
                                ref.endUnsuccessfullyAndCleanup();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Gangrel Revel} ({@code 100807}): unique Gangrel master, cost 1 pool; put in
     * play; Gangrel vampires you control get {@code +1} strength (via global
     * {@link Attributes#STRENGTH} {@link AttributeEffect}); non-Ravnos minions (including allies
     * and Imbued) can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangrelRevel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Gangrel Revel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_GANGREL)
                .poolCost(1)
                .attributeEffect(gangrelRevelStrengthEffect())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(controlsReadyClan(Clan.GANGREL))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                        }))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Gangrel Revel: Burn",
                        allOf(isMinion(), not(hasClan(Clan.RAVNOS))),
                        0));
    }

    /**
     * Builds {@code Garibaldi-Meucci Museum} ({@code 100809}): unique location; lock and burn 1
     * pool during your unlock phase to exchange a card in hand for a card in your ash heap
     * requiring an Anarch ({@code [LSJ 20000222]}, {@code [ANK 20250320]}); or lock before range
     * is determined to end combat involving an Anarch you control and another Anarch via
     * {@link CombatView#endCombatViaEndOfRound()} ({@code [RTR 20001020]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder garibaldiMeucciMuseum(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Garibaldi-Meucci Museum")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":exchange")
                        .name("Garibaldi-Meucci Museum: Exchange Hand Card for Anarch Card in Ash Heap")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST)),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && subject instanceof PlayerView ctrl
                                && !ctrl.hand().isEmpty()
                                && ctrl.ashHeap().stream().anyMatch(StandardGameActions::requiresAnarch))
                        .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                                .description("Choose a card from your hand to exchange for an Anarch card in your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card in your ash heap requiring an Anarch to put into your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(StandardGameActions::requiresAnarch)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> resolveGaribaldiExchange(game, av)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Garibaldi-Meucci Museum: End Anarch Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && isAnarchVsAnarchBeforeRangeCombat(game, provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, provider, ctrl)
                                    || !isAnarchVsAnarchBeforeRangeCombat(game, provider.controllerId())) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Giant's Blood} ({@code 100824}): master, once per game (cancel-safe via
     * {@link GameEventHandler}); choose an in-play uncontested vampire ({@code [LSJ 20061109]}) to
     * gain enough blood to reach full capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giantsBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Giant's Blood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game != null
                                && !game.view().optionalBoolean(Attributes.GIANTS_BLOOD_PLAYED, false)
                                && game.views().anyMatch(v -> isInPlayUncontestedVampire(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in play to fill to full capacity")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isInPlayUncontestedVampire(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            game.view().set(Attributes.GIANTS_BLOOD_PLAYED, true);
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayUncontestedVampire(game, v))
                                    .ifPresent(target -> {
                                        int cap = target.integerValue(Attributes.CAPACITY, 0).value();
                                        int before = target.optionalInteger(Attributes.BLOOD, 0);
                                        int gained = Math.max(0, cap - before);
                                        if (gained > 0) {
                                            target.set(Attributes.BLOOD, cap);
                                            String name = target.optionalCard().map(Card::name).orElse("Vampire");
                                            game.view().appendActionLogDetail(
                                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                    name + " gained " + gained + " blood (full capacity)");
                                        }
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Gift of Experience} ({@code 100826}): master; lock an unlocked unmerged
     * vampire you control in play (ready or torpor) and merge it with its counterpart from your
     * crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giftOfExperience(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Gift of Experience")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .argument(StandardGameActions.controlledUnlockedUnmergedVampireArgument(
                                Attributes.TARGET_MINION))
                        .usable(controlsMinionMatching(allOf(
                                isVampire(),
                                anyOf(isReady(), isInTorpor()),
                                (game, v) -> !v.isAnyContested(),
                                not(isLocked()),
                                not(isMerged()))))
                        .evaluate((game, av) -> {
                            StandardGameActions.resolveGiftOfExperience(game, av);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Giovanni Discrimination} ({@code 100830}): unique master, cost 1 pool; put in
     * play; any Giovanni burns 1 additional blood when attempting to block an action (via
     * {@link ActionModifier#blockAttemptBloodCost}); any minion may burn this card as a directed
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giovanniDiscrimination(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Giovanni Discrimination")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodCost(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        return blocker != null
                                && isVampire().test(game, blocker)
                                && hasClan(Clan.GIOVANNI).test(game, blocker)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Giovanni Discrimination", isMinion(), 0));
    }

    /**
     * Builds {@code Gird Minions} ({@code 100831}): master; move any number of blood counters from
     * your pool to one or more vampires you control via {@link AllocationArgument}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder girdMinions(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Gird Minions")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !controlledInPlayVampires(game, p.id()).isEmpty()))
                        .argument(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                .description("Choose blood counters to move from your pool to one or more vampires you control")
                                .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> controlledInPlayVampires(av.game(), av.controllerId()))
                                .totalRange(
                                        av -> 1,
                                        av -> Math.max(1, av.game().view().player(av.controllerId()).pool()))
                                .minTargets(1)
                                .minPerTarget(1)
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> resolveGirdMinions(game, av)));
    }

    /**
     * Builds {@code Glass Walker Pact} ({@code 100837}): unique Giovanni master, cost 2 pool; put
     * in play; during your unlock phase, burn the top card of your library to move 1 blood from a
     * ready locked vampire to a ready Giovanni (burning this card if the burned card is a Master);
     * burns via state check if another Methuselah controls a werewolf.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder glassWalkerPact(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Glass Walker Pact")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_GIOVANNI)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Glass Walker Pact: Burn Top Library Card to Move 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView ctrl
                                && ctrl.id().equals(provider.controllerId())
                                && !ctrl.library().isEmpty()
                                && !glassWalkerSourceVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready locked vampire to move 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> glassWalkerSourceVampires(av.game()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready Giovanni vampire to receive 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> glassWalkerTargetGiovannis(
                                        av.game(), av.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                .build())
                        .evaluate((game, av) -> resolveGlassWalkerMoveBlood(game, av)))
                .trigger(TriggerDefinitionBuilder.create(id + ":werewolf_burn")
                        .name("Glass Walker Pact: Burn if Another Methuselah Controls a Werewolf")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(pact -> isActiveInPlayPermanent(game, pact))
                                .ifPresent(pact -> {
                                    UUID ctrlId = pact.controllerId();
                                    boolean opponentHasWerewolf = game.views().anyMatch(v ->
                                            isInPlayUncontestedMinion(game, v)
                                                    && ctrlId != null
                                                    && !ctrlId.equals(v.controllerId())
                                                    && CryptCardHelpers.isWerewolf(v));
                                    if (opponentHasWerewolf) {
                                        StandardGameActions.burnPermanentToAshHeap(game, pact);
                                    }
                                })));
    }

    /**
     * Builds {@code Glutton} ({@code 100839}): unique Ishtarri master, cost X pool (number of
     * Gluttons in your ash heap via {@code variablePoolCost}); put in play; lock to unlock a ready
     * Ishtarri you control who burns 1 blood (usable even at 0 blood per {@code [LSJ 19970707]});
     * any vampire can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder glutton(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Glutton")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_ISHTARRI)
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .variablePoolCost((game, av) -> countCardInAshHeap(game, av.controllerId(), id))
                        .usable(controlsReadyClan(Clan.ISHTARRI))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && canPayCardPool(countCardInAshHeap(game, player.id(), id))
                                .test(game, provider, subject))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Glutton: Unlock Ready Ishtarri (Burns 1 Blood)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST)),
                                MasterShard3StubHelpersG::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && !lockedReadyControlledIshtarri(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked ready Ishtarri you control to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> lockedReadyControlledIshtarri(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(ish -> isReadyUncontestedVampire(game, ish)
                                            && ctrl.id().equals(ish.controllerId())
                                            && ish.optionalBoolean(Attributes.LOCKED, false)
                                            && hasClan(Clan.ISHTARRI).test(game, ish))
                                    .ifPresent(ish -> {
                                        card.set(Attributes.LOCKED, true);
                                        ish.set(Attributes.LOCKED, false);
                                        if (ish.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(ish, 1);
                                        }
                                        game.reconcile();
                                    });
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Glutton", isVampire(), 0));
    }

    /**
     * Builds {@code Golconda: Inner Peace} ({@code 100842}): master; remove a vampire with
     * capacity 8 or more from the game and grant their controller pool equal to capacity, unless
     * their controller burns 2 pool to cancel it as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder golcondaInnerPeace(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Golconda: Inner Peace")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(StandardGameActions.golcondaPlay());
    }

    /**
     * Builds {@code Goodnight, Sweet Prince} ({@code 100843}): Ravnos master, cost 2 pool;
     * requires a ready Ravnos (clan card) and at least one unlocked Ravnos in play (ready or
     * torpor); lock one of your unlocked Ravnos and move the top card of any non-empty crypt
     * ({@code [TOM 19960419]}, {@code [RTR 20000501]}) to that Methuselah's ash heap; if it is a
     * Prince, gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder goodnightSweetPrince(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> unlockedInPlayRavnos = (game, v) -> isInPlayUncontestedVampire(game, v)
                && hasClan(Clan.RAVNOS).test(game, v)
                && !v.optionalBoolean(Attributes.LOCKED, false);
        return CardBuilder.create(id)
                .name("Goodnight, Sweet Prince")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_RAVNOS)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(allOf(
                                controlsReadyClan(Clan.RAVNOS),
                                controlsMinionMatching(unlockedInPlayRavnos),
                                (game, subject) -> game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.crypt().isEmpty())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an unlocked Ravnos you control in play to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && unlockedInPlayRavnos.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose top crypt card will be moved to their ash heap")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> resolveGoodnightSweetPrince(game, av, unlockedInPlayRavnos)));
    }

    /**
     * Builds {@code Grand Temple of Set} ({@code 100848}): unique Ministry location, cost 2 pool,
     * uses counters; during your master phase, move 1 counter from your pool to this card; during
     * your influence phase, lock and burn X counters (clearing {@link Attributes#COUNTERS} to
     * {@code null} when reaching 0 so state checks do not auto-burn the location) to steal a
     * vampire controlled by your prey with capacity less than X; any vampire can burn this card as
     * a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder grandTempleOfSet(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String addCounterId = id + ":add_counter";
        return CardBuilder.create(id)
                .name("Grand Temple of Set")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MINISTRY)
                .poolCost(2)
                .usesCounters()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.MINISTRY)))
                .providedGameAction(GameActionDefinitionBuilder.create(addCounterId)
                        .name("Grand Temple of Set: Move 1 Pool to Counter")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST)),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(addCounterId)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, loc)
                                    || loc.isUsedThisTurn(addCounterId)
                                    || !ctrl.id().equals(loc.controllerId())
                                    || ctrl.pool() < 1) {
                                return;
                            }
                            loc.markUsedThisTurn(addCounterId);
                            StandardGameActions.payPool(game, ctrl, 1);
                            loc.set(Attributes.COUNTERS, loc.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Grand Temple of Set: Lock and Burn X Counters to Steal Prey's Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && !stealablePreyVampiresForGrandTemple(game, provider, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by your prey to steal with Grand Temple of Set")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.provider()
                                        .map(loc -> stealablePreyVampiresForGrandTemple(
                                                av.game(), loc, av.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose number of counters to burn from Grand Temple of Set")
                                .min(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(v -> v.integerValue(Attributes.CAPACITY, 0).value() + 1)
                                        .orElse(1))
                                .max(av -> {
                                    int counters = av.provider()
                                            .map(loc -> loc.optionalInteger(Attributes.COUNTERS, 0))
                                            .orElse(1);
                                    int minBurn = av.optionalId(Attributes.TARGET_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value() + 1)
                                            .orElse(1);
                                    return Math.max(minBurn, counters);
                                })
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> resolveGrandTempleSteal(game, av)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Grand Temple of Set", isVampire(), 0));
    }

    /**
     * Builds {@code Great Symposium} ({@code 100853}): Kiasyd master, once per game; search your
     * crypt for a Kiasyd ({@code [ANK 20210304]}, fail-to-find allowed per {@code [LSJ 20100306]}),
     * reveal and move them to your uncontrolled region, shuffle crypt, then distribute 3 blood from
     * the blood bank among one or more Kiasyd in your uncontrolled region via follow-up
     * {@link AllocationArgument} prompt {@code 100853:distribute_blood}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder greatSymposium(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String distributePromptId = id + ":distribute_blood";
        return CardBuilder.create(id)
                .name("Great Symposium")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_KIASYD)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.KIASYD),
                                (game, subject) -> !wasOncePerGameCardPlayed(game, id)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Kiasyd from your crypt to move to your uncontrolled region (or none to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.cryptMatching(
                                        av.game(),
                                        av.controllerId(),
                                        c -> c.isVampire() && CLAN_KIASYD.equalsIgnoreCase(c.get(Card.CLAN))))
                                .build())
                        .evaluate((game, av) -> resolveGreatSymposiumPlay(game, av, id, distributePromptId)))
                .providedGameAction(GameActionDefinitionBuilder.create(distributePromptId)
                        .name("Great Symposium: Distribute 3 Blood Among Uncontrolled Kiasyd")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                .description("Choose how to distribute 3 blood among one or more Kiasyd in your uncontrolled region")
                                .targetEntityTypes(EntityType.CARD)
                                .candidates(av -> uncontrolledKiasydIds(av.game(), av.controllerId()))
                                .exactTotal(3)
                                .minTargets(1)
                                .minPerTarget(1)
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> resolveGreatSymposiumDistribution(game, av)));
    }

    /**
     * Builds {@code Grooming the Protégé} ({@code 100860}): master; move up to 3 blood from a
     * ready vampire you control to a younger vampire of the same clan in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder groomingTheProtege(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Grooming the Prot\u00e9g\u00e9")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(StandardGameActions.groomingTheProtegePlay());
    }

    /**
     * Builds {@code Guardian Angel} ({@code 100866}): master, cost 2 pool; put on a ready vampire
     * you control; bearer gets {@code +1} intercept during bleed actions directed at you; once each
     * combat, prevent 1 preventable damage (respecting {@link DamagePacket} restrictions and
     * offering packet selection via follow-up prompt {@code 100866:choose_packet} when multiple
     * packets are eligible); burns if bearer is in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guardianAngel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String choosePacketId = id + ":choose_packet";
        return CardBuilder.create(id)
                .name("Guardian Angel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .actionModifier(LibraryActionModifiers.guardianAngelBleedIntercept())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                (game, v) -> !v.isAnyContested())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to receive Guardian Angel")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyUncontestedVampire(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> av.controllerId().equals(host.controllerId())
                                        && isReadyUncontestedVampire(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_damage")
                        .name("Guardian Angel: Prevent 1 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> canActivateGuardianAngelPrevent(game, provider, subject))
                        .evaluate((game, av) -> resolveGuardianAngelPrevent(game, av, choosePacketId)))
                .providedGameAction(GameActionDefinitionBuilder.create(choosePacketId)
                        .name("Guardian Angel: Choose Damage Packet to Prevent")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a damage packet to prevent 1 damage with Guardian Angel")
                                .options(av -> guardianAngelPacketOptions(av))
                                .build())
                        .evaluate((game, av) -> resolveGuardianAngelPacketChoice(game, av)))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .name("Guardian Angel: Burn on Torpor")
                        .type(TriggerType.MINION_ENTER_TORPOR)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_state_burn")
                        .name("Guardian Angel: Burn While Host in Torpor")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(card -> card.attachedTo()
                                        .map(host -> host.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.TORPOR)
                                        .orElse(false))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Guide and Mentor} ({@code 100869}): master; put in play; a vampire you control
     * may search your library for a Master: Archetype and move 1 blood from the bank and that card
     * to themself as a {@code +1} stealth action costing X pool where X is the number of copies of
     * that archetype on minions you control (requirements and cost apply as normal; usable even if
     * the acting vampire already has an archetype per {@code [PIB 20110914]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guideAndMentor(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String chooseArchetypeId = id + ":choose_archetype";
        return CardBuilder.create(id)
                .name("Guide and Mentor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search_archetype")
                        .name("Guide and Mentor: Search for Archetype (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveGuideAndMentorAction(
                                        game, action, chooseArchetypeId)))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && Objects.equals(provider.controllerId(), subject.controllerId())))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseArchetypeId)
                        .name("Guide and Mentor: Choose Archetype from Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Archetype card from your library (or none to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> eligibleGuideAndMentorArchetypes(av))
                                .build())
                        .evaluate((game, av) -> resolveGuideAndMentorArchetypeChoice(game, av)));
    }

    /**
     * Builds {@code Guinea-Bissau Carnival} ({@code 100870}): master, once per game; put in play;
     * each Laibon gets {@code +X} stealth when hunting and gains {@code X + 1} additional blood
     * from the bank if successful, where {@code X} is the number of attached {@code Aye}
     * ({@code 100120}) cards; burns during your next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guineaBissauCarnival(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Guinea-Bissau Carnival")
                .type(MasterCardHelpers.MASTER_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (!isLaibonHunt(game, action, actingMinion)) {
                            return 0;
                        }
                        return countAttachedAye(game, actingMinion);
                    }

                    @Override
                    public int huntDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (!isLaibonHunt(game, action, actingMinion)) {
                            return 0;
                        }
                        return countAttachedAye(game, actingMinion) + 1;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game != null && !wasOncePerGameCardPlayed(game, id))
                        .evaluate((game, av) -> {
                            markOncePerGameCardPlayed(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Guinea-Bissau Carnival: Burn in Next Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Gurchon Hall} ({@code 100871}): unique hunting ground location, cost 3 pool,
     * requires a ready Cardinal or Regent; during your unlock phase, if you control at least two
     * ready vampires ({@code [PIB 20130221]}), move 1 blood from the blood bank to each of the two
     * oldest ready vampires you control (prompting on capacity ties via
     * {@code 100871:choose_second_oldest} or {@code 100871:choose_two_oldest} before applying the
     * one-hunting-ground-per-turn cap).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gurchonHall(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String chooseSecondId = id + ":choose_second_oldest";
        String chooseTwoId = id + ":choose_two_oldest";
        BiPredicate<Game, View> playReq = controlsMinionMatching(allOf(
                isReady(),
                isVampire(),
                (game, v) -> !v.isAnyContested(),
                vampireWithTitle(Title.CARDINAL, Title.REGENT)));
        return CardBuilder.create(id)
                .name("Gurchon Hall")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(3)
                .gameAction(MasterLocationActions.huntingGroundPlay(3, playReq))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Gurchon Hall: Move 1 Blood to Two Oldest Ready Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && hasEligibleGurchonHallPair(game, player.id()))
                        .evaluate((game, av) -> resolveGurchonHallGainBlood(game, av, chooseSecondId, chooseTwoId)))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseSecondId)
                        .name("Gurchon Hall: Choose Tied Second Oldest Ready Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the tied second oldest ready vampire to receive 1 blood from Gurchon Hall")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 1)
                                .candidates(av -> gurchonHallTiedCandidates(av))
                                .build())
                        .evaluate((game, av) -> resolveGurchonHallTieChoice(game, av, 1)))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseTwoId)
                        .name("Gurchon Hall: Choose Two Tied Oldest Ready Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose two tied oldest ready vampires to receive 1 blood from Gurchon Hall")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(2, 2)
                                .candidates(av -> gurchonHallTiedCandidates(av))
                                .build())
                        .evaluate((game, av) -> resolveGurchonHallTieChoice(game, av, 2)));
    }

    /**
     * Builds {@code Guru} ({@code 100872}): Sabbat archetype master; once per turn, when attached
     * ready uncontested vampire calls a non-Blood-Hunt referendum and it passes, gains 1 blood from
     * the blood bank after referendum effects apply ({@code [LSJ 20090115-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guru(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Guru")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, true));
    }

    // =========================================================================
    // Private Card Resolvers & Shared Predicates
    // =========================================================================

    private static AttributeEffect gangrelRevelStrengthEffect() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean test(View provider, View host) {
                if (provider == null || host == null || provider.game() == null) {
                    return false;
                }
                Game game = provider.game();
                return isActiveInPlayPermanent(game, provider)
                        && Objects.equals(provider.controllerId(), host.controllerId())
                        && isInPlayUncontestedVampire(game, host)
                        && hasClan(Clan.GANGREL).test(game, host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int base = Conversions.toInteger(current.value());
                return current.alter(String.valueOf(base + 1), "+1 strength from Gangrel Revel");
            }
        };
    }

    private static void resolveGaribaldiExchange(Game game, GameActionView av) {
        av.provider().ifPresent(provider -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            if (!isUnlockedActivePermanentControlledBy(game, provider, ctrl) || ctrl.pool() < 1) {
                return;
            }
            CardView handCard = av.optionalId(Attributes.SOURCE_CARD)
                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl.id().equals(c.ownerId()))
                    .orElse(null);
            CardView ashCard = av.optionalId(Attributes.TARGET_CARD)
                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrl.id().equals(c.ownerId())
                            && StandardGameActions.requiresAnarch(c))
                    .orElse(null);
            if (handCard == null || ashCard == null) {
                return;
            }
            provider.set(Attributes.LOCKED, true);
            StandardGameActions.payPool(game, ctrl, 1);
            handCard.set(Attributes.INDEX, ctrl.ashHeap().size());
            handCard.moveTo(Region.ASH_HEAP);
            ashCard.set(Attributes.INDEX, ctrl.hand().size());
            ashCard.moveTo(Region.HAND);
            GameEventHandler.enqueueCheckGameState(game);
            ctrl.reconcile();
            game.reconcile();
        });
    }

    private static boolean isAnarchVsAnarchBeforeRangeCombat(Game game, UUID controllerId) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.BEFORE_RANGE || controllerId == null) {
            return false;
        }
        View acting = combat.actingMinion();
        View defending = combat.defendingMinion();
        if (acting == null || defending == null) {
            return false;
        }
        boolean bothAnarchs = hasSect(Sect.ANARCH).test(game, acting)
                && hasSect(Sect.ANARCH).test(game, defending);
        boolean controlsOne = controllerId.equals(acting.controllerId())
                || controllerId.equals(defending.controllerId());
        return bothAnarchs && controlsOne;
    }

    private static boolean isGangrelAntitribuBloodHuntBurnPending(Game game) {
        return game != null && game.view().currentReferendum()
                .filter(ref -> isGangrelAntitribuBloodHuntBurnPending(game, ref))
                .isPresent();
    }

    private static boolean isGangrelAntitribuBloodHuntBurnPending(Game game, ReferendumView ref) {
        return ref != null
                && ref.isBloodHunt()
                && ref.optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false)
                && ref.targetMinion()
                .filter(t -> isVampire().test(game, t) && hasClan(Clan.GANGREL_ANTITRIBU).test(game, t))
                .isPresent();
    }

    private static void resolveGirdMinions(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        Map<UUID, Integer> allocations = StandardGameActions.parseAllocations(
                av.optionalString(Attributes.ALLOCATIONS).orElse(""));
        List<Map.Entry<View, Integer>> validTransfers = new ArrayList<>();
        int totalRequested = 0;
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            int amt = entry.getValue() != null ? entry.getValue() : 0;
            if (amt <= 0 || !game.hasView(entry.getKey())) {
                continue;
            }
            View vamp = game.getView(entry.getKey());
            if (!isControlledInPlayVampire(game, ctrl.id(), vamp)) {
                continue;
            }
            int remainingPool = ctrl.pool() - totalRequested;
            if (remainingPool <= 0) {
                break;
            }
            int actual = Math.min(amt, remainingPool);
            validTransfers.add(Map.entry(vamp, actual));
            totalRequested += actual;
        }
        if (totalRequested > 0) {
            StandardGameActions.payPool(game, ctrl, totalRequested);
            for (Map.Entry<View, Integer> transfer : validTransfers) {
                StandardGameActions.gainBloodCapped(transfer.getKey(), transfer.getValue());
            }
            GameEventHandler.enqueueCheckGameState(game);
        }
        StandardGameActions.discardPlayedMasterCard(game, av);
        game.reconcile();
    }

    private static List<UUID> glassWalkerSourceVampires(Game game) {
        List<View> readyGiovannis = game.views()
                .filter(v -> isReadyUncontestedVampire(game, v) && hasClan(Clan.GIOVANNI).test(game, v))
                .toList();
        if (readyGiovannis.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReadyUncontestedVampire(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && readyGiovannis.stream().anyMatch(g -> !g.id().equals(v.id())))
                .map(View::id)
                .toList();
    }

    private static List<UUID> glassWalkerTargetGiovannis(Game game, UUID excludedSourceId) {
        return game.views()
                .filter(v -> isReadyUncontestedVampire(game, v)
                        && hasClan(Clan.GIOVANNI).test(game, v)
                        && (excludedSourceId == null || !excludedSourceId.equals(v.id())))
                .map(View::id)
                .toList();
    }

    private static void resolveGlassWalkerMoveBlood(Game game, GameActionView av) {
        av.provider().ifPresent(pact -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            if (!isActiveInPlayPermanent(game, pact)
                    || !ctrl.id().equals(pact.controllerId())
                    || ctrl.library().isEmpty()) {
                return;
            }
            View src = av.optionalId(Attributes.TARGET_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> isReadyUncontestedVampire(game, v)
                            && v.optionalBoolean(Attributes.LOCKED, false)
                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                    .orElse(null);
            View dst = av.optionalId(Attributes.TARGET_MINION_2)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> isReadyUncontestedVampire(game, v)
                            && hasClan(Clan.GIOVANNI).test(game, v)
                            && (src == null || !src.id().equals(v.id())))
                    .orElse(null);
            if (src == null || dst == null) {
                return;
            }
            CardView top = ctrl.library().getFirst();
            boolean burnedMaster = top.optionalCard()
                    .map(c -> MasterCardHelpers.hasCardType(c, MasterCardHelpers.MASTER_TYPE))
                    .orElse(false);
            top.set(Attributes.INDEX, ctrl.ashHeap().size());
            top.moveTo(Region.ASH_HEAP);
            StandardGameActions.payBlood(src, 1);
            StandardGameActions.gainBloodCapped(dst, 1);
            if (burnedMaster) {
                StandardGameActions.burnPermanentToAshHeap(game, pact);
            }
            ctrl.reconcile();
            game.reconcile();
        });
    }

    private static void resolveGoodnightSweetPrince(
            Game game, GameActionView av, BiPredicate<Game, View> unlockedInPlayRavnos) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View ravnos = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> ctrl.id().equals(v.controllerId()) && unlockedInPlayRavnos.test(game, v))
                .orElse(null);
        PlayerView target = av.optionalId(Attributes.TARGET_PLAYER)
                .filter(game::hasView)
                .map(pid -> game.view().player(pid))
                .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                .orElse(null);
        if (ravnos == null || target == null) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        ravnos.set(Attributes.LOCKED, true);
        CardView top = target.crypt().getFirst();
        boolean isPrince = top.optionalCard()
                .map(c -> Title.PRINCE.name().equalsIgnoreCase(c.get(Card.TITLE)))
                .orElse(false);
        top.set(Attributes.INDEX, target.ashHeap().size());
        top.moveTo(Region.ASH_HEAP);
        if (isPrince) {
            ctrl.set(Attributes.POOL, ctrl.pool() + 2);
        }
        StandardGameActions.discardPlayedMasterCard(game, av);
        target.reconcile();
        ctrl.reconcile();
        game.reconcile();
    }

    private static List<UUID> stealablePreyVampiresForGrandTemple(Game game, View loc, UUID controllerId) {
        int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
        if (counters <= 1 || controllerId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(controllerId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(controllerId)) {
            return List.of();
        }
        return game.views()
                .filter(v -> isInPlayUncontestedVampire(game, v)
                        && prey.id().equals(v.controllerId())
                        && v.integerValue(Attributes.CAPACITY, 0).value() < counters)
                .map(View::id)
                .toList();
    }

    private static void resolveGrandTempleSteal(Game game, GameActionView av) {
        av.provider().ifPresent(loc -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                return;
            }
            PlayerView prey = ctrl.prey();
            if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
                return;
            }
            View target = av.optionalId(Attributes.TARGET_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> isInPlayUncontestedVampire(game, v) && prey.id().equals(v.controllerId()))
                    .orElse(null);
            if (target == null) {
                return;
            }
            int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int burnX = av.optionalInteger(Attributes.AMOUNT, targetCap + 1);
            if (burnX <= targetCap || burnX > counters) {
                return;
            }
            loc.set(Attributes.LOCKED, true);
            int remaining = counters - burnX;
            if (remaining <= 0) {
                loc.set(Attributes.COUNTERS, (String) null);
            } else {
                loc.set(Attributes.COUNTERS, remaining);
            }
            stealVampireControl(game, target, ctrl);
        });
    }

    private static void stealVampireControl(Game game, View vampire, PlayerView newController) {
        UUID oldControllerId = vampire.controllerId();
        StandardGameActions.transferPermanentControl(game, vampire, newController);
        for (View attached : new ArrayList<>(vampire.attachedViews())) {
            boolean transfersWithVampire = attached.optionalCard()
                    .map(c -> MasterCardHelpers.hasCardType(c, TYPE_EQUIPMENT)
                            || MasterCardHelpers.hasCardType(c, TYPE_RETAINER))
                    .orElse(false);
            if (transfersWithVampire && Objects.equals(oldControllerId, attached.controllerId())) {
                attached.set(Attributes.CONTROLLER, newController.id());
                game.checkContest(attached);
                attached.syncProvidedGameActions();
            }
        }
        game.checkTitleContest(vampire);
        game.reconcile();
    }

    private static void resolveGreatSymposiumPlay(
            Game game, GameActionView av, String cardId, String distributePromptId) {
        markOncePerGameCardPlayed(game, cardId);
        PlayerView ctrl = game.view().player(av.controllerId());
        av.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                        && ctrl.id().equals(v.ownerId())
                        && v.optionalCard()
                        .map(c -> c.isVampire() && CLAN_KIASYD.equalsIgnoreCase(c.get(Card.CLAN)))
                        .orElse(false))
                .ifPresent(moved -> {
                    moved.set(Attributes.INDEX, ctrl.uncontrolled().size());
                    moved.moveTo(Region.UNCONTROLLED);
                    String revealedName = moved.optionalCard().map(Card::name).orElse("Kiasyd");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Revealed " + revealedName + " to all players");
                    ctrl.reconcile();
                });
        ctrl.shuffle(ctrl.crypt());
        StandardGameActions.discardPlayedMasterCard(game, av);
        List<UUID> kiasyds = uncontrolledKiasydIds(game, ctrl.id());
        if (!kiasyds.isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, distributePromptId, ctrl.id(), ctrl.id(), null);
        }
        game.reconcile();
    }

    private static void resolveGreatSymposiumDistribution(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        Map<UUID, Integer> allocations = StandardGameActions.parseAllocations(
                av.optionalString(Attributes.ALLOCATIONS).orElse(""));
        int remaining = 3;
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            if (remaining <= 0) {
                break;
            }
            int amt = entry.getValue() != null ? entry.getValue() : 0;
            if (amt <= 0 || !game.hasView(entry.getKey())) {
                continue;
            }
            View vamp = game.getView(entry.getKey());
            if (vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                    && ctrl.id().equals(vamp.controllerId())
                    && vampireOfClan(Clan.KIASYD).test(game, vamp)) {
                int applied = Math.min(amt, remaining);
                vamp.set(Attributes.BLOOD, vamp.optionalInteger(Attributes.BLOOD, 0) + applied);
                remaining -= applied;
            }
        }
        ctrl.reconcile();
        game.reconcile();
    }

    private static List<UUID> uncontrolledKiasydIds(Game game, UUID playerId) {
        return MasterCardHelpers.uncontrolledMatching(
                game, playerId, v -> vampireOfClan(Clan.KIASYD).test(game, v));
    }

    private static boolean canActivateGuardianAngelPrevent(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView player)
                || !player.id().equals(provider.controllerId())) {
            return false;
        }
        UUID bearerId = provider.attachedToId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (bearerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return false;
        }
        if (combat.id().equals(provider.optionalId(Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID).orElse(null))) {
            return false;
        }
        return !preventablePacketsForGuardianAngel(combat, bearerId).isEmpty();
    }

    private static List<DamagePacket> preventablePacketsForGuardianAngel(CombatView combat, UUID bearerId) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && !p.onlyEquipmentOrStrikePreventable()
                        && p.allowsPreventionByDisciplines(Set.of())
                        && bearerId.equals(p.targetMinionId()))
                .toList();
    }

    private static void resolveGuardianAngelPrevent(Game game, GameActionView av, String choosePacketId) {
        av.provider().ifPresent(provider -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            if (!canActivateGuardianAngelPrevent(game, provider, ctrl)) {
                return;
            }
            UUID bearerId = provider.attachedToId().orElse(null);
            CombatView combat = game.view().currentCombat().orElse(null);
            if (bearerId == null || combat == null) {
                return;
            }
            List<DamagePacket> packets = preventablePacketsForGuardianAngel(combat, bearerId);
            if (packets.size() == 1) {
                provider.set(Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID, combat.id());
                combat.applyExternalPrevention(packets.getFirst().packetId(), 1);
                game.reconcile();
            } else if (packets.size() > 1) {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        choosePacketId,
                        ctrl.id(),
                        ctrl.id(),
                        null,
                        Map.of(Attributes.SOURCE_CARD, provider.id().toString()));
            }
        });
    }

    private static List<ArgumentPromptSpec.OptionItem> guardianAngelPacketOptions(GameActionView av) {
        Game game = av.game();
        View provider = av.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        UUID bearerId = provider != null ? provider.attachedToId().orElse(null) : null;
        if (combat == null || bearerId == null) {
            return List.of();
        }
        return preventablePacketsForGuardianAngel(combat, bearerId).stream()
                .map(pkt -> new ArgumentPromptSpec.OptionItem(
                        String.valueOf(pkt.packetId()),
                        pkt.damageType().name() + " damage (" + pkt.remaining() + " remaining, packet #"
                                + pkt.packetId() + ")"))
                .toList();
    }

    private static void resolveGuardianAngelPacketChoice(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View provider = av.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (!canActivateGuardianAngelPrevent(game, provider, ctrl)) {
            return;
        }
        UUID bearerId = provider.attachedToId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (bearerId == null || combat == null) {
            return;
        }
        int chosenPacketId;
        try {
            chosenPacketId = Integer.parseInt(av.mandatoryString(Attributes.OPTION).trim());
        } catch (NumberFormatException e) {
            return;
        }
        preventablePacketsForGuardianAngel(combat, bearerId).stream()
                .filter(p -> p.packetId() == chosenPacketId)
                .findFirst()
                .ifPresent(pkt -> {
                    provider.set(Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID, combat.id());
                    combat.applyExternalPrevention(pkt.packetId(), 1);
                    game.reconcile();
                });
    }

    private static void resolveGuideAndMentorAction(Game game, ActionView action, String chooseArchetypeId) {
        if ("DONE".equals(action.optionalString(Attributes.OPTION).orElse(null))) {
            return;
        }
        action.set(Attributes.OPTION, "DONE");
        View actor = action.actingMinion();
        PlayerView ctrl = action.actingPlayer();
        if (actor == null || ctrl == null || !actor.isInPlay()) {
            return;
        }
        StandardGameActions.gainBloodCapped(actor, 1);
        boolean hasArchetypeInLibrary = hasNoArchetype().test(game, actor)
                && ctrl.library().stream()
                .anyMatch(cv -> cv.optionalCard()
                        .map(c -> c.isArchetype()
                                && MasterCardHelpers.hasCardType(c, MasterCardHelpers.MASTER_TYPE))
                        .orElse(false));
        if (hasArchetypeInLibrary) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    chooseArchetypeId,
                    ctrl.id(),
                    ctrl.id(),
                    action.id(),
                    Map.of(Attributes.TARGET_MINION, actor.id().toString()));
        } else {
            ctrl.shuffle(ctrl.library());
            game.reconcile();
        }
    }

    private static List<UUID> eligibleGuideAndMentorArchetypes(GameActionView av) {
        Game game = av.game();
        PlayerView ctrl = game.view().player(av.controllerId());
        View actor = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (ctrl == null || actor == null || !actor.isInPlay() || actor.isAnyContested()
                || !hasNoArchetype().test(game, actor)) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(cv -> isEligibleArchetypeForGuideAndMentor(av, ctrl, actor, cv))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleArchetypeForGuideAndMentor(
            GameActionView av, PlayerView ctrl, View actor, CardView cardView) {
        Game game = av.game();
        Card card = cardView.optionalCard().orElse(null);
        if (card == null
                || !card.isArchetype()
                || !MasterCardHelpers.hasCardType(card, MasterCardHelpers.MASTER_TYPE)) {
            return false;
        }
        int totalPoolCost = archetypeTotalPoolCost(game, ctrl.id(), card);
        if (ctrl.pool() < totalPoolCost) {
            return false;
        }
        String requiredClan = card.get(Card.CLAN);
        if (requiredClan != null && !requiredClan.isBlank()
                && !Clan.fromName(requiredClan).map(c -> controlsReadyClan(c).test(game, ctrl)).orElse(false)) {
            return false;
        }
        GameActionDefinition playDef = card.gameActions(game).findFirst().orElse(null);
        if (playDef != null) {
            for (GameActionArgument arg : playDef.arguments()) {
                if (Attributes.TARGET_MINION.equals(arg.name())
                        && !arg.isValid(av, actor.id().toString())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int archetypeTotalPoolCost(Game game, UUID controllerId, Card archetypeCard) {
        String rawPoolCost = archetypeCard.get(Card.POOL_COST);
        int baseCost = (rawPoolCost == null || rawPoolCost.isBlank()) ? 0 : Conversions.toInteger(rawPoolCost);
        int copiesOnControlledMinions = (int) game.views()
                .filter(v -> v.isInPlay()
                        && archetypeCard.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.attachedTo()
                        .filter(host -> controllerId.equals(host.controllerId()) && isMinion().test(game, host))
                        .isPresent())
                .count();
        return Math.max(0, baseCost) + copiesOnControlledMinions;
    }

    private static void resolveGuideAndMentorArchetypeChoice(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View actor = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (actor != null && actor.isInPlay() && !actor.isAnyContested()
                && hasNoArchetype().test(game, actor)) {
            av.optionalId(Attributes.TARGET_CARD)
                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                    .filter(cv -> cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                            && ctrl.id().equals(cv.ownerId())
                            && isEligibleArchetypeForGuideAndMentor(av, ctrl, actor, cv))
                    .ifPresent(chosen -> {
                        Card card = chosen.optionalCard().orElseThrow();
                        int totalCost = archetypeTotalPoolCost(game, ctrl.id(), card);
                        if (totalCost > 0) {
                            StandardGameActions.payPool(game, ctrl, totalCost);
                            GameEventHandler.enqueueCheckGameState(game);
                        }
                        chosen.set(Attributes.CONTROLLER, ctrl.id());
                        chosen.set(Attributes.LOCKED, false);
                        chosen.moveTo(Region.IN_PLAY);
                        actor.attachView(chosen);
                        game.checkContest(chosen);
                        chosen.syncProvidedGameActions();
                        String actorName = actor.optionalCard().map(Card::name).orElse("Vampire");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "Put " + card.name() + " on " + actorName);
                    });
        }
        ctrl.shuffle(ctrl.library());
        ctrl.reconcile();
        game.reconcile();
        game.view().currentAction()
                .filter(action -> action.state() == net.vekn.vtes.enums.ActionState.RESOLVING)
                .ifPresent(action -> game.queue().pushFirst(net.vekn.vtes.events.Events.resolveAction(action.id())));
    }

    private static boolean isLaibonHunt(Game game, ActionView action, View actingMinion) {
        return action != null
                && action.actionKind() == ActionKind.HUNT
                && actingMinion != null
                && isVampire().test(game, actingMinion)
                && hasSect(Sect.LAIBON).test(game, actingMinion);
    }

    private static int countAttachedAye(Game game, View vampire) {
        return (int) vampire.attachedViews().stream()
                .filter(att -> isActiveInPlayPermanent(game, att)
                        && CARD_ID_AYE.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static List<View> readyControlledVampiresSortedByCapacityDesc(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> isReadyUncontestedVampire(game, v) && controllerId.equals(v.controllerId()))
                .sorted(Comparator.comparingInt((View v) -> v.integerValue(Attributes.CAPACITY, 0).value()).reversed())
                .toList();
    }

    private static boolean hasEligibleGurchonHallPair(Game game, UUID controllerId) {
        List<View> ready = readyControlledVampiresSortedByCapacityDesc(game, controllerId);
        if (ready.size() < 2) {
            return false;
        }
        int secondCap = ready.get(1).integerValue(Attributes.CAPACITY, 0).value();
        return ready.stream()
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= secondCap)
                .anyMatch(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0);
    }

    private static void resolveGurchonHallGainBlood(
            Game game, GameActionView av, String chooseSecondId, String chooseTwoId) {
        av.provider().ifPresent(provider -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            if (!isActiveInPlayPermanent(game, provider)
                    || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0
                    || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                    || !ctrl.id().equals(provider.controllerId())) {
                return;
            }
            List<View> ready = readyControlledVampiresSortedByCapacityDesc(game, ctrl.id());
            if (ready.size() < 2) {
                return;
            }
            int cap0 = ready.get(0).integerValue(Attributes.CAPACITY, 0).value();
            int cap1 = ready.get(1).integerValue(Attributes.CAPACITY, 0).value();
            boolean hasTie = ready.size() > 2 && ready.get(2).integerValue(Attributes.CAPACITY, 0).value() == cap1;
            provider.set(Attributes.HUNTING_GROUND_USED, 1);
            if (!hasTie) {
                applyHuntingGroundBloodTo(ready.get(0));
                applyHuntingGroundBloodTo(ready.get(1));
                game.reconcile();
                return;
            }
            if (cap0 > cap1) {
                applyHuntingGroundBloodTo(ready.get(0));
                StandardGameActions.openFollowUpPrompt(
                        game,
                        chooseSecondId,
                        ctrl.id(),
                        ctrl.id(),
                        null,
                        Map.of(
                                Attributes.OPTION, String.valueOf(cap1),
                                Attributes.SOURCE_CARD, ready.get(0).id().toString()));
            } else {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        chooseTwoId,
                        ctrl.id(),
                        ctrl.id(),
                        null,
                        Map.of(Attributes.OPTION, String.valueOf(cap0)));
            }
            game.reconcile();
        });
    }

    private static List<UUID> gurchonHallTiedCandidates(GameActionView av) {
        int tiedCap = Conversions.toInteger(av.optionalString(Attributes.OPTION).orElse("0"));
        UUID alreadyChosen = av.optionalId(Attributes.SOURCE_CARD).orElse(null);
        return av.game().views()
                .filter(v -> isReadyUncontestedVampire(av.game(), v)
                        && av.controllerId().equals(v.controllerId())
                        && v.integerValue(Attributes.CAPACITY, 0).value() == tiedCap
                        && (alreadyChosen == null || !alreadyChosen.equals(v.id())))
                .map(View::id)
                .toList();
    }

    private static void resolveGurchonHallTieChoice(Game game, GameActionView av, int required) {
        int tiedCap = Conversions.toInteger(av.optionalString(Attributes.OPTION).orElse("0"));
        UUID alreadyChosen = av.optionalId(Attributes.SOURCE_CARD).orElse(null);
        Set<UUID> seen = new LinkedHashSet<>();
        for (UUID uid : MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_MINION).orElse(""))) {
            if (seen.size() >= required || !seen.add(uid) || !game.hasView(uid)
                    || (alreadyChosen != null && alreadyChosen.equals(uid))) {
                continue;
            }
            View vamp = game.getView(uid);
            if (isReadyUncontestedVampire(game, vamp)
                    && av.controllerId().equals(vamp.controllerId())
                    && vamp.integerValue(Attributes.CAPACITY, 0).value() == tiedCap) {
                applyHuntingGroundBloodTo(vamp);
            }
        }
        game.reconcile();
    }

    private static void applyHuntingGroundBloodTo(View vampire) {
        if (vampire.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0) {
            vampire.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
            StandardGameActions.gainBloodCapped(vampire, 1);
        }
    }

    private static List<UUID> controlledInPlayVampires(Game game, UUID playerId) {
        return game.views()
                .filter(v -> isControlledInPlayVampire(game, playerId, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> lockedReadyControlledIshtarri(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && isReadyUncontestedVampire(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && hasClan(Clan.ISHTARRI).test(game, v))
                .map(View::id)
                .toList();
    }

    private static int countCardInAshHeap(Game game, UUID playerId, String cardId) {
        if (game == null || playerId == null) {
            return 0;
        }
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return 0;
        }
        return (int) player.ashHeap().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static boolean wasOncePerGameCardPlayed(Game game, String cardId) {
        if (MasterCardHelpers.wasPlayedOncePerGame(game, cardId)) {
            return true;
        }
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return MasterCardHelpers.containsToken(raw, cardId);
    }

    private static void markOncePerGameCardPlayed(Game game, String cardId) {
        MasterCardHelpers.markPlayedOncePerGame(game, cardId);
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!MasterCardHelpers.containsToken(existing, cardId)) {
            game.view().set(
                    Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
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

    private static boolean isInPlayUncontestedMinion(Game game, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (region == Region.READY || region == Region.TORPOR) && isMinion().test(game, v);
    }

    private static boolean isInPlayUncontestedVampire(Game game, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (region == Region.READY || region == Region.TORPOR) && isVampire().test(game, v);
    }

    private static boolean isReadyUncontestedVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && isVampire().test(game, v);
    }

    private static boolean isControlledInPlayVampire(Game game, UUID playerId, View v) {
        return playerId != null
                && isInPlayUncontestedVampire(game, v)
                && playerId.equals(v.controllerId());
    }

    private static boolean hasOpportunityForPlayerUse(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            return gv.currentCombat().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            return gv.currentReferendum().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            return gv.currentAction().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(player.id()::equals).orElse(true);
    }
}
