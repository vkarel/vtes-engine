package net.vekn.vtes.effects;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isScarce;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Reusable card-builder factories for Wave 21 Master cards (52 cards across
 * {@code StandardCardsMastersPart1/2/3}): out-of-turn referendum/blood-hunt cancels, unique
 * locations, clan/sect attachments, trophies, crypt searchers, and disruption masters.
 */
public final class MasterWave21Factories {

    private static final String MASTER_TYPE = "Master";
    private static final String BLOOD_BROTHER_CLAN = "Blood Brother";

    private MasterWave21Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsMastersPart1 (16 cards)
    // =========================================================================

    /**
     * Builds {@code Absolution of the Diabolist} ({@code 100012}): 1 pool, out-of-turn; requires
     * ready Justicar or Inner Circle; cancels an active blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder absolutionOfTheDiabolist(String id) {
        return masterCard(id, "Absolution of the Diabolist", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(canPayPool(1),
                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                        hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR))),
                                hasActiveBloodHunt()))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

    /**
     * Builds {@code Anachronism} ({@code 100050}): 1 pool; attach to a vampire with capacity
     * above 6; burns ranged weapons currently on that vampire (except Ivory Bow).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anachronism(String id) {
        return masterCard(id, "Anachronism", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), (game, s) -> !vampiresWithCapacityAbove(game, 6).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> vampiresWithCapacityAbove(av.game(), 6).stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> {
                                    List<View> rangedWeapons = target.attachedViews().stream()
                                            .filter(v -> v.isInPlay()
                                                    && !"101015".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                    && v.optionalCard()
                                                            .flatMap(Card::weaponDefinition)
                                                            .map(wd -> wd.weaponType()
                                                                    == WeaponDefinition.WeaponType.RANGED)
                                                            .orElse(false))
                                            .toList();
                                    rangedWeapons.forEach(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                    attachMasterToView(game, av, target, null);
                                })));
    }

    /**
     * Builds {@code Artistically Inept} ({@code 100101}): 1 pool, Brujah; attach to ready Brujah
     * (Toreador cannot block; Toreador may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder artisticallyInept(String id) {
        return masterCard(id, "Artistically Inept", "Brujah", 1, false, false, false, false)
                .gameAction(attachMasterToMinionAction(1, controlsReadyClan("Brujah"),
                        (game, v) -> isReady().test(game, v) && hasClan("Brujah").test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Artistically Inept")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(vampireOfClan("Toreador"))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

    /**
     * Builds {@code Blind Spot} ({@code 100188}): choose a vampire you control and an ally or
     * younger vampire controlled by prey — marks prey's minion so it cannot block or play
     * reactions against that vampire this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blindSpot(String id) {
        return masterCard(id, "Blind Spot", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !controlledReadyVampires(game, playerIdOf(s)).isEmpty()
                                && !preyMinions(game, playerIdOf(s)).isEmpty())
                        .argument(controlledReadyVampireArg(Attributes.TARGET_MINION))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION_2)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CANNOT_BLOCK_VAMPIRES, true);
                                    av.optionalId(Attributes.TARGET_MINION)
                                            .ifPresent(aid -> target.set(Attributes.OPTION, "blindSpot:" + aid));
                                })));
    }

    /**
     * Builds {@code Brainwash} ({@code 100245}): attach to an uncontrolled minion in prey's
     * uncontrolled region (no transfers allowed; any minion may burn as +1 stealth D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brainwash(String id) {
        return masterCard(id, "Brainwash", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !game.view().player(playerIdOf(s)).prey().uncontrolled().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().view().player(av.controllerId()).prey()
                                        .uncontrolled().stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(unc -> attachMasterToView(game, av, unc, null))))
                .providedGameAction(burnMasterAsAction(id, "Brainwash", 1, true));
    }

    /**
     * Builds {@code Burden the Mind} ({@code 100268}): 1 pool; attach to any minion; attached
     * minion may burn this card and unlock as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burdenTheMind(String id) {
        return masterCard(id, "Burden the Mind", null, 1, false, false, false, false)
                .gameAction(attachMasterToMinionAction(1, null, (game, v) -> isReady().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Burden the Mind: Burn Card and Unlock")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    findActionSource(game, action)
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Bureaucratic Overload} ({@code 100269}): Unique; put in play; political
     * actions cost 1 additional blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bureaucraticOverload(String id) {
        return masterCard(id, "Bureaucratic Overload", null, 0, true, false, false, false)
                .costModifier(ctx -> ctx != null && ctx.card() != null
                        && ctx.card().get(Card.TYPE) != null
                        && ctx.card().get(Card.TYPE).contains("Political Action")
                        ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO)
                .gameAction(putInPlayMasterAction(0, null));
    }

    /**
     * Builds {@code Chanjelin Ward} ({@code 100326}): Kiasyd, Burn Option; attach to controlled
     * vampire (other Methuselahs' actions targeting host cost +1 blood; host may burn to fail an
     * action targeting host; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chanjelinWard(String id) {
        return masterCard(id, "Chanjelin Ward", "Kiasyd", 0, false, false, true, false)
                .gameAction(attachMasterToMinionAction(0, controlsReadyClan("Kiasyd"),
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Chanjelin Ward: Burn to Cause Action Targeting Host to Fail")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> subject.id().equals(a.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Cultivated Blood Shortage} ({@code 100480}): put in play; each Ventrue burns
     * 1 blood during controller's unlock phase (or locks if unable); any vampire may burn as +1
     * stealth D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cultivatedBloodShortage(String id) {
        return masterCard(id, "Cultivated Blood Shortage", null, 0, false, false, false, false)
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Cultivated Blood Shortage: Ventrue Burn 1 Blood or Lock")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                        && active.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && hasClan("Ventrue").test(game, v)))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            UUID activeId = av.controllerId();
                            game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested()
                                            && activeId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && hasClan("Ventrue").test(game, v))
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
                .providedGameAction(burnMasterAsAction(id, "Cultivated Blood Shortage", 1, true));
    }

    /**
     * Builds {@code Danse Macabre} ({@code 100491}): choose a ready Sabbat vampire you control;
     * marks that vampire so once this turn after a successful action they may burn 1 blood to
     * unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder danseMacabre(String id) {
        return masterCard(id, "Danse Macabre", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyVampireOfSect(Sect.SABBAT))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(v -> attachMasterToView(game, av, v, null))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Danse Macabre: Burn 1 Blood to Unlock After Successful Action")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(a -> {
                                        StandardGameActions.payBlood(a, 1);
                                        a.set(Attributes.LOCKED, false);
                                    });
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Demonstration} ({@code 100522}): 1 pool, Unique, Ventrue antitribu; put in
     * play; lock during polling to cancel votes and ballots of any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder demonstration(String id) {
        return masterCard(id, "Demonstration", "Ventrue antitribu", 1, true, false, false, false)
                .gameAction(putInPlayMasterAction(1, controlsReadyClan("Ventrue antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":abstain")
                        .name("Demonstration: Lock to Cancel Vampire's Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum()))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .argument(readyVampireTargetArg())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION).ifPresent(tid -> game.view().currentReferendum()
                                    .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Demonstration")));
                        }));
    }

    /**
     * Builds {@code Dominion} ({@code 100574}): attach to a Black Hand vampire (vampires must
     * burn 1 blood to attempt to block; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dominion(String id) {
        return masterCard(id, "Dominion", null, 0, false, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && isBlackHand().test(game, v) && notHasAttachedCard(id).test(game, v), null));
    }

    /**
     * Builds {@code Ebony Fox Hunt} ({@code 100606}): 1 pool, out-of-turn; cancel a blood hunt
     * called on a Black Hand vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ebonyFoxHunt(String id) {
        return masterCard(id, "Ebony Fox Hunt", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(canPayPool(1), hasActiveBloodHunt(),
                                controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand()))))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

    /**
     * Builds {@code Elysium: Sforzesco Castle} ({@code 100630}): 1 pool, Unique location; lock
     * when a vampire you control blocks a Camarilla vampire to unlock the blocking vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elysiumSforzescoCastle(String id) {
        return masterCard(id, "Elysium: Sforzesco Castle", null, 1, true, true, false, false)
                .gameAction(putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":keep_unlocked")
                        .name("Elysium: Sforzesco Castle: Lock to Unlock Blocking Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .flatMap(ActionView::blockingMinion)
                                        .filter(b -> subject.id().equals(b.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            game.view().currentAction().flatMap(ActionView::blockingMinion)
                                    .ifPresent(b -> b.set(Attributes.LOCKED, false));
                        }));
    }

    /**
     * Builds {@code Ephor} ({@code 100654}): 1 pool, Unique, Ventrue; attach to Ventrue with
     * capacity 8 or more (+1 intercept, +1 vote).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ephor(String id) {
        return masterCard(id, "Ephor", "Ventrue", 1, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.INTERCEPT, 1, "Ephor (+1 intercept)"))
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 1, "Ephor (+1 vote)"))
                .gameAction(attachMasterToMinionAction(1, controlsReadyClan("Ventrue"),
                        (game, v) -> isReady().test(game, v) && hasClan("Ventrue").test(game, v)
                                && hasMinCapacity(8).test(game, v), null));
    }

    /**
     * Builds {@code Fortschritt Library} ({@code 100775}): search library for a Gehenna event
     * card and add it to hand (once per game).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fortschrittLibrary(String id) {
        return masterCard(id, "Fortschritt Library", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !game.view().optionalBoolean(Attributes.OPTION, false)
                                && !gehennaEventsInLibrary(game.view().player(playerIdOf(s))).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> gehennaEventsInLibrary(av.game().view().player(av.controllerId()))
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.HAND);
                                        game.reconcile();
                                    }
                                })));
    }

    // =========================================================================
    // Part 2: StandardCardsMastersPart2 (26 cards)
    // =========================================================================

    /**
     * Builds {@code Gangrel Conspiracy} ({@code 100805}): Gangrel antitribu, out-of-turn; cancel
     * a blood hunt called on a Gangrel antitribu.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangrelConspiracy(String id) {
        return masterCard(id, "Gangrel Conspiracy", "Gangrel antitribu", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(controlsReadyClan("Gangrel antitribu"), hasActiveBloodHunt()))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

    /**
     * Builds {@code Giovanni Discrimination} ({@code 100830}): 1 pool, Unique; put in play (any
     * Giovanni burns +1 blood when attempting to block; any minion may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giovanniDiscrimination(String id) {
        return masterCard(id, "Giovanni Discrimination", null, 1, true, false, false, false)
                .gameAction(putInPlayMasterAction(1, null))
                .providedGameAction(burnMasterAsAction(id, "Giovanni Discrimination", 0, true));
    }

    /**
     * Builds {@code Haven Affinity} ({@code 100895}): 1 pool, Unique, Tzimisce; attach to a
     * Tzimisce.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder havenAffinity(String id) {
        return masterCard(id, "Haven Affinity", "Tzimisce", 1, true, false, false, false)
                .gameAction(attachMasterToMinionAction(1, controlsReadyClan("Tzimisce"),
                        (game, v) -> isReady().test(game, v) && hasClan("Tzimisce").test(game, v), null));
    }

    /**
     * Builds {@code Hospital Food} ({@code 100938}): Unique location, Anarch; lock on hunt action
     * to grant an Anarch +1 blood on successful hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hospitalFood(String id) {
        return masterCard(id, "Hospital Food", null, 0, true, true, false, false)
                .sect(Sect.ANARCH)
                .gameAction(putInPlayMasterAction(0, controlsReadyVampireOfSect(Sect.ANARCH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bonus_hunt")
                        .name("Hospital Food: Lock for +1 Hunt Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && a.actingMinion()
                                                        .map(m -> vampireOfSect(Sect.ANARCH).test(game, m))
                                                        .orElse(false))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            game.view().currentAction().flatMap(ActionView::actingMinion)
                                    .ifPresent(a -> addBloodUpToCapacity(a, 1));
                        }));
    }

    /**
     * Builds {@code House of Sorrow} ({@code 100942}): 1 pool, Unique location; lock to unlock
     * any non-minion card you control (both skip next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder houseOfSorrow(String id) {
        return masterCard(id, "House of Sorrow", null, 1, true, true, false, false)
                .gameAction(putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_card")
                        .name("House of Sorrow: Lock to Unlock Non-Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && !lockedNonMinionCards(game, subject.id(), provider.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> lockedNonMinionCards(av.game(), av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> {
                                p.set(Attributes.LOCKED, true);
                                p.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            });
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(c -> {
                                        c.set(Attributes.LOCKED, false);
                                        c.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                        }));
    }

    /**
     * Builds {@code Humanitas} ({@code 100943}): Unique; attach to a ready vampire you control
     * (+1 stealth on rescue, cannot commit diablerie).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder humanitas(String id) {
        return masterCard(id, "Humanitas", null, 0, true, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rescue_stealth")
                        .name("Humanitas: +1 Stealth on Rescue")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Humanitas"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.RESCUE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Illegal Search and Seizure} ({@code 100951}): burn a weapon costing &gt; 2
     * pool or inflicting aggravated or &gt; 3 damage; bearer takes 1 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder illegalSearchAndSeizure(String id) {
        return masterCard(id, "Illegal Search and Seizure", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !heavyWeaponsInPlay(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> heavyWeaponsInPlay(av.game()).stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(w -> {
                                    Optional<View> bearer = w.attachedToId().flatMap(bid -> findView(game, bid));
                                    StandardGameActions.burnPermanentToAshHeap(game, w);
                                    bearer.ifPresent(b -> applyUnpreventableDamage(game, b, 1));
                                })));
    }

    /**
     * Builds {@code Inbase Discotek, Frankfurt} ({@code 100968}): 2 pool, Unique location; lock
     * to give a vampire who hunted +1 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inbaseDiscotekFrankfurt(String id) {
        return masterCard(id, "Inbase Discotek, Frankfurt", null, 2, true, true, false, false)
                .gameAction(putInPlayMasterAction(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hunt_blood")
                        .name("Inbase Discotek, Frankfurt: Lock for +1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && !readyVampires(game).isEmpty())
                        .argument(readyVampireTargetArg())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(v -> addBloodUpToCapacity(v, 1));
                        }));
    }

    /**
     * Builds {@code Infamous Insurgent} ({@code 100975}): Unique; attach to a Red List Anarch
     * vampire (+2 votes, infernal; unlock a ready Anarch during minion phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infamousInsurgent(String id) {
        return masterCard(id, "Infamous Insurgent", null, 0, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 2, "Infamous Insurgent (+2 votes)"))
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && vampireOfSect(Sect.ANARCH).test(game, v)
                                && isRedList().test(game, v),
                        card -> card.attachedToId().flatMap(hid -> findView(card.game(), hid))
                                .ifPresent(h -> h.set(Card.INFERNAL, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Infamous Insurgent: Unlock a Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (g, s) -> g.view().phase() == Phase.MINION))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(v -> v.set(Attributes.LOCKED, false));
                        }));
    }

    /**
     * Builds {@code Island of Yiaros} ({@code 101013}): 2 pool, Unique location, Ventrue; lock
     * to give a striking vampire you control +X strength where X = votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder islandOfYiaros(String id) {
        return masterCard(id, "Island of Yiaros", "Ventrue", 2, true, true, false, false)
                .gameAction(putInPlayMasterAction(2, controlsReadyClan("Ventrue")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote_strength")
                        .name("Island of Yiaros: Lock for +X Strength (X = Votes)")
                        .combat(CombatEffectDefinition.builder(id + ":str_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    eff.subjectId().ifPresent(sid -> {
                                        View vamp = game.getView(sid);
                                        int votes = vamp.integerValue(Attributes.VOTES, 0).value();
                                        if (votes > 0) {
                                            eff.set(Attributes.COUNTERS, votes);
                                        }
                                    });
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.controllerId())));
    }

    /**
     * Builds {@code Legacy of Caine} ({@code 101086}): attach to another Methuselah's vampire
     * with capacity &gt; 6 (cannot hunt normally; may hunt by stealing 1 blood as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legacyOfCaine(String id) {
        return masterCard(id, "Legacy of Caine", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersCapAbove6Vampires(game, playerIdOf(s)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> otherPlayersCapAbove6Vampires(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CANNOT_HUNT, true);
                                    attachMasterToView(game, av, target, null);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("Legacy of Caine: Steal 1 Blood from Another Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid)).orElse(null);
                                    if (actor != null && target != null
                                            && target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(target, 1);
                                        addBloodUpToCapacity(actor, 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .argument(readyVampireTargetArg()));
    }

    /**
     * Builds {@code Legendary Vampire} ({@code 101091}): 2 pool, Unique; attach to vampire with
     * capacity 7 or more (+2 bleed, +2 votes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legendaryVampire(String id) {
        return masterCard(id, "Legendary Vampire", null, 2, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 2, "Legendary Vampire (+2 bleed)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 2, "Legendary Vampire (+2 votes)"))
                .gameAction(attachMasterToMinionAction(2, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && hasMinCapacity(7).test(game, v), null));
    }

    /**
     * Builds {@code Malkavian Dementia} ({@code 101150}): take control of another Methuselah's
     * ready Malkavian until your next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianDementia(String id) {
        return masterCard(id, "Malkavian Dementia", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersReadyClan(game, playerIdOf(s), "Malkavian").isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersReadyClan(av.game(), av.controllerId(), "Malkavian")
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CONTROLLER, av.controllerId());
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Malkavian Derangement: Paranoia} ({@code 101152}): attach to a Malkavian
     * antitribu (cannot perform actions; vampires may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianDerangementParanoia(String id) {
        return masterCard(id, "Malkavian Derangement: Paranoia", null, 0, false, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && hasClan("Malkavian antitribu").test(game, v),
                        card -> card.attachedToId().flatMap(hid -> findView(card.game(), hid))
                                .ifPresent(h -> h.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*"))))
                .providedGameAction(burnMasterAsAction(id, "Malkavian Derangement: Paranoia", 0, true));
    }

    /**
     * Builds {@code Mistrust} ({@code 101228}): 1 pool; burn a scarce vampire in torpor or move
     * a ready scarce vampire to owner's uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mistrust(String id) {
        return masterCard(id, "Mistrust", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), (game, s) -> !scarceVampiresInPlay(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> scarceVampiresInPlay(av.game()).stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(v -> {
                                    if (isInTorpor().test(game, v)) {
                                        game.queue().push(Events.changeMinionRegion(
                                                v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    } else if (v instanceof CardView cv) {
                                        cv.moveTo(Region.UNCONTROLLED);
                                        game.reconcile();
                                    }
                                })));
    }

    /**
     * Builds {@code New in Town} ({@code 101278}): Unique; attach to a vampire with capacity
     * below 8 (-1 stealth; attached vampire may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder newInTown(String id) {
        return masterCard(id, "New in Town", null, 0, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.STEALTH, -1, "New in Town (-1 stealth)"))
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v) && capacityOf(v) < 8, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn New in Town")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Oath of Loyalty} ({@code 101308}): attach to a Banu Haqim controlled by
     * another Methuselah (cannot bleed you; another Banu Haqim may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder oathOfLoyalty(String id) {
        return masterCard(id, "Oath of Loyalty", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersReadyClan(game, playerIdOf(s), "Banu Haqim").isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersReadyClan(av.game(), av.controllerId(), "Banu Haqim")
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> attachMasterToView(game, av, target,
                                        card -> card.set(Attributes.TARGET_PLAYER, av.controllerId())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Oath of Loyalty")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Pentex™ Loves You!} ({@code 101383}): 2 pool, Unique location; lock during
     * a bleed action by a Sabbat vampire to burn 1 blood for +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pentexLovesYou(String id) {
        return masterCard(id, "Pentex\u2122 Loves You!", null, 2, true, true, false, false)
                .gameAction(putInPlayMasterAction(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":plus_bleed")
                        .name("Pentex Loves You!: Lock & Burn 1 Blood for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Pentex Loves You!")
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)));
    }

    /**
     * Builds {@code Personal Involvement} ({@code 101394}): 3 pool; if prey has more pool than
     * you (after paying cost), prey burns 3 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder personalInvolvement(String id) {
        return masterCard(id, "Personal Involvement", null, 3, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(canPayPool(3))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey.pool() > ctrl.pool()) {
                                StandardGameActions.payPool(game, prey, 3);
                            }
                        }));
    }

    /**
     * Builds {@code Powerbase: Savannah} ({@code 101442}): Unique location, Elysium; lock
     * another unique location you control to end combat involving acting vampire before range;
     * any vampire may steal as D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseSavannah(String id) {
        return masterCard(id, "Powerbase: Savannah", null, 0, true, true, false, false)
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Powerbase: Savannah: Lock Other Unique Location to End Combat")
                        .combat(CombatEffectDefinition.builder(id + ":end_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> {
                                    eff.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    combat.enterEndOfCombat();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentCombat().map(c -> c.isActingMinion(subject.id())).orElse(false)
                                && !otherUnlockedUniqueLocations(game, provider.controllerId(), provider.id())
                                        .isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> otherUnlockedUniqueLocations(av.game(), av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream().map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal Powerbase: Savannah")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSource(game, action).ifPresent(loc -> {
                                    loc.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    loc.set(Attributes.ATTACHED_TO, action.actingPlayerId());
                                    game.reconcile();
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

    /**
     * Builds {@code Protected Resources} ({@code 101500}): 2 pool; put in play (cap bleed
     * against you at 2; burn if you bleed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protectedResources(String id) {
        return masterCard(id, "Protected Resources", null, 2, false, false, false, false)
                .gameAction(putInPlayMasterAction(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cap_bleed")
                        .name("Protected Resources: Cap Bleed at 2")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    if (action.bleedAmount() > 2) {
                                        action.set(Attributes.BLEED_AMOUNT, 2);
                                    }
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.BLEED
                                                && a.bleedAmount() > 2)
                                        .orElse(false)));
    }

    /**
     * Builds {@code Ravager} ({@code 101548}): Kiasyd; attach to a Kiasyd (non-changelings
     * cannot block undirected hunt actions).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ravager(String id) {
        return masterCard(id, "Ravager", "Kiasyd", 0, false, false, false, false)
                .gameAction(attachMasterToMinionAction(0, controlsReadyClan("Kiasyd"),
                        (game, v) -> isReady().test(game, v) && hasClan("Kiasyd").test(game, v), null));
    }

    /**
     * Builds {@code Recruitment} ({@code 101569}): 2 pool; search crypt for a vampire and place
     * it in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recruitment(String id) {
        return masterCard(id, "Recruitment", null, 2, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(2),
                                (game, s) -> !game.view().player(playerIdOf(s)).crypt().isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.CRYPT)
                                .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.UNCONTROLLED);
                                        game.reconcile();
                                    }
                                })));
    }

    /**
     * Builds {@code Regenerative Blood} ({@code 101586}): 1 pool, Unique, Samedi, Burn Option;
     * attach to a Samedi you control (heals 2 non-aggravated damage per blood burned).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regenerativeBlood(String id) {
        return masterCard(id, "Regenerative Blood", "Samedi", 1, true, false, true, false)
                .gameAction(attachMasterToMinionAction(1, controlsReadyClan("Samedi"),
                        (game, v) -> isReady().test(game, v) && hasClan("Samedi").test(game, v), null));
    }

    /**
     * Builds {@code Remover} ({@code 101601}): attach to a Black Hand vampire (grants +1 stealth
     * D action to lock any card; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder remover(String id) {
        return masterCard(id, "Remover", null, 0, false, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && isBlackHand().test(game, v) && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_card")
                        .name("Remover: Lock Any Card")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(c -> c.set(Attributes.LOCKED, true))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Secret Passage} ({@code 101710}): attach to a ready minion you control (burn
     * to fail a directed action targeting host while ready; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder secretPassage(String id) {
        return masterCard(id, "Secret Passage", null, 0, false, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":escape")
                        .name("Secret Passage: Burn to Fail Directed Action Targeting Host")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && isReady().test(game, subject)
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.isDirected()
                                                && subject.id().equals(a.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                        .orElse(false)));
    }

    // =========================================================================
    // Part 3: StandardCardsMastersPart3 (10 cards)
    // =========================================================================

    /**
     * Builds {@code The Art of Love} ({@code 100096}): Toreador antitribu; take control of an
     * ally controlled by another Methuselah until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theArtOfLove(String id) {
        return masterCard(id, "The Art of Love", "Toreador antitribu", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(controlsReadyClan("Toreador antitribu"),
                                (game, s) -> !otherPlayersAllies(game, playerIdOf(s)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersAllies(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(ally -> {
                                    ally.set(Attributes.CONTROLLER, av.controllerId());
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code The Crocodile Temple} ({@code 100449}): Unique location, Ministry; lock
     * after resolution of a successful action directed at you to inflict 1 environmental damage
     * on acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCrocodileTemple(String id) {
        return masterCard(id, "The Crocodile Temple", "Ministry", 0, true, true, false, false)
                .gameAction(putInPlayMasterAction(0, controlsReadyClan("Ministry")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":smite")
                        .name("The Crocodile Temple: Lock for 1 Environmental Damage")
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> applyUnpreventableDamage(game, a, 1));
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())));
    }

    /**
     * Builds {@code The Damned} ({@code 100490}): 1 pool, Unique; attach to a vampire with
     * capacity below 5 (burns 1 additional blood after each successful bleed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theDamned(String id) {
        return masterCard(id, "The Damned", null, 1, true, false, false, false)
                .gameAction(attachMasterToMinionAction(1, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v) && capacityOf(v) < 5, null));
    }

    /**
     * Builds {@code The Hunt Club} ({@code 100946}): Unique; attach to any ready vampire (+1
     * stealth when attempting diablerie; cannot cast votes in own blood hunt).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theHuntClub(String id) {
        return masterCard(id, "The Hunt Club", null, 0, true, false, false, false)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":diablerie_stealth")
                        .name("The Hunt Club: +1 Stealth on Diablerie")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from The Hunt Club"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.DIABLERIE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code The Secret Library of Alexandria} ({@code 101708}): 1 pool, Unique location,
     * Nosferatu; draw a card each time you successfully bleed your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSecretLibraryOfAlexandria(String id) {
        return masterCard(id, "The Secret Library of Alexandria", "Nosferatu", 1, true, true, false, false)
                .gameAction(putInPlayMasterAction(1, controlsReadyClan("Nosferatu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("The Secret Library of Alexandria: Draw a Card")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView ctrl = game.view().player(action.actingPlayerId());
                                    if (!ctrl.library().isEmpty()) {
                                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                                    }
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.BLEED
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Tajdid} ({@code 101927}): Banu Haqim; once per game, lifts the Blood Curse
     * diablerie restriction on Banu Haqim for the rest of the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tajdid(String id) {
        return masterCard(id, "Tajdid", "Banu Haqim", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(controlsReadyClan("Banu Haqim"),
                                (game, s) -> !"tajdid".equals(game.view().optionalString(Attributes.OPTION).orElse(""))))
                        .evaluate((game, av) -> {
                            game.view().set(Attributes.OPTION, "tajdid");
                            game.views()
                                    .filter(v -> v.isInPlay() && hasClan("Banu Haqim").test(game, v))
                                    .forEach(v -> v.set(Card.BLOOD_CURSED, false));
                        }));
    }

    /**
     * Builds {@code Thicker than Blood} ({@code 101969}): 2 pool, Blood Brother; move a unique
     * same-circle Blood Brother from uncontrolled region to ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thickerThanBlood(String id) {
        return masterCard(id, "Thicker than Blood", BLOOD_BROTHER_CLAN, 2, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(2), controlsReadyClan(BLOOD_BROTHER_CLAN),
                                (game, s) -> !uncontrolledSameCircleBloodBrothers(game, playerIdOf(s)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledSameCircleBloodBrothers(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.READY);
                                        game.reconcile();
                                    }
                                })));
    }

    /**
     * Builds {@code Trophy: Diablerie} ({@code 102029}): Trophy; host gets +2 stealth on
     * diablerie and cannot have blood hunts called against them.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyDiablerie(String id) {
        return masterCard(id, "Trophy: Diablerie", null, 0, false, false, false, true)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v),
                        card -> card.attachedToId().flatMap(hid -> findView(card.game(), hid))
                                .ifPresent(h -> h.set(Attributes.CANNOT_CALL_BLOOD_HUNT, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":diablerie_stealth")
                        .name("Trophy: Diablerie: +2 Stealth on Diablerie")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Trophy: Diablerie"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.DIABLERIE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Trophy: Wealth} ({@code 102039}): Trophy; enters with 5 counters that can
     * pay equipment blood or pool costs (burns when last counter removed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyWealth(String id) {
        return masterCard(id, "Trophy: Wealth", null, 0, false, false, false, true)
                .gameAction(attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v),
                        card -> card.set(Attributes.COUNTERS, 5)));
    }

    /**
     * Builds {@code Vox Domini} ({@code 102132}): 1 pool, out-of-turn; fail an active
     * referendum (once per game per Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder voxDomini(String id) {
        return masterCard(id, "Vox Domini", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .usable(allOf(canPayPool(1), hasActiveReferendum(),
                                (game, s) -> game.view().currentReferendum()
                                        .map(r -> r.state() == ReferendumState.POLLING
                                                || r.state() == ReferendumState.PRE_POLLING)
                                        .orElse(false)))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder masterCard(
            String id,
            String name,
            String clan,
            int poolCost,
            boolean unique,
            boolean location,
            boolean burnOption,
            boolean trophy) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE);
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (unique) {
            b.unique();
        }
        if (location) {
            b.location();
        }
        if (burnOption) {
            b.burnOption();
        }
        if (trophy) {
            b.trophy();
        }
        return b;
    }

    private static GameActionDefinitionBuilder putInPlayMasterAction(int poolCost, BiPredicate<Game, View> extraReq) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create().master();
        BiPredicate<Game, View> usable = poolCost > 0 ? canPayPool(poolCost) : null;
        if (extraReq != null) {
            usable = usable != null ? allOf(usable, extraReq) : extraReq;
        }
        if (usable != null) {
            b.usable(usable);
        }
        return b.evaluate((game, av) -> av.provider().ifPresent(card -> {
            if (card instanceof CardView cv) {
                cv.moveTo(Region.IN_PLAY);
                cv.set(Attributes.CONTROLLER, av.controllerId());
                cv.set(Attributes.ATTACHED_TO, av.controllerId());
                game.reconcile();
            }
        }));
    }

    private static GameActionDefinitionBuilder attachMasterToMinionAction(
            int poolCost,
            BiPredicate<Game, View> extraReq,
            BiPredicate<Game, View> targetFilter,
            Consumer<CardView> customizer) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create().master();
        BiPredicate<Game, View> hasTarget = (game, s) -> game.views()
                .anyMatch(v -> v.isInPlay() && !v.isContested() && targetFilter.test(game, v));
        BiPredicate<Game, View> usable = poolCost > 0 ? allOf(canPayPool(poolCost), hasTarget) : hasTarget;
        if (extraReq != null) {
            usable = allOf(usable, extraReq);
        }
        return b.usable(usable)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && targetFilter.test(av.game(), v))
                                .map(View::id).toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(target -> attachMasterToView(game, av, target, customizer)));
    }

    private static void attachMasterToView(
            Game game, GameActionView av, View host, Consumer<CardView> customizer) {
        av.provider().ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                card.set(Attributes.CONTROLLER, av.controllerId());
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.reconcile();
            }
        });
    }

    private static GameActionDefinitionBuilder burnMasterAsAction(
            String cardId, String cardName, int stealth, boolean directed) {
        return GameActionDefinitionBuilder.create(cardId + ":burn")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(directed)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .assignable(isMinion())
                .usable(isReadyAndUnlocked())
                .usable((game, provider, subject) -> provider != null && provider.isInPlay());
    }

    private static UUID playerIdOf(View subject) {
        return subject instanceof PlayerView ? subject.id() : subject.controllerId();
    }

    private static Optional<View> findView(Game game, UUID id) {
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<View> findActionSource(Game game, ActionView action) {
        return action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .flatMap(cid -> findView(game, cid));
    }

    private static BiPredicate<Game, View> hasActiveBloodHunt() {
        return (game, s) -> game.view().currentReferendum()
                .map(r -> StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(r.definition().id()))
                .orElse(false);
    }

    private static int capacityOf(View v) {
        return v.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static void addBloodUpToCapacity(View minion, int amount) {
        if (amount <= 0) {
            return;
        }
        int cur = minion.optionalInteger(Attributes.BLOOD, 0);
        int cap = capacityOf(minion);
        int next = cap > 0 ? Math.min(cap, cur + amount) : cur + amount;
        minion.set(Attributes.BLOOD, Math.max(cur, next));
    }

    private static void applyUnpreventableDamage(Game game, View target, int amount) {
        if (amount <= 0) {
            return;
        }
        int cur = target.optionalInteger(Attributes.BLOOD, 0);
        if (cur >= amount) {
            StandardGameActions.payBlood(target, amount);
        } else {
            target.set(Attributes.BLOOD, 0);
            if (isVampire().test(game, target)) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            } else {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
        }
    }

    private static List<View> readyVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v) && isVampire().test(game, v))
                .toList();
    }

    private static List<View> vampiresWithCapacityAbove(Game game, int minExclusive) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v) && capacityOf(v) > minExclusive)
                .toList();
    }

    private static List<View> controlledReadyVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && isVampire().test(game, v))
                .toList();
    }

    private static List<View> preyMinions(Game game, UUID controllerId) {
        UUID preyId = game.view().player(controllerId).prey().id();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && preyId.equals(v.controllerId())
                        && isReady().test(game, v) && isMinion().test(game, v))
                .toList();
    }

    private static List<CardView> gehennaEventsInLibrary(PlayerView player) {
        return player.library().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    return t != null && t.contains("Event");
                }).orElse(false))
                .toList();
    }

    private static List<View> lockedNonMinionCards(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && !Objects.equals(v.id(), excludeId)
                        && !isMinion().test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false))
                .toList();
    }

    private static List<View> heavyWeaponsInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(card -> {
                            WeaponDefinition wd = card.weaponDefinition().orElse(null);
                            if (wd == null) {
                                return false;
                            }
                            if (CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) > 2) {
                                return true;
                            }
                            StrikeDefinition sd = wd.strike();
                            return sd.damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                                    || sd.fixedDamage().orElse(0) > 3;
                        }).orElse(false))
                .toList();
    }

    private static List<View> otherPlayersCapAbove6Vampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isVampire().test(game, v) && capacityOf(v) > 6)
                .toList();
    }

    private static List<View> otherPlayersReadyClan(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && hasClan(clan).test(game, v))
                .toList();
    }

    private static List<View> otherPlayersAllies(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && isAlly().test(game, v))
                .toList();
    }

    private static List<View> scarceVampiresInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v) && isScarce().test(game, v))
                .toList();
    }

    private static List<View> otherUnlockedUniqueLocations(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && !Objects.equals(v.id(), excludeId)
                        && isLocationPermanent().test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && v.optionalCard().map(Card::isUnique).orElse(false))
                .toList();
    }

    private static List<View> uncontrolledSameCircleBloodBrothers(Game game, UUID controllerId) {
        List<Integer> readyCircles = game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && hasClan(BLOOD_BROTHER_CLAN).test(game, v))
                .map(MasterWave21Factories::circleOf)
                .toList();
        return game.view().player(controllerId).uncontrolled().stream()
                .filter(v -> hasClan(BLOOD_BROTHER_CLAN).test(game, v) && readyCircles.contains(circleOf(v)))
                .map(v -> (View) v)
                .toList();
    }

    private static int circleOf(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

    private static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> readyVampires(av.game()).stream().map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument controlledReadyVampireArg(String attr) {
        return EntityChoiceArgument.builder(attr)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> controlledReadyVampires(av.game(), av.controllerId())
                        .stream().map(View::id).toList())
                .build();
    }
}
