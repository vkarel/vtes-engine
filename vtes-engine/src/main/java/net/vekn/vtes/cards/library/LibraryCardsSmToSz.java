package net.vekn.vtes.cards.library;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave25Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.ModifierCombatWave25Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolveMagicOfTheSmith;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.validateMagicOfTheSmithTarget;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;

/**
 * Library cards sorted Sm–Sz (ignoring leading "The ").
 */
public final class LibraryCardsSmToSz {

    private LibraryCardsSmToSz() {
    }

    /**
     * Registers part 1 of LibraryCardsSmToSz (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101809")
                                        .name("Smash and Grab")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("ani dem pot")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed((game, action) -> StandardGameActions
                                                                                        .isTargetControlledByOtherPlayer(
                                                                                                        game,
                                                                                                        action,
                                                                                                        Attributes.TARGET_CARD))
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(t -> t.isInPlay()
                                                                                                        && !t.isContested()
                                                                                                        && (isAlly().test(game, t)
                                                                                                                        || t.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .ifPresent(target -> {
                                                                                                int remaining = Math.max(
                                                                                                                0,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) - 2);
                                                                                                target.set(Attributes.LIFE,
                                                                                                                remaining);
                                                                                                if (remaining <= 0) {
                                                                                                        StandardGameActions
                                                                                                                        .burnPermanentToAshHeap(
                                                                                                                                        game,
                                                                                                                                        target);
                                                                                                }
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && ((isAlly().test(av.game(), v)
                                                                                                                        && isReady().test(av.game(), v))
                                                                                                                        || v.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && ((isAlly().test(game, v)
                                                                                                                        && isReady().test(game, v))
                                                                                                                        || v.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false))))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(t -> isLocationPermanent()
                                                                                                        .test(game, t))
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        target))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> {
                                                                                PlayerView actorPlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                UUID preyId = actorPlayer.preyId();
                                                                                return av.game().views()
                                                                                                .filter(v -> isLocationPermanent()
                                                                                                                .test(av.game(), v)
                                                                                                                && !actorPlayer.id()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && (v.controllerId()
                                                                                                                                .equals(predId)
                                                                                                                                || v.controllerId()
                                                                                                                                                .equals(preyId)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                PlayerView actorPlayer = game.view()
                                                                                                .player(subject.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                UUID preyId = actorPlayer.preyId();
                                                                                return game.views().anyMatch(
                                                                                                v -> isLocationPermanent()
                                                                                                                .test(game, v)
                                                                                                                && !actorPlayer.id()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && (v.controllerId()
                                                                                                                                .equals(predId)
                                                                                                                                || v.controllerId()
                                                                                                                                                .equals(preyId)));
                                                                        }))));

        add(cards, CardBuilder.create("101810")
                                        .name("Smear Campaign")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyVampireOfSect(Sect.ANARCH)))));

        add(cards, CardBuilder.create("101811")
                                        .name("Smiling Jack, The Anarch")
                                        .type("Master")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101811:unlock_counter")
                                                        .name("Smiling Jack, The Anarch: Move 1 Pool to Counter")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && activePlayer.id().equals(provider.controllerId())
                                                                        && activePlayer.pool() >= 1)
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                PlayerView activePlayer = actionView
                                                                                                .controller()
                                                                                                .as(PlayerView.class);
                                                                                if (activePlayer.pool() >= 1) {
                                                                                        StandardGameActions.payPool(game,
                                                                                                        activePlayer, 1);
                                                                                        card.set(Attributes.COUNTERS,
                                                                                                        card.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) + 1);
                                                                                }
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101811:pay_pool")
                                                        .name("Smiling Jack: Burn 1 Pool")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && !activePlayer.id().equals(provider.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) > smilingJackPaidThisTurn(provider))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                int counters = card.optionalInteger(
                                                                                                Attributes.COUNTERS, 0);
                                                                                int paid = smilingJackPaidThisTurn(card);
                                                                                if (paid < counters) {
                                                                                        card.markUsedThisTurn(
                                                                                                        "paid_" + (paid + 1));
                                                                                        StandardGameActions.payPool(game,
                                                                                                        actionView.controller()
                                                                                                                        .as(PlayerView.class),
                                                                                                        1);
                                                                                        game.reconcile();
                                                                                }
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101811:pay_blood")
                                                        .name("Smiling Jack: Burn 1 Blood from Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && !activePlayer.id().equals(provider.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) > smilingJackPaidThisTurn(provider)
                                                                        && game.views().anyMatch(v -> subject.id().equals(
                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                        && isVampire().test(game, v)
                                                                                        && v.optionalInteger(Attributes.BLOOD,
                                                                                                        0) > 0))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), (g, v) -> v.optionalInteger(
                                                                                        Attributes.BLOOD, 0) > 0),
                                                                        Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                int counters = card.optionalInteger(
                                                                                                Attributes.COUNTERS, 0);
                                                                                int paid = smilingJackPaidThisTurn(card);
                                                                                if (paid >= counters) {
                                                                                        return;
                                                                                }
                                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(v -> {
                                                                                                        StandardGameActions
                                                                                                                        .payBlood(v, 1);
                                                                                                        card.markUsedThisTurn(
                                                                                                                        "paid_" + (paid + 1));
                                                                                                        game.reconcile();
                                                                                                });
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101811:burn")
                                                        .name("Smiling Jack, The Anarch: Burn")
                                                        .action(ActionDefinition.builder("101811:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card
                                                                                                        .burn(Region.ASH_HEAP)))
                                                                        .build())
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CombatWave25Factories.smite("101812"));

        add(cards, ModifierReactionFactories.smokeAndMirrors("101813"));

        add(cards, EquipmentCardFactories.smokeGrenade("101814"));

        add(cards, PoliticalWave22Factories.snipeHunt("101815"));

        add(cards, CardBuilder.create("101816")
                        .name("Sniper Rifle")
                        .type("Equipment")
                        .subtype("Weapon")
                        .poolCost(2)
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "101816:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(2))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101816:set_long_range")
                                .name("Sniper Rifle: Set Range to Long")
                                .combat()
                                .assignable(isMinion())
                                .usable((game, provider, subject) -> {
                                    if (game == null || provider == null || subject == null
                                            || !provider.isInPlay() || provider.isContested()) {
                                        return false;
                                    }
                                    if (!provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null
                                            || combat.round() != 1
                                            || combat.step() != CombatStep.BEFORE_RANGE
                                            || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)
                                            || !combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                            || !subject.id().equals(combat.defendingMinionId())) {
                                        return false;
                                    }
                                    if (!combat.impulsePlayerId().map(subject.controllerId()::equals).orElse(false)) {
                                        return false;
                                    }
                                    String eligible = combat.optionalString(Attributes.SNIPER_RIFLE_ELIGIBLE).orElse("");
                                    return java.util.Arrays.stream(eligible.split(","))
                                            .map(String::trim)
                                            .anyMatch(provider.id().toString()::equals);
                                })
                                .evaluate((game, av) -> game.view().currentCombat().ifPresent(combat -> {
                                    UUID minionId = av.subjectId().orElseThrow();
                                    combat.setRangeBeforeDetermine(minionId, CombatRange.LONG, av.providerId().orElse(null));
                                }))));

        add(cards, CardBuilder.create("101817")
                        .name("Soak")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("for"))
                                .usable(hasPendingDamage(DamageType.NORMAL)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(4)
                                                .allowedTypes(DamageType.NORMAL)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))
                                .usable(hasPendingDamage(DamageType.NORMAL))));

        add(cards, CardBuilder.create("101818")
                        .name("Soar")
                        .type("Action Modifier")
                        .disciplines("fli")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Soar"))
                                .assignable(allOf(isMinion(), hasDiscipline("fli")))
                                .usable(allOf(isReady(), isUndirectedAction(), canGainStealth()))));

        add(cards, CardBuilder.create("101819")
                                        .name("Social Charm")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101820")
                                        .name("Social Ladder")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101821")
                                        .name("Society Hunting Ground")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Toreador", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101822")
                                        .name("Society of Leopold")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101823")
                                        .name("Sociopath")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, ModifierReactionFactories.sonar("101824"));

        add(cards, CombatCardFactories.songInTheDark("101825"));

        add(cards, CardBuilder.create("101826")
                                        .name("Song of Pan")
                                        .type("Action")
                                        .clan("Kiasyd")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Kiasyd"))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101827")
                        .name("Song of Serenity")
                        .type("Combat")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101827:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, -1, "-1 strength from Song of Serenity")
                                        .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(casterId -> {
                                            effect.set(Attributes.ACTING_MINION, casterId);
                                            effect.set(Attributes.SUBJECT, combat.opposingMinionId(casterId));
                                        })))
                                .assignable(vampireWith("ani"))
                                .usable((game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                        "101827".equals(e.optionalCardId().orElse(null))
                                                                && Optional.of(subject.id()).equals(
                                                                        e.optionalId(Attributes.ACTING_MINION))))
                                                .orElse(false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101827:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, -1, "-1 strength from Song of Serenity")
                                        .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(casterId -> {
                                            effect.set(Attributes.ACTING_MINION, casterId);
                                            effect.set(Attributes.SUBJECT, combat.opposingMinionId(casterId));
                                        })))
                                .assignable(vampireWithSuperior("ani"))
                                .usable((game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                        "101827".equals(e.optionalCardId().orElse(null))
                                                                && Optional.of(subject.id()).equals(
                                                                        e.optionalId(Attributes.ACTING_MINION))))
                                                .orElse(false))));

        add(cards, CardBuilder.create("101828")
                                        .name("Songs of the Distant Vitae")
                                        .type("Action")
                                        .disciplines("qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("qui"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("qui"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101829")
                        .name("Soul Burn")
                        .type("Combat")
                        .disciplines("tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101829:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false,
                                                true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWith("tha"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101829:sup",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false,
                                                true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWithSuperior("tha"))
                                .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101830")
                                        .name("Soul Decoration")
                                        .type("Action")
                                        .disciplines("obf vic")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("obf", "vic"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("obf", "vic"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionWave20Factories.soulFeasting("101831"));

        add(cards, CardBuilder.create("101832")
                        .name("Soul Gem of Etrius")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101833")
                                        .name("Soul of the Earth")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101834")
                                        .name("Soul Painting")
                                        .type("Action")
                                        .disciplines("aus pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "pre"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, ActionWave16Factories.soulScan("101835"));

        add(cards, ModifierCombatWave25Factories.soulStealing("101836"));

        add(cards, CardBuilder.create("102340")
                        .name("Soulgrinder")
                        .type("Combat")
                        .path("Caine")
                        .disciplines("pot tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102340:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "102340:inf", 2, DamageType.NORMAL, false, false, false)))
                                .assignable(allOf(vampireWithAny("pot", "tha"), hasPath("Caine")))
                                .usable(inCombatRange(CombatRange.CLOSE)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102340:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "102340:sup", 2, DamageType.NORMAL, false, false, true)))
                                .assignable(allOf(vampireWithAnySuperior("pot", "tha"), hasPath("Caine")))
                                .usable(inCombatRange(CombatRange.CLOSE))));

        add(cards, ReactionWave24Factories.soundOfABreakingOath("101837"));

        add(cards, CardBuilder.create("101838")
                                        .name("Sowing Dissension")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101839")
                                        .name("The Spawning Pool")
                                        .type("Master")
                                        .location()
                                        .clan("Nosferatu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Nosferatu"))));

        add(cards, ModifierReactionWave11Factories.speakWithSpirits("101840"));

        add(cards, CardBuilder.create("101841")
                                        .name("Special Report")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, MasterWave17Factories.specialization("101842"));

        add(cards, CardBuilder.create("101843")
                        .name("Spectral Divination")
                        .type("Action Modifier / Reaction")
                        .disciplines("nec")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Spectral Divination"))
                                .assignable(vampireWith("nec"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spectral Divination"))
                                .assignable(vampireWithSuperior("nec"))
                                .usable(allOf(readyToReactWithBlood(1), canGainIntercept()))));

        add(cards, CardBuilder.create("102296")
                                        .name("Spectral Servitor")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .disciplines("obl")
                                        .bloodCost(1)
                                        .playNonActionDisciplineCardsAsVampire("obl")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                boolean firstRecruit = action.actingMinion()
                                                                                                .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                                .orElse(false);
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 1, 0, true,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                if (firstRecruit) {
                                                                                        action.actingMinion().ifPresent(
                                                                                                        a -> a.set(Attributes.LOCKED, false));
                                                                                }
                                                                        }))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                boolean firstRecruit = action.actingMinion()
                                                                                                .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                                .orElse(false);
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 1, 0, true,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                if (firstRecruit) {
                                                                                        action.actingMinion().ifPresent(
                                                                                                        a -> a.set(Attributes.LOCKED, false));
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102296:keep")
                                                        .name("Spectral Servitor [OBL]: Burn 1 Pool to Keep")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                canPayPool(1),
                                                                (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.optionalString(Attributes.EFFECT_LEVEL)
                                                                                                        .orElse(null))
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                                StandardGameActions.payPool(game,
                                                                                av.controller().as(PlayerView.class), 1);
                                                                servitor.markUsedThisTurn();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102296:unlock_burn")
                                                        .name("Spectral Servitor: Burn")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                                servitor.markUsedThisTurn();
                                                                StandardGameActions.burnPermanentToAshHeap(game, servitor);
                                                                game.reconcile();
                                                        }))));

        add(cards, ActionWave16Factories.speedOfThought("101844"));

        add(cards, CardBuilder.create("101845")
                                        .name("Spell of Life")
                                        .type("Action")
                                        .clan("Ministry")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101846")
                        .name("Spike-Thrower")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave9Factories.spiritClaws("101847"));

        add(cards, CardBuilder.create("101848")
                                        .name("Spirit Marionette")
                                        .type("Action")
                                        .disciplines("obe dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterWave17Factories.spiritSummoningChamber("101849"));

        add(cards, CardBuilder.create("101850")
                        .name("Spirit's Touch")
                        .type("Reaction")
                        .disciplines("aus")
                        .combatEffect(CombatEffectDefinition.builder("101850:maneuver")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spirit's Touch"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spirit's Touch")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101850:maneuver")))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CombatWave23Factories.spiritualGuidance("101851"));
    }

    /**
     * Registers part 2 of LibraryCardsSmToSz (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CombatCardFactories.spiritualIntervention("101852"));

        add(cards, RetainerWave25Factories.spiritualProtector("101853"));

        add(cards, CardBuilder.create("102297")
                                        .name("Split the Veil")
                                        .type("Action")
                                        .clan("Hecata")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                2);
                                                                                                game.reconcile();
                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                "entered play with 2 counters");
                                                                                        })))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102297:burn_counter")
                                                        .name("Split the Veil: Burn 1 Counter")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject instanceof PlayerView player
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && player.id().equals(provider.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                        && !player.isUsedInRound("102297:2"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                card.markUsedThisTurn();
                                                                if (!player.isUsedInRound("102297:1")) {
                                                                        player.markUsedInRound("102297:1");
                                                                } else {
                                                                        player.markUsedInRound("102297:2");
                                                                }
                                                                int remaining = Math.max(0,
                                                                                card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                                - 1);
                                                                card.set(Attributes.COUNTERS, remaining);
                                                                if (remaining == 0) {
                                                                        card.burn(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                        boolean hasTarget = player.ashHeap().stream()
                                                                                        .anyMatch(v -> v.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(
                                                                                                                                                        c))
                                                                                                        .orElse(false));
                                                                        if (hasTarget) {
                                                                                StandardGameActions.openFollowUpPrompt(
                                                                                                game,
                                                                                                StandardGameActions.SPLIT_THE_VEIL_RESURRECT,
                                                                                                player.id(),
                                                                                                player.id(),
                                                                                                null);
                                                                        }
                                                                }
                                                        }))));

        add(cards, ModifierReactionWave11Factories.spoilsOfWar("101854"));

        add(cards, MasterCardFactories.spontaneousPower("101855"));

        add(cards, CardBuilder.create("101856")
                        .name("Sport Bike")
                        .type("Equipment")
                        .vehicle()
                        .poolCost(1)
                        .attributeEffect(Attributes.INTERCEPT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(readyWithPool(1), notHasAttachedCard("101856")))));

        add(cards, CardBuilder.create("101857")
                        .name("Spying Mission")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .burnAttachedForTargetBleedBonus(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Spying Mission"))
                                .assignable(vampireWith("obf"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach(StandardGameActions::applySpyingMissionDivert))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReady(),
                                        isBleedAction(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(a -> a.bleedAmount() > 0)
                                                .orElse(false)))));

        add(cards, CardBuilder.create("101858")
                        .name("Squirrel Balance")
                        .type("Action Modifier")
                        .disciplines("spi cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("cel"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("spi"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("spi"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, MasterWave17Factories.stPatricksCathedralNewYork("102390"));

        add(cards, CardBuilder.create("101859")
                        .name("Staredown")
                        .type("Combat")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.dodgeStrikeEffect("101859:inf"))
                                .assignable(vampireWith("pre")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101859:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101859:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWithSuperior("pre"))));

        add(cards, CardBuilder.create("101860")
                        .name("Starshell Grenade Launcher")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CombatCardFactories.starvationOfMarena("101861"));

        add(cards, CardBuilder.create("101862")
                                        .name("Static Virtue")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

        add(cards, CardBuilder.create("101863")
                                        .name("The Status Perfectus")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101864")
                        .name("Steadfastness")
                        .type("Reaction")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Steadfastness"))
                                .assignable(vampireWith("for"))
                                .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Steadfastness"))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101865")
                                        .name("Steal the Mind")
                                        .type("Action")
                                        .disciplines("myt dom")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("myt"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("myt"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101866")
                                        .name("Stealing Years")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave11Factories.stealthRitus("101867"));

        add(cards, MasterWave17Factories.steamTunnels("101868"));

        add(cards, CombatWave19Factories.steelyTenacity("101869"));

        add(cards, CardBuilder.create("101870")
                        .name("Stiff Contempt")
                        .type("Action Modifier")
                        .clan("Samedi")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Samedi"))
                                .usable(isReady())));

        add(cards, CombatWave9Factories.stillTheMortalFlesh("101871"));

        add(cards, CardBuilder.create("101872")
                        .name("Stolen Police Cruiser")
                        .type("Equipment")
                        .vehicle()
                        .subtype("Vehicle")
                        .actionModifier(LibraryActionModifiers.stolenPoliceCruiserModifier())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.optionalCard()
                                                        .map(c -> "Vehicle".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                                        .orElse(false)))))
                        .providedGameAction(GameActionDefinitionBuilder.create("101872:burn")
                                .name("Stolen Police Cruiser: Burn Vehicle")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .variablePoolCost((game, action) -> 1)
                                        .resolveAction((game, action) -> action.sourceCard()
                                                .filter(net.vekn.vtes.views.View::isInPlay)
                                                .ifPresent(cruiser -> {
                                                    net.vekn.vtes.views.View host = cruiser.attachedToId()
                                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                            .orElse(null);
                                                    StandardGameActions.burnPermanentToAshHeap(game, cruiser);
                                                    if (host != null && host.isInPlay()
                                                            && hasSect(Sect.ANARCH).test(game, host)) {
                                                        host.set(Attributes.LOCKED, true);
                                                        host.set(Attributes.STUN_COUNTERS,
                                                                host.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                                                    }
                                                    game.reconcile();
                                                })))
                                .assignable(isVampire())
                                .usable(readyWithPool(1))
                                .usable(providerInPlay())));

        add(cards, AllyRetainerFactories.stoneDog("101873"));

        add(cards, CombatCardFactories.stoneQuills("101874"));

        add(cards, CardBuilder.create("101875")
                        .name("Stone Travel")
                        .type("Action Modifier")
                        .disciplines("myt obt")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obt"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("myt"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("myt"))
                                .usable(isReady())));

        add(cards, CombatUtilityFactories.stonestrength("101876"));

        add(cards, CardBuilder.create("101877")
                                        .name("Storage Annex")
                                        .type("Master")
                                        .location()
                                        .gameAction(StandardGameActions.storageAnnexPlay())
                                        .providedGameAction(StandardGameActions.storageAnnexExchange()));

        add(cards, CardBuilder.create("101878")
                                        .name("Storm Sewers")
                                        .type("Master")
                                        .location()
                                        .clan("Nosferatu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Nosferatu"))));

        add(cards, CardBuilder.create("101879")
                                        .name("Strained Vitae Supply")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101880")
                        .name("Strange Day")
                        .type("Action Modifier")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, MasterWave17Factories.theStrangerAmongUs("101881"));

        add(cards, CombatWave15Factories.streetCred("101882"));

        add(cards, CombatUtilityFactories.strengthOfTheBear("101883"));

        add(cards, CardBuilder.create("101884")
                                        .name("Striga")
                                        .type("Master")
                                        .trifle()
                                        .disciplineMasterEffects("str")
                                        .gameAction(StandardGameActions.disciplineMaster("str")));

        add(cards, CombatWave23Factories.strikeAtTheTrueFlesh("101885"));

        add(cards, CardBuilder.create("101886")
                        .name("Strike with Conviction")
                        .type("Conviction")
                        .gameAction(convictionAttachAction("101886", "Put Strike with Conviction on Imbued"))
                        .providedGameAction(GameActionDefinitionBuilder.create("101886:combat")
                                .name("Strike with Conviction: Burn for +1 Strike Damage")
                                .combat(CombatEffectDefinition.builder("101886:combat")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "101886:hand_bonus", 1, DamageType.NORMAL, false, false, false))
                                        .build())
                                .assignable(isImbued())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                        && game.view().currentCombat()
                                                .filter(c -> c.isCombatant(subject.id()))
                                                .map(c -> game.getView(c.opposingMinionId(subject.id())))
                                                .map(opp -> !isImbued().test(game, opp))
                                                .orElse(false))
                                .evaluate((game, av) -> {
                                    av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                                    game.reconcile();
                                }))
                        .providedGameAction(GameActionDefinitionBuilder.create("101886:bleed")
                                .name("Strike with Conviction: Bleed at +1")
                                .action(ActionDefinition.builder("101886:bleed")
                                        .bleed(1)
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            action.sourceCard().ifPresent(
                                                    card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                            StandardGameActions.resolveBleedAction(game, action);
                                            game.reconcile();
                                        }))
                                .assignable(isImbued())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                        && inPhase(Phase.MINION).test(game, subject)
                                        && isActivePlayer().test(game, subject)
                                        && isReadyAndUnlocked().test(game, subject)
                                        && game.view().currentAction().isEmpty()
                                        && game.view().currentCombat().isEmpty())));

        add(cards, ReactionWave24Factories.strix("101887"));

        add(cards, CombatWave23Factories.stuntCycle("101888"));

        add(cards, CombatWave23Factories.stutterStep("101889"));

        add(cards, CardBuilder.create("102282")
                        .name("Stygian Shroud")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Stygian Shroud",
                                                StandardGameActions.currentBlockAttemptActive()))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> {
                                            effect.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                            action.blockingMinion().ifPresent(blocker -> {
                                                effect.set(Attributes.TARGET_MINION, blocker.id());
                                                action.failCurrentBlock();
                                            });
                                        })
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion()))));

        add(cards, CardBuilder.create("101890")
                                        .name("Subdued by the Blood")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "101891", "Submachine Gun", 4, 3, DamageType.NORMAL, true, false, false, 1));

        add(cards, CardBuilder.create("102341")
                        .name("Subversion")
                        .type("Action Modifier")
                        .path("Cathari")
                        .disciplines("cel pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("+1 stealth")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion"))
                                .assignable(allOf(vampireWithAny("cel", "pre"), hasPath("Cathari")))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("+1 bleed (limited)")
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                                .assignable(allOf(vampireWithAnySuperior("cel", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("+1 stealth and +1 bleed (limited)")
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion")
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                                .assignable(allOf(vampireWithAnySuperior("cel", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, AllyRetainerFactories.succubus("101892"));
    }

    /**
     * Registers part 3 of LibraryCardsSmToSz (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101893")
                                        .name("Succubus Club")
                                        .type("Master")
                                        .location()
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101894")
                        .name("Succulent Vitae")
                        .type("Action Modifier")
                        .disciplines("qui")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("qui"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("qui"))
                                .usable(isReady())));

        add(cards, ActionWave20Factories.sudarioRefraction("101895"));

        add(cards, CardBuilder.create("101896")
                                        .name("Sudden Reversal")
                                        .type("Master")
                                        .gameAction(StandardGameActions.suddenReversal()));

        add(cards, CardBuilder.create("101897")
                                        .name("Summon History")
                                        .type("Action")
                                        .disciplines("tem")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionWave16Factories.summonSoul("101898"));

        add(cards, ReactionWave24Factories.summonSpiritBeast("101899"));

        add(cards, EquipmentActionWave14Factories.summonTheAbyss("101900"));

        add(cards, ActionWave16Factories.summonTheSerpent("101901"));

        add(cards, CardBuilder.create("101902")
                                        .name("The Summoning")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101903")
                                        .name("Sunrise Service")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101904")
                                        .name("Sunset Strip, Hollywood")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101905")
                        .name("Superior Mettle")
                        .type("Combat")
                        .disciplines("for")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("101905:sup_ongoing")
                                .duration(CombatEffectDuration.COMBAT)
                                .preventionSpec(DamagePreventionSpec.builder("prevent_initial")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                        .bloodCost(1)
                                        .initialStrikeOnly(true)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101905:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                                .amount(Integer.MAX_VALUE)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .duration(CombatEffectDuration.STRIKE)
                                                .usage(CombatGrantUsage.UNLIMITED)
                                                .build()))
                                .assignable(vampireWith("for"))
                                .usable(allOf(canPayBlood(1), hasOpposingMinionDamage()))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101905:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                                .amount(Integer.MAX_VALUE)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .duration(CombatEffectDuration.STRIKE)
                                                .usage(CombatGrantUsage.UNLIMITED)
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                            CombatEffectView ongoing = CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId("101905:sup_ongoing")
                                                    .duration(CombatEffectDuration.COMBAT)
                                                    .usesRemaining(-1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(subjectId)
                                                    .sourceCardId(effect.sourceCardId().orElse(null))
                                                    .cardId("101905")
                                                    .build();
                                            combat.markRoundUsedAction(subjectId + ":" + ongoing.id() + ":prevent_initial");
                                            combat.reconcile();
                                        })))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        (game, subject) -> subject != null
                                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1,
                                        hasOpposingMinionDamage()))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, ReactionWave24Factories.supernaturalResistance("101906"));

        add(cards, CardBuilder.create("101907")
                        .name("Suppressing Fire")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101908")
                        .name("Surge")
                        .type("Power")
                        .disciplines("ven")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("ven"))
                                .usable(canPayConviction(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("ven"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, ModifierReactionFactories.surpriseInfluence("101909"));

        add(cards, AllyRetainerFactories.survivalist("101910"));

        add(cards, ActionWave16Factories.suspensionOfDisbelief("101911"));

        add(cards, MasterWave12Factories.svadharma("101912"));

        add(cards, CardBuilder.create("101913")
                        .name("Swallowed by the Night")
                        .type("Action Modifier / Combat")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Swallowed by the Night"))
                                .assignable(vampireWith("obf"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101913:maneuver")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("obf"))));

        add(cards, RetainerWave25Factories.swarm("101914"));

        add(cards, PoliticalWave22Factories.sweeper("101915"));

        add(cards, CardBuilder.create("102342")
                        .name("Swift Cover")
                        .type("Action Modifier / Combat")
                        .path("Cathari")
                        .disciplines("cel obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102342:dodge")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102342:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(allOf(vampireWithAny("cel", "obf"), hasPath("Cathari"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Swift Cover"))
                                .assignable(allOf(vampireWithAnySuperior("cel", "obf"), hasPath("Cathari")))
                                .usable(isReady())));

        add(cards, ModifierReactionWave11Factories.swiftnessOfTheStag("101916"));

        add(cards, MasterCardFactories.swissCut("101917"));

        add(cards, CombatWave9Factories.swoop("101918"));

        add(cards, EquipmentCardFactories.swordOfJudgment("101919"));

        add(cards, CardBuilder.create("101920")
                        .name("Sword of Nuln")
                        .type("Equipment")
                        .clan("Tremere")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102261")
                        .name("Sword of the Archangel")
                        .type("Equipment")
                        .clan("Salubri")
                        .poolCost(2)
                        .unique()
                        .weapon(WeaponDefinition.builder(
                                StrikeDefinition.builder("102261:strike", StrikeKind.WEAPON_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .bonusDamage(1)
                                        .damageType(DamageType.AGGRAVATED)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                            if (amount <= 0) {
                                                return;
                                            }
                                            combat.set(Attributes.SWORD_ARCHANGEL_STRUCK_BY, striker.id());
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                                    .sourceKind(DamageSourceKind.MINION)
                                                    .sourceEntityId(striker.id())
                                                    .sourceCardId("102261")
                                                    .damageType(DamageType.AGGRAVATED)
                                                    .initialAmount(amount)
                                                    .build());
                                        })
                                        .build())
                                .weaponType(WeaponDefinition.WeaponType.MELEE))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(vampireOfClan("Salubri"))
                                .usable(readyWithPool(2)))
                        .providedGameAction(GameActionDefinitionBuilder.create("102261:cancel_grapple_or_aim")
                                .name("Sword of the Archangel: Cancel Grapple or Aim Card")
                                .use()
                                .assignable(vampireOfClan("Salubri"))
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null
                                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                            || !canPayBlood(1).test(game, subject)) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || !combat.isCombatant(subject.id())
                                            || provider.isUsedInCombat("cancel")) {
                                        return false;
                                    }
                                    GameActionView currentGa = game.view().currentGameAction().orElse(null);
                                    if (currentGa == null) {
                                        return false;
                                    }
                                    UUID oppId = combat.opposingMinionId(subject.id());
                                    if (!oppId.equals(currentGa.subjectId().orElse(null))) {
                                        return false;
                                    }
                                    return currentGa.provider()
                                            .flatMap(View::optionalCard)
                                            .map(c -> c.isGrapple() || c.isAim())
                                            .orElse(false);
                                })
                                .evaluate((game, actionView) -> {
                                    actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    actionView.provider().ifPresent(p -> p.markUsedInCombat("cancel"));
                                    actionView.cancelParent();
                                })));

        add(cards, CombatWave23Factories.swordOfTheRighteous("101921"));

        add(cards, CardBuilder.create("101922")
                        .name("Sword of Troile")
                        .type("Equipment")
                        .clan("Brujah")
                        .poolCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Brujah"))
                                .usable(readyWithPool(3))));

        add(cards, CombatWave19Factories.sympatheticAgony("101923"));

        add(cards, CardBuilder.create("102360")
                                        .name("Szlachta Assistant")
                                        .type("Retainer")
                                        .subtype("Ghoul")
                                        .clan("Tzimisce")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102360:reduce_cost")
                                                        .name("Szlachta Assistant: Reduce Ghoul Ally Cost (-2)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())
                                                                                || game.view().currentWindow() != GameWindow.PAY_COST) {
                                                                        return false;
                                                                }
                                                                GameActionView payCost = CardCostCalculator
                                                                                .findActivePayCostView(game).orElse(null);
                                                                if (payCost == null) {
                                                                        return false;
                                                                }
                                                                UUID employerId = provider.attachedToId().orElse(null);
                                                                UUID payingMinionId = payCost
                                                                                .optionalId(Attributes.COST_PAYING_MINION)
                                                                                .orElse(null);
                                                                if (employerId == null || !employerId.equals(payingMinionId)) {
                                                                        return false;
                                                                }
                                                                Card sourceCard = payCost
                                                                                .optionalId(Attributes.COST_SOURCE_CARD)
                                                                                .map(game::getView)
                                                                                .flatMap(View::optionalCard)
                                                                                .orElse(null);
                                                                if (sourceCard == null || !sourceCard.isAlly()
                                                                                || !"Ghoul".equalsIgnoreCase(
                                                                                                sourceCard.get(Card.SUBTYPE))
                                                                                || !"Tzimisce".equalsIgnoreCase(
                                                                                                sourceCard.get(Card.CLAN))) {
                                                                        return false;
                                                                }
                                                                return payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING,
                                                                                0) > 0
                                                                                || payCost.optionalInteger(
                                                                                                Attributes.POOL_COST_REMAINING,
                                                                                                0) > 0;
                                                        })
                                                        .evaluate((game, av) -> {
                                                                View provider = av.provider().orElse(null);
                                                                GameActionView payCost = CardCostCalculator
                                                                                .findActivePayCostView(game).orElse(null);
                                                                if (!(provider instanceof CardView cv) || payCost == null) {
                                                                        return;
                                                                }
                                                                int remBlood = payCost.optionalInteger(
                                                                                Attributes.BLOOD_COST_REMAINING, 0);
                                                                int remPool = payCost.optionalInteger(
                                                                                Attributes.POOL_COST_REMAINING, 0);
                                                                int reduceBlood = Math.min(2, remBlood);
                                                                int reducePool = Math.min(2 - reduceBlood, remPool);
                                                                cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                                cv.moveTo(Region.ASH_HEAP);
                                                                CardCostCalculator.reduceRemainingCost(game, reduceBlood,
                                                                                reducePool);
                                                        })));

        add(cards, CardBuilder.create("102361")
                                        .name("Szlachta Bodyguard")
                                        .type("Retainer")
                                        .subtype("Ghoul")
                                        .clan("Tzimisce")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102361:prevent")
                                                        .name("Szlachta Bodyguard: Lock to Prevent 1 Damage")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalBoolean(Attributes.LOCKED,
                                                                                                false)
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                UUID employerId = provider.attachedToId().orElse(null);
                                                                return employerId != null && game.view().currentCombat()
                                                                                .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION)
                                                                                .map(c -> c.pendingDamagePackets().stream()
                                                                                                .anyMatch(p -> p.remaining() > 0
                                                                                                                && !p.unpreventable()
                                                                                                                && employerId.equals(
                                                                                                                                p.targetMinionId())))
                                                                                .orElse(false);
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                UUID employerId = provider.attachedToId().orElse(null);
                                                                if (employerId == null) {
                                                                        return;
                                                                }
                                                                game.view().currentCombat().ifPresent(combat -> {
                                                                        DamagePacket targetPkt = combat.pendingDamagePackets()
                                                                                        .stream()
                                                                                        .filter(p -> p.remaining() > 0
                                                                                                        && !p.unpreventable()
                                                                                                        && employerId.equals(p
                                                                                                                        .targetMinionId()))
                                                                                        .findFirst()
                                                                                        .orElse(null);
                                                                        if (targetPkt != null) {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                combat.applyExternalPrevention(
                                                                                                targetPkt.packetId(), 1);
                                                                        }
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102361:fail_action")
                                                        .name("Szlachta Bodyguard: Burn to Fail Directed Action")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                return game.view().currentAction()
                                                                                .filter(ActionView::isDirected)
                                                                                .filter(a -> {
                                                                                        ActionState st = a.state();
                                                                                        return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                                                                        || st == ActionState.MODIFY_ACTION
                                                                                                        || st == ActionState.SELECT_BLOCKERS
                                                                                                        || st == ActionState.BLOCK_ATTEMPT
                                                                                                        || st == ActionState.BLOCKS_DECLINED;
                                                                                })
                                                                                .filter(a -> a.targetMinion()
                                                                                                .map(tm -> subject.id().equals(
                                                                                                                tm.controllerId()))
                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        })
                                                        .evaluate((game, av) -> {
                                                                View provider = av.provider().orElse(null);
                                                                if (!(provider instanceof CardView cv)) {
                                                                        return;
                                                                }
                                                                cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                                cv.moveTo(Region.ASH_HEAP);
                                                                game.view().currentAction().ifPresent(ActionView::failAction);
                                                        })));
    }
}
