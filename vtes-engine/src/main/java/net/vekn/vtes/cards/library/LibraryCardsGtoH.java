package net.vekn.vtes.cards.library;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionResolutionEffect;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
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
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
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
 * Library cards sorted G–H (ignoring leading "The ").
 */
public final class LibraryCardsGtoH {

    private LibraryCardsGtoH() {
    }

    /**
     * Registers part 1 of LibraryCardsGtoH (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100798")
                                        .name("Galaric's Legacy")
                                        .type("Master")
                                        .makesAnarch()
                                        .trifle()
                                        .attributeEffect(Attributes.SECT, Sect.ANARCH)
                                        .gameAction(StandardGameActions.galaricsLegacyMaster()));

        add(cards, CardBuilder.create("100799")
                                        .name("Gambit Accepted")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100800")
                                        .name("Game of Malkav")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))
                                                        .evaluate(StandardGameActions::resolveGameOfMalkav)));

        add(cards, CardBuilder.create("100801")
                                        .name("Games of Instinct")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100802")
                        .name("Gang Tactics")
                        .type("Action Modifier")
                        .clan("Nosferatu antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Nosferatu antitribu"))
                                .usable(isReady())));

        add(cards, MasterWave12Factories.gangTerritory("100803"));

        add(cards, CardBuilder.create("100804")
                                        .name("Gangrel Atavism")
                                        .type("Master")
                                        .attributeEffect(Attributes.BLEED_AMOUNT, -1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(existsViewMatching(allOf(
                                                                        isVampire(),
                                                                        hasClan("Gangrel"),
                                                                        anyOf(isReady(), isInTorpor()))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Gangrel"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, MasterWave21Factories.gangrelConspiracy("100805"));

        add(cards, PoliticalCardFactories.clanJusticar("100806", "Gangrel"));

        add(cards, CardBuilder.create("100807")
                                        .name("Gangrel Revel")
                                        .type("Master")
                                        .unique()
                                        .clan("Gangrel")
                                        .poolCost(1)
                                        .combatModifier(LibraryActionModifiers.gangrelRevelStrength())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Gangrel")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100807:burn")
                                                        .name("Gangrel Revel: Burn")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(allOf(isMinion(), hasNotClan("Ravnos")))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, AllyRetainerFactories.gargoyleSlave("100808"));

        add(cards, CardBuilder.create("100809")
                                        .name("Garibaldi-Meucci Museum")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100809:exchange")
                                                        .name("Garibaldi-Meucci Museum: Exchange Hand Card for Anarch Card in Ash Heap")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalBoolean(Attributes.LOCKED,
                                                                                                false)
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())
                                                                                || !subject.id().equals(
                                                                                                game.view().activePlayerId())
                                                                                || game.view().phase() != Phase.UNLOCK
                                                                                || !canPayPool(1).test(game, subject)) {
                                                                        return false;
                                                                }
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                return !ctrl.hand().isEmpty()
                                                                                && ctrl.ashHeap().stream().anyMatch(
                                                                                                StandardGameActions::requiresAnarch);
                                                        })
                                                        .argument(StandardGameActions.handCardArgument(Attributes.SOURCE_CARD))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.ASH_HEAP)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(p -> av.game().view().player(
                                                                                                        p.controllerId())
                                                                                                        .ashHeap().stream()
                                                                                                        .filter(StandardGameActions::requiresAnarch)
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                provider.set(Attributes.LOCKED, true);
                                                                StandardGameActions.payPool(game, ctrl, 1);
                                                                View handCard = game.getView(
                                                                                av.mandatoryId(Attributes.SOURCE_CARD));
                                                                View ashCard = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_CARD));
                                                                handCard.set(Attributes.INDEX, ctrl.ashHeap().size());
                                                                handCard.moveTo(Region.ASH_HEAP);
                                                                ashCard.set(Attributes.INDEX, ctrl.hand().size());
                                                                ashCard.moveTo(Region.HAND);
                                                                ctrl.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100809:end_combat")
                                                        .name("Garibaldi-Meucci Museum: End Anarch Combat")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalBoolean(Attributes.LOCKED,
                                                                                                false)
                                                                                || subject == null
                                                                                || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                if (combat == null
                                                                                || combat.step() != CombatStep.BEFORE_RANGE) {
                                                                        return false;
                                                                }
                                                                View acting = combat.actingMinion();
                                                                View defending = combat.defendingMinion();
                                                                boolean bothAnarchs = hasSect(Sect.ANARCH).test(game, acting)
                                                                                && hasSect(Sect.ANARCH).test(game, defending);
                                                                boolean controlsOne = provider.controllerId()
                                                                                .equals(acting.controllerId())
                                                                                || provider.controllerId().equals(
                                                                                                defending.controllerId());
                                                                return bothAnarchs && controlsOne;
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                provider.set(Attributes.LOCKED, true);
                                                                game.view().currentCombat()
                                                                                .ifPresent(CombatView::enterEndOfCombat);
                                                        }))));

        add(cards, CardBuilder.create("100810")
                        .name("Garrote")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentCardFactories.fixedCloseWeapon(
                        "100811", "Gas-Powered Chainsaw", 1, 3, DamageType.NORMAL, true, true));

        add(cards, CardBuilder.create("102290")
                                        .name("The Gate of Acheron")
                                        .type("Action")
                                        .clan("Hecata")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                1);
                                                                                                game.checkContest(card);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(isReadyAndUnlocked()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102290:unlock_counter")
                                                        .name("The Gate of Acheron: Add 1 Counter")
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
                                                                        && activePlayer.id().equals(provider.controllerId()))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                card.set(Attributes.COUNTERS,
                                                                                                card.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) + 1);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102290:resolve_unlock")
                                                        .name("The Gate of Acheron: Remove Ash Heap Cards / Burn Pool")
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
                                                                        && activePlayer.id()
                                                                                        .equals(game.view().player(
                                                                                                        provider.controllerId())
                                                                                                        .preyId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(0)
                                                                        .max(av -> {
                                                                                PlayerView activePlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                int counters = av.provider()
                                                                                                .map(c -> c.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0))
                                                                                                .orElse(0);
                                                                                int libAshCount = (int) av.game().views()
                                                                                                .filter(v -> activePlayer.id()
                                                                                                                .equals(v.optionalId(
                                                                                                                                Attributes.OWNER)
                                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.ASH_HEAP
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> !c.isCrypt())
                                                                                                                                .orElse(false))
                                                                                                .count();
                                                                                return Math.min(counters, libAshCount);
                                                                        })
                                                                        .split(
                                                                                        av -> av.provider()
                                                                                                        .map(c -> c.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0))
                                                                                                        .orElse(0),
                                                                                        "pool",
                                                                                        "cards")
                                                                        .unit("ash heap library cards to remove")
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView activePlayer = game.view().player(
                                                                                                actionView.controllerId());
                                                                                int counters = card.optionalInteger(
                                                                                                Attributes.COUNTERS, 0);
                                                                                if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                        return;
                                                                                }
                                                                                card.markUsedThisTurn();
                                                                                int chosenRemove = actionView.optionalInteger(
                                                                                                Attributes.AMOUNT, 0);
                                                                                List<View> libraryAshHeap = new ArrayList<>(game
                                                                                                .views()
                                                                                                .filter(v -> activePlayer.id()
                                                                                                                .equals(v.optionalId(
                                                                                                                                Attributes.OWNER)
                                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.ASH_HEAP
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> !c.isCrypt())
                                                                                                                                .orElse(false))
                                                                                                .toList());
                                                                                int actualRemove = Math.min(
                                                                                                Math.max(0, chosenRemove),
                                                                                                Math.min(counters,
                                                                                                                libraryAshHeap.size()));
                                                                                for (int i = 0; i < actualRemove; i++) {
                                                                                        int idx = ThreadLocalRandom.current()
                                                                                                        .nextInt(libraryAshHeap
                                                                                                                        .size());
                                                                                        View chosen = libraryAshHeap
                                                                                                        .remove(idx);
                                                                                        chosen.moveTo(Region.REMOVED);
                                                                                }
                                                                                int poolToBurn = counters - actualRemove;
                                                                                if (poolToBurn > 0) {
                                                                                        StandardGameActions.payPool(game,
                                                                                                        activePlayer,
                                                                                                        poolToBurn);
                                                                                }
                                                                                activePlayer.reconcile();
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102290:add_counter")
                                                        .name("The Gate of Acheron: Add 1 Counter")
                                                        .action(ActionDefinition.builder("102290:add_counter")
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested())
                                                                                        .ifPresent(card -> card.set(
                                                                                                        Attributes.COUNTERS,
                                                                                                        card.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0)
                                                                                                                        + 1))))
                                                        .assignable(allOf(vampireOfClan("Hecata"), hasMinCapacity(4)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && isReadyAndUnlocked().test(game, subject)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102290:burn")
                                                        .name("The Gate of Acheron: Burn")
                                                        .action(ActionDefinition.builder("102290:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card.burn(
                                                                                                        Region.ASH_HEAP))))
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("100812")
                                        .name("Gather")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(1))));

        add(cards, ActionWave16Factories.gearUp("100813"));

        add(cards, CombatWave23Factories.geminisMirror("100814"));

        add(cards, ReactionWave25Factories.gestalt("100815"));

        add(cards, CardBuilder.create("100816")
                                        .name("Ghost-Eater")
                                        .type("Action")
                                        .clan("Harbinger of Skulls")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Harbinger of Skulls"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, RetainerWave25Factories.ghoulEscort("100817"));

        add(cards, RetainerWave25Factories.ghoulMessenger("100818"));

        add(cards, RetainerWave25Factories.ghoulRetainer("100819"));

        add(cards, CardBuilder.create("100820")
                        .name("Ghouled")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100821")
                                        .name("Ghouled Street Thug")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .clan("Pander")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Pander"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100822")
                                        .name("The Ghouls of Plaza Morer\u00eda")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100823")
                                        .name("Gianna di Canneto")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100824")
                                        .name("Giant's Blood")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable((game, subject) -> game != null
                                                                        && !game.view().optionalBoolean(
                                                                                        Attributes.GIANTS_BLOOD_PLAYED,
                                                                                        false)
                                                                        && game.views().anyMatch(
                                                                                        v -> isVampire().test(
                                                                                                        game, v)
                                                                                                        && anyOf(isReady(),
                                                                                                                        inRegion(Region.TORPOR))
                                                                                                                        .test(game, v)))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> anyOf(isReady(),
                                                                                                        inRegion(Region.TORPOR))
                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                game.view().set(Attributes.GIANTS_BLOOD_PLAYED, true);
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                int cap = target.integerValue(Attributes.CAPACITY, 0).value();
                                                                int before = target.optionalInteger(Attributes.BLOOD, 0);
                                                                int gained = Math.max(0, cap - before);
                                                                if (gained > 0) {
                                                                        target.set(Attributes.BLOOD, cap);
                                                                        String name = target.optionalCard().map(Card::name)
                                                                                        .orElse("Vampire");
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        name + " gained " + gained
                                                                                                        + " blood (full capacity)");
                                                                }
                                                        })));

        add(cards, CardBuilder.create("100825")
                        .name("Gift of Bellona")
                        .type("Action Modifier")
                        .disciplines("val aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("aus"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("val"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("val"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100826")
                                        .name("Gift of Experience")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .argument(StandardGameActions
                                                                        .controlledUnlockedUnmergedVampireArgument(
                                                                                        Attributes.TARGET_MINION))
                                                        .usable(controlsMinionMatching(allOf(
                                                                        isVampire(),
                                                                        not(isLocked()),
                                                                        not(isMerged()))))
                                                        .evaluate(StandardGameActions::resolveGiftOfExperience)));

        add(cards, CardBuilder.create("100827")
                                        .name("Gift of Proteus")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave25Factories.giftOfSleep("100828"));

        add(cards, CardBuilder.create("102325")
                        .name("Gifts From Hereafter")
                        .type("Action Modifier")
                        .path("Death and the Soul")
                        .disciplines("dom obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Gifts From Hereafter"))
                                .assignable(allOf(vampireWithAny("dom", "obl"), hasPath("Death and the Soul")))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        isBleedAction(),
                                        not(isActingMinion()),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentAction()
                                                        .flatMap(net.vekn.vtes.views.ActionView::actingMinion)
                                                        .filter(ally -> subject.controllerId().equals(ally.controllerId()))
                                                        .flatMap(View::optionalCard)
                                                        .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                                                        .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Gifts From Hereafter")
                                        .resolutionEffect(new net.vekn.vtes.effects.ActionResolutionEffect(
                                                net.vekn.vtes.enums.ActionResolutionTiming.ALWAYS,
                                                (game, action, effect) -> effect.subject()
                                                        .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                        .ifPresent(vamp -> action.actingMinion()
                                                                .filter(ally -> ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                                                .ifPresent(ally -> StandardGameActions.openFollowUpPrompt(
                                                                        game,
                                                                        StandardGameActions.GIFTS_FROM_HEREAFTER_UNLOCK,
                                                                        vamp.controllerId(),
                                                                        vamp.id(),
                                                                        action.id(),
                                                                        java.util.Map.of(Attributes.TARGET_MINION, ally.id().toString())))))))
                                .assignable(allOf(vampireWithAnySuperior("dom", "obl"), hasPath("Death and the Soul")))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        isBleedAction(),
                                        not(isActingMinion()),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentAction()
                                                        .flatMap(net.vekn.vtes.views.ActionView::actingMinion)
                                                        .filter(ally -> subject.controllerId().equals(ally.controllerId()))
                                                        .flatMap(View::optionalCard)
                                                        .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                                                        .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave22Factories.giovanniAcceptance("100829"));

        add(cards, MasterWave21Factories.giovanniDiscrimination("100830"));

        add(cards, MasterWave17Factories.girdMinions("100831"));

        add(cards, CardBuilder.create("100832")
                                        .name("Giulia Giovanni Abruzzina")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Giovanni")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, AllyRetainerFactories.giuseppeGravedigger("100833"));

        add(cards, CardBuilder.create("100834")
                        .name("Glancing Blow")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(isMinion())
                                .usable(hasOpposingMinionDamage())));

        add(cards, ModifierReactionWave18Factories.glareOfLies("100835"));

        add(cards, CombatWave19Factories.glaserRounds("100836"));

        add(cards, CardBuilder.create("100837")
                                        .name("Glass Walker Pact")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Giovanni")))));

        add(cards, CombatUtilityFactories.gleamOfRedEyes("100838"));

        add(cards, MasterWave12Factories.glutton("100839"));

        add(cards, EquipmentActionWave14Factories.goAnarch("100840"));
    }

    /**
     * Registers part 2 of LibraryCardsGtoH (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102355")
                        .name("Go-getter")
                        .type("Action Modifier")
                        .clan("Ravnos")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Go-getter"))
                                .assignable(allOf(vampireWith("obf"), hasClan("Ravnos")))
                                .usable(allOf(isReady(), not(isBleedAction()))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableAfterBlocking()
                                        .onAttach(StandardGameActions::applyGoGetterContinue))
                                .assignable(allOf(vampireWithSuperior("obf"), hasClan("Ravnos")))
                                .usable(allOf(isReady(), not(isBleedAction()), canPayBlood(1)))));

        add(cards, CardBuilder.create("100841")
                                        .name("Goblinism")
                                        .type("Action")
                                        .disciplines("myt pot")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pot"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("myt"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("myt"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100842")
                                        .name("Golconda: Inner Peace")
                                        .type("Master")
                                        .gameAction(StandardGameActions.golcondaPlay()));

        add(cards, MasterWave12Factories.goodnightSweetPrince("100843"));

        add(cards, CardBuilder.create("100844")
                                        .name("Goth Band")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Toreador antitribu")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Toreador antitribu"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100845")
                                        .name("Govern the Unaligned")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                resolveBleedAction(game, action);
                                                                        }))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                addBloodToUncontrolledTarget(action, 3);
                                                                        }))
                                                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD))
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

        add(cards, CardBuilder.create("100846")
                                        .name("Gramle")
                                        .type("Action")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100847")
                        .name("Gran Madre di Dio, Italy")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100848")
                                        .name("Grand Temple of Set")
                                        .type("Master")
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Ministry")))));

        add(cards, CardBuilder.create("100849")
                        .name("The Grandest Trick")
                        .type("Action Modifier")
                        .clan("Kiasyd")
                        .bloodCost(2)
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Kiasyd"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CombatWave19Factories.graspOfThePython("100850"));

        add(cards, CardBuilder.create("100851")
                                        .name("Grasp the Ghostly")
                                        .type("Action")
                                        .disciplines("nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102326")
                                        .name("Gravebound Drone")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Zombie")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .disciplines("obl")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(allOf(vampireWith("obl"), hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(
                                                                vampireWithSuperior("obl"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102326:prevent")
                                                        .name("Gravebound Drone: Burn 1 Life to Prevent 1 Damage to Another Copy")
                                                        .combat(CombatEffectDefinition.builder("102326:prevent_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                        .amount(1)
                                                                                        .allowedTypes(DamageType.NORMAL,
                                                                                                        DamageType.AGGRAVATED)
                                                                                        .allowedSources(
                                                                                                        DamageSourceKind.MINION,
                                                                                                        DamageSourceKind.RETAINER,
                                                                                                        DamageSourceKind.CARD)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && "102326".equals(subject
                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                        .orElse(null))
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.id().equals(subject.id())
                                                                        && provider.controllerId().equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                                                                int remaining = donor.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                if (remaining > 0) {
                                                                        donor.set(Attributes.LIFE, remaining);
                                                                } else {
                                                                        donor.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events.changeMinionRegion(
                                                                                        donor.id(), Region.ASH_HEAP,
                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102326:bleed")
                                                        .name("Gravebound Drone: Burn 1 Life from Another Copy for +1 Bleed")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                isActingMinion(),
                                                                isBleedAction(),
                                                                inActionState(
                                                                                        ActionState.DECLARED,
                                                                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        ActionState.MODIFY_ACTION,
                                                                                        ActionState.SELECT_BLOCKERS,
                                                                                        ActionState.BLOCK_ATTEMPT,
                                                                                        ActionState.BLOCKS_DECLINED),
                                                                (game, subject) -> subject != null
                                                                                        && "102326".equals(subject
                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                        .orElse(null))
                                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR
                                                                                                        .equalsIgnoreCase(subject
                                                                                                                        .effectLevel()
                                                                                                                        .orElse(""))))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.id().equals(subject.id())
                                                                        && provider.controllerId().equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                                                                int remaining = donor.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                if (remaining > 0) {
                                                                        donor.set(Attributes.LIFE, remaining);
                                                                } else {
                                                                        donor.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events.changeMinionRegion(
                                                                                        donor.id(), Region.ASH_HEAP,
                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.set(Attributes.BLEED_AMOUNT,
                                                                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                        "+1 bleed from Gravebound Drone");
                                                                });
                                                        }))));

        add(cards, CardBuilder.create("100852")
                                        .name("Graverobbing")
                                        .type("Action")
                                        .disciplines("dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                View target = action.targetMinion()
                                                                                                .orElse(null);
                                                                                if (target == null || target.optionalEnum(
                                                                                                Attributes.REGION, Region.class,
                                                                                                null) != Region.TORPOR) {
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "target no longer in torpor (fizzled)");
                                                                                        return;
                                                                                }
                                                                                UUID newCtrlId = action.actingPlayerId();
                                                                                target.set(Attributes.CONTROLLER, newCtrlId);
                                                                                for (View att : List.copyOf(
                                                                                                target.attachedViews())) {
                                                                                        att.set(Attributes.CONTROLLER,
                                                                                                        newCtrlId);
                                                                                }
                                                                                game.checkContest(target);
                                                                                game.reconcile();
                                                                                String vampName = target.optionalCard()
                                                                                                .map(Card::name)
                                                                                                .orElse("vampire");
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "stole " + vampName
                                                                                                                + " from torpor");
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> !av.controllerId().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWith("dom"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.TORPOR
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(
                                                                                                Attributes.FOLLOWUP_DONE,
                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                View target = action.targetMinion()
                                                                                                .orElse(null);
                                                                                if (target == null || target.optionalEnum(
                                                                                                Attributes.REGION, Region.class,
                                                                                                null) != Region.TORPOR) {
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "target no longer in torpor (fizzled)");
                                                                                        return;
                                                                                }
                                                                                UUID newCtrlId = action.actingPlayerId();
                                                                                target.set(Attributes.CONTROLLER, newCtrlId);
                                                                                for (View att : List.copyOf(
                                                                                                target.attachedViews())) {
                                                                                        att.set(Attributes.CONTROLLER,
                                                                                                        newCtrlId);
                                                                                }
                                                                                game.checkContest(target);
                                                                                game.reconcile();
                                                                                String vampName = target.optionalCard()
                                                                                                .map(Card::name)
                                                                                                .orElse("vampire");
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "stole " + vampName
                                                                                                                + " from torpor");
                                                                                action.actingMinion()
                                                                                                .filter(actor -> actor
                                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && actor.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) >= 2)
                                                                                                .ifPresent(actor -> StandardGameActions
                                                                                                                .openFollowUpPrompt(
                                                                                                                                game,
                                                                                                                                StandardGameActions.GRAVEROBBING_READY,
                                                                                                                                newCtrlId,
                                                                                                                                actor.id(),
                                                                                                                                action.id(),
                                                                                                                                Map.of(Attributes.TARGET_MINION,
                                                                                                                                                target.id().toString())));
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> !av.controllerId().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.TORPOR
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterWave17Factories.greatSymposium("100853"));

        add(cards, CardBuilder.create("100854")
                                        .name("Greater Curse")
                                        .type("Action")
                                        .disciplines("mal dai")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dai"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mal"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mal"))
                                                        .usable(readyWithBlood(1))));

        add(cards, AllyRetainerFactories.gregoryWinter("100855"));

        add(cards, ActionCardFactories.gremlins("100856"));

        add(cards, EquipmentCardFactories.grenadeWeapon(
                        "100857", "Grenade", 0, 3, DamageType.NORMAL, 1, DamageType.NORMAL));

        add(cards, CardBuilder.create("100858")
                                        .name("Grey Thorne")
                                        .type("Ally")
                                        .sect(Sect.ANARCH)
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.groaningCorpse("100859"));

        add(cards, CardBuilder.create("100860")
                                        .name("Grooming the Prot\u00e9g\u00e9")
                                        .type("Master")
                                        .gameAction(StandardGameActions.groomingTheProtegePlay()));

        add(cards, CombatWave23Factories.groundfighting("100861"));

        add(cards, CombatCardFactories.growingFury("100862"));

        add(cards, CardBuilder.create("100863")
                        .name("Guard Dogs")
                        .type("Reaction")
                        .disciplines("ani")
                        .combatEffect(CombatEffectDefinition.builder("100863:maneuver")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100863:maneuver")))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("100864")
                                        .name("Guard Duty")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.guardedRubrics("100865"));

        add(cards, CardBuilder.create("100866")
                                        .name("Guardian Angel")
                                        .type("Master")
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.guardianAngelBleedIntercept())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        controlsMinionMatching(allOf(isReady(), isVampire()))))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        isReady(), Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(host -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                host.attachView(card);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100866:prevent_damage")
                                                        .name("Guardian Angel: Prevent 1 Damage")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                UUID bearerId = provider.attachedToId().orElse(null);
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                if (bearerId == null || combat == null || combat
                                                                                .step() != CombatStep.DAMAGE_RESOLUTION) {
                                                                        return false;
                                                                }
                                                                if (combat.id().equals(provider.optionalId(
                                                                                Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID)
                                                                                .orElse(null))) {
                                                                        return false;
                                                                }
                                                                return combat.pendingDamagePackets().stream()
                                                                                .anyMatch(p -> p.remaining() > 0
                                                                                                && !p.unpreventable()
                                                                                                && bearerId.equals(p
                                                                                                                .targetMinionId()));
                                                        })
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                UUID bearerId = provider.attachedToId()
                                                                                                .orElse(null);
                                                                                CombatView combat = game.view().currentCombat()
                                                                                                .orElse(null);
                                                                                if (bearerId == null || combat == null) {
                                                                                        return;
                                                                                }
                                                                                DamagePacket pkt = combat.pendingDamagePackets()
                                                                                                .stream()
                                                                                                .filter(p -> p.remaining() > 0
                                                                                                                && !p.unpreventable()
                                                                                                                && bearerId.equals(
                                                                                                                                p.targetMinionId()))
                                                                                                .findFirst()
                                                                                                .orElse(null);
                                                                                if (pkt != null) {
                                                                                        provider.set(Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID,
                                                                                                        combat.id());
                                                                                        combat.applyExternalPrevention(
                                                                                                        pkt.packetId(), 1);
                                                                                }
                                                                        })))
                                        .trigger(TriggerDefinitionBuilder.create("100866:torpor_burn")
                                                        .name("Guardian Angel: Burn on Torpor")
                                                        .type(TriggerType.MINION_ENTER_TORPOR)
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .filter(View::isInPlay)
                                                                        .ifPresent(card -> card.burn(Region.ASH_HEAP)))
                                                        .build()));

        add(cards, CardBuilder.create("100867")
                                        .name("Guardian Ghoul")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(0)
                                        .clan("Tzimisce")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.guardianVigil("100868"));

        add(cards, CardBuilder.create("100869")
                                        .name("Guide and Mentor")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100870")
                                        .name("Guinea-Bissau Carnival")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardFactories.gurchonHall("100871"));

        add(cards, CardBuilder.create("100872")
                                        .name("Guru")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, ModifierReactionWave11Factories.theGuruhiAreTheLand("100873"));

        add(cards, ModifierReactionWave25Factories.kholo("100874", "Guruhi Kholo", "Guruhi"));

        add(cards, AllyRetainerFactories.gypsies("100875"));

        add(cards, CardBuilder.create("100876")
                                        .name("Hackerspace")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ModifierReactionFactories.hagsWrinkles("100877"));

        add(cards, CombatWave9Factories.halitoNegro("102381"));

        add(cards, ModifierReactionWave25Factories.hallOfHadesCourt("100878"));

        add(cards, CombatWave15Factories.hallOfMirrors("100879"));

        add(cards, MasterWave17Factories.handContract("100880"));

        add(cards, PoliticalWave13Factories.handIntervention("100881"));

        add(cards, EquipmentActionWave14Factories.handOfConrad("100882"));
    }

    /**
     * Registers part 3 of LibraryCardsGtoH (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100883")
                                        .name("Hanging Fermata")
                                        .type("Master")
                                        .clan("Daughter of Cacophony")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Daughter of Cacophony"))));

        add(cards, MasterWave17Factories.haqimsLawJudgment("100884"));

        add(cards, EquipmentActionWave14Factories.haqimsLawLeadership("100885"));

        add(cards, CardBuilder.create("102226")
                                        .name("Haqim's Law: Retribution")
                                        .type("Master")
                                        .clan("Banu Haqim")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Banu Haqim"))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game, actionView,
                                                                                        actionView.controller())))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102226:bleed")
                                                        .name("Haqim's Law: Retribution: Discard Combat Card for +1 Bleed")
                                                        .use()
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(allOf(
                                                                        hasActiveAction(),
                                                                        hasImpulse(),
                                                                        isActingMinion(),
                                                                        isBleedAction(),
                                                                        inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS),
                                                                        hasNoBlockingMinion()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && game.view().currentAction().isPresent()
                                                                        && !provider.isUsedInAction()
                                                                        && !StandardGameActions.eligibleCombatCardsInHand(
                                                                                        game, provider.controllerId())
                                                                                        .isEmpty())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(p -> StandardGameActions
                                                                                                        .eligibleCombatCardsInHand(
                                                                                                                        av.game(),
                                                                                                                        p.controllerId()))
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                UUID cardToDiscard = av.mandatoryId(Attributes.TARGET_CARD);
                                                                StandardGameActions.discardCardFromHandWithoutDraw(
                                                                                game, provider.controllerId(), cardToDiscard);
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        provider.markUsedInAction();
                                                                        action.set(Attributes.BLEED_AMOUNT,
                                                                                        action.optionalInteger(
                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                        0) + 1);
                                                                        action.reconcile();
                                                                });
                                                                game.reconcile();
                                                        }))));

        add(cards, CardBuilder.create("100886")
                                        .name("Harass")
                                        .type("Action")
                                        .combatEffect(CombatEffectDefinition.builder("100886:press")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .pressGrant(PressGrant.builder("100886:press")
                                                                        .direction(PressDirection.CONTINUE)
                                                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "100886:press"))
                                                                        .resolveAction((game, action) -> {
                                                                                View target = action.targetMinion().orElse(null);
                                                                                boolean eligible = target != null
                                                                                                && isReady().test(game, target)
                                                                                                && (isLocked().test(game, target)
                                                                                                                || (isVampire().test(game, target)
                                                                                                                                && target.integerValue(
                                                                                                                                                Attributes.BLOOD,
                                                                                                                                                0)
                                                                                                                                                .value() <= 3));
                                                                                if (!eligible) {
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "Harass fizzles (target is no longer locked or a vampire with 3 or fewer blood)");
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveEnterCombatAction(
                                                                                                game, action);
                                                                        }))
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && isMinion().test(game, v)
                                                                                                        && isReady().test(game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.controllerId())
                                                                                                        && (isLocked().test(game, v)
                                                                                                                        || (isVampire().test(game, v)
                                                                                                                                        && v.integerValue(
                                                                                                                                                        Attributes.BLOOD,
                                                                                                                                                        0)
                                                                                                                                                        .value() <= 3)))))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        allOf(
                                                                                        isReady(),
                                                                                        (g, v) -> isLocked().test(g, v)
                                                                                                        || (isVampire().test(g, v)
                                                                                                                        && v.integerValue(
                                                                                                                                        Attributes.BLOOD,
                                                                                                                                        0)
                                                                                                                                        .value() <= 3))))));

        add(cards, ReactionWave24Factories.hardCase("100887"));

        add(cards, ActionWave16Factories.harmony("100888"));

        add(cards, ActionWave20Factories.harvestRites("100889"));

        add(cards, AllyRetainerFactories.harzomatuili("100890"));

        add(cards, AllyRetainerFactories.hatchTheViper("100891"));

        add(cards, CardBuilder.create("100892")
                                        .name("Hatchling")
                                        .type("Action")
                                        .clan("Gargoyle")
                                        .capacity(1)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireOfClan("Gargoyle"), isNonSterile()))
                                                        .usable(readyWithBlood(2))));

        add(cards, ActionWave16Factories.haunt("100893"));

        add(cards, ActionWave16Factories.theHaunting("100894"));

        add(cards, MasterWave21Factories.havenAffinity("100895"));

        add(cards, ActionWave20Factories.havenHunting("100896"));

        add(cards, CardBuilder.create("100897")
                                        .name("Haven Uncovered")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable((game, subject) -> game != null && game.views()
                                                                        .anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION,
                                                                                        Region.class,
                                                                                        null) == Region.READY
                                                                                        && isVampire().test(
                                                                                                        game,
                                                                                                        v)))
                                                        .argument(StandardGameActions.readyVampireTargetArgument(
                                                                        Attributes.TARGET_MINION))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(host -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                host.attachView(card);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100897:enter_combat")
                                                        .name("Haven Uncovered: Enter Combat")
                                                        .action(ActionDefinition.builder("100897:enter_combat")
                                                                        .enterCombat()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .flatMap(View::attachedToId)
                                                                                        .ifPresent(hostId -> CombatView
                                                                                                        .createFromAction(game,
                                                                                                                        action,
                                                                                                                        hostId,
                                                                                                                        false)))
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && subject != null
                                                                        && !subject.id().equals(
                                                                                        provider.attachedToId().orElse(null))
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && provider.attachedTo()
                                                                                        .filter(host -> host.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .isPresent()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100897:burn")
                                                        .name("Haven Uncovered: Burn")
                                                        .action(ActionDefinition.builder("100897:burn")
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card
                                                                                                        .burn(Region.ASH_HEAP)))
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && subject != null
                                                                        && subject.id().equals(
                                                                                        provider.attachedToId().orElse(null))
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, EquipmentCardFactories.hawg("100898"));

        add(cards, CardBuilder.create("100899")
                        .name("Hay Ride")
                        .type("Action Modifier")
                        .disciplines("san")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("san"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("san"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CombatWave23Factories.haymaker("100900"));

        add(cards, ActionCardFactories.healingTouch("100901"));

        add(cards, ActionWave16Factories.heartOfDarkness("100902"));

        add(cards, CardBuilder.create("100903")
                        .name("Heart of Nizchetus")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100903:draw")
                                .name("Heart of Nizchetus: Draw up to 3 Cards")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null
                                            || !subject.id().equals(provider.controllerId())
                                            || !subject.id().equals(game.view().activePlayerId())
                                            || game.view().phase() != Phase.UNLOCK) {
                                        return false;
                                    }
                                    boolean bearerReady = provider.attachedTo()
                                            .map(b -> b.region() == Region.READY && !b.isContested())
                                            .orElse(false);
                                    if (!bearerReady || provider.isUsedInRound()) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    return ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) == 0
                                            && !ctrl.library().isEmpty();
                                })
                                .argument(net.vekn.vtes.effects.NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(1)
                                        .max(av -> Math.min(3, av.game().view().player(av.controllerId()).library().size()))
                                        .unit("cards")
                                        .build())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    provider.markUsedInRound();
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    int requested = Math.min(av.optionalInteger(Attributes.AMOUNT, 1), ctrl.library().size());
                                    int drawn = 0;
                                    for (int i = 0; i < requested; i++) {
                                        List<CardView> lib = ctrl.library();
                                        if (lib.isEmpty()) {
                                            break;
                                        }
                                        CardView top = lib.getFirst();
                                        top.set(Attributes.INDEX, ctrl.hand().size());
                                        top.moveTo(Region.HAND);
                                        ctrl.reconcile();
                                        drawn++;
                                    }
                                    ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, drawn);
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("100903:bottom")
                                .name("Heart of Nizchetus: Put Card on Bottom of Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && subject.id().equals(provider.controllerId())
                                        && subject.id().equals(game.view().activePlayerId())
                                        && game.view().phase() == Phase.UNLOCK
                                        && game.view().player(provider.controllerId())
                                                .optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0
                                        && !game.view().player(provider.controllerId()).hand().isEmpty())
                                .mandatory((game, subject) -> subject instanceof PlayerView p
                                        && p.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0)
                                .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    View card = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                                    int nextIndex = ctrl.library().stream()
                                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                                            .max()
                                            .orElse(-1) + 1;
                                    card.set(Attributes.INDEX, nextIndex);
                                    card.moveTo(Region.LIBRARY);
                                    int remaining = Math.max(0,
                                            ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) - 1);
                                    ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, remaining);
                                    ctrl.reconcile();
                                }))));

        add(cards, CardBuilder.create("100904")
                                        .name("Heart of the City")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(2)
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 0,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(allOf(readyWithBlood(2), notHasAttachedCard("100904")))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 0,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(readyWithBlood(2), notHasAttachedCard("100904")))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.heartsDesire("100905"));

        add(cards, MasterWave17Factories.heartbloodOfTheClan("100906"));

        add(cards, CardBuilder.create("102327")
                                        .name("Heartrender")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create("102327:burn_ally_or_retainer")
                                                        .name("Heartrender: Remove from Game to Burn Ally or Retainer")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                action.actingMinion().ifPresent(hr -> hr
                                                                                                .moveTo(Region.REMOVED));
                                                                                action.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(target -> target
                                                                                                                .moveTo(Region.ASH_HEAP));
                                                                                game.reconcile();
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID actorCtrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                if (actorCtrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(target -> target.isInPlay()
                                                                                                                && !target.isContested()
                                                                                                                && !actorCtrlId.equals(
                                                                                                                                target.controllerId())
                                                                                                                && target.optionalCard()
                                                                                                                                .map(c -> {
                                                                                                                                        String type = c.get(Card.TYPE);
                                                                                                                                        String subtype = c.get(Card.SUBTYPE);
                                                                                                                                        return ("Ally".equals(type)
                                                                                                                                                        || "Retainer".equals(type))
                                                                                                                                                        && !"Wraith".equalsIgnoreCase(subtype)
                                                                                                                                                        && !"Zombie".equalsIgnoreCase(subtype);
                                                                                                                                })
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(isAlly())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.inPlaySelfProviderUsable())));

        add(cards, CombatWave23Factories.heavensGate("100907"));

        add(cards, CardBuilder.create("102328")
                        .name("Hedonism")
                        .type("Action Modifier")
                        .path("Cathari")
                        .disciplines("for pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyHedonism(
                                                game, action, effect, true)))
                                .assignable(allOf(vampireWithAny("for", "pre"), hasPath("Cathari")))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        (game, subject) -> game != null
                                                && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyHedonism(
                                                game, action, effect, false)))
                                .assignable(allOf(vampireWithAnySuperior("for", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReadyAndUnlocked(), inActionState(ActionState.BLOCK_ATTEMPT)))));

        add(cards, MasterWave17Factories.heidelbergCastleGermany("100908"));

        add(cards, EquipmentCardFactories.helicopter("100909"));

        add(cards, CombatWave15Factories.hellForLeather("100910"));

        add(cards, CardBuilder.create("100911")
                                        .name("Hellhound")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .cannotAct()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("100912")
                                        .name("Herald of Topheth")
                                        .type("Ally")
                                        .life(5)
                                        .strength(3)
                                        .bleed(1)
                                        .clan("Baali")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Baali"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("100913")
                                        .name("Heroic Might")
                                        .type("Action")
                                        .disciplines("pot")
                                        .bloodCost(3)
                                        .combatModifier(LibraryActionModifiers.heroicMightStrength())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(3)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveAttachHeroicMight(game, action,
                                                                                                        false)))
                                                        .assignable(vampireWith("pot"))
                                                        .usable(allOf(
                                                                readyWithBlood(3),
                                                                (g, s) -> !StandardGameActions.hasAttachedCard(s,
                                                                                        "100913"))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(3)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveAttachHeroicMight(game, action,
                                                                                                        true)))
                                                        .assignable(vampireWithSuperior("pot"))
                                                        .usable(allOf(
                                                                readyWithBlood(3),
                                                                (g, s) -> !StandardGameActions.hasAttachedCard(s,
                                                                                        "100913"))))
                                        .trigger(TriggerDefinitionBuilder.create("100913:torpor_burn")
                                                        .name("Heroic Might (Enter Torpor)")
                                                        .type(TriggerType.MINION_ENTER_TORPOR)
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(src -> src.burn(Region.ASH_HEAP))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100913:burn_equipment")
                                                        .name("Heroic Might: Burn Equipment")
                                                        .combat(CombatEffectDefinition.builder("100913:burn_equipment")
                                                                        .duration(CombatEffectDuration.STRIKE)
                                                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                                                        .initialUses(1)
                                                                        .strikeDefinition(StrikeDefinition
                                                                                        .builder("100913:burn_equipment",
                                                                                                        StrikeKind.SPECIAL)
                                                                                        .allowedRanges(CombatRange.CLOSE)
                                                                                        .resolver((game, combat, striker,
                                                                                                        source, declared,
                                                                                                        opposing) -> {
                                                                                                if (opposing.kind() == StrikeKind.DODGE) {
                                                                                                        return;
                                                                                                }
                                                                                                var opponent = game.getView(
                                                                                                                combat.opposingMinionId(
                                                                                                                                striker.id()));
                                                                                                opponent.attachedViews()
                                                                                                                .stream()
                                                                                                                .filter(v -> v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && v.optionalCard()
                                                                                                                                                .map(c -> "Equipment"
                                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                                .orElse(false))
                                                                                                                .findFirst()
                                                                                                                .ifPresent(eq -> {
                                                                                                                        eq.set(Attributes.ATTACHED_TO,
                                                                                                                                        (String) null);
                                                                                                                        eq.optionalId(Attributes.OWNER)
                                                                                                                                        .map(ownerId -> game
                                                                                                                                                        .view()
                                                                                                                                                        .player(ownerId))
                                                                                                                                        .ifPresent(owner -> eq
                                                                                                                                                        .set(Attributes.INDEX,
                                                                                                                                                                        owner.ashHeap().size()));
                                                                                                                        eq.moveTo(Region.ASH_HEAP);
                                                                                                                        opponent.reconcile();
                                                                                                                        eq.optionalId(Attributes.OWNER)
                                                                                                                                        .map(ownerId -> game
                                                                                                                                                        .view()
                                                                                                                                                        .player(ownerId))
                                                                                                                                        .ifPresent(PlayerView::reconcile);
                                                                                                                });
                                                                                        })
                                                                                        .build()))
                                                        .assignable(isVampire())
                                                        .usable((g, s) -> g != null && s != null && g.view()
                                                                                        .currentCombat()
                                                                                        .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                                                        && c.isCombatant(s.id())
                                                                                                        && c.range() == CombatRange.CLOSE)
                                                                                        .map(c -> g.getView(c.opposingMinionId(
                                                                                                        s.id())))
                                                                                        .map(opp -> opp.attachedViews().stream()
                                                                                                        .anyMatch(v -> v.isInPlay()
                                                                                                                        && !v.isContested()
                                                                                                                        && v.optionalCard()
                                                                                                                                        .map(card -> "Equipment"
                                                                                                                                                        .equalsIgnoreCase(
                                                                                                                                                                        card.get(Card.TYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .orElse(false))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && Optional.of(subject.id()).equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100913:2r")
                                                        .name("Heroic Might: 2R Damage")
                                                        .combat(CombatEffectDefinition.builder("100913:2r")
                                                                        .duration(CombatEffectDuration.STRIKE)
                                                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                                                        .initialUses(1)
                                                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                                        "100913:2r", StrikeKind.SPECIAL, 2,
                                                                                        DamageType.NORMAL,
                                                                                        java.util.EnumSet.of(CombatRange.CLOSE,
                                                                                                        CombatRange.LONG),
                                                                                        false)))
                                                        .assignable(isVampire())
                                                        .usable((g, s) -> g != null && s != null && g.view()
                                                                                        .currentCombat()
                                                                                        .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                                                        && c.isCombatant(
                                                                                                                        s.id()))
                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.optionalString(
                                                                                                        Attributes.EFFECT_LEVEL)
                                                                                                        .orElse(null))
                                                                        && subject != null
                                                                        && Optional.of(subject.id()).equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)))));

        add(cards, CardBuilder.create("100914")
                                        .name("Hexaped")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(0)
                                        .clan("Tremere antitribu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.hexe("100915"));

        add(cards, CardBuilder.create("100916")
                        .name("Hidden Lurker")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obf"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obf"))
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionWave20Factories.hiddenPathways("100917"));

        add(cards, CardBuilder.create("100918")
                        .name("Hidden Strength")
                        .type("Combat")
                        .disciplines("for")
                        .bloodCost("X")
                        .combatEffect(CombatEffectDefinition.builder("100918:press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(vampireWith("for"))
                                .usable(allOf(
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> actionView.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0))
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.applyHiddenStrength(game, actionView, false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> actionView.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0))
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.applyHiddenStrength(game, actionView, true))));

        add(cards, CardBuilder.create("100919")
                        .name("Hide")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, ModifierReactionWave18Factories.hideTheHeart("100920"));

        add(cards, CardBuilder.create("100921")
                        .name("Hide the Mind")
                        .type("Action Modifier / Combat")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .cancelWindow()
                                .assignable(vampireWith("obf"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> {
                                            if (game == null || subject == null) {
                                                return false;
                                            }
                                            var currentGa = game.view().currentGameAction().orElse(null);
                                            if (currentGa == null
                                                    || currentGa.definition().type() != net.vekn.vtes.enums.GameActionType.COMBAT) {
                                                return false;
                                            }
                                            return CardRequirements.gameActionUsesAnyDiscipline(
                                                    currentGa, java.util.Set.of("aus"));
                                        }))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.cancelParent()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .cancelWindow()
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReady(),
                                        isActingMinion(),
                                        (game, subject) -> {
                                            if (game == null || subject == null) {
                                                return false;
                                            }
                                            var currentGa = game.view().currentGameAction().orElse(null);
                                            if (currentGa == null
                                                    || currentGa.definition().type() != net.vekn.vtes.enums.GameActionType.REACTION) {
                                                return false;
                                            }
                                            return CardRequirements.gameActionUsesAnyDiscipline(
                                                    currentGa, java.util.Set.of("aus"));
                                        }))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.cancelParent())));

        add(cards, PoliticalWave22Factories.hidingInTheOpen("100922"));

        add(cards, PoliticalWave22Factories.hierophant("100923"));

        add(cards, CardBuilder.create("100924")
                        .name("High Aye")
                        .type("Action Modifier")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(isReady())));
    }

    /**
     * Registers part 4 of LibraryCardsGtoH (26 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CombatUtilityFactories.highGround("100925"));

        add(cards, MasterWave17Factories.highMuseumOfArtAtlanta("100926"));

        add(cards, ModifierReactionWave25Factories.highOrun("100927"));

        add(cards, PoliticalWave22Factories.highStakes("100928"));

        add(cards, CardBuilder.create("100929")
                                        .name("High Top")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .intercept(1)
                                        .clan("Ahrimane")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("100930")
                        .name("Highway Haven: RV")
                        .type("Equipment")
                        .vehicle()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionWave20Factories.hiveMind("100931"));

        add(cards, CardBuilder.create("100932")
                                        .name("Homunculus")
                                        .type("Retainer")
                                        .disciplines("pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("pro"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100932:unlock")
                                                        .name("Homunculus: Burn 1 Blood to Unlock")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isReady(),
                                                                isLocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> av.subject().ifPresent(employer -> {
                                                                StandardGameActions.payBlood(employer, 1);
                                                                employer.set(Attributes.LOCKED, false);
                                                                game.reconcile();
                                                        }))));

        add(cards, PoliticalWave13Factories.honorTheElders("100933"));

        add(cards, CardBuilder.create("100934")
                        .name("Horrid Form")
                        .type("Combat")
                        .disciplines("vic")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100934:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Horrid Form"))
                                .assignable(vampireWith("vic"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100934:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Horrid Form")
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build()))
                                .assignable(vampireWithSuperior("vic"))
                                .usable(canPayBlood(1))));

        add(cards, CombatWave23Factories.horridReality("100935"));

        add(cards, CardBuilder.create("100936")
                        .name("Horrific Countenance")
                        .type("Action Modifier")
                        .disciplines("pro")
                        .bloodCost(4)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onlyWhenBlocked()
                                        .forbidsBlock((game, action, effect, blocker) -> true)
                                        .onAttach((game, action, effect) -> {
                                            action.blockingMinion().ifPresent(blocker -> blocker.set(Attributes.LOCKED, false));
                                            action.continueAfterBlock();
                                            game.view().appendCurrentActionLogDetail(
                                                    "Horrific Countenance unlocks blocker; action is now unblockable");
                                        }))
                                .assignable(vampireWith("pro"))
                                .usable(allOf(isReady(), canPayBlood(4), hasBlockingMinion()))));

        add(cards, ActionCardFactories.horseshoes("100937"));

        add(cards, MasterWave21Factories.hospitalFood("100938"));

        add(cards, CardBuilder.create("100939")
                                        .name("Hostile Takeover")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))));

        add(cards, MasterWave12Factories.houngan("100940"));

        add(cards, CardBuilder.create("100941")
                                        .name("Hourglass of the Mind")
                                        .type("Action")
                                        .disciplines("tem pot")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pot"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterWave21Factories.houseOfSorrow("100942"));

        add(cards, MasterWave21Factories.humanitas("100943"));

        add(cards, CardBuilder.create("100944")
                        .name("Hunger Moon")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("102227")
                        .name("Hunger of Marduk")
                        .type("Combat")
                        .clan("Banu Haqim")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102227:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:inf", 1)))
                                .assignable(allOf(vampireWith("tha"), hasClan("Banu Haqim"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102227:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:sup", 2)))
                                .assignable(allOf(vampireWithSuperior("tha"), hasClan("Banu Haqim")))));

        add(cards, CardBuilder.create("100945")
                                        .name("The Hungry Coyote")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.hungryCoyoteHuntBonus())
                                        .gameAction(StandardGameActions.locationPlay(2, null)));

        add(cards, MasterWave21Factories.theHuntClub("100946"));

        add(cards, CardBuilder.create("102228")
                                        .name("Hunter's Mark")
                                        .type("Action")
                                        .disciplines("cel tha")
                                        .combatEffect(CombatEffectDefinition.builder("102228:press")
                                                        .duration(CombatEffectDuration.UNTIL_USED)
                                                        .initialUses(1)
                                                        .pressGrant(PressGrant.builder("press")
                                                                        .direction(PressDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .combatEffect(CombatEffectDefinition.builder("102228:no_sce_round1")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .initialUses(-1)
                                                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                                                if (combat.round() == 1
                                                                                && candidate.kind() == StrikeKind.COMBAT_ENDS
                                                                                && effect.subjectId().map(striker.id()::equals)
                                                                                                .orElse(false)) {
                                                                        return Optional.of(
                                                                                        "Hunter's Mark [CEL][THA] forbids Strike: Combat Ends during round 1");
                                                                }
                                                                return Optional.empty();
                                                        }))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Hunter's Mark [cel][tha]")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "102228:press")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWithAll("cel", "tha"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Hunter's Mark [CEL][THA]")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "102228:press"))
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.DEFENDING_MINION,
                                                                                        "102228:no_sce_round1")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWithAllSuperior("cel", "tha"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102356")
                                        .name("Hunting the Beast")
                                        .type("Action")
                                        .clan("Salubri")
                                        .disciplines("aus")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        allOf(isVampire(), isReady())))
                                                        .assignable(allOf(vampireWith("aus"), hasClan("Salubri")))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction((game, action) -> {
                                                                                action.set(Attributes.EFFECT_LEVEL,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                StandardGameActions.resolveEnterCombatAction(
                                                                                                game, action);
                                                                        })
                                                                        .onPostCombat((game, combat, parentAction) -> {
                                                                                View actingVamp = parentAction.actingMinion().orElse(null);
                                                                                View opposingVamp = parentAction.targetMinion().orElse(null);
                                                                                if (actingVamp == null || opposingVamp == null) {
                                                                                        return;
                                                                                }
                                                                                boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                if (actingReady && !opposingReady) {
                                                                                        UUID actorPlayerId = parentAction.actingPlayerId();
                                                                                        boolean hasUncontrolledSalubri = game.views()
                                                                                                        .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                                                                                        && hasClan("Salubri").test(game, v));
                                                                                        if (hasUncontrolledSalubri) {
                                                                                                StandardGameActions.openFollowUpPrompt(
                                                                                                                game,
                                                                                                                StandardGameActions.HUNTING_THE_BEAST_ADD_BLOOD,
                                                                                                                actorPlayerId,
                                                                                                                actorPlayerId,
                                                                                                                parentAction.id());
                                                                                        }
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        allOf(isVampire(), isReady())))
                                                        .assignable(allOf(vampireWithSuperior("aus"), hasClan("Salubri")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102329")
                        .name("Hunting the Quarry")
                        .type("Combat")
                        .path("Caine")
                        .disciplines("cel tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102329:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(subject -> {
                                                    subject.markUsedInCombat("102329");
                                                    effect.optionalId(Attributes.SOURCE_CARD)
                                                            .filter(game::hasView)
                                                            .map(game::getView)
                                                            .ifPresent(card -> {
                                                                UUID oppId = combat.opposingMinionId(subject.id());
                                                                if (oppId != null && game.hasView(oppId)) {
                                                                    View opp = game.getView(oppId);
                                                                    card.set(Attributes.CONTROLLER, subject.controllerId());
                                                                    card.moveTo(Region.IN_PLAY);
                                                                    opp.attachView(card);
                                                                    opp.reconcile();
                                                                }
                                                            });
                                                })))
                                .assignable(allOf(vampireWithAny("cel", "tha"), hasPath("Caine")))
                                .usable(allOf(
                                        StandardGameActions::canStartNewRoundAtEndOfCombat,
                                        (game, subject) -> !subject.isUsedInCombat("102329"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102329:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(subject -> {
                                                    subject.markUsedInCombat("102329");
                                                    StandardGameActions.payBlood(subject, 1);
                                                    combat.startNewRoundFromEndOfCombat();
                                                })))
                                .assignable(allOf(vampireWithAnySuperior("cel", "tha"), hasPath("Caine")))
                                .usable(allOf(
                                        canPayBlood(1),
                                        StandardGameActions::canQueueCombatAtEndOfCombat,
                                        (game, subject) -> !subject.isUsedInCombat("102329"))))
                        .providedGameAction(GameActionDefinitionBuilder.create("102329:enter_combat")
                                .name("Hunting the Quarry: Burn to Enter Combat")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject.controllerId().equals(provider.controllerId())
                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .map(target -> isReady().test(game, target)
                                                        && !subject.controllerId().equals(target.controllerId()))
                                                .orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(card -> card
                                        .optionalId(Attributes.ATTACHED_TO)
                                        .ifPresent(targetId -> {
                                            av.set(Attributes.TARGET_MINION, targetId);
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        })))));
    }
}
