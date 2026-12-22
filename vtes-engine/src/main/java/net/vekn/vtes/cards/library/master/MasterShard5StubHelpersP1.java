package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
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
import java.util.HashSet;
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
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasAnyActualTitle;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNoPath;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasTwoNoConfidence;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Standalone Part 1 Master card implementations and audit remediations for
 * {@link MasterCardsPtoR} ({@code 101344 Palace Hunting Ground} through
 * {@code 101424 Potence}, covering all 37 cards #1–#37 in the Master Shard 5 audit).
 */
public final class MasterShard5StubHelpersP1 {

    private static final String CARD_AYE = "100120";
    private static final String CLAN_CAITIFF = "Caitiff";
    private static final String CLAN_DAUGHTER = MasterCardHelpers.CLAN_DAUGHTER;
    private static final String CLAN_GURUHI = "Guruhi";
    private static final String CLAN_ISHTARRI = "Ishtarri";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_SALUBRI = "Salubri";
    private static final String CLAN_TOREADOR_ANTITRIBU = MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU;
    private static final String CLAN_VENTRUE = MasterCardHelpers.CLAN_VENTRUE;

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String OPT_DECLINE = "DECLINE";
    private static final String OPT_GAIN = "GAIN";
    private static final String OPT_INTERCEPT = "INTERCEPT";
    private static final String OPT_NO = "NO";
    private static final String OPT_STEALTH = "STEALTH";
    private static final String OPT_USE = "USE";
    private static final String OPT_YES = "YES";

    private MasterShard5StubHelpersP1() {
    }

    /**
     * Builds {@code Palace Hunting Ground} ({@code 101344}): Guruhi unique location, hunting ground,
     * cost 1 pool; during your unlock phase move 1 blood from the blood bank to a ready Guruhi you
     * control who already has at least 1 blood ({@link CardRequirements#hasBlood(int)}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder palaceHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Palace Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_GURUHI)
                .poolCost(1)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_GURUHI, 1))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                        allOf(hasClan(Clan.GURUHI), hasBlood(1))));
    }

    /**
     * Builds {@code Palavra Sagrada, Rio de Janeiro} ({@code 102387}): Caitiff unique location,
     * cost 1 pool; during an action, lock a ready Caitiff you control to give another vampire you
     * control {@code +1 stealth} or {@code +1 intercept}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder palavraSagradaRioDeJaneiro(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Palavra Sagrada, Rio de Janeiro")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_CAITIFF)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.CAITIFF)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Palavra Sagrada: Lock Ready Caitiff for +1 Stealth or +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard5StubHelpersP1::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            return !eligiblePalavraSagradaCaitiffs(game, player.id(), true).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Caitiff you control to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligiblePalavraSagradaCaitiffs(av.game(), av.controllerId(), false))
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose +1 stealth or +1 intercept")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    UUID chosenCaitiff = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (canPalavraGrantStealth(av.game(), av.controllerId(), chosenCaitiff, false)) {
                                        items.add(new ArgumentPromptSpec.OptionItem(OPT_STEALTH, "+1 stealth"));
                                    }
                                    if (canPalavraGrantIntercept(av.game(), av.controllerId(), chosenCaitiff, false)) {
                                        items.add(new ArgumentPromptSpec.OptionItem(OPT_INTERCEPT, "+1 intercept"));
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, loc)
                                    || !ctrlId.equals(loc.controllerId())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isStealthOrBlockActionState(action)) {
                                return;
                            }
                            View caitiff = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isReadyUnlockedControlledCaitiff(game, ctrlId, v))
                                    .orElse(null);
                            if (caitiff == null) {
                                return;
                            }
                            String mode = av.optionalString(Attributes.OPTION)
                                    .orElse("")
                                    .toUpperCase(Locale.ROOT);
                            if (OPT_INTERCEPT.equals(mode)) {
                                if (!canPalavraGrantIntercept(game, ctrlId, caitiff.id(), false)) {
                                    return;
                                }
                                caitiff.set(Attributes.LOCKED, true);
                                action.set(Attributes.INTERCEPT,
                                        action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                action.resetBlockAttemptPasses();
                            } else if (OPT_STEALTH.equals(mode)) {
                                if (!canPalavraGrantStealth(game, ctrlId, caitiff.id(), false)) {
                                    return;
                                }
                                caitiff.set(Attributes.LOCKED, true);
                                action.set(Attributes.STEALTH,
                                        action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                action.resetBlockAttemptPasses();
                            }
                        })));
    }

    /**
     * Builds {@code Palla Grande} ({@code 101346}): Toreador antitribu unique master; enters play
     * with 3 counters stored in {@link Attributes#COUNTERS}; Toreador antitribu get {@code +1 bleed};
     * during your discard phase burn 1 counter; burns when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pallaGrande(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Palla Grande")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_TOREADOR_ANTITRIBU)
                .usesCounters()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        if (!isActiveInPlayPermanent(game, provider)) {
                            return false;
                        }
                        View actor = action.actingMinion();
                        return actor != null
                                && !actor.isAnyContested()
                                && vampireOfClan(Clan.TOREADOR_ANTITRIBU).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 bleed from Palla Grande");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(Clan.TOREADOR_ANTITRIBU))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().or(av::subject).ifPresent(card -> card.set(Attributes.COUNTERS, 3));
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_tick")
                        .name("Palla Grande: Burn 1 Counter During Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, src)) {
                                return;
                            }
                            int rem = Math.max(0, src.optionalInteger(Attributes.COUNTERS, 0) - 1);
                            src.set(Attributes.COUNTERS, rem);
                            if (rem <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        }));
    }

    /**
     * Builds {@code Pallid} ({@code 101347}): dual-mode master card:
     * <ul>
     * <li>Mode 1 ({@code 101347}): normal Master attaching to a ready or torpor Laibon vampire
     * with no {@code Aye} ({@code 100127}) and no {@code Pallid} ({@code 101347}), granting
     * {@code -1 stealth} and burning automatically if the host ever gets an {@code Aye}.</li>
     * <li>Mode 2 ({@code 101347:intercept}): out-of-turn Master (playable on own turn too) played
     * to your ash heap during {@link ActionState#BLOCK_ATTEMPT} when a vampire with no {@code Aye}
     * or a zombie is acting, giving a blocking vampire you control {@code +1 intercept}.</li>
     * </ul>
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pallid(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && vampireOfSect(Sect.LAIBON).test(game, v)
                && !hasAttachedCard(v, CARD_AYE)
                && !hasAttachedCard(v, id);

        return CardBuilder.create(id)
                .name("Pallid")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.STEALTH, -1)
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_aye")
                        .name("Pallid: Burn If Host Gains Aye")
                        .onStateCheck()
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .filter(src -> src.attachedTo()
                                        .filter(host -> host.isInPlay() && hasAttachedCard(host, CARD_AYE))
                                        .isPresent())
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Pallid: Attach to Laibon (-1 Stealth)")
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon vampire with no Aye and no Pallid")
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
                .gameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Pallid: Out-of-Turn +1 Intercept")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && isPallidInterceptActionEligible(game, player.id(), true))
                        .evaluate((game, av) -> {
                            if (isPallidInterceptActionEligible(game, av.controllerId(), false)) {
                                ActionView action = game.view().mandatoryCurrentAction();
                                action.set(Attributes.INTERCEPT,
                                        action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                action.resetBlockAttemptPasses();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Papillon} ({@code 101350}): unique location, hunting ground, cost 3 pool;
     * requires a ready uncontested vampire with a city title (Baron, Prince, or Archbishop, without
     * 2+ {@code No Confidence} per {@code [LSJ 20080602]}); during your unlock phase a ready titled
     * vampire you control ({@link CardRequirements#hasAnyActualTitle()}) can gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder papillon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Papillon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(3)
                .gameAction(StandardGameActions.huntingGroundPlay(
                        3,
                        controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                anyOf(
                                        CardRequirements.hasActualTitle(Title.BARON),
                                        CardRequirements.hasActualTitle(Title.PRINCE),
                                        CardRequirements.hasActualTitle(Title.ARCHBISHOP)),
                                (g, v) -> !v.isAnyContested()))))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasAnyActualTitle(), 2));
    }

    /**
     * Builds {@code Paragon} ({@code 101351}): Ventrue unique master; attach to a ready Ventrue
     * moved into your ready region during your last influence phase ({@link Attributes#INFLUENCE_READY_TURN}
     * / {@link Attributes#INFLUENCE_READY_PLAYER}); grants {@code +1 vote} in referendums called by
     * younger vampires; a younger vampire who successfully blocks this vampire burns 1 blood before
     * combat begins.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder paragon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Paragon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_VENTRUE)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (game == null || referendum == null || source == null || minion == null
                                || !isActiveInPlayPermanent(game, source)
                                || minion.isAnyContested()
                                || !source.attachedToId().map(minion.id()::equals).orElse(false)) {
                            return 0;
                        }
                        View caller = referendum.callingMinion().orElse(null);
                        if (caller == null || !isVampire().test(game, caller)) {
                            return 0;
                        }
                        return MasterCardHelpers.capacityOf(caller) < MasterCardHelpers.capacityOf(minion) ? 1 : 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":block_burn")
                        .name("Paragon: Younger Blocker Burns 1 Blood")
                        .onBlockSucceeded()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, src)) {
                                return;
                            }
                            View host = src.attachedTo()
                                    .filter(h -> h.isInPlay() && !h.isAnyContested())
                                    .orElse(null);
                            if (host == null) {
                                return;
                            }
                            ActionView action = context.actionViewId()
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .or(() -> game.view().currentAction())
                                    .orElse(null);
                            if (action == null || !host.id().equals(action.actingMinionId())) {
                                return;
                            }
                            View blocker = context.blockerId()
                                    .flatMap(bid -> findViewSafe(game, bid))
                                    .or(action::blockingMinion)
                                    .orElse(null);
                            if (blocker == null
                                    || !blocker.isInPlay()
                                    || blocker.isAnyContested()
                                    || !isVampire().test(game, blocker)) {
                                return;
                            }
                            if (MasterCardHelpers.capacityOf(blocker) < MasterCardHelpers.capacityOf(host)
                                    && blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(blocker, 1);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !eligibleParagonVampires(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Ventrue moved to your ready region during your last influence phase")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleParagonVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> isParagonCandidate(game, av.controllerId(), host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Paris Opera House} ({@code 101352}): Daughter of Cacophony unique location,
     * cost 2 pool, burn option ({@code [LSJ 20100203-2]}); lock to give a Daughter of Cacophony you
     * control {@code +1 stealth}, or lock this card and a ready unlocked Daughter of Cacophony you
     * control to give any minion {@code +1 stealth}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder parisOperaHouse(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Paris Opera House")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_DAUGHTER)
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.DAUGHTER_OF_CACOPHONY)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_daughter")
                        .name("Paris Opera House: Lock for +1 Stealth (Daughter of Cacophony)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard5StubHelpersP1::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> {
                            if (!(subject instanceof PlayerView player)
                                    || !isActiveUnlockedControlledBy(game, provider, player.id())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isStealthOrBlockActionState(action)) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor != null
                                    && actor.isInPlay()
                                    && !actor.isAnyContested()
                                    && player.id().equals(actor.controllerId())
                                    && vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, actor)
                                    && canGainStealth().test(game, actor);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isActiveUnlockedControlledBy(game, loc, ctrlId)
                                    || !isStealthOrBlockActionState(action)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor == null
                                    || !actor.isInPlay()
                                    || actor.isAnyContested()
                                    || !ctrlId.equals(actor.controllerId())
                                    || !vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, actor)
                                    || !canGainStealthDuringEval(action)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.resetBlockAttemptPasses();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_any")
                        .name("Paris Opera House: Lock Location & Daughter for +1 Stealth (Any Minion)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard5StubHelpersP1::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> {
                            if (!(subject instanceof PlayerView player)
                                    || !isActiveUnlockedControlledBy(game, provider, player.id())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isStealthOrBlockActionState(action)) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor != null
                                    && actor.isInPlay()
                                    && !actor.isAnyContested()
                                    && isMinion().test(game, actor)
                                    && canGainStealth().test(game, actor)
                                    && !readyUnlockedControlledDaughters(game, player.id()).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Daughter of Cacophony you control to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUnlockedControlledDaughters(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isActiveUnlockedControlledBy(game, loc, ctrlId)
                                    || !isStealthOrBlockActionState(action)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor == null
                                    || !actor.isInPlay()
                                    || actor.isAnyContested()
                                    || !isMinion().test(game, actor)
                                    || !canGainStealthDuringEval(action)) {
                                return;
                            }
                            View daughter = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isReadyUnlockedControlledDaughter(game, ctrlId, v))
                                    .orElse(null);
                            if (daughter == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            daughter.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.resetBlockAttemptPasses();
                        })));
    }

    /**
     * Builds {@code Park Hunting Ground} ({@code 101354}): Ravnos unique location, hunting ground,
     * cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder parkHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Park Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_RAVNOS)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_RAVNOS, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code The Parthenon} ({@code 101355}): unique location, cost 2 pool; during your
     * master phase lock to get {@code +1 master phase action}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theParthenon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Parthenon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(StandardGameActions.parthenonExtraMaster());
    }

    /**
     * Builds {@code The Path of Blood} ({@code 101358}): Banu Haqim / Quietus {@code [qui]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Blood", MasterCardHelpers.CLAN_BANU_HAQIM, "qui", false);
    }

    /**
     * Builds {@code The Path of Bone} ({@code 101359}): Giovanni / Necromancy {@code [nec]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfBone(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Bone", "Giovanni", "nec", false);
    }

    /**
     * Builds {@code Path of Death and the Soul} ({@code 101360}): unique master; put in play; when
     * a minion controlled by another Methuselah is burned, you may lock this card to search your
     * library (shuffle afterward), ash heap, or hand for a Master: Discipline card (excluding any
     * Discipline all your ready vampires already have at superior per {@code [LSJ 20031209]}) and
     * move 1 blood from the blood bank and that card to a ready vampire you control (fail-to-find
     * still grants 1 blood per {@code [LSJ 20031209]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathOfDeathAndTheSoul(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String searchId = id + ":search";
        GameActionDefinition searchPrompt = GameActionDefinitionBuilder.create(searchId)
                .name("Path of Death and the Soul: Search Discipline Master Card")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Path of Death and the Soul")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_USE, "Lock Path of Death and the Soul"),
                                new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Master: Discipline card from your library, ash heap, or hand (or none to fail to find)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.ASH_HEAP, Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!OPT_USE.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                return List.of();
                            }
                            return eligiblePathOfDeathDisciplineCards(av.game(), av.controllerId());
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to receive 1 blood and the Discipline card")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!OPT_USE.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                return List.of();
                            }
                            CardView chosenCard = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(av.game(), cid))
                                    .orElse(null);
                            return eligiblePathOfDeathVampires(av.game(), av.controllerId(), chosenCard);
                        })
                        .build())
                .evaluate((game, av) -> {
                    if (!OPT_USE.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OPT_DECLINE))) {
                        return;
                    }
                    UUID ctrlId = av.controllerId();
                    PlayerView ctrl = game.view().player(ctrlId);
                    View path = av.provider()
                            .or(() -> av.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findViewSafe(game, cid)))
                            .orElse(null);
                    if (ctrl == null || ctrl.isOusted() || !isActiveUnlockedControlledBy(game, path, ctrlId)) {
                        return;
                    }
                    CardView chosenCard = av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                            .filter(c -> isPathOfDeathSearchableCard(ctrl, c))
                            .orElse(null);
                    List<UUID> validVamps = eligiblePathOfDeathVampires(game, ctrlId, chosenCard);
                    View targetVamp = av.optionalId(Attributes.TARGET_MINION)
                            .filter(validVamps::contains)
                            .flatMap(tid -> findViewSafe(game, tid))
                            .or(() -> validVamps.isEmpty() ? Optional.empty() : findViewSafe(game, validVamps.getFirst()))
                            .orElse(null);
                    if (targetVamp == null) {
                        return;
                    }
                    path.set(Attributes.LOCKED, true);
                    if (chosenCard != null && canVampireReceiveDisciplineMaster(targetVamp, chosenCard)) {
                        chosenCard.set(Attributes.CONTROLLER, ctrlId);
                        chosenCard.moveTo(Region.IN_PLAY);
                        targetVamp.attachView(chosenCard);
                        game.checkContest(chosenCard);
                        chosenCard.syncProvidedGameActions();
                        targetVamp.reconcile();
                    }
                    StandardGameActions.gainBloodCapped(targetVamp, 1);
                    if (!ctrl.library().isEmpty()) {
                        ctrl.shuffle(ctrl.library());
                    }
                    ctrl.reconcile();
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Path of Death and the Soul")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(searchPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":minion_burned")
                        .name("Path of Death and the Soul: Optional Search on Opponent Minion Burned")
                        .onCardBurned()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            boolean wasMinion = context.wasMinion()
                                    || (context.subjectId() != null
                                    && findViewSafe(game, context.subjectId())
                                    .map(v -> isMinion().test(game, v))
                                    .orElse(false));
                            if (!wasMinion) {
                                return;
                            }
                            UUID burnedCtrlId = context.previousControllerId().orElse(null);
                            if (burnedCtrlId == null) {
                                return;
                            }
                            View path = trigger.source(game).orElse(null);
                            if (path == null) {
                                return;
                            }
                            UUID ctrlId = path.controllerId();
                            if (ctrlId == null
                                    || ctrlId.equals(burnedCtrlId)
                                    || !isActiveUnlockedControlledBy(game, path, ctrlId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl == null || ctrl.isOusted()
                                    || eligiblePathOfDeathVampires(game, ctrlId, null).isEmpty()) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game,
                                    searchId,
                                    ctrlId,
                                    ctrlId,
                                    context.actionViewId().orElse(null),
                                    Map.of(
                                            Attributes.PROVIDER, path.id().toString(),
                                            Attributes.SOURCE_CARD, path.id().toString()));
                        }));
    }

    /**
     * Builds {@code Path of Evil Revelations} ({@code 101361}): unique master; during your master
     * phase burn 1 pool to unlock all infernal minions you control; minions can burn this card as
     * a directed action that inflicts 1 unpreventable environmental damage on acting vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathOfEvilRevelations(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Path of Evil Revelations")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_infernal")
                        .name("Path of Evil Revelations: Burn 1 Pool to Unlock All Infernal Minions")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> isLockedReadyControlledInfernal(game, player.id(), v)))
                        .evaluate((game, av) -> av.provider().ifPresent(path -> {
                            UUID ctrlId = av.controllerId();
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl == null
                                    || ctrl.isOusted()
                                    || ctrl.pool() < 1
                                    || game.view().phase() != Phase.MASTER
                                    || !ctrlId.equals(game.view().activePlayerId())
                                    || !isActiveInPlayPermanent(game, path)
                                    || !ctrlId.equals(path.controllerId())) {
                                return;
                            }
                            List<View> infernals = game.views()
                                    .filter(v -> isLockedReadyControlledInfernal(game, ctrlId, v))
                                    .toList();
                            if (infernals.isEmpty()) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            infernals.forEach(v -> v.set(Attributes.LOCKED, false));
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Path of Evil Revelations")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View card = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findViewSafe(game, cid))
                                            .filter(c -> isActiveInPlayPermanent(game, c))
                                            .orElse(null);
                                    if (card == null) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay() && !actor.isAnyContested()
                                            && isVampire().test(game, actor)) {
                                        MasterCardHelpers.applyUnpreventableNormalDamage(game, actor, 1);
                                    }
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null));
    }

    /**
     * Builds {@code The Path of Harmony} ({@code 101362}): Ahrimane / Spiritus {@code [spi]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfHarmony(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Harmony", "Ahrimane", "spi", false);
    }

    /**
     * Builds {@code The Path of Lilith} ({@code 101363}): unique master; put in play; when a
     * non-Camarilla vampire you control sends an opposing vampire to torpor in combat, you may lock
     * this card to place 1 torture counter ({@link Attributes#TORTURE_COUNTERS}) on the opposing
     * vampire; during your unlock phase each Methuselah who controls any vampires with torture
     * counters burns 1 pool; any minion may burn this card as a directed action; burn all torture
     * counters when this card leaves play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfLilith(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String tortureId = id + ":torture";
        GameActionDefinition torturePrompt = GameActionDefinitionBuilder.create(tortureId)
                .name("The Path of Lilith: Lock to Place Torture Counter")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock The Path of Lilith to put a torture counter on the opposing vampire")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_YES, "Lock The Path of Lilith (+1 torture counter)"),
                                new ArgumentPromptSpec.OptionItem(OPT_NO, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    if (!OPT_YES.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OPT_NO))) {
                        return;
                    }
                    UUID ctrlId = av.controllerId();
                    View path = av.provider()
                            .or(() -> av.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findViewSafe(game, cid)))
                            .orElse(null);
                    View victim = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(tid -> findViewSafe(game, tid))
                            .orElse(null);
                    if (!isActiveUnlockedControlledBy(game, path, ctrlId)
                            || victim == null
                            || !victim.isInPlay()
                            || !isVampire().test(game, victim)) {
                        return;
                    }
                    path.set(Attributes.LOCKED, true);
                    victim.set(Attributes.TORTURE_COUNTERS,
                            victim.optionalInteger(Attributes.TORTURE_COUNTERS, 0) + 1);
                })
                .build();

        return CardBuilder.create(id)
                .name("The Path of Lilith")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(torturePrompt)
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "The Path of Lilith", 0, true))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_trigger")
                        .name("The Path of Lilith: Optional Torture Counter on Combat Torpor")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            if (context.toRegion().orElse(null) != Region.TORPOR) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || context.subjectId() == null) {
                                return;
                            }
                            UUID victimId = context.subjectId();
                            View victim = findViewSafe(game, victimId).orElse(null);
                            if (victim == null || !isVampire().test(game, victim)) {
                                return;
                            }
                            View opposing;
                            if (victimId.equals(combat.actingMinionId())) {
                                opposing = combat.defendingMinion();
                            } else if (victimId.equals(combat.defendingMinionId())) {
                                opposing = combat.actingMinion();
                            } else {
                                return;
                            }
                            View path = trigger.source(game).orElse(null);
                            if (path == null || opposing == null) {
                                return;
                            }
                            UUID ctrlId = path.controllerId();
                            if (!isActiveUnlockedControlledBy(game, path, ctrlId)
                                    || !opposing.isInPlay()
                                    || opposing.isAnyContested()
                                    || !ctrlId.equals(opposing.controllerId())
                                    || !isVampire().test(game, opposing)
                                    || !hasNotSect(Sect.CAMARILLA).test(game, opposing)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game,
                                    tortureId,
                                    ctrlId,
                                    ctrlId,
                                    context.actionViewId().orElse(null),
                                    Map.of(
                                            Attributes.PROVIDER, path.id().toString(),
                                            Attributes.SOURCE_CARD, path.id().toString(),
                                            Attributes.TARGET_MINION, victimId.toString()));
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .name("The Path of Lilith: Torture Counter Unlock Pool Burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View path = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, path)
                                    || context.subjectId() == null
                                    || !context.subjectId().equals(path.controllerId())) {
                                return;
                            }
                            boolean burnedAny = false;
                            for (PlayerView player : clockwiseActivePlayers(game, context.subjectId())) {
                                boolean hasTortured = game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && player.id().equals(v.controllerId())
                                        && isVampire().test(game, v)
                                        && v.optionalInteger(Attributes.TORTURE_COUNTERS, 0) > 0);
                                if (hasTortured && !player.isOusted()) {
                                    StandardGameActions.payPool(game, player, 1);
                                    burnedAny = true;
                                }
                            }
                            if (burnedAny) {
                                GameEventHandler.enqueueCheckGameState(game);
                            }
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("The Path of Lilith: Burn All Torture Counters on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .registrationScope(TriggerRegistrationScope.IN_PLAY_INCLUDING_CONTESTED)
                        .optional(false)
                        .effect((game, trigger, context) -> game.views()
                                .filter(v -> v.optionalInteger(Attributes.TORTURE_COUNTERS, 0) > 0)
                                .toList()
                                .forEach(v -> v.set(Attributes.TORTURE_COUNTERS, (String) null))));
    }

    /**
     * Builds {@code The Path of Metamorphosis} ({@code 101364}): Tzimisce / Vicissitude {@code [vic]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfMetamorphosis(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Metamorphosis", "Tzimisce", "vic", false);
    }

    /**
     * Builds {@code The Path of Night} ({@code 101365}): Lasombra / Obtenebration {@code [obt]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfNight(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Night", CLAN_LASOMBRA, "obt", false);
    }

    /**
     * Builds {@code The Path of Paradox} ({@code 101366}): Ravnos / Chimerstry {@code [chi]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfParadox(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Paradox", CLAN_RAVNOS, "chi", false);
    }

    /**
     * Builds {@code The Path of Retribution} ({@code 101367}): Salubri antitribu / Valeren {@code [val]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfRetribution(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Retribution", "Salubri antitribu", "val", false);
    }

    /**
     * Builds {@code The Path of Service} ({@code 101368}): slave Gargoyle / Visceratika {@code [vis]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfService(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Service", "Gargoyle", "vis", true);
    }

    /**
     * Builds {@code The Path of Tears} ({@code 101369}): Salubri out-of-turn Path master, cost 1
     * pool; playable right after you move a Salubri from your uncontrolled region to your ready
     * region during your influence phase ({@link Attributes#LAST_INFLUENCE_READY_VAMP}); attaches
     * to that Salubri (only 1 Path per vampire); if you paid 3+ pool for Scarce
     * ({@link Attributes#INFLUENCE_SCARCE_PAID}), gain 3 pool; cards requiring Obeah {@code [obe]}
     * cost this Salubri 1 less blood; minions can burn this card as a directed action
     * (globally provided via {@code GLOBAL_ATTACHED_PROVIDED_ACTIONS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfTears(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String obeahName = DisciplineHelper.toDiscipline("obe");
        return CardBuilder.create(id)
                .name("The Path of Tears")
                .type(MasterCardHelpers.MASTER_TYPE)
                .pathSubtype()
                .clan(CLAN_SALUBRI)
                .poolCost(1)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View payer = ctx.payingMinion();
                    boolean hasPath = payer.attachedViews().stream()
                            .anyMatch(att -> isActiveInPlayPermanent(ctx.game(), att)
                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!hasPath) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean matchesObeah;
                    if (ctx.gameActionDefinition() != null
                            && !ctx.gameActionDefinition().requiredDisciplines().isEmpty()) {
                        matchesObeah = ctx.gameActionDefinition().requiredDisciplines().stream()
                                .map(DisciplineHelper::toDiscipline)
                                .anyMatch(obeahName::equalsIgnoreCase);
                    } else {
                        matchesObeah = ctx.card().get(obeahName) != null;
                    }
                    return matchesObeah ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && eligiblePathOfTearsSalubri(game, player.id()).isPresent())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View salubri = eligiblePathOfTearsSalubri(game, av.controllerId()).orElse(null);
                            if (ctrl == null || ctrl.isOusted() || salubri == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, salubri);
                            if (game.view().optionalInteger(Attributes.INFLUENCE_SCARCE_PAID, 0) >= 3) {
                                MasterCardHelpers.gainPool(ctrl, 3);
                            }
                            av.provider().or(av::subject).ifPresent(View::syncProvidedGameActions);
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "The Path of Tears", 0, true));
    }

    /**
     * Builds {@code The Path of the Feral Heart} ({@code 101370}): Gangrel antitribu / Protean {@code [pro]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfTheFeralHeart(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of the Feral Heart", "Gangrel antitribu", "pro", false);
    }

    /**
     * Builds {@code Path of the Void} ({@code 101372}): unique Path master, cost 1 pool; attach to
     * a vampire you control ({@link CardRequirements#hasNoPath()}); grants {@code +1 stealth},
     * {@code -1 bleed}, and a directed action to inflict 1 damage on any minion; during this
     * vampire's unlock phase their controller must discard a master card or lock this vampire;
     * burns if this vampire commits diablerie.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathOfTheVoid(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String upkeepId = id + ":unlock_upkeep";
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasNoPath().test(game, v);

        GameActionDefinition upkeepPrompt = GameActionDefinitionBuilder.create(upkeepId)
                .name("Path of the Void: Discard a Master Card or Lock Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a master card from your hand to discard (or none to lock this vampire)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> masterCardsInHand(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View host = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(tid -> findViewSafe(game, tid))
                            .orElse(null);
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    CardView chosenMaster = av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && ctrl.id().equals(c.ownerId())
                                    && c.optionalCard().map(card -> MasterCardHelpers.hasCardType(card, MasterCardHelpers.MASTER_TYPE))
                                    .orElse(false))
                            .orElse(null);
                    if (chosenMaster != null) {
                        ctrl.discardCard(chosenMaster);
                        ctrl.reconcile();
                    } else if (host != null && host.isInPlay() && !host.isAnyContested()) {
                        host.set(Attributes.LOCKED, true);
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Path of the Void")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .pathSubtype()
                .poolCost(1)
                .attributeEffect(Attributes.STEALTH, 1)
                .attributeEffect(Attributes.BLEED_AMOUNT, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                && validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to receive Path of the Void")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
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
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            av.provider().or(av::subject).ifPresent(View::syncProvidedGameActions);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(upkeepPrompt)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":damage")
                        .name("Path of the Void: Inflict 1 Damage on a Minion")
                        .action(ActionDefinition.builder(id + ":damage")
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> t.isInPlay()
                                                && !t.isAnyContested()
                                                && isReady().test(game, t)
                                                && isMinion().test(game, t))
                                        .ifPresent(t -> MasterCardHelpers.applyUnpreventableDamage(game, t, 1)))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !readyUncontestedMinions(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to inflict 1 damage on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUncontestedMinions(av.game()))
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_trigger")
                        .name("Path of the Void: Unlock Phase Discard Master or Lock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View path = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, path) || context.subjectId() == null) {
                                return;
                            }
                            View host = path.attachedTo()
                                    .filter(h -> h.isInPlay() && !h.isAnyContested())
                                    .orElse(null);
                            if (host == null || !context.subjectId().equals(host.controllerId())) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(context.subjectId());
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            if (masterCardsInHand(game, ctrl.id()).isEmpty()) {
                                host.set(Attributes.LOCKED, true);
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game,
                                    upkeepId,
                                    ctrl.id(),
                                    ctrl.id(),
                                    null,
                                    Map.of(
                                            Attributes.PROVIDER, path.id().toString(),
                                            Attributes.TARGET_MINION, host.id().toString()));
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":diablerie_burn")
                        .name("Path of the Void: Burn on Host Diablerie")
                        .onDiablerieCompleted()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View path = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, path)) {
                                return;
                            }
                            UUID diableristId = context.diableristId().orElse(context.subjectId());
                            if (diableristId != null
                                    && path.attachedToId().map(diableristId::equals).orElse(false)) {
                                StandardGameActions.burnPermanentToAshHeap(game, path);
                            }
                        }));
    }

    /**
     * Builds {@code The Path of Typhon} ({@code 101373}): Ministry / Serpentis {@code [ser]} path.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePathOfTyphon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.pathCostReductionMaster(
                id, "The Path of Typhon", "Ministry", "ser", false);
    }

    /**
     * Builds {@code Pentex™ Loves You!} ({@code 101383}): unique location, cost 2 pool; the
     * location's controller may lock it during a pre-resolution bleed action ({@code [ANK 20231124]},
     * {@code [LSJ 19970718]}) and choose a Sabbat vampire ({@link Attributes#PENTEX_LOVES_YOU_TARGET});
     * once during that action the chosen Sabbat vampire may burn 1 blood for {@code +1 bleed}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pentexLovesYou(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Pentex\u2122 Loves You!")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":grant")
                        .name("Pentex\u2122 Loves You!: Lock & Choose Sabbat Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard5StubHelpersP1::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveUnlockedControlledBy(game, provider, player.id())
                                && isPreResolutionBleedState(game.view().currentAction().orElse(null))
                                && !inPlaySabbatVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Sabbat vampire to grant +1 bleed for 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlaySabbatVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!isActiveUnlockedControlledBy(game, loc, ctrlId)
                                    || !isPreResolutionBleedState(action)) {
                                return;
                            }
                            View chosen = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && vampireOfSect(Sect.SABBAT).test(game, v))
                                    .orElse(null);
                            if (chosen == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            action.set(Attributes.PENTEX_LOVES_YOU_TARGET, chosen.id());
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Pentex\u2122 Loves You!: Burn 1 Blood for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Pentex\u2122 Loves You!")
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (!isPreResolutionBleedState(action)
                                            || action.optionalBoolean(Attributes.PENTEX_LOVES_YOU_USED, false)
                                            || actor == null
                                            || !actor.id().equals(
                                            action.optionalId(Attributes.PENTEX_LOVES_YOU_TARGET).orElse(null))
                                            || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    action.set(Attributes.PENTEX_LOVES_YOU_USED, true);
                                    StandardGameActions.payBlood(actor, 1);
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), hasBlood(1)))
                        .usable((game, provider, subject) -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || subject == null
                                    || subject.isAnyContested()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return isPreResolutionBleedState(action)
                                    && subject.id().equals(action.actingMinionId())
                                    && subject.id().equals(
                                    action.optionalId(Attributes.PENTEX_LOVES_YOU_TARGET).orElse(null))
                                    && !action.optionalBoolean(Attributes.PENTEX_LOVES_YOU_USED, false);
                        }));
    }

    /**
     * Builds {@code Pentex™ Subversion} ({@code 101384}): unique master, cost 2 pool; put on a
     * ready minion; this minion cannot block; other minions can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pentexSubversion(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTarget = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isMinion().test(game, v);
        return CardBuilder.create(id)
                .name("Pentex\u2122 Subversion")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(2)
                .actionModifier(LibraryActionModifiers.attachedHostCannotBlock())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validTarget))
                        .usable(canPayCardPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to receive Pentex\u2122 Subversion")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> validTarget.test(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                            av.provider().or(av::subject).ifPresent(View::syncProvidedGameActions);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Pentex\u2122 Subversion: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(c -> isActiveInPlayPermanent(game, c))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c)))
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !subject.id().equals(provider.attachedToId().orElse(null))
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)));
    }

    /**
     * Builds {@code Perfectionist} ({@code 101388}): archetype master; once each turn, after
     * performing a successful action during which no reaction cards were played (including canceled
     * reactions per {@code [LSJ 20070330]}), the controller may choose ({@code [ANK 20210309-3]})
     * to gain 1 blood via {@code 101388:gain_blood} before {@code POST_ACTION} ({@code [ANK 20190113]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder perfectionist(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Perfectionist")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(true, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Perfectionist: Gain 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to gain 1 blood from Perfectionist")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPT_GAIN, "Gain 1 blood"),
                                        new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline")))
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse(OPT_DECLINE);
                            if (OPT_GAIN.equalsIgnoreCase(choice)) {
                                View arch = av.provider().orElse(null);
                                View actor = av.subject().orElse(null);
                                if (arch != null
                                        && actor != null
                                        && isActiveInPlayPermanent(game, arch)
                                        && !arch.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                                        && actor.isInPlay()
                                        && !actor.isAnyContested()) {
                                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                }
                            }
                            game.view().currentAction()
                                    .filter(a -> a.state() == ActionState.RESOLVING)
                                    .ifPresent(action -> game.queue().pushFirst(Events.resolveAction(action.id())));
                        }));
    }

    /**
     * Builds {@code Personal Involvement} ({@code 101394}): cost 3 pool; if your prey has more
     * pool than you after paying cost, your prey burns 3 pool; any Methuselah can cancel this card
     * as it is played during {@link GameWindow#CANCEL_WINDOW} by burning 2 pool (cost not paid).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder personalInvolvement(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Personal Involvement")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(3))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted() && prey.pool() > ctrl.pool()) {
                                StandardGameActions.payPool(game, prey, 3);
                                GameEventHandler.enqueueCheckGameState(game);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Personal Involvement: Burn 2 Pool to Cancel")
                        .use()
                        .allowOutOfPlayProvider()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null
                                    || !(subject instanceof PlayerView player)
                                    || player.isOusted()
                                    || player.pool() < 2
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            GameActionView current = game.view().currentGameAction().orElse(null);
                            if (current == null || !id.equals(current.definition().id())) {
                                return false;
                            }
                            if (provider == null) {
                                return true;
                            }
                            UUID pid = provider.id();
                            return pid.equals(current.provider().map(View::id).orElse(null))
                                    || pid.equals(current.subjectId().orElse(null))
                                    || pid.equals(current.optionalId(Attributes.PLAYED_FROM_HAND_CARD).orElse(null));
                        })
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent == null || !id.equals(parent.definition().id())) {
                                return;
                            }
                            PlayerView canceler = game.view().player(av.controllerId());
                            if (canceler == null || canceler.isOusted() || canceler.pool() < 2) {
                                return;
                            }
                            StandardGameActions.payPool(game, canceler, 2);
                            parent.set(Attributes.COST_STILL_PAID, false);
                            av.cancelParent();
                            GameEventHandler.enqueueCheckGameState(game);
                        }));
    }

    /**
     * Builds {@code Piper} ({@code 101401}): Anarch master; lock a ready unlocked Anarch you
     * control to recruit or employ an ally or retainer from your hand (not an action per
     * {@code [LSJ 20090115-1]} / {@code [ANK 20170309]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder piper(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Piper")
                .type(MasterCardHelpers.MASTER_TYPE)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !StandardGameActions.piperEligibleAnarchs(game, player).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Anarch vampire you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> StandardGameActions.piperEligibleAnarchs(
                                        av.game(), av.controller().as(PlayerView.class)))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally or retainer from your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    View anarch = av.optionalId(Attributes.TARGET_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .orElse(null);
                                    if (anarch == null) {
                                        return List.of();
                                    }
                                    return StandardGameActions.piperEligibleHandCards(av.game(), player, anarch);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            StandardCardFollowUpActions.resolvePiperMaster(game, av);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Playing for Keeps} ({@code 101403}): banned unique ante master, cost X pool
     * equal to the number of Methuselahs currently in the game; put in play and record ante wins on
     * prey ousts.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder playingForKeeps(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Playing for Keeps")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost("X")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .variablePoolCost((game, av) -> activeMethuselahCount(game))
                        .usable((game, provider, subject) -> subject instanceof PlayerView
                                && activeMethuselahCount(game) >= 1
                                && canPayCardPool(activeMethuselahCount(game)).test(game, provider, subject))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().or(av::subject)
                                    .ifPresent(card -> card.set(Attributes.AMOUNT, activeMethuselahCount(game)));
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":oust_ante")
                        .name("Playing for Keeps: Ante Transfer on Prey Oust")
                        .type(TriggerType.PLAYER_OUSTED)
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    src.set(Attributes.AMOUNT, src.optionalInteger(Attributes.AMOUNT, 0) + 1);
                                    game.view().appendCurrentActionLogDetail(
                                            "Playing for Keeps: predator wins prey's ante and antes an additional card");
                                })));
    }

    /**
     * Builds {@code Poacher's Hunting Ground} ({@code 101404}): non-unique location, derivative
     * hunting ground; during your unlock phase up to X ready Anarchs you control each gain 1 blood,
     * where X is the number of non-derivative hunting grounds controlled by other Methuselahs.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder poachersHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Poacher's Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .nonUnique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.huntingGroundPlay(0, null))
                .providedGameAction(StandardGameActions.poachersHuntingGroundGainBlood());
    }

    /**
     * Builds {@code Police Department} ({@code 101410}): unique location; lock to give a press,
     * only usable to end combat, to a minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder policeDepartment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Police Department")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press_end")
                        .name("Police Department: Press to End Combat")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":press_end")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isAnyContested()
                                && isActiveUnlockedControlledBy(game, provider, subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveUnlockedControlledBy(game, p, av.controllerId()))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Political Hunting Ground} ({@code 101415}): Lasombra unique location, hunting
     * ground, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Political Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_LASOMBRA)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_LASOMBRA, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Political Seizure} ({@code 101416}): Lasombra master (not a location), cost 2
     * pool; choose an uncontested location controlled by another Methuselah and proxy-contest it
     * via {@link Attributes#PROXY_CONTEST_TARGET} (yielding handled by
     * {@link StandardGameActions#yieldPermanentContest()} per {@code [LSJ 19980223]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalSeizure(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Political Seizure")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_LASOMBRA)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(Clan.LASOMBRA))
                        .usable(canPayCardPool(2))
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !otherMethuselahLocations(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location controlled by another Methuselah to contest")
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> otherMethuselahLocations(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View targetLoc = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isOtherMethuselahLocation(game, av.controllerId(), v))
                                    .orElse(null);
                            if (ctrl == null || ctrl.isOusted() || targetLoc == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().or(av::subject).ifPresent(seizure -> {
                                seizure.set(Attributes.PROXY_CONTEST_TARGET, targetLoc.id());
                                seizure.contest();
                                targetLoc.contest();
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Port Hunting Ground} ({@code 101421}): Ishtarri unique location, hunting
     * ground, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder portHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Port Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_ISHTARRI)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_ISHTARRI, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Porto de Santos} ({@code 102366}): once per game per Methuselah (cancel-safe);
     * gain 1 pool; after resolution, each Methuselah in clockwise order starting with the acting
     * player privately looks at up to the top 3 cards of their crypt via {@code 102366:choose_crypt},
     * moves 1 to their uncontrolled region, and puts the others on the bottom of their crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder portoDeSantos(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String chooseCryptId = id + ":choose_crypt";
        GameActionDefinition chooseCryptPrompt = GameActionDefinitionBuilder.create(chooseCryptId)
                .name("Porto de Santos: Move 1 of Top 3 Crypt Cards to Uncontrolled")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose 1 of the top 3 cards of your crypt to move to your uncontrolled region")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .selections(1, 1)
                        .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                .limit(3)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    if (player != null && !player.isOusted()) {
                        List<CardView> top3 = player.crypt().stream().limit(3).toList();
                        if (!top3.isEmpty()) {
                            UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            CardView chosen = chosenId != null
                                    ? top3.stream()
                                    .filter(c -> c.id().equals(chosenId))
                                    .findFirst()
                                    .orElse(top3.getFirst())
                                    : top3.getFirst();
                            chosen.moveTo(Region.UNCONTROLLED);
                            for (CardView other : top3) {
                                if (!other.id().equals(chosen.id())) {
                                    moveToBottomOfCrypt(player, other);
                                }
                            }
                            player.reconcile();
                        }
                    }
                    openNextPortoDeSantosPrompt(game, chooseCryptId);
                })
                .build();

        return CardBuilder.create(id)
                .name("Porto de Santos")
                .type(MasterCardHelpers.MASTER_TYPE)
                .oncePerGame()
                .providedGameAction(chooseCryptPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !wasPortoDeSantosPlayedByPlayer(game, player, id))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            markPlayedOncePerGameByPlayer(ctrl, id);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<UUID> queue = clockwiseActivePlayers(game, ctrl.id()).stream()
                                    .filter(p -> !p.crypt().isEmpty())
                                    .map(View::id)
                                    .toList();
                            if (!queue.isEmpty()) {
                                game.view().set(Attributes.PORTO_DE_SANTOS_QUEUE, encodeUuidList(queue));
                                openNextPortoDeSantosPrompt(game, chooseCryptId);
                            }
                        }));
    }

    /**
     * Builds {@code Potence} ({@code 101424}): Discipline master granting {@code +1} level of
     * Potence {@code [pot]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder potence(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Potence")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("pot")
                .gameAction(MasterCardHelpers.disciplineMaster("pot", null));
    }

    // -------------------------------------------------------------------------
    // Shared Private Helpers
    // -------------------------------------------------------------------------

    private static Optional<View> findViewSafe(Game game, UUID id) {
        return game != null && id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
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

    private static boolean isStealthOrBlockActionState(ActionView action) {
        if (action == null) {
            return false;
        }
        ActionState st = action.state();
        return st == ActionState.BLOCK_ATTEMPT
                || st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS;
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

    private static boolean hasAttachedCard(View host, String cardId) {
        return MasterLocationActions.countAttachedCards(host, cardId) > 0;
    }

    private static boolean isZombie(View v) {
        if (v == null) {
            return false;
        }
        if (v.optionalCard().map(c -> c.hasSubtype("Zombie")).orElse(false)) {
            return true;
        }
        String sub = v.optionalString(Card.SUBTYPE).orElse("");
        return sub.toLowerCase(Locale.ROOT).contains("zombie");
    }

    private static boolean isReadyUnlockedControlledCaitiff(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId.equals(v.controllerId())
                && isReadyAndUnlocked().test(game, v)
                && vampireOfClan(Clan.CAITIFF).test(game, v);
    }

    private static boolean canGainStealthDuringEval(ActionView action) {
        if (action == null) {
            return false;
        }
        ActionState st = action.state();
        return st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS
                || (st == ActionState.BLOCK_ATTEMPT && action.intercept() >= action.stealth());
    }

    private static boolean canGainInterceptDuringEval(ActionView action) {
        return action != null
                && action.state() == ActionState.BLOCK_ATTEMPT
                && action.blockingMinionId().isPresent()
                && action.stealth() > action.intercept();
    }

    private static boolean canPalavraGrantStealth(
            Game game, UUID ctrlId, UUID lockedCaitiffId, boolean checkUsableImpulse) {
        ActionView action = game.view().currentAction().orElse(null);
        if (!isStealthOrBlockActionState(action)) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null
                || !actor.isInPlay()
                || actor.isAnyContested()
                || !ctrlId.equals(actor.controllerId())
                || !isVampire().test(game, actor)) {
            return false;
        }
        boolean stealthAllowed = checkUsableImpulse
                ? canGainStealth().test(game, actor)
                : canGainStealthDuringEval(action);
        if (!stealthAllowed) {
            return false;
        }
        return lockedCaitiffId == null || !actor.id().equals(lockedCaitiffId);
    }

    private static boolean canPalavraGrantIntercept(
            Game game, UUID ctrlId, UUID lockedCaitiffId, boolean checkUsableImpulse) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()) {
            return false;
        }
        View blocker = action.blockingMinion().orElse(null);
        if (blocker == null
                || !blocker.isInPlay()
                || blocker.isAnyContested()
                || !ctrlId.equals(blocker.controllerId())
                || !isVampire().test(game, blocker)) {
            return false;
        }
        boolean interceptAllowed = checkUsableImpulse
                ? canGainIntercept().test(game, blocker)
                : canGainInterceptDuringEval(action);
        if (!interceptAllowed) {
            return false;
        }
        return lockedCaitiffId == null || !blocker.id().equals(lockedCaitiffId);
    }

    private static List<UUID> eligiblePalavraSagradaCaitiffs(Game game, UUID ctrlId, boolean checkUsableImpulse) {
        return game.views()
                .filter(v -> isReadyUnlockedControlledCaitiff(game, ctrlId, v))
                .filter(v -> canPalavraGrantStealth(game, ctrlId, v.id(), checkUsableImpulse)
                        || canPalavraGrantIntercept(game, ctrlId, v.id(), checkUsableImpulse))
                .map(View::id)
                .toList();
    }

    private static boolean isPallidInterceptActionEligible(Game game, UUID playerId, boolean checkUsableImpulse) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null || !actor.isInPlay() || actor.isAnyContested()) {
            return false;
        }
        boolean actorQualifies = (isVampire().test(game, actor) && !hasAttachedCard(actor, CARD_AYE))
                || isZombie(actor);
        if (!actorQualifies) {
            return false;
        }
        View blocker = action.blockingMinion().orElse(null);
        if (blocker == null
                || !blocker.isInPlay()
                || blocker.isAnyContested()
                || !playerId.equals(blocker.controllerId())
                || !isVampire().test(game, blocker)) {
            return false;
        }
        return checkUsableImpulse
                ? canGainIntercept().test(game, blocker)
                : canGainInterceptDuringEval(action);
    }

    private static boolean isParagonCandidate(Game game, UUID ctrlId, View v) {
        if (v == null
                || !v.isInPlay()
                || v.isAnyContested()
                || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isReady().test(game, v)
                || !vampireOfClan(Clan.VENTRUE).test(game, v)) {
            return false;
        }
        if (!v.optionalId(Attributes.INFLUENCE_READY_PLAYER).map(ctrlId::equals).orElse(false)) {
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

    private static List<UUID> eligibleParagonVampires(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isParagonCandidate(game, ctrlId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isReadyUnlockedControlledDaughter(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId.equals(v.controllerId())
                && isReadyAndUnlocked().test(game, v)
                && vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v);
    }

    private static List<UUID> readyUnlockedControlledDaughters(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isReadyUnlockedControlledDaughter(game, ctrlId, v))
                .map(View::id)
                .toList();
    }

    private static String grantedDisciplineOf(Card card) {
        if (card == null) {
            return null;
        }
        String raw = card.get(Card.DISCIPLINE_GRANTED);
        if (raw != null && !raw.isBlank()) {
            return DisciplineHelper.toDiscipline(raw);
        }
        String name = card.name();
        if (name != null && Disciplines.ALL.contains(name)) {
            return name;
        }
        return null;
    }

    private static boolean canVampireReceiveDisciplineMaster(View vamp, CardView discCard) {
        if (vamp == null || discCard == null) {
            return false;
        }
        String canonical = discCard.optionalCard().map(MasterShard5StubHelpersP1::grantedDisciplineOf).orElse(null);
        if (canonical == null || canonical.isBlank()) {
            return true;
        }
        return vamp.enumValue(canonical, DisciplineLevel.class, DisciplineLevel.NONE).value()
                != DisciplineLevel.SUPERIOR;
    }

    private static boolean isPathOfDeathSearchableCard(PlayerView ctrl, CardView card) {
        if (ctrl == null || card == null || !ctrl.id().equals(card.ownerId())) {
            return false;
        }
        Region r = card.optionalEnum(Attributes.REGION, Region.class, null);
        if (r != Region.LIBRARY && r != Region.ASH_HEAP && r != Region.HAND) {
            return false;
        }
        return card.optionalCard().map(Card::isDisciplineMaster).orElse(false);
    }

    private static List<UUID> eligiblePathOfDeathVampires(Game game, UUID ctrlId, CardView chosenCard) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && ctrlId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .filter(v -> chosenCard == null || canVampireReceiveDisciplineMaster(v, chosenCard))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligiblePathOfDeathDisciplineCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        List<View> readyVamps = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && ctrlId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .toList();
        if (readyVamps.isEmpty()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        List<CardView> pool = new ArrayList<>();
        pool.addAll(ctrl.library());
        pool.addAll(ctrl.ashHeap());
        pool.addAll(ctrl.hand());
        for (CardView card : pool) {
            if (card.optionalCard().map(Card::isDisciplineMaster).orElse(false)
                    && readyVamps.stream().anyMatch(v -> canVampireReceiveDisciplineMaster(v, card))) {
                result.add(card.id());
            }
        }
        return result;
    }

    private static boolean isLockedReadyControlledInfernal(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId.equals(v.controllerId())
                && isReady().test(game, v)
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isInfernal().test(game, v);
    }

    private static Optional<View> eligiblePathOfTearsSalubri(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null
                || game.view().phase() != Phase.INFLUENCE
                || !ctrlId.equals(game.view().activePlayerId())) {
            return Optional.empty();
        }
        return game.view().optionalId(Attributes.LAST_INFLUENCE_READY_VAMP)
                .flatMap(vid -> findViewSafe(game, vid))
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && ctrlId.equals(v.controllerId())
                        && vampireOfClan(Clan.SALUBRI).test(game, v)
                        && hasNoPath().test(game, v));
    }

    private static List<UUID> masterCardsInHand(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> MasterCardHelpers.hasCardType(card, MasterCardHelpers.MASTER_TYPE))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> readyUncontestedMinions(Game game) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> inPlaySabbatVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && vampireOfSect(Sect.SABBAT).test(game, v))
                .map(View::id)
                .toList();
    }

    private static int activeMethuselahCount(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.view().players().stream()
                .filter(p -> !p.isOusted())
                .count();
    }

    private static boolean isOtherMethuselahLocation(Game game, UUID playerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isLocationPermanent().test(game, v)
                && v.optionalId(Attributes.CONTROLLER).map(cid -> !playerId.equals(cid)).orElse(false);
    }

    private static List<UUID> otherMethuselahLocations(Game game, UUID playerId) {
        return game.views()
                .filter(v -> isOtherMethuselahLocation(game, playerId, v))
                .map(View::id)
                .toList();
    }

    private static List<PlayerView> clockwiseActivePlayers(Game game, UUID startPlayerId) {
        List<PlayerView> ordered = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && seen.add(cursor) && game.hasView(cursor)) {
            PlayerView p = game.view().player(cursor);
            if (p != null && !p.isOusted()) {
                ordered.add(p);
            }
            cursor = p != null ? p.optionalId(Attributes.PREY).orElse(null) : null;
        }
        for (PlayerView p : game.view().players()) {
            if (!p.isOusted() && seen.add(p.id())) {
                ordered.add(p);
            }
        }
        return ordered;
    }

    private static boolean wasPortoDeSantosPlayedByPlayer(Game game, PlayerView player, String cardId) {
        if (player == null || cardId == null) {
            return false;
        }
        String events = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (MasterCardHelpers.containsToken(events, "m:" + cardId)) {
            return true;
        }
        String canceled = player.optionalString(Attributes.CANCELED_PLAYED_CARDS).orElse("");
        if (!canceled.isBlank()) {
            for (String token : canceled.split(",")) {
                String trimmed = token.trim();
                if (cardId.equals(trimmed)) {
                    return true;
                }
                if (!trimmed.isEmpty()) {
                    try {
                        UUID cid = UUID.fromString(trimmed);
                        if (game != null && game.hasView(cid)
                                && cardId.equals(game.getView(cid).optionalString(Attributes.CARD_ID).orElse(null))) {
                            return true;
                        }
                    } catch (IllegalArgumentException ignored) {
                        // non-UUID token
                    }
                }
            }
        }
        return false;
    }

    private static void markPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String token = "m:" + cardId;
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!MasterCardHelpers.containsToken(encoded, token)) {
            player.set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

    private static void moveToBottomOfCrypt(PlayerView ctrl, CardView card) {
        int maxIdx = ctrl.crypt().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .max()
                .orElse(-1);
        card.moveTo(Region.CRYPT);
        card.set(Attributes.INDEX, maxIdx + 1);
        ctrl.reconcile();
    }

    private static String encodeUuidList(List<UUID> ids) {
        return ids.stream().map(UUID::toString).collect(java.util.stream.Collectors.joining(","));
    }

    private static void openNextPortoDeSantosPrompt(Game game, String chooseCryptId) {
        List<UUID> queue = new ArrayList<>(MasterCardHelpers.parseUuidList(
                game.view().optionalString(Attributes.PORTO_DE_SANTOS_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID nextId = queue.removeFirst();
            if (!game.hasView(nextId)) {
                continue;
            }
            PlayerView next = game.view().player(nextId);
            if (next == null || next.isOusted() || next.crypt().isEmpty()) {
                continue;
            }
            game.view().set(Attributes.PORTO_DE_SANTOS_QUEUE, queue.isEmpty() ? null : encodeUuidList(queue));
            StandardGameActions.openFollowUpPrompt(game, chooseCryptId, next.id(), next.id(), null);
            return;
        }
        game.view().set(Attributes.PORTO_DE_SANTOS_QUEUE, (String) null);
    }
}
