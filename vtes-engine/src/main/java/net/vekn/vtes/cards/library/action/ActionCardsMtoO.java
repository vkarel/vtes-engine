package net.vekn.vtes.cards.library.action;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMasterAction;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

import static net.vekn.vtes.effects.standard.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (38 cards, alphabetical).
 */
public final class ActionCardsMtoO {

    private ActionCardsMtoO() {
    }

    /**
     * Registers part 1 of ActionCardsMtoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101138")
                                        .name("Madman's Quill")
                                        .type("Action")
                                        .disciplines("aus dem")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "dem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "dem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101143")
                                        .name("Magic of the Smith")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                                                        .assignable(vampireWith("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                        subject)))
                                                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(3)
                                                                        .directed(false)
                                                                        .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                        subject)))
                                                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument())));

        add(cards, CardBuilder.create("101147")
                                        .name("Make the Misere")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel obf pot")
                                        .combatEffect(CombatEffectDefinition.builder("101147:maneuver")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .maneuverGrant(ManeuverGrant.builder("101147:maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .combatEffect(CombatEffectDefinition.builder("101147:strength")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .delta(Attributes.STRENGTH, 1, "Make the Misere [pot] (+1 strength)"))
                                        .gameAction(makeTheMisereAction()));

        add(cards, mantleOfTheBestialMajesty("101161"));

        add(cards, CardBuilder.create("101166")
                                        .name("Mark of Damnation")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(1))));

        add(cards, markedTerritory("101170"));

        add(cards, martialRitus("101173"));

        add(cards, masaiBloodMilk("101176"));

        add(cards, CardBuilder.create("101180")
                                        .name("Masochism")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, massReality("101185"));

        add(cards, CardBuilder.create("101193")
                                        .name("Media Influence")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                resolveBleedAction(game, action);
                                                                        }))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                UUID playerId = action.actingPlayerId();
                                                                                game.views()
                                                                                                .filter(v -> v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .map(playerId::equals)
                                                                                                                .orElse(false))
                                                                                                .filter(v -> isVampire()
                                                                                                                .test(game, v)
                                                                                                                && isReadyAndUnlocked()
                                                                                                                                .test(game, v))
                                                                                                .forEach(v -> gainBlood(v, 1));
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, memorysFadingGlimpse("101200"));

        add(cards, mesmerize("101205"));

        add(cards, mesuBedshet("101206"));

        add(cards, CardBuilder.create("101211")
                                        .name("Mind Numb")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetMinion()
                                                                                        .filter(target -> isReady().test(game,
                                                                                                        target)
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        target)
                                                                                                        && !target.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .ifPresent(target -> {
                                                                                                target.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                target.set(Attributes.STUN_COUNTERS,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.STUN_COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(av.game(),
                                                                                                        v)
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && !v.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWith("pre"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                existsViewMatching(allOf(isReady(), isVampire(),
                                                                                        isUnlocked())))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetMinion()
                                                                                        .filter(target -> isReady().test(game,
                                                                                                        target)
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        target)
                                                                                                        && !target.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .ifPresent(target -> {
                                                                                                target.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                target.set(Attributes.STUN_COUNTERS,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.STUN_COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(av.game(),
                                                                                                        v)
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && !v.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                existsViewMatching(allOf(isReady(), isVampire(),
                                                                                        isUnlocked()))))));

        add(cards, mindOfAChild("101212"));

        add(cards, CardBuilder.create("101213")
                                        .name("Mind of a Killer")
                                        .type("Action")
                                        .disciplines("dem")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101220")
                                        .name("Minor Curse")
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

        add(cards, CardBuilder.create("101241")
                                        .name("Monomancy")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102253")
                        .name("Monstrous Form")
                        .type("Action / Combat")
                        .disciplines("dom pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102253:inf_strength")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .initialUses(-1)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                        .build())
                                .assignable(vampireWithAll("dom", "pro"))
                                .usable((game, subject) -> subject != null && !subject.isUsedInCombatRound("102253"))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(v -> v.markUsedInCombatRound("102253"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> action.sourceCard().ifPresent(card ->
                                                {
                                                    View actor = action.actingMinion();
                                                    card.moveTo(Region.IN_PLAY);
                                                    actor.attachView(card);
                                                    game.reconcile();
                                                })))
                                .assignable(vampireWithAllSuperior("dom", "pro"))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:strength")
                                .name("Monstrous Form: Lock for +1 Strength")
                                .combat(CombatEffectDefinition.builder("102253:strength_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(-1)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:maneuver")
                                .name("Monstrous Form: Lock for 1 Maneuver")
                                .combat(CombatEffectDefinition.builder("102253:maneuver_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:press")
                                .name("Monstrous Form: Lock for 1 Press")
                                .combat(CombatEffectDefinition.builder("102253:press_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("101247")
                                        .name("Movement of the Slow Body")
                                        .type("Action")
                                        .disciplines("pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(allOf(isInTorpor(), isLocked())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(allOf(isInTorpor(), isLocked()))));

        add(cards, CardBuilder.create("101248")
                                        .name("Mozambique Allure")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        anyOf(hasSect(Sect.LAIBON), isNonTitled())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101255")
                                        .name("Muricia's Call")
                                        .type("Action")
                                        .disciplines("ani spi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("ani", "spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("ani", "spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101257")
                                        .name("Muse of Flame")
                                        .type("Action")
                                        .disciplines("ven")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("ven"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101258")
                                        .name("Mustajib")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isBlackHand()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101263")
                                        .name("The Name Forgotten")
                                        .type("Action")
                                        .disciplines("tha")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, newManagement("101280"));

        add(cards, newMoonSigil("101281"));

        add(cards, nightMoves("101283"));

        add(cards, CardBuilder.create("101284")
                                        .name("Nightmare Curse")
                                        .type("Action")
                                        .disciplines("aus chi")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "chi"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "chi"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101291")
                                        .name("No Secrets From the Magaji")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101296")
                                        .name("Nose of the Hound")
                                        .type("Action")
                                        .disciplines("spi aus")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101297")
                                        .name("Nosferatu Bestial")
                                        .type("Action")
                                        .clan("Nosferatu")
                                        .capacity(2)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Nosferatu"))
                                                        .usable(readyWithPool(1))));

        add(cards, nosferatuPerformanceArt("101301"));

        add(cards, ofNobleBlood("101315"));
    }

    /**
     * Registers part 2 of ActionCardsMtoO (3 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, offKilter("101316"));

        add(cards, CardBuilder.create("101324")
                                        .name("Open War")
                                        .type("Action")
                                        .title(Title.BARON)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                game.view().set(Attributes.OPEN_WAR_PLAYED,
                                                                                                true);
                                                                                action.sourceCard().ifPresent(card -> {
                                                                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                        game.reconcile();
                                                                                });
                                                                        }))
                                                        .assignable(vampireWithTitle(Title.BARON))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null
                                                                                        && !game.view().optionalBoolean(
                                                                                                        Attributes.OPEN_WAR_PLAYED,
                                                                                                        false))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:enter_combat")
                                                        .name("Open War: Enter Combat")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && isMinion().test(game, v)
                                                                                                        && isReady().test(game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.controllerId()))))
                                                        .usable(providerInPlay())
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady())))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:burn_location")
                                                        .name("Open War: Burn Location")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .variablePoolCost((game, action) -> 2)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                                                                        .ifPresent(loc -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        loc))))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        readyWithPool(2),
                                                                        (game, subject) -> game != null
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && Boolean.parseBoolean(
                                                                                                                        v.get(Card.LOCATION)))))
                                                        .usable(providerInPlay())
                                                        .argument(StandardGameActions.anyInPlayLocationTargetArgument(
                                                                        Attributes.TARGET_CARD)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:add_counter")
                                                        .name("Open War: Move 1 Pool Counter")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        hasMasterAction(),
                                                                        canPayPool(1),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable(providerInPlay())
                                                        .evaluate((game, av) -> av.provider().ifPresent(openWar -> {
                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                        return;
                                                                }
                                                                player.set(Attributes.MASTER_ACTIONS,
                                                                                Math.max(0, player.optionalInteger(
                                                                                                Attributes.MASTER_ACTIONS, 0)
                                                                                                - 1));
                                                                StandardGameActions.payPool(game, player, 1);
                                                                int counters = openWar.optionalInteger(Attributes.COUNTERS, 0)
                                                                                + 1;
                                                                openWar.set(Attributes.COUNTERS, counters);
                                                                if (counters >= 4) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game,
                                                                                        openWar);
                                                                        if (!player.isOusted()) {
                                                                                player.set(Attributes.POOL, player.pool() + 4);
                                                                        }
                                                                }
                                                                game.reconcile();
                                                        }))));

        add(cards, CardBuilder.create("101327")
                                        .name("Oppugnant Night")
                                        .type("Action")
                                        .clan("Blood Brother")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Blood Brother"))
                                                        .usable(isReadyAndUnlocked())));
    }

private static final String OPTION_BURN = "burn";

private static final String OPTION_KEEP = "keep";

private static GameActionDefinitionBuilder attachToTargetWithLevelAction(
            BiPredicate<View, View> targetFilter, int stealth, int bloodCost, String level,
            BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> base = bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked();
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> action
                                .sourceCard().ifPresent(card -> {
                                    card.setEffectLevel(level);
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    action.actingPlayer().reconcile();
                                }))))
                .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter))
                .assignable(assignable)
                .usable(allOf(base, ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)));
    }

private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

private static boolean isFreeOrCostOne(Card card) {
        String rawBlood = card.get(Card.BLOOD_COST);
        String rawPool = card.get(Card.POOL_COST);
        if ("X".equalsIgnoreCase(rawBlood) || "X".equalsIgnoreCase(rawPool)) {
            return false;
        }
        int blood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int pool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return blood + pool <= 1;
    }

/**
     * Builds {@code Mantle of the Bestial Majesty} ({@code 101161}): 1 blood, +1 stealth;
     * {@code [pro]} unlock acting vampire and hand strikes are aggravated until next unlock;
     * {@code [PRO]} as above, and +1 strength until next unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mantleOfTheBestialMajesty(String id) {
        return ActionCardHelpers.actionCard(id, "Mantle of the Bestial Majesty", "pro", null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Mantle of the Bestial Majesty (+1 strength)",
                        Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    a.set(Attributes.LOCKED, false);
                                    ActionCardHelpers.attachActionCardToView(game, action, a,
                                            card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR));
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    a.set(Attributes.LOCKED, false);
                                    ActionCardHelpers.attachActionCardToView(game, action, a,
                                            card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR));
                                }))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Marked Territory} ({@code 101170}): Gangrel antitribu, +2 stealth, max 1 per
     * vampire; attach to acting vampire and unlock; burn for {@code +2} intercept during an action
     * directed at controller or controller's card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder markedTerritory(String id) {
        return ActionCardHelpers.actionCard(id, "Marked Territory", null, "Gangrel antitribu", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireOfClan("Gangrel antitribu"))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Marked Territory: Burn for +2 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Marked Territory (+2 intercept)")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .filter(a -> a.effectiveTargetPlayerId()
                                                .map(subject.controllerId()::equals)
                                                .orElse(false))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

/**
     * Builds {@code Martial Ritus} ({@code 101173}): 1 blood, +1 stealth, requires ready Sabbat
     * vampire; attach to a younger Sabbat vampire ({@code +1} strength) and unlock acting vampire;
     * burn during controller's next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder martialRitus(String id) {
        BiPredicate<View, View> youngerSabbat = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        return ActionCardHelpers.actionCard(id, "Martial Ritus", null, null, 1, false, false)
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.targetMinion().ifPresent(target -> action.sourceCard().ifPresent(card -> {
                                        card.moveTo(Region.IN_PLAY);
                                        target.attachView(card);
                                        action.actingPlayer().reconcile();
                                    }));
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerSabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(youngerSabbat))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Martial Ritus: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Masai Blood Milk} ({@code 101176}): 1 blood, +1 stealth, Laibon, Unique;
     * attach to acting Laibon; burn as +1 stealth action for permanent +1 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masaiBloodMilk(String id) {
        return ActionCardHelpers.actionCard(id, "Masai Blood Milk", null, null, 1, 0, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.attachActionCardToView(game, action, a, card -> { });
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":drink")
                        .name("Masai Blood Milk: Burn for +1 Strength")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    a.set(
                                            Attributes.STRENGTH, a.optionalInteger(Attributes.STRENGTH, 1) + 1);
                                    ActionCardHelpers.findActionSource(game, action)
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

/**
     * Builds {@code Mass Reality} ({@code 101185}): 2 blood; {@code [chi]} put in play (minions
     * you control inflict +1 weapon damage each strike; any minion can burn as D action);
     * {@code [CHI]} +2 weapon damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder massReality(String id) {
        return ActionCardHelpers.actionCard(id, "Mass Reality", "chi", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.COUNTERS, 1))))
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.COUNTERS, 2))))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(2)))
                .providedGameAction(ActionCardHelpers.burnCardAsDirectedAction(id, "Mass Reality"));
    }

private static GameActionDefinitionBuilder memorysFadingAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                .ifPresent(unc -> {
                                    PlayerView prey = action.actingPlayer().prey();
                                    int blood = unc.optionalInteger(Attributes.BLOOD, 0);
                                    unc.set(Attributes.BLOOD, 0);
                                    int toPrey = blood;
                                    if (superior && blood > 0) {
                                        StandardGameActions.gainBloodCapped(action.actingMinion(), 1);
                                        toPrey = blood - 1;
                                    }
                                    if (prey != null) {
                                        gainPool(prey, toPrey);
                                        unc.set(Attributes.INDEX, prey.crypt().size());
                                        unc.moveTo(Region.CRYPT);
                                        prey.reconcile();
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> preyUncontrolledIds(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("obf") : vampireWith("obf"))
                .usable(allOf(readyWithBlood(3),
                        (game, s) -> !preyUncontrolledIds(game, s.controllerId()).isEmpty()));
    }

/**
     * Builds {@code Memory's Fading Glimpse} ({@code 101200}): 3 blood; {@code [obf]} D move an
     * uncontrolled minion from prey's uncontrolled region to bottom of crypt and move all its
     * blood to prey's pool; {@code [OBF]} move 1 of its blood to acting vampire instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder memorysFadingGlimpse(String id) {
        return ActionCardHelpers.actionCard(id, "Memory's Fading Glimpse", "obf", null, 3, false, false)
                .gameAction(memorysFadingAction(false))
                .gameAction(memorysFadingAction(true));
    }

/**
     * Builds {@code Mesmerize} ({@code 101205}): +1 stealth; {@code [dom]} D steal equipment from
     * an ally; {@code [DOM]} D steal equipment from a younger vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mesmerize(String id) {
        BiPredicate<View, View> equipOnAlly = (actor, v) -> ActionCardHelpers.isEquipment_ActionWave14(v)
                && v.attachedToId()
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> isAlly().test(actor.game(), host) && isReady().test(actor.game(), host))
                        .isPresent();
        BiPredicate<View, View> equipOnYoungerVamp = (actor, v) -> ActionCardHelpers.isEquipment_ActionWave14(v)
                && v.attachedToId()
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host)
                                && isReady().test(actor.game(), host)
                                && LibraryCardSupport.capacityOf(host) < LibraryCardSupport.capacityOf(actor))
                        .isPresent();
        return ActionCardHelpers.actionCard(id, "Mesmerize", "dom", null, 0, 0, false)
                .gameAction(stealEquipmentAction(equipOnAlly, vampireWith("dom")))
                .gameAction(stealEquipmentAction(equipOnYoungerVamp, vampireWithSuperior("dom")));
    }

/**
     * Builds {@code Mesu Bedshet} ({@code 101206}): Ministry, 1 blood, +1 stealth; reveal top card
     * of crypt; if Ministry, move to uncontrolled and add 2 blood if younger; else shuffle crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mesuBedshet(String id) {
        return ActionCardHelpers.actionCard(id, "Mesu Bedshet", null, "Ministry", 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView top = ctrl.crypt().getFirst();
                                    boolean isMinistry = top.optionalCard()
                                            .map(c -> "Ministry".equalsIgnoreCase(c.get(Card.CLAN)))
                                            .orElse(false);
                                    if (isMinistry) {
                                        top.moveTo(Region.UNCONTROLLED);
                                        int actorCap = ActionCardHelpers.capacityOf(action.actingMinion());
                                        if (ActionCardHelpers.capacityOf(top) < actorCap) {
                                            top.set(Attributes.BLOOD, top.optionalInteger(Attributes.BLOOD, 0) + 2);
                                        }
                                        ctrl.reconcile();
                                    } else {
                                        ctrl.shuffle(ctrl.crypt());
                                    }
                                }))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty())));
    }

/**
     * Builds {@code Mind of a Child} ({@code 101212}): 3 blood; {@code [dem]} D attach to a
     * vampire (cannot play cards requiring Disciplines; burn as +1 stealth action); {@code [DEM]}
     * as above, and -1 capacity (min 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mindOfAChild(String id) {
        return ActionCardHelpers.actionCard(id, "Mind of a Child", "dem", null, 3, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, -1, "Mind of a Child (-1 capacity)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .assignable(vampireWith("dem"))
                        .usable(readyWithBlood(3))
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(readyWithBlood(3))
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Mind of a Child")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

/**
     * Builds {@code New Management} ({@code 101280}): do not replace until after this action; D
     * take control of a location that is free or costs 1 blood or pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder newManagement(String id) {
        BiPredicate<View, View> cheapLocation = (actor, v) -> v.isInPlay()
                && !v.isContested()
                && !actor.controllerId().equals(v.controllerId())
                && isLocationPermanent().test(actor.game(), v)
                && v.optionalCard().map(ActionCardsMtoO::isFreeOrCostOne).orElse(false);
        return CardBuilder.create(id)
                .name("New Management")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                        .ifPresent(loc -> MinionActionResolvers.transferPermanentControl(game, loc, action.actingPlayer()))))
                        .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(cheapLocation))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(cheapLocation))));
    }

/**
     * Builds {@code New Moon Sigil} ({@code 101281}): 2 blood, burn option, +1 stealth, max 1 per
     * vampire; {@code [spi]} attach to a vampire you control for 1 optional maneuver each combat;
     * {@code [SPI]} also allows burning 2 blood for +1 stealth during an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder newMoonSigil(String id) {
        BiPredicate<View, View> ownVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        return ActionCardHelpers.actionCard(id, "New Moon Sigil", "spi", null, 2, false, true)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(attachToTargetWithLevelAction(ownVamp, 1, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("spi")))
                .gameAction(attachToTargetWithLevelAction(ownVamp, 1, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("spi")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("New Moon Sigil: Burn 2 Blood for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.STEALTH, 1, "New Moon Sigil (+1 stealth)")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2))));
    }

/**
     * Builds {@code Night Moves} ({@code 101283}): {@code [obf]} D bleed predator or prey at +3
     * stealth (excess above 1 pool ignored); {@code [OBF]} as above at +6 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nightMoves(String id) {
        return ActionCardHelpers.actionCard(id, "Night Moves", "obf", 0)
                .gameAction(nightMovesAction(3, vampireWith("obf")))
                .gameAction(nightMovesAction(6, vampireWithSuperior("obf")));
    }

private static GameActionDefinitionBuilder nightMovesAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .bleed()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            int bleed = action.bleedAmount();
                            if (bleed > 1) {
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - (bleed - 1));
                            }
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            List<UUID> targets = new java.util.ArrayList<>(2);
                            if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                targets.add(ctrl.prey().id());
                            }
                            if (ctrl.predator() != null && !ctrl.predator().isOusted()
                                    && !targets.contains(ctrl.predator().id())) {
                                targets.add(ctrl.predator().id());
                            }
                            return targets;
                        })
                        .build())
                .assignable(assignable)
                .usable(isReadyAndUnlocked());
    }

/**
     * Builds {@code Nosferatu Performance Art} ({@code 101301}): cost 2, Nosferatu (+1 stealth if
     * capacity > 5); D send a Toreador to torpor OR burn a location requiring Toreador.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nosferatuPerformanceArt(String id) {
        BiPredicate<Game, View> targetToreadorOrLoc = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && ((isVampire().test(game, v) && isReady().test(game, v) && hasClan("Toreador").test(game, v))
                        || (isLocationPermanent().test(game, v)
                                && v.optionalCard()
                                        .map(c -> "Toreador".equalsIgnoreCase(c.get(Card.CLAN)))
                                        .orElse(false)));
        return ActionCardHelpers.actionCard(id, "Nosferatu Performance Art", null, 2)
                .clan("Nosferatu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth((game, action) -> action.actingMinion()
                                        .integerValue(Attributes.CAPACITY, 0).value() > 5 ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .map(game::getView)
                                        .ifPresent(target -> {
                                            if (isVampire().test(game, target)) {
                                                game.queue().push(Events.changeMinionRegion(
                                                        target.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                            } else {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> targetToreadorOrLoc.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(targetToreadorOrLoc))));
    }

/**
     * Builds {@code Of Noble Blood} ({@code 101315}): 1 blood, +1 stealth, requires ready
     * Primogen, Title; attach to a non-titled non-Caitiff Camarilla vampire with capacity > 5 to
     * represent Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ofNobleBlood(String id) {
        BiPredicate<Game, View> targetVamp = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && isNonTitled().test(game, v)
                && !hasClan("Caitiff").test(game, v)
                && ActionCardHelpers.capacityOf(v) > 5;
        return ActionCardHelpers.actionCard(id, "Of Noble Blood", null, null, 1, false, false)
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            v.attachView(card);
                                            action.actingPlayer().reconcile();
                                        }))))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(targetVamp))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(targetVamp))));
    }

/**
     * Builds {@code Off Kilter} ({@code 101316}): Samedi, +1 stealth action; gain 1 pool. If you
     * do not have the Edge, you get the Edge; otherwise you may burn the Edge to gain 1 additional
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder offKilter(String id) {
        return ActionCardHelpers.actionCard(id, "Off Kilter", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ActionCardHelpers.gainPool(ctrl, 1);
                                    game.view().setEdgeHolder(ctrl.id());
                                }))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), (g, s) -> !ActionCardHelpers.hasTheEdge().test(g, s))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ActionCardHelpers.gainPool(ctrl, 1);
                                    if (OPTION_BURN.equals(action.optionalString(Attributes.OPTION).orElse(OPTION_KEEP))
                                            && game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        game.view().clearEdge();
                                        ActionCardHelpers.gainPool(ctrl, 1);
                                    }
                                }))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_KEEP, "Keep the Edge"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_BURN, "Burn the Edge for +1 pool")))
                                .build())
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.hasTheEdge())));
    }

private static List<UUID> preyUncontrolledIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.uncontrolled().stream().map(View::id).toList();
    }

private static GameActionDefinitionBuilder stealEquipmentAction(
            BiPredicate<View, View> filter, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action
                                .optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                .ifPresent(eq -> LibraryCardSupport.transferEquipmentOrRetainer(game, eq, actor));
                        }))
                .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(filter))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(filter)));
    }
}
