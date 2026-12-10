package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionResolutionEffect;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave25Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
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
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionResolutionTiming;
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
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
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
 * Library cards sorted P–Q (ignoring leading "The ").
 */
public final class LibraryCardsPtoQ {

    private LibraryCardsPtoQ() {
    }

    /**
     * Registers part 1 of LibraryCardsPtoQ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101342")
                        .name("Pack Alpha")
                        .type("Combat")
                        .disciplines("ani")
                        .attributeEffect(Attributes.STRENGTH, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(vampireWith("ani"))
                                .usable((game, subject) -> isReady().test(game, subject)
                                        && LibraryCombatHelpers.notPlayedPackAlphaThisRound(game, subject)
                                        && !Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                        && !LibraryCombatHelpers.eligiblePackAlphaHandRetainers(game, subject).isEmpty())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.HAND)
                                        .candidates(av -> av.subject()
                                                .map(s -> LibraryCombatHelpers.eligiblePackAlphaHandRetainers(av.game(), s))
                                                .orElse(List.of()))
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolvePackAlphaInferior(game, actionView)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND))
                                .assignable(vampireWithSuperior("ani"))
                                .usable((game, subject) -> isReady().test(game, subject)
                                        && LibraryCombatHelpers.notPlayedPackAlphaThisRound(game, subject)
                                        && notHasAttachedCard("101342").test(game, subject)
                                        && !LibraryCombatHelpers.attachedAnimalRetainers(subject).isEmpty())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> av.subject()
                                                .map(LibraryCombatHelpers::attachedAnimalRetainers)
                                                .orElse(List.of()))
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolvePackAlphaSuperior(game, actionView))));

        add(cards, CardBuilder.create("101343")
                        .name("Pack Tactics")
                        .type("Reaction")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Pack Tactics"))
                                .delayReplacementAfterAction()
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        canGainIntercept(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(a -> a.attachedEffects().stream().noneMatch(e ->
                                                        java.util.Optional.of(subject.id()).equals(e.subjectId())
                                                                && "100618".equals(e.optionalCardId().orElse(null))))
                                                .orElse(false)))));

        add(cards, CardBuilder.create("101344")
                                        .name("Palace Hunting Ground")
                                        .type("Master")
                                        .clan("Guruhi")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Guruhi", 1))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                        allOf(hasClan("Guruhi"), canPayBlood(1)))));

        add(cards, EquipmentActionWave14Factories.palatialEstate("101345"));

        add(cards, MasterWave17Factories.palavraSagradaRioDeJaneiro("102387"));

        add(cards, MasterWave17Factories.pallaGrande("101346"));

        add(cards, CardBuilder.create("101347")
                                        .name("Pallid")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, EquipmentActionWave14Factories.panacea("101348"));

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

        add(cards, CardBuilder.create("101350")
                                        .name("Papillon")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.huntingGroundPlay(
                                                        3,
                                                        controlsMinionMatching(allOf(
                                                                        isReady(),
                                                                        isVampire(),
                                                                        hasAnyTitle(Title.BARON, Title.PRINCE,
                                                                                        Title.ARCHBISHOP)))))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(isTitled(), 2)));

        add(cards, CardBuilder.create("101351")
                                        .name("Paragon")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ventrue"))));

        add(cards, MasterWave17Factories.parisOperaHouse("101352"));

        add(cards, CardBuilder.create("101353")
                        .name("Parity Shift")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.playerWithMorePoolTargetArgument(Attributes.TARGET_PLAYER))
                                        .term(StandardGameActions.parityShiftAllocationArgument(Attributes.ALLOCATIONS))
                                        .resolvePassed(StandardGameActions::resolveParityShift))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(isReadyAndUnlocked(), existsOtherPlayerWithMorePool()))));

        add(cards, CardBuilder.create("101354")
                                        .name("Park Hunting Ground")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ravnos", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101355")
                                        .name("The Parthenon")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.parthenonExtraMaster()));

        add(cards, CardBuilder.create("102231")
                        .name("Party Out Of Bounds")
                        .type("Reaction")
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES, 2, "+2 votes from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("102279")
                        .name("Pass Through Shadow")
                        .type("Combat")
                        .disciplines("obl")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102279:sce", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("obl"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102279:sce_sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (source != null) {
                                                        source.set(Attributes.STRIKE_RESOLVED, true);
                                                    }
                                                })
                                                .build())
                                        .onCombatEnd((game, combat, effect) -> {
                                            if (!effect.optionalBoolean(Attributes.STRIKE_RESOLVED, false)) {
                                                return;
                                            }
                                            effect.subject().ifPresent(subject -> effect.sourceCardId()
                                                    .flatMap(cid -> game.views().filter(v -> cid.equals(v.id())).findFirst())
                                                    .ifPresent(card -> {
                                                        card.moveTo(Region.IN_PLAY);
                                                        subject.attachView(card);
                                                        subject.reconcile();
                                                        card.optionalId(Attributes.CONTROLLER)
                                                                .map(pid -> game.view().player(pid))
                                                                .ifPresent(PlayerView::reconcile);
                                                    }));
                                        }))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create("102279:burn_stealth")
                                .name("Pass Through Shadow: Burn for +1 Stealth")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Pass Through Shadow")
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(cid -> game.views().filter(v -> cid.equals(v.id())).findFirst())
                                                .ifPresent(card -> {
                                                    card.optionalId(Attributes.ATTACHED_TO)
                                                            .flatMap(pid -> game.views().filter(v -> pid.equals(v.id()))
                                                                    .findFirst())
                                                            .ifPresent(parent -> parent.detachView(card));
                                                    card.moveTo(Region.ASH_HEAP);
                                                })))
                                .assignable(isVampire())
                                .usable(allOf(isReady(), isActingMinion(), canGainStealth()))
                                .usable((game, provider, subject) -> provider != null && subject != null
                                        && provider.isInPlay()
                                        && subject.attachedViews().contains(provider))));

        add(cards, EquipmentActionWave14Factories.passion("101356"));

        add(cards, ActionWave20Factories.patagia("101357"));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101358", "The Path of Blood", "Banu Haqim", "qui", false));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101359", "The Path of Bone", "Giovanni", "nec", false));

        add(cards, CardBuilder.create("101360")
                                        .name("Path of Death and the Soul")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterWave17Factories.pathOfEvilRevelations("101361"));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101362", "The Path of Harmony", "Ahrimane", "spi", false));

        add(cards, CardBuilder.create("101363")
                                        .name("The Path of Lilith")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101364", "The Path of Metamorphosis", "Tzimisce", "vic", false));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101365", "The Path of Night", "Lasombra", "obt", false));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101366", "The Path of Paradox", "Ravnos", "chi", false));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101367", "The Path of Retribution", "Salubri antitribu", "val", false));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101368", "The Path of Service", "Gargoyle", "vis", true));

        add(cards, CardBuilder.create("101369")
                                        .name("The Path of Tears")
                                        .type("Master")
                                        .clan("Salubri")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Salubri")))));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101370", "The Path of the Feral Heart", "Gangrel antitribu", "pro", false));

        add(cards, CardBuilder.create("101371")
                                        .name("The Path of the Scorched Heart")
                                        .type("Action")
                                        .clan("True Brujah")
                                        .frenzyImmune()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("True Brujah"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101372")
                                        .name("Path of the Void")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, MasterCardFactories.pathCostReductionMaster(
                                        "101373", "The Path of Typhon", "Ministry", "ser", false));

        add(cards, CardBuilder.create("102300")
                        .name("Paths in Two Worlds")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .evenIfNotNeeded()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Paths in Two Worlds"))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .flatMap(net.vekn.vtes.views.ActionView::sourceCard)
                                                .flatMap(View::optionalCard)
                                                .map(c -> (c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                        && StandardGameActions.isWraithOrZombieCard(c))
                                                .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .evenIfNotNeeded()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Paths in Two Worlds")
                                        .resolutionEffect(new net.vekn.vtes.effects.ActionResolutionEffect(
                                                net.vekn.vtes.enums.ActionResolutionTiming.ON_SUCCESS,
                                                (game, action, effect) -> action.actingMinion()
                                                        .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                        .ifPresent(actor -> StandardGameActions.openFollowUpPrompt(
                                                                game,
                                                                StandardGameActions.PATHS_IN_TWO_WORLDS_UNLOCK,
                                                                action.actingPlayerId(),
                                                                actor.id(),
                                                                action.id())))))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .flatMap(net.vekn.vtes.views.ActionView::sourceCard)
                                                .flatMap(View::optionalCard)
                                                .map(c -> (c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                        && StandardGameActions.isWraithOrZombieCard(c))
                                                .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101374")
                        .name("Patrol")
                        .type("Reaction")
                        .disciplines("fli")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Patrol"))
                                .assignable(allOf(isMinion(), hasDiscipline("fli")))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, EquipmentActionWave14Factories.patronage("101375"));

        add(cards, EquipmentActionWave14Factories.patshiv("101376"));

        add(cards, PoliticalWave13Factories.patsy("101377"));

        add(cards, ModifierReactionWave18Factories.patternsInTheChaos("101378"));

        add(cards, PoliticalWave13Factories.thePeaceOfKhetamon("101379"));

        add(cards, PoliticalWave22Factories.peaceTreaty("101380"));

        add(cards, ReactionWave24Factories.peacemaker("101381"));

        add(cards, ModifierCombatWave25Factories.penitentResilience("101382"));
    }

    /**
     * Registers part 2 of LibraryCardsPtoQ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, MasterWave21Factories.pentexLovesYou("101383"));

        add(cards, CardBuilder.create("101384")
                                        .name("Pentex\u2122 Subversion")
                                        .type("Master")
                                        .unique()
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.attachedHostCannotBlock())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isMinion().test(game,
                                                                                                                        v))))
                                                        .argument(StandardGameActions.minionTargetArgument(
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
                                                                                                game.checkContest(card);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101384:burn")
                                                        .name("Pentex\u2122 Subversion: Burn")
                                                        .action(ActionDefinition.builder("101384:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card
                                                                                                        .burn(Region.ASH_HEAP)))
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && !subject.id().equals(
                                                                                        provider.attachedToId().orElse(null))
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("101385")
                                        .name("P\u00e8re Lachaise, France")
                                        .type("Master")
                                        .location()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(3))));

        add(cards, CardBuilder.create("101386")
                        .name("Perfect Clarity")
                        .type("Action Modifier")
                        .disciplines("tha")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("tha"))
                                .usable(allOf(isReady(), canPayBlood(2))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("tha"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101387")
                        .name("Perfect Paragon")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Perfect Paragon"))
                                .assignable(vampireWith("pre"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                -1,
                                                "-1 intercept from Perfect Paragon",
                                                (game, action, effect) -> {
                                                    View blocker = action.blockingMinion().orElse(null);
                                                    View actor = action.actingMinion().orElse(null);
                                                    if (blocker == null || actor == null) {
                                                        return false;
                                                    }
                                                    if (isAlly().test(game, blocker)) {
                                                        return true;
                                                    }
                                                    return isVampire().test(game, blocker)
                                                            && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                                                    < actor.integerValue(Attributes.CAPACITY, 0).value();
                                                }))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101388")
                                        .name("Perfectionist")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, CardBuilder.create("101389")
                        .name("Permanency")
                        .type("Action Modifier")
                        .disciplines("chi")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("chi"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("chi"))
                                .usable(isReady())));

        add(cards, PoliticalWave13Factories.permanentVacation("101390"));

        add(cards, PoliticalWave13Factories.perpetualCare("101391"));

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

        add(cards, PoliticalWave22Factories.personaNonGrata("101393"));

        add(cards, MasterWave21Factories.personalInvolvement("101394"));

        add(cards, CombatWave15Factories.personalScourge("101395"));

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

        add(cards, CardBuilder.create("101397")
                        .name("Phantom Speaker")
                        .type("Action Modifier")
                        .disciplines("mel chi")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("chi"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("mel"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("mel"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101398")
                        .name("Phased Motion Detector")
                        .type("Equipment")
                        .electronic()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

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

        add(cards, CardBuilder.create("101400")
                        .name("Pier 13, Port of Baltimore")
                        .type("Equipment")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(2))));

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

        add(cards, CardBuilder.create("101401")
                                        .name("Piper")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable((game, subject) -> subject instanceof PlayerView player
                                                                        && !StandardGameActions
                                                                                        .piperEligibleAnarchs(
                                                                                                        game,
                                                                                                        player)
                                                                                        .isEmpty())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> StandardGameActions
                                                                                        .piperEligibleAnarchs(
                                                                                                        av.game(),
                                                                                                        av.controller().as(
                                                                                                                        PlayerView.class)))
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> {
                                                                                PlayerView player = av.controller()
                                                                                                .as(PlayerView.class);
                                                                                View anarch = av.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .filter(av.game()::hasView)
                                                                                                .map(av.game()::getView)
                                                                                                .orElse(null);
                                                                                return StandardGameActions
                                                                                                .piperEligibleHandCards(
                                                                                                                av.game(),
                                                                                                                player, anarch);
                                                                        })
                                                                        .build())
                                                        .evaluate(StandardGameActions::resolvePiperMaster)));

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

        add(cards, CardBuilder.create("101402")
                        .name("Plasmic Form")
                        .type("Action Modifier / Combat")
                        .disciplines("vic")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Plasmic Form"))
                                .assignable(vampireWith("vic"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.dodgeStrikeEffect("101402:sup"))
                                .assignable(vampireWithSuperior("vic"))
                                .usable(canPayBlood(1))));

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
                                                        .argument(net.vekn.vtes.effects.OptionChoiceArgument.multiDiscipline(
                                                                        "obf", "pre", "pro"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("obf", "pre", "pro"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101403")
                                        .name("Playing for Keeps")
                                        .type("Master")
                                        .poolCost("X")
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101404")
                                        .name("Poacher's Hunting Ground")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.huntingGroundPlay(0, null))
                                        .providedGameAction(StandardGameActions.poachersHuntingGroundGainBlood()));

        add(cards, CardBuilder.create("101405")
                        .name("Pocket Out of Time")
                        .type("Action Modifier")
                        .disciplines("tem obt")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Pocket Out of Time")
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                                .assignable(vampireWith("obt"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Pocket Out of Time"))
                                .assignable(vampireWith("tem"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) ->
                                                action.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, true)))
                                .assignable(vampireWithSuperior("tem"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> {
                                            combat.parentAction()
                                                    .ifPresent(a -> a.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, true));
                                            effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                            StandardGameActions.queueNextCombatFromEndOfCombat(game, combat);
                                        }))
                                .assignable(vampireWithSuperior("tem"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        StandardGameActions::canQueueCombatAtEndOfCombat,
                                        (g, s) -> g != null && s != null && g.view().currentCombat()
                                                .flatMap(c -> c.parentAction())
                                                .filter(a -> s.id().equals(a.actingMinionId()))
                                                .isPresent()))));

        add(cards, ReactionWave24Factories.poisonPill("101406"));

        add(cards, ActionCardFactories.poisonTheWellOfLife("101407"));

        add(cards, CardBuilder.create("101408")
                        .name("Poker")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101409")
                        .name("Polaris Coach")
                        .type("Equipment")
                        .vehicle()
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))));

        add(cards, MasterWave12Factories.policeDepartment("101410"));

        add(cards, CardBuilder.create("101411")
                                        .name("Political Ally")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(3)
                                        .unique()
                                        .clan("Ventrue")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Ventrue"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, AllyRetainerFactories.politicalAntagonist("101412"));

        add(cards, ModifierReactionWave11Factories.politicalBacklash("101413"));

        add(cards, PoliticalWave22Factories.politicalFlux("101414"));

        add(cards, CardBuilder.create("101415")
                                        .name("Political Hunting Ground")
                                        .type("Master")
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Lasombra", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101416")
                                        .name("Political Seizure")
                                        .type("Master")
                                        .location()
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Lasombra")))));

        add(cards, PoliticalWave13Factories.politicalStranglehold("101417"));

        add(cards, CardBuilder.create("101418")
                                        .name("Political Struggle")
                                        .type("Action")
                                        .clan("Lasombra")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101419")
                                        .name("Ponticulus")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .cannotAct()
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Tremere"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101420")
                        .name("Port Authority")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101421")
                                        .name("Port Hunting Ground")
                                        .type("Master")
                                        .clan("Ishtarri")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ishtarri", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, MasterWave17Factories.portoDeSantos("102366"));

        add(cards, CardBuilder.create("101422")
                                        .name("The Portrait")
                                        .type("Action")
                                        .clan("Toreador")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Toreador"))
                                                        .usable(readyWithBlood(1))));
    }

    /**
     * Registers part 3 of LibraryCardsPtoQ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, ActionWave16Factories.possession("101423"));

        add(cards, CardBuilder.create("101424")
                                        .name("Potence")
                                        .type("Master")
                                        .disciplineMasterEffects("pot")
                                        .gameAction(StandardGameActions.disciplineMaster("pot")));

        add(cards, CardBuilder.create("101425")
                                        .name("Potio Martyrium")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave15Factories.pounce("101426"));

        add(cards, CardBuilder.create("101427")
                        .name("Powder of Rigidity")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.powerOfAll("101428"));

        add(cards, ModifierReactionWave11Factories.powerOfOne("101429"));

        add(cards, CardBuilder.create("101430")
                                        .name("Power Structure")
                                        .type("Master")
                                        .clan("Lasombra")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Lasombra"))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101430:use")
                                                        .name("Power Structure: +1 Vote to Each Lasombra")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && player.id().equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Lasombra").test(game, v)))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                UUID ctrlId = actionView.controllerId();
                                                                                game.view().currentReferendum()
                                                                                                .ifPresent(ref -> game.views()
                                                                                                                .filter(v -> v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId.equals(
                                                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                                .orElse(null))
                                                                                                                                && isVampire().test(
                                                                                                                                                game,
                                                                                                                                                v)
                                                                                                                                && hasClan("Lasombra")
                                                                                                                                                .test(game, v))
                                                                                                                .forEach(lasombra -> ref
                                                                                                                                .addMinionBonusVotes(
                                                                                                                                                lasombra.id(),
                                                                                                                                                1)));
                                                                        }))));

        add(cards, MasterWave17Factories.powerbaseBarranquilla("101431"));

        add(cards, CardBuilder.create("101432")
                                        .name("Powerbase: Berlin")
                                        .type("Master")
                                        .location()
                                        .clan("Ventrue")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ventrue"))));

        add(cards, MasterWave12Factories.powerbaseCapeVerde("101433"));

        add(cards, MasterWave12Factories.powerbaseChicago("101434"));

        add(cards, CardBuilder.create("101435")
                                        .name("Powerbase: Los Angeles")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101435:discard_action")
                                                        .name("Powerbase: Los Angeles: +1 Discard Phase Action")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && game.view().phase() == Phase.DISCARD)
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                provider.set(Attributes.LOCKED, true);
                                                                ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() + 1);
                                                                ctrl.set(Attributes.POWERBASE_LA_DISCARD_USES,
                                                                                ctrl.optionalInteger(
                                                                                                Attributes.POWERBASE_LA_DISCARD_USES,
                                                                                                0) + 1);
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101435:unlock_anarch")
                                                        .name("Powerbase: Los Angeles: Unlock Ready Anarch")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())
                                                                                || !subject.id().equals(
                                                                                                game.view().activePlayerId())
                                                                                || game.view().phase() != Phase.DISCARD) {
                                                                        return false;
                                                                }
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                if (ctrl.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                                0) <= 0) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.READY
                                                                                && !v.isContested()
                                                                                && ctrl.id().equals(v.controllerId())
                                                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                                                && hasSect(Sect.ANARCH).test(game, v));
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(p -> av.game().views()
                                                                                                        .filter(v -> v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                                        && !v.isContested()
                                                                                                                        && p.controllerId()
                                                                                                                                        .equals(v.controllerId())
                                                                                                                        && v.optionalBoolean(
                                                                                                                                        Attributes.LOCKED,
                                                                                                                                        false)
                                                                                                                        && hasSect(Sect.ANARCH)
                                                                                                                                        .test(av.game(), v))
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                int pending = ctrl.optionalInteger(
                                                                                Attributes.POWERBASE_LA_UNLOCK_PENDING, 0);
                                                                if (pending > 0) {
                                                                        ctrl.set(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                                        pending - 1);
                                                                }
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.LOCKED, false);
                                                        })))
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        "101435:steal",
                                                        "Steal Powerbase: Los Angeles",
                                                        allOf(isVampire(), hasSect(Sect.ANARCH)),
                                                        null)));

        add(cards, CardBuilder.create("101436")
                                        .name("Powerbase: Luanda")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

        add(cards, CardBuilder.create("101437")
                                        .name("Powerbase: Madrid")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:add_counter")
                                                        .name("Powerbase: Madrid: Add 1 Counter")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) <= 3
                                                                        && !provider.isUsedThisTurn("101437:add_counter"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                                loc.markUsedThisTurn("101437:add_counter");
                                                                loc.set(Attributes.COUNTERS,
                                                                                loc.optionalInteger(Attributes.COUNTERS, 0)
                                                                                                + 1);
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:votes")
                                                        .name("Powerbase: Madrid: Grant Votes to Titled Sabbat Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                        && game.views().anyMatch(v -> isReady().test(game, v)
                                                                                        && isVampire().test(game, v)
                                                                                        && hasSect(Sect.SABBAT).test(game, v)
                                                                                        && isTitled().test(game, v)))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> hasSect(Sect.SABBAT).test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> isTitled().test(
                                                                                                        av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                                int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
                                                                if (counters <= 0) {
                                                                        return;
                                                                }
                                                                loc.set(Attributes.LOCKED, true);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                                targetId, counters));
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:burn_counters")
                                                        .name("Powerbase: Madrid: Burn All Counters")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(loc -> loc.set(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))))
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                        && !provider.controllerId()
                                                                                        .equals(subject.controllerId()))));

        add(cards, CardBuilder.create("101438")
                                        .name("Powerbase: Mexico City")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101439")
                                        .name("Powerbase: Montreal")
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
                                        .providedGameAction(GameActionDefinitionBuilder.create("101439:use")
                                                        .name("Powerbase: Montreal: Put Blood on Uncontrolled Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.INFLUENCE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, (g, v) -> true))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101439:steal")
                                                        .name("Steal Powerbase: Montreal")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.SOURCE_CARD)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(loc -> action.actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferPermanentControl(
                                                                                                                                        game,
                                                                                                                                        loc,
                                                                                                                                        player)))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && !provider.controllerId()
                                                                                        .equals(subject.controllerId()))));

        add(cards, CardBuilder.create("102301")
                                        .name("Powerbase: Munich")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Hecata")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Hecata")))))
                                        .providedGameAction(StandardGameActions.powerbaseMunichToPool())
                                        .providedGameAction(StandardGameActions.powerbaseMunichToVampire())
                                        .providedGameAction(StandardGameActions.powerbaseMunichBurn()));

        add(cards, CardBuilder.create("101440")
                                        .name("Powerbase: New York")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101441")
                                        .name("Powerbase: Rome")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterWave21Factories.powerbaseSavannah("101442"));

        add(cards, CardBuilder.create("101443")
                                        .name("Powerbase: Tshwane")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

        add(cards, CardBuilder.create("101444")
                                        .name("Powerbase: Washington, D.C.")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101445")
                                        .name("Powerbase: Z\u00fcrich")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ActionWave20Factories.praetorianBacker("101446"));

        add(cards, PoliticalCardFactories.praxisSeizure("101447", "Amsterdam"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101448", "Athens", "Tremere"));

        add(cards, PoliticalCardFactories.praxisSeizure("101449", "Atlanta"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101450", "Barcelona", "Tremere"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101451", "Berlin", "Ventrue"));

        add(cards, PoliticalCardFactories.praxisSeizure("101452", "Boston"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101453", "Brussels", "Nosferatu"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101454", "Cairo", "Ventrue"));

        add(cards, PoliticalCardFactories.praxisSeizure("101455", "Chicago"));

        add(cards, PoliticalCardFactories.praxisSeizure("101456", "Cleveland"));

        add(cards, PoliticalCardFactories.praxisSeizure("101457", "Dallas"));

        add(cards, PoliticalCardFactories.praxisSeizure("101458", "Dublin"));

        add(cards, PoliticalCardFactories.praxisSeizure("101459", "Frankfurt"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101460", "Geneva", "Ventrue"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101461", "Glasgow", "Gangrel"));

        add(cards, PoliticalCardFactories.praxisSeizure("101462", "Houston"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanLockAndVotes("101463", "Istanbul", "Banu Haqim"));

        add(cards, PoliticalCardFactories.praxisSeizure("101464", "London"));

        add(cards, PoliticalCardFactories.praxisSeizure("101465", "Miami"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101466", "Monaco", "Toreador"));
    }

    /**
     * Registers part 4 of LibraryCardsPtoQ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101467", "Paris", "Toreador"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101468", "Rome", "Brujah"));

        add(cards, PoliticalCardFactories.praxisSeizure("101469", "Seattle"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101470", "Stockholm", "Malkavian"));

        add(cards, PoliticalCardFactories.praxisSeizureWithClanLockAndVotes("101471", "Venice", "Giovanni"));

        add(cards, PoliticalCardFactories.praxisSeizure("101472", "Washington, D.C."));

        add(cards, PoliticalCardFactories.praxisSeizure("102307", "York"));

        add(cards, PoliticalWave22Factories.praxisSolomon("101473"));

        add(cards, ActionWave20Factories.precision("101474"));

        add(cards, CardBuilder.create("101475")
                        .name("Precognition")
                        .type("Reaction")
                        .disciplines("aus")
                        .combatEffect(CombatEffectDefinition.builder("101475:prevent")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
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
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Precognition"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Precognition")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101475:prevent")))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, ActionWave16Factories.precognizantMobility("101476"));

        add(cards, ModifierReactionWave18Factories.predatorsCommunion("101477"));

        add(cards, ModifierReactionWave18Factories.predatorsMastery("101478"));

        add(cards, ModifierCombatWave25Factories.predatorsTransformation("101479"));

        add(cards, CardBuilder.create("101480")
                                        .name("Presence")
                                        .type("Master")
                                        .disciplineMasterEffects("pre")
                                        .gameAction(StandardGameActions.disciplineMaster("pre")));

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

        add(cards, CombatCardFactories.preternaturalEvasion("101482"));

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

        add(cards, RetainerWave25Factories.priestessOfSekhmet("101484"));

        add(cards, CombatWave19Factories.primalInstincts("101485"));

        add(cards, ActionCardFactories.principiaDiscordia("101486"));

        add(cards, CardBuilder.create("101487")
                                        .name("Priority Contract")
                                        .type("Master")
                                        .subtype("Contract")
                                        .unique()
                                        .trifle()
                                        .clan("Banu Haqim")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        controlsReadyClan("Banu Haqim"),
                                                                        (game, subject) -> {
                                                                                if (game == null || !(subject instanceof PlayerView player)) {
                                                                                        return false;
                                                                                }
                                                                                PlayerView prey = player.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return false;
                                                                                }
                                                                                return game.views().anyMatch(v -> v
                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && isMinion().test(game, v)
                                                                                                && v.integerValue(
                                                                                                                Attributes.CONTRACTS_FORBIDDEN,
                                                                                                                0)
                                                                                                                .value() <= 0
                                                                                                && prey.id().equals(v
                                                                                                                .controllerId()));
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && hasClan("Banu Haqim")
                                                                                                                        .test(av.game(), v)
                                                                                                        && av.controllerId()
                                                                                                                        .equals(v.controllerId()))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                PlayerView ctrl = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                                && isMinion().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                && v.integerValue(
                                                                                                                                Attributes.CONTRACTS_FORBIDDEN,
                                                                                                                                0)
                                                                                                                                .value() <= 0
                                                                                                                && prey.id().equals(
                                                                                                                                v.controllerId()))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                UUID hunterId = av.mandatoryId(Attributes.TARGET_MINION_2);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                View target = game.getView(targetId);
                                                                card.set(Attributes.PRIORITY_CONTRACT_HUNTER, hunterId);
                                                                card.moveTo(Region.IN_PLAY);
                                                                target.attachView(card);
                                                                game.checkContest(card);
                                                                card.syncProvidedGameActions();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101487:enter_combat")
                                                        .name("Priority Contract: Enter Combat")
                                                        .action(ActionDefinition.builder("101487:enter_combat")
                                                                        .enterCombat()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .flatMap(View::attachedToId)
                                                                                        .ifPresent(hostId -> CombatView
                                                                                                        .createFromAction(
                                                                                                                        game,
                                                                                                                        action,
                                                                                                                        hostId,
                                                                                                                        false)))
                                                                        .build())
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalId(
                                                                                        Attributes.PRIORITY_CONTRACT_HUNTER)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false)
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && provider.attachedTo()
                                                                                        .filter(host -> host.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .isPresent()))
                                        .trigger(TriggerDefinitionBuilder.create("101487:leave_ready")
                                                        .name("Priority Contract: Burn for 3 Pool When Target Leaves Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(contract -> {
                                                                                PlayerView contractCtrl = game.view().player(
                                                                                                contract.controllerId());
                                                                                if (contractCtrl == null
                                                                                                || contractCtrl.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                armBlackThroneForContract(game, contract);
                                                                                contract.attachedTo().ifPresent(host -> host
                                                                                                .detachView(contract));
                                                                                contract.revokeProvidedGameActions();
                                                                                contract.set(Attributes.PRIORITY_CONTRACT_HUNTER,
                                                                                                (String) null);
                                                                                contract.set(Attributes.LOCKED, false);
                                                                                contract.moveTo(Region.ASH_HEAP);
                                                                                contractCtrl.set(Attributes.POOL,
                                                                                                contractCtrl.pool() + 3);
                                                                                contractCtrl.reconcile();
                                                                                contract.optionalId(Attributes.OWNER)
                                                                                                .filter(ownerId -> !ownerId
                                                                                                                .equals(contractCtrl
                                                                                                                                .id()))
                                                                                                .map(game.view()::player)
                                                                                                .ifPresent(PlayerView::reconcile);
                                                                        }))));

        add(cards, ActionWave16Factories.priorityShift("101488"));

        add(cards, ActionWave20Factories.prisonOfTheMind("101489"));

        add(cards, CardBuilder.create("101490")
                        .name("Private Audience")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.restrictVoterSects(Sect.SABBAT))))
                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game.view().currentReferendum()
                                                .map(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                                        && ref.castVotes().isEmpty()
                                                        && ref.ballotsFor() == 0
                                                        && ref.ballotsAgainst() == 0)
                                                .orElse(false)))));

        add(cards, CardBuilder.create("102334")
                                        .name("Privileged Position")
                                        .type("Master")
                                        .path("Power and the Inner Voice")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionsMatching(2,
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasPath("Power and the Inner Voice"))))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player)))));

        add(cards, AllyRetainerFactories.procurer("101491"));

        add(cards, CardBuilder.create("101492")
                        .name("Project")
                        .type("Power")
                        .disciplines("mar")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CombatWave9Factories.projectile("101493"));

        add(cards, ModifierReactionWave25Factories.promiseOf1528("101494"));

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

        add(cards, ModifierReactionWave11Factories.propagandaOfTheDeed("101496"));

        add(cards, CardBuilder.create("101497")
                                        .name("Prophecies of Gehenna")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101498")
                                        .name("Protean")
                                        .type("Master")
                                        .disciplineMasterEffects("pro")
                                        .gameAction(StandardGameActions.disciplineMaster("pro")));

        add(cards, PoliticalWave13Factories.protectThineOwn("101499"));

        add(cards, CardBuilder.create("102214")
                        .name("Protected District")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Protected District"))
                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES_AGAINST, 3, "+3 votes against from Protected District"))
                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING)))));

        add(cards, MasterWave21Factories.protectedResources("101500"));

        add(cards, CardBuilder.create("101501")
                        .name("Protection Racket")
                        .type("Reaction")
                        .sect(Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Protection Racket")
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                1,
                                                "+1 intercept (acting minion titled) from Protection Racket",
                                                (g, act, eff) -> act.actingMinion()
                                                        .map(m -> isTitled().test(g, m))
                                                        .orElse(false)))
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, MasterCardFactories.protractedInvestment("101502"));

        add(cards, ModifierReactionWave25Factories.provisionOfTheSilsila("101503"));

        add(cards, CardBuilder.create("101504")
                                        .name("Proxy Kissed")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Giovanni"))));

        add(cards, ModifierReactionWave18Factories.psalmOfTheDamned("101505"));

        add(cards, ReactionWave24Factories.pseudoBlindness("101506"));

        add(cards, CardBuilder.create("101507")
                        .name("Psyche!")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) ->
                                                StandardGameActions.queueNextCombatFromEndOfCombat(game, combat)))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(StandardGameActions::canQueueCombatAtEndOfCombat)));

        add(cards, CombatWave9Factories.psychicAssault("101508"));
    }

    /**
     * Registers part 5 of LibraryCardsPtoQ (29 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, ActionWave20Factories.psychicProjection("101509"));

        add(cards, ActionWave20Factories.psychicVeil("101510"));

        add(cards, ModifierReactionWave18Factories.psychomachia("101511"));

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
                                                        .argument(net.vekn.vtes.effects.OptionChoiceArgument.builder(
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

        add(cards, PoliticalWave22Factories.publicVilification("101514"));

        add(cards, CardBuilder.create("101515")
                        .name("Pulled Fangs")
                        .type("Combat")
                        .attributeEffect(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.CANNOT_HUNT;
                            }

                            @Override
                            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                                return current.alter("true", "Pulled Fangs");
                            }
                        })
                        .providedGameAction(GameActionDefinitionBuilder.create("101515:burn")
                                .name("Burn Pulled Fangs")
                                .action(ActionDefinition.builder("101515:burn")
                                        .baseStealth(1)
                                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                            var targetCard = game.views()
                                                    .filter(v -> v.isInPlay()
                                                            && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                    .findFirst();
                                            targetCard.ifPresent(card -> {
                                                int next = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                                card.set(Attributes.COUNTERS, next);
                                                if (next >= 2) {
                                                    var attachedTo = card.optionalId(Attributes.ATTACHED_TO)
                                                            .map(game::getView).orElse(null);
                                                    card.set(Attributes.ATTACHED_TO, (String) null);
                                                    card.optionalId(Attributes.OWNER)
                                                            .map(ownerId -> game.view().player(ownerId))
                                                            .ifPresent(owner -> card.set(Attributes.INDEX, owner.ashHeap().size()));
                                                    card.moveTo(Region.ASH_HEAP);
                                                    if (attachedTo != null) {
                                                        attachedTo.reconcile();
                                                    }
                                                    card.optionalId(Attributes.OWNER)
                                                            .map(ownerId -> game.view().player(ownerId))
                                                            .ifPresent(PlayerView::reconcile);
                                                }
                                            });
                                        }))
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        inWindow(GameWindow.MINION_PHASE_ACTION),
                                        isReadyAndUnlocked(),
                                        not(hasActiveAction()))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            var oppId = combat.opposingMinionId(subject.id());
                                            var opp = game.getView(oppId);
                                            effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                opp.attachView(card);
                                                opp.reconcile();
                                                card.optionalId(Attributes.CONTROLLER)
                                                        .map(cid -> game.view().player(cid))
                                                        .ifPresent(PlayerView::reconcile);
                                            });
                                            if (opp.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                                StandardGameActions.payBlood(opp, 1);
                                            } else {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        oppId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                            }
                                        })))
                                .assignable(isMinion())
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        opposingCombatantIsVampire(),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(combat -> combat.isCombatant(subject.id()))
                                                        .filter(combat -> !combat.isLeavingReadyRegion(subject.id()))
                                                        .map(combat -> {
                                                            var oppId = combat.opposingMinionId(subject.id());
                                                            var opp = game.getView(oppId);
                                                            boolean moreDamage = combat.damageInflictedThisRound(oppId)
                                                                    > combat.damageInflictedThisRound(subject.id());
                                                            boolean oppHasPulledFangs = opp.attachedViews().stream()
                                                                    .anyMatch(v -> v.isInPlay()
                                                                            && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                            return moreDamage && !oppHasPulledFangs;
                                                        })
                                                        .orElse(false)))));

        add(cards, ModifierReactionWave18Factories.pullingStrings("101516"));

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

        add(cards, CombatWave25Factories.punish("101518"));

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

        add(cards, CardBuilder.create("101519")
                                        .name("Puppeteer")
                                        .type("Ally")
                                        .subtype("Wraith")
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
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101520")
                                        .name("Purchase Pact")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasAnyTitle(Title.ARCHBISHOP,
                                                                                                        Title.CARDINAL,
                                                                                                        Title.PRISCUS,
                                                                                                        Title.REGENT))))));

        add(cards, ReactionWave24Factories.purification("101521"));

        add(cards, ActionCardFactories.purityOfTheBeast("101522"));

        add(cards, CardBuilder.create("101523")
                        .name("Pursuit")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWithSuperior("cel"))
                                .usable(canGainLimitedAdditionalStrike())));

        add(cards, CardBuilder.create("101524")
                        .name("Pushing the Limit")
                        .type("Combat")
                        .disciplines("pot")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("101524:inf", 2))
                                .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                                .assignable(vampireWith("pot"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("101524:sup", 3))
                                .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                                .assignable(vampireWithSuperior("pot"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.putrefaction("101525"));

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

        add(cards, AllyRetainerFactories.qetuTheEvilDoer("101527"));

        add(cards, CombatCardFactories.quickExit("101528"));

        add(cards, CombatWave15Factories.quickJab("101529"));

        add(cards, CombatWave9Factories.quickMeld("101530"));

        add(cards, ModifierReactionFactories.quickenSight("101531"));

        add(cards, CardBuilder.create("101532")
                        .name("Quickness")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                            combat.addLimitedAdditionalStrike(subject.id());
                                        })))
                                .assignable(vampireWith("cel"))
                                .usable(allOf(
                                        canGainAdditionalStrike(),
                                        (g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .additionalStrikes(1)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                            combat.addAdditionalStrikes(subject.id(), 1);
                                        })))
                                .assignable(vampireWithSuperior("cel"))
                                .usable((g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s))));

        add(cards, ModifierReactionWave18Factories.quicksilverContemplation("101533"));

        add(cards, CardBuilder.create("101534")
                                        .name("Quietus")
                                        .type("Master")
                                        .disciplineMasterEffects("qui")
                                        .gameAction(StandardGameActions.disciplineMaster("qui")));
    }
}
