package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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
import net.vekn.vtes.effects.ModifierCombatWave25Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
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
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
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
 * Library cards sorted Sa–Sl (ignoring leading "The ").
 */
public final class LibraryCardsSaToSl {

    private LibraryCardsSaToSl() {
    }

    /**
     * Registers part 1 of LibraryCardsSaToSl (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101665")
                                        .name("Saatet-ta")
                                        .type("Ally")
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave22Factories.sabbatInquisitor("101666"));

        add(cards, PoliticalWave22Factories.sabbatPriest("101667"));

        add(cards, PoliticalWave22Factories.sabbatThreat("101668"));

        add(cards, CardBuilder.create("101669")
                        .name("Sacrament of Carnage")
                        .type("Combat")
                        .disciplines("pot")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101669:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101669:inf",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("pot"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101669:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101669:sup",
                                                StrikeKind.SPECIAL,
                                                3,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101670")
                        .name("Sacr\u00e9-C\u0153ur Cathedral, France")
                        .type("Equipment")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(2))));

        add(cards, PoliticalWave13Factories.sacrifice("101671"));

        add(cards, CardBuilder.create("101672")
                                        .name("Sacrificial Lamb")
                                        .type("Action")
                                        .disciplines("obf")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obf"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obf"))
                                                        .usable(readyWithBlood(3))));

        add(cards, CardBuilder.create("101673")
                        .name("Safe Passage")
                        .type("Action Modifier")
                        .disciplines("obe for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("for"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obe"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obe"))
                                .usable(isReady())));

        add(cards, ReactionWave24Factories.saltOfThoth("101674"));

        add(cards, CardBuilder.create("101675")
                                        .name("Samuel Haight")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(5))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("101676")
                        .name("San Lorenzo de El Escorial, Spain")
                        .type("Equipment")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101677")
                        .name("San Nicol\u00e1s de los Servitas")
                        .type("Equipment")
                        .clan("Lasombra")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(readyWithBlood(2))));

        add(cards, CombatWave9Factories.sanguinaryWind("101678"));

        add(cards, CombatWave9Factories.sanguineEntrapment("101679"));

        add(cards, CardBuilder.create("101680")
                                        .name("Sanguine Instruction")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.theSargonFragment("101681"));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "101682", "Saturday-Night Special", 1, 1, DamageType.NORMAL, true, false, false, 1));

        add(cards, CardBuilder.create("102257")
                                        .name("Saulot's Avenging Fist")
                                        .type("Master")
                                        .clan("Salubri")
                                        .poolCost(2)
                                        .unique()
                                        .archetype()
                                        .attributeEffect(Attributes.STRENGTH, 1)
                                        .gameAction(StandardGameActions.salubriArchetypeMaster(2, false))
                                        .providedGameAction(StandardGameActions.saulotsAvengingFistRush()));

        add(cards, CardBuilder.create("102258")
                                        .name("Saulot's Guiding Wisdom")
                                        .type("Master")
                                        .clan("Salubri")
                                        .poolCost(1)
                                        .unique()
                                        .archetype()
                                        .attributeEffect(Attributes.TITLE, Title.VOTES_2)
                                        .gameAction(StandardGameActions.salubriArchetypeMaster(1, true))
                                        .providedGameAction(StandardGameActions.saulotsGuidingWisdomAbstain())
                                        .providedGameAction(StandardGameActions.saulotsGuidingWisdomEndCombat()));

        add(cards, CardBuilder.create("102259")
                                        .name("Saulot's Healing Touch")
                                        .type("Master")
                                        .clan("Salubri")
                                        .unique()
                                        .archetype()
                                        .gameAction(StandardGameActions.salubriArchetypeMaster(0, false))
                                        .providedGameAction(StandardGameActions.saulotsHealingTouchHeal())
                                        .rescueCostModifier((game, source, actor, target) ->
                                                actor != null && target != null
                                                        && source.optionalId(Attributes.ATTACHED_TO)
                                                                .filter(actor.id()::equals).isPresent()
                                                        && !hasClan("Tremere").test(game, target)
                                                        ? -2
                                                        : 0));

        add(cards, ReactionWave24Factories.savannahRunner("101683"));

        add(cards, CombatWave19Factories.saveFace("101684"));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "101685", "Sawed-Off Shotgun", 2, 3, DamageType.NORMAL, false, true, false, 1));

        add(cards, CardBuilder.create("101686")
                        .name("Scalpel Tongue")
                        .type("Action Modifier / Reaction")
                        .disciplines("cel pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) ->
                                                StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                                .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                                .assignable(vampireWithAll("cel", "pre"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        hasReferendumVotedVampire())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) ->
                                                StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                                .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                                .assignable(vampireWithAll("cel", "pre"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        hasReferendumVotedVampire())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) ->
                                                StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                                .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                                .assignable(vampireWithAllSuperior("cel", "pre"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        hasReferendumVotedVampire())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) ->
                                                StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                                .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                                .assignable(vampireWithAllSuperior("cel", "pre"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        hasReferendumVotedVampire()))));

        add(cards, AllyRetainerFactories.scapelliMechanic("101687"));

        add(cards, ActionWave20Factories.scarletLore("101688"));

        add(cards, CombatWave19Factories.scattershot("101689"));

        add(cards, ActionWave20Factories.schreckNet("101690"));

        add(cards, ReactionWave24Factories.scobax("101691"));

        add(cards, CardBuilder.create("101692")
                        .name("Scorn of Adonis")
                        .type("Action Modifier")
                        .clan("Toreador")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onReferendumResolved((game, referendum, effect) -> {
                                            for (UUID pid : referendum.playersCastingVotes(VoteSide.AGAINST)) {
                                                game.view().players().stream()
                                                        .filter(p -> pid.equals(p.id()))
                                                        .findFirst()
                                                        .ifPresent(p -> StandardGameActions.payPool(game, p, 1));
                                            }
                                        }))
                                .assignable(vampireOfClan("Toreador"))
                                .usable(allOf(isReady(), isPoliticalAction()))));

        add(cards, CardBuilder.create("101693")
                        .name("Scorpion Sting")
                        .type("Combat")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101693:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "101693:inf", 1, DamageType.NORMAL, false, false, false)))
                                .assignable(vampireWith("ani"))
                                .usable(inCombatRange(CombatRange.CLOSE))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101693:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "101693:sup", 1, DamageType.NORMAL, false, true, false)))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(inCombatRange(CombatRange.CLOSE))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.scorpionsTouch("101694"));

        add(cards, PoliticalWave13Factories.scourge("101695"));

        add(cards, CombatWave15Factories.scourgeOfAlecto("101696"));

        add(cards, CardBuilder.create("101697")
                        .name("Scourge of the Enochians")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101698")
                                        .name("Scouting Mission")
                                        .type("Action")
                                        .disciplines("dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> addBloodToUncontrolledTarget(
                                                                                                        action, 2)))
                                                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD))
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                hasYoungerUncontrolledVampire()))));

        add(cards, CardBuilder.create("102292")
                                        .name("Screamer")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Hecata")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102292:minus_stealth")
                                                        .name("Screamer: Burn for -1 Stealth")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(
                                                                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        ActionState.MODIFY_ACTION,
                                                                                        ActionState.SELECT_BLOCKERS,
                                                                                        ActionState.BLOCK_ATTEMPT)))
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || provider.region() != Region.READY
                                                                                || provider.isContested()
                                                                                || !(subject instanceof PlayerView ctrl)
                                                                                || !ctrl.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null) {
                                                                        return false;
                                                                }
                                                                UUID actingPlayerId = action.actingPlayerId();
                                                                return ctrl.optionalId(Attributes.PREDATOR)
                                                                                .map(actingPlayerId::equals).orElse(false)
                                                                                || ctrl.optionalId(Attributes.PREY)
                                                                                                .map(actingPlayerId::equals)
                                                                                                .orElse(false);
                                                        })
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> StandardGameActions
                                                                                .burnPermanentToAshHeap(game, p));
                                                                game.view().currentAction().ifPresent(action -> action.set(
                                                                                Attributes.STEALTH,
                                                                                action.optionalInteger(Attributes.STEALTH, 0)
                                                                                                - 1));
                                                                game.reconcile();
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102292:fail_action")
                                                        .name("Screamer: Burn to Fail Action Directed at Your Ally")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(ActionState.SELECT_BLOCKERS)))
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || provider.region() != Region.READY
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || !action.isDirected()
                                                                                || action.blockingMinionId().isPresent()
                                                                                || !action.attemptedBlockerIds().isEmpty()
                                                                                || !action.declinedBlockPlayerIds().isEmpty()
                                                                                || action.attachedEffects().stream().anyMatch(
                                                                                                e -> e.effectKind() == GameActionType.REACTION)) {
                                                                        return false;
                                                                }
                                                                return action.targetMinion()
                                                                                .filter(t -> isAlly().test(game, t)
                                                                                                && subject.id().equals(
                                                                                                                t.controllerId()))
                                                                                .isPresent();
                                                        })
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> StandardGameActions
                                                                                .burnPermanentToAshHeap(game, p));
                                                                game.view().currentAction().ifPresent(ActionView::failAction);
                                                                game.reconcile();
                                                        })));

        add(cards, PoliticalWave13Factories.screwTheMasquerade("101699"));

        add(cards, ActionWave16Factories.scrounging("101700"));

        add(cards, ReactionWave24Factories.scryTheHearthstone("101701"));

        add(cards, CardBuilder.create("101702")
                        .name("Scrying of Secrets")
                        .type("Action Modifier")
                        .disciplines("aus")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102260")
                        .name("Sculpt the Flesh")
                        .type("Combat")
                        .clan("Tzimisce")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102260:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "102260:inf_strike", 0, DamageType.AGGRAVATED, false, false, false))
                                        .build())
                                .assignable(allOf(vampireWith("pro"), hasClan("Tzimisce")))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102260:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("102260:sup_strike", StrikeKind.HAND_STRIKE)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    UUID opposingId = combat.opposingMinionId(striker.id());
                                                    if (opposing.kind() != StrikeKind.DODGE) {
                                                        int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                                        if (dmg > 0) {
                                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                                    .packetId(combat.nextDamageSequence())
                                                                    .targetMinionId(opposingId)
                                                                    .sourceKind(DamageSourceKind.MINION)
                                                                    .sourceEntityId(striker.id())
                                                                    .sourceCardId("102260")
                                                                    .damageType(DamageType.NORMAL)
                                                                    .initialAmount(dmg)
                                                                    .build());
                                                        }
                                                    }
                                                    if (source != null && game.hasView(opposingId)) {
                                                        View opposingMinion = game.getView(opposingId);
                                                        View cardToAttach = source.optionalId(Attributes.SOURCE_CARD)
                                                                .filter(game::hasView)
                                                                .map(game::getView)
                                                                .orElse(source);
                                                        if (cardToAttach.optionalCard().isPresent()) {
                                                            cardToAttach.moveTo(Region.IN_PLAY);
                                                            opposingMinion.attachView(cardToAttach);
                                                            game.reconcile();
                                                        }
                                                    }
                                                })
                                                .build())
                                        .build())
                                .assignable(allOf(vampireWithSuperior("pro"), hasClan("Tzimisce")))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102260:unlock_burn")
                                .name("Sculpt the Flesh: Burn 1 Blood or Life")
                                .use()
                                .mandatory()
                                .assignable(isPlayer())
                                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.isUsedThisTurn()
                                        && subject != null
                                        && provider.attachedTo()
                                                .filter(host -> host.isInPlay()
                                                        && subject.id().equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                                                .isPresent())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    provider.markUsedThisTurn();
                                    provider.attachedTo().ifPresent(host -> {
                                        String hostName = host.optionalCard().map(Card::name).orElse("minion");
                                        if (isVampire().test(game, host)) {
                                            if (host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(host, 1);
                                                game.view().appendActionLogDetail(
                                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                        hostName + " burned 1 blood");
                                            }
                                        } else {
                                            int life = host.optionalInteger(Attributes.LIFE, 0);
                                            if (life > 1) {
                                                host.set(Attributes.LIFE, life - 1);
                                            } else {
                                                host.set(Attributes.LIFE, 0);
                                                game.queue().pushFirst(net.vekn.vtes.events.Events.changeMinionRegion(
                                                        host.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                            }
                                            game.view().appendActionLogDetail(
                                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                    hostName + " burned 1 life");
                                        }
                                    });
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("102260:burn_card")
                                .name("Burn Sculpt the Flesh (+1 Stealth)")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed((game, action) -> action != null && action.sourceCard()
                                                .flatMap(View::attachedTo)
                                                .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                                .map(ctrl -> !ctrl.equals(action.actingPlayerId()))
                                                .orElse(false))
                                        .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                            card.attachedTo().ifPresent(host -> host.detachView(card));
                                            card.burn(Region.ASH_HEAP);
                                            game.reconcile();
                                            game.view().appendCurrentActionLogDetail("burned Sculpt the Flesh");
                                        })))
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && provider.attachedTo().isPresent())));

        add(cards, CardBuilder.create("101703")
                        .name("Seal of Veddartha")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                .usable(readyWithPool(1))));

        add(cards, MasterWave12Factories.seattleCommittee("101704"));
    }

    /**
     * Registers part 2 of LibraryCardsSaToSl (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101705")
                        .name("Second Sight")
                        .type("Conviction")
                        .gameAction(convictionAttachAction("101705", "Put Second Sight on Imbued"))
                        .providedGameAction(GameActionDefinitionBuilder.create("101705:intercept")
                                .name("Second Sight: Burn for +1 Intercept")
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Second Sight"))
                                .assignable(isImbued())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                        && isReady().test(game, subject)
                                        && !subject.isUsedInAction("101705")
                                        && game.view().currentAction()
                                                .flatMap(a -> a.actingMinion())
                                                .map(actor -> !isImbued().test(game, actor))
                                                .orElse(false)
                                        && canGainIntercept().test(game, subject))
                                .evaluate((game, av) -> {
                                    av.subject().ifPresent(s -> s.markUsedInAction("101705"));
                                    av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                                    game.reconcile();
                                }))
                        .providedGameAction(GameActionDefinitionBuilder.create("101705:stealth")
                                .name("Second Sight: Burn for -1 Monster Intercept")
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept for monsters (Second Sight)",
                                                (game, action, eff) -> action.blockingMinion()
                                                        .map(m -> !isImbued().test(game, m))
                                                        .orElse(false)))
                                .assignable(isImbued())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                        && !subject.isUsedInAction("101705")
                                        && isActingMinion().test(game, subject))
                                .evaluate((game, av) -> {
                                    av.subject().ifPresent(s -> s.markUsedInAction("101705"));
                                    av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("101706")
                        .name("Second Tradition: Domain")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain"))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain")
                                        .evenIfNotNeeded()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(subject -> subject.set(Attributes.LOCKED, false))))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock))
                                .variableBloodCost((game, av) -> 1)));

        add(cards, CardBuilder.create("101707")
                                        .name("Secret Horde")
                                        .type("Master")
                                        .investment()
                                        .poolCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(0)
                                                                        .max(av -> av.game().view().player(av.controllerId())
                                                                                        .pool())
                                                                        .unit("pool")
                                                                        .build())
                                                        .variablePoolCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                                                        .evaluate((game, av) -> {
                                                                PlayerView player = game.view().player(av.controllerId());
                                                                int x = av.optionalInteger(Attributes.AMOUNT, 0);
                                                                if (x <= 0) {
                                                                        StandardGameActions.discardPlayedMasterCard(game, av);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "Secret Horde (X=0) burns immediately");
                                                                } else {
                                                                        StandardGameActions.putPlayedMasterInPlay(game, av,
                                                                                        player);
                                                                        av.provider().ifPresent(
                                                                                        card -> card.set(Attributes.BLOOD,
                                                                                                        2 * x));
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "Secret Horde enters with " + (2 * x)
                                                                                                        + " blood");
                                                                }
                                                                game.reconcile();
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101707:withdraw")
                                                        .name("Secret Horde: Move 1 Blood to Pool")
                                                        .master()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                                                                PlayerView player = game.view().player(av.controllerId());
                                                                player.set(Attributes.POOL, player.pool() + 1);
                                                                if (remaining <= 0) {
                                                                        card.set(Attributes.BLOOD, 0);
                                                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                                                } else {
                                                                        card.set(Attributes.BLOOD, remaining);
                                                                }
                                                                game.reconcile();
                                                        }))));

        add(cards, MasterWave21Factories.theSecretLibraryOfAlexandria("101708"));

        add(cards, PoliticalWave13Factories.theSecretMustBeKept("101709"));

        add(cards, MasterWave21Factories.secretPassage("101710"));

        add(cards, CardBuilder.create("101711")
                                        .name("Secure Haven")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .subtype("Haven")
                                        .poolCost(1)
                                        .hostImmuneToOtherPlayerActions(false)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(allOf(
                                                                                        anyOf(isReady(), inRegion(
                                                                                                        Region.TORPOR)),
                                                                                        (game, minion) -> minion.attachedViews()
                                                                                                        .stream()
                                                                                                        .noneMatch(att -> att
                                                                                                                        .isInPlay()
                                                                                                                        && !att.isContested()
                                                                                                                        && att.optionalCard()
                                                                                                                                        .map(c -> "Haven"
                                                                                                                                                        .equalsIgnoreCase(
                                                                                                                                                                        c.get(Card.SUBTYPE)))
                                                                                                                                        .orElse(false))))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> {
                                                                                UUID ctrlId = av.controllerId();
                                                                                return av.game().views()
                                                                                                .filter(v -> ctrlId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isMinion().test(
                                                                                                                av.game(), v))
                                                                                                .filter(v -> anyOf(isReady(),
                                                                                                                inRegion(Region.TORPOR))
                                                                                                                .test(av.game(), v))
                                                                                                .filter(v -> v.attachedViews()
                                                                                                                .stream()
                                                                                                                .noneMatch(att -> att
                                                                                                                                .isInPlay()
                                                                                                                                && !att.isContested()
                                                                                                                                && att.optionalCard()
                                                                                                                                                .map(c -> "Haven"
                                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                                                c.get(Card.SUBTYPE)))
                                                                                                                                                .orElse(false)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                StandardGameActions.putPlayedMasterInPlay(game, av, target);
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("101711:burn_on_torpor")
                                                        .name("Secure Haven: Burn When Host Goes to Torpor")
                                                        .onMinionEnterTorpor()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(haven -> {
                                                                                if (!haven.isInPlay() || haven.isContested()) {
                                                                                        return;
                                                                                }
                                                                                UUID torporedId = context.subjectId();
                                                                                if (torporedId != null
                                                                                                && haven.optionalId(
                                                                                                                Attributes.ATTACHED_TO)
                                                                                                                .map(torporedId::equals)
                                                                                                                .orElse(false)) {
                                                                                        if (game.hasView(torporedId)) {
                                                                                                game.getView(torporedId)
                                                                                                                .detachView(haven);
                                                                                        }
                                                                                        haven.burn(Region.ASH_HEAP);
                                                                                        game.reconcile();
                                                                                }
                                                                        }))));

        add(cards, CardBuilder.create("101712")
                        .name("Seduction")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), asActionIsAnnounced()))
                                .argument(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), asActionIsAnnounced()))
                                .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))));

        add(cards, CardBuilder.create("101713")
                                        .name("Seeds of Corruption")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102338")
                        .name("Seeds of Terror")
                        .type("Action Modifier")
                        .path("Cathari")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD:1")))
                                .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD:1"))
                                        .forbidsBlock((game, action, effect, blocker) -> effect
                                                .optionalId(Attributes.TARGET_MINION)
                                                .map(blocker.id()::equals)
                                                .orElse(false)))
                                .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                                .assignable(allOf(vampireWithAnySuperior("obf", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReady(), canPayBlood(1), existsViewMatching(allOf(isVampire(), isReady()))))));

        add(cards, CombatUtilityFactories.selectiveSilence("101714"));

        add(cards, EquipmentCardFactories.meleeWeapon(
                        "101715", "Sengir Dagger", 2, 0, DamageType.AGGRAVATED, true, false));

        add(cards, ActionCardFactories.senseDeath("101716"));

        add(cards, CardBuilder.create("101717")
                        .name("Sense the Savage Way")
                        .type("Reaction")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sense the Savage Way"))
                                .assignable(allOf(vampireWith("ani"), hasMinCapacity(7)))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(allOf(vampireWithSuperior("ani"), hasMinCapacity(7)))
                                .usable(StandardGameActions::canMinionAttemptUnlockBlock)));

        add(cards, ModifierReactionWave18Factories.senseTheSin("101718"));

        add(cards, MasterCardFactories.senseVibrations("101719"));

        add(cards, ActionCardFactories.senseVitality("101720"));

        add(cards, CardBuilder.create("101721")
                                        .name("Sensory Deprivation")
                                        .type("Action")
                                        .disciplines("chi")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(readyWithBlood(3))));

        add(cards, ActionWave20Factories.sensoryOverload("101722"));

        add(cards, CardBuilder.create("102339")
                        .name("Sentry Signal")
                        .type("Reaction")
                        .path("Caine")
                        .disciplines("ani tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(allOf(vampireWithAny("ani", "tha"), hasPath("Caine")))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Sentry Signal"))
                                .assignable(allOf(vampireWithAnySuperior("ani", "tha"), hasPath("Caine")))
                                .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, PoliticalWave22Factories.seraph("101723"));

        add(cards, ModifierReactionFactories.seraphsSecond("101724"));

        add(cards, ModifierReactionWave11Factories.serenadingTheKami("101725"));

        add(cards, MasterWave17Factories.sermonOfCaine("101726"));

        add(cards, CombatWave15Factories.serpentsNumbingKiss("101727"));

        add(cards, CardBuilder.create("101728")
                                        .name("Serpentis")
                                        .type("Master")
                                        .disciplineMasterEffects("ser")
                                        .gameAction(StandardGameActions.disciplineMaster("ser")));

        add(cards, CardBuilder.create("101729")
                                        .name("Servitor of Irad")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ReactionWave24Factories.setsCall("101730"));

        add(cards, CardBuilder.create("101731")
                                        .name("Set's Curse")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(2))));

        add(cards, EquipmentActionWave14Factories.shaalFragment("101732"));

        add(cards, CardBuilder.create("101733")
                        .name("Shackles of Enkidu")
                        .type("Equipment")
                        .clan("Gangrel")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Gangrel"))
                                .usable(readyWithPool(2))));

        add(cards, AllyRetainerFactories.shade("101734"));

        add(cards, CardBuilder.create("101735")
                        .name("Shadow Body")
                        .type("Combat")
                        .disciplines("obt")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101735:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101735:inf", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("obt"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101735:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101735:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    ActionView parentAction = combat.parentAction().orElse(null);
                                                    boolean canContinue = parentAction != null
                                                            && striker != null
                                                            && striker.id().equals(parentAction.actingMinionId())
                                                            && parentAction.outcome().orElse(null) == ActionOutcome.BLOCKED
                                                            && parentAction.actionKind() != ActionKind.BLEED
                                                            && parentAction.actionKind() != ActionKind.POLITICAL;
                                                    if (canContinue) {
                                                        combat.setContinueActionAfterCombat(true);
                                                    }
                                                })
                                                .build()))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(canPayBlood(1))));

        add(cards, ModifierCombatWave25Factories.shadowBoxing("101736"));

        add(cards, CardBuilder.create("102280")
                        .name("Shadow Cast")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cast"))
                                .assignable(vampireWith("obl"))
                                .usable(isReady())
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usablePostAction()
                                        .onAttach(StandardGameActions::attachShadowCast))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(ActionView::isDirected)
                                                .orElse(false)))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.SHADOW_CAST_STEALTH)
                                .name("Shadow Cast: Burn for +1 Stealth")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cast")
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(isReady())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && Optional.of(subject.id()).equals(provider.attachedToId())
                                        && game.view().currentAction()
                                                .filter(ActionView::isDirected)
                                                .flatMap(ActionView::targetPlayerId)
                                                .map(tp -> tp.equals(provider.optionalId(Attributes.TARGET_PLAYER).orElse(null)))
                                                .orElse(false))));

        add(cards, CardBuilder.create("102281")
                        .name("Shadow Cloak")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cloak"))
                                .assignable(vampireWith("obl"))
                                .usable(isReady())
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usablePostAction()
                                        .onAttach(StandardGameActions::attachShadowCloak))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(isReady())
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND)));

        add(cards, CardBuilder.create("101737")
                                        .name("Shadow Court Satyr")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Gangrel antitribu")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Gangrel antitribu"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave9Factories.shadowFeint("101738"));

        add(cards, CardBuilder.create("101739")
                                        .name("Shadow of Taint")
                                        .type("Action")
                                        .disciplines("val dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("val"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("val"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionWave16Factories.shadowOfTheBeast("101740"));

        add(cards, CombatUtilityFactories.shadowOfTheWolf("101741"));

        add(cards, CombatCardFactories.shadowParasite("101742"));

        add(cards, CardBuilder.create("101743")
                        .name("Shadow Play")
                        .type("Action Modifier")
                        .disciplines("obt")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Play"))
                                .assignable(vampireWith("obt"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 2, "+2 stealth from Shadow Play"))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("102294")
                        .name("Shadow Sentinel")
                        .type("Reaction")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.SHADOW_SENTINEL_PLAYED, true))))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                        (game, subject) -> subject != null
                                                && !subject.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.SHADOW_SENTINEL_PLAYED, true))))
                                .argument(StandardGameActions.lockedReadyWraithOrZombieAllyTargetArgument(
                                        Attributes.TARGET_MINION))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                        (game, subject) -> subject != null
                                                && !subject.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false)
                                                && game != null
                                                && game.views().anyMatch(v -> StandardGameActions.isEligibleShadowSentinelAlly(
                                                        game, v, subject.controllerId()))))));

        add(cards, CardBuilder.create("102305")
                        .name("Shadow Shift")
                        .type("Combat")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWith("obl"))
                                .usable(canGainLimitedAdditionalStrike()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("obl"))));
    }

    /**
     * Registers part 3 of LibraryCardsSaToSl (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CombatUtilityFactories.shadowStep("101744"));

        add(cards, CombatCardFactories.shadowStrike("101745"));

        add(cards, ActionWave16Factories.shadowTwin("101746"));

        add(cards, CardBuilder.create("101747")
                                        .name("Shadowed Eyes")
                                        .type("Action")
                                        .disciplines("aus obt")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "obt"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "obt"))
                                                        .usable(readyWithBlood(1))));

        add(cards, MasterWave12Factories.shakar("101748"));

        add(cards, MasterWave17Factories.shakarTheHunt("101749"));

        add(cards, AllyRetainerFactories.shaman("101750"));

        add(cards, CardBuilder.create("101751")
                                        .name("Shambling Hordes")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .disciplines("nec")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false, 4,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, CardBuilder.create("101752")
                        .name("Shame")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("red"))
                                .usable(canPayConviction(2))));

        add(cards, CardBuilder.create("101753")
                                        .name("Shanty Town Hunting Ground")
                                        .type("Master")
                                        .clan("Nosferatu antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Nosferatu antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, ReactionWave24Factories.shapeMastery("101754"));

        add(cards, CardBuilder.create("102244")
                                        .name("The Shard, London")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .alternateCostSource(StandardGameActions.theShardAlternateCostSource())
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.theShardPayPool())
                                        .providedGameAction(StandardGameActions.theShardPayBlood())
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.THE_SHARD_STEAL,
                                                        "Steal The Shard, London",
                                                        isVampire(),
                                                        (g, a) -> a.actingMinion()
                                                                        .filter(m -> hasClan("Ventrue").test(g, m))
                                                                        .isPresent() ? 1 : 0)));

        add(cards, ActionWave20Factories.sharedNightmare("101755"));

        add(cards, CombatWave23Factories.sharedStrength("101756"));

        add(cards, CardBuilder.create("101757")
                                        .name("Shatter the Gate")
                                        .type("Action")
                                        .clan("Baali")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Baali"),
                                                                isInfernal(),
                                                                hasMinCapacity(9)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.shatteredMirror("101758"));

        add(cards, CardBuilder.create("101759")
                                        .name("Shattering")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("chi dem pro")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave9Factories.shatteringBlow("101760"));

        add(cards, CardBuilder.create("101761")
                                        .name("Shattering Crescendo")
                                        .type("Action")
                                        .disciplines("mel pro")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mel"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mel"))
                                                        .usable(readyWithBlood(1))));

        add(cards, ActionWave16Factories.sheepdog("101762"));

        add(cards, CardBuilder.create("101763")
                                        .name("Shell Break")
                                        .type("Action")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101764")
                        .name("Shell Game")
                        .type("Action Modifier")
                        .disciplines("san")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("san"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("san"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101765")
                                        .name("Shepherd's Innocence")
                                        .type("Action")
                                        .disciplines("ani")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(2))));

        add(cards, ReactionWave24Factories.shilmuloDeception("101766"));

        add(cards, CardBuilder.create("101767")
                        .name("Shilmulo Tarot")
                        .type("Equipment")
                        .clan("Ravnos")
                        .unique()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                            View equipment = action.sourceCard().orElse(null);
                                            if (equipment != null && equipment.isInPlay()) {
                                                PlayerView ctrl = game.getView(equipment.controllerId(), PlayerView.class);
                                                for (CardView card : ctrl.library().stream().limit(2).toList()) {
                                                    card.moveTo(Region.REMOVED);
                                                    card.set(Attributes.ATTACHED_TO, equipment.id());
                                                }
                                                game.reconcile();
                                            }
                                        }))
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(isReadyAndUnlocked()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101767:store")
                                .name("Shilmulo Tarot: Store Top Library Card")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && subject.id().equals(provider.controllerId())
                                        && game.view().phase() == Phase.UNLOCK
                                        && subject.id().equals(game.view().activePlayerId())
                                        && provider.optionalInteger(Attributes.SHILMULO_TAROT_STORED_ROUND, -1)
                                                != game.view().optionalInteger(Attributes.ROUND, 1)
                                        && !game.getView(provider.controllerId(), PlayerView.class).library().isEmpty())
                                .evaluate((game, av) -> av.provider().ifPresent(equipment -> {
                                    int round = game.view().optionalInteger(Attributes.ROUND, 1);
                                    equipment.set(Attributes.SHILMULO_TAROT_STORED_ROUND, round);
                                    PlayerView ctrl = game.getView(equipment.controllerId(), PlayerView.class);
                                    ctrl.library().stream().findFirst().ifPresent(card -> {
                                        card.moveTo(Region.REMOVED);
                                        card.set(Attributes.ATTACHED_TO, equipment.id());
                                    });
                                    game.reconcile();
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("101767:draw")
                                .name("Shilmulo Tarot: Draw Stored Card (or Library)")
                                .use()
                                .optionalLibraryDrawSource()
                                .drawReplacementSelfDeclinable(true)
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .selections(0, 1)
                                        .candidates(av -> av.provider()
                                                .map(eq -> eq.attachedViews().stream().map(View::id).toList())
                                                .orElse(List.of()))
                                        .build())
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && subject.id().equals(provider.controllerId())
                                        && !provider.attachedViews().isEmpty()
                                        && provider.attachedTo()
                                                .filter(bearer -> bearer.region() == Region.READY
                                                        && hasClan("Ravnos").test(game, bearer))
                                                .isPresent())
                                .evaluate((game, av) -> {
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    java.util.Optional<UUID> targetOpt = av.optionalId(Attributes.TARGET_CARD);
                                    if (targetOpt.isPresent() && game.hasView(targetOpt.get())) {
                                        View target = game.getView(targetOpt.get());
                                        if (target instanceof CardView cv) {
                                            cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                            cv.set(Attributes.INDEX, player.hand().size());
                                            cv.moveTo(Region.HAND);
                                            game.reconcile();
                                            return;
                                        }
                                    }
                                    StandardGameActions.declineCurrentDrawReplacement(player, av);
                                })));

        add(cards, CardBuilder.create("101768")
                                        .name("Shock Troops")
                                        .type("Master")
                                        .poolCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasAnyTitle(Title.ARCHBISHOP,
                                                                                                        Title.CARDINAL,
                                                                                                        Title.REGENT))))));

        add(cards, MasterCardFactories.shortTermInvestment("101769"));

        add(cards, CombatWave19Factories.shotgunRitual("101770"));

        add(cards, CombatWave19Factories.shoulderDrop("101771"));

        add(cards, CardBuilder.create("101772")
                                        .name("Show of Force")
                                        .type("Action")
                                        .disciplines("pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true))
                                                        .assignable(vampireWithAll("pot", "pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true))
                                                        .assignable(vampireWithAllSuperior("pot", "pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101773")
                        .name("Shroud Mastery")
                        .type("Action Modifier")
                        .disciplines("nec")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("nec"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("nec"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101774")
                        .name("Shroud of Absence")
                        .type("Action Modifier")
                        .disciplines("dom obt")
                        .combatEffect(CombatEffectDefinition.builder("101774:sce")
                                .duration(CombatEffectDuration.ROUND)
                                .strikeDefinition(StrikeDefinition.builder("101774:sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Absence"))
                                .assignable(vampireWithAll("dom", "obt"))
                                .usable(allOf(isReady(), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Absence")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "101774:sce")))
                                .assignable(vampireWithAllSuperior("dom", "obt"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102295")
                                        .name("Shroud of Decay")
                                        .type("Action")
                                        .disciplines("obl")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveShroudOfDecayInferior))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveShroudOfDecaySuperior))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreySevenAshHeapCards()))));

        add(cards, CardBuilder.create("101775")
                        .name("Shroud of Night")
                        .type("Action Modifier")
                        .disciplines("obt")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Night"))
                                .assignable(vampireWith("obt"))
                                .usable(allOf(isReady(), not(isBleedAction()), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Night"))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(allOf(isReady(), canGainStealth()))));

        add(cards, CardBuilder.create("101776")
                        .name("Shroudsight")
                        .type("Action Modifier")
                        .disciplines("nec")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("nec"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("nec"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101777")
                                        .name("Sibyl's Tongue")
                                        .type("Action")
                                        .clan("Malkavian antitribu")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Malkavian antitribu"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101778")
                        .name("Side Strike")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101778:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWithSuperior("cel"))
                                .usable(canGainLimitedAdditionalStrike())));

        add(cards, CardBuilder.create("101779")
                        .name("Sideslip")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.dodgeStrikeEffect("101779:inf"))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101779:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subject()
                                                .ifPresent(s -> s.markUsedInCombatRound("101779:sup"))))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(
                                        hasPendingDamage(),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedInCombatRound("101779:sup")))));

        add(cards, CardBuilder.create("101780")
                                        .name("Sight Beyond Sight")
                                        .type("Master")
                                        .clan("Salubri")
                                        .burnOption()
                                        .unique()
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Salubri"))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(hasClan("Salubri"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, CardBuilder.create("101781")
                        .name("The Signet of King Saul")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave9Factories.silenceOfDeath("101782"));

        add(cards, ReactionWave24Factories.sinsOfTheCauchemar("101783"));

        add(cards, CardBuilder.create("101784")
                                        .name("Siphon")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101785")
                        .name("Sire's Index Finger")
                        .type("Equipment")
                        .unique()
                        .frenzyImmune()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101786")
                        .name("Siren's Lure")
                        .type("Action Modifier")
                        .disciplines("mel cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("cel"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("mel"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("mel"))
                                .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 4 of LibraryCardsSaToSl (22 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, ActionWave16Factories.siresCommandChilderInherit("101787"));

        add(cards, CardBuilder.create("101788")
                                        .name("Sixth Tradition: Destruction")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101789")
                                        .name("Skaald")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Gangrel"),
                                                                isNonTitled(),
                                                                hasMinCapacity(5)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101790")
                        .name("Skin of Night")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101790:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.RESOLVE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .treatAggravatedAsNormal(true))
                                .assignable(vampireWith("for"))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101790:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .treatAggravatedAsNormal(true)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))
                                .usable(hasPendingDamage())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101791")
                        .name("Skin of Rock")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101791:inf")
                                        .duration(CombatEffectDuration.ROUND)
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
                                .assignable(vampireWith("for"))
                                .usable(hasPendingDamage())
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101791:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))
                                .usable(hasPendingDamage())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101792")
                        .name("Skin of Steel")
                        .type("Combat")
                        .disciplines("for")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("for"))
                                .usable(allOf(canPayBlood(1), hasPendingDamage())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.CONTINUE)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(canPayBlood(1), hasPendingDamage()))));

        add(cards, CombatUtilityFactories.skinOfTheAdder("101793"));

        add(cards, CardBuilder.create("101794")
                        .name("Skin of the Chameleon")
                        .type("Action Modifier")
                        .disciplines("vis tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("tha"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("vis"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("vis"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CombatWave19Factories.skinTrap("101795"));

        add(cards, ActionCardFactories.skullduggery("101796"));

        add(cards, ModifierCombatWave25Factories.slakeTheThirst("101797"));

        add(cards, CardBuilder.create("101798")
                        .name("Slam")
                        .type("Combat")
                        .disciplines("pot")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "101798:inf", 2, DamageType.NORMAL, false)))
                                .assignable(vampireWith("pot"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "101798:sup", 2, DamageType.NORMAL, false))
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.CLOSE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(canPayBlood(1))));

        add(cards, AllyRetainerFactories.theSlashers("101799"));

        add(cards, CardBuilder.create("101800")
                                        .name("The Slaughterhouse")
                                        .type("Master")
                                        .location()
                                        .clan("Harbinger of Skulls")
                                        .poolCost(1)
                                        .burnOption()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), hasClan("Harbinger of Skulls")))))
                                        .providedGameAction(StandardGameActions.slaughterhouseBurnLibrary()));

        add(cards, CardBuilder.create("101801")
                                        .name("Slaughtering the Herd")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost(2)
                                        .actionModifier(LibraryActionModifiers.actionCardAlliesCannotBlockBleed())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> action.targetMinion()
                                                                                                        .ifPresent(target -> {
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                card.set(Attributes.ACTING_MINION,
                                                                                                                                action.actingMinionId());
                                                                                                                target.attachView(
                                                                                                                                card);
                                                                                                                game.reconcile();
                                                                                                        }))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> {
                                                                                PlayerView actorPlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                if (predId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> predId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .filter(v -> anyOf(isReady(),
                                                                                                                inRegion(Region.TORPOR))
                                                                                                                .test(av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                readyWithBlood(2),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                UUID predId = game.view()
                                                                                                .player(subject.controllerId())
                                                                                                .predatorId();
                                                                                return predId != null && game.views().anyMatch(
                                                                                                v -> predId.equals(v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && isVampire().test(
                                                                                                                                game,
                                                                                                                                v)
                                                                                                                && anyOf(isReady(),
                                                                                                                                inRegion(Region.TORPOR))
                                                                                                                                .test(game, v));
                                                                        }))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101801:burn_self")
                                                        .name("Slaughtering the Herd: Burn 4 Blood to Burn")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isActivePlayer(),
                                                                isReady(),
                                                                canPayBlood(4)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> av.subject().ifPresent(vampire -> {
                                                                StandardGameActions.payBlood(vampire, 4);
                                                                av.provider().ifPresent(card -> {
                                                                        vampire.detachView(card);
                                                                        card.burn(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                });
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "burned 4 blood to burn Slaughtering the Herd");
                                                        })))
                                        .trigger(TriggerDefinitionBuilder.create("101801:burn_on_caster_leave_ready")
                                                        .name("Slaughtering the Herd: Burn When Acting Vampire Leaves Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(card -> {
                                                                                if (!card.isInPlay()) {
                                                                                        return;
                                                                                }
                                                                                UUID leftId = context.subjectId();
                                                                                if (leftId != null
                                                                                                && card.optionalId(
                                                                                                                Attributes.ACTING_MINION)
                                                                                                                .map(leftId::equals)
                                                                                                                .orElse(false)) {
                                                                                        card.optionalId(Attributes.ATTACHED_TO)
                                                                                                        .filter(game::hasView)
                                                                                                        .ifPresent(hostId -> game
                                                                                                                        .getView(hostId)
                                                                                                                        .detachView(card));
                                                                                        card.burn(Region.ASH_HEAP);
                                                                                        game.reconcile();
                                                                                }
                                                                        }))));

        add(cards, MasterWave17Factories.slaveAuction("101802"));

        add(cards, ActionCardFactories.sleepOfReason("101803"));

        add(cards, CardBuilder.create("101804")
                        .name("Sleep Unseen")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obf"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101805")
                        .name("The Sleeping Mind")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock((game, action, effect, blocker) -> effect
                                                .optionalId(Attributes.TARGET_MINION)
                                                .map(blocker.id()::equals)
                                                .orElse(false)))
                                .argument(StandardGameActions.lockedReadyVampireTargetArgument(Attributes.TARGET_MINION))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        existsViewMatching(allOf(isVampire(), isReady(), isLocked())))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .onAttach((game, action, effect) -> action.set(Attributes.MINIONS_CANNOT_UNLOCK, true)))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, ActionWave16Factories.sleightOfHand("101806"));

        add(cards, CardBuilder.create("101807")
                        .name("The Slow Withering")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101808")
                                        .name("Slum Hunting Ground")
                                        .type("Master")
                                        .clan("Nosferatu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Nosferatu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));
    }
}
