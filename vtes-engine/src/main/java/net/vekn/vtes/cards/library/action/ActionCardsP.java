package net.vekn.vtes.cards.library.action;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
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
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasUncontrolledVampireMatching;
import static net.vekn.vtes.cards.CardRequirements.hasYoungerReadyVampire;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAnySuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

import static net.vekn.vtes.effects.standard.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (40 cards, alphabetical).
 */
public final class ActionCardsP {

    private ActionCardsP() {
    }

    /**
     * Registers part 1 of ActionCardsP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, panacea("101348"));

        add(cards, CardBuilder.create("101349")
                                        .name("Pandora's Whisper")
                                        .type("Action")
                                        .disciplines("myt nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("myt"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("myt"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, passion("101356"));

        add(cards, patagia("101357"));

        add(cards, CardBuilder.create("101371")
                                        .name("The Path of the Scorched Heart")
                                        .type("Action")
                                        .clan("True Brujah")
                                        .frenzyImmune()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("True Brujah"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, patronage("101375"));

        add(cards, patshiv("101376"));

        add(cards, CardBuilder.create("101392")
                                        .name("Persistent Echo")
                                        .type("Action")
                                        .disciplines("mel aus")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mel"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mel"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101396")
                                        .name("Petra Resonance")
                                        .type("Action")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Malkavian"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102358")
                                        .name("Phantasmagoria")
                                        .type("Action")
                                        .clan("Ravnos")
                                        .disciplines("pre")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.STEALTH, -1)
                                        .trigger(LibraryActionModifiers.phantasmagoriaBlockedBurnTrigger())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed((game, action) -> StandardGameActions
                                                                                        .isTargetControlledByOtherPlayer(
                                                                                                        game, action,
                                                                                                        Attributes.TARGET_MINION))
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolvePhantasmagoriaAction(game,
                                                                                                        action, false)))
                                                        .argument(StandardGameActions.attachToAnyMinionTargetArgument())
                                                        .assignable(allOf(vampireWith("pre"), hasClan("Ravnos")))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                StandardGameActions.hasAnyReadyMinion())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed((game, action) -> StandardGameActions
                                                                                        .isTargetControlledByOtherPlayer(
                                                                                                        game, action,
                                                                                                        Attributes.TARGET_MINION))
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolvePhantasmagoriaAction(game,
                                                                                                        action, true)))
                                                        .argument(StandardGameActions.attachToAnyMinionTargetArgument())
                                                        .assignable(allOf(vampireWithSuperior("pre"), hasClan("Ravnos")))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                StandardGameActions.hasAnyReadyMinion())))
                                        .providedGameAction(StandardGameActions.burnInPlayCardAction("102358")));

        add(cards, CardBuilder.create("101399")
                                        .name("Phobia")
                                        .type("Action")
                                        .disciplines("ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102333")
                                        .name("Pillars Fall")
                                        .type("Action")
                                        .path("Caine")
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .onPostCombat((game, combat, parentAction) -> {
                                                                                View actingVamp = parentAction.actingMinion().orElse(null);
                                                                                View opposingVamp = parentAction.targetMinion().orElse(null);
                                                                                if (actingVamp == null || opposingVamp == null) {
                                                                                        return;
                                                                                }
                                                                                boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                if (!opposingReady && !StandardGameActions.hasAttachedCard(actingVamp, "102333")) {
                                                                                        parentAction.sourceCard().ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                actingVamp.attachView(card);
                                                                                                game.checkContest(card);
                                                                                                parentAction.actingPlayer().ifPresent(PlayerView::reconcile);
                                                                                        });
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        allOf(isVampire(), isReady())))
                                                        .assignable(allOf(isVampire(), hasPath("Caine")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102291")
                                        .name("Pit of Contemplation")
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
                                        .providedGameAction(GameActionDefinitionBuilder.create("102291:add_counter")
                                                        .name("Pit of Contemplation: Add 1 Counter")
                                                        .action(ActionDefinition.builder("102291:add_counter")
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
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && isReadyAndUnlocked().test(game, subject)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102291:unlock_banish")
                                                        .name("Pit of Contemplation: Burn to Move Vampire to Uncontrolled")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !provider.controllerId().equals(subject.id())
                                                                                || game.view().phase() != Phase.UNLOCK
                                                                                || !isActivePlayer().test(game, subject)) {
                                                                        return false;
                                                                }
                                                                int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                                                                if (counters <= 0) {
                                                                        return false;
                                                                }
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                UUID predId = ctrl.predatorId();
                                                                UUID preyId = ctrl.preyId();
                                                                return game.views().anyMatch(v -> v.isInPlay()
                                                                                && isVampire().test(game, v)
                                                                                && (predId.equals(v.controllerId()) || preyId
                                                                                                .equals(v.controllerId()))
                                                                                && v.integerValue(Attributes.CAPACITY, 0)
                                                                                                .value() < counters);
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .candidates(av -> av.provider().map(provider -> {
                                                                                int counters = provider.optionalInteger(
                                                                                                Attributes.COUNTERS, 0);
                                                                                PlayerView ctrl = av.game().view().player(
                                                                                                provider.controllerId());
                                                                                UUID predId = ctrl.predatorId();
                                                                                UUID preyId = ctrl.preyId();
                                                                                return av.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                && (predId.equals(
                                                                                                                                v.controllerId())
                                                                                                                                || preyId.equals(
                                                                                                                                                v.controllerId()))
                                                                                                                && v.integerValue(
                                                                                                                                Attributes.CAPACITY,
                                                                                                                                0)
                                                                                                                                .value() < counters)
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        }).orElse(List.of()))
                                                                        .selections(1, 1)
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .filter(p -> p.isInPlay() && !p.isContested())
                                                                        .ifPresent(provider -> {
                                                                                UUID targetId = actionView.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                if (targetId == null) {
                                                                                        return;
                                                                                }
                                                                                game.views()
                                                                                                .filter(v -> targetId
                                                                                                                .equals(v.id()))
                                                                                                .findFirst()
                                                                                                .ifPresent(target -> StandardGameActions
                                                                                                                .moveVampireToUncontrolled(
                                                                                                                                game,
                                                                                                                                target));
                                                                                provider.burn(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102291:burn")
                                                        .name("Pit of Contemplation: Burn")
                                                        .action(ActionDefinition.builder("102291:burn")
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

        add(cards, CardBuilder.create("102232")
                                        .name("The Platinum Protocol")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("obf pre pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(0)
                                                                        .baseBleed((game, action) -> action.effectDisciplines()
                                                                                        .contains("pre") ? 1 : 0)
                                                                        .baseStealth((game, action) -> action.effectDisciplines()
                                                                                        .contains("obf") ? 1 : 0)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolvePlatinumProtocolAction(
                                                                                                        game,
                                                                                                        action,
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("pro"))))
                                                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline(
                                                                        "obf", "pre", "pro"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("obf", "pre", "pro"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, poisonTheWellOfLife("101407"));

        add(cards, CardBuilder.create("101418")
                                        .name("Political Struggle")
                                        .type("Action")
                                        .clan("Lasombra")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101422")
                                        .name("The Portrait")
                                        .type("Action")
                                        .clan("Toreador")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Toreador"))
                                                        .usable(readyWithBlood(1))));

        add(cards, possession("101423"));

        add(cards, CardBuilder.create("101425")
                                        .name("Potio Martyrium")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, praetorianBacker("101446"));

        add(cards, precision("101474"));

        add(cards, precognizantMobility("101476"));

        add(cards, CardBuilder.create("101481")
                                        .name("Pressing Flesh")
                                        .type("Action")
                                        .disciplines("thn")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("thn"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("thn"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101483")
                                        .name("Preternatural Strength")
                                        .type("Action")
                                        .disciplines("pot")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.STRENGTH, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                                        .attributeEffect(Attributes.STRENGTH, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(2)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> resolvePreternaturalStrength(
                                                                                                        game, action,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("pot"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                        "101483"))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(2)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> resolvePreternaturalStrength(
                                                                                                        game, action,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("pot"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                        "101483")))));

        add(cards, principiaDiscordia("101486"));

        add(cards, priorityShift("101488"));

        add(cards, prisonOfTheMind("101489"));

        add(cards, CardBuilder.create("101495")
                                        .name("Propaganda")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolvePropagandaSuperiorAction))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(readyWithBlood(2))));

        add(cards, psychicProjection("101509"));

        add(cards, psychicVeil("101510"));

        add(cards, CardBuilder.create("102302")
                                        .name("Psychophagia")
                                        .type("Action")
                                        .clan("Hecata")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .hunt()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                action.actingMinion().ifPresent(actor -> {
                                                                                        actor.markUsedThisTurn("102302");
                                                                                        action.targetCard()
                                                                                                        .filter(c -> c.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP)
                                                                                                        .ifPresent(ally -> {
                                                                                                                ally.moveTo(Region.REMOVED);
                                                                                                                String mode = action
                                                                                                                                .optionalString(Attributes.OPTION)
                                                                                                                                .orElse("GAIN_3");
                                                                                                                if ("GAIN_2_UNLOCK"
                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                mode)) {
                                                                                                                        StandardGameActions
                                                                                                                                        .gainBloodCapped(
                                                                                                                                                        actor,
                                                                                                                                                        2);
                                                                                                                        actor.set(Attributes.LOCKED,
                                                                                                                                        false);
                                                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                                                        "gained 2 blood and unlocked");
                                                                                                                } else {
                                                                                                                        StandardGameActions
                                                                                                                                        .gainBloodCapped(
                                                                                                                                                        actor,
                                                                                                                                                        3);
                                                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                                                        "gained 3 blood");
                                                                                                                }
                                                                                                                game.reconcile();
                                                                                                        });
                                                                                });
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.ASH_HEAP)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.ASH_HEAP)
                                                                                        .filter(v -> v.optionalCard()
                                                                                                        .map(Card::isAlly)
                                                                                                        .orElse(false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.builder(
                                                                        Attributes.OPTION,
                                                                        net.vekn.vtes.client.ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                                                                                        "GAIN_3",
                                                                                                        "Gain 3 blood"),
                                                                                        new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                                                                                        "GAIN_2_UNLOCK",
                                                                                                        "Gain 2 blood and unlock")))
                                                                        .build())
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null
                                                                                        && subject != null
                                                                                        && !subject.isUsedThisTurn("102302")
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP
                                                                                                        && v.optionalCard().map(
                                                                                                                        Card::isAlly)
                                                                                                                        .orElse(false))))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101512")
                                        .name("Public Enemy")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH),
                                                                        not(isRedList())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101513")
                                        .name("Public Trust")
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
                                                                                        addBloodToUncontrolledTarget(action, 1);
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD, isVampire()))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                hasUncontrolledVampireMatching(isVampire())))));

        add(cards, CardBuilder.create("101517")
                                        .name("Pulse of the Canaille")
                                        .type("Action")
                                        .disciplines("aus")
                                        .bloodCost(3)
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false))
                                                        .assignable(vampireWith("aus"))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 3, 0, 0,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("aus"))
                                                        .usable(allOf(readyWithBlood(3), notHasAttachedCard("101517")))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, punish("101518"));
    }

    /**
     * Registers part 2 of ActionCardsP (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101215")
                                        .name("Puppet Master")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost(2)
                                        .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                                        .trigger(TriggerDefinitionBuilder.create("101215:arm_take_control")
                                                        .name("Puppet Master: Arm Take Control")
                                                        .onPhaseBegin(Phase.UNLOCK)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .filter(v -> v.isInPlay()
                                                                                        && !v.optionalBoolean(
                                                                                                        Attributes.PUPPET_MASTER_ARMED,
                                                                                                        false))
                                                                        .ifPresent(v -> v.set(
                                                                                        Attributes.PUPPET_MASTER_ARMED,
                                                                                        true))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                View target = action.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .orElse(null);
                                                                                View card = action.sourceCard().orElse(null);
                                                                                if (target == null || card == null) {
                                                                                        return;
                                                                                }
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                card.set(Attributes.CONTROLLER,
                                                                                                action.actingPlayerId());
                                                                                card.set(Attributes.PUPPET_MASTER_ARMED, false);
                                                                                target.attachView(card);
                                                                                target.set(Attributes.LOCKED, true);
                                                                                game.reconcile();
                                                                        }))
                                                        .argument(StandardGameActions.youngerReadyVampireTargetArgument(
                                                                        Attributes.TARGET_MINION))
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(readyWithBlood(2), hasYoungerReadyVampire())))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101215:take_control")
                                                        .name("Puppet Master: Burn to Unlock and Take Control")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalBoolean(
                                                                                        Attributes.PUPPET_MASTER_ARMED, false)
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.view().phase() == Phase.MINION
                                                                        && isActivePlayer().test(game, subject)
                                                                        && provider.attachedTo().isPresent())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .filter(p -> p.isInPlay() && !p.isContested())
                                                                        .ifPresent(provider -> {
                                                                                View target = provider.attachedTo()
                                                                                                .orElse(null);
                                                                                if (target == null) {
                                                                                        return;
                                                                                }
                                                                                UUID newControllerId = actionView
                                                                                                .controllerId();
                                                                                target.detachView(provider);
                                                                                provider.set(Attributes.PUPPET_MASTER_ARMED,
                                                                                                (String) null);
                                                                                provider.moveTo(Region.ASH_HEAP);
                                                                                target.set(Attributes.LOCKED, false);
                                                                                UUID prevControllerId = target.controllerId();
                                                                                if (!newControllerId.equals(prevControllerId)) {
                                                                                        target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO,
                                                                                                        prevControllerId);
                                                                                        target.set(Attributes.CONTROLLER,
                                                                                                        newControllerId);
                                                                                }
                                                                                game.checkContest(target);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, purification("101521"));

        add(cards, purityOfTheBeast("101522"));

        add(cards, CardBuilder.create("101526")
                                        .name("Putrescent Servitude")
                                        .type("Action")
                                        .disciplines("thn")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("thn"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("thn"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102335")
                                        .name("Putrescent Sustenance")
                                        .type("Action")
                                        .path("Death and the Soul")
                                        .disciplines("obl tha")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolvePutrescentSustenanceAction(game,
                                                                                                        action, 2)))
                                                        .argument(StandardGameActions.allyInAnyAshHeapTargetArgument())
                                                        .argument(StandardGameActions.putrescentBeneficiaryTargetArgument())
                                                        .assignable(allOf(
                                                                vampireWithAny("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasAllyInAnyAshHeap())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolvePutrescentSustenanceAction(game,
                                                                                                        action, 3)))
                                                        .argument(StandardGameActions.allyInAnyAshHeapTargetArgument())
                                                        .argument(StandardGameActions.putrescentBeneficiaryTargetArgument())
                                                        .assignable(allOf(
                                                                vampireWithAnySuperior("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasAllyInAnyAshHeap()))));
    }

private static List<View> alliesAndRetainersInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> isAlly().test(game, v) || v.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(ActionCardHelpers.RETAINER_TYPE))
                        .orElse(false))
                .toList();
    }

private static List<UUID> ashHeapVampireIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id)
                .toList();
    }

private static boolean cardRequiresAnyDiscipline(Card card, Set<String> disciplines) {
        for (String d : disciplines) {
            String fullName = DisciplineHelper.toDiscipline(d.toLowerCase());
            String val = fullName != null ? card.get(fullName) : card.get(d);
            if (val != null && !val.isBlank()) {
                return true;
            }
        }
        return false;
    }

private static EntityChoiceArgument controlledReadyMinionArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && av.controllerId().equals(v.controllerId())
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

private static boolean currentActionRequiresAnyDiscipline(Game game, Set<String> disciplines) {
        return game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> cardRequiresAnyDiscipline(c, disciplines))
                .orElse(false);
    }

private static boolean hasAnyWoundedAlly(Game game) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && isAlly().test(game, v)
                && v.optionalInteger(Attributes.LIFE, 0) < LibraryCardSupport.startingLifeOf(v));
    }

private static void healAllyLife(View ally, int amount) {
        int starting = parseStartingLife(ally);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

private static boolean isControlledByPrey(View actor, View target) {
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        PlayerView prey = ctrl.prey();
        return prey != null && !prey.isOusted() && prey.id().equals(target.controllerId());
    }

private static boolean isDamagedAlly(Game game, View v) {
        if (v == null || !isAlly().test(game, v) || !isReady().test(game, v)) {
            return false;
        }
        int starting = parseStartingLife(v);
        return v.optionalInteger(Attributes.LIFE, 0) < starting;
    }

/**
     * Builds {@code Panacea} ({@code 101348}): +1 stealth; {@code [aus]} burn 1 blood to unlock a
     * younger vampire; {@code [obe]} add 1 life to a damaged ally; {@code [OBE]} as {@code [obe]}
     * and unlock that ally during next discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder panacea(String id) {
        BiPredicate<View, View> lockedYoungerVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);
        BiPredicate<Game, View> damagedAlly = ActionCardsP::isDamagedAlly;
        return ActionCardHelpers.actionCard(id, "Panacea", "obe aus", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    LibraryCardSupport.payActionBloodCost(action, 1);
                                    action.targetMinion().ifPresent(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(lockedYoungerVamp))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(lockedYoungerVamp))))
                .gameAction(panaceaObeAction(damagedAlly, false))
                .gameAction(panaceaObeAction(damagedAlly, true));
    }

private static GameActionDefinitionBuilder panaceaObeAction(
            BiPredicate<Game, View> damagedAlly, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                            healAllyLife(ally, 1);
                            if (superior) {
                                ally.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                            }
                        })))
                .argument(LibraryCardSupport.inPlayMinionArgument(damagedAlly))
                .assignable(superior ? vampireWithSuperior("obe") : vampireWith("obe"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly)));
    }

private static int parseStartingLife(View ally) {
        return ally.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
    }

/**
     * Builds {@code Passion} ({@code 101356}): {@code [dem]} D lock a minion controlled by your
     * prey; {@code [DEM]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder passion(String id) {
        BiPredicate<View, View> preyMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isControlledByPrey(actor, v);
        return ActionCardHelpers.actionCard(id, "Passion", "dem", null, 0, 0, false)
                .gameAction(passionAction(preyMinion, 0, vampireWith("dem")))
                .gameAction(passionAction(preyMinion, 1, vampireWithSuperior("dem")));
    }

private static GameActionDefinitionBuilder passionAction(
            BiPredicate<View, View> preyMinion, int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(LibraryCardSupport.actorScopedMinionArgument(preyMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(preyMinion)));
    }

/**
     * Builds {@code Patagia: Flaps Allowing Limited Flight} ({@code 101357}): 1 blood, +1 stealth,
     * Nosferatu; attach to acting Nosferatu (optional maneuver each combat + once each combat burn
     * 1 blood for Flight; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patagia(String id) {
        return ActionCardHelpers.actionCard(id, "Patagia: Flaps Allowing Limited Flight", null, "Nosferatu", 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":maneuver_flight")
                        .name("Patagia: Maneuver / Burn 1 Blood for Flight")
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View subj = game.getView(sid);
                                    if (subj.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(subj, 1);
                                        subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                    }
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

/**
     * Builds {@code Patronage} ({@code 101375}): Toreador antitribu, 1 pool, +1 stealth action;
     * unlock a younger Toreador antitribu and this acting vampire. Playable at most once per turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patronage(String id) {
        BiPredicate<View, View> youngerTorAnti = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasClan("Toreador antitribu").test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);
        return ActionCardHelpers.actionCard(id, "Patronage", null, "Toreador antitribu", 0, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingPlayer().ifPresent(p -> p.markUsedThisTurn(id));
                                    action.targetMinion().ifPresent(v -> v.set(Attributes.LOCKED, false));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(youngerTorAnti))
                        .assignable(vampireOfClan("Toreador antitribu"))
                        .usable(allOf(
                                readyWithPool(1),
                                (game, subject) -> !game.view().player(subject.controllerId()).isUsedThisTurn(id),
                                LibraryCardSupport.existsActorScopedView(youngerTorAnti))));
    }

/**
     * Builds {@code Patshiv} ({@code 101376}): Ravnos, +1 stealth action; each ready unlocked
     * Ravnos gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patshiv(String id) {
        return ActionCardHelpers.actionCard(id, "Patshiv", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                && isUnlocked().test(game, v) && hasClan("Ravnos").test(game, v))
                                        .toList()
                                        .forEach(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Poison the Well of Life} ({@code 101407}): +1 stealth; {@code [qui]} D burn a
     * hunting ground; {@code [QUI]} D burn all hunting grounds controlled by other Methuselahs.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder poisonTheWellOfLife(String id) {
        BiPredicate<Game, View> isHuntingGround = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isHuntingGround).orElse(false);
        return ActionCardHelpers.actionCard(id, "Poison the Well of Life", "qui", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .argument(ActionCardHelpers.inPlayCardArgument(isHuntingGround))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isHuntingGround))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID actorCtrl = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> isHuntingGround.test(game, v))
                                            .filter(v -> !actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .toList()
                                            .forEach(hg -> StandardGameActions.burnPermanentToAshHeap(game, hg));
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isHuntingGround.test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))))));
    }

/**
     * Builds {@code Possession} ({@code 101423}): 2 blood; {@code [nec]} move a vampire from your
     * ash heap to uncontrolled region; {@code [NEC]} move a vampire from your ash heap to ready
     * region with 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder possession(String id) {
        return ActionCardHelpers.actionCard(id, "Possession", "nec", null, 2, false, false)
                .gameAction(possessionAction(false))
                .gameAction(possessionAction(true));
    }

private static GameActionDefinitionBuilder possessionAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                .ifPresent(vamp -> {
                                    vamp.set(Attributes.LOCKED, false);
                                    if (superior) {
                                        vamp.set(Attributes.BLOOD, 1);
                                        vamp.moveTo(Region.READY);
                                        game.checkContest(vamp);
                                    } else {
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.moveTo(Region.UNCONTROLLED);
                                    }
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(readyWithBlood(2),
                        (game, s) -> !ashHeapVampireIds(game, s.controllerId()).isEmpty()));
    }

/**
     * Builds {@code Praetorian Backer} ({@code 101446}): 1 pool, +1 stealth, Seraph, Unique Title;
     * attach to a non-Black Hand Sabbat vampire with capacity &gt; 6 to grant Cardinal title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder praetorianBacker(String id) {
        BiPredicate<Game, View> eligibleTarget = (game, v) -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && vampireOfSect(Sect.SABBAT).test(game, v)
                && !isBlackHand().test(game, v)
                && ActionCardHelpers.capacityOf_Wave20(v) > 6;
        return ActionCardHelpers.actionCard(id, "Praetorian Backer", null, null, 0, 1, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> {
                                            target.set(Attributes.TITLE, Title.CARDINAL);
                                            ActionCardHelpers.attachActionCardToView(game, action, target,
                                                    card -> card.set(Attributes.TITLE, Title.CARDINAL));
                                        })))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(readyWithPool(1),
                                (game, s) -> game.views().anyMatch(v -> eligibleTarget.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v))
                                        .map(View::id).toList())
                                .build()));
    }

/**
     * Builds {@code Precision} ({@code 101474}): +1 stealth; {@code [cel]} D prey discards a copy
     * of a named card if in hand; {@code [CEL]} as above, and if discarded may burn 1 blood to
     * burn 1 prey pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder precision(String id) {
        return ActionCardHelpers.actionCard(id, "Precision", "cel", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolvePrecision(game, action, false)))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked())
                        .argument(preyHandCardOptionalArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolvePrecision(game, action, true)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked())
                        .argument(preyHandCardOptionalArg()));
    }

/**
     * Builds {@code Precognizant Mobility} ({@code 101476}): 1 blood, +1 stealth; {@code [aus]}
     * unlock a younger vampire or ally; {@code [AUS]} unlock any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder precognizantMobility(String id) {
        BiPredicate<View, View> lockedYoungerOrAlly = (actor, v) -> isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v) && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor)));
        BiPredicate<Game, View> anyLockedVamp = allOf(isVampire(), isReady(), isLocked());
        return ActionCardHelpers.actionCard(id, "Precognizant Mobility", "aus", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(lockedYoungerOrAlly))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(lockedYoungerOrAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(anyLockedVamp))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(anyLockedVamp))));
    }

private static EntityChoiceArgument preyHandCardOptionalArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .selections(0, 1)
                .candidates(av -> av.game().view().player(av.controllerId()).prey().hand().stream()
                        .map(View::id).toList())
                .build();
    }

/**
     * Builds {@code Principia Discordia} ({@code 101486}): +1 stealth, Anarch; {@code [aus]} D burn
     * equipment; {@code [qui]} D burn 1 blood from unlocked vampire &amp; lock it; {@code [ser]} D
     * steal 1 blood from ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder principiaDiscordia(String id) {
        BiPredicate<Game, View> unlockedVamp = allOf(isVampire(), isReady(), isUnlocked());
        BiPredicate<Game, View> readyVampWithBlood = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v) && v.optionalInteger(Attributes.BLOOD, 0) >= 1;
        return ActionCardHelpers.actionCard(id, "Principia Discordia", "aus qui ser", 0)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .argument(ActionCardHelpers.inPlayCardArgument((game, v) -> ActionCardHelpers.isEquipment(v)))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching((game, v) -> ActionCardHelpers.isEquipment(v)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                    }
                                    target.set(Attributes.LOCKED, true);
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(unlockedVamp))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(unlockedVamp))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.actingMinion().ifPresent(actor -> {
                                            if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                                StandardGameActions.gainBloodCapped(actor, 1);
                                            }
                                        }))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument((actor, target) -> readyVampWithBlood.test(actor.game(), target)))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsOtherReadyMinion((actor, target) -> readyVampWithBlood.test(actor.game(), target)))));
    }

/**
     * Builds {@code Priority Shift} ({@code 101488}): +1 stealth, requires ready titled non-Red
     * List vampire; choose a Red List minion -> no longer Red List.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder priorityShift(String id) {
        BiPredicate<Game, View> redListMinion = allOf(isMinion(), isReady(), isRedList());
        return CardBuilder.create(id)
                .name("Priority Shift")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Card.RED_LIST, Boolean.FALSE.toString()))))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(redListMinion))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(redListMinion))));
    }

/**
     * Builds {@code Prison of the Mind} ({@code 101489}): 3 blood; {@code [dem]} +1 stealth D burn
     * an ally or retainer; {@code [DEM]} D attach to a vampire (-1 stealth, -2 intercept; burn
     * with three +1 stealth actions; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder prisonOfTheMind(String id) {
        return ActionCardHelpers.actionCard(id, "Prison of the Mind", "dem", null, 3, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Prison of the Mind (-1 stealth)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, -2, "Prison of the Mind (-2 intercept)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                        .ifPresent(t -> StandardGameActions.burnPermanentToAshHeap(game, t))))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(3), (game, s) -> !alliesAndRetainersInPlay(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> alliesAndRetainersInPlay(av.game()).stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(t -> notHasAttachedCard(id).test(game, t))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(game, action, t,
                                                card -> card.set(Attributes.COUNTERS, 3)))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(readyWithBlood(3))
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":chip_burn")
                        .name("Prison of the Mind: Progress Toward Burning (3 Actions)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action).ifPresent(card -> {
                                    int remaining = card.optionalInteger(Attributes.COUNTERS, 3) - 1;
                                    if (remaining <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    } else {
                                        card.set(Attributes.COUNTERS, remaining);
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

/**
     * Builds {@code Psychic Projection} ({@code 101509}): +1 stealth; {@code [aus]} attach to
     * controlled minion (+2 intercept until unlock); {@code [AUS]} put in play (all your minions
     * get +1 intercept until next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychicProjection(String id) {
        return ActionCardHelpers.actionCard(id, "Psychic Projection", "aus", null, 0, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 2, "Psychic Projection (+2 intercept)",
                        Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.INTERCEPT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                || !Objects.equals(provider.controllerId(), host.controllerId())
                                || !isMinion().test(provider.game(), host)) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 1), "Psychic Projection (+1 intercept)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(game, action, t,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .assignable(vampireWith("aus"))
                        .usable(isReadyAndUnlocked())
                        .argument(controlledReadyMinionArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR))))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Psychic Veil} ({@code 101510}): 1 blood; {@code [obf]} all your vampires'
     * actions are at +1 stealth this turn; {@code [OBF]} all your minions' actions are at +1
     * stealth this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychicVeil(String id) {
        return ActionCardHelpers.actionCard(id, "Psychic Veil", "obf", null, 1, 0, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || !Objects.equals(provider.controllerId(), host.controllerId())) {
                            return current;
                        }
                        boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                        boolean eligible = sup
                                ? isMinion().test(provider.game(), host)
                                : isVampire().test(provider.game(), host);
                        if (!eligible) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 1), "Psychic Veil (+1 stealth)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR))))
                        .assignable(vampireWith("obf"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Punish} ({@code 101518}): {@code [red]} Action / Combat — {@code [ACTION]}
     * +1 stealth directed action attaching this card to a vampire (still controlled by acting
     * player) preventing it from gaining blood and burning during controller's next unlock phase;
     * {@code [COMBAT]} hand strike at strength damage that attaches this card to the opposing
     * vampire with the same effect.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder punish(String id) {
        StrikeDefinition combatStrike = StrikeDefinition.builder(id + ":strike", StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    if (opp == null || (opposing != null && opposing.kind() == StrikeKind.DODGE)) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()));
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(opp.id())
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .build());
                    }
                    if (isVampire().test(game, opp)) {
                        View punishCard = source instanceof CombatEffectView cev
                                ? cev.optionalId(Attributes.SOURCE_CARD).filter(game::hasView).map(game::getView).orElse(null)
                                : source;
                        if (punishCard != null) {
                            punishCard.set(Attributes.CONTROLLER, striker.controllerId());
                            punishCard.moveTo(Region.IN_PLAY);
                            opp.attachView(punishCard);
                            game.reconcile();
                        }
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Punish")
                .type("Action / Combat")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Punish")
                        .action(ActionDefinition.builder(id)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    View sourceCard = action.sourceCard().orElse(null);
                                    if (target == null || sourceCard == null || !isVampire().test(game, target)) {
                                        return;
                                    }
                                    sourceCard.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    sourceCard.moveTo(Region.IN_PLAY);
                                    target.attachView(sourceCard);
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail(
                                            "Punish attached to "
                                                    + target.optionalCard().map(Card::name).orElse("vampire")
                                                    + " (cannot gain blood)");
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested() && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(allOf(isVampire(), (g, v) -> v.isInPlay() && !v.isContested())))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Punish (Combat Strike)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(combatStrike))
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Punish: Burn During Unlock Phase")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Purification} ({@code 101521}): {@code [qui]} {@code [ACTION]} +1 stealth, add
     * 1 life to an ally below starting life; {@code [QUI]} {@code [REACTION]} during an action
     * requiring {@code [dom]} or {@code [pre]} directed at a minion you control, action fails.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder purification(String id) {
        return CardBuilder.create(id)
                .name("Purification")
                .type(ActionCardHelpers.ACTION_REACT_TYPE)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                                    int cur = ally.optionalInteger(Attributes.LIFE, 0);
                                    int start = LibraryCardSupport.startingLifeOf(ally);
                                    if (cur < start) {
                                        ally.set(Attributes.LIFE, cur + 1);
                                    }
                                })))
                        .argument(woundedAllyChoice())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyWoundedAlly(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                (game, subject) -> ActionCardHelpers.isActionDirectedAtControlledMinion(game, subject)
                                        && currentActionRequiresAnyDiscipline(game, Set.of("dom", "pre")))));
    }

/**
     * Builds {@code Purity of the Beast} ({@code 101522}): +1 stealth D enter combat with an ally
     * controlled by your prey; acting vampire gets +2 strength in that combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder purityOfTheBeast(String id) {
        BiPredicate<View, View> preyAlly = (actor, target) -> isAlly().test(actor.game(), target)
                && ActionCardHelpers.isControlledByPrey(actor, target);
        return ActionCardHelpers.actionCard(id, "Purity of the Beast", null, 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 2, "Purity of the Beast: +2 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(preyAlly))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(preyAlly))));
    }

private static void resolvePrecision(Game game, ActionView action, boolean superior) {
        PlayerView prey = game.view().player(action.actingPlayerId()).prey();
        Optional<CardView> victim = action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> prey.hand().stream().filter(c -> cid.equals(c.id())).findFirst());
        if (victim.isPresent()) {
            victim.get().moveTo(Region.ASH_HEAP);
            if (superior) {
                action.actingMinion()
                        .filter(a -> a.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .ifPresent(a -> {
                            StandardGameActions.payBlood(a, 1);
                            StandardGameActions.payPool(game, prey, 1);
                        });
            }
        }
    }

private static EntityChoiceArgument woundedAllyChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isAlly().test(av.game(), v)
                                && v.optionalInteger(Attributes.LIFE, 0) < LibraryCardSupport.startingLifeOf(v))
                        .map(View::id)
                        .toList())
                .build();
    }
}
