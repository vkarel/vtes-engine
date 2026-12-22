package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Ally Shard 1 registrations for cards {@code 101261} ({@code Mylan Horseed}) through
 * {@code 101527} ({@code Qetu the Evil Doer}), covering all 15 cards in the M–Q range.
 */
public final class AllyShard1StubHelpersMtoQ {

    private static final String CLAN_AHRIMANE = "Ahrimane";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";
    private static final String CLAN_VENTRUE = "Ventrue";
    private static final String CLAN_VENTRUE_ANTITRIBU = "Ventrue antitribu";

    private static final String SUBTYPE_CHANGELING = "Changeling";
    private static final String SUBTYPE_DEMON = "Demon";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_MAGE = "Mage";
    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_MUMMY = "Mummy";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";
    private static final String SUBTYPE_WRAITH = "Wraith";

    private AllyShard1StubHelpersMtoQ() {
    }

    /**
     * Registers all 15 Ally cards from {@code Mylan Horseed} ({@code 101261}) through
     * {@code Qetu the Evil Doer} ({@code 101527}) into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card ID, must not be null
     */
    public static void registerAll(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, mylanHorseed("101261"));
        add(cards, neighborhoodWatchCommander("101270"));
        add(cards, nephandus("101272"));
        add(cards, nephrenKa("101273"));
        add(cards, nocturn("101293"));
        add(cards, ohoyoHopoksia("101317"));
        add(cards, orderOfHermesCabal("101329"));
        add(cards, ossian("101333"));
        add(cards, outcastMage("101337"));
        add(cards, politicalAlly("101411"));
        add(cards, politicalAntagonist("101412"));
        add(cards, ponticulus("101419"));
        add(cards, procurer("101491"));
        add(cards, puppeteer("101519"));
        add(cards, qetuTheEvilDoer("101527"));
    }

    /**
     * Builds {@code Mylan Horseed} ({@code 101261}): Unique changeling, 1 pool, 1L/0S/1B;
     * once each combat strike: dodge; +1 stealth action to unlock a ready non-Camarilla vampire
     * with capacity 8 or more (undirected if self-controlled, directed otherwise per
     * {@code [PIB 20121028]}); cannot block vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mylanHorseed(String id) {
        BiPredicate<Game, View> unlockTargetFilter = (game, v) -> v != null
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && isLocked().test(game, v)
                && !hasSect(Sect.CAMARILLA).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() >= 8;

        String actionId = id + ":unlock_vampire";
        return AllyCardHelpers.allyBase(id, "Mylan Horseed", SUBTYPE_CHANGELING, 1, 0, 1,
                        true, null, 0, 1, isMinion(), readyWithPool(1))
                .cannotBlockVampires()
                .combatEffect(CombatEffectDefinition.builder(id + ":dodge")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(AllyCardHelpers.BOTH_RANGES)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Mylan Horseed: Unlock Ready Non-Camarilla Vampire (Cap 8+) (+1 Stealth)")
                        .action(ActionDefinition.builder(actionId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View mylan = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, mylan)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> !v.isAnyContested()
                                                    && isVampire().test(game, v)
                                                    && isReady().test(game, v)
                                                    && !hasSect(Sect.CAMARILLA).test(game, v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() >= 8)
                                            .ifPresent(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready non-Camarilla vampire with capacity 8 or more to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> unlockTargetFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> unlockTargetFilter.test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Neighborhood Watch Commander} ({@code 101270}): Mortal, 2 blood, 1L/1S/0B;
     * lock after resolution of an unsuccessful action to inflict 1 damage on the acting vampire
     * (at most one copy may lock per action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder neighborhoodWatchCommander(String id) {
        String actionId = id + ":inflict_damage";
        return AllyCardHelpers.allyBase(id, "Neighborhood Watch Commander", SUBTYPE_MORTAL, 1, 1, 0,
                        false, null, 2, 0, isVampire(), readyWithBlood(2))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Neighborhood Watch Commander: Lock for 1 Damage on Acting Vampire")
                        .use()
                        .postActionUse()
                        .allowOutOfTurn()
                        .assignable(isAlly())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                noActiveGameAction(),
                                (game, subject) -> isNeighborhoodWatchUsable(game, subject)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(commander -> {
                            if (!isNeighborhoodWatchUsable(game, commander)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            View actingVampire = action.actingMinion();
                            if (actingVampire == null || !actingVampire.isInPlay()
                                    || actingVampire.isAnyContested()
                                    || !isVampire().test(game, actingVampire)) {
                                return;
                            }
                            commander.set(Attributes.LOCKED, true);
                            action.set(Attributes.NEIGHBORHOOD_WATCH_USED, true);
                            MinionActionResolvers.inflictNonCombatDamage(game, commander, actingVampire, 1, false);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        })));
    }

    private static boolean isNeighborhoodWatchUsable(Game game, View commander) {
        if (game == null || !isActiveUncontestedAlly(game, commander)
                || commander.optionalBoolean(Attributes.LOCKED, false)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.POST_ACTION
                || action.optionalBoolean(Attributes.NEIGHBORHOOD_WATCH_USED, false)) {
            return false;
        }
        ActionOutcome outcome = action.outcome().orElse(null);
        if (outcome != ActionOutcome.BLOCKED && outcome != ActionOutcome.FAILED) {
            return false;
        }
        if (!action.impulsePlayerId().map(commander.controllerId()::equals).orElse(false)) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && actor.isInPlay()
                && !actor.isAnyContested()
                && isVampire().test(game, actor);
    }

    /**
     * Builds {@code Nephandus} ({@code 101272}): Tremere antitribu, mage, 2 pool, 2L/0S/1B;
     * 1R strike; 1 optional press each combat; D action to burn a vampire in torpor for +1 life
     * (uncapped per {@code [ANK 20171109]}); incoming combat/post-combat strike damage from
     * opposing minion reduced by 1 (wired in {@code CombatStateSupport}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nephandus(String id) {
        BiPredicate<Game, View> torporVampireFilter = (game, v) -> v != null
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR;

        String actionId = id + ":burn_torpor";
        return AllyCardHelpers.allyBase(id, "Nephandus", SUBTYPE_MAGE, 2, 0, 1,
                        false, CLAN_TREMERE_ANTITRIBU, 0, 2,
                        vampireOfClan(Clan.TREMERE_ANTITRIBU), readyWithPool(2))
                .combatEffect(AllyCardHelpers.allyCombatKit(
                        id, 1, DamageType.NORMAL, false, PressDirection.EITHER))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Nephandus: Burn Vampire in Torpor (+1 Life)")
                        .action(ActionDefinition.builder(actionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View nephandus = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, nephandus)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> torporVampireFilter.test(game, v))
                                            .ifPresent(target -> {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                                nephandus.set(Attributes.LIFE,
                                                        nephandus.optionalInteger(Attributes.LIFE, 0) + 1);
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in torpor to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporVampireFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> torporVampireFilter.test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Nephren-Ka} ({@code 101273}): Ministry, unique mummy, 3 pool, 5L/2S/0B;
     * prevent 1 non-aggravated damage each combat ({@code [LSJ 20040812-2]} {@code [PIB 20130327]});
     * play cards requiring basic Necromancy {@code [nec]} as a vampire; D action to enter combat
     * with a minion; if burned, shuffle into owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nephrenKa(String id) {
        return AllyCardHelpers.allyBase(id, "Nephren-Ka", SUBTYPE_MUMMY, 5, 2, 0,
                        true, CLAN_MINISTRY, 0, 3, vampireOfClan(Clan.MINISTRY), readyWithPool(3))
                .playDisciplineCardsAsVampire("nec", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder(id + ":prevent_non_agg")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .trigger(shuffleIntoOwnerLibraryOnBurnTrigger(id, "Nephren-Ka"));
    }

    /**
     * Builds {@code Nocturn} ({@code 101293}): Demon, 1 blood, {@code [obt]}, 1L/1S/1B;
     * can act the turn recruited; unlocks recruiting vampire if first recruit ally action this turn
     * (wired in {@link StandardCardFollowUpActions#resolveRecruitAllyAction}); can play non-ally
     * cards requiring basic Obtenebration {@code [obt]} as a vampire; burns during controller's
     * unlock phase; {@code [OBT]} repeatable this turn at +1 cumulative blood cost.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nocturn(String id) {
        BiPredicate<Game, View> nocturnUsable = (game, subject) -> {
            int extra = subject != null ? Math.max(0, subject.optionalInteger(Attributes.NOCTURN_REPEAT_COUNT, 0)) : 0;
            return readyWithBlood(1 + extra).test(game, subject);
        };

        return CardBuilder.create(id)
                .name("Nocturn")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_DEMON)
                .life(1)
                .strength(1)
                .bleed(1)
                .disciplines("obt")
                .bloodCost(1)
                .playDisciplineCardsAsVampire("obt", 0)
                .attributeEffect(Attributes.PLAY_AS_VAMPIRE_NON_ALLY_ONLY, "true")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Recruit Nocturn [obt]")
                        .action(ActionDefinition.builder(id)
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> Math.max(
                                        0, action.actingMinion().optionalInteger(Attributes.NOCTURN_REPEAT_COUNT, 0)))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int extra = actor != null
                                            ? Math.max(0, actor.optionalInteger(Attributes.NOCTURN_REPEAT_COUNT, 0))
                                            : 0;
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 1 + extra, 0, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                    action.sourceCard().ifPresent(
                                            n -> n.set(Attributes.PLAY_AS_VAMPIRE_NON_ALLY_ONLY, "true"));
                                    prohibitCardActionThisTurn(actor, id);
                                }))
                        .assignable(vampireWith("obt"))
                        .usable(nocturnUsable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + "_2")
                        .name("Recruit Nocturn [OBT]")
                        .action(ActionDefinition.builder(id + "_2")
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> Math.max(
                                        0, action.actingMinion().optionalInteger(Attributes.NOCTURN_REPEAT_COUNT, 0)))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int extra = actor != null
                                            ? Math.max(0, actor.optionalInteger(Attributes.NOCTURN_REPEAT_COUNT, 0))
                                            : 0;
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 1 + extra, 0, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    action.sourceCard().ifPresent(
                                            n -> n.set(Attributes.PLAY_AS_VAMPIRE_NON_ALLY_ONLY, "true"));
                                    if (actor != null) {
                                        actor.set(Attributes.NOCTURN_REPEAT_COUNT, extra + 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(nocturnUsable)
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Nocturn: Burn During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(n -> isActiveUncontestedAlly(game, n))
                                .ifPresent(n -> StandardGameActions.burnPermanentToAshHeap(game, n))));
    }

    private static void prohibitCardActionThisTurn(View actor, String cardId) {
        if (actor == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (existing.isBlank()) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, cardId);
        } else if (!Arrays.asList(existing.split(",")).contains(cardId)) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, existing + "," + cardId);
        }
    }

    /**
     * Builds {@code Ohoyo Hopoksia (Bastet)} ({@code 101317}): Ahrimane, unique werewolf, 3 pool,
     * 3L/3S/0B; lock when a controlled minion would enter combat with an acting minion to cancel
     * that combat and enter combat instead (blocker still locks per {@code [ANK 20200714]}; usable
     * on recruit turn per {@code [ANK 20180517]}); 1 optional maneuver each combat; unlock-phase
     * heal +1 life if below 3 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ohoyoHopoksia(String id) {
        String actionId = id + ":intercept_combat";
        return AllyCardHelpers.allyBase(id, "Ohoyo Hopoksia (Bastet)", SUBTYPE_WEREWOLF, 3, 3, 0,
                        true, CLAN_AHRIMANE, 0, 3, vampireOfClan(Clan.AHRIMANE), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 0, DamageType.NORMAL, true, null))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Ohoyo Hopoksia (Bastet): Lock to Intercept Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isAlly())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                noActiveGameAction(),
                                (game, ohoyo) -> isOhoyoInterceptUsable(game, ohoyo)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(ohoyo -> {
                            if (!isOhoyoInterceptUsable(game, ohoyo)) {
                                return;
                            }
                            game.view().currentAction().ifPresent(action -> {
                                ohoyo.set(Attributes.LOCKED, true);
                                action.set(Attributes.OHOYO_INTERCEPTOR, ohoyo.id());
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            });
                        })))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    private static boolean isOhoyoInterceptUsable(Game game, View ohoyo) {
        if (game == null || !isActiveUncontestedAlly(game, ohoyo)
                || ohoyo.optionalBoolean(Attributes.LOCKED, false)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || action.optionalId(Attributes.OHOYO_INTERCEPTOR).isPresent()) {
            return false;
        }
        UUID ctrlId = ohoyo.controllerId();
        if (ctrlId == null || !action.impulsePlayerId().map(ctrlId::equals).orElse(false)) {
            return false;
        }
        if (ohoyo.id().equals(action.actingMinionId())) {
            return false;
        }
        if (action.state() == ActionState.ACTION_BLOCKED) {
            if (action.definition().skipsCombatOnBlock()
                    || action.optionalBoolean(Attributes.SKIP_COMBAT_ON_BLOCK, false)) {
                return false;
            }
            return action.blockingMinion()
                    .filter(blocker -> ctrlId.equals(blocker.controllerId())
                            && !blocker.id().equals(ohoyo.id()))
                    .isPresent();
        }
        if (action.state() == ActionState.BLOCKS_DECLINED
                && action.actionKind() == ActionKind.ENTER_COMBAT) {
            return action.targetMinion()
                    .filter(target -> ctrlId.equals(target.controllerId())
                            && !target.id().equals(ohoyo.id()))
                    .isPresent();
        }
        return false;
    }

    /**
     * Builds {@code Order of Hermes Cabal} ({@code 101329}): Unique mage, 4 pool, 2L/0S/1B;
     * 1R aggravated strike; D action to enter combat with any Tremere controlled by another
     * Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder orderOfHermesCabal(String id) {
        return AllyCardHelpers.allyBase(id, "Order of Hermes Cabal", SUBTYPE_MAGE, 2, 0, 1,
                        true, null, 0, 4, isMinion(), readyWithPool(4))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.AGGRAVATED, false, null))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, hasClan(Clan.TREMERE), 0, 0));
    }

    /**
     * Builds {@code Ossian} ({@code 101333}): Unique werewolf, Red List, 3 pool, 4L/2S/0B;
     * +1 stealth D action to enter combat with any vampire; round-1 {@code [aus]} strike/maneuver
     * lockout and end-of-round life gain per blood spent to heal/prevent are wired in
     * {@code CombatView} and {@code CombatStateSupport}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ossian(String id) {
        return AllyCardHelpers.allyBase(id, "Ossian", SUBTYPE_WEREWOLF, 4, 2, 0,
                        true, null, 0, 3, isMinion(), readyWithPool(3))
                .redList()
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(true, null, 0, 1, true));
    }

    /**
     * Builds {@code Outcast Mage} ({@code 101337}): Tremere, mage, 3 pool, 2L/0S/1B;
     * 2R strike; 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder outcastMage(String id) {
        return AllyCardHelpers.allyBase(id, "Outcast Mage", SUBTYPE_MAGE, 2, 0, 1,
                        false, CLAN_TREMERE, 0, 3, vampireOfClan(Clan.TREMERE), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, true, null));
    }

    /**
     * Builds {@code Political Ally} ({@code 101411}): Ventrue, unique mortal, 2 pool, 1L/0S/3B.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalAlly(String id) {
        return AllyCardHelpers.allyBase(id, "Political Ally", SUBTYPE_MORTAL, 1, 0, 3,
                true, CLAN_VENTRUE, 0, 2, vampireOfClan(Clan.VENTRUE), readyWithPool(2));
    }

    /**
     * Builds {@code Political Antagonist} ({@code 101412}): Ventrue antitribu, mortal, 2 pool,
     * 1L/1S/1B; during a political action, lock to give any ready Ventrue antitribu +1 intercept
     * (supporting both own and cross-player blocking Ventrue antitribu).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalAntagonist(String id) {
        BiPredicate<Game, View> blockerFilter = vampireOfClan(Clan.VENTRUE_ANTITRIBU);
        return AllyCardHelpers.allyBase(id, "Political Antagonist", SUBTYPE_MORTAL, 1, 1, 1,
                        false, CLAN_VENTRUE_ANTITRIBU, 0, 2,
                        vampireOfClan(Clan.VENTRUE_ANTITRIBU), readyWithPool(2))
                .providedGameAction(ownClanInterceptGrant(
                        id + ":intercept",
                        "Political Antagonist: Lock for Ventrue antitribu +1 Intercept",
                        "+1 intercept from Political Antagonist",
                        blockerFilter,
                        true))
                .providedGameAction(otherPlayerClanInterceptGrant(
                        id + ":intercept_other",
                        "Political Antagonist: Lock for Another Methuselah's Ventrue antitribu +1 Intercept",
                        blockerFilter,
                        true));
    }

    /**
     * Builds {@code Ponticulus} ({@code 101419}): Tremere, unique wraith, 2 pool, 1L/0S/0B;
     * +1 intercept during actions directed at controller; lock to give any ready Tremere
     * +1 intercept; immune to non-aggravated damage ({@code [LSJ 20010627]}); cannot act and
     * cannot have or use equipment.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ponticulus(String id) {
        BiPredicate<Game, View> tremereFilter = vampireOfClan(Clan.TREMERE);
        return AllyCardHelpers.allyBase(id, "Ponticulus", SUBTYPE_WRAITH, 1, 0, 0,
                        true, CLAN_TREMERE, 0, 2, vampireOfClan(Clan.TREMERE), readyWithPool(2))
                .cannotAct()
                .cannotHaveOrUseEquipment()
                .immuneToNonAggravated()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (game == null || action == null || blocker == null
                                || !isActiveUncontestedAlly(game, source)
                                || !source.id().equals(blocker.id())) {
                            return 0;
                        }
                        return action.isDirected()
                                && action.effectiveTargetPlayerId()
                                        .map(source.controllerId()::equals)
                                        .orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isImmuneToDamage(
                            Game game, CombatView combat, View source, DamagePacket packet, View target) {
                        if (game == null || packet == null || target == null
                                || !isActiveUncontestedAlly(game, source)
                                || !source.id().equals(target.id())) {
                            return false;
                        }
                        return packet.damageType() != DamageType.AGGRAVATED;
                    }
                })
                .providedGameAction(ownClanInterceptGrant(
                        id + ":intercept",
                        "Ponticulus: Lock for Tremere +1 Intercept",
                        "+1 intercept from Ponticulus",
                        tremereFilter,
                        false))
                .providedGameAction(otherPlayerClanInterceptGrant(
                        id + ":intercept_other",
                        "Ponticulus: Lock for Another Methuselah's Tremere +1 Intercept",
                        tremereFilter,
                        false));
    }

    /**
     * Builds {@code Procurer} ({@code 101491}): Ghoul, 2 blood, 1L/1S/0B; +2 stealth undirected
     * action to move 1 blood from the blood bank to a ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder procurer(String id) {
        String actionId = id + ":add_blood";
        return AllyCardHelpers.allyBase(id, "Procurer", SUBTYPE_GHOUL, 1, 1, 0,
                        false, null, 2, 0, isVampire(), readyWithBlood(2))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Procurer: Move 1 Blood to Controlled Vampire (+2 Stealth)")
                        .action(ActionDefinition.builder(actionId)
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View procurer = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, procurer)) {
                                        return;
                                    }
                                    UUID ctrlId = procurer.controllerId();
                                    action.targetMinion()
                                            .filter(v -> isControlledReadyVampire(game, ctrlId, v))
                                            .ifPresent(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to gain 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isControlledReadyVampire(av.game(), s.controllerId(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views()
                                        .anyMatch(v -> isControlledReadyVampire(game, subject.controllerId(), v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isControlledReadyVampire(Game game, UUID controllerId, View candidate) {
        return controllerId != null
                && candidate != null
                && !candidate.isAnyContested()
                && isVampire().test(game, candidate)
                && isReady().test(game, candidate)
                && controllerId.equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    /**
     * Builds {@code Puppeteer} ({@code 101519}): Wraith, 1 pool, {@code [nec]}, 1L/1S/0B
     * ({@code [NEC]} 2 life); D action to take control of an ally or a vampire with capacity 4 or
     * less until the end of your turn (end-of-turn return, oust exile, and torpor/incapacitated
     * return per {@code [ANK 20181110]} {@code [LSJ 20081105]} {@code [LSJ 20010119]} handled via
     * {@link Attributes#TEMPORARY_CONTROL_RETURN_TO} and {@link Attributes#TEMPORARY_CONTROL_STEALER}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder puppeteer(String id) {
        String actionId = id + ":steal_control";
        return CardBuilder.create(id)
                .name("Puppeteer")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .life(1)
                .strength(1)
                .bleed(0)
                .disciplines("nec")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(vampireWith("nec"))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Puppeteer: Take Control of Ally or Cap 4- Vampire Until End of Turn (D)")
                        .action(ActionDefinition.builder(actionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View puppeteer = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, puppeteer)) {
                                        return;
                                    }
                                    UUID stealerId = puppeteer.controllerId();
                                    PlayerView stealer = stealerId != null ? game.view().player(stealerId) : null;
                                    if (stealer == null || stealer.isOusted()) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(t -> isPuppeteerStealTarget(game, puppeteer, t))
                                            .ifPresent(target -> applyTemporarySteal(game, target, stealerId));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an ally or a vampire with capacity 4 or less to take control of until end of turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isPuppeteerStealTarget(av.game(), s, v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views()
                                        .anyMatch(v -> isPuppeteerStealTarget(game, subject, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isPuppeteerStealTarget(Game game, View puppeteer, View candidate) {
        if (puppeteer == null || candidate == null || puppeteer.id().equals(candidate.id())
                || candidate.isAnyContested()
                || !isReady().test(game, candidate)) {
            return false;
        }
        UUID ctrlId = puppeteer.controllerId();
        if (ctrlId == null || ctrlId.equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (isAlly().test(game, candidate)) {
            return true;
        }
        return isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value() <= 4;
    }

    private static void applyTemporarySteal(Game game, View target, UUID stealerId) {
        if (target.optionalBoolean(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, false)) {
            target.set(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, (String) null);
            return;
        }
        UUID prevCtrlId = target.controllerId();
        if (prevCtrlId == null || stealerId.equals(prevCtrlId)) {
            return;
        }
        if (target.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()) {
            target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevCtrlId);
        }
        target.set(Attributes.TEMPORARY_CONTROL_STEALER, stealerId);
        target.set(Attributes.CONTROLLER, stealerId);
        game.checkContest(target);
        target.syncProvidedGameActions();
        game.reconcile();
    }

    /**
     * Builds {@code Qetu the Evil Doer} ({@code 101527}): Ministry, unique mummy, 3 pool,
     * 3L/1S/2B; 1 optional press to end combat each combat; if burned, shuffle her into her
     * owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder qetuTheEvilDoer(String id) {
        return AllyCardHelpers.allyBase(id, "Qetu the Evil Doer", SUBTYPE_MUMMY, 3, 1, 2,
                        true, CLAN_MINISTRY, 0, 3, vampireOfClan(Clan.MINISTRY), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(
                        id, 0, DamageType.NORMAL, false, PressDirection.END))
                .trigger(shuffleIntoOwnerLibraryOnBurnTrigger(id, "Qetu the Evil Doer"));
    }

    private static TriggerDefinitionBuilder shuffleIntoOwnerLibraryOnBurnTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create()
                .id(id + ":shuffle_on_burn")
                .name(cardName + ": Shuffle Into Library When Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                        return;
                    }
                    trigger.source(game).ifPresent(ally -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, ally));
                });
    }

    private static GameActionDefinitionBuilder ownClanInterceptGrant(
            String actionId,
            String name,
            String effectDesc,
            BiPredicate<Game, View> blockerFilter,
            boolean politicalOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, effectDesc))
                .inPlayProvidedAbility()
                .assignable(blockerFilter)
                .usable(allOf(
                        blockerFilter,
                        isBlockingMinion(),
                        canGainIntercept(),
                        (game, subject) -> !politicalOnly || isOngoingPoliticalAction(game)))
                .usable(AllyCardHelpers.providerSameControllerAsSubject())
                .usable(providerUnlocked())
                .evaluate((game, av) -> av.provider()
                        .filter(p -> isActiveUncontestedAlly(game, p)
                                && !p.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    private static GameActionDefinitionBuilder otherPlayerClanInterceptGrant(
            String actionId,
            String name,
            BiPredicate<Game, View> blockerFilter,
            boolean politicalOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        hasActiveAction(),
                        (game, subject) -> isOtherPlayerInterceptWindow(game, subject, blockerFilter, politicalOnly)))
                .usable((game, provider, subject) -> isActiveUncontestedAlly(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                    if (!(av.controller() instanceof PlayerView owner)
                            || !isActiveUncontestedAlly(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(owner.id())) {
                        return;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || (politicalOnly && !isPoliticalActionView(action))
                            || action.blockingMinion()
                                    .filter(b -> !owner.id().equals(b.controllerId())
                                            && !b.isAnyContested()
                                            && blockerFilter.test(game, b))
                                    .isEmpty()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static boolean isOtherPlayerInterceptWindow(
            Game game,
            View subject,
            BiPredicate<Game, View> blockerFilter,
            boolean politicalOnly) {
        if (game == null || subject == null || game.view().currentGameAction().isPresent()) {
            return false;
        }
        GameWindow window = game.view().currentWindow();
        if (window == GameWindow.CANCEL_WINDOW || window == GameWindow.PAY_COST) {
            return false;
        }
        return game.view().currentAction()
                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT
                        && (!politicalOnly || isPoliticalActionView(a))
                        && a.stealth() > a.intercept()
                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false)
                        && a.blockingMinion()
                                .filter(b -> !subject.id().equals(b.controllerId())
                                        && !b.isAnyContested()
                                        && blockerFilter.test(game, b))
                                .isPresent())
                .isPresent();
    }

    private static boolean isOngoingPoliticalAction(Game game) {
        return game != null && game.view().currentAction()
                .map(AllyShard1StubHelpersMtoQ::isPoliticalActionView)
                .orElse(false);
    }

    private static boolean isPoliticalActionView(ActionView action) {
        return action.actionKind() == ActionKind.POLITICAL
                || action.definition().referendumDefinitionId().isPresent();
    }

    private static boolean isActiveUncontestedAlly(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }
}
