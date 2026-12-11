package net.vekn.vtes.cards.library.retainer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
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
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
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
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Retainer library card registrations (54 cards, alphabetical).
 */
public final class RetainerCards {

    private RetainerCards() {
    }

    /**
     * Registers part 1 of RetainerCards (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, camarillaVitaeSlave("100286"));

        add(cards, chariggerTheAxe("100331"));

        add(cards, CardBuilder.create("100335")
                                        .name("Charnas the Imp")
                                        .type("Retainer")
                                        .clan("Tremere")
                                        .bloodCost(1)
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .map(target -> !target.controllerId()
                                                                                                        .equals(action.actingPlayerId()))
                                                                                        .orElse(false))
                                                                        .resolveAction((game, action) -> {
                                                                                View retainer = action.optionalId(
                                                                                                Attributes.SOURCE_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .orElse(null);
                                                                                View target = action.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .orElse(null);
                                                                                if (retainer != null && target != null) {
                                                                                        retainer.set(Attributes.LIFE, 1);
                                                                                        retainer.set(Attributes.CONTROLLER,
                                                                                                        target.controllerId());
                                                                                        retainer.moveTo(Region.IN_PLAY);
                                                                                        target.attachView(retainer);
                                                                                        game.checkContest(retainer);
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.minionTargetArgument(isReady(),
                                                                        Region.READY))
                                                        .assignable(vampireOfClan("Tremere"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (g, s) -> g != null && existsViewMatching(
                                                                                        allOf(isMinion(), isReady()))
                                                                                        .test(g, s)))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100335:unlock_damage")
                                                        .name("Charnas the Imp: Deal 1 Damage to Employer")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(inPhase(Phase.UNLOCK), isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.attachedToId().map(subject.id()::equals)
                                                                                        .orElse(false))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                actionView.subject().ifPresent(employer -> {
                                                                                        if (employer.optionalCard()
                                                                                                        .map(Card::isAlly)
                                                                                                        .orElse(false)) {
                                                                                                int life = employer
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0);
                                                                                                int nextLife = Math.max(0,
                                                                                                                life - 1);
                                                                                                employer.set(Attributes.LIFE,
                                                                                                                nextLife);
                                                                                                if (nextLife <= 0) {
                                                                                                        game.queue().push(Events
                                                                                                                        .changeMinionRegion(
                                                                                                                                        employer.id(),
                                                                                                                                        Region.ASH_HEAP,
                                                                                                                                        RegionChangeCause.CARD_EFFECT));
                                                                                                }
                                                                                        } else {
                                                                                                int blood = employer
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0);
                                                                                                if (blood >= 1) {
                                                                                                        StandardGameActions
                                                                                                                        .payBlood(employer,
                                                                                                                                        1);
                                                                                                } else {
                                                                                                        game.queue().push(Events
                                                                                                                        .changeMinionRegion(
                                                                                                                                        employer.id(),
                                                                                                                                        Region.TORPOR,
                                                                                                                                        RegionChangeCause.CARD_EFFECT));
                                                                                                }
                                                                                        }
                                                                                });
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100335:reattach")
                                                        .name("Charnas the Imp: Choose New Employer")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.attachedToId().isEmpty()
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && existsViewMatching(allOf(isMinion(), isReady()))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.minionTargetArgument(isReady(),
                                                                        Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                provider.set(Attributes.CONTROLLER,
                                                                                                target.controllerId());
                                                                                target.attachView(provider);
                                                                        }))));

        add(cards, CardBuilder.create("100338")
                                        .name("Childling Muse")
                                        .type("Retainer")
                                        .clan("Malkavian")
                                        .poolCost(1)
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                                                        host -> "Malkavian".equals(host.value(Attributes.CLAN).value()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 1,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Malkavian"))
                                                        .usable(readyWithPool(1))));

        add(cards, corpseBalloon("100427"));

        add(cards, corpseMinion("100428"));

        add(cards, CardBuilder.create("100476")
                                        .name("Crypt's Sons")
                                        .type("Retainer")
                                        .sect(Sect.ANARCH)
                                        .subtype("Mortal")
                                        .life(3)
                                        .unique()
                                        .poolCost(1)
                                        .retainerCombatDamage(1, false)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 3,
                                                                                                        null)))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100476:cancel_block")
                                                        .name("Crypt's Sons: Burn 1 Life to Cancel Block")
                                                        .use()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                isActingMinion(),
                                                                inActionState(ActionState.ACTION_BLOCKED)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) >= 1
                                                                        && subject.id().equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)
                                                                                        .orElse(null)))
                                                        .evaluate((game, av) -> av.provider().ifPresent(retainer -> {
                                                                int remaining = retainer.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                if (remaining > 0) {
                                                                        retainer.set(Attributes.LIFE, remaining);
                                                                } else {
                                                                        retainer.set(Attributes.LIFE, 0);
                                                                        StandardGameActions.burnPermanentToAshHeap(game, retainer);
                                                                }
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.blockingMinion()
                                                                                        .ifPresent(blocker -> blocker.set(
                                                                                                        Attributes.LOCKED, true));
                                                                        action.failCurrentBlock();
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "burned 1 life from Crypt's Sons to lock blocker and continue");
                                                                });
                                                        }))));

        add(cards, CardBuilder.create("100484")
                                        .name("D'habi Revenant")
                                        .type("Retainer")
                                        .clan("Baali")
                                        .burnOption()
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                                                        host -> "Baali".equals(host.value(Attributes.CLAN).value()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Baali"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100568")
                                        .name("Dog Pack")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .combatModifier(LibraryActionModifiers.dogPackNegateCombatEnds())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 2, 1,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102317")
                                        .name("Dread Mastiff")
                                        .type("Retainer")
                                        .path("Caine")
                                        .subtype("Animal")
                                        .life(2)
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .retainerCombatDamage(1, true)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(allOf(vampireWith("ani"), hasPath("Caine")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(allOf(vampireWithSuperior("ani"), hasPath("Caine")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102317:press")
                                                        .name("Dread Mastiff: 1 Optional Press")
                                                        .combat(CombatEffectDefinition.builder("102317:press_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(PressGrant.builder("press")
                                                                                        .direction(PressDirection.EITHER)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .onAttach((game, combat, effect) -> effect
                                                                                        .optionalId(Attributes.SOURCE_CARD)
                                                                                        .filter(game::hasView)
                                                                                        .map(game::getView)
                                                                                        .ifPresent(retainer -> retainer
                                                                                                        .markUsedInCombat("102317:press"))))
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.optionalString(
                                                                                                        Attributes.EFFECT_LEVEL)
                                                                                                        .orElse(null))
                                                                        && subject.id().equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)
                                                                                        .orElse(null))
                                                                        && !provider.isUsedInCombat("102317:press"))));

        add(cards, dumaRafiki("100593"));

        add(cards, elephantGuardian("100626"));

        add(cards, faithfulServant("100692"));

        add(cards, CardBuilder.create("102249")
                                        .name("Feral Hound")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .clan("Ravnos")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                if (action.sourceCard()
                                                                                                .map(View::isInPlay)
                                                                                                .orElse(false)) {
                                                                                        action.actingMinion().ifPresent(m -> m.set(
                                                                                                        Attributes.UNLOCK_NEXT_DISCARD_PHASE,
                                                                                                        true));
                                                                                }
                                                                        }))
                                                        .assignable(allOf(vampireWith("ani"), hasClan("Ravnos")))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                if (action.sourceCard()
                                                                                                .map(View::isInPlay)
                                                                                                .orElse(false)) {
                                                                                        action.actingMinion().ifPresent(m -> m.set(
                                                                                                        Attributes.LOCKED,
                                                                                                        false));
                                                                                }
                                                                        }))
                                                        .assignable(allOf(vampireWithSuperior("ani"), hasClan("Ravnos")))
                                                        .usable(isReadyAndUnlocked()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102249:intercept")
                                                        .name("Feral Hound: Lock for +1 Intercept")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalBoolean(Attributes.LOCKED, false)
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                UUID bearerId = provider.attachedToId().orElse(null);
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                return bearerId != null && action != null
                                                                                && action.state() == ActionState.BLOCK_ATTEMPT
                                                                                && bearerId.equals(action.blockingMinionId()
                                                                                                .orElse(null))
                                                                                && action.stealth() > action.intercept();
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action != null && !provider.optionalBoolean(Attributes.LOCKED,
                                                                                false)) {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        action.set(Attributes.INTERCEPT, action.optionalInteger(
                                                                                        Attributes.INTERCEPT, 0) + 1);
                                                                }
                                                        }))));

        add(cards, fortuneTeller("100776"));

        add(cards, ghoulEscort("100817"));

        add(cards, ghoulMessenger("100818"));

        add(cards, ghoulRetainer("100819"));

        add(cards, giuseppeGravedigger("100833"));

        add(cards, hatchTheViper("100891"));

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

        add(cards, ilomba("100956"));

        add(cards, infernalFamiliar("100978"));

        add(cards, CardBuilder.create("101015")
                                        .name("J. S. Simmons, Esq.")
                                        .type("Retainer")
                                        .unique()
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 1,
                                                                                                        null)))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, jackal("101017"));

        add(cards, jackieTherman("101018"));

        add(cards, malajitChandramouli("101148"));

        add(cards, marijavaGhoul("101164"));

        add(cards, masquer("101182"));

        add(cards, CardBuilder.create("101249")
                                        .name("Mr. Winthrop")
                                        .type("Retainer")
                                        .unique()
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 1,
                                                                                                        null)))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101254")
                                        .name("Murder of Crows")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .combatEffect(CombatEffectDefinition.builder("101254:strike")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .onStrikeResolve((game, combat, effect) -> {
                                                                View source = effect.sourceCardId()
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .orElse(null);
                                                                if (source == null || !source.isInPlay()
                                                                                || source.isContested()) {
                                                                        return;
                                                                }
                                                                effect.subjectId().ifPresent(ownerMinionId -> {
                                                                        if (!combat.isCombatant(ownerMinionId)) {
                                                                                return;
                                                                        }
                                                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                                                        .packetId(combat.nextDamageSequence())
                                                                                        .targetMinionId(combat.opposingMinionId(
                                                                                                        ownerMinionId))
                                                                                        .sourceKind(DamageSourceKind.RETAINER)
                                                                                        .sourceEntityId(source.id())
                                                                                        .sourceCardId("101254")
                                                                                        .damageType(DamageType.NORMAL)
                                                                                        .initialAmount(1)
                                                                                        .build());
                                                                });
                                                        }))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))));

        add(cards, narSheptha("101264"));

        add(cards, omaelKuman("101320"));

        add(cards, CardBuilder.create("101340")
                                        .name("Owl Companion")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .poolCost(1)
                                        .attributeEffect(new AttributeEffect() {
                                                @Override
                                                public String attribute() {
                                                        return Attributes.OPEN_OPPONENT_HAND_IN_COMBAT;
                                                }

                                                @Override
                                                public net.vekn.vtes.views.Value<String> alter(
                                                                net.vekn.vtes.views.Value<String> current) {
                                                        return current.alter("true", "Owl Companion");
                                                }
                                        })
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, priestessOfSekhmet("101484"));
    }

    /**
     * Registers part 2 of RetainerCards (19 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101545")
                                        .name("Raptor")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .disciplines("ani")
                                        .bloodCost(2)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .attributeEffect(LibraryActionModifiers.raptorOpposingHandSizePenalty())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101550")
                                        .name("Raven Spy")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .superiorLife(2)
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))));

        add(cards, razorBat("101556"));

        add(cards, redcapWilder("101576"));

        add(cards, resplendentProtector("101612"));

        add(cards, CardBuilder.create("101628")
                                        .name("Revenant")
                                        .type("Retainer")
                                        .clan("Tzimisce")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithBlood(1))));

        add(cards, robertCarter("101644"));

        add(cards, shade("101734"));

        add(cards, shaman("101750"));

        add(cards, spiritualProtector("101853"));

        add(cards, stoneDog("101873"));

        add(cards, swarm("101914"));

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

        add(cards, CardBuilder.create("101943")
                                        .name("Tasha Morgan")
                                        .type("Retainer")
                                        .unique()
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 1,
                                                                                                        null)))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102344")
                                        .name("Twisted Bloodhound")
                                        .type("Retainer")
                                        .path("Caine")
                                        .subtype("Ghoul")
                                        .life(3)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 3,
                                                                                                        null)))
                                                        .assignable(allOf(isVampire(), hasPath("Caine")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102344:enter_combat")
                                                        .name("Twisted Bloodhound: Enter Combat")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                        && subject.id().equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)
                                                                                        .orElse(null)))));

        add(cards, vengefulSpirit("102107"));

        add(cards, wolfCompanion("102191"));

        add(cards, zombie("102210"));
    }

private static final String RETAINER_TYPE = "Retainer";

/**
     * Builds {@code Camarilla Vitae Slave} ({@code 100286}): Lasombra Retainer, cost 2 blood,
     * 1 life. Grants +1 capacity. During controller's master phase, may choose an inferior
     * Discipline on the employer to elevate to superior until controller's next master phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder camarillaVitaeSlave(String id) {
        return CardBuilder.create(id)
                .name("Camarilla Vitae Slave")
                .type("Retainer")
                .clan("Lasombra")
                .bloodCost(2)
                .life(1)
                .attributeEffect(deltaEffect(Attributes.CAPACITY, 1, "+1 capacity from Camarilla Vitae Slave"))
                .gameAction(employRetainer(2, 0, 1, null, vampireOfClan("Lasombra"), readyWithBlood(2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":boost_discipline")
                        .name("Camarilla Vitae Slave: Boost Inferior Discipline")
                        .use()
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .map(host -> inferiorDisciplinesOf(host).stream()
                                                .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MASTER).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && host.optionalString(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE).isEmpty()
                                                && !inferiorDisciplinesOf(host).isEmpty())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().flatMap(View::attachedTo).ifPresent(host -> {
                            String disc = av.optionalString(Attributes.OPTION).orElse(null);
                            if (disc != null && !disc.isBlank()) {
                                host.set(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE, disc);
                            }
                        })));
    }

/**
     * Builds {@code Charigger, The Axe} ({@code 100331}): Giovanni unique wraith Retainer, 1 life.
     * +1 stealth when hunting. Minions controlled by prey that would be burned are removed from
     * game instead with +1 soul counter on Charigger; employer gets +1 bleed per soul counter.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chariggerTheAxe(String id) {
        return CardBuilder.create(id)
                .name("Charigger, The Axe")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Giovanni")
                .life(1)
                .exilePreyBurnedMinionForCounter()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.HUNT
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + 1), "+1 hunt stealth from Charigger, The Axe");
                    }
                })
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (provider == null) {
                            return value;
                        }
                        int souls = provider.optionalInteger(Attributes.COUNTERS, 0);
                        if (souls <= 0) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + souls),
                                "+" + souls + " bleed from Charigger, The Axe");
                    }
                })
                .gameAction(employRetainer(0, 0, 1, null, vampireOfClan("Giovanni"), isReadyAndUnlocked()));
    }

/**
     * Builds {@code Corpse Balloon} ({@code 100427}): Ghoul with 1 life, {@code [vic]};
     * {@code [vic]} 1 optional maneuver round 1 if employer blocks a directed action;
     * {@code [VIC]} as above and +1 intercept during directed actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder corpseBalloon(String id) {
        AttributeEffect supIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public String effectLevel() {
                return Attributes.EFFECT_LEVEL_SUPERIOR;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 intercept from Corpse Balloon");
            }
        };
        return CardBuilder.create(id)
                .name("Corpse Balloon")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .life(1)
                .disciplines("vic")
                .attributeEffect(supIntercept)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                        && cv.round() == 1
                                        && cv.isDefendingMinion(minion.id())
                                        && game.view().currentAction()
                                                .map(a -> a.isDirected()
                                                        && a.blockingMinion()
                                                                .map(b -> minion.id().equals(b.id()))
                                                                .orElse(false))
                                                .orElse(false))
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("vic"), isReadyAndUnlocked()))
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("vic"), isReadyAndUnlocked()));
    }

/**
     * Builds {@code Corpse Minion} ({@code 100428}): Tremere, 1 pool, Ghoul with 1 life;
     * employer vampire may burn X blood to get +X intercept for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder corpseMinion(String id) {
        return CardBuilder.create(id)
                .name("Corpse Minion")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .clan("Tremere")
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan("Tremere"), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Corpse Minion: Burn X Blood for +X Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> {
                                    int x = effect.optionalInteger(Attributes.COUNTERS, 0);
                                    if (x > 0) {
                                        effect.subject().ifPresent(s -> StandardGameActions.payBlood(s, x));
                                        action.set(Attributes.INTERCEPT,
                                                action.optionalInteger(Attributes.INTERCEPT, 0) + x);
                                    }
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.COUNTERS)
                                .min(1)
                                .max(av -> av.subject()
                                        .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isVampire(), canGainIntercept(), canPayBlood(1)))
                        .usable(providerAttachedToSubject()));
    }

private static AttributeEffect deltaEffect(String attribute, int delta, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                int current = Integer.parseInt(value.value());
                return value.alter(String.valueOf(current + delta), description);
            }
        };
    }

private static BiPredicate<Game, View> doesNotHaveAttachedCard(String cardId) {
        return (game, s) -> s != null && s.attachedViews().stream()
                .noneMatch(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

/**
     * Builds {@code Duma Rafiki} ({@code 100593}): Akunanse animal Retainer, cost 1 blood, 2 life.
     * During strike resolution at close range, burns a weapon controlled by the opposing minion
     * or inflicts 1 retainer damage on the opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dumaRafiki(String id) {
        return CardBuilder.create(id)
                .name("Duma Rafiki")
                .type("Retainer")
                .subtype("Animal")
                .clan("Akunanse")
                .bloodCost(1)
                .life(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.range() != CombatRange.CLOSE) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            effect.subjectId().ifPresent(ownerId -> {
                                if (!combat.isCombatant(ownerId)) {
                                    return;
                                }
                                UUID oppId = combat.opposingMinionId(ownerId);
                                View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                if (opp == null) {
                                    return;
                                }
                                Optional<View> oppWeapon = opp.attachedViews().stream()
                                        .filter(att -> att.isInPlay() && !att.isContested())
                                        .filter(att -> att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                        .findFirst();
                                if (oppWeapon.isPresent()) {
                                    StandardGameActions.burnPermanentToAshHeap(game, oppWeapon.get());
                                    game.reconcile();
                                } else {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                }
                            });
                        })
                        .build())
                .gameAction(employRetainer(1, 0, 2, null, vampireOfClan("Akunanse"), readyWithBlood(1)));
    }

/**
     * Builds {@code Elephant Guardian} ({@code 100626}): Laibon, 1 blood, Animal with 3 life,
     * max 1/minion; when in combat with an acting minion, inflicts 2 close-range damage during
     * strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder elephantGuardian(String id) {
        return CardBuilder.create(id)
                .name("Elephant Guardian")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .bloodCost(1)
                .life(3)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 2, true, true, false))
                .gameAction(employRetainerAction(1, 0, 3, null, vampireOfSect(Sect.LAIBON),
                        allOf(readyWithBlood(1), doesNotHaveAttachedCard(id))));
    }

private static GameActionDefinitionBuilder employOnAnyMinion(
            String cardId,
            int bloodCost,
            int life,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return employOnAnyMinion(cardId, bloodCost, life, assignable, usable, null);
    }

private static GameActionDefinitionBuilder employOnAnyMinion(
            String cardId,
            int bloodCost,
            int life,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            ActionDefinition.BlockedHandler onBlocked) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .onBlocked(onBlocked)
                        .directed((game, action) -> action != null
                                && action.targetMinion()
                                        .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                        .orElse(false))
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().or(() -> action.actingMinion()).orElse(null);
                            View card = action.sourceCard().orElse(null);
                            if (target == null || card == null || !target.isInPlay()) {
                                return;
                            }
                            if (bloodCost > 0) {
                                action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, bloodCost));
                            }
                            card.set(Attributes.CONTROLLER, target.controllerId());
                            card.set(Attributes.LIFE, life);
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> isMinion().test(av.game(), v))
                                .filter(v -> v.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

private static GameActionDefinitionBuilder employRetainer(
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                game, action, bloodCost, poolCost, life, effectLevel)))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

private static GameActionDefinitionBuilder employRetainerAction(
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                game, action, bloodCost, poolCost, life, effectLevel)))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

/**
     * Builds {@code Faithful Servant} ({@code 100692}): 2 blood, Mortal with 1 life; if employer
     * vampire is in torpor, gains 1 blood at the beginning of their minion phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder faithfulServant(String id) {
        return CardBuilder.create(id)
                .name("Faithful Servant")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .bloodCost(2)
                .life(1)
                .gameAction(employRetainerAction(2, 0, 1, null, isVampire(), readyWithBlood(2)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":torpor_blood")
                        .name("Faithful Servant: +1 Blood in Torpor")
                        .onPhaseBegin(Phase.MINION)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ret -> ret.isInPlay() && !ret.isContested())
                                .flatMap(ret -> ret.optionalId(Attributes.ATTACHED_TO))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(emp -> isVampire().test(game, emp)
                                        && emp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .ifPresent(emp -> StandardGameActions.gainBloodCapped(emp, 1))));
    }

/**
     * Builds {@code Fortune Teller} ({@code 100776}): Ravnos mortal Retainer, cost 1 blood, 1 life.
     * During your minion phase, once per turn you may look at one random card from your prey's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fortuneTeller(String id) {
        return CardBuilder.create(id)
                .name("Fortune Teller")
                .type("Retainer")
                .subtype("Mortal")
                .clan("Ravnos")
                .bloodCost(1)
                .life(1)
                .gameAction(employRetainer(1, 0, 1, null, vampireOfClan("Ravnos"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Fortune Teller: Look at Random Card in Prey's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MINION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && provider.optionalInteger(Attributes.CARD_PLAYED_THIS_ROUND, -1)
                                        != game.view().optionalInteger(Attributes.ROUND, 0)
                                && !game.view().player(subject.id()).prey().hand().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            List<CardView> preyHand = ctrl.prey().hand();
                            if (preyHand.isEmpty()) {
                                return;
                            }
                            CardView picked = preyHand.get(ThreadLocalRandom.current().nextInt(preyHand.size()));
                            game.view().set(Attributes.LAST_REVEALED_CARD, picked.id());
                            provider.set(Attributes.CARD_PLAYED_THIS_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                        })));
    }

/**
     * Builds {@code Ghoul Escort} ({@code 100817}): Ghoul Retainer, 4 life, requires a ready
     * vampire. When blocked, the vampire may burn this retainer and unlock instead of entering
     * combat (does not unlock the blocker).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ghoulEscort(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Escort")
                .type("Retainer")
                .subtype("Ghoul")
                .life(4)
                .gameAction(employRetainer(0, 0, 4, null, isVampire(), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":escape")
                        .name("Ghoul Escort: Burn to Unlock and Avoid Combat")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> !a.definition().skipsCombatOnBlock())
                                        .isPresent())
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            if (host != null) {
                                host.set(Attributes.LOCKED, false);
                            }
                            if (action != null) {
                                action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                action.fail();
                            }
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Ghoul Messenger} ({@code 100818}): Laibon Ghoul Retainer, 1 life. Employer
     * may move it to another ready vampire as a +1 stealth action (directed if controlled by
     * another Methuselah): on success, new employer gains 1 blood and actor unlocks at end of turn;
     * if blocked, combat is skipped, Messenger burns, and blocker does not lock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ghoulMessenger(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Messenger")
                .type("Retainer")
                .subtype("Ghoul")
                .life(1)
                .gameAction(employRetainer(0, 0, 1, null, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":deliver")
                        .name("Ghoul Messenger: Deliver to Another Ready Vampire")
                        .action(ActionDefinition.builder(id + ":deliver")
                                .baseStealth(1)
                                .skipsCombatOnBlock(true)
                                .onBlocked((game, action, blocker) -> {
                                    if (blocker != null) {
                                        blocker.set(Attributes.LOCKED, false);
                                    }
                                    action.sourceCard()
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    game.reconcile();
                                })
                                .directed((game, action) -> action != null
                                        && action.targetMinion()
                                                .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.targetMinion().orElse(null);
                                    View messenger = action.sourceCard().orElse(null);
                                    if (actor == null || target == null || messenger == null || !target.isInPlay()) {
                                        return;
                                    }
                                    messenger.attachedTo().ifPresent(prev -> prev.detachView(messenger));
                                    messenger.set(Attributes.CONTROLLER, target.controllerId());
                                    target.attachView(messenger);
                                    StandardGameActions.gainBloodCapped(target, 1);
                                    actor.set(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, true);
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .filter(v -> av.subjectId().map(sid -> !sid.equals(v.id())).orElse(true))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)));
    }

/**
     * Builds {@code Ghoul Retainer} ({@code 100819}): Ghoul Retainer, cost 2 pool, 2 life, 1
     * strength. During initial strike resolution each round, inflicts 1 damage at close range or
     * uses an unused weapon equipped on the employer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ghoulRetainer(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Retainer")
                .type("Retainer")
                .subtype("Ghoul")
                .poolCost(2)
                .life(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.strikePass() > 0) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            effect.subjectId().ifPresent(ownerId -> {
                                if (!combat.isCombatant(ownerId) || !game.hasView(ownerId)) {
                                    return;
                                }
                                View employer = game.getView(ownerId);
                                UUID oppId = combat.opposingMinionId(ownerId);
                                UUID usedWeaponId = combat.declaredStrike(ownerId)
                                        .map(DeclaredStrike::weaponCardId)
                                        .orElse(null);
                                Optional<View> unusedWeapon = employer.attachedViews().stream()
                                        .filter(att -> att.isInPlay() && !att.isContested())
                                        .filter(att -> !att.id().equals(usedWeaponId))
                                        .filter(att -> att.optionalCard()
                                                .flatMap(Card::weaponDefinition)
                                                .map(w -> w.strike().allowedRanges().contains(combat.range()))
                                                .orElse(false))
                                        .findFirst();
                                if (unusedWeapon.isPresent()) {
                                    WeaponDefinition wDef = unusedWeapon.get().optionalCard()
                                            .flatMap(Card::weaponDefinition).orElseThrow();
                                    StrikeDefinition sDef = wDef.strike();
                                    int dmg = sDef.fixedDamage().isPresent()
                                            ? sDef.fixedDamage().getAsInt()
                                            : 1 + sDef.bonusDamage().orElse(0);
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(sDef.damageType().orElse(DamageType.NORMAL))
                                            .initialAmount(Math.max(1, dmg))
                                            .build());
                                } else if (combat.range() == CombatRange.CLOSE) {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                }
                            });
                        })
                        .build())
                .gameAction(employRetainer(0, 2, 2, null, isMinion(), readyWithPool(2)));
    }

/**
     * Builds {@code Giuseppe, Gravedigger} ({@code 100833}): Giovanni, unique mortal with 1 life;
     * employer gets +1 stealth during actions requiring Necromancy.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giuseppeGravedigger(String id) {
        return CardBuilder.create(id)
                .name("Giuseppe, Gravedigger")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .clan("Giovanni")
                .unique()
                .life(1)
                .attributeEffect(stealthForDisciplineAction(Disciplines.NECROMANCY, "Giuseppe, Gravedigger"))
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan("Giovanni"), isReadyAndUnlocked()));
    }

/**
     * Builds {@code Hatch the Viper} ({@code 100891}): {@code [pro][ser]}, 1 blood, 1 life;
     * employer can prevent 1 damage each combat; inflicts 1 ({@code [pro][ser]}) or 2
     * ({@code [PRO][SER]}) close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hatchTheViper(String id) {
        return CardBuilder.create(id)
                .name("Hatch the Viper")
                .type(RETAINER_TYPE)
                .disciplines("pro ser")
                .bloodCost(1)
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.range() != CombatRange.CLOSE) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            int dmg = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    source.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 1;
                            effect.subjectId().ifPresent(ownerMinionId -> {
                                if (combat.isCombatant(ownerMinionId)) {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(ownerMinionId))
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(dmg)
                                            .build());
                                }
                            });
                        }))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWithAll("pro", "ser"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithAllSuperior("pro", "ser"), readyWithBlood(1)));
    }

/**
     * Builds {@code Ilomba} ({@code 100956}): Laibon animal Retainer, 1 life. Put on any ready
     * minion (+1 stealth Ⓓ if controlled by another Methuselah; max 1 per minion). If Ilomba
     * would burn life or be burned, the host minion burns blood/life instead (or burns).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ilomba(String id) {
        return CardBuilder.create(id)
                .name("Ilomba")
                .type("Retainer")
                .subtype("Animal")
                .life(1)
                .hostTakesRetainerLoss()
                .gameAction(employOnAnyMinion(id, 0, 1, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked()));
    }

private static List<String> inferiorDisciplinesOf(View vampire) {
        if (vampire == null) {
            return List.of();
        }
        return Disciplines.ALL.stream()
                .filter(d -> vampire.enumValue(d, DisciplineLevel.class, DisciplineLevel.NONE).value()
                        == DisciplineLevel.INFERIOR)
                .toList();
    }

/**
     * Builds {@code Infernal Familiar} ({@code 100978}): {@code [tha]} Demon Retainer, cost 2
     * blood, 2 life. Allows employer to play a card requiring 1 missing basic Discipline, placing
     * an investment counter each time; burns employer if investment counters exceed capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infernalFamiliar(String id) {
        return CardBuilder.create(id)
                .name("Infernal Familiar")
                .type("Retainer")
                .subtype("Demon")
                .disciplines("tha")
                .bloodCost(2)
                .life(2)
                .gameAction(employRetainer(2, 0, 2, null, vampireWith("tha"), readyWithBlood(2)));
    }

/**
     * Builds {@code Jackal} ({@code 101017}): {@code [ani]}, 1 blood, Animal with 1 life;
     * if your prey controls a ready Ministry or Banu Haqim, employer gets +1 ({@code [ani]}) or
     * +2 ({@code [ANI]}) stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder jackal(String id) {
        return CardBuilder.create(id)
                .name("Jackal")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .disciplines("ani")
                .bloodCost(1)
                .life(1)
                .attributeEffect(jackalStealth(Attributes.EFFECT_LEVEL_INFERIOR, 1))
                .attributeEffect(jackalStealth(Attributes.EFFECT_LEVEL_SUPERIOR, 2))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

private static AttributeEffect jackalStealth(String level, int bonus) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public String effectLevel() {
                return level;
            }

            @Override
            public boolean test(View host) {
                if (host == null) {
                    return false;
                }
                UUID preyId = host.game().view().player(host.controllerId()).prey().id();
                return host.game().views().anyMatch(v -> preyId.equals(v.controllerId())
                        && isReady().test(host.game(), v)
                        && (hasClan("Ministry").test(host.game(), v)
                                || hasClan("Banu Haqim").test(host.game(), v)));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + bonus), "+" + bonus + " stealth from Jackal");
            }
        };
    }

/**
     * Builds {@code Jackie Therman} ({@code 101018}): Unique mortal with 1 life; employer gets
     * 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder jackieTherman(String id) {
        return CardBuilder.create(id)
                .name("Jackie Therman")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .unique()
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, null, isMinion(), isReadyAndUnlocked()));
    }

/**
     * Builds {@code Malajit Chandramouli} ({@code 101148}): non-Camarilla vampire, unique mortal
     * with 1 life, 1 pool; employer may lock him for +1 stealth; if that action is blocked, burn him.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder malajitChandramouli(String id) {
        String burnOnBlockId = id + ":burn_on_block";
        return CardBuilder.create(id)
                .name("Malajit Chandramouli")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .unique()
                .poolCost(1)
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(burnOnBlockId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(emp ->
                                emp.attachedViews().stream()
                                        .filter(v -> v.isInPlay()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(mal -> StandardGameActions.burnPermanentToAshHeap(game, mal)))))
                .gameAction(employRetainerAction(0, 1, 1, null,
                        allOf(isVampire(), hasNotSect(Sect.CAMARILLA)), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Malajit Chandramouli: Lock for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Malajit Chandramouli")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, burnOnBlockId)))
                        .assignable(isVampire())
                        .usable(allOf(isVampire(), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(mal -> mal.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Marijava Ghoul} ({@code 101164}): 2 blood, Ghoul with 2 life; employer gets
     * +1 stealth when attempting an action requiring Presence.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder marijavaGhoul(String id) {
        return CardBuilder.create(id)
                .name("Marijava Ghoul")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .bloodCost(2)
                .life(2)
                .attributeEffect(stealthForDisciplineAction(Disciplines.PRESENCE, "Marijava Ghoul"))
                .gameAction(employRetainerAction(2, 0, 2, null, isVampire(), readyWithBlood(2)));
    }

/**
     * Builds {@code Masquer} ({@code 101182}): {@code [nec]} Wraith Retainer, cost 1 blood, 1 life
     * ({@code [NEC]} 2 life). Immune to non-aggravated damage, +1 intercept to employer, and may
     * be burned during a block attempt to give any blocking minion +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masquer(String id) {
        return CardBuilder.create(id)
                .name("Masquer")
                .type("Retainer")
                .subtype("Wraith")
                .disciplines("nec")
                .bloodCost(1)
                .life(1)
                .immuneToNonAggravated()
                .attributeEffect(deltaEffect(Attributes.INTERCEPT, 1, "+1 intercept from Masquer"))
                .gameAction(employRetainer(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("nec"), readyWithBlood(1)))
                .gameAction(employRetainer(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("nec"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_intercept")
                        .name("Masquer: Burn for +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .isPresent())
                        .evaluate((game, av) -> {
                            game.view().currentAction().ifPresent(action -> action.set(
                                    Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Nar-Sheptha} ({@code 101264}): Banu Haqim unique wraith Retainer, cost 1 pool,
     * 1 life. While this vampire is in combat, controller gets +2 hand size and opposing minion is
     * considered the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder narSheptha(String id) {
        return CardBuilder.create(id)
                .name("Nar-Sheptha")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Banu Haqim")
                .poolCost(1)
                .life(1)
                .gameAction(employRetainer(0, 1, 1, null, vampireOfClan("Banu Haqim"), readyWithPool(1)));
    }

/**
     * Builds {@code Omael Kuman} ({@code 101320}): Banu Haqim, unique ghoul with 1 life, 1 pool;
     * employer can burn 1 blood before range is determined during round 1 to set range.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder omaelKuman(String id) {
        BiPredicate<Game, View> round1BeforeRange = allOf(
                isCombatant(), inCombatStep(CombatStep.BEFORE_RANGE), canPayBlood(1),
                (game, s) -> game != null && game.view().currentCombat().map(c -> c.round() == 1).orElse(false));
        return CardBuilder.create(id)
                .name("Omael Kuman")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .clan("Banu Haqim")
                .unique()
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan("Banu Haqim"), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_close")
                        .name("Omael Kuman: Burn 1 Blood to Set Range Close")
                        .combat(CombatEffectDefinition.builder(id + ":close")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    combat.setRangeBeforeDetermine(s.id(), CombatRange.CLOSE, null);
                                })))
                        .assignable(isVampire())
                        .usable(round1BeforeRange)
                        .usable(providerAttachedToSubject()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_long")
                        .name("Omael Kuman: Burn 1 Blood to Set Range Long")
                        .combat(CombatEffectDefinition.builder(id + ":long")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    combat.setRangeBeforeDetermine(s.id(), CombatRange.LONG, null);
                                })))
                        .assignable(isVampire())
                        .usable(round1BeforeRange)
                        .usable(providerAttachedToSubject()));
    }

/**
     * Builds {@code Priestess of Sekhmet} ({@code 101484}): Ministry mortal Retainer, cost 1 blood,
     * 1 life (max 1 per vampire). +1 bleed against a Methuselah controlling a ready Camarilla
     * vampire; while employer bleeds, Camarilla vampires get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder priestessOfSekhmet(String id) {
        BiPredicate<Game, View> noPriestessYet = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay()
                                && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));

        return CardBuilder.create(id)
                .name("Priestess of Sekhmet")
                .type("Retainer")
                .subtype("Mortal")
                .clan("Ministry")
                .bloodCost(1)
                .life(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.BLEED
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        UUID targetPlayerId = action.targetPlayerId().orElse(null);
                        if (targetPlayerId == null) {
                            return value;
                        }
                        boolean targetControlsCam = host.game().views().anyMatch(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && vampireOfSect(Sect.CAMARILLA).test(host.game(), v));
                        if (!targetControlsCam) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + 1), "+1 bleed from Priestess of Sekhmet");
                    }
                })
                .actionModifier(new ActionModifier() {
                    @Override
                    public int actorInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (action == null || action.actionKind() != ActionKind.BLEED
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return CardRequirements.isVampire().test(game, blocker)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, blocker)
                                ? -1
                                : 0;
                    }
                })
                .gameAction(employRetainer(1, 0, 1, null,
                        vampireOfClan("Ministry"), allOf(readyWithBlood(1), noPriestessYet)));
    }

/**
     * Builds {@code Razor Bat} ({@code 101556}): Gargoyle, 2 pool, Gargoyle creature with 2 life;
     * employer gets +1 intercept and inflicts 1R damage during initial strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder razorBat(String id) {
        return CardBuilder.create(id)
                .name("Razor Bat")
                .type(RETAINER_TYPE)
                .subtype("Gargoyle creature")
                .clan("Gargoyle")
                .poolCost(2)
                .life(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, false, false, false))
                .gameAction(employRetainerAction(0, 2, 2, null, vampireOfClan("Gargoyle"), readyWithPool(2)));
    }

/**
     * Builds {@code Redcap Wilder} ({@code 101576}): {@code [myt]} Changeling Retainer, cost 2
     * blood ({@code [MYT]} 1 blood), 2 life. Vampires with capacity less than 7 must burn 1 blood
     * to attempt to block the employer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redcapWilder(String id) {
        return CardBuilder.create(id)
                .name("Redcap Wilder")
                .type("Retainer")
                .subtype("Changeling")
                .disciplines("myt")
                .bloodCost(2)
                .life(2)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodCost(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (actor == null
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return CardRequirements.isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() < 7
                                ? 1
                                : 0;
                    }
                })
                .gameAction(employRetainer(2, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("myt"), readyWithBlood(2)))
                .gameAction(employRetainer(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("myt"), readyWithBlood(1)));
    }

/**
     * Builds {@code Resplendent Protector} ({@code 101612}): Toreador, Mortal with 1 life;
     * employer may prevent 1 damage each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder resplendentProtector(String id) {
        return CardBuilder.create(id)
                .name("Resplendent Protector")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .clan("Toreador")
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan("Toreador"), isReadyAndUnlocked()));
    }

private static CombatEffectDefinition.Builder retainerCombatDamage(
            String defId,
            String cardId,
            int damage,
            boolean closeOnly,
            boolean vsActingOnly,
            boolean aggravated) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .onStrikeResolve((game, combat, effect) -> {
                    if (closeOnly && combat.range() != CombatRange.CLOSE) {
                        return;
                    }
                    View source = effect.sourceCardId()
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (source == null || !source.isInPlay() || source.isContested()) {
                        return;
                    }
                    effect.subjectId().ifPresent(ownerMinionId -> {
                        if (!combat.isCombatant(ownerMinionId)) {
                            return;
                        }
                        if (vsActingOnly && !combat.isDefendingMinion(ownerMinionId)) {
                            return;
                        }
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(ownerMinionId))
                                .sourceKind(DamageSourceKind.RETAINER)
                                .sourceEntityId(source.id())
                                .sourceCardId(cardId)
                                .damageType(aggravated ? DamageType.AGGRAVATED : DamageType.NORMAL)
                                .initialAmount(damage)
                                .build());
                    });
                });
    }

/**
     * Builds {@code Robert Carter} ({@code 101644}): 1 blood, Unique ghoul with 1 life; +2 bleed;
     * during controller's unlock phase employer burns 1 blood or Carter is burned.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder robertCarter(String id) {
        return CardBuilder.create(id)
                .name("Robert Carter")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .unique()
                .bloodCost(1)
                .life(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(employRetainerAction(1, 0, 1, null, isVampire(), readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":upkeep")
                        .name("Robert Carter: Unlock Phase Upkeep")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ret -> ret.isInPlay() && !ret.isContested())
                                .ifPresent(ret -> {
                                    View emp = ret.optionalId(Attributes.ATTACHED_TO)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (emp != null && emp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(emp, 1);
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, ret);
                                    }
                                })));
    }

/**
     * Builds {@code Shade} ({@code 101734}): {@code [obt]}, 1 blood, Demon with 2 ({@code [obt]})
     * or 3 ({@code [OBT]}) life; inflicts 1 close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shade(String id) {
        return CardBuilder.create(id)
                .name("Shade")
                .type(RETAINER_TYPE)
                .subtype("Demon")
                .disciplines("obt")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), readyWithBlood(1)));
    }

/**
     * Builds {@code Shaman} ({@code 101750}): Laibon, 1 blood, Unique mage with 2 life; +1
     * intercept; when acting, employer can shuffle Shaman into owner's library for +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shaman(String id) {
        return CardBuilder.create(id)
                .name("Shaman")
                .type(RETAINER_TYPE)
                .subtype("Mage")
                .unique()
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(1, 0, 2, null, vampireOfSect(Sect.LAIBON), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Shaman: Shuffle Into Library for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shaman"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(vampireOfSect(Sect.LAIBON), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.provider().ifPresent(shaman -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, shaman))));
    }

/**
     * Builds {@code Spiritual Protector} ({@code 101853}): Giovanni unique wraith Retainer, cost
     * 3 blood, 1 life. Immune to non-aggravated damage; minions blocking or blocked by employer
     * cannot use equipment during the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritualProtector(String id) {
        return CardBuilder.create(id)
                .name("Spiritual Protector")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Giovanni")
                .bloodCost(3)
                .life(1)
                .immuneToNonAggravated()
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, effectView, striker, candidate) -> {
                            boolean fromBlock = combat.parentAction()
                                    .map(a -> a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                                    .orElse(false);
                            if (!fromBlock || candidate.kind() != StrikeKind.WEAPON_STRIKE) {
                                return Optional.empty();
                            }
                            UUID employerId = effectView.subjectId().orElse(null);
                            if (employerId != null && !employerId.equals(striker.id())) {
                                return Optional.of("Cannot use equipment against Spiritual Protector's employer");
                            }
                            return Optional.empty();
                        })
                        .build())
                .gameAction(employRetainer(3, 0, 1, null, vampireOfClan("Giovanni"), readyWithBlood(3)));
    }

private static AttributeEffect stealthForDisciplineAction(String disciplineName, String sourceName) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public boolean test(View host) {
                if (host == null) {
                    return false;
                }
                return host.game().view().currentAction()
                        .filter(a -> host.id().equals(a.actingMinionId()))
                        .flatMap(ActionView::sourceCard)
                        .flatMap(View::optionalCard)
                        .map(c -> c.get(disciplineName) != null)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 stealth from " + sourceName);
            }
        };
    }

/**
     * Builds {@code Stone Dog} ({@code 101873}): Gargoyle, 3 pool, Gargoyle creature with 4 life;
     * employer can enter combat with another Methuselah's ready minion as a D action; inflicts
     * 1 close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stoneDog(String id) {
        BiPredicate<Game, View> otherPlayerReadyMinion = (game, v) -> isMinion().test(game, v)
                && isReady().test(game, v);
        return CardBuilder.create(id)
                .name("Stone Dog")
                .type(RETAINER_TYPE)
                .subtype("Gargoyle creature")
                .clan("Gargoyle")
                .poolCost(3)
                .life(4)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(0, 3, 4, null, vampireOfClan("Gargoyle"), readyWithPool(3)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Stone Dog: Enter Combat")
                        .action(ActionDefinition.builder(id + ":rush")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID ctrl = av.subject().map(View::controllerId).orElse(null);
                                    return av.game().views()
                                            .filter(v -> otherPlayerReadyMinion.test(av.game(), v))
                                            .filter(v -> ctrl == null || !ctrl.equals(v.controllerId()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireOfClan("Gargoyle"))
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> otherPlayerReadyMinion.test(game, v)
                                        && !s.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject()));
    }

/**
     * Builds {@code Swarm} ({@code 101914}): Laibon animal Retainer, cost 1 blood, 1 life. Put on
     * any ready minion (+1 stealth Ⓓ if controlled by another Methuselah; max 1 per minion). If
     * blocked, attaches to acting minion immediately with no cost paid. During host's unlock phase,
     * if Swarm has more than 1 life it burns 1 life; otherwise it steals 1 blood or life from host.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swarm(String id) {
        return CardBuilder.create(id)
                .name("Swarm")
                .type("Retainer")
                .subtype("Animal")
                .bloodCost(1)
                .life(1)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Swarm: Burn 1 Life or Steal 1 Blood/Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock")
                                && subject != null
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && subject.id().equals(host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(swarm -> {
                            swarm.markUsedThisTurn(id + ":unlock");
                            View host = swarm.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()) {
                                return;
                            }
                            int life = swarm.optionalInteger(Attributes.LIFE, 1);
                            if (life > 1) {
                                swarm.set(Attributes.LIFE, life - 1);
                            } else {
                                boolean hostIsVamp = isVampire().test(game, host);
                                String attr = hostIsVamp ? Attributes.BLOOD : Attributes.LIFE;
                                int cur = host.optionalInteger(attr, 0);
                                if (cur >= 1) {
                                    host.set(attr, cur - 1);
                                    swarm.set(Attributes.LIFE, life + 1);
                                    if (!hostIsVamp && cur - 1 <= 0) {
                                        host.burn(Region.ASH_HEAP);
                                    }
                                }
                            }
                            game.reconcile();
                        })))
                .gameAction(employOnAnyMinion(id, 1, 1, vampireOfSect(Sect.LAIBON), readyWithBlood(1),
                        (game, action, blocker) -> action.actingMinion()
                                .ifPresent(actor -> action.sourceCard().ifPresent(swarm -> {
                                    boolean alreadyHasSwarm = actor.attachedViews().stream()
                                            .anyMatch(att -> att.isInPlay()
                                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                                    if (!alreadyHasSwarm) {
                                        swarm.set(Attributes.CONTROLLER, actor.controllerId());
                                        swarm.set(Attributes.LIFE, 1);
                                        swarm.moveTo(Region.IN_PLAY);
                                        actor.attachView(swarm);
                                        game.reconcile();
                                    }
                                }))));
    }

/**
     * Builds {@code Vengeful Spirit} ({@code 102107}): Harbinger of Skulls, 1 blood, Wraith with
     * 2 life; employer gets +1 bleed; inflicts 1 close-range damage during strike resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vengefulSpirit(String id) {
        return CardBuilder.create(id)
                .name("Vengeful Spirit")
                .type(RETAINER_TYPE)
                .subtype("Wraith")
                .clan("Harbinger of Skulls")
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan("Harbinger of Skulls"), readyWithBlood(1)));
    }

/**
     * Builds {@code Wolf Companion} ({@code 102191}): {@code [ani]}, 1 blood, Animal with 2
     * ({@code [ani]}) or 3 ({@code [ANI]}) life; inflicts 1 close-range damage during strike
     * resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wolfCompanion(String id) {
        return CardBuilder.create(id)
                .name("Wolf Companion")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .disciplines("ani")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

/**
     * Builds {@code Zombie} ({@code 102210}): Giovanni, 1 blood, Zombie with 2 life; inflicts 1
     * close-range damage during strike resolution; employer vampire can burn Zombie as a +1 stealth
     * action to gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder zombie(String id) {
        return CardBuilder.create(id)
                .name("Zombie")
                .type(RETAINER_TYPE)
                .subtype("Zombie")
                .clan("Giovanni")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, null, vampireOfClan("Giovanni"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":consume")
                        .name("Zombie: Burn to Gain 2 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":consume")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(emp ->
                                        action.optionalId(Attributes.PROVIDER)
                                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(z -> {
                                                    StandardGameActions.burnPermanentToAshHeap(game, z);
                                                    StandardGameActions.gainBloodCapped(emp, 2);
                                                }))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                        .usable(providerAttachedToSubject()));
    }
}
