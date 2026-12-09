package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 12 Master cards (47 cards across
 * {@code StandardCardsMastersPart1/2/3}): locations, trifles, attachments,
 * pool/blood transfers, and watchtowers.
 */
public final class MasterWave12Factories {

    private static final String MASTER_TYPE = "Master";

    private MasterWave12Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsMastersPart1.java (11 cards)
    // =========================================================================

    /**
     * Builds {@code Acquired Ventrue Assets} ({@code 100019}): Giovanni; enters play with 1 blood
     * per Giovanni you control; during your master phase, move 1 blood to a Giovanni you control
     * (burn if 0); any non-Ventrue minion can burn as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder acquiredVentrueAssets(String id) {
        return CardBuilder.create(id)
                .name("Acquired Ventrue Assets")
                .type(MASTER_TYPE)
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan("Giovanni"))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int giovanniCount = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && vampireOfClan("Giovanni").test(game, v))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (giovanniCount <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, giovanniCount);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Acquired Ventrue Assets: Move 1 Blood to Giovanni")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan("Giovanni").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan("Giovanni").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        StandardGameActions.gainBloodCapped(vamp, 1);
                                        if (remaining - 1 <= 0) {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        } else {
                                            card.set(Attributes.BLOOD, remaining - 1);
                                        }
                                    });
                        })))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Acquired Ventrue Assets",
                        allOf(isMinion(), not(hasClan("Ventrue"))), 0));
    }

    /**
     * Builds {@code Aggressive Tactics} ({@code 100026}): cost 2 pool; put in play on a chosen
     * Methuselah (-1 hand size); any vampire can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder aggressiveTactics(String id) {
        return CardBuilder.create(id)
                .name("Aggressive Tactics")
                .type(MASTER_TYPE)
                .poolCost(2)
                .attributeEffect(Attributes.HAND_SIZE, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_PLAYER)
                                .filter(game::hasView)
                                .map(id2 -> game.view().player(id2))
                                .ifPresent(target -> StandardGameActions.putPlayedMasterInPlay(game, av, target))))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Aggressive Tactics", isVampire(), 0));
    }

    /**
     * Builds {@code Arcanum Chapterhouse, Alexandria} ({@code 100082}): unique location; predator
     * and prey each burn 1 pool during their unlock phase for each Hunting Ground they control;
     * any minion can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder arcanumChapterhouseAlexandria(String id) {
        return CardBuilder.create(id)
                .name("Arcanum Chapterhouse, Alexandria")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Arcanum Chapterhouse, Alexandria: Burn Pool for Hunting Grounds")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.isUsedThisTurn(id + ":unlock_burn")
                                    || !(subject instanceof PlayerView active) || active.isOusted()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            if (!active.id().equals(ctrl.predator().id()) && !active.id().equals(ctrl.prey().id())) {
                                return false;
                            }
                            return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                    && active.id().equals(v.controllerId())
                                    && v.optionalCard().map(Card::isHuntingGround).orElse(false));
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            PlayerView active = game.view().player(av.controllerId());
                            int hgCount = (int) game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested()
                                            && active.id().equals(v.controllerId())
                                            && v.optionalCard().map(Card::isHuntingGround).orElse(false))
                                    .count();
                            if (hgCount > 0) {
                                StandardGameActions.payPool(game, active, hgCount);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Arcanum Chapterhouse, Alexandria", isMinion(), 0));
    }

    /**
     * Builds {@code Blessed Resilience} ({@code 100181}): move a vampire in your ash heap with
     * superior Fortitude {@code [FOR]} and superior Necromancy {@code [NEC]} to your ready region
     * with 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessedResilience(String id) {
        BiPredicate<Game, View> ashHeapForNecVamp = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.ASH_HEAP).test(game, v)
                && vampireWithAllSuperior("for", "nec").test(game, v);
        return CardBuilder.create(id)
                .name("Blessed Resilience")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId()) && ashHeapForNecVamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && ashHeapForNecVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.set(Attributes.LOCKED, false);
                                        vamp.moveTo(Region.READY);
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Blooding by the Code} ({@code 100221}): Salubri antitribu, cost 1 pool; attach
     * to a Salubri antitribu you control (max 1): +1 Valeren, +1 strength, +1 capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodingByTheCode(String id) {
        return CardBuilder.create(id)
                .name("Blooding by the Code")
                .type(MASTER_TYPE)
                .clan("Salubri antitribu")
                .poolCost(1)
                .disciplineEffect(Disciplines.VALEREN)
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Attributes.CAPACITY, 1)
                .gameAction(attachMasterToControlledMinion(
                        id, 1, "Salubri antitribu",
                        allOf(isReady(), vampireOfClan("Salubri antitribu")), 1));
    }

    /**
     * Builds {@code Church of the Order of St. Blaise} ({@code 100347}): unique location, requires
     * ready Sabbat vampire; lock to add 1 counter to another location you control that uses
     * counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder churchOfTheOrderOfStBlaise(String id) {
        return CardBuilder.create(id)
                .name("Church of the Order of St. Blaise")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(allOf(isReady(), vampireOfSect(Sect.SABBAT)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Church of the Order of St. Blaise: Add 1 Counter to Location")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> !v.id().equals(provider.id())
                                        && v.isInPlay() && !v.isContested()
                                        && player.id().equals(v.controllerId())
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && (v.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                || v.optionalInteger(Attributes.BLOOD, 0) > 0)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.provider().map(provider -> av.game().views()
                                        .filter(v -> !v.id().equals(provider.id())
                                                && v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && v.optionalCard().map(Card::isLocation).orElse(false)
                                                && (v.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                        || v.optionalInteger(Attributes.BLOOD, 0) > 0))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(loc -> {
                                    provider.set(Attributes.LOCKED, true);
                                    if (loc.optionalInteger(Attributes.BLOOD, 0) > 0
                                            && loc.optionalInteger(Attributes.COUNTERS, 0) == 0) {
                                        loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    } else {
                                        loc.set(Attributes.COUNTERS, loc.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                    }
                                }))));
    }

    /**
     * Builds {@code Command Performance} ({@code 100383}): Daughter of Cacophony, unique, cost 2
     * pool, burn option; during your minion phase, lock to unlock a ready Daughter of Cacophony;
     * titled vampires can call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder commandPerformance(String id) {
        return CardBuilder.create(id)
                .name("Command Performance")
                .type(MASTER_TYPE)
                .unique()
                .clan("Daughter of Cacophony")
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Daughter of Cacophony")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Command Performance: Unlock Daughter of Cacophony")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfClan("Daughter of Cacophony").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfClan("Daughter of Cacophony").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(target -> {
                                    provider.set(Attributes.LOCKED, true);
                                    target.set(Attributes.LOCKED, false);
                                }))))
                .referendumDefinition(referendumBurnMasterDef(id + ":burn_ref:ref", 0))
                .providedGameAction(referendumBurnMasterAction(
                        id + ":burn_ref", "Call Referendum to Burn Command Performance",
                        allOf(isVampire(), isTitled())));
    }

    /**
     * Builds {@code Ennoia's Theater} ({@code 100646}): Gangrel / Gangrel antitribu, unique
     * location; lock for +1 hand size this turn OR lock during your influence phase for +1
     * transfer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ennoiasTheater(String id) {
        return CardBuilder.create(id)
                .name("Ennoia's Theater")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan("Gangrel / Gangrel antitribu")
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(
                                allOf(isReady(), isVampire(), hasAnyClan("Gangrel", "Gangrel antitribu")))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hand_size")
                        .name("Ennoia's Theater: +1 Hand Size This Turn")
                        .use()
                        .assignable(isPlayer())
                        .usable(unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            PlayerView ctrl = game.view().player(loc.controllerId());
                            ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                    ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0) + 1);
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Ennoia's Theater: +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable(unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            PlayerView ctrl = game.view().player(loc.controllerId());
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                        })));
    }

    /**
     * Builds {@code Esgrima} ({@code 100662}): unique trifle; lock during referendum polling to
     * give 3 additional votes to a vampire with capacity > 6; during your discard phase, your
     * predator takes control of Esgrima.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder esgrima(String id) {
        return CardBuilder.create(id)
                .name("Esgrima")
                .type(MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Esgrima: +3 Votes to Vampire (Cap > 6)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && hasMinCapacity(7).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && hasMinCapacity(7).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .ifPresent(targetId -> {
                                    card.set(Attributes.LOCKED, true);
                                    game.view().currentReferendum()
                                            .ifPresent(ref -> ref.addMinionBonusVotes(targetId, 3));
                                }))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_pass")
                        .name("Esgrima: Pass Control to Predator in Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    PlayerView pred = ctrl.predator();
                                    if (pred != null && !pred.id().equals(ctrl.id())) {
                                        StandardGameActions.transferPermanentControl(game, src, pred);
                                    }
                                })));
    }

    /**
     * Builds {@code From a Sinking Ship} ({@code 100793}): cost 1 pool, max 1/game; take control
     * of a minion (not a vampire with capacity 7+) controlled by a Methuselah with 3 or fewer pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fromASinkingShip(String id) {
        String playedFlag = "played_once_" + id;
        BiPredicate<Game, View> eligibleTarget = (game, v) -> isMinion().test(game, v)
                && isReady().test(game, v)
                && (!isVampire().test(game, v) || v.integerValue(Attributes.CAPACITY, 0).value() < 7)
                && game.view().player(v.controllerId()).pool() <= 3;
        return CardBuilder.create(id)
                .name("From a Sinking Ship")
                .type(MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1),
                                (game, s) -> !game.view().optionalBoolean(playedFlag, false)
                                        && game.views().anyMatch(v -> eligibleTarget.test(game, v)
                                                && !s.id().equals(v.controllerId()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v)
                                                && !av.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            game.view().set(playedFlag, true);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(minion -> {
                                        minion.set(Attributes.CONTROLLER, ctrl.id());
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // Part 2: StandardCardsMastersPart2.java (22 cards)
    // =========================================================================

    /**
     * Builds {@code Gang Territory} ({@code 100803}): Brujah antitribu, unique location, cost 2
     * pool; during your influence phase, lock to add 1 blood to a Brujah antitribu in your
     * uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gangTerritory(String id) {
        return uncontrolledBloodLocation(
                id, "Gang Territory", "Brujah antitribu", 2, "Brujah antitribu", null, true);
    }

    /**
     * Builds {@code Glutton} ({@code 100839}): Ishtarri, unique, cost X pool (Gluttons in your ash
     * heap); lock to unlock a ready Ishtarri you control (who burns 1 blood); any vampire can burn
     * this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder glutton(String id) {
        return CardBuilder.create(id)
                .name("Glutton")
                .type(MASTER_TYPE)
                .unique()
                .clan("Ishtarri")
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(controlsReadyClan("Ishtarri"), (game, s) -> {
                            if (!(s instanceof PlayerView p)) {
                                return false;
                            }
                            int cost = (int) p.ashHeap().stream()
                                    .filter(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .count();
                            return p.pool() >= cost;
                        }))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int cost = (int) ctrl.ashHeap().stream()
                                    .filter(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .count();
                            if (cost > 0) {
                                StandardGameActions.payPool(game, ctrl, cost);
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Glutton: Unlock Ready Ishtarri (Burns 1 Blood)")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfClan("Ishtarri").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfClan("Ishtarri").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(ish -> {
                                    card.set(Attributes.LOCKED, true);
                                    ish.set(Attributes.LOCKED, false);
                                    if (ish.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(ish, 1);
                                    }
                                }))))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Glutton", isVampire(), 0));
    }

    /**
     * Builds {@code Goodnight, Sweet Prince} ({@code 100843}): Ravnos, cost 2 pool; lock an
     * unlocked Ravnos you control; move top card of any Methuselah's crypt to their ash heap; if
     * Prince, gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder goodnightSweetPrince(String id) {
        return CardBuilder.create(id)
                .name("Goodnight, Sweet Prince")
                .type(MASTER_TYPE)
                .clan("Ravnos")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2),
                                controlsMinionMatching(allOf(isReadyAndUnlocked(), vampireOfClan("Ravnos"))),
                                (game, s) -> game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.crypt().isEmpty())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan("Ravnos").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(ravnos -> ravnos.set(Attributes.LOCKED, true));
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_PLAYER)
                                    .filter(game::hasView)
                                    .map(pid -> game.view().player(pid))
                                    .ifPresent(target -> {
                                        List<CardView> crypt = target.crypt();
                                        if (!crypt.isEmpty()) {
                                            CardView top = crypt.getFirst();
                                            boolean isPrince = top.optionalCard()
                                                    .map(c -> Title.PRINCE.name().equalsIgnoreCase(c.get(Card.TITLE)))
                                                    .orElse(false);
                                            top.moveTo(Region.ASH_HEAP);
                                            if (isPrince) {
                                                gainPool(ctrl, 2);
                                            }
                                            game.reconcile();
                                        }
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Houngan} ({@code 100940}): Samedi, unique, cost 1 pool; attach to ready Samedi
     * you control; during your unlock phase, attached Samedi gains 1 blood (and may lock to gain 1
     * additional blood); any other Samedi may move this card to self as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder houngan(String id) {
        return CardBuilder.create(id)
                .name("Houngan")
                .type(MASTER_TYPE)
                .unique()
                .clan("Samedi")
                .poolCost(1)
                .gameAction(attachMasterToControlledMinion(
                        id, 1, "Samedi", allOf(isReady(), vampireOfClan("Samedi")), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain")
                        .name("Houngan: Attached Samedi Gains 1 Blood")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_gain")
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> isReady().test(game, v))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_gain");
                            src.optionalId(Attributes.ATTACHED_TO)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isReady().test(game, v))
                                    .ifPresent(samedi -> StandardGameActions.gainBloodCapped(samedi, 1));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_extra_blood")
                        .name("Houngan: Lock Samedi for +1 Blood")
                        .use()
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.subject().ifPresent(samedi -> {
                            samedi.set(Attributes.LOCKED, true);
                            StandardGameActions.gainBloodCapped(samedi, 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move")
                        .name("Houngan: Move to Self (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> action
                                        .optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, actor.controllerId());
                                            actor.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && !Optional.of(subject.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))));
    }

    /**
     * Builds {@code Information Network} ({@code 100985}): Nosferatu antitribu, unique, cost 1
     * pool; lock to give a Nosferatu antitribu you control +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder informationNetwork(String id) {
        return CardBuilder.create(id)
                .name("Information Network")
                .type(MASTER_TYPE)
                .unique()
                .clan("Nosferatu antitribu")
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Nosferatu antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Information Network: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Information Network"))
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Ishtarri Warlord} ({@code 101012}): Ishtarri, cost 1 pool; attach to an
     * Ishtarri you control (max 1): optional maneuver or press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ishtarriWarlord(String id) {
        return CardBuilder.create(id)
                .name("Ishtarri Warlord")
                .type(MASTER_TYPE)
                .clan("Ishtarri")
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
                .gameAction(attachMasterToControlledMinion(
                        id, 1, "Ishtarri", allOf(isReady(), vampireOfClan("Ishtarri")), 1));
    }

    /**
     * Builds {@code Khobar Towers, Al-Khubar} ({@code 101048}): Ministry, unique location, cost 2
     * pool; during your unlock phase, lock to remove a ready minion you control from the game and
     * gain X pool (capacity or cost).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder khobarTowersAlKhubar(String id) {
        return CardBuilder.create(id)
                .name("Khobar Towers, Al-Khubar")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan("Ministry")
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Ministry")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_for_pool")
                        .name("Khobar Towers: Remove Ready Minion for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v) && isMinion().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(minion -> {
                                    loc.set(Attributes.LOCKED, true);
                                    int poolGain = isVampire().test(game, minion)
                                            ? minion.integerValue(Attributes.CAPACITY, 0).value()
                                            : minion.optionalCard()
                                                    .map(c -> Math.max(
                                                            parseIntOrZero(c.get(Card.POOL_COST)),
                                                            parseIntOrZero(c.get(Card.BLOOD_COST))))
                                                    .orElse(0);
                                    minion.moveTo(Region.REMOVED);
                                    if (poolGain > 0) {
                                        gainPool(game.view().player(av.controllerId()), poolGain);
                                    }
                                    game.reconcile();
                                }))));
    }

    /**
     * Builds {@code Letter from Vienna} ({@code 101097}): lock all ready Tremere.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder letterFromVienna(String id) {
        return CardBuilder.create(id)
                .name("Letter from Vienna")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            game.views()
                                    .filter(v -> isReady().test(game, v) && vampireOfClan("Tremere").test(game, v))
                                    .forEach(v -> v.set(Attributes.LOCKED, true));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Liquidation} ({@code 101112}): do not replace until your discard phase; burn 7
     * cards from the top of your library to gain 3 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder liquidation(String id) {
        return CardBuilder.create(id)
                .name("Liquidation")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && p.library().size() >= 7)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<CardView> lib = ctrl.library();
                            int toBurn = Math.min(7, lib.size());
                            for (int i = 0; i < toBurn; i++) {
                                lib.get(i).moveTo(Region.ASH_HEAP);
                            }
                            gainPool(ctrl, 3);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code London Evening Star, Tabloid Newspaper} ({@code 101120}): unique location, cost
     * 3 pool; lock to give any minion +1 intercept for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder londonEveningStar(String id) {
        return CardBuilder.create(id)
                .name("London Evening Star, Tabloid Newspaper")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("London Evening Star: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from London Evening Star"))
                        .assignable(isMinion())
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Mbare Market, Harare} ({@code 101189}): unique location, cost 3 pool; lock to
     * add 1 blood from the bank to a Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mbareMarketHarare(String id) {
        return uncontrolledBloodLocation(
                id, "Mbare Market, Harare", null, 3, null, Sect.LAIBON, false);
    }

    /**
     * Builds {@code Metro Underground} ({@code 101207}): unique location; during your discard
     * phase, lock and burn 1 pool to unlock a vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder metroUnderground(String id) {
        return CardBuilder.create(id)
                .name("Metro Underground")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Metro Underground: Burn 1 Pool to Unlock Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payPool(game, game.view().player(av.controllerId()), 1);
                                    vamp.set(Attributes.LOCKED, false);
                                }))));
    }

    /**
     * Builds {@code Momentum's Edge} ({@code 101237}): unique, requires 1+ victory points; during
     * your unlock phase, lock to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder momentumsEdge(String id) {
        return CardBuilder.create(id)
                .name("Momentum's Edge")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(StandardGameActions.locationPlay(
                        0, (game, s) -> s instanceof PlayerView p && p.victoryPoints() >= 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Momentum's Edge: Gain 1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            gainPool(game.view().player(av.controllerId()), 1);
                        })));
    }

    /**
     * Builds {@code Monastery of Shadows} ({@code 101238}): unique location, cost 3 pool; +1 hand
     * size; lock to give a vampire with capacity 8 or more +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder monasteryOfShadows(String id) {
        return CardBuilder.create(id)
                .name("Monastery of Shadows")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Monastery of Shadows: +1 Stealth (Cap 8+)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Monastery of Shadows"))
                        .assignable(allOf(isVampire(), hasMinCapacity(8)))
                        .usable(allOf(isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Nocturn Theater} ({@code 101294}): unique location, cost 2 pool; during your
     * unlock phase, lock this card and a ready vampire you control to lock a minion controlled by
     * your prey; any titled vampire can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nocturnTheater(String id) {
        return CardBuilder.create(id)
                .name("Nocturn Theater")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_prey_minion")
                        .name("Nocturn Theater: Lock Prey Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> {
                            if (!unlockedLocationControlledByPlayer().test(game, provider, subject)
                                    || !(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            UUID preyId = ctrl.prey().id();
                            boolean hasOwnUnlockedVamp = game.views().anyMatch(v -> ctrl.id().equals(v.controllerId())
                                    && isReadyAndUnlocked().test(game, v) && isVampire().test(game, v));
                            boolean hasPreyUnlockedMinion = game.views().anyMatch(v -> preyId.equals(v.controllerId())
                                    && isReadyAndUnlocked().test(game, v) && isMinion().test(game, v));
                            return hasOwnUnlockedVamp && hasPreyUnlockedMinion;
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID preyId = av.game().view().player(av.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> preyId.equals(v.controllerId())
                                                    && isReadyAndUnlocked().test(av.game(), v)
                                                    && isMinion().test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_MINION_2)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(own -> own.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(preyMinion -> preyMinion.set(Attributes.LOCKED, true));
                        })))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Nocturn Theater", allOf(isVampire(), isTitled()), 0));
    }

    /**
     * Builds {@code Nosferatu Kingdom} ({@code 101300}): Nosferatu antitribu, unique location,
     * cost 2 pool; during your influence phase, lock to add 1 blood to a Nosferatu antitribu in
     * your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuKingdom(String id) {
        return uncontrolledBloodLocation(
                id, "Nosferatu Kingdom", "Nosferatu antitribu", 2, "Nosferatu antitribu", null, true);
    }

    /**
     * Builds {@code Out of Control} ({@code 101335}): cost 2 pool, max 1/game; burn a Brujah
     * antitribu with capacity 5 or less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outOfControl(String id) {
        String playedFlag = "played_once_" + id;
        BiPredicate<Game, View> smallBrujahAnti = (game, v) -> vampireOfClan("Brujah antitribu").test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() <= 5;
        return CardBuilder.create(id)
                .name("Out of Control")
                .type(MASTER_TYPE)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2),
                                (game, s) -> !game.view().optionalBoolean(playedFlag, false)
                                        && game.views().anyMatch(v -> smallBrujahAnti.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> smallBrujahAnti.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            game.view().set(playedFlag, true);
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .ifPresent(vid -> game.queue().push(
                                            Events.changeMinionRegion(vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Police Department} ({@code 101410}): unique location; lock to give a press,
     * only usable to end combat, to a minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder policeDepartment(String id) {
        return CardBuilder.create(id)
                .name("Police Department")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press_end")
                        .name("Police Department: Press to End Combat")
                        .combat(CombatEffectDefinition.builder(id + ":press_end")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Powerbase: Cape Verde} ({@code 101433}): Giovanni, unique location; lock during
     * any Methuselah's master phase to move 1 blood from a ready Giovanni or Laibon you control to
     * your pool OR from your pool to a ready vampire you control; any Giovanni or Laibon can steal
     * as a +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseCapeVerde(String id) {
        BiPredicate<Game, View> giovanniOrLaibon = (game, v) -> isVampire().test(game, v)
                && (hasClan("Giovanni").test(game, v) || hasSect(Sect.LAIBON).test(game, v));
        return CardBuilder.create(id)
                .name("Powerbase: Cape Verde")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan("Giovanni")
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("Giovanni")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood_to_pool")
                        .name("Powerbase: Cape Verde — Move 1 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER)))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && giovanniOrLaibon.test(game, v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && giovanniOrLaibon.test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payBlood(vamp, 1);
                                    gainPool(game.view().player(av.controllerId()), 1);
                                }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pool_to_blood")
                        .name("Powerbase: Cape Verde — Move 1 Pool to Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), canPayPool(1)))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v) && isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payPool(game, game.view().player(av.controllerId()), 1);
                                    StandardGameActions.gainBloodCapped(vamp, 1);
                                }))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Powerbase: Cape Verde (+1 Stealth)",
                        giovanniOrLaibon, (g, a) -> 1));
    }

    /**
     * Builds {@code Powerbase: Chicago} ({@code 101434}): unique location, cost 1 pool; during
     * your unlock phase, move 1 blood from the bank to this card OR move all blood on this card to
     * your pool; any other Methuselah's vampire can move all blood on this card to their
     * controller's pool as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseChicago(String id) {
        return CardBuilder.create(id)
                .name("Powerbase: Chicago")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Powerbase: Chicago — Add 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect_pool")
                        .name("Powerbase: Chicago — Move All Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (amount > 0) {
                                loc.set(Attributes.LOCKED, true);
                                loc.set(Attributes.BLOOD, 0);
                                gainPool(game.view().player(av.controllerId()), amount);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: Chicago — Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView).map(game::getView).ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    /**
     * Builds {@code Redeem the Lost Soul} ({@code 101577}): choose a vampire in your ash heap;
     * gain floor(capacity / 2) pool and remove that vampire from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redeemTheLostSoul(String id) {
        return CardBuilder.create(id)
                .name("Redeem the Lost Soul")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId())
                                        && isVampire().test(game, v)
                                        && inRegion(Region.ASH_HEAP).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isVampire().test(av.game(), v)
                                                && inRegion(Region.ASH_HEAP).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        int cap = vamp.integerValue(Attributes.CAPACITY, 0).value();
                                        int gain = cap / 2;
                                        vamp.moveTo(Region.REMOVED);
                                        if (gain > 0) {
                                            gainPool(game.view().player(av.controllerId()), gain);
                                        }
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Seattle Committee} ({@code 101704}): unique; during your master phase, lock to
     * make a ready non-titled, non-Anarch vampire you control Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder seattleCommittee(String id) {
        BiPredicate<Game, View> nonTitledNonAnarch = allOf(
                isReady(), isVampire(), not(isTitled()), not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Seattle Committee")
                .type(MASTER_TYPE)
                .makesAnarch()
                .unique()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":make_anarch")
                        .name("Seattle Committee: Make Vampire Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && nonTitledNonAnarch.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && nonTitledNonAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    card.set(Attributes.LOCKED, true);
                                    vamp.set(Attributes.SECT, Sect.ANARCH.name());
                                }))));
    }

    // =========================================================================
    // Part 3: StandardCardsMastersPart3.java (15 cards)
    // =========================================================================

    /**
     * Builds {@code Shakar} ({@code 101748}): cost 1 pool; attach to a Black Hand vampire (max 1):
     * can enter combat with any younger non-Black Hand vampire as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shakar(String id) {
        return CardBuilder.create(id)
                .name("Shakar")
                .type(MASTER_TYPE)
                .poolCost(1)
                .gameAction(attachMasterToControlledMinion(
                        id, 1, null, allOf(isReady(), isVampire(), isBlackHand()), 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Shakar: Enter Combat with Younger Non-Black Hand Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> {
                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actor.id())
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && !isBlackHand().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                        && isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && !isBlackHand().test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value()
                                                < subject.integerValue(Attributes.CAPACITY, 0).value())));
    }

    /**
     * Builds {@code Svadharma} ({@code 101912}): Ravnos; add 2 blood to a ready Ravnos.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder svadharma(String id) {
        return CardBuilder.create(id)
                .name("Svadharma")
                .type(MASTER_TYPE)
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan("Ravnos"))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && vampireOfClan("Ravnos").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(r -> StandardGameActions.gainBloodCapped(r, 2));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Tabriz Assembly} ({@code 101924}): True Brujah, unique, burn option; +1 hand
     * size; during your unlock phase, a True Brujah you control can gain 1 blood; vampires can
     * call a +1 stealth referendum to burn this card (controller gets +1 vote in that referendum).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tabrizAssembly(String id) {
        return CardBuilder.create(id)
                .name("Tabriz Assembly")
                .type(MASTER_TYPE)
                .unique()
                .clan("True Brujah")
                .burnOption()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("True Brujah")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Tabriz Assembly: True Brujah Gains 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan("True Brujah").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan("True Brujah").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(tb -> {
                                    card.set(Attributes.LOCKED, true);
                                    StandardGameActions.gainBloodCapped(tb, 1);
                                }))))
                .referendumDefinition(referendumBurnMasterDef(id + ":burn_ref:ref", 1))
                .providedGameAction(referendumBurnMasterAction(
                        id + ":burn_ref", "Call Referendum to Burn Tabriz Assembly", isVampire()));
    }

    /**
     * Builds {@code Talons of the Dead} ({@code 101933}): Gangrel antitribu, unique, cost 2 pool;
     * attach to a Gangrel antitribu you control: aggravated hand damage, directed actions cost +1
     * blood, controller may use a master phase action to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder talonsOfTheDead(String id) {
        return CardBuilder.create(id)
                .name("Talons of the Dead")
                .type(MASTER_TYPE)
                .unique()
                .clan("Gangrel antitribu")
                .poolCost(2)
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage())
                .costModifier(ctx -> {
                    if (ctx == null || ctx.payingMinion() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasTalons = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(att -> att.isInPlay() && !att.isContested()
                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!hasTalons) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    String cardType = ctx.card().get(Card.TYPE);
                    boolean isDirectedActionCard = cardType != null
                            && cardType.contains("Action")
                            && !cardType.contains("Modifier")
                            && ctx.game().view().currentAction().map(ActionView::isDirected).orElse(false);
                    return isDirectedActionCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(attachMasterToControlledMinion(
                        id, 2, "Gangrel antitribu",
                        allOf(isReady(), vampireOfClan("Gangrel antitribu")), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_master")
                        .name("Talons of the Dead: Burn (Master Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code The Art of Pain} ({@code 100098}): Toreador antitribu, unique, cost 2 pool;
     * attach to a ready Toreador antitribu -> +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theArtOfPain(String id) {
        return CardBuilder.create(id)
                .name("The Art of Pain")
                .type(MASTER_TYPE)
                .unique()
                .clan("Toreador antitribu")
                .poolCost(2)
                .attributeEffect(Attributes.STRENGTH, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador antitribu")))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && vampireOfClan("Toreador antitribu").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(vamp -> StandardGameActions.putPlayedMasterInPlay(game, av, vamp))));
    }

    /**
     * Builds {@code The Eternals of Sirius} ({@code 100667}): cost 4 pool; gain 5 pool if you
     * control a ready Ministry, OR add 5 blood to a Ministry with capacity 9+ in your uncontrolled
     * region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEternalsOfSirius(String id) {
        BiPredicate<Game, View> uncontrolledBigMinistry = (game, v) -> isVampire().test(game, v)
                && hasClan("Ministry").test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() >= 9;
        return CardBuilder.create(id)
                .name("The Eternals of Sirius")
                .type(MASTER_TYPE)
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(4), controlsReadyClan("Ministry")))
                        .evaluate((game, av) -> {
                            gainPool(game.view().player(av.controllerId()), 5);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(4), (game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId())
                                        && uncontrolledBigMinistry.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && uncontrolledBigMinistry.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(v -> v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 5));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code The Louvre, Paris} ({@code 101127}): Toreador, unique location; lock to lock a
     * Toreador (or any minion if controlling the Prince of Paris); minions can steal as a directed
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theLouvreParis(String id) {
        BiPredicate<Game, PlayerView> controlsPrinceOfParis = (game, player) -> game.views()
                .anyMatch(v -> player.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                        && "Paris".equalsIgnoreCase(v.optionalCard().map(c -> c.get(Card.CITY)).orElse("")));
        return CardBuilder.create(id)
                .name("The Louvre, Paris")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan("Toreador")
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("Toreador")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("The Louvre, Paris: Lock Toreador (or Minion with Prince of Paris)")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!unlockedLocationControlledByPlayer().test(game, provider, subject)
                                    || !(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            boolean hasParis = controlsPrinceOfParis.test(game, ctrl);
                            return game.views().anyMatch(v -> isReadyAndUnlocked().test(game, v)
                                    && (hasParis ? isMinion().test(game, v) : vampireOfClan("Toreador").test(game, v)));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    boolean hasParis = controlsPrinceOfParis.test(av.game(), ctrl);
                                    return av.game().views()
                                            .filter(v -> isReadyAndUnlocked().test(av.game(), v)
                                                    && (hasParis
                                                            ? isMinion().test(av.game(), v)
                                                            : vampireOfClan("Toreador").test(av.game(), v)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(target -> {
                                    loc.set(Attributes.LOCKED, true);
                                    target.set(Attributes.LOCKED, true);
                                }))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Louvre, Paris", isMinion(), null));
    }

    /**
     * Builds {@code Tower of London} ({@code 102001}): Giovanni, unique location, cost 2 pool; lock
     * after resolution of a successful action requiring Necromancy {@code [nec]} to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder towerOfLondon(String id) {
        BiPredicate<Game, View> necActionSucceeded = (game, s) -> game.view().currentAction()
                .filter(a -> a.outcome().map(o -> o == ActionOutcome.SUCCESSFUL).orElse(false))
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> c.get(Disciplines.NECROMANCY) != null)
                .orElse(false);
        return CardBuilder.create(id)
                .name("Tower of London")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan("Giovanni")
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Giovanni")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Tower of London: Lock for +1 Pool")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> StandardGameActions.gainActingPlayerPool(action, 1)))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), isActingMinion(), necActionSucceeded))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(loc -> loc.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Unnatural Disaster} ({@code 102080}): cost 2 pool; burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unnaturalDisaster(String id) {
        return CardBuilder.create(id)
                .name("Unnatural Disaster")
                .type(MASTER_TYPE)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2), (game, s) -> game.views()
                                .anyMatch(v -> v.isInPlay() && v.optionalCard().map(Card::isLocation).orElse(false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && v.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Using the Advantage} ({@code 102086}): Nosferatu antitribu, cost 1 pool; during
     * your unlock phase, if you control The Edge, lock to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder usingTheAdvantage(String id) {
        return CardBuilder.create(id)
                .name("Using the Advantage")
                .type(MASTER_TYPE)
                .clan("Nosferatu antitribu")
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Nosferatu antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":edge_pool")
                        .name("Using the Advantage: Gain 1 Pool (With Edge)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            gainPool(game.view().player(av.controllerId()), 1);
                        })));
    }

    /**
     * Builds {@code Vulnerability} ({@code 102134}): cost 1 pool; burn a vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vulnerability(String id) {
        return CardBuilder.create(id)
                .name("Vulnerability")
                .type(MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), (game, s) -> game.views()
                                .anyMatch(v -> isVampire().test(game, v) && isInTorpor().test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && isInTorpor().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .ifPresent(vid -> game.queue().push(
                                            Events.changeMinionRegion(vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Watchtower: Chosen are Called} ({@code 102155}): watchtower, cost 1 pool,
     * burn option, requires ready Seraph; use a master phase action to draw 3 cards (then discard
     * down to hand size); burns if another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder watchtowerChosenAreCalled(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Chosen are Called")
                .type(MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw3")
                        .name("Watchtower: Chosen are Called — Draw 3 Cards")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int draws = Math.min(3, ctrl.library().size());
                            if (draws > 0) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                            }
                        }));
    }

    /**
     * Builds {@code Watchtower: Four Ride Forth} ({@code 102156}): watchtower, cost 1 pool, burn
     * option, requires ready Seraph; during your discard phase, lock to unlock any ready Black Hand
     * vampire; burns if another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder watchtowerFourRideForth(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Four Ride Forth")
                .type(MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_bh")
                        .name("Watchtower: Four Ride Forth — Unlock Black Hand Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && isBlackHand().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && isBlackHand().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(bh -> {
                                    card.set(Attributes.LOCKED, true);
                                    bh.set(Attributes.LOCKED, false);
                                }))));
    }

    /**
     * Builds {@code Respected Representative} ({@code 102388}): Title; add 1 blood to a
     * non-titled, non-Caitiff Camarilla vampire with capacity 4+ you control and attach as
     * Camarilla Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder respectedRepresentative(String id) {
        BiPredicate<Game, View> eligibleTarget = allOf(
                isReady(), isVampire(), not(isTitled()), not(hasClan("Caitiff")),
                hasSect(Sect.CAMARILLA), hasMinCapacity(4));
        return CardBuilder.create(id)
                .name("Respected Representative")
                .type(MASTER_TYPE)
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId()) && eligibleTarget.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && eligibleTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    StandardGameActions.gainBloodCapped(vamp, 1);
                                    StandardGameActions.putPlayedMasterInPlay(game, av, vamp);
                                })));
    }

    /**
     * Builds {@code The Art Hole, New York} ({@code 102369}): unique location, cost 1 pool,
     * requires ready Primogen; after a Primogen you control performs a successful action, lock to
     * unlock that Primogen; titled Camarilla vampires can steal as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theArtHoleNewYork(String id) {
        BiPredicate<Game, View> actionSucceeded = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.SUCCESSFUL)
                .orElse(false);
        return CardBuilder.create(id)
                .name("The Art Hole, New York")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsMinionMatching(allOf(isReady(), vampireWithTitle(Title.PRIMOGEN)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_primogen")
                        .name("The Art Hole, New York: Unlock Primogen")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), isLocked(), isActingMinion(), actionSucceeded))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Art Hole, New York",
                        allOf(isVampire(), isTitled(), hasSect(Sect.CAMARILLA)), null));
    }

    // =========================================================================
    // Shared Private Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder.ProviderPredicate unlockedLocationControlledByPlayer() {
        return (game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static GameActionDefinitionBuilder playWatchtower(int poolCost) {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(canPayPool(poolCost),
                        controlsMinionMatching(allOf(isReady(), isVampire(), isSeraph()))))
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    UUID playedId = av.provider().map(View::id).orElse(null);
                    game.views()
                            .filter(v -> v.isInPlay() && !v.id().equals(playedId)
                                    && v.optionalCard().map(Card::isWatchtower).orElse(false))
                            .toList()
                            .forEach(old -> StandardGameActions.burnPermanentToAshHeap(game, old));
                    StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                });
    }

    private static GameActionDefinitionBuilder attachMasterToControlledMinion(
            String cardId,
            int poolCost,
            String requiredClan,
            BiPredicate<Game, View> targetFilter,
            int maxCopies) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            builder.usable(canPayPool(poolCost));
        }
        if (requiredClan != null) {
            builder.usable(controlsReadyClan(requiredClan));
        }
        builder.usable((game, s) -> s instanceof PlayerView p && game.views()
                .anyMatch(v -> p.id().equals(v.controllerId())
                        && targetFilter.test(game, v)
                        && (maxCopies <= 0 || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies)));
        return builder
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && targetFilter.test(av.game(), v)
                                        && (maxCopies <= 0
                                                || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
    }

    private static CardBuilder uncontrolledBloodLocation(
            String id,
            String name,
            String requiredClan,
            int poolCost,
            String targetClan,
            Sect targetSect,
            boolean influencePhaseOnly) {
        BiPredicate<Game, View> targetPred = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && (targetClan == null || hasClan(targetClan).test(game, v))
                && (targetSect == null || hasSect(targetSect).test(game, v));
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .unique()
                .location();
        if (requiredClan != null) {
            cb.clan(requiredClan);
        }
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder useBuilder = GameActionDefinitionBuilder.create(id + ":add_blood")
                .name(name + ": Add 1 Blood to Uncontrolled")
                .use()
                .assignable(isPlayer());
        if (influencePhaseOnly) {
            useBuilder.usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()));
        } else {
            useBuilder.usable(isPlayer());
        }
        return cb
                .gameAction(StandardGameActions.locationPlay(
                        poolCost, requiredClan != null ? controlsReadyClan(requiredClan) : null))
                .providedGameAction(useBuilder
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && targetPred.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && targetPred.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(v -> {
                                    loc.set(Attributes.LOCKED, true);
                                    v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1);
                                }))));
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            int bloodCost) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            if (bloodCost > 0) {
                                action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, bloodCost));
                            }
                            action.optionalId(Attributes.SOURCE_CARD)
                                    .or(() -> action.optionalId(Attributes.PROVIDER))
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()));
        if (bloodCost > 0) {
            builder.usable(canPayBlood(bloodCost));
        }
        return builder.usable((game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isContested()
                && subject != null);
    }

    private static ReferendumDefinition referendumBurnMasterDef(String refId, int controllerBonusVotes) {
        ReferendumDefinition.Builder b = ReferendumDefinition.builder(refId)
                .resolvePassed((game, ref) -> ref.action()
                        .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        if (controllerBonusVotes > 0) {
            b.onStart((game, ref) -> ref.action()
                    .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                    .filter(game::hasView).map(game::getView)
                    .ifPresent(card -> ref.addPlayerBonusVotes(card.controllerId(), controllerBonusVotes)));
        }
        return b.build();
    }

    private static GameActionDefinitionBuilder referendumBurnMasterAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.POLITICAL)
                        .baseStealth(1)
                        .directed(false)
                        .referendumDefinitionId(actionId + ":ref"))
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static int parseIntOrZero(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
