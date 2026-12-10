package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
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
import net.vekn.vtes.effects.ModifierCombatWave25Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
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
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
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
 * Library cards sorted B (ignoring leading "The ").
 */
public final class LibraryCardsB {

    private LibraryCardsB() {
    }

    /**
     * Registers part 1 of LibraryCardsB (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CombatWave19Factories.baalsBloodyTalons("100121"));

        add(cards, ModifierReactionWave11Factories.babble("100122"));

        add(cards, CombatCardFactories.backflip("100123"));

        add(cards, ModifierReactionFactories.backroomDeal("102370"));

        add(cards, CombatWave9Factories.backstab("100124"));

        add(cards, CombatWave15Factories.backstep("100125"));

        add(cards, CardBuilder.create("100126")
                                        .name("Backways")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2, controlsMinionMatching(allOf(isReady(), hasClan("Gangrel")))))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.BACKWAYS_STEALTH,
                                                        "Backways",
                                                        hasClan("Gangrel"),
                                                        true)));

        add(cards, CardBuilder.create("102218")
                        .name("Bait and Switch")
                        .type("Reaction")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("100127")
                        .name("Baleful Doll")
                        .type("Equipment")
                        .disciplines("nec")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("nec"))
                                .usable(readyWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("nec"))
                                .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100128")
                                        .name("Baltimore Purge")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100129")
                                        .name("Bamba")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfSect(Sect.LAIBON),
                                                                isNonSterile(),
                                                                hasMinCapacity(4)))
                                                        .usable(readyWithBlood(1))));

        add(cards, EquipmentCardFactories.meleeWeapon(
                        "100130", "Bang Nakh \u2014 Tiger's Claws", 2, 2, DamageType.NORMAL, false, false));

        add(cards, CardBuilder.create("100131")
                        .name("Banishment")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION))
                                        .resolvePassed(StandardGameActions::resolveBanishment))
                                .assignable(isVampire())
                                .usable(allOf(isReadyAndUnlocked(), hasYoungerReadyVampire()))));

        add(cards, CardBuilder.create("100132")
                        .name("Banner of Neutrality")
                        .type("Reaction")
                        .sect(Sect.INDEPENDENT, Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Banner of Neutrality"))
                                .assignable(allOf(isVampire(), hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                                .usable(allOf(
                                        isReadyToReact(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionMatches(allOf(isVampire(), hasAnySect(Sect.CAMARILLA, Sect.SABBAT)))))));

        add(cards, CardBuilder.create("100133")
                        .name("Banshee Ironwail")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, PoliticalCardFactories.clanJusticar("102268", "Banu Haqim"));

        add(cards, CardBuilder.create("102371")
                                        .name("Bar \u00daltimo Trago, Campina Grande")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100134")
                                        .name("Barrenness")
                                        .type("Action")
                                        .disciplines("mal")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mal"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mal"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100135")
                                        .name("The Barrens")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100135:use")
                                                        .name("The Barrens: Discard and Draw")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isActivePlayer(),
                                                                (game, subject) -> subject instanceof PlayerView pv
                                                                                        && !pv.hand().isEmpty()))
                                                        .usable(providerUnlocked())
                                                        .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider()
                                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                Optional.ofNullable(actionView.controller())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(player -> {
                                                                                        UUID targetCardId = actionView
                                                                                                        .mandatoryId(Attributes.TARGET_CARD);
                                                                                        player.discardCard(targetCardId);
                                                                                        if (!player.library().isEmpty()) {
                                                                                                net.vekn.vtes.events.GameEventHandler
                                                                                                                .enqueueLibraryDraw(
                                                                                                                                game,
                                                                                                                                player.id(),
                                                                                                                                1);
                                                                                        }
                                                                                });
                                                        })));

        add(cards, CardBuilder.create("100136")
                                        .name("Base Hunting Ground")
                                        .type("Master")
                                        .clan("Osebo")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Osebo", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, EquipmentCardFactories.baseballBat("100137"));

        add(cards, CombatWave15Factories.basilisksTouch("100138"));

        add(cards, EquipmentCardFactories.meleeWeapon(
                        "100139", "Bastard Sword", 1, 1, DamageType.NORMAL, false, false));

        add(cards, MasterWave17Factories.bastilleOperaHouse("100140"));

        add(cards, CardBuilder.create("100141")
                                        .name("Battle Frenzy")
                                        .type("Master")
                                        .frenzy()
                                        .clan("Osebo")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Osebo"))));

        add(cards, CardBuilder.create("100142")
                                        .name("Bauble")
                                        .type("Action")
                                        .disciplines("vic")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("vic"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("vic"))
                                                        .usable(readyWithBlood(2))));

        add(cards, MasterCardFactories.clanBloodToUncontrolledMaster(
                                        "100143", "Bay and Howl", "Gangrel antitribu"));

        add(cards, CardBuilder.create("100145")
                        .name("Bear's Skin")
                        .type("Combat")
                        .disciplines("ani pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Bear's Skin")
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithAll("ani", "pro"))
                                .usable(notPlayedCombatCardInCombat("100145")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Bear's Skin")
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build()))
                                .assignable(vampireWithAllSuperior("ani", "pro"))
                                .usable(notPlayedCombatCardInCombat("100145"))));

        add(cards, CardBuilder.create("100144")
                        .name("Bear-Baiting")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100146")
                        .name("Beast Meld")
                        .type("Action Modifier")
                        .disciplines("ani pro")
                        .bloodCost(2)
                        .combatEffect(CombatEffectDefinition.builder(StandardGameActions.BEAST_MELD_PREVENT_CARRYOVER)
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(1)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Beast Meld")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                StandardGameActions.BEAST_MELD_PREVENT_CARRYOVER)))
                                .assignable(vampireWithAll("ani", "pro"))
                                .usable(allOf(isReady(), canPayBlood(2))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock((game, action, effect, blocker) -> isVampire().test(game, blocker)))
                                .assignable(vampireWithAllSuperior("ani", "pro"))
                                .usable(allOf(isReady(), canPayBlood(2), not(isBleedAction())))));

        add(cards, CardBuilder.create("100147")
                                        .name("The Becoming")
                                        .type("Action")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isNonSterile()))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100148")
                        .name("Becoming of Ennoia")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100149")
                        .name("Behind You!")
                        .type("Combat")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100149:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .initialUses(1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("obf"))
                                .usable(inCombatRound(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.dodgeStrikeEffect("100149:sup"))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(inCombatRound(1))));

        add(cards, ActionCardFactories.belongingGrantsProtection("100150"));

        add(cards, PoliticalWave13Factories.benefitPerformance("100151"));

        add(cards, CardBuilder.create("100152")
                        .name("Beretta 9mm")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.bestialVengeance("100153"));

        add(cards, CardBuilder.create("100154")
                                        .name("Bestial Visage")
                                        .type("Master")
                                        .attributeEffect(Attributes.STEALTH, -1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(existsViewMatching(allOf(
                                                                        isVampire(),
                                                                        hasClan("Gangrel antitribu"),
                                                                        anyOf(isReady(), isInTorpor()))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Gangrel antitribu"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, CardBuilder.create("100155")
                                        .name("Bestow Vigor")
                                        .type("Action")
                                        .disciplines("for")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100156")
                                        .name("Betrayer")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100157")
                        .name("Bewitching Oration")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 2, "+2 votes from Bewitching Oration"))
                                .assignable(vampireWith("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 4, "+4 votes from Bewitching Oration"))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, PoliticalWave22Factories.beyondReproach("100158"));

        add(cards, CardBuilder.create("100159")
                                        .name("Big Game")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100160")
                                        .name("Bima")
                                        .type("Ally")
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .clan("Ministry")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ReactionWave24Factories.bindTheNightWalker("100161"));
    }

    /**
     * Registers part 2 of LibraryCardsB (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102287")
                                        .name("Biotech Company Hunting Ground")
                                        .type("Master")
                                        .clan("Hecata")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Hecata", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100162")
                                        .name("Biothaumaturgic Experiment")
                                        .type("Action")
                                        .disciplines("tha")
                                        .poolCost(1)
                                        .attributeEffect(Attributes.STRENGTH, 1)
                                        .combatEffect(CombatEffectDefinition.builder("100162:maneuver")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .maneuverGrant(ManeuverGrant.builder("100162:maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Biothaumaturgic Experiment [tha] (Employ Animal Retainer)")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentInferior))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> av.subject()
                                                                                        .map(s -> StandardGameActions
                                                                                                        .eligibleAnimalRetainersInHand(
                                                                                                                        av.game(),
                                                                                                                        s, 1))
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .assignable(vampireWith("tha"))
                                                        .usable(allOf(
                                                                readyWithPool(1),
                                                                (game, subject) -> !StandardGameActions
                                                                                        .eligibleAnimalRetainersInHand(game,
                                                                                                        subject, 1)
                                                                                        .isEmpty()))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Biothaumaturgic Experiment [THA] (Attach +1 Strength & Maneuver)")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentSuperior))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isMinion().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && av.controllerId()
                                                                                                                        .equals(v.controllerId()))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100163")
                        .name("The Bitter and Sweet Story")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CombatWave15Factories.theBlackBeast("100164"));

        add(cards, CardBuilder.create("100165")
                                        .name("Black Forest Base")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasSect(Sect.SABBAT)))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100165:pol")
                                                        .name("Black Forest Base: Call Referendum (+2 Pool)")
                                                        .political(ReferendumDefinition.builder("100165:pol")
                                                                        .resolvePassed((game, ref) -> ref.callingPlayer()
                                                                                        .ifPresent(p -> p.set(Attributes.POOL,
                                                                                                        p.pool() + 2))))
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn("100165:pol"))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(bfb -> bfb.markUsedThisTurn("100165:pol"))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100165:burn")
                                                        .name("Black Forest Base: Burn Location (Changeling)")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(bfb -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        bfb))))
                                                        .assignable(allOf(
                                                                        isAlly(),
                                                                        (game, subject) -> subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> "Changeling"
                                                                                                                        .equalsIgnoreCase(
                                                                                                                                        c.get(Card.SUBTYPE)))
                                                                                                        .orElse(false)))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isAlly().test(game, subject)
                                                                        && subject.optionalCard()
                                                                                        .map(c -> "Changeling".equalsIgnoreCase(
                                                                                                        c.get(Card.SUBTYPE)))
                                                                                        .orElse(false))));

        add(cards, EquipmentCardFactories.blackGloves("100166"));

        add(cards, CardBuilder.create("100167")
                                        .name("Black Hand Emissary")
                                        .type("Action")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isSeraph()))
                                                        .usable(readyWithPool(1))));

        add(cards, ActionWave16Factories.blackHandRitual("100168"));

        add(cards, CardBuilder.create("102351")
                                        .name("Black Market Cache")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ravnos")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ravnos"))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.LIBRARY)
                                                                        .selections(0, 3)
                                                                        .candidates(av -> {
                                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                                        return List.of();
                                                                                }
                                                                                return player.library().stream()
                                                                                                .filter(c -> c.optionalCard()
                                                                                                                .map(card -> "Equipment"
                                                                                                                                .equals(card.get(
                                                                                                                                                Card.TYPE))
                                                                                                                                && !card.isUnique())
                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(cache -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                cache.set(Attributes.CONTROLLER, player.id());
                                                                cache.moveTo(Region.IN_PLAY);
                                                                player.attachView(cache);
                                                                game.checkContest(cache);
                                                                String raw = av.optionalString(Attributes.TARGET_CARD)
                                                                                .orElse("");
                                                                int cachedCount = 0;
                                                                if (!raw.isBlank()) {
                                                                        for (String token : raw.split(",")) {
                                                                                String trimmed = token.trim();
                                                                                if (trimmed.isEmpty()) {
                                                                                        continue;
                                                                                }
                                                                                UUID id = UUID.fromString(trimmed);
                                                                                if (game.hasView(id)) {
                                                                                        View equip = game.getView(id);
                                                                                        equip.moveTo(Region.REMOVED);
                                                                                        cache.attachView(equip);
                                                                                        cachedCount++;
                                                                                }
                                                                        }
                                                                }
                                                                player.reconcile();
                                                                player.shuffle(player.library());
                                                                cache.reconcile();
                                                                if (cachedCount == 0 || cache.attachedViews().isEmpty()) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game, cache);
                                                                }
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102351:draw")
                                                        .name("Black Market Cache: Draw Cached Equipment (or Library)")
                                                        .use()
                                                        .optionalLibraryDrawSource()
                                                        .drawReplacementSelfDeclinable(true)
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (!(subject instanceof PlayerView player)
                                                                                || provider == null) {
                                                                        return false;
                                                                }
                                                                return provider.isInPlay()
                                                                                && !provider.isContested()
                                                                                && player.id().equals(provider.controllerId())
                                                                                && !provider.attachedViews().isEmpty();
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .selections(0, 1)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(cache -> cache.attachedViews()
                                                                                                        .stream()
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                View cache = av.provider().orElse(null);
                                                                Optional<UUID> chosenOpt = av
                                                                                .optionalId(Attributes.TARGET_CARD);
                                                                if (chosenOpt.isPresent() && game.hasView(chosenOpt.get())) {
                                                                        View equip = game.getView(chosenOpt.get());
                                                                        if (cache != null) {
                                                                                cache.detachView(equip);
                                                                        }
                                                                        equip.set(Attributes.ATTACHED_TO, (String) null);
                                                                        equip.set(Attributes.INDEX, player.hand().size());
                                                                        equip.moveTo(Region.HAND);
                                                                        if (cache != null) {
                                                                                cache.reconcile();
                                                                                if (cache.attachedViews().isEmpty()) {
                                                                                        StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        cache);
                                                                                }
                                                                        }
                                                                        player.reconcile();
                                                                } else {
                                                                        StandardGameActions.declineCurrentDrawReplacement(
                                                                                        player, av);
                                                                }
                                                        })));

        add(cards, ActionWave16Factories.blackMetamorphosis("100169"));

        add(cards, AllyRetainerFactories.blackSpiralBuddy("100170"));

        add(cards, ModifierReactionWave11Factories.blackSunrise("100171"));

        add(cards, CardBuilder.create("100172")
                                        .name("The Black Throne")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100172:votes")
                                                        .name("The Black Throne: Lock for +2 Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                                throne.set(Attributes.LOCKED, true);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addPlayerBonusVotes(
                                                                                                av.controllerId(), 2));
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100172:contract_pool")
                                                        .name("The Black Throne: Lock for 1 Pool (Contract Completed)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> providerUnlockedControlledBySubject()
                                                                        .test(game, provider, subject)
                                                                        && provider.optionalBoolean(
                                                                                        Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                                        false))
                                                        .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                                throne.set(Attributes.LOCKED, true);
                                                                throne.set(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                                (String) null);
                                                                if (av.controller() instanceof PlayerView player
                                                                                && !player.isOusted()) {
                                                                        player.set(Attributes.POOL, player.pool() + 1);
                                                                }
                                                        })))
                                        .trigger(TriggerDefinitionBuilder.create("100172:contract_leave_ready")
                                                        .name("The Black Throne: Contract Target Left Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID leavingId = context.subjectId();
                                                                if (leavingId == null) {
                                                                        return;
                                                                }
                                                                game.views()
                                                                                .filter(v -> leavingId.equals(v.id()))
                                                                                .findFirst()
                                                                                .ifPresent(leaving -> leaving.attachedViews()
                                                                                                .forEach(att -> armBlackThroneForContract(
                                                                                                                game, att)));
                                                        })));

        add(cards, ActionWave20Factories.blackmail("100173"));

        add(cards, ModifierCombatWave25Factories.bladeClot("100174"));

        add(cards, EquipmentCardFactories.bladeOfBellona("100175"));

        add(cards, CardBuilder.create("100176")
                        .name("Blade of Enoch")
                        .type("Equipment")
                        .unique()
                        .frenzyImmune()
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100177")
                        .name("Blanket of Night")
                        .type("Action Modifier")
                        .disciplines("obt")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Blanket of Night"))
                                .assignable(vampireWith("obt"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .onAttach((game, action, effect) -> {
                                            effect.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
                                            StandardGameActions.failCurrentBlockOnAttach().accept(game, action, effect);
                                        })
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        canPayBlood(1),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion()))));

        add(cards, CardBuilder.create("100178")
                                        .name("Bleeding the Vine")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("100179")
                                        .name("Blessed Audience")
                                        .type("Action")
                                        .disciplines("mel aus")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mel"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mel"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave15Factories.blessedBlade("100180"));

        add(cards, MasterWave12Factories.blessedResilience("100181"));

        add(cards, CardBuilder.create("100182")
                                        .name("Blessing of Chaos")
                                        .type("Action")
                                        .disciplines("dem")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave9Factories.blessingOfDurgaSyn("100183"));

        add(cards, CardBuilder.create("100184")
                                        .name("Blessing of the Beast")
                                        .type("Master")
                                        .clan("Ahrimane")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ahrimane"))));

        add(cards, CardBuilder.create("100185")
                                        .name("Blessing of the Name")
                                        .type("Action")
                                        .clan("Salubri antitribu")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Salubri antitribu"))
                                                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, MasterWave17Factories.blessingsOfTheLoa("100186"));

        add(cards, CombatWave9Factories.blight("100187"));

        add(cards, MasterWave21Factories.blindSpot("100188"));

        add(cards, ModifierReactionWave18Factories.bliss("100189"));

        add(cards, CombatWave19Factories.blissfulAgony("100190"));

        add(cards, ActionWave20Factories.blitheAcceptance("100191"));

        add(cards, CombatWave15Factories.bloodAgony("100192"));

        add(cards, ModifierReactionWave18Factories.bloodAwakening("100193"));

        add(cards, ActionWave20Factories.bloodBond("100194"));

        add(cards, CardBuilder.create("100195")
                        .name("Blood Brother Ambush")
                        .type("Action Modifier")
                        .clan("Brujah antitribu")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Brujah antitribu"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, MasterCardFactories.bloodBuff("100196"));

        add(cards, CardBuilder.create("100197")
                                        .name("Blood Clots")
                                        .type("Action")
                                        .disciplines("qui")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("qui"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("qui"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100198")
                        .name("Blood Cult Awareness Network")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100199")
                                        .name("Blood Doll")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(allOf(isVampire(), isReady())))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        isReady(), Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION)))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100199:blood_to_pool")
                                                        .name("Blood Doll: Move 1 Blood to Pool")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        inWindow(GameWindow.MASTER_PHASE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                actionView.subject().ifPresent(host -> {
                                                                                        StandardGameActions.payBlood(host, 1);
                                                                                        if (host.controller() instanceof PlayerView ctrl) {
                                                                                                ctrl.set(Attributes.POOL, ctrl
                                                                                                                .pool() + 1);
                                                                                        }
                                                                                });
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100199:pool_to_blood")
                                                        .name("Blood Doll: Move 1 Pool to Blood")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        inWindow(GameWindow.MASTER_PHASE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && subject.controller() instanceof PlayerView ctrl
                                                                        && ctrl.pool() >= 1
                                                                        && subject.optionalInteger(Attributes.BLOOD,
                                                                                        0) < subject
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.CAPACITY,
                                                                                                                        0))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                actionView.subject().ifPresent(host -> {
                                                                                        if (host.controller() instanceof PlayerView ctrl
                                                                                                        && ctrl.pool() >= 1) {
                                                                                                StandardGameActions.payPool(
                                                                                                                game, ctrl, 1);
                                                                                                StandardGameActions
                                                                                                                .gainBloodCapped(
                                                                                                                                host,
                                                                                                                                1);
                                                                                        }
                                                                                });
                                                                        }))));

        add(cards, ActionCardFactories.bloodFeast("100200"));

        add(cards, CardBuilder.create("100201")
                        .name("Blood Fury")
                        .type("Combat")
                        .disciplines("tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100201:inf", 1, DamageType.NORMAL, false, false, true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWith("tha"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100201:sup", 2, DamageType.NORMAL, false, false, true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWithSuperior("tha"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))));

        add(cards, ActionCardFactories.bountyHuntAction(
                                        "100202", "Blood Hunt",
                                        vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                                        List.of(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE),
                                        true));

        add(cards, CombatWave15Factories.bloodOfAcid("100203"));

        add(cards, CardBuilder.create("100204")
                                        .name("Blood of Sandman")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(readyWithBlood(2))));
    }

    /**
     * Registers part 3 of LibraryCardsB (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CombatWave23Factories.bloodOfTheCobra("100205"));

        add(cards, CardBuilder.create("100206")
                                        .name("Blood of the Sabbat")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                        .usable(readyWithBlood(1))));

        add(cards, MasterWave17Factories.bloodPuppy("100207"));

        add(cards, CardBuilder.create("100208")
                        .name("Blood Rage")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100208:inf", 0, DamageType.NORMAL, false, false, true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWith("tha"))
                                .usable(inCombatRange(CombatRange.CLOSE)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100208:sup", 1, DamageType.NORMAL, false, false, true))
                                        .onAttach(LibraryCombatHelpers::suppressOpposingWeaponDamage))
                                .assignable(vampireWithSuperior("tha"))
                                .usable(inCombatRange(CombatRange.CLOSE))));

        add(cards, CardBuilder.create("100209")
                        .name("Blood Shield")
                        .type("Equipment")
                        .clan("Osebo")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Osebo"))
                                .usable(readyWithPool(2))));

        add(cards, PoliticalWave22Factories.bloodSiege("100210"));

        add(cards, CombatCardFactories.bloodSweat("100211"));

        add(cards, EquipmentCardFactories.bloodTearsOfKephran("100212"));

        add(cards, CardBuilder.create("100213")
                                        .name("Blood Tempering")
                                        .type("Action")
                                        .disciplines("for qui")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("for", "qui"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("for", "qui"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave9Factories.bloodToWater("100214"));

        add(cards, CardBuilder.create("100215")
                        .name("Blood Trade")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100216")
                                        .name("Blood Turnip")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

        add(cards, CardBuilder.create("100217")
                        .name("Blood Weakens")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100218")
                                        .name("Bloodbath")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave15Factories.bloodform("100219"));

        add(cards, EquipmentActionWave14Factories.blooding("100220"));

        add(cards, MasterWave12Factories.bloodingByTheCode("100221"));

        add(cards, CardBuilder.create("100222")
                                        .name("Bloodlust")
                                        .type("Action")
                                        .frenzy()
                                        .disciplines("pre")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100223")
                        .name("Bloodstone")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave18Factories.bloodstormOfChorazin("100224"));

        add(cards, ActionWave16Factories.bloodwork("100225"));

        add(cards, EquipmentCardFactories.fixedCloseWeapon(
                        "100226", "Blow Torch", 2, 1, DamageType.AGGRAVATED, false, false));

        add(cards, CardBuilder.create("100227")
                        .name("Blur")
                        .type("Combat")
                        .disciplines("cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .additionalStrikes(1)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            combat.addAdditionalStrikes(subject.id(), 1);
                                        })))
                                .assignable(vampireWith("cel"))
                                .usable(allOf(canPayBlood(1), canGainAdditionalStrike())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .additionalStrikes(2)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            combat.addAdditionalStrikes(subject.id(), 2);
                                        })))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(canPayBlood(1), canGainAdditionalStrike()))));

        add(cards, CardBuilder.create("100228")
                        .name("Body Arsenal")
                        .type("Combat")
                        .disciplines("vic")
                        .bloodCost(2)
                        .combatEffect(CombatEffectDefinition.builder("100228:agg")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100228:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .assignable(vampireWith("vic"))
                                .usable(canPayBlood(2)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100228:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Body Arsenal")
                                        .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(subId -> {
                                            CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId("100228:agg")
                                                    .duration(CombatEffectDuration.ROUND)
                                                    .usesRemaining(-1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(subId)
                                                    .build();
                                            combat.reconcile();
                                            combat.upgradePendingHandDamageToAggravated(subId);
                                        })))
                                .assignable(vampireWithSuperior("vic"))
                                .usable(canPayBlood(2))));

        add(cards, CardBuilder.create("100229")
                        .name("Body Bag")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100230")
                        .name("Body Flare")
                        .type("Combat")
                        .disciplines("pro")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100230:inf",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE),
                                                false)))
                                .assignable(vampireWith("pro"))
                                .usable(canPayBlood(2)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100230:sup",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(canPayBlood(2))));

        add(cards, CombatWave15Factories.bodyOfSun("100231"));

        add(cards, CombatWave23Factories.bollix("100232"));

        add(cards, EquipmentCardFactories.bomb("100233"));

        add(cards, CardBuilder.create("100234")
                                        .name("Bond")
                                        .type("Action")
                                        .disciplines("inn")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("inn"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatCardFactories.bondWithTheMountain("100235"));

        add(cards, CardBuilder.create("100236")
                        .name("Bonding")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Bonding"))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Bonding")
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Bonding"))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("102293")
                                        .name("Bone Shambler")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Hecata")
                                        .disciplines("obl")
                                        .bloodCost(1)
                                        .cannotHaveEquipmentOrRetainers()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(allOf(vampireWith("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(vampireWithSuperior("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102293:lock_shambler")
                                                        .name("Bone Shambler: Lock Another Bone Shambler for +1 Bleed")
                                                        .use()
                                                        .assignable(isAlly())
                                                        .usable(allOf(isActingMinion(), isBleedAction(), hasImpulse()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && game.views().anyMatch(v -> !v.id()
                                                                                        .equals(provider.id())
                                                                                        && v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && !v.optionalBoolean(Attributes.LOCKED,
                                                                                                        false)
                                                                                        && provider.controllerId().equals(
                                                                                                        v.controllerId())
                                                                                        && "102293".equals(v.optionalString(
                                                                                                        Attributes.CARD_ID)
                                                                                                        .orElse(null))))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> {
                                                                                View provider = actionView.provider().orElse(null);
                                                                                if (provider == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> !v.id().equals(provider.id())
                                                                                                                && v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && !v.optionalBoolean(
                                                                                                                                Attributes.LOCKED,
                                                                                                                                false)
                                                                                                                && provider.controllerId()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && "102293".equals(v
                                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                                .orElse(null)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(other -> {
                                                                                        other.set(Attributes.LOCKED, true);
                                                                                        game.view().currentAction().ifPresent(
                                                                                                        action -> action.set(
                                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                                        action.optionalInteger(
                                                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                                                        0)
                                                                                                                                        + 1));
                                                                                });
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102293:burn_hecata_blood")
                                                        .name("Bone Shambler [OBL]: Burn Hecata Blood for +1 Bleed")
                                                        .use()
                                                        .assignable(isAlly())
                                                        .usable(allOf(isActingMinion(), isBleedAction(), hasImpulse()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.get(Attributes.EFFECT_LEVEL))
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && provider.controllerId().equals(
                                                                                                        v.controllerId())
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Hecata").test(game, v)
                                                                                        && v.optionalInteger(Attributes.BLOOD,
                                                                                                        0) >= 1))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(actionView -> {
                                                                                View provider = actionView.provider().orElse(null);
                                                                                if (provider == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && provider.controllerId()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && isVampire().test(
                                                                                                                                actionView.game(),
                                                                                                                                v)
                                                                                                                && hasClan("Hecata")
                                                                                                                                .test(actionView.game(),
                                                                                                                                                v)
                                                                                                                && v.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) >= 1)
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(hecata -> {
                                                                                        StandardGameActions.payBlood(hecata, 1);
                                                                                        game.view().currentAction().ifPresent(
                                                                                                        action -> action.set(
                                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                                        action.optionalInteger(
                                                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                                                        0)
                                                                                                                                        + 1));
                                                                                });
                                                        })));

        add(cards, CardBuilder.create("100237")
                        .name("Bone Spur")
                        .type("Combat")
                        .disciplines("pro")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100237:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.RESOLVE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) ->
                                                effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .assignable(vampireWith("pro"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100237:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.RESOLVE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) ->
                                                effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.bonecraft("100238"));

        add(cards, CardBuilder.create("100239")
                        .name("The Book of Going Forth by Night")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100240")
                                        .name("Border Skirmish")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                UUID actingPlayerId = action.actingPlayerId();
                                                                                for (PlayerView other : game.view().players()) {
                                                                                        if (other.isOusted()
                                                                                                        || other.id().equals(actingPlayerId)) {
                                                                                                continue;
                                                                                        }
                                                                                        List<CardView> hand = other.hand();
                                                                                        if (!hand.isEmpty()) {
                                                                                                CardView chosen = hand.get(
                                                                                                                ThreadLocalRandom.current()
                                                                                                                                .nextInt(hand.size()));
                                                                                                StandardGameActions.discardCardFromHandWithoutDraw(
                                                                                                                game,
                                                                                                                other.id(),
                                                                                                                chosen.id());
                                                                                        }
                                                                                }
                                                                                action.actingMinion().ifPresent(
                                                                                                actor -> actor.set(
                                                                                                                Attributes.UNLOCK_AT_END_OF_TURN,
                                                                                                                true));
                                                                        }))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave23Factories.botchedMove("100241"));

        add(cards, CardBuilder.create("100242")
                                        .name("Bounty")
                                        .type("Master")
                                        .poolCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100243")
                        .name("Bowl of Convergence")
                        .type("Equipment")
                        .unique()
                        .poolCost(1)
                        .attributeEffect(Attributes.INTERCEPT, 1,
                                host -> host != null && hasDiscipline("aus").test(host.game(), host))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100243:aus_intercept")
                                .name("Bowl of Convergence [AUS]: Burn 1 Blood for +1 Intercept")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    if (bearerId == null) {
                                        return false;
                                    }
                                    View bearer = game.getView(bearerId);
                                    if (!bearer.isInPlay() || bearer.isContested()
                                            || !hasSuperiorDiscipline("aus").test(game, bearer)
                                            || !canPayBlood(1).test(game, bearer)) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    return action != null
                                            && action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT
                                            && bearerId.equals(action.blockingMinionId().orElse(null))
                                            && action.stealth() > action.intercept();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (bearerId == null || action == null) {
                                        return;
                                    }
                                    View bearer = game.getView(bearerId);
                                    if (canPayBlood(1).test(game, bearer)) {
                                        StandardGameActions.payBlood(bearer, 1);
                                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    }
                                }))));

        add(cards, CardBuilder.create("100244")
                        .name("Boxed In")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100244:press")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .delayReplacementAfterCombat()
                                .assignable(isMinion())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterWave21Factories.brainwash("100245"));

        add(cards, EquipmentCardFactories.meleeWeapon(
                        "100246", "Brass Knuckles", 0, 1, DamageType.NORMAL, false, true));

        add(cards, CardBuilder.create("100247")
                                        .name("Bravo")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, CardBuilder.create("102247")
                                        .name("Break the Bonds")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("ani obf pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(0)
                                                                        .baseBleed((game, action) -> action.effectDisciplines()
                                                                                        .contains("ani") ? 1 : 0)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveBreakTheBondsAction(
                                                                                                        game,
                                                                                                        action,
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("obf"),
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("pre"))))
                                                        .argument(net.vekn.vtes.effects.OptionChoiceArgument.multiDiscipline(
                                                                        "ani", "obf", "pre"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("ani", "obf", "pre"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 4 of LibraryCardsB (29 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100248")
                        .name("Break the Code")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ModifierReactionWave11Factories.breathOfThanatos("100249"));

        add(cards, CardBuilder.create("100250")
                        .name("Breath of the Dragon")
                        .type("Combat")
                        .disciplines("vic")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.breathOfTheDragonEffect("100250:inf", 1))
                                .assignable(vampireWith("vic"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.breathOfTheDragonEffect("100250:sup", 2))
                                .assignable(vampireWithSuperior("vic"))
                                .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("100251")
                        .name("Bribes")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.gainActingPlayerPool(action, 1))
                                        .onReferendumResolved(StandardGameActions::resolveBribesTally))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING)))));

        add(cards, CombatWave9Factories.brickByBrick("100252"));

        add(cards, ActionWave16Factories.brickLaying("100253"));

        add(cards, CardBuilder.create("100254")
                                        .name("Brigitte Gebauer")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(3)
                                        .strength(1)
                                        .bleed(2)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave22Factories.brinksmanship("100255"));

        add(cards, CardBuilder.create("102236")
                                        .name("The British Museum, London")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("100256")
                                        .name("Brother in Arms")
                                        .type("Action")
                                        .clan("Salubri antitribu")
                                        .capacity(2)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Salubri antitribu"),
                                                                isNonSterile(),
                                                                hasMinCapacity(3)))
                                                        .usable(readyWithPool(1))));

        add(cards, CombatWave23Factories.brothersBlood("100257"));

        add(cards, CardBuilder.create("100258")
                                        .name("Brothers Grimm")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, AllyRetainerFactories.theBruisers("100259"));

        add(cards, CardBuilder.create("100260")
                                        .name("Brujah Debate")
                                        .type("Master")
                                        .clan("Brujah")
                                        .poolCost(1)
                                        .combatModifier(LibraryActionModifiers.brujahDebateStrength())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Brujah")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100260:lock_brujah")
                                                        .name("Brujah Debate: Lock Oldest Brujah")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()
                                                                                        && controlsReadyClan("Brujah")
                                                                                                        .test(game, subject)))
                                                        .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                        provider, subject)
                                                                        && providerNotUsedThisTurn("100260:lock").test(game,
                                                                                        provider, subject))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> oldestReadyBrujahIds(
                                                                                        av.game(), av.controllerId()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(
                                                                                p -> p.markUsedThisTurn("100260:lock"));
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.LOCKED, true);
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100260:burn")
                                                        .name("Brujah Debate: Burn")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(allOf(isMinion(), hasNotClan("Ventrue")))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("100261")
                                        .name("Brujah Frenzy")
                                        .type("Master")
                                        .frenzy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, PoliticalCardFactories.clanJusticar("100262", "Brujah"));

        add(cards, ActionWave20Factories.brutalInfluence("100263"));

        add(cards, CombatWave9Factories.bruteForce("100264"));

        add(cards, CardBuilder.create("100265")
                                        .name("Bujo")
                                        .type("Action")
                                        .clan("Ravnos")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100266")
                                        .name("Bum's Rush")
                                        .type("Action")
                                        .combatEffect(CombatEffectDefinition.builder("100266:maneuver")
                                                        .duration(CombatEffectDuration.UNTIL_USED)
                                                        .initialUses(1)
                                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "100266:maneuver")))
                                                        .delayReplacementAfterAction()
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100267")
                        .name("Bundi")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, MasterWave21Factories.burdenTheMind("100268"));

        add(cards, MasterWave21Factories.bureaucraticOverload("100269"));

        add(cards, CardBuilder.create("102311")
                                        .name("Burial Site Hunting Ground")
                                        .type("Master")
                                        .path("Death and the Soul")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.huntingGroundPlay(
                                                        2,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasPath("Death and the Soul")))))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, ModifierReactionWave18Factories.burningTouch("100270"));

        add(cards, CardBuilder.create("100271")
                        .name("Burning Wrath")
                        .type("Combat")
                        .disciplines("pot")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100271:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100271:inf", 1, DamageType.AGGRAVATED, false, false, false)))
                                .assignable(vampireWith("pot"))
                                .usable(allOf(canPayBlood(3), inCombatRange(CombatRange.CLOSE))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100271:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100271:sup", 2, DamageType.AGGRAVATED, false, false, false)))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(allOf(canPayBlood(3), inCombatRange(CombatRange.CLOSE)))));

        add(cards, ModifierReactionWave11Factories.burntOfferings("100272"));

        add(cards, CombatCardFactories.burstOfSunlight("100273"));

        add(cards, CardBuilder.create("100274")
                        .name("Business Pressure")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("pre"))
                                .usable(isReady())));
    }
}
