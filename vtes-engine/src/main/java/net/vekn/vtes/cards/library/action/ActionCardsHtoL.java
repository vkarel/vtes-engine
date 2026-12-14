package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasTrait;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAdvanced;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.providerNotUsedThisTurn;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

import static net.vekn.vtes.effects.standard.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (51 cards, alphabetical).
 */
public final class ActionCardsHtoL {

    private ActionCardsHtoL() {
    }

    /**
     * Registers part 1 of ActionCardsHtoL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, haqimsLawLeadership("100885"));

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

        add(cards, harmony("100888"));

        add(cards, harvestRites("100889"));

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

        add(cards, haunt("100893"));

        add(cards, theHaunting("100894"));

        add(cards, havenHunting("100896"));

        add(cards, healingTouch("100901"));

        add(cards, heartOfDarkness("100902"));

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

        add(cards, hiddenPathways("100917"));

        add(cards, hiveMind("100931"));

        add(cards, horseshoes("100937"));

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
                                                                                View actingVamp = parentAction.actingMinion();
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

        add(cards, illegalism("100952"));

        add(cards, CardBuilder.create("100955")
                                        .name("Illusory Resources")
                                        .type("Action")
                                        .disciplines("chi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100961")
                                        .name("Imperial Decree")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100988")
                                        .name("Inquisition")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, insideDirt("100990"));

        add(cards, CardBuilder.create("100999")
                                        .name("Intimidation")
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
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, jackOfBothSides("101016"));

        add(cards, jarTheSoul("101021"));

        add(cards, CardBuilder.create("101028")
                                        .name("Judgment: Camarilla Segregation")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(readyWithBlood(1)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101028:unlock_burn")
                                                        .name("Judgment: Camarilla Segregation (Burn 1 Pool)")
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
                                                                                                        .isEmpty()
                                                                                        && subject != null
                                                                                        && !controlledNonCamarillaVampireIds(
                                                                                                        game, subject.id())
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                        provider, subject)
                                                                        && providerNotUsedThisTurn("101028:unlock_burn")
                                                                                        .test(game, provider, subject))
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(
                                                                                p -> p.markUsedThisTurn("101028:unlock_burn"));
                                                                if (av.controller() instanceof PlayerView player) {
                                                                        StandardGameActions.payPool(game, player, 1);
                                                                }
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101028:burn")
                                                        .name("Judgment: Camarilla Segregation (Burn Non-Camarilla Vampire)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()
                                                                                        && subject != null
                                                                                        && !controlledNonCamarillaVampireIds(
                                                                                                        game, subject.id())
                                                                                                        .isEmpty()))
                                                        .usable(providerInPlay())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .candidates(av -> controlledNonCamarillaVampireIds(
                                                                                        av.game(), av.controllerId()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                net.vekn.vtes.views.View vamp = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                vamp.burn(net.vekn.vtes.enums.Region.ASH_HEAP);
                                                                av.provider()
                                                                                .filter(net.vekn.vtes.views.View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game, card));
                                                                game.reconcile();
                                                        })));

        add(cards, CardBuilder.create("101029")
                                        .name("Judgment: Death to the Brujah!")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(readyWithBlood(1))));

        add(cards, kaymakliBarrier("101034"));

        add(cards, CardBuilder.create("101041")
                                        .name("Keystone Kine")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel nec obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(0)
                                                                        .baseBleed((game, action) -> action.effectDisciplines()
                                                                                        .contains("nec") ? 1 : 0)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> net.vekn.vtes.effects.standard.MinionActionResolvers
                                                                                        .resolveKeystoneKineAction(
                                                                                                        game,
                                                                                                        action,
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("cel"),
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("obf"))))
                                                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline(
                                                                        "cel", "nec", "obf"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("cel", "nec", "obf"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101043")
                                        .name("Khabar: Glory")
                                        .type("Action")
                                        .clan("Banu Haqim")
                                        .unique()
                                        .predatorOustPoolBonus(4, false)
                                        .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, false))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                            View actor = action.actingMinion();
                                                                            action.sourceCard()
                                                                                                        .ifPresent(card -> {
                                                                                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                                                actor.attachView(card);
                                                                                                                game.checkContest(card);
                                                                                                                actor.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                game.reconcile();
                                                                                                        });
                                                                        }))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null
                                                                                        && !game.view().optionalBoolean(
                                                                                                        Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN,
                                                                                                        false))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101043:unlock_burn")
                                                        .name("Khabar: Glory (Burn During Unlock Phase)")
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
                                                        .usable(providerControlledBySubject())
                                                        .evaluate((game, av) -> av.provider()
                                                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                                                        .ifPresent(card -> {
                                                                                StandardGameActions.burnPermanentToAshHeap(
                                                                                                game, card);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, khabarLoyalty("101045"));

        add(cards, CardBuilder.create("101046")
                                        .name("Khazar's Diary (Endless Night)")
                                        .type("Action")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, kindredIntelligence("101050"));

        add(cards, CardBuilder.create("101055")
                                        .name("Kindred Spirits")
                                        .type("Action")
                                        .disciplines("dem")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                        .assignable(vampireWith("dem"))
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
                                                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 2 of ActionCardsHtoL (16 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101061")
                                        .name("Kiss of Lachesis")
                                        .type("Action")
                                        .disciplines("tem ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101083")
                                        .name("Leech")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                        isMinion(),
                                                                        isAlly(),
                                                                        anyOf(hasTrait("mortal"), hasTrait("ghoul"),
                                                                                        hasTrait("mage"))))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101085")
                                        .name("Legacy")
                                        .type("Action")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(2)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::resolveLegacyAction))
                                                        .assignable(allOf(isVampire(), isAdvanced(), not(isMerged())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101089")
                                        .name("Legal Manipulations")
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
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, legendOfTheLeopard("101090"));

        add(cards, CardBuilder.create("101092")
                                        .name("Legion")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), hasMinCapacity(8)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, libertyClubIntrigue("101101"));

        add(cards, CardBuilder.create("101105")
                                        .name("Lifeless Tongues")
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

        add(cards, CardBuilder.create("102229")
                                        .name("Line Brawl")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveStealPoolAction(game, action,
                                                                                                        1)))
                                                        .argument(StandardGameActions.otherMethuselahTargetArgument())
                                                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, littleMountainCemetery("101113"));

        add(cards, CardBuilder.create("101118")
                                        .name("Lock")
                                        .type("Action")
                                        .disciplines("def")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("def"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101119")
                                        .name("Loki's Gift")
                                        .type("Action")
                                        .disciplines("pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101123")
                                        .name("Lord of Serenity")
                                        .type("Action")
                                        .disciplines("obe for")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(readyWithBlood(3))));

        add(cards, loss("101124"));

        add(cards, CardBuilder.create("101132")
                                        .name("Lunatic Eruption")
                                        .type("Action")
                                        .disciplines("dem")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(readyWithBlood(2))));

        add(cards, lureOfTheSerpent("101134"));
    }

private static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

private static List<CardView> equipmentOrRetainersInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    return t != null && (t.contains(ActionCardHelpers.EQUIPMENT_TYPE) || t.contains(ActionCardHelpers.RETAINER_TYPE));
                }).orElse(false))
                .toList();
    }

/**
     * Builds {@code Haqim's Law: Leadership} ({@code 100885}): Banu Haqim, +1 stealth action.
     * Each Methuselah who controls any of the oldest ready Banu Haqim gains 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder haqimsLawLeadership(String id) {
        return ActionCardHelpers.actionCard(id, "Haqim's Law: Leadership", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<View> readyAssamites = game.views()
                                            .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                    && hasClan("Banu Haqim").test(game, v))
                                            .toList();
                                    int maxCap = readyAssamites.stream()
                                            .mapToInt(LibraryCardSupport::capacityOf)
                                            .max()
                                            .orElse(-1);
                                    if (maxCap < 0) {
                                        return;
                                    }
                                    readyAssamites.stream()
                                            .filter(v -> LibraryCardSupport.capacityOf(v) == maxCap)
                                            .map(View::controllerId)
                                            .distinct()
                                            .forEach(pid -> ActionCardHelpers.gainPool(game.view().player(pid), 2));
                                }))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Harmony} ({@code 100888}): Daughter of Cacophony, +1 stealth; D prey burns 3
     * pool for each {@code Choir} you control and burn all those copies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder harmony(String id) {
        return ActionCardHelpers.actionCard(id, "Harmony", null, "Daughter of Cacophony", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnChoirsForPreyPoolLoss(game, action, 3)))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Harvest Rites} ({@code 100889}): 1 blood, +1 stealth, Sabbat; attach to
     * acting vampire (once each turn when hunting, gain 1 additional blood; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder harvestRites(String id) {
        return ActionCardHelpers.actionCard(id, "Harvest Rites", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.attachActionCardToView(game, action, a, card -> { });
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bonus_blood")
                        .name("Harvest Rites: Gain 1 Additional Blood on Hunt")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.addBloodUpToCapacity(a, 1);
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

/**
     * Builds {@code Haunt} ({@code 100893}): 1 blood, +1 stealth; {@code [nec]} attach to a
     * location you control (max 1 per location); {@code [NEC]} D burn a location that does not
     * require Giovanni.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder haunt(String id) {
        BiPredicate<View, View> ownLoc = (actor, v) -> v.isInPlay() && !v.isContested()
                && isLocationPermanent().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        BiPredicate<Game, View> nonGiovanniLoc = (game, v) -> v.isInPlay() && !v.isContested()
                && isLocationPermanent().test(game, v)
                && !v.optionalCard().map(c -> "Giovanni".equalsIgnoreCase(c.get(Card.CLAN))).orElse(false);
        return ActionCardHelpers.actionCard(id, "Haunt", "nec", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(loc -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            loc.attachView(card);
                                            action.actingPlayer().reconcile();
                                        }))))
                        .argument(actorScopedCardArgument(ownLoc))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(ownLoc))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(ActionCardHelpers.inPlayCardArgument_Wave16(nonGiovanniLoc))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(nonGiovanniLoc))));
    }

/**
     * Builds {@code Haven Hunting} ({@code 100896}): +1 stealth, Anarch; put in play; burn at
     * end of combat involving an Anarch you control (both ready) to start another combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder havenHunting(String id) {
        return ActionCardHelpers.actionCard(id, "Haven Hunting", null, null, 0, 0, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recombat")
                        .name("Haven Hunting: Burn to Continue Combat")
                        .combat(CombatEffectDefinition.builder(id + ":recombat_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> {
                                    combat.setPressContinues(true);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                })
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentCombat()
                                        .map(c -> c.isCombatant(subject.id()) && c.areBothCombatantsReadyAndStaying())
                                        .orElse(false)));
    }

/**
     * Builds {@code Healing Touch} ({@code 100901}): cost 1, +1 stealth; {@code [cel]} unlock a
     * younger controlled vampire; {@code [obe]} add up to 2 life to a damaged ally; {@code [OBE]}
     * rescue a vampire from torpor and add 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder healingTouch(String id) {
        BiPredicate<View, View> youngerControlledLocked = (actor, target) -> isVampire().test(actor.game(), target)
                && isLocked().test(actor.game(), target)
                && actor.controllerId().equals(target.controllerId())
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return ActionCardHelpers.actionCard(id, "Healing Touch", "obe cel", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(youngerControlledLocked))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsOtherReadyMinion(youngerControlledLocked))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> ActionCardHelpers.healAllyLife(ally, 2))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(damagedAlly))))
                .gameAction(ActionCardHelpers.rescueTorporAction(1, 1, vampireWithSuperior("obe"), torporVamp));
    }

/**
     * Builds {@code Heart of Darkness} ({@code 100902}): 2 blood; {@code [ser]} attach to acting
     * vampire (treats aggravated damage as normal; any minion can burn as D action); {@code [SER]}
     * also prevents 1 damage each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heartOfDarkness(String id) {
        return ActionCardHelpers.actionCard(id, "Heart of Darkness", "ser", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .treatAggravatedAsNormal(true)
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ser"), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ser"), false))
                .providedGameAction(MinionActionResolvers.burnInPlayCardAction(id));
    }

/**
     * Builds {@code Hidden Pathways} ({@code 100917}): 1 blood; {@code [obf]} put in play (your
     * minions get +1 stealth on non-bleed actions directed at prey; any minion can burn as D
     * action; max 1); {@code [OBF]} as above at +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hiddenPathways(String id) {
        return ActionCardHelpers.actionCard(id, "Hidden Pathways", "obf", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireWith("obf"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Hidden Pathways: +1 Stealth on Non-Bleed Action vs Prey")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Hidden Pathways"))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentAction()
                                        .map(a -> a.isDirected() && a.definition().actionKind() != ActionKind.BLEED
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)))
                .providedGameAction(ActionCardHelpers.burnCardAsDirectedAction(id, "Hidden Pathways"));
    }

/**
     * Builds {@code Hive Mind} ({@code 100931}): 1 blood, +1 stealth; {@code [san]} unlock this
     * Blood Brother and another ready Blood Brother of same circle; {@code [SAN]} add 3 blood to
     * a Blood Brother of same circle in uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hiveMind(String id) {
        return ActionCardHelpers.actionCard(id, "Hive Mind", "san", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .ifPresent(bb -> bb.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("san"), hasClan(ActionCardHelpers.BLOOD_BROTHER_CLAN)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !ActionCardHelpers.otherReadyCircleBloodBrothers(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> ActionCardHelpers.otherReadyCircleBloodBrothers(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                        .ifPresent(unc -> ActionCardHelpers.addBlood(unc, 3))))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(ActionCardHelpers.BLOOD_BROTHER_CLAN)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !uncontrolledCircleBloodBrothers(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> uncontrolledCircleBloodBrothers(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Horseshoes} ({@code 100937}): {@code [pot]} D inflict 1 unpreventable damage
     * on a ready minion; {@code [POT]} D inflict 2 unpreventable damage on a ready minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder horseshoes(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        return ActionCardHelpers.actionCard(id, "Horseshoes", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> inflictUnpreventableDamage(game, t, 1))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> inflictUnpreventableDamage(game, t, 2))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion))));
    }

/**
     * Builds {@code Illegalism} ({@code 100952}): Anarch, multi-discipline D bleed: {@code [cel]}
     * unlock if successful, {@code [chi]} +1 stealth, {@code [pre]} +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder illegalism(String id) {
        return ActionCardHelpers.actionCard(id, "Illegalism", "cel chi pre", null, 0, 0, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseBleed((game, action) -> action.effectDisciplines().contains("pre") ? 1 : 0)
                                .baseStealth((game, action) -> action.effectDisciplines().contains("chi") ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = StandardGameActions.resolveBleedAction(game, action);
                                    if (dealt > 0 && action.effectDisciplines().contains("cel")) {
                                        action.actingMinion().set(Attributes.LOCKED, false);
                                    }
                                }))
                        .argument(OptionChoiceArgument.multiDiscipline("cel", "chi", "pre"))
                        .assignable(allOf(
                                net.vekn.vtes.cards.CardRequirements.vampireWithAny("cel", "chi", "pre"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()));
    }

private static void inflictDamage(Game game, View target, int amount) {
        int blood = target.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(target, amount);
        } else {
            target.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

private static void inflictUnpreventableDamage(Game game, View target, int amount) {
        if (isAlly().test(game, target)) {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

/**
     * Builds {@code Inside Dirt} ({@code 100990}): Nosferatu antitribu; D burn the Edge to burn 3
     * blood from a ready vampire controlled by another Methuselah, or burn 3 pool from your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder insideDirt(String id) {
        return ActionCardHelpers.actionCard(id, "Inside Dirt", null, "Nosferatu antitribu", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    game.view().clearEdge();
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(game, tid))
                                            .ifPresent(target -> {
                                                if (target instanceof PlayerView player) {
                                                    StandardGameActions.payPool(game, player, 3);
                                                } else {
                                                    ActionCardHelpers.burnUpToBlood(target, 3);
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD, EntityType.PLAYER)
                                .candidates(av -> {
                                    List<UUID> targets = new ArrayList<>();
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                        targets.add(ctrl.prey().id());
                                    }
                                    av.game().views()
                                            .filter(v -> isVampire().test(av.game(), v) && isReady().test(av.game(), v)
                                                    && !ctrl.id().equals(v.controllerId()))
                                            .map(View::id)
                                            .forEach(targets::add);
                                    return targets;
                                })
                                .build())
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.hasTheEdge())));
    }

/**
     * Builds {@code Jack of Both Sides} ({@code 101016}): 1 blood, +2 stealth; vampire equips or
     * employs an equipment or retainer from hand with cost reduced by 1 pool or up to 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder jackOfBothSides(String id) {
        return ActionCardHelpers.actionCard(id, "Jack of Both Sides", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.equipOrEmployFromHand(game, action, 1, 2)))
                        .assignable(isVampire())
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !equipmentOrRetainersInHand(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> equipmentOrRetainersInHand(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Jar the Soul} ({@code 101021}): +1 stealth; {@code [nec]} D lock a ready
     * minion; {@code [NEC]} as above and burn 1 blood or life from the target minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder jarTheSoul(String id) {
        BiPredicate<Game, View> readyUnlockedMinion = allOf(isMinion(), isReady(), isUnlocked());
        return ActionCardHelpers.actionCard(id, "Jar the Soul", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> {
                                    t.set(Attributes.LOCKED, true);
                                    if (isAlly().test(game, t)) {
                                        int life = Math.max(0, t.optionalInteger(Attributes.LIFE, 0) - 1);
                                        t.set(Attributes.LIFE, life);
                                        if (life <= 0) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    t.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                        }
                                    } else if (t.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(t, 1);
                                    }
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))));
    }

/**
     * Builds {@code Kaymakli Barrier} ({@code 101034}): 1 pool, Unique; D attach to younger ready
     * vampire (controller keeps control; cannot block undirected actions; directed actions cost
     * +1 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kaymakliBarrier(String id) {
        return ActionCardHelpers.actionCard(id, "Kaymakli Barrier", null, null, 0, 1, true, false)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasBarrier = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(v -> v.isInPlay()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    return hasBarrier && ctx.actionType() == net.vekn.vtes.enums.GameActionType.ACTION
                            ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.CONTROLLER, action.actingPlayerId())))))
                        .assignable(isVampire())
                        .usable(allOf(readyWithPool(1), (game, s) -> !ActionCardHelpers.youngerReadyVampires(game, s).isEmpty()))
                        .argument(ActionCardHelpers.youngerReadyVampireArg()));
    }

/**
     * Builds {@code Khabar: Loyalty} ({@code 101045}): Banu Haqim, +1 stealth action; add 2 blood
     * to a younger Banu Haqim in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder khabarLoyalty(String id) {
        return ActionCardHelpers.actionCard(id, "Khabar: Loyalty", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> LibraryCardSupport.youngerUncontrolledClanIds(av.game(), av.subject().orElse(null), "Banu Haqim"))
                                .build())
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> !LibraryCardSupport.youngerUncontrolledClanIds(game, subject, "Banu Haqim").isEmpty())));
    }

/**
     * Builds {@code Kindred Intelligence} ({@code 101050}): Nosferatu, +1 stealth action; move the
     * top card from your crypt to your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kindredIntelligence(String id) {
        return ActionCardHelpers.actionCard(id, "Kindred Intelligence", null, "Nosferatu", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    List<CardView> crypt = ctrl.crypt();
                                    if (!crypt.isEmpty()) {
                                        crypt.get(0).moveTo(Region.UNCONTROLLED);
                                        ctrl.reconcile();
                                    }
                                }))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> !game.view().player(subject.controllerId()).crypt().isEmpty())));
    }

/**
     * Builds {@code Legend of the Leopard} ({@code 101090}): Osebo, 1 blood, +1 stealth action;
     * D inflict 1 damage on a ready vampire controlled by your predator or prey, or take control
     * of an ally controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legendOfTheLeopard(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && CryptCardHelpers.isControlledByPredatorOrPrey(actor, v);
        return ActionCardHelpers.actionCard(id, "Legend of the Leopard", null, "Osebo", 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    if (isAlly().test(game, target)) {
                                        MinionActionResolvers.transferAllyControl(game, target, action.actingPlayer());
                                    } else {
                                        inflictDamage(game, target, 1);
                                    }
                                })))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(targetFilter))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(targetFilter))));
    }

/**
     * Builds {@code Liberty Club Intrigue} ({@code 101101}): +1 stealth, requires ready titled
     * non-Anarch vampire; choose 1..2 ready Anarch vampires with capacity &le; 5 -> lock them with
     * {@code SKIP_NEXT_UNLOCK}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder libertyClubIntrigue(String id) {
        BiPredicate<Game, View> smallAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.ANARCH).test(game, v)
                && ActionCardHelpers.capacityOf(v) <= 5;
        return CardBuilder.create(id)
                .name("Liberty Club Intrigue")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    for (UUID tid : ActionCardHelpers.parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        ActionCardHelpers.findView(game, tid).ifPresent(v -> {
                                            v.set(Attributes.LOCKED, true);
                                            v.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                        });
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> smallAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(smallAnarch))));
    }

/**
     * Builds {@code Little Mountain Cemetery} ({@code 101113}): Samedi, +1 stealth action; acting
     * Samedi and all younger Samedi in your uncontrolled region each gain 1 blood from the bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder littleMountainCemetery(String id) {
        return ActionCardHelpers.actionCard(id, "Little Mountain Cemetery", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                    for (UUID uncId : LibraryCardSupport.youngerUncontrolledClanIds(game, actor, "Samedi")) {
                                        LibraryCardSupport.findView_ActionWave14(game, uncId).ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 1));
                                    }
                                }))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Loss} ({@code 101124}): cost 1 blood; {@code [qui]} D burn an equipment or
     * location on a minion controlled by your predator or prey; {@code [QUI]} D bleed +2 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder loss(String id) {
        BiPredicate<View, View> targetOnPredOrPreyMinion = (actor, v) -> {
            if (!ActionCardHelpers.isEquipment(v) && !isLocationPermanent().test(actor.game(), v)) {
                return false;
            }
            return v.optionalId(Attributes.ATTACHED_TO)
                    .flatMap(hostId -> actor.game().views().filter(h -> hostId.equals(h.id())).findFirst())
                    .filter(host -> isMinion().test(actor.game(), host)
                            && CryptCardHelpers.isControlledByPredatorOrPrey(actor, host))
                    .isPresent();
        };
        return ActionCardHelpers.actionCard(id, "Loss", "qui", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardHelpers::burnTargetCard))
                        .argument(ActionCardHelpers.actorScopedCardArgument(targetOnPredOrPreyMinion))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(targetOnPredOrPreyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(readyWithBlood(1)));
    }

/**
     * Builds {@code Lure of the Serpent} ({@code 101134}): 1 blood; {@code [ser]} D steal a
     * retainer controlled by another vampire; {@code [SER]} D steal an ally controlled by another
     * Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lureOfTheSerpent(String id) {
        BiPredicate<View, View> otherVampRetainer = (actor, v) -> ActionCardHelpers.isRetainer(v)
                && v.attachedToId()
                        .filter(hid -> !hid.equals(actor.id()))
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host) && isReady().test(actor.game(), host))
                        .isPresent();
        BiPredicate<View, View> otherPlayerAlly = (actor, v) -> isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return ActionCardHelpers.actionCard(id, "Lure of the Serpent", "ser", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                        .ifPresent(ret -> LibraryCardSupport.transferEquipmentOrRetainer(game, ret, actor));
                                }))
                        .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(otherVampRetainer))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(otherVampRetainer))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .targetMinion()
                                        .ifPresent(ally -> MinionActionResolvers.transferAllyControl(game, ally, action.actingPlayer()))))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(otherPlayerAlly))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(otherPlayerAlly))));
    }

/**
     * Builds {@code The Haunting} ({@code 100894}): max 1 per minion; {@code [dem]} D attach to a
     * minion (burns 1 blood/life during their unlock phase; any minion can burn as an action);
     * {@code [DEM]} +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theHaunting(String id) {
        BiPredicate<Game, View> targetMinion = allOf(isMinion(), isReady(), notHasAttachedCard(id));
        return ActionCardHelpers.actionCard(id, "The Haunting", "dem", null, 0, false, false)
                .gameAction(theHauntingAction(targetMinion, 0, vampireWith("dem")))
                .gameAction(theHauntingAction(targetMinion, 1, vampireWithSuperior("dem")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("The Haunting: Burn 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable(allOf(
                                net.vekn.vtes.cards.CardRequirements.isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject != null
                                && provider.attachedToId()
                                        .flatMap(hid -> ActionCardHelpers.findView(game, hid))
                                        .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            src.attachedToId()
                                    .flatMap(hid -> ActionCardHelpers.findView(game, hid))
                                    .ifPresent(host -> {
                                        if (isAlly().test(game, host)) {
                                            ActionCardHelpers.inflictDamage(game, host, 1);
                                        } else {
                                            ActionCardHelpers.burnUpToBlood(host, 1);
                                        }
                                    });
                            game.reconcile();
                        })))
                .providedGameAction(MinionActionResolvers.burnInPlayCardAction(id));
    }

private static GameActionDefinitionBuilder theHauntingAction(
            BiPredicate<Game, View> targetMinion, int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> action
                                .sourceCard().ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    action.actingPlayer().reconcile();
                                }))))
                .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(targetMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetMinion)));
    }

private static List<View> uncontrolledCircleBloodBrothers(Game game, View subject) {
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> hasClan(ActionCardHelpers.BLOOD_BROTHER_CLAN).test(game, v)
                        && net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .map(v -> (View) v)
                .toList();
    }
}
