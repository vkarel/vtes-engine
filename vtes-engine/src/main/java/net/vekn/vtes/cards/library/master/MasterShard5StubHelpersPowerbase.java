package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerRegistrationScope;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionsMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;

/**
 * Full rules-faithful implementations for Shard 5 Master cards (#38–#64:
 * {@code 101430 Power Structure} through {@code 101385 Père Lachaise, France}),
 * covering all 14 Powerbases and neighboring P-range Master cards.
 */
public final class MasterShard5StubHelpersPowerbase {

    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_HECATA = "Hecata";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_VENTRUE = "Ventrue";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String OPTION_BURN = "BURN";
    private static final String OPTION_DECLINE = "DECLINE";
    private static final String PATH_POWER_INNER_VOICE = "Power and the Inner Voice";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";

    private MasterShard5StubHelpersPowerbase() {
    }

    // =========================================================================
    // #38 — 101430 Power Structure
    // =========================================================================

    /**
     * Builds {@code Power Structure} ({@code 101430}): unique Lasombra master; put in play; during
     * the polling step of a political action (not a Blood Hunt referendum per
     * {@code [ANK 20190606-2]}), lock to give each ready Lasombra you control {@code +1} vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerStructure(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Power Structure")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_LASOMBRA)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(Clan.LASOMBRA)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Power Structure: +1 Vote to Each Lasombra")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, subject)) {
                                return false;
                            }
                            PlayerView player = (PlayerView) subject;
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null || ref.isBloodHunt() || !hasReferendumImpulse(ref, player)) {
                                return false;
                            }
                            return game.views().anyMatch(v -> isReadyControlledLasombra(game, v, player.id()));
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, provider, player)) {
                                return;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || !hasReferendumImpulse(ref, player)) {
                                return;
                            }
                            List<View> lasombra = game.views()
                                    .filter(v -> isReadyControlledLasombra(game, v, player.id()))
                                    .toList();
                            if (lasombra.isEmpty()) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            for (View vamp : lasombra) {
                                ref.addMinionBonusVotes(vamp.id(), 1);
                            }
                        })));
    }

    // =========================================================================
    // #39 — 101431 Powerbase: Barranquilla
    // =========================================================================

    /**
     * Builds {@code Powerbase: Barranquilla} ({@code 101431}): unique location, 1 pool; enters play
     * with X blood equal to the capacity of a ready Sabbat vampire you control; during your unlock
     * phase move 1 blood to your pool (once per turn without locking); any vampire controlled by
     * another Methuselah may burn this location as a {@code (D)} action (titled vampires get
     * {@code +1} stealth); burns when it has 0 blood ({@code [LSJ 20050105-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseBarranquilla(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockKey = id + ":unlock_gain";
        BiPredicate<Game, View> readySabbat = allOf(isReady(), vampireOfSect(Sect.SABBAT),
                (g, v) -> !v.isAnyContested());
        return CardBuilder.create(id)
                .name("Powerbase: Barranquilla")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(readySabbat))
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Sabbat vampire you control to set Powerbase: Barranquilla's starting blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && readySabbat.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View chosen = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId()) && readySabbat.test(game, v))
                                    .orElse(null);
                            if (chosen == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            int cap = chosen.integerValue(Attributes.CAPACITY, 0).value();
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (cap <= 0) {
                                    loc.set(Attributes.BLOOD, 0);
                                    GameEventHandler.enqueueCheckGameState(game);
                                } else {
                                    loc.set(Attributes.BLOOD, cap);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockKey)
                        .name("Powerbase: Barranquilla: Move 1 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockKey)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            int rem = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0) {
                                return;
                            }
                            loc.markUsedThisTurn(unlockKey);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            int next = rem - 1;
                            loc.set(Attributes.BLOOD, next);
                            if (next <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Powerbase: Barranquilla")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .burnsLocation()
                                .baseStealth((game, action) -> isTitled().test(game, action.actingMinion()) ? 1 : 0)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #40 — 101432 Powerbase: Berlin
    // =========================================================================

    /**
     * Builds {@code Powerbase: Berlin} ({@code 101432}): unique Ventrue location; master phase
     * action to move 1 blood from the blood bank to this card; any Ventrue you control may move
     * 1 blood from themselves ({@code [LSJ 19970414]}) to this card as a {@code +1} stealth action
     * requiring Ventrue ({@code [LSJ 20080604]}, {@code [LSJ 20100909]}); lock and burn X blood
     * to give a Ventrue attempting to block a political action {@code +X} intercept; any vampire
     * may call a {@code +1} stealth political referendum to steal this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseBerlin(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String stealId = id + ":steal";
        return CardBuilder.create(id)
                .name("Powerbase: Berlin")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_VENTRUE)
                .usesCounters(Attributes.BLOOD)
                .referendumDefinition(ReferendumDefinition.builder(stealId + ":ref")
                        .resolvePassed((game, ref) -> ref.action().ifPresent(action -> findActionSourceSafe(game, action)
                                .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                .ifPresent(loc -> StandardGameActions.transferPermanentControl(
                                        game, loc, action.actingPlayer()))))
                        .build())
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.VENTRUE)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Powerbase: Berlin: Add 1 Blood (Master Phase Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())) {
                                return;
                            }
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Powerbase: Berlin: Move 1 Blood to Powerbase (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":move_blood")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClans(CLAN_VENTRUE)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            View actor = action.actingMinion();
                                            if (actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(actor, 1);
                                                loc.set(Attributes.BLOOD,
                                                        loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                            }
                                        })))
                        .assignable(vampireOfClan(Clan.VENTRUE))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Powerbase: Berlin: Lock & Burn X Blood for +X Intercept")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, subject)
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            return isBerlinInterceptEligible(game, (PlayerView) subject, true);
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to burn from Powerbase: Berlin for intercept")
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> Math.max(1, p.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, player)
                                    || !isBerlinInterceptEligible(game, player, false)) {
                                return;
                            }
                            int avail = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (avail < 1) {
                                return;
                            }
                            int x = Math.min(avail, Math.max(1, av.optionalInteger(Attributes.AMOUNT, 1)));
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            loc.set(Attributes.BLOOD, avail - x);
                            action.set(Attributes.INTERCEPT,
                                    action.optionalInteger(Attributes.INTERCEPT, 0) + x);
                            action.resetBlockAttemptPasses();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(stealId)
                        .name("Powerbase: Berlin: Call Referendum to Steal (+1 Stealth)")
                        .action(ActionDefinition.builder(stealId)
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .referendumDefinitionId(stealId + ":ref"))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #41 — 101433 Powerbase: Cape Verde
    // =========================================================================

    /**
     * Builds {@code Powerbase: Cape Verde} ({@code 101433}): unique Giovanni location; lock during
     * any Methuselah's master phase to move 1 blood from a ready Giovanni or Laibon you control to
     * your pool OR 1 pool to a ready vampire you control; any Giovanni or Laibon can steal this
     * location as a {@code +1} stealth {@code (D)} action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseCapeVerde(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> giovanniOrLaibon = anyOf(
                vampireOfClan(Clan.GIOVANNI), vampireOfSect(Sect.LAIBON));
        return CardBuilder.create(id)
                .name("Powerbase: Cape Verde")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_GIOVANNI)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood_to_pool")
                        .name("Powerbase: Cape Verde: Move 1 Blood to Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                && isReady().test(game, v)
                                && !v.isAnyContested()
                                && giovanniOrLaibon.test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Giovanni or Laibon you control to move 1 blood to your pool")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && giovanniOrLaibon.test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && !v.isAnyContested()
                                            && giovanniOrLaibon.test(game, v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .ifPresent(vamp -> {
                                        loc.set(Attributes.LOCKED, true);
                                        StandardGameActions.payBlood(vamp, 1);
                                        MasterCardHelpers.gainPool(ctrl, 1);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pool_to_blood")
                        .name("Powerbase: Cape Verde: Move 1 Pool to Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                && isReady().test(game, v)
                                && !v.isAnyContested()
                                && isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to receive 1 blood from your pool")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || ctrl.pool() < 1
                                    || !isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && !v.isAnyContested()
                                            && isVampire().test(game, v))
                                    .ifPresent(vamp -> {
                                        loc.set(Attributes.LOCKED, true);
                                        StandardGameActions.payPool(game, ctrl, 1);
                                        StandardGameActions.gainBloodCapped(vamp, 1);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    });
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal",
                        "Steal Powerbase: Cape Verde (+1 Stealth)",
                        giovanniOrLaibon,
                        (g, a) -> 1,
                        new String[]{CLAN_GIOVANNI},
                        new Sect[]{Sect.LAIBON}));
    }

    // =========================================================================
    // #42 — 101434 Powerbase: Chicago
    // =========================================================================

    /**
     * Builds {@code Powerbase: Chicago} ({@code 101434}): unique location, 1 pool; during your
     * unlock phase (once per turn without locking), move 1 blood from the bank to this card OR
     * move all blood on this card to your pool; any other Methuselah's vampire can move all blood
     * on this card to their controller's pool as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseChicago(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockKey = id + ":unlock";
        return CardBuilder.create(id)
                .name("Powerbase: Chicago")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Powerbase: Chicago: Add 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockKey))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())
                                    || loc.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            loc.markUsedThisTurn(unlockKey);
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect_pool")
                        .name("Powerbase: Chicago: Move All Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockKey)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (amount <= 0) {
                                return;
                            }
                            loc.markUsedThisTurn(unlockKey);
                            loc.set(Attributes.BLOOD, 0);
                            MasterCardHelpers.gainPool(ctrl, amount);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: Chicago: Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #43 — 101435 Powerbase: Los Angeles
    // =========================================================================

    /**
     * Builds {@code Powerbase: Los Angeles} ({@code 101435}): unique location; during your discard
     * phase, lock to get {@code +1} discard phase action; if used to discard an Anarch card, unlock
     * any ready Anarch; Anarchs controlled by other Methuselahs can steal this location as a
     * {@code (D)} action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseLosAngeles(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyLockedAnarch = (game, v) -> isReady().test(game, v)
                && !v.isAnyContested()
                && v.optionalBoolean(Attributes.LOCKED, false)
                && hasSect(Sect.ANARCH).test(game, v);
        return CardBuilder.create(id)
                .name("Powerbase: Los Angeles")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_action")
                        .name("Powerbase: Los Angeles: +1 Discard Phase Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanentControlledBy(game, provider, ctrl)) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() + 1);
                            ctrl.set(Attributes.POWERBASE_LA_DISCARD_USES,
                                    ctrl.optionalInteger(Attributes.POWERBASE_LA_DISCARD_USES, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Powerbase: Los Angeles: Unlock Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && ((PlayerView) subject).optionalInteger(
                                        Attributes.POWERBASE_LA_UNLOCK_PENDING, 0) > 0
                                && game.views().anyMatch(v -> readyLockedAnarch.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready locked Anarch to unlock")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyLockedAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, provider, ctrl)) {
                                return;
                            }
                            int pending = ctrl.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING, 0);
                            if (pending <= 0) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> readyLockedAnarch.test(game, v))
                                    .ifPresent(target -> {
                                        ctrl.set(Attributes.POWERBASE_LA_UNLOCK_PENDING, pending - 1);
                                        target.set(Attributes.LOCKED, false);
                                    });
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal",
                        "Steal Powerbase: Los Angeles",
                        vampireOfSect(Sect.ANARCH),
                        null,
                        null,
                        new Sect[]{Sect.ANARCH}));
    }

    // =========================================================================
    // #44 — 101436 Powerbase: Luanda
    // =========================================================================

    /**
     * Builds {@code Powerbase: Luanda} ({@code 101436}): unique Laibon location; lock during your
     * master phase and choose a vampire you control; once this turn that vampire may enter combat
     * with any ready minion as a {@code +1} stealth {@code (D)} action; any vampire can steal this
     * location as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseLuanda(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String enterCombatId = id + ":enter_combat";
        String grantedKey = id + ":granted";
        String usedKey = id + ":rush_used";
        return CardBuilder.create(id)
                .name("Powerbase: Luanda")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .sect(Sect.LAIBON)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyVampireOfSect(Sect.LAIBON)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":grant_rush")
                        .name("Powerbase: Luanda: Grant +1 Stealth Enter Combat Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && subject.id().equals(v.controllerId())
                                && isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to gain a +1 stealth enter-combat action this turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && ctrl.id().equals(v.controllerId())
                                            && isVampire().test(game, v))
                                    .ifPresent(vamp -> {
                                        loc.set(Attributes.LOCKED, true);
                                        loc.set(Attributes.TARGET_MINION, vamp.id());
                                        loc.markUsedThisTurn(grantedKey);
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(enterCombatId)
                        .name("Powerbase: Luanda: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder(enterCombatId)
                                .enterCombat()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && provider.isUsedThisTurn(grantedKey)
                                && !provider.isUsedThisTurn(usedKey)
                                && provider.optionalId(Attributes.TARGET_MINION)
                                        .map(subject.id()::equals).orElse(false)
                                && game.views().anyMatch(t -> isReady().test(game, t)
                                        && !t.isAnyContested()
                                        && isMinion().test(game, t)
                                        && !t.id().equals(subject.id())
                                        && !subject.controllerId().equals(t.controllerId())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    UUID actorId = actor.id();
                                    UUID ctrlId = actor.controllerId();
                                    return av.game().views()
                                            .filter(t -> isReady().test(av.game(), t)
                                                    && !t.isAnyContested()
                                                    && isMinion().test(av.game(), t)
                                                    && !t.id().equals(actorId)
                                                    && !ctrlId.equals(t.controllerId()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":track_rush_use")
                        .name("Powerbase: Luanda: Track Once-Per-Turn Rush")
                        .onActionDeclared()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> context.actionViewId()
                                .flatMap(aid -> findViewSafe(game, aid))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .filter(act -> enterCombatId.equals(act.definition().id()))
                                .ifPresent(act -> trigger.source(game)
                                        .filter(loc -> act.optionalId(Attributes.SOURCE_CARD)
                                                .or(() -> act.optionalId(Attributes.PROVIDER))
                                                .map(loc.id()::equals).orElse(false))
                                        .ifPresent(loc -> loc.markUsedThisTurn(usedKey)))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Powerbase: Luanda", isVampire(), null));
    }

    // =========================================================================
    // #45 — 101437 Powerbase: Madrid
    // =========================================================================

    /**
     * Builds {@code Powerbase: Madrid} ({@code 101437}): unique location, 1 pool; during your
     * unlock phase add 1 counter if it has 3 or fewer counters; lock during polling of a political
     * referendum to give a ready titled Sabbat vampire {@code +1} vote per counter; opponent
     * vampires may burn all counters as a {@code (D)} action (location survives at 0 counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseMadrid(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String addKey = id + ":add_counter";
        BiPredicate<Game, View> titledSabbat = allOf(
                isReady(), isVampire(), hasSect(Sect.SABBAT), isTitled(),
                (g, v) -> !v.isAnyContested());
        return CardBuilder.create(id)
                .name("Powerbase: Madrid")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(addKey)
                        .name("Powerbase: Madrid: Add 1 Counter")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) <= 3
                                && !provider.isUsedThisTurn(addKey))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())
                                    || loc.isUsedThisTurn(addKey)) {
                                return;
                            }
                            int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
                            if (counters > 3) {
                                return;
                            }
                            loc.markUsedThisTurn(addKey);
                            loc.set(Attributes.COUNTERS, counters + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Powerbase: Madrid: Grant Votes to Titled Sabbat Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, subject)
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && !ref.isBloodHunt()
                                    && hasReferendumImpulse(ref, (PlayerView) subject)
                                    && game.views().anyMatch(v -> titledSabbat.test(game, v));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready titled Sabbat vampire to gain votes from Powerbase: Madrid")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> titledSabbat.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, player)) {
                                return;
                            }
                            int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (counters <= 0
                                    || ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || !hasReferendumImpulse(ref, player)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> titledSabbat.test(game, v))
                                    .ifPresent(target -> {
                                        loc.set(Attributes.LOCKED, true);
                                        ref.addMinionBonusVotes(target.id(), counters);
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_counters")
                        .name("Powerbase: Madrid: Burn All Counters")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> loc.set(Attributes.COUNTERS, 0))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #46 — 101438 Powerbase: Mexico City
    // =========================================================================

    /**
     * Builds {@code Powerbase: Mexico City} ({@code 101438}): unique location, 2 pool; enters play
     * with 5 blood; mandatory unlock-phase trigger moves 1 blood to controller's pool; opponent
     * Sabbat vampire may raid all blood as a {@code (D)} action ({@code [LSJ 20080604]}); burns at
     * 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseMexicoCity(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: Mexico City")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                loc.set(Attributes.BLOOD, 5);
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_tick")
                        .name("Powerbase: Mexico City: Move 1 Blood to Pool")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(loc -> isActivePermanent(game, loc))
                                .ifPresent(loc -> {
                                    int rem = loc.optionalInteger(Attributes.BLOOD, 0);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, loc);
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(loc.controllerId());
                                    if (!ctrl.isOusted()) {
                                        MasterCardHelpers.gainPool(ctrl, 1);
                                    }
                                    int next = rem - 1;
                                    loc.set(Attributes.BLOOD, next);
                                    if (next <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, loc);
                                    }
                                    GameEventHandler.enqueueCheckGameState(game);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: Mexico City: Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredSects(Sect.SABBAT)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                                            }
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #47 — 101439 Powerbase: Montreal
    // =========================================================================

    /**
     * Builds {@code Powerbase: Montreal} ({@code 101439}): unique location; during your influence
     * phase (once per turn without locking), add 1 blood uncapped to a vampire in your uncontrolled
     * region; vampires controlled by other Methuselahs can steal this location as a {@code (D)}
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseMontreal(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String useKey = id + ":use";
        return CardBuilder.create(id)
                .name("Powerbase: Montreal")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(useKey)
                        .name("Powerbase: Montreal: Add 1 Blood to Uncontrolled Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(useKey)
                                && existsViewMatching(allOf(
                                        isVampire(),
                                        inRegion(Region.UNCONTROLLED),
                                        (g, v) -> subject.id().equals(v.controllerId())))
                                .test(game, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in your uncontrolled region to gain 1 blood")
                                .entityTypes(EntityType.CARD, EntityType.UNCONTROLLED, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && inRegion(Region.UNCONTROLLED).test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(useKey)) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && inRegion(Region.UNCONTROLLED).test(game, v)
                                            && isVampire().test(game, v))
                                    .ifPresent(target -> {
                                        loc.markUsedThisTurn(useKey);
                                        target.set(Attributes.BLOOD,
                                                target.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    });
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Powerbase: Montreal", isVampire(), null));
    }

    // =========================================================================
    // #48 — 102301 Powerbase: Munich
    // =========================================================================

    /**
     * Builds {@code Powerbase: Munich} ({@code 102301}): unique Hecata location; play requires a
     * ready Hecata vampire; delegates provided master-phase blood transfers and Independent
     * {@code (D)} burn action to {@link StandardGameActions}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseMunich(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: Munich")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_HECATA)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.HECATA)))
                .providedGameAction(StandardGameActions.powerbaseMunichToPool())
                .providedGameAction(StandardGameActions.powerbaseMunichToVampire())
                .providedGameAction(StandardGameActions.powerbaseMunichBurn());
    }

    // =========================================================================
    // #49 — 101440 Powerbase: New York
    // =========================================================================

    /**
     * Builds {@code Powerbase: New York} ({@code 101440}): unique location, 1 pool; as a master
     * phase action burn 1 pool to move 3 blood from the bank to this card OR move 1 blood to your
     * pool; opponent Sabbat vampire may raid all blood as a {@code (D)} action
     * ({@code [RTR 19980928]}, {@code [LSJ 20080604]}); burns when the last blood counter is
     * removed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseNewYork(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: New York")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":deposit")
                        .name("Powerbase: New York: Burn 1 Pool to Add 3 Blood (Master Phase Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(1))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || ctrl.pool() < 1
                                    || !isActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 3);
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":withdraw")
                        .name("Powerbase: New York: Move 1 Blood to Pool (Master Phase Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            int rem = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0) {
                                return;
                            }
                            MasterCardHelpers.gainPool(ctrl, 1);
                            int next = rem - 1;
                            loc.set(Attributes.BLOOD, next);
                            if (next <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: New York: Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredSects(Sect.SABBAT)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                                            }
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #50 — 101441 Powerbase: Rome
    // =========================================================================

    /**
     * Builds {@code Powerbase: Rome} ({@code 101441}): unique location; master phase action to add
     * 1 counter; any Giovanni you control may move up to 2 blood to this card as a {@code +1}
     * stealth action ({@code [LSJ 20080604]}, {@code [LSJ 20100909]}); lock and burn X counters
     * during polling of a political action for {@code +X} votes; any minion can burn all counters
     * as a {@code (D)} action (location survives at 0 counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseRome(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: Rome")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Powerbase: Rome: Add 1 Counter (Master Phase Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())) {
                                return;
                            }
                            loc.set(Attributes.COUNTERS, loc.optionalInteger(Attributes.COUNTERS, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Powerbase: Rome: Move Up to 2 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":move_blood")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClans(CLAN_GIOVANNI)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            View actor = action.actingMinion();
                                            int avail = actor.optionalInteger(Attributes.BLOOD, 0);
                                            int requested = Math.max(1,
                                                    Math.min(2, action.optionalInteger(Attributes.AMOUNT, 1)));
                                            int moved = Math.min(avail, requested);
                                            if (moved > 0) {
                                                StandardGameActions.payBlood(actor, moved);
                                                loc.set(Attributes.COUNTERS,
                                                        loc.optionalInteger(Attributes.COUNTERS, 0) + moved);
                                            }
                                        })))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to move to Powerbase: Rome")
                                .min(1)
                                .max(av -> av.subject()
                                        .map(v -> Math.max(1, Math.min(2, v.optionalInteger(Attributes.BLOOD, 0))))
                                        .orElse(1))
                                .unit("blood")
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Powerbase: Rome: Lock & Burn X Counters for +X Votes")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, subject)
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) < 1) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && !ref.isBloodHunt()
                                    && hasReferendumImpulse(ref, (PlayerView) subject);
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many counters to burn from Powerbase: Rome for votes")
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> Math.max(1, p.optionalInteger(Attributes.COUNTERS, 0)))
                                        .orElse(1))
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, player)) {
                                return;
                            }
                            int avail = loc.optionalInteger(Attributes.COUNTERS, 0);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (avail < 1
                                    || ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || !hasReferendumImpulse(ref, player)) {
                                return;
                            }
                            int x = Math.min(avail, Math.max(1, av.optionalInteger(Attributes.AMOUNT, 1)));
                            loc.set(Attributes.LOCKED, true);
                            loc.set(Attributes.COUNTERS, avail - x);
                            ref.addPlayerBonusVotes(player.id(), x);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_counters")
                        .name("Powerbase: Rome: Burn All Counters")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> loc.set(Attributes.COUNTERS, 0))))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #51 — 101442 Powerbase: Savannah
    // =========================================================================

    /**
     * Builds {@code Powerbase: Savannah} ({@code 101442}): unique location, Elysium; lock another
     * unique location you control before range to end combat involving an acting vampire you
     * control via {@link CombatView#endCombatViaEndOfRound()} ({@code [RTR 20001020]},
     * {@code [ANK 20230814]}); any vampire may steal this location as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseSavannah(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: Savannah")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Powerbase: Savannah: Lock Other Unique Location to End Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveCombat(),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> {
                            if (!isActivePermanentControlledBy(game, provider, subject)) {
                                return false;
                            }
                            PlayerView player = (PlayerView) subject;
                            return isSavannahCombatEligible(game, player)
                                    && !otherUnlockedUniqueLocations(game, player.id(), provider.id()).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose another unlocked unique location you control to lock and end combat")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> otherUnlockedUniqueLocations(
                                        av.game(),
                                        av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isActivePermanentControlledBy(game, provider, player)
                                    || !isSavannahCombatEligible(game, player)) {
                                return;
                            }
                            UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            View otherLoc = otherUnlockedUniqueLocations(game, player.id(), provider.id())
                                    .stream()
                                    .filter(v -> v.id().equals(chosenId))
                                    .findFirst()
                                    .orElse(null);
                            if (otherLoc == null) {
                                return;
                            }
                            otherLoc.set(Attributes.LOCKED, true);
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            game.reconcile();
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Powerbase: Savannah", isVampire(), null));
    }

    // =========================================================================
    // #52 — 101443 Powerbase: Tshwane
    // =========================================================================

    /**
     * Builds {@code Powerbase: Tshwane} ({@code 101443}): unique Laibon location; lock to reduce
     * the pool cost of a card you play by 1 ({@code [ANK 20221102]}, {@code [ANK 20230620]},
     * {@code [ANK 20230824]}, unlocked if canceled per {@code [LSJ 20090705]}); any Laibon may
     * steal this location as a {@code (D)} action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseTshwane(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Powerbase: Tshwane")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .sect(Sect.LAIBON)
                .alternateCostSource(new CostModifier.AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                        return 0;
                    }

                    @Override
                    public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                        if (context == null
                                || context.game() == null
                                || context.payingPlayer() == null
                                || context.card() == null
                                || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                            return 0;
                        }
                        return hasActiveUnlockedLocation(context.game(), context.payingPlayer().id(), id) ? 1 : 0;
                    }
                })
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyVampireOfSect(Sect.LAIBON)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_pool")
                        .name("Powerbase: Tshwane: Reduce Pool Cost by 1")
                        .use()
                        .allowOutOfTurn()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanentControlledBy(game, provider, subject)) {
                                return false;
                            }
                            return CardCostCalculator.findActivePayCostView(game)
                                    .filter(pay -> subject.id().equals(
                                            pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                    .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                                    .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                    .flatMap(cid -> findViewSafe(game, cid))
                                    .filter(src -> !src.isInPlay())
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, provider, player)) {
                                return;
                            }
                            var payOpt = CardCostCalculator.findActivePayCostView(game)
                                    .filter(pay -> player.id().equals(
                                            pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                    .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0);
                            if (payOpt.isEmpty()) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            payOpt.get().optionalId(Attributes.COST_TARGET_GAME_ACTION)
                                    .flatMap(gid -> findViewSafe(game, gid))
                                    .ifPresent(targetGa -> targetGa.set(Attributes.TSHWANE_LOCKED_ID, provider.id()));
                            CardCostCalculator.reduceRemainingCost(game, 0, 1);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal",
                        "Steal Powerbase: Tshwane",
                        vampireOfSect(Sect.LAIBON),
                        null,
                        null,
                        new Sect[]{Sect.LAIBON}));
    }

    // =========================================================================
    // #53 — 101444 Powerbase: Washington, D.C.
    // =========================================================================

    /**
     * Builds {@code Powerbase: Washington, D.C.} ({@code 101444}): unique location, 1 pool; during
     * your unlock phase (once per turn without locking), move up to 3 pool to this card and add
     * matching blood from the bank OR move 2 blood to your pool; an opponent's vampire may move all
     * blood to their controller's pool as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseWashingtonDc(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockKey = id + ":unlock";
        return CardBuilder.create(id)
                .name("Powerbase: Washington, D.C.")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":deposit")
                        .name("Powerbase: Washington, D.C.: Deposit Up to 3 Pool (+ Matching Blood)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockKey))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much pool to move to Powerbase: Washington, D.C.")
                                .min(1)
                                .max(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    return Math.max(1, Math.min(3, p.pool()));
                                })
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || ctrl.pool() < 1
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            int moved = Math.min(3, Math.min(ctrl.pool(),
                                    Math.max(1, av.optionalInteger(Attributes.AMOUNT, 1))));
                            loc.markUsedThisTurn(unlockKey);
                            StandardGameActions.payPool(game, ctrl, moved);
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + (moved * 2));
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":withdraw")
                        .name("Powerbase: Washington, D.C.: Move 2 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockKey)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            int avail = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (avail <= 0) {
                                return;
                            }
                            int moved = Math.min(2, avail);
                            loc.markUsedThisTurn(unlockKey);
                            loc.set(Attributes.BLOOD, avail - moved);
                            MasterCardHelpers.gainPool(ctrl, moved);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: Washington, D.C.: Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // #54 — 101445 Powerbase: Zürich
    // =========================================================================

    /**
     * Builds {@code Powerbase: Zürich} ({@code 101445}): unique location; while you have the Edge,
     * any vampire you control may add 2 blood to a younger uncontrolled vampire as a {@code +1}
     * stealth action (if blocked, burns the Edge immediately before {@code ACTION_BLOCKED}); any
     * Methuselah may burn the Edge during their master phase to steal this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseZurich(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String addBloodId = id + ":add_blood";
        return CardBuilder.create(id)
                .name("Powerbase: Z\u00fcrich")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(addBloodId)
                        .name("Powerbase: Z\u00fcrich: Add 2 Blood to Younger Uncontrolled Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(addBloodId)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findViewSafe(game, tid))
                                            .filter(t -> inRegion(Region.UNCONTROLLED).test(game, t)
                                                    && action.actingPlayerId().equals(t.controllerId())
                                                    && isVampire().test(game, t)
                                                    && t.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                            .ifPresent(target -> target.set(
                                                    Attributes.BLOOD,
                                                    target.optionalInteger(Attributes.BLOOD, 0) + 2));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (!isActivePermanent(game, provider)
                                    || subject == null
                                    || !provider.controllerId().equals(subject.controllerId())) {
                                return false;
                            }
                            UUID ctrlId = subject.controllerId();
                            if (!game.view().edgeHolderId().map(ctrlId::equals).orElse(false)) {
                                return false;
                            }
                            int actorCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                            return game.views().anyMatch(v -> inRegion(Region.UNCONTROLLED).test(game, v)
                                    && ctrlId.equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger vampire in your uncontrolled region to gain 2 blood")
                                .entityTypes(EntityType.CARD, EntityType.UNCONTROLLED, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    UUID ctrlId = actor.controllerId();
                                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(v -> inRegion(Region.UNCONTROLLED).test(av.game(), v)
                                                    && ctrlId.equals(v.controllerId())
                                                    && isVampire().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":mark_zurich_action")
                        .name("Powerbase: Z\u00fcrich: Flag Action for Pre-Reaction Edge Burn")
                        .onActionDeclared()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> context.actionViewId()
                                .flatMap(aid -> findViewSafe(game, aid))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .filter(act -> addBloodId.equals(act.definition().id()))
                                .ifPresent(act -> act.set(Attributes.POWERBASE_ZURICH_ACTION, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Powerbase: Z\u00fcrich: Burn the Edge to Steal")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                controlsEdge()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !provider.controllerId().equals(player.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isActivePermanent(game, loc)
                                    || loc.controllerId().equals(player.id())
                                    || !game.view().edgeHolderId().map(player.id()::equals).orElse(false)) {
                                return;
                            }
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            StandardGameActions.transferPermanentControl(game, loc, player);
                        })));
    }

    // =========================================================================
    // #55 — 101480 Presence
    // =========================================================================

    /**
     * Builds {@code Presence} ({@code 101480}): Discipline master granting {@code +1} level of
     * Presence and {@code +1} capacity to a vampire without superior Presence.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder presence(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Presence")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("pre")
                .gameAction(MasterCardHelpers.disciplineMaster("pre", null));
    }

    // =========================================================================
    // #56 — 101487 Priority Contract
    // =========================================================================

    /**
     * Builds {@code Priority Contract} ({@code 101487}): unique trifle Banu Haqim contract; choose
     * a ready Banu Haqim you control and attach to a ready minion controlled by your prey; the
     * chosen Banu Haqim can enter combat with the attached minion as a {@code +1} stealth
     * {@code (D)} action requiring Banu Haqim ({@code [LSJ 20080604]}); when the attached minion is
     * about to leave the ready region ({@code [ANK 20180129-2]}), you may optionally burn this
     * card to gain 3 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder priorityContract(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String enterCombatId = id + ":enter_combat";
        String gainPoolPromptId = id + ":gain_pool";
        return CardBuilder.create(id)
                .name("Priority Contract")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype("Contract")
                .unique()
                .trifle()
                .clan(CLAN_BANU_HAQIM)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.BANU_HAQIM),
                                (game, subject) -> subject instanceof PlayerView player
                                        && !preyReadyContractableMinions(game, player).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready Banu Haqim you control for Priority Contract")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && vampireOfClan(Clan.BANU_HAQIM).test(av.game(), v)
                                                && av.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by your prey to receive Priority Contract")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyReadyContractableMinions(
                                        av.game(), av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View hunter = av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(hid -> findViewSafe(game, hid))
                                    .filter(v -> isReady().test(game, v)
                                            && !v.isAnyContested()
                                            && vampireOfClan(Clan.BANU_HAQIM).test(game, v)
                                            && ctrl.id().equals(v.controllerId()))
                                    .orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            boolean validTarget = targetId != null
                                    && preyReadyContractableMinions(game, ctrl).contains(targetId);
                            if (hunter == null || !validTarget) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View target = game.getView(targetId);
                            card.set(Attributes.PRIORITY_CONTRACT_HUNTER, hunter.id());
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.checkContest(card);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(enterCombatId)
                        .name("Priority Contract: Enter Combat")
                        .action(ActionDefinition.builder(enterCombatId)
                                .enterCombat()
                                .baseStealth(1)
                                .directed(true)
                                .requiredClans(CLAN_BANU_HAQIM)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(c -> isActivePermanent(game, c))
                                        .flatMap(View::attachedToId)
                                        .filter(game::hasView)
                                        .ifPresent(hostId -> CombatView.createFromAction(
                                                game, action, hostId, false)))
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())
                                && provider.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER)
                                        .map(subject.id()::equals).orElse(false)
                                && provider.attachedTo()
                                        .filter(host -> isReady().test(game, host) && !host.isAnyContested())
                                        .isPresent()))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_ready")
                        .name("Priority Contract: Optional Burn for 3 Pool When Target Leaves Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(contract -> isActivePermanent(game, contract))
                                .ifPresent(contract -> {
                                    PlayerView ctrl = game.view().player(contract.controllerId());
                                    if (ctrl == null || ctrl.isOusted()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, gainPoolPromptId, ctrl.id(), contract.id(), null);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(gainPoolPromptId)
                        .name("Priority Contract: Burn for 3 Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn Priority Contract to gain 3 pool")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_BURN, "Burn Priority Contract (+3 pool)"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_DECLINE, "Do not burn Priority Contract")))
                                .build())
                        .evaluate((game, av) -> {
                            View contract = av.subject().orElse(null);
                            if (!OPTION_BURN.equals(av.optionalString(Attributes.OPTION).orElse(OPTION_DECLINE))) {
                                if (contract != null && contract.isInPlay()
                                        && contract.attachedTo().map(h -> !h.isInPlay()).orElse(false)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, contract);
                                }
                                return;
                            }
                            if (contract == null || !isActivePermanent(game, contract)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(contract.controllerId());
                            if (ctrl == null || ctrl.isOusted() || !ctrl.id().equals(av.controllerId())) {
                                return;
                            }
                            armBlackThroneForContract(game, contract);
                            contract.attachedTo().ifPresent(host -> host.detachView(contract));
                            contract.revokeProvidedGameActions();
                            contract.set(Attributes.PRIORITY_CONTRACT_HUNTER, (String) null);
                            contract.set(Attributes.LOCKED, false);
                            contract.moveTo(Region.ASH_HEAP);
                            MasterCardHelpers.gainPool(ctrl, 3);
                            ctrl.reconcile();
                            contract.optionalId(Attributes.OWNER)
                                    .filter(ownerId -> !ownerId.equals(ctrl.id()))
                                    .map(game.view()::player)
                                    .ifPresent(PlayerView::reconcile);
                        }));
    }

    // =========================================================================
    // #57 — 102334 Privileged Position
    // =========================================================================

    /**
     * Builds {@code Privileged Position} ({@code 102334}): unique master requiring 2 or more ready
     * vampires who follow the Path of Power and the Inner Voice; put in play; after a referendum
     * called by a vampire you control passes, lock to burn 1 pool from your prey (follow-up handled
     * by {@code StandardCardFollowUpActions}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder privilegedPosition(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Privileged Position")
                .type(MasterCardHelpers.MASTER_TYPE)
                .path(PATH_POWER_INNER_VOICE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(
                        0,
                        controlsMinionsMatching(2, allOf(
                                isReady(),
                                isVampire(),
                                hasPath(PATH_POWER_INNER_VOICE),
                                (g, v) -> !v.isAnyContested()))));
    }

    // =========================================================================
    // #58 — 101497 Prophecies of Gehenna
    // =========================================================================

    /**
     * Builds {@code Prophecies of Gehenna} ({@code 101497}): unique master; during your master
     * phase, lock to look at your prey's hand and give your prey control of this card; any
     * Methuselah may burn this card during their unlock phase by revealing their hand to all
     * players.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder propheciesOfGehenna(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Prophecies of Gehenna")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_and_give")
                        .name("Prophecies of Gehenna: Look at Prey's Hand & Give Control")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && subject instanceof PlayerView player
                                && player.prey() != null
                                && !player.prey().isOusted())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, card, player)) {
                                return;
                            }
                            PlayerView prey = player.prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            String summary = summarizeHand(prey);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Looked at prey's hand: " + summary);
                            StandardGameActions.transferPermanentControl(game, card, prey);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reveal_and_burn")
                        .name("Prophecies of Gehenna: Reveal Hand to Burn")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject instanceof PlayerView)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isActivePermanent(game, card)) {
                                return;
                            }
                            String summary = summarizeHand(player);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Revealed hand to all players: " + summary);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    // =========================================================================
    // #59 — 101498 Protean
    // =========================================================================

    /**
     * Builds {@code Protean} ({@code 101498}): Discipline master granting {@code +1} level of
     * Protean and {@code +1} capacity to a vampire without superior Protean.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protean(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Protean")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("pro")
                .gameAction(MasterCardHelpers.disciplineMaster("pro", null));
    }

    // =========================================================================
    // #60 — 101500 Protected Resources
    // =========================================================================

    /**
     * Builds {@code Protected Resources} ({@code 101500}): cost 2 pool; put in play; passively
     * caps maximum pool burned to a bleed at 2 ({@code [LSJ 20030211]}, {@code [TOM 19960413]});
     * burns after a minion you control resolves a successful bleed for 1 or more pool
     * ({@code [LSJ 20030701-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protectedResources(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Protected Resources")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(2, null))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_after_bleed")
                        .name("Protected Resources: Burn After Successful Bleed")
                        .onActionResolved()
                        .matchSubject(false)
                        .registrationScope(TriggerRegistrationScope.UNCONTESTED_IN_PLAY)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            if (context.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            ActionView action = context.actionViewId()
                                    .flatMap(aid -> findViewSafe(game, aid))
                                    .filter(ActionView.class::isInstance)
                                    .map(ActionView.class::cast)
                                    .orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) < 1) {
                                return;
                            }
                            trigger.source(game)
                                    .filter(src -> isActivePermanent(game, src)
                                            && src.controllerId().equals(action.actingPlayerId()))
                                    .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                        }));
    }

    // =========================================================================
    // #61 — 101502 Protracted Investment
    // =========================================================================

    /**
     * Builds {@code Protracted Investment} ({@code 101502}): Investment master, cost 2 pool, enters
     * play with 5 blood, master phase action withdraws 1 blood to pool, burns at 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protractedInvestment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.investmentMaster(id, "Protracted Investment", 2, null, (g, av) -> 5);
    }

    // =========================================================================
    // #62 — 101504 Proxy Kissed
    // =========================================================================

    /**
     * Builds {@code Proxy Kissed} ({@code 101504}): out-of-turn Giovanni master playable during
     * your own influence phase immediately after moving a Giovanni from uncontrolled to ready
     * ({@code [PIB 20150524]}); attaches to that Giovanni (stacking per {@code [LSJ 20050720-1]}),
     * adding 1 blood, {@code +1} Potence, {@code +1} Fortitude, and {@code +1} capacity, and
     * counting against your next turn's master phase actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder proxyKissed(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Proxy Kissed")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .clan(CLAN_GIOVANNI)
                .attributeEffect(StandardGameActions.disciplineLevelEffect(Disciplines.POTENCE, "Proxy Kissed"))
                .attributeEffect(StandardGameActions.disciplineLevelEffect(Disciplines.FORTITUDE, "Proxy Kissed"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, 1, "+1 capacity from Proxy Kissed"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                (game, subject) -> subject instanceof PlayerView player
                                        && findLastInfluencedGiovanni(game, player.id()).isPresent()))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View vamp = findLastInfluencedGiovanni(game, ctrl.id()).orElse(null);
                            if (vamp == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, vamp);
                            vamp.reconcile();
                            StandardGameActions.gainBloodCapped(vamp, 1);
                            game.view().set(Attributes.LAST_INFLUENCE_READY_VAMP, (UUID) null);
                            ctrl.set(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY,
                                    ctrl.optionalInteger(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY, 0) + 1);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #63 — 101520 Purchase Pact
    // =========================================================================

    /**
     * Builds {@code Purchase Pact} ({@code 101520}): unique master requiring a ready archbishop,
     * priscus, cardinal, or regent; lock before range to end combat between a Sabbat vampire you
     * control and another Sabbat vampire via {@link CombatView#endCombatViaEndOfRound()}; any
     * titled Sabbat vampire may call a {@code +1} stealth political referendum to burn this card
     * ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder purchasePact(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnId = id + ":burn";
        return CardBuilder.create(id)
                .name("Purchase Pact")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnId + ":ref", 0))
                .gameAction(MasterCardHelpers.putInPlayMasterAction(
                        0,
                        controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                (g, v) -> !v.isAnyContested()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Purchase Pact: Lock to End Sabbat Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveCombat(),
                                noActiveGameAction(),
                                notInInterruptWindow()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && isPurchasePactCombatEligible(game, (PlayerView) subject))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isUnlockedActivePermanentControlledBy(game, card, player)
                                    || !isPurchasePactCombatEligible(game, player)) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(burnId)
                        .name("Purchase Pact: Call Referendum to Burn (+1 Stealth)")
                        .action(ActionDefinition.builder(burnId)
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .requiresTitled(true)
                                .requiredSects(Sect.SABBAT)
                                .referendumDefinitionId(burnId + ":ref"))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()));
    }

    // =========================================================================
    // #64 — 101385 Père Lachaise, France
    // =========================================================================

    /**
     * Builds {@code Père Lachaise, France} ({@code 101385}): unique location, 3 pool; when played,
     * optionally move a vampire from your ash heap onto this card face down
     * ({@code [LSJ 20040812]}); master phase action adds 1 blood to the stored vampire; when its
     * blood reaches its capacity, moves it to ready at end of master phase and burns this card;
     * any minion may burn this card and return the stored vampire to its ash heap as a {@code (D)}
     * action ({@code [LSJ 20021128]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pereLachaiseFrance(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("P\u00e8re Lachaise, France")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(3))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire from your ash heap to place face down on P\u00e8re Lachaise, France")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> ashHeapVampireIds(
                                        av.game(), av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(vid -> findViewSafe(game, vid))
                                    .filter(v -> ashHeapVampireIds(game, ctrl).contains(v.id()))
                                    .ifPresent(vamp -> {
                                        vamp.moveTo(Region.REMOVED);
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.set(Attributes.LOCKED, false);
                                        vamp.set(Attributes.CONTROLLER, ctrl.id());
                                        loc.set(Attributes.PERE_LACHAISE_STORED, vamp.id());
                                        ctrl.reconcile();
                                    }));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("P\u00e8re Lachaise, France: Add 1 Blood to Stored Vampire (Master Phase Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && storedPereLachaiseVampire(game, provider)
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0)
                                                < v.integerValue(Attributes.CAPACITY, 0).value())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())) {
                                return;
                            }
                            storedPereLachaiseVampire(game, loc)
                                    .filter(v -> v.optionalInteger(Attributes.BLOOD, 0)
                                            < v.integerValue(Attributes.CAPACITY, 0).value())
                                    .ifPresent(vamp -> vamp.set(
                                            Attributes.BLOOD,
                                            vamp.optionalInteger(Attributes.BLOOD, 0) + 1));
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":end_master_ready")
                        .name("P\u00e8re Lachaise, France: Move Stored Vampire to Ready at End of Master Phase")
                        .onPhaseEnd(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(loc -> isActivePermanent(game, loc))
                                .ifPresent(loc -> storedPereLachaiseVampire(game, loc).ifPresent(vamp -> {
                                    int cap = vamp.integerValue(Attributes.CAPACITY, 0).value();
                                    int blood = vamp.optionalInteger(Attributes.BLOOD, 0);
                                    if (cap <= 0 || blood < cap) {
                                        return;
                                    }
                                    UUID ctrlId = loc.controllerId();
                                    loc.set(Attributes.PERE_LACHAISE_STORED, (UUID) null);
                                    vamp.set(Attributes.CONTROLLER, ctrlId);
                                    vamp.set(Attributes.LOCKED, false);
                                    vamp.moveTo(Region.READY);
                                    game.checkContest(vamp);
                                    vamp.syncProvidedGameActions();
                                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                                    game.reconcile();
                                }))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_burn_stored")
                        .name("P\u00e8re Lachaise, France: Move Stored Vampire to Ash Heap on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(loc -> burnStoredPereLachaiseVampire(game, loc))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn P\u00e8re Lachaise, France")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> findActionSourceSafe(game, action)
                                        .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                        .ifPresent(loc -> {
                                            burnStoredPereLachaiseVampire(game, loc);
                                            StandardGameActions.burnPermanentToAshHeap(game, loc);
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    // =========================================================================
    // Private Shared Helpers
    // =========================================================================

    private static List<UUID> ashHeapVampireIds(Game game, PlayerView player) {
        if (player == null) {
            return List.of();
        }
        return player.ashHeap().stream()
                .filter(c -> isVampire().test(game, c))
                .map(View::id)
                .toList();
    }

    private static void burnStoredPereLachaiseVampire(Game game, View loc) {
        storedPereLachaiseVampire(game, loc).ifPresent(vamp -> {
            loc.set(Attributes.PERE_LACHAISE_STORED, (UUID) null);
            vamp.set(Attributes.BLOOD, 0);
            vamp.set(Attributes.LOCKED, false);
            vamp.optionalId(Attributes.OWNER)
                    .ifPresent(ownerId -> vamp.set(Attributes.CONTROLLER, ownerId));
            vamp.moveTo(Region.ASH_HEAP);
            vamp.optionalId(Attributes.OWNER)
                    .filter(game::hasView)
                    .map(game.view()::player)
                    .ifPresent(PlayerView::reconcile);
        });
    }

    private static Optional<View> findActionSourceSafe(Game game, ActionView action) {
        return action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .flatMap(cid -> findViewSafe(game, cid));
    }

    private static Optional<View> findLastInfluencedGiovanni(Game game, UUID playerId) {
        return game.view().optionalId(Attributes.LAST_INFLUENCE_READY_VAMP)
                .flatMap(vid -> findViewSafe(game, vid))
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && playerId.equals(v.controllerId())
                        && vampireOfClan(Clan.GIOVANNI).test(game, v));
    }

    private static Optional<View> findViewSafe(Game game, UUID id) {
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    private static boolean hasActiveUnlockedLocation(Game game, UUID playerId, String cardId) {
        return game.views().anyMatch(v -> isActivePermanent(game, v)
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && playerId.equals(v.controllerId())
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean hasCombatImpulse(CombatView combat, PlayerView player) {
        return combat != null
                && player != null
                && combat.impulsePlayerId().map(player.id()::equals).orElse(true);
    }

    private static boolean hasReferendumImpulse(ReferendumView ref, PlayerView player) {
        return ref != null
                && player != null
                && ref.impulsePlayerId().map(player.id()::equals).orElse(true);
    }

    private static boolean isActivePermanent(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, v);
    }

    private static boolean isActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActivePermanent(game, provider)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static boolean isBerlinInterceptEligible(
            Game game, PlayerView player, boolean checkUsableImpulse) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.POLITICAL
                || action.state() != ActionState.BLOCK_ATTEMPT
                || !action.impulsePlayerId().map(player.id()::equals).orElse(true)
                || action.stealth() <= action.intercept()) {
            return false;
        }
        View blocker = action.blockingMinion().orElse(null);
        return blocker != null
                && vampireOfClan(Clan.VENTRUE).test(game, blocker)
                && (!checkUsableImpulse || canGainIntercept().test(game, blocker));
    }

    private static boolean isPurchasePactCombatEligible(Game game, PlayerView player) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.BEFORE_RANGE
                || !hasCombatImpulse(combat, player)) {
            return false;
        }
        View acting = combat.actingMinion();
        View defending = combat.defendingMinion();
        if (acting == null || defending == null) {
            return false;
        }
        return vampireOfSect(Sect.SABBAT).test(game, acting)
                && vampireOfSect(Sect.SABBAT).test(game, defending)
                && (player.id().equals(acting.controllerId()) || player.id().equals(defending.controllerId()));
    }

    private static boolean isReadyControlledLasombra(Game game, View v, UUID controllerId) {
        return isReady().test(game, v)
                && !v.isAnyContested()
                && controllerId.equals(v.controllerId())
                && vampireOfClan(Clan.LASOMBRA).test(game, v);
    }

    private static boolean isSavannahCombatEligible(Game game, PlayerView player) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.BEFORE_RANGE
                || !hasCombatImpulse(combat, player)) {
            return false;
        }
        View acting = combat.actingMinion();
        return acting != null
                && isVampire().test(game, acting)
                && player.id().equals(acting.controllerId());
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActivePermanentControlledBy(game, provider, subject)
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    private static BiPredicate<Game, View> notInInterruptWindow() {
        return notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST);
    }

    private static List<View> otherUnlockedUniqueLocations(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> isActivePermanent(game, v)
                        && controllerId.equals(v.controllerId())
                        && !Objects.equals(v.id(), excludeId)
                        && isLocationPermanent().test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && v.optionalCard().map(Card::isUnique).orElse(false))
                .toList();
    }

    private static List<UUID> preyReadyContractableMinions(Game game, PlayerView player) {
        if (player == null) {
            return List.of();
        }
        PlayerView prey = player.prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && v.integerValue(Attributes.CONTRACTS_FORBIDDEN, 0).value() <= 0
                        && prey.id().equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static Optional<View> storedPereLachaiseVampire(Game game, View loc) {
        return loc.optionalId(Attributes.PERE_LACHAISE_STORED)
                .flatMap(vid -> findViewSafe(game, vid))
                .filter(v -> inRegion(Region.REMOVED).test(game, v) && isVampire().test(game, v));
    }

    private static String summarizeHand(PlayerView player) {
        List<CardView> hand = player.hand();
        if (hand.isEmpty()) {
            return "(empty hand)";
        }
        return hand.stream()
                .map(c -> c.optionalCard().map(Card::name).orElse("card"))
                .collect(Collectors.joining(", "));
    }
}
