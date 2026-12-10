package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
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
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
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
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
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
 * Library cards sorted V–Z (ignoring leading "The ").
 */
public final class LibraryCardsVtoZ {

    private LibraryCardsVtoZ() {
    }

    /**
     * Registers part 1 of LibraryCardsVtoZ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102087")
                                        .name("Vagabond Mystic")
                                        .type("Ally")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .cannotBlockVampires()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102087:heal_ally")
                                                        .name("Vagabond Mystic: Lock to Add 1 Life to Ally")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && isAlly().test(game, v)
                                                                                        && v.optionalInteger(Attributes.LIFE,
                                                                                                        0) < LibraryMiscHelpers.printedLife(v)))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isAlly().test(
                                                                                                                                actionView.game(),
                                                                                                                                v)
                                                                                                                && v.optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) < LibraryMiscHelpers
                                                                                                                                                .printedLife(v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider().ifPresent(
                                                                                mystic -> mystic.set(Attributes.LOCKED, true));
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> target.set(
                                                                                                Attributes.LIFE,
                                                                                                target.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) + 1));
                                                        })));

        add(cards, CardBuilder.create("102245")
                                        .name("Valerie Diaz, Antigen Commander")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102088")
                                        .name("Vampiric Disease")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CombatCardFactories.vampiricSpeed("102089"));

        add(cards, CombatUtilityFactories.vanishFromTheMindsEye("102090"));

        add(cards, CombatCardFactories.vascularExplosion("102091"));

        add(cards, CardBuilder.create("102092")
                                        .name("Vast Wealth")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102092:equip")
                                                        .name("Vast Wealth: Equip from Library")
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EQUIP)
                                                                        .resolveAction(StandardGameActions::resolveVastWealthEquip))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(provider -> provider.set(Attributes.LOCKED,
                                                                                        true)))));

        add(cards, ActionWave16Factories.vaticination("102093"));

        add(cards, CardBuilder.create("102094")
                                        .name("Vaulderie")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102095")
                        .name("Veil of Darkness")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ModifierReactionWave11Factories.veilOfSilence("102096"));

        add(cards, CardBuilder.create("102097")
                        .name("Veil the Legions")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Veil the Legions"))
                                .assignable(vampireWith("obf"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().map(a -> a.intercept() >= a.stealth()).orElse(false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Veil the Legions"))
                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(0)
                                        .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(-1))
                                        .unit("blood")
                                        .build())
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().map(a -> a.intercept() >= a.stealth()).orElse(false)))
                                .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                                .evaluate(av -> {
                                    int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                                    if (amount > 0) {
                                        av.subject().map(View::controller).ifPresent(ctrl -> ctrl.set(
                                                Attributes.FUTURE_ACTION_STEALTH_CHARGES,
                                                ctrl.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0) + amount));
                                    }
                                })));

        add(cards, ReactionWave24Factories.veiledSight("102098"));

        add(cards, PoliticalWave13Factories.velesHunt("102099"));

        add(cards, ModifierReactionWave25Factories.velvetTongue("102100"));

        add(cards, ReactionWave24Factories.vendetta("102101"));

        add(cards, EquipmentActionWave14Factories.veneficorumArtumSanguis("102102"));

        add(cards, CardBuilder.create("102103")
                                        .name("Veneficti")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(1)
                                        .bleed(2)
                                        .unique()
                                        .stealth(1)
                                        .clan("Baali")
                                        .poolCost(1)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(vampireOfClan("Baali"), isInfernal()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102104")
                        .name("Venenation")
                        .type("Action Modifier")
                        .disciplines("ser")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("ser"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("ser"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102105")
                        .name("Venetian Conference")
                        .type("Reaction")
                        .clan("Giovanni")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Venetian Conference"))
                                .assignable(vampireOfClan("Giovanni"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        actingMinionMatches(allOf(isVampire(), hasSect(Sect.CAMARILLA))),
                                        canGainIntercept()))));

        add(cards, CombatWave9Factories.vengeanceOfSamiel("102106"));

        add(cards, AllyRetainerFactories.vengefulSpirit("102107"));

        add(cards, MasterWave17Factories.ventrueDirectorateAssembly("102108"));

        add(cards, CardBuilder.create("102109")
                                        .name("Ventrue Headquarters")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102109:use")
                                                        .name("Ventrue Headquarters: Cast 3 Votes")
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
                                                                        && provider.controllerId().equals(player.id()))
                                                        .argument(OptionChoiceArgument
                                                                        .builder(Attributes.VOTE_SIDE,
                                                                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.FOR.name(),
                                                                                                        "For"),
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.AGAINST.name(),
                                                                                                        "Against")))
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                VoteSide side = VoteSide.valueOf(
                                                                                                actionView.mandatoryString(
                                                                                                                Attributes.VOTE_SIDE)
                                                                                                                .toUpperCase());
                                                                                game.view().currentReferendum().ifPresent(
                                                                                                ref -> ref.castDirectVotes(
                                                                                                                actionView.controller()
                                                                                                                                .id(),
                                                                                                                provider.id(),
                                                                                                                side, 3));
                                                                        }))));

        add(cards, MasterCardFactories.ventrueInvestment("102110"));

        add(cards, PoliticalCardFactories.clanJusticar("102111", "Ventrue"));

        add(cards, EquipmentActionWave14Factories.verminChannel("102112"));

        add(cards, CardBuilder.create("102113")
                                        .name("Vessel")
                                        .type("Master")
                                        .trifle()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.vesselMaster())
                                        .providedGameAction(StandardGameActions.vesselBloodToPool())
                                        .providedGameAction(StandardGameActions.vesselPoolToBlood()));

        add(cards, CardBuilder.create("102114")
                        .name("Vial of Elder Vitae")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentActionWave14Factories.vialOfGarouBlood("102115"));

        add(cards, CardBuilder.create("102391")
                        .name("Vial of Zapathasura's Vitae")
                        .type("Equipment")
                        .clan("Ravnos")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102116")
                                        .name("Vicissitude")
                                        .type("Master")
                                        .disciplineMasterEffects("vic")
                                        .gameAction(StandardGameActions.disciplineMaster("vic")));

        add(cards, CardBuilder.create("102117")
                                        .name("Vicissitude Poisoning")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102118")
                                        .name("Victim of Habit")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102119")
                                        .name("Vigil: The Thin Line")
                                        .type("Master")
                                        .clan("Defender")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(isReady(), isImbued(), hasClan(
                                                                                        "Defender"))))));

        add(cards, CardBuilder.create("102120")
                        .name("Vigilance")
                        .type("Power")
                        .disciplines("jud")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("jud"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("jud"))
                                .usable(allOf(isReady(), isLocked(), canPayConviction(1)))));

        add(cards, CardBuilder.create("102121")
                                        .name("Villein")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.villeinMaster()));

        add(cards, ActionWave20Factories.violationOfTrust("102122"));

        add(cards, CardBuilder.create("102123")
                                        .name("Virolax Facility")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ModifierReactionFactories.virtuosa("102124"));

        add(cards, CardBuilder.create("102125")
                                        .name("Visionquest")
                                        .type("Action")
                                        .clan("Ahrimane")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102264")
                        .name("Visions of Gehenna")
                        .type("Action Modifier")
                        .clan("Ravnos")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((game, action, effect, blocker) ->
                                                blocker.optionalCard().map(Card::isAlly).orElse(false)))
                                .assignable(allOf(vampireWith("pre"), hasClan("Ravnos")))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((game, action, effect, blocker) ->
                                                blocker.optionalCard().map(Card::isAlly).orElse(false))
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Visions of Gehenna")
                                        .limitedBleed())
                                .assignable(allOf(vampireWithSuperior("pre"), hasClan("Ravnos")))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("102265")
                        .name("Visions of Zapathasura")
                        .type("Reaction")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Visions of Zapathasura"))
                                .assignable(vampireWithAll("obf", "pre"))
                                .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions::reduceBleedToZeroOnAttach))
                                .assignable(vampireWithAllSuperior("obf", "pre"))
                                .usable(allOf(readyWithBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("102126")
                                        .name("Visit from the Capuchin")
                                        .type("Master")
                                        .unique()
                                        .attributeEffect(LibraryActionModifiers.visitFromTheCapuchinHandSize())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.set(Attributes.COUNTERS, 4);
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102126:replace_draw")
                                                        .name("Visit from the Capuchin: Burn Counter Instead of Replacing")
                                                        .use()
                                                        .replacementDraw()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (!(subject instanceof PlayerView player)) {
                                                                        return false;
                                                                }
                                                                View cap = provider != null
                                                                                ? provider
                                                                                : game.views()
                                                                                                .filter(v -> v.isInPlay() && !v
                                                                                                                .isContested())
                                                                                                .filter(v -> player.id()
                                                                                                                .equals(
                                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .filter(v -> "102126".equals(
                                                                                                                v.optionalString(
                                                                                                                                Attributes.CARD_ID)
                                                                                                                                .orElse(null)))
                                                                                                .findFirst()
                                                                                                .orElse(null);
                                                                boolean replacingSelf = cap != null
                                                                                && player.activeDrawContext()
                                                                                                .map(ctx -> cap.id().equals(
                                                                                                                ctx.sourceCardId()))
                                                                                                .orElse(false);
                                                                return cap != null
                                                                                && !replacingSelf
                                                                                && cap.isInPlay()
                                                                                && !cap.isContested()
                                                                                && player.id().equals(cap.controllerId())
                                                                                && cap.optionalInteger(Attributes.COUNTERS,
                                                                                                0) > 0;
                                                        })
                                                        .evaluate((game, actionView) -> {
                                                                View cap = actionView.provider().orElseGet(() -> game.views()
                                                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                                                .filter(v -> actionView.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> "102126".equals(
                                                                                                v.optionalString(
                                                                                                                Attributes.CARD_ID)
                                                                                                                .orElse(null)))
                                                                                .findFirst()
                                                                                .orElse(null));
                                                                if (cap != null) {
                                                                        int remaining = cap.optionalInteger(Attributes.COUNTERS,
                                                                                        0) - 1;
                                                                        if (remaining <= 0) {
                                                                                cap.set(Attributes.COUNTERS, 0);
                                                                                cap.burn(Region.ASH_HEAP);
                                                                        } else {
                                                                                cap.set(Attributes.COUNTERS, remaining);
                                                                        }
                                                                        game.reconcile();
                                                                }
                                                        })));

        add(cards, CombatWave15Factories.vitaeBlock("102127"));
    }

    /**
     * Registers part 2 of LibraryCardsVtoZ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102128")
                                        .name("Vivienne G\u00e9roux")
                                        .type("Ally")
                                        .sect(Sect.ANARCH)
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.voiceOfMadness("102129"));

        add(cards, ModifierReactionWave11Factories.voicesOfTheCastle("102130"));

        add(cards, CardBuilder.create("102266")
                        .name("Voracious Vermin")
                        .type("Combat")
                        .disciplines("ani")
                        .combatEffect(CombatEffectDefinition.builder("102266:burn_weapon")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102266:burn_weapon", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                            var targetWeapon = opposing.optionalWeaponCardId()
                                                    .flatMap(id -> opponent.attachedViews().stream()
                                                            .filter(v -> id.equals(v.id()) && v.isInPlay() && !v.isContested())
                                                            .findFirst())
                                                    .or(() -> opponent.attachedViews().stream()
                                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                                    && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                                            .findFirst());
                                            targetWeapon.ifPresent(weapon -> {
                                                weapon.set(Attributes.ATTACHED_TO, (String) null);
                                                weapon.optionalId(Attributes.OWNER)
                                                        .map(ownerId -> game.view().player(ownerId))
                                                        .ifPresent(owner -> weapon.set(Attributes.INDEX, owner.ashHeap().size()));
                                                weapon.moveTo(Region.ASH_HEAP);
                                                opponent.reconcile();
                                                weapon.optionalId(Attributes.OWNER)
                                                        .map(ownerId -> game.view().player(ownerId))
                                                        .ifPresent(PlayerView::reconcile);
                                            });
                                        })
                                        .build())
                                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                    if (Optional.of(striker.id()).equals(effect.subjectId())
                                            && combat.strikePass() >= 1
                                            && !"102266:burn_weapon".equals(candidate.strikeDefinitionId())) {
                                        return Optional.of("Additional strike from Voracious Vermin must burn weapon");
                                    }
                                    return Optional.empty();
                                }))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102266:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("ani")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102266:dodge_sup", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build())
                                        .additionalStrikes(1)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            combat.addAdditionalStrikes(subject.id(), 1);
                                            CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId("102266:burn_weapon")
                                                    .duration(CombatEffectDuration.ROUND)
                                                    .usesRemaining(1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(subject.id())
                                                    .sourceCardId(effect.sourceCardId().orElse(null))
                                                    .cardId("102266")
                                                    .build();
                                            combat.reconcile();
                                        })))
                                .assignable(vampireWithSuperior("ani"))));

        add(cards, CardBuilder.create("102131")
                        .name("Voter Captivation")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> StandardGameActions.resolveVoterCaptivation(
                                                        game, ref, effect, false))))
                                .assignable(vampireWith("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POST_REFERENDUM),
                                        referendumPassed())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> StandardGameActions.resolveVoterCaptivation(
                                                        game, ref, effect, true))))
                                .argument(StandardGameActions.voterCaptivationPoolAmountArgument(Attributes.AMOUNT))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POST_REFERENDUM),
                                        referendumPassed()))));

        add(cards, MasterWave21Factories.voxDomini("102132"));

        add(cards, CardBuilder.create("102133")
                                        .name("Vox Senis")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("102363")
                                        .name("The Vozhd of Gravesend")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(
                                                                                                Attributes.FOLLOWUP_DONE,
                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 4, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                vozhd,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102363:prevent")
                                                        .name("The Vozhd of Gravesend: Prevent 1 Damage")
                                                        .combat(CombatEffectDefinition.builder("102363:prevent_eff")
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
                                                                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && !subject.isUsedInCombatRound(
                                                                                                        "102363:prevent")
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> av.subject().ifPresent(
                                                                        s -> s.markUsedInCombatRound("102363:prevent"))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102363:cancel_strike")
                                                        .name("The Vozhd of Gravesend: Burn 1 Life to Cancel Strike Card")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                inWindow(GameWindow.CANCEL_WINDOW),
                                                                hasPriority(),
                                                                isReady(),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null
                                                                                                || subject.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) < 1) {
                                                                                        return false;
                                                                                }
                                                                                CombatView combat = game.view().currentCombat()
                                                                                                .orElse(null);
                                                                                if (combat == null
                                                                                                || !combat.isCombatant(subject
                                                                                                                .id())) {
                                                                                        return false;
                                                                                }
                                                                                GameActionView currentGa = game.view()
                                                                                                .currentGameAction()
                                                                                                .orElse(null);
                                                                                if (currentGa == null) {
                                                                                        return false;
                                                                                }
                                                                                UUID oppId = combat.opposingMinionId(subject
                                                                                                .id());
                                                                                if (!oppId.equals(currentGa.subjectId()
                                                                                                .orElse(null))) {
                                                                                        return false;
                                                                                }
                                                                                return currentGa.definition()
                                                                                                .combatEffectDefinition()
                                                                                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                                                                                .isPresent();
                                                                        }))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(vozhd -> {
                                                                        int remaining = vozhd.optionalInteger(Attributes.LIFE,
                                                                                        0) - 1;
                                                                        if (remaining > 0) {
                                                                                vozhd.set(Attributes.LIFE, remaining);
                                                                        } else {
                                                                                vozhd.set(Attributes.LIFE, 0);
                                                                                game.queue().pushFirst(Events
                                                                                                .changeMinionRegion(
                                                                                                                vozhd.id(),
                                                                                                                Region.ASH_HEAP,
                                                                                                                RegionChangeCause.ZERO_LIFE));
                                                                        }
                                                                });
                                                                av.cancelParent();
                                                        })));

        add(cards, CardBuilder.create("102364")
                                        .name("The Vozhd of Juiz de Fora")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .playDisciplineCardsAsVampire("ani", 5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false,
                                                                                                null, null, null, null);
                                                                                UUID burnId = action
                                                                                                .optionalId(Attributes.TARGET_CARD)
                                                                                                .orElse(action.sourceCard()
                                                                                                                .map(View::id)
                                                                                                                .orElse(null));
                                                                                if (burnId != null) {
                                                                                        game.views().filter(v -> burnId
                                                                                                        .equals(v.id()))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(victim -> victim
                                                                                                                        .moveTo(Region.ASH_HEAP));
                                                                                        game.reconcile();
                                                                                }
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                                .orElse(null);
                                                                                UUID ctrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.id().equals(selfId)
                                                                                                                || (v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId != null
                                                                                                                                && ctrlId.equals(v
                                                                                                                                                .controllerId())
                                                                                                                                && v.optionalCard()
                                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                                .orElse(false)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102364:steal_blood")
                                                        .name("The Vozhd of Juiz de Fora: Steal Blood as Life")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && provider.optionalInteger(
                                                                                        Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                        -1) != game.view().optionalInteger(
                                                                                                        Attributes.ROUND, 0)
                                                                        && provider.optionalInteger(Attributes.LIFE,
                                                                                        0) < LibraryMiscHelpers.printedLife(provider)
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Tzimisce").test(game, v)
                                                                                        && v.optionalInteger(Attributes.BLOOD,
                                                                                                        0) >= 1))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isVampire().test(
                                                                                                                                actionView.game(),
                                                                                                                                v)
                                                                                                                && hasClan("Tzimisce")
                                                                                                                                .test(actionView.game(),
                                                                                                                                                v)
                                                                                                                && v.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) >= 1)
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(1)
                                                                        .max(av -> {
                                                                                View vozhd = av.provider().orElse(null);
                                                                                UUID targetId = av
                                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                if (vozhd == null || targetId == null) {
                                                                                        return 0;
                                                                                }
                                                                                View target = av.game().views()
                                                                                                .filter(v -> targetId
                                                                                                                .equals(v.id()))
                                                                                                .findFirst()
                                                                                                .orElse(null);
                                                                                if (target == null) {
                                                                                        return 0;
                                                                                }
                                                                                int missingLife = Math.max(0,
                                                                                                LibraryMiscHelpers.printedLife(vozhd) - vozhd
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0));
                                                                                return Math.min(target.optionalInteger(
                                                                                                Attributes.BLOOD, 0),
                                                                                                missingLife);
                                                                        })
                                                                        .unit("blood")
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                View vozhd = actionView.provider().orElse(null);
                                                                UUID targetId = actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .orElse(null);
                                                                int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                                                                if (vozhd == null || targetId == null || amount <= 0) {
                                                                        return;
                                                                }
                                                                game.views().filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .ifPresent(tzimisce -> {
                                                                                        int missing = Math.max(0, LibraryMiscHelpers.printedLife(
                                                                                                        vozhd) - vozhd
                                                                                                                        .optionalInteger(
                                                                                                                                        Attributes.LIFE,
                                                                                                                                        0));
                                                                                        int actual = Math.min(amount, Math.min(
                                                                                                        tzimisce.optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0),
                                                                                                        missing));
                                                                                        if (actual > 0) {
                                                                                                tzimisce.set(Attributes.BLOOD,
                                                                                                                tzimisce.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) - actual);
                                                                                                vozhd.set(Attributes.LIFE, vozhd
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) + actual);
                                                                                                vozhd.set(Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                                                game.view().optionalInteger(
                                                                                                                                Attributes.ROUND,
                                                                                                                                0));
                                                                                        }
                                                                                });
                                                        })));

        add(cards, CardBuilder.create("102267")
                                        .name("The Vozhd of Sofia")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("102267:combat")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                        "102267:strike",
                                                                        StrikeKind.SPECIAL,
                                                                        3,
                                                                        DamageType.NORMAL,
                                                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                        false)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false, null,
                                                                                                null, null, null);
                                                                                UUID burnId = action.optionalId(
                                                                                                Attributes.TARGET_CARD)
                                                                                                .orElse(action.sourceCard()
                                                                                                                .map(View::id)
                                                                                                                .orElse(null));
                                                                                if (burnId != null) {
                                                                                        game.views().filter(v -> burnId
                                                                                                        .equals(v.id()))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(victim -> victim
                                                                                                                        .moveTo(Region.ASH_HEAP));
                                                                                        game.reconcile();
                                                                                }
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                                .orElse(null);
                                                                                UUID ctrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.id().equals(selfId)
                                                                                                                || (v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId != null
                                                                                                                                && ctrlId.equals(v
                                                                                                                                                .controllerId())
                                                                                                                                && v.optionalCard()
                                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                                .orElse(false)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102267:discard_for_life")
                                                        .name("The Vozhd of Sofia: Discard Ally/Retainer for +2 Life")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.HAND
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && v.optionalCard().map(c -> "Ally"
                                                                                                        .equals(c.get(Card.TYPE))
                                                                                                        || "Retainer".equals(c
                                                                                                                        .get(Card.TYPE)))
                                                                                                        .orElse(false)))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.HAND
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(card -> card
                                                                                                .moveTo(Region.ASH_HEAP));
                                                                actionView.provider().ifPresent(sofia -> sofia.set(
                                                                                Attributes.LIFE,
                                                                                sofia.optionalInteger(Attributes.LIFE, 0) + 2));
                                                                game.reconcile();
                                                        })));

        add(cards, CardBuilder.create("102365")
                                        .name("The Vozhd of Szczecin")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(
                                                                                                Attributes.FOLLOWUP_DONE,
                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 4, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                vozhd,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102365:prevent")
                                                        .name("The Vozhd of Szczecin: Discard Protean Card to Prevent 2 Damage")
                                                        .combat(CombatEffectDefinition.builder("102365:prevent_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                        .amount(2)
                                                                                        .allowedTypes(DamageType.NORMAL,
                                                                                                        DamageType.AGGRAVATED)
                                                                                        .allowedSources(
                                                                                                        DamageSourceKind.MINION,
                                                                                                        DamageSourceKind.RETAINER,
                                                                                                        DamageSourceKind.CARD)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> {
                                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                                        return List.of();
                                                                                }
                                                                                return player.hand().stream()
                                                                                                .filter(c -> c.optionalCard()
                                                                                                                .map(card -> card
                                                                                                                                .get(Disciplines.PROTEAN) != null)
                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && !subject.isUsedInCombat(
                                                                                                        "102365:prevent")
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent()
                                                                                        && game.view().player(subject
                                                                                                        .controllerId()) != null
                                                                                        && game.view().player(subject
                                                                                                        .controllerId())
                                                                                                        .hand()
                                                                                                        .stream()
                                                                                                        .anyMatch(c -> c.optionalCard()
                                                                                                                        .map(card -> card
                                                                                                                                        .get(Disciplines.PROTEAN) != null)
                                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(
                                                                                s -> s.markUsedInCombat("102365:prevent"));
                                                                av.optionalId(Attributes.TARGET_CARD)
                                                                                .filter(game::hasView)
                                                                                .map(game::getView)
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.ASH_HEAP);
                                                                                        if (av.controller() instanceof PlayerView player) {
                                                                                                player.reconcile();
                                                                                        }
                                                                                });
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102365:unlock")
                                                        .name("The Vozhd of Szczecin: Burn 1 Blood to Unlock")
                                                        .use()
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                not(isActivePlayer()),
                                                                isReady(),
                                                                canPayBlood(1)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(vozhd -> av.subject()
                                                                        .ifPresent(vamp -> {
                                                                                StandardGameActions.payBlood(vamp, 1);
                                                                                vozhd.set(Attributes.LOCKED, false);
                                                                                game.view().appendActionLogDetail(
                                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                .orElse(null),
                                                                                                "burned 1 blood to unlock The Vozhd of Szczecin");
                                                                        })))));

        add(cards, MasterWave12Factories.vulnerability("102134"));

        add(cards, CardBuilder.create("102135")
                                        .name("Vulture's Buffet")
                                        .type("Action")
                                        .disciplines("spi obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obf"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102136")
                        .name("Waiting Game")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("102137")
                        .name("Wake with Evening's Freshness")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject())
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("102138")
                        .name("Walk of Caine")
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

        add(cards, CardBuilder.create("102139")
                        .name("Walk of Flame")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102139:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "102139:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("tha"))
                                .usable((g, s) -> g.view().currentCombat()
                                        .map(c -> c.round() > 1
                                                || (c.round() == 1
                                                        && StandardGameActions
                                                                .allowsFirstRoundBloodSorceryStrike(g, s)))
                                        .orElse(false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102139:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "102139:sup",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWithSuperior("tha"))
                                .usable((g, s) -> g.view().currentCombat()
                                        .map(c -> c.round() > 1
                                                || (c.round() == 1
                                                        && StandardGameActions
                                                                .allowsFirstRoundBloodSorceryStrike(g, s)))
                                        .orElse(false))));

        add(cards, CardBuilder.create("102140")
                        .name("Walk through Arcadia")
                        .type("Action Modifier")
                        .clan("Malkavian antitribu")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Malkavian antitribu"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102141")
                                        .name("Walks-With-Might")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102347")
                        .name("Wall of Filth")
                        .type("Combat")
                        .path("Caine")
                        .disciplines("pro tha")
                        .combatEffect(CombatEffectDefinition.builder("102347:prevent_inf")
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
                        .combatEffect(CombatEffectDefinition.builder("102347:prevent_sup")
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
                        .providedGameAction(GameActionDefinitionBuilder.create("102347:burn")
                                .name("Burn Wall of Filth to prevent 2 damage")
                                .combat()
                                .assignable(isVampire())
                                .usable(allOf(
                                        hasActiveCombat(),
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> game != null && subject != null
                                                && subject.attachedViews().stream()
                                                        .filter(v -> v.isInPlay()
                                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                        .findFirst()
                                                        .map(card -> DisciplineLevel.SUPERIOR.equals(
                                                                card.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null))
                                                                ? hasPendingDamage().test(game, subject)
                                                                : hasPendingDamage(DamageType.NORMAL).test(game, subject))
                                                        .orElse(false)))
                                .evaluate((game, actionView) -> game.view().currentCombat().ifPresent(combat ->
                                        actionView.subject().ifPresent(subject ->
                                                subject.attachedViews().stream()
                                                        .filter(v -> v.isInPlay()
                                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                        .findFirst()
                                                        .ifPresent(card -> {
                                                            boolean sup = DisciplineLevel.SUPERIOR.equals(
                                                                    card.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null));
                                                            CombatEffectView.builder(game)
                                                                    .combatId(combat.id())
                                                                    .definitionId(sup ? "102347:prevent_sup" : "102347:prevent_inf")
                                                                    .duration(CombatEffectDuration.ROUND)
                                                                    .usesRemaining(1)
                                                                    .index(combat.nextEffectSequence())
                                                                    .subjectId(subject.id())
                                                                    .sourceCardId(card.id())
                                                                    .cardId("102347")
                                                                    .build();
                                                            card.set(Attributes.ATTACHED_TO, (String) null);
                                                            card.optionalId(Attributes.OWNER)
                                                                    .map(ownerId -> game.view().player(ownerId))
                                                                    .ifPresent(owner -> card.set(Attributes.INDEX, owner.ashHeap().size()));
                                                            card.moveTo(Region.ASH_HEAP);
                                                            subject.reconcile();
                                                            card.optionalId(Attributes.OWNER)
                                                                    .map(ownerId -> game.view().player(ownerId))
                                                                    .ifPresent(PlayerView::reconcile);
                                                            combat.reconcile();
                                                        })))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.INFERIOR))
                                .assignable(allOf(vampireWithAny("pro", "tha"), hasPath("Caine")))
                                .usable((game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.isInPlay()
                                                        && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.SUPERIOR))
                                .assignable(allOf(vampireWithAnySuperior("pro", "tha"), hasPath("Caine")))
                                .usable((game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.isInPlay()
                                                        && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))));

        add(cards, CardBuilder.create("102142")
                                        .name("Wall Street Night, Financial Newspaper")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102142:intercept")
                                                        .name("Wall Street Night: Lock for +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Wall Street Night"))
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                        isReady(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentAction()
                                                                                                        .filter(a -> !a.isDirected())
                                                                                                        .isPresent()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102142:steal_investment")
                                                        .name("Wall Street Night: Move 1 Counter from Investment Card to Pool")
                                                        .action(ActionDefinition.builder("102142:steal_investment")
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(inv -> inv.isInPlay()
                                                                                                        && !inv.isContested()
                                                                                                        && inv.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) >= 1)
                                                                                        .ifPresent(inv -> action.actingPlayer()
                                                                                                        .ifPresent(player -> {
                                                                                                                inv.set(Attributes.COUNTERS,
                                                                                                                                inv.optionalInteger(
                                                                                                                                                Attributes.COUNTERS,
                                                                                                                                                0)
                                                                                                                                                - 1);
                                                                                                                player.set(Attributes.POOL,
                                                                                                                                player.pool() + 1);
                                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                                "moved 1 counter from investment to pool");
                                                                                                        }))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested())
                                                                                        .filter(v -> v.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) >= 1)
                                                                                        .filter(v -> {
                                                                                                String cid = v.optionalString(
                                                                                                                Attributes.CARD_ID)
                                                                                                                .orElse("");
                                                                                                return "101502".equals(cid)
                                                                                                                || "101707".equals(
                                                                                                                                cid)
                                                                                                                || "101769".equals(
                                                                                                                                cid)
                                                                                                                || "101917".equals(
                                                                                                                                cid)
                                                                                                                || "102110".equals(
                                                                                                                                cid);
                                                                                        })
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && v.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) >= 1
                                                                                                        && java.util.Set.of(
                                                                                                                        "101502",
                                                                                                                        "101707",
                                                                                                                        "101769",
                                                                                                                        "101917",
                                                                                                                        "102110")
                                                                                                                        .contains(v.optionalString(
                                                                                                                                        Attributes.CARD_ID)
                                                                                                                                        .orElse("")))))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(loc -> loc.set(Attributes.LOCKED, true)))));

        add(cards, ModifierReactionWave11Factories.wanderersCounsel("102143"));

        add(cards, CardBuilder.create("102144")
                                        .name("War Ghoul")
                                        .type("Ally")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("102144:prevent_1")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .initialUses(-1)
                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                        .amount(1)
                                                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                                        .allowedSources(
                                                                                        DamageSourceKind.MINION,
                                                                                        DamageSourceKind.RETAINER,
                                                                                        DamageSourceKind.CARD)
                                                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(ghoul -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                ghoul,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102144:burn_location")
                                                        .name("War Ghoul: Lock and Burn Self to Burn a Location")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null
                                                                                        && subject != null
                                                                                        && !subject.optionalBoolean(Attributes.LOCKED, false)
                                                                                        && game.view().currentCombat().isEmpty()
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && v.optionalCard()
                                                                                                                        .map(Card::isLocation)
                                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && !provider.isContested()
                                                                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                                        || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay() && !v.isContested())
                                                                                        .filter(v -> v.optionalCard()
                                                                                                        .map(Card::isLocation)
                                                                                                        .orElse(false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                View targetLoc = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                                                                av.subject().ifPresent(ghoul -> {
                                                                        ghoul.set(Attributes.LOCKED, true);
                                                                        ghoul.burn(Region.ASH_HEAP);
                                                                });
                                                                targetLoc.optionalId(Attributes.ATTACHED_TO)
                                                                                .filter(game::hasView)
                                                                                .ifPresent(hostId -> game.getView(hostId)
                                                                                                .detachView(targetLoc));
                                                                targetLoc.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                                String locName = targetLoc.optionalCard().map(Card::name)
                                                                                .orElse("location");
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                "burned " + locName);
                                                        })));

        add(cards, CardBuilder.create("102348")
                        .name("War of Ages")
                        .type("Political Action")
                        .unique()
                        .predatorOustPoolBonus(3, true)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed((game, ref) -> {
                                            View card = ref.sourceCard()
                                                    .or(() -> ref.optionalId(Attributes.ACTION)
                                                            .filter(game::hasView)
                                                            .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                            .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                                    .orElse(null);
                                            PlayerView caller = ref.callingPlayer().orElse(null);
                                            if (card != null && caller != null) {
                                                card.set(Attributes.CONTROLLER, caller.id());
                                                card.set(Attributes.LOCKED, false);
                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                caller.attachView(card);
                                                game.checkContest(card);
                                                caller.reconcile();
                                            }
                                        }))
                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102348:prey_burn_pool")
                                .name("War of Ages: Prey Burns 1 Pool")
                                .use()
                                .mandatory((game, subject) -> true)
                                .assignable(isPlayer())
                                .usable(allOf(inPhase(Phase.UNLOCK), isActivePlayer()))
                                .usable((game, provider, subject) -> provider != null
                                        && subject instanceof PlayerView prey
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.isUsedThisTurn("102348:unlock")
                                        && prey.id().equals(game.view().player(provider.controllerId()).preyId()))
                                .evaluate((game, av) -> av.provider().ifPresent(war -> {
                                    war.markUsedThisTurn("102348:unlock");
                                    if (av.subject().orElse(null) instanceof PlayerView prey && !prey.isOusted()) {
                                        StandardGameActions.payPool(game, prey, 1);
                                        game.queue().push(net.vekn.vtes.events.Events.checkGameState());
                                    }
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("102348:burn")
                                .name("War of Ages: Call Referendum to Burn")
                                .political(ReferendumDefinition.builder("102348:burn")
                                        .onStart((game, ref) -> ref.callingPlayer()
                                                .ifPresent(p -> StandardGameActions.payPool(game, p, 1)))
                                        .resolvePassed((game, ref) -> ref.sourceCard()
                                                .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                        .filter(game::hasView)
                                                        .map(game::getView))
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(readyWithPool(1))
                                .usable(providerInPlay())));

        add(cards, ActionCardFactories.bountyHuntAction(
                                        "102145", "War Party",
                                        vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                        List.of(Title.ARCHBISHOP, Title.PRISCUS, Title.CARDINAL, Title.REGENT),
                                        false));

        add(cards, CardBuilder.create("102146")
                                        .name("Warding the Beast")
                                        .type("Action")
                                        .disciplines("val pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("val"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("val"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102147")
                                        .name("Warning Sirens")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, PoliticalWave13Factories.warrant("102148"));

        add(cards, CardBuilder.create("102216")
                        .name("The Warrens")
                        .type("Reaction")
                        .clan("Nosferatu")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from The Warrens")
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                1,
                                                "+1 intercept (titled Nosferatu) from The Warrens",
                                                (g, act, eff) -> eff.subject()
                                                        .map(s -> isTitled().test(g, s))
                                                        .orElse(false)))
                                .assignable(vampireOfClan("Nosferatu"))
                                .usable(allOf(readyToReactWithBlood(1), isDirectedAtController(), canGainIntercept()))));

        add(cards, CardBuilder.create("102149")
                                        .name("Warsaw Station")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Nosferatu")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Nosferatu")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102149:unlock_nosferatu")
                                                        .name("Warsaw Station: Unlock Acting Nosferatu After Successful Undirected Action")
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
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || action.isDirected()
                                                                                || action.optionalBoolean(
                                                                                                Attributes.WARSAW_STATION_UNLOCK,
                                                                                                false)) {
                                                                        return false;
                                                                }
                                                                return action.actingMinion()
                                                                                .filter(actor -> hasClan("Nosferatu").test(game,
                                                                                                actor))
                                                                                .isPresent();
                                                        })
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> game.view().currentAction()
                                                                                        .ifPresent(action -> {
                                                                                                card.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                action.set(Attributes.WARSAW_STATION_UNLOCK,
                                                                                                                true);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102149:rescue_torpor")
                                                        .name("Warsaw Station: Burn to Move Nosferatu from Torpor to Ready")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.TORPOR
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Nosferatu").test(game, v)))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Nosferatu"),
                                                                                        inRegion(Region.TORPOR)),
                                                                        Region.TORPOR))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(vamp -> {
                                                                                                card.burn(Region.ASH_HEAP);
                                                                                                vamp.moveTo(Region.READY);
                                                                                                game.reconcile();
                                                                                        })))));

        add(cards, CardBuilder.create("102150")
                                        .name("Warzone Hunting Ground")
                                        .type("Master")
                                        .clan("Brujah")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("102151")
                                        .name("Wash")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.wash()));

        add(cards, CardBuilder.create("102152")
                                        .name("Wasserschloss Anif, Austria")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Tremere")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Tremere")))))
                                        .providedGameAction(StandardGameActions.wasserschlossAddBlood())
                                        .providedGameAction(StandardGameActions.wasserschlossToUncontrolled())
                                        .providedGameAction(StandardGameActions.wasserschlossBurn()));

        add(cards, CardBuilder.create("102153")
                                        .name("Waste Management Operation")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah antitribu")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Brujah antitribu")))))
                                        .providedGameAction(StandardGameActions.wasteManagementReturn()));

        add(cards, CardBuilder.create("102154")
                        .name("Watch Commander")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Watch Commander"))
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(allOf(isReadyToReact(), isDirectedAction(), canGainIntercept()))));

        add(cards, MasterWave12Factories.watchtowerChosenAreCalled("102155"));

        add(cards, MasterWave12Factories.watchtowerFourRideForth("102156"));

        add(cards, PoliticalWave13Factories.watchtowerGreatestFall("102157"));

        add(cards, CardBuilder.create("102158")
                                        .name("Watchtower: The Wolves Feed")
                                        .type("Master")
                                        .watchtower()
                                        .poolCost(1)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                        isSeraph()))))));

        add(cards, CardBuilder.create("102159")
                                        .name("Waters of Duat")
                                        .type("Action")
                                        .clan("Ministry")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .putsVampireInPlay()
                                                                        .resolveAction(StandardGameActions::resolveWatersOfDuat))
                                                        .assignable(allOf(
                                                                vampireOfClan("Ministry"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentActionWave14Factories.waveOfInsanity("102160"));

        add(cards, CombatWave15Factories.waveOfLethargy("102161"));

        add(cards, CardBuilder.create("102162")
                        .name("Waxen Poetica")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave9Factories.weakness("102163"));

        add(cards, CardBuilder.create("102164")
                        .name("Weather Control")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102164:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(vampireWith("tha"))
                                .usable(allOf(
                                        notPlayedCombatCardInCombat("102164"),
                                        (game, subject) -> game != null && game.view().currentCombat()
                                                .map(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                                .orElse(false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102164:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(vampireWithSuperior("tha"))
                                .usable(allOf(
                                        notPlayedCombatCardInCombat("102164"),
                                        (game, subject) -> game != null && game.view().currentCombat()
                                                .map(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                                .orElse(false)))));
    }

    /**
     * Registers part 3 of LibraryCardsVtoZ (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102165")
                                        .name("Web of Knives Recruit")
                                        .type("Action")
                                        .clan("Banu Haqim")
                                        .capacity(3)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102166")
                                        .name("Week of Nightmares")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        controlsReadyClan("Ravnos"),
                                                                        (game, subject) -> !game.view().optionalBoolean(
                                                                                        Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                        false)))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> {
                                                                                game.view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                                true);
                                                                                StandardGameActions.putPlayedMasterInPlay(game,
                                                                                                actionView, player);
                                                                                actionView.provider()
                                                                                                .ifPresent(card -> card.set(
                                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                                10));
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102166:hunt")
                                                        .name("Week of Nightmares: Steal 1 Blood from Another Ravnos")
                                                        .action(ActionDefinition.builder("102166:hunt")
                                                                        .hunt()
                                                                        .directed(true)
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> {
                                                                                View actor = action.actingMinion().orElse(null);
                                                                                View target = action.targetMinion()
                                                                                                .orElse(null);
                                                                                if (actor != null && target != null
                                                                                                && canPayBlood(1).test(game,
                                                                                                                target)) {
                                                                                        StandardGameActions.payBlood(target, 1);
                                                                                        StandardGameActions.gainBloodCapped(
                                                                                                        actor, 1);
                                                                                }
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && !v.id().equals(
                                                                                                                        subject.id())
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(game, v)
                                                                                                        && canPayBlood(1).test(
                                                                                                                        game,
                                                                                                                        v))))
                                                        .usable(providerInPlay())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.subject()
                                                                                        .map(actor -> av.game().views()
                                                                                                        .filter(v -> v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                                        && !v.isContested()
                                                                                                                        && !v.id().equals(
                                                                                                                                        actor.id())
                                                                                                                        && isVampire().test(
                                                                                                                                        av.game(),
                                                                                                                                        v)
                                                                                                                        && hasClan("Ravnos")
                                                                                                                                        .test(av.game(), v)
                                                                                                                        && canPayBlood(1)
                                                                                                                                        .test(av.game(), v))
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102166:move_counter")
                                                        .name("Week of Nightmares: Move Nightmare Counter to a Ravnos")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) <= 0
                                                                                || subject == null
                                                                                || !subject.id().equals(
                                                                                                game.view().activePlayerId())
                                                                                || game.view().phase() != Phase.UNLOCK) {
                                                                        return false;
                                                                }
                                                                String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                                + ":" + subject.id();
                                                                if (marker.equals(game.view()
                                                                                .optionalString(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN)
                                                                                .orElse(null))) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Ravnos").test(game, v));
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                                + ":" + av.controllerId();
                                                                game.view().set(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN,
                                                                                marker);
                                                                int remaining = Math.max(
                                                                                0,
                                                                                provider.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) - 1);
                                                                provider.set(Attributes.NIGHTMARE_COUNTERS, remaining);
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.NIGHTMARE_COUNTERS,
                                                                                target.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) + 1);
                                                                if (remaining <= 0) {
                                                                        game.views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(game, v)
                                                                                                        && v.optionalInteger(
                                                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                                                        0) > 0)
                                                                                        .toList()
                                                                                        .forEach(ravnos -> {
                                                                                                int counters = ravnos
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                                                0);
                                                                                                ravnos.set(Attributes.NIGHTMARE_COUNTERS,
                                                                                                                (String) null);
                                                                                                if (ravnos.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0) >= counters) {
                                                                                                        StandardGameActions
                                                                                                                        .payBlood(ravnos,
                                                                                                                                        counters);
                                                                                                } else {
                                                                                                        game.queue().push(Events
                                                                                                                        .changeMinionRegion(
                                                                                                                                        ravnos.id(),
                                                                                                                                        Region.ASH_HEAP,
                                                                                                                                        net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                                                }
                                                                                        });
                                                                        PlayerView owner = game.view()
                                                                                        .player(provider.ownerId());
                                                                        provider.set(Attributes.INDEX, owner.ashHeap().size());
                                                                        provider.moveTo(Region.ASH_HEAP);
                                                                        owner.reconcile();
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("102167")
                                        .name("Weeping Stone")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(3)
                                        .attributeEffect(Attributes.HAND_SIZE, 1)
                                        .gameAction(StandardGameActions.locationPlay(3, null))
                                        .providedGameAction(StandardGameActions.weepingStoneGainBlood())
                                        .providedGameAction(StandardGameActions.weepingStoneBurn()));

        add(cards, CardBuilder.create("102168")
                        .name("Weigh the Heart")
                        .type("Action Modifier")
                        .disciplines("aus ser")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAll("aus", "ser"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAllSuperior("aus", "ser"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102169")
                        .name("Weighted Walking Stick")
                        .type("Combat")
                        .weapon(WeaponDefinition.builder(StrikeDefinition.builder("102169:strike", StrikeKind.WEAPON_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE
                                                    || opposing.kind() == StrikeKind.COMBAT_ENDS) {
                                                return;
                                            }
                                            int amount = Math.max(0,
                                                    striker.integerValue(Attributes.STRENGTH, 0).value() + 1);
                                            if (amount > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId("102169")
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(amount)
                                                        .build());
                                                if (source != null) {
                                                    int remaining = Math.max(0,
                                                            source.optionalInteger(Attributes.COUNTERS, 0) - amount);
                                                    source.set(Attributes.COUNTERS, remaining);
                                                    if (remaining <= 0) {
                                                        GameEventHandler.burnInPlayCard(game, source);
                                                    }
                                                }
                                            }
                                        })
                                        .build())
                                .weaponType(WeaponDefinition.WeaponType.MELEE))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102169:equip")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .onAttach((game, combat, effect) -> effect.sourceCardId()
                                                .flatMap(cardUuid -> game.views()
                                                        .filter(v -> cardUuid.equals(v.id()))
                                                        .findFirst())
                                                .ifPresent(card -> effect.subject().ifPresent(subject -> {
                                                    card.set(Attributes.COUNTERS, 5);
                                                    card.moveTo(Region.IN_PLAY);
                                                    subject.attachView(card);
                                                    card.optionalId(Attributes.CONTROLLER)
                                                            .flatMap(ctrlId -> game.views()
                                                                    .filter(v -> ctrlId.equals(v.id()))
                                                                    .filter(PlayerView.class::isInstance)
                                                                    .map(PlayerView.class::cast)
                                                                    .findFirst())
                                                            .ifPresent(PlayerView::reconcile);
                                                }))))
                                .assignable(isMinion())
                                .usable(notHasAttachedCard("102169"))));

        add(cards, CardBuilder.create("102170")
                        .name("Weirding Stone")
                        .type("Equipment")
                        .clan("Tzimisce")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(readyWithBlood(1))));

        add(cards, CombatCardFactories.wellAimedCar("102171"));

        add(cards, ActionWave16Factories.wellMarked("102172"));

        add(cards, CardBuilder.create("102173")
                                        .name("Wendell Delburton")
                                        .type("Ally")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("102174")
                                        .name("Werewolf Pack")
                                        .type("Ally")
                                        .life(3)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Gangrel")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102285")
                        .name("Where the Veil Thins")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Where the Veil Thins"))
                                .assignable(vampireWith("obl"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Where the Veil Thins")
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD_NO_OBL:1")))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(isReady())));

        add(cards, EquipmentActionWave14Factories.whispersFromTheDead("102175"));

        add(cards, CardBuilder.create("102176")
                                        .name("Whispers of the Nictuku")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CombatWave15Factories.whistlingUpTheBeast("102177"));

        add(cards, CardBuilder.create("102178")
                        .name("White Nights Massacre")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, EquipmentCardFactories.grenadeWeapon(
                        "102179", "White Phosphorus Grenade", 1, 2, DamageType.AGGRAVATED, 1, DamageType.AGGRAVATED));

        add(cards, CardBuilder.create("102180")
                                        .name("Wider View")
                                        .type("Master")
                                        .trifle()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                                player);
                                                                actionView.subject().ifPresent(View::syncProvidedGameActions);
                                                        }))
                                        .providedGameAction(StandardGameActions.widerViewCycleCrypt())
                                        .providedGameAction(StandardGameActions.widerViewBurnForPool()));

        add(cards, CardBuilder.create("102181")
                                        .name("The Wildebeest")
                                        .type("Action")
                                        .clan("Ahrimane")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102182")
                                        .name("Will of the Council")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102183")
                        .name("Will-o'-the-Wisp")
                        .type("Action Modifier")
                        .disciplines("chi")
                        .bloodCost("X")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("chi"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("chi"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102184")
                        .name("Winchester Mansion")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102185")
                        .name("Wind Dance")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102185:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("tha")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(2)
                                        .strikeDefinition(StrikeDefinition.builder("102185:dodge_sup", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build())
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                                combat.addLimitedAdditionalStrike(subject.id());
                                            }
                                        }))
                                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                            if (Optional.of(striker.id()).equals(effect.subjectId())
                                                    && combat.strikePass() >= 1
                                                    && candidate.kind() != StrikeKind.DODGE) {
                                                return Optional.of("Additional strike from Wind Dance must be dodge");
                                            }
                                            return Optional.empty();
                                        }))
                                .assignable(vampireWithSuperior("tha"))));

        add(cards, ReactionWave25Factories.wingedSecond("102186"));

        add(cards, ActionWave16Factories.wiseSpider("102187"));

        add(cards, CombatWave19Factories.withering("102188"));

        add(cards, CardBuilder.create("102189")
                                        .name("WMRH Talk Radio")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(StandardGameActions.wmrhIntercept()));

        add(cards, CardBuilder.create("102190")
                        .name("Wolf Claws")
                        .type("Combat")
                        .disciplines("pro")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102190:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .assignable(vampireWith("pro"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102190:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, AllyRetainerFactories.wolfCompanion("102191"));

        add(cards, CardBuilder.create("102192")
                        .name("Wooden Stake")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionCardFactories.theWorldsACanvas("102193"));

        add(cards, CardBuilder.create("102194")
                        .name("Wormwood")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, PoliticalWave13Factories.wrathOfTheInnerCircle("102195"));

        add(cards, EquipmentActionWave14Factories.writOfAcceptance("102196"));

        add(cards, ModifierReactionWave11Factories.wrongAndCrosswise("102197"));

        add(cards, CardBuilder.create("102198")
                                        .name("XTC-Laced Blood")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("102199")
                                        .name("Yawp Court")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasSect(Sect.SABBAT))))));

        add(cards, PoliticalWave22Factories.yearOfFortune("102200"));

        add(cards, CardBuilder.create("102201")
                                        .name("Yoruba Shrine")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_action")
                                                        .name("Yoruba Shrine: Lock to Fail Directed Action")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveAction(),
                                                                        inActionState(
                                                                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        ActionState.SELECT_BLOCKERS),
                                                                        hasImpulse(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.view().currentAction()
                                                                                                        .filter(ActionView::isDirected)
                                                                                                        .filter(a -> a.blockAttempt() == 0
                                                                                                                        && a.attachedEffects()
                                                                                                                                        .stream()
                                                                                                                                        .allMatch(e -> e.definition()
                                                                                                                                                        .isAsActionIsAnnounced()))
                                                                                                        .flatMap(ActionView::targetMinion)
                                                                                                        .filter(target -> isControlledReadyBanuHaqim(
                                                                                                                        game,
                                                                                                                        target,
                                                                                                                        subject.id()))
                                                                                                        .isPresent()))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                                shrine.set(Attributes.LOCKED, true);
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.actingMinion()
                                                                                        .ifPresent(actor -> actor.set(
                                                                                                        Attributes.LOCKED,
                                                                                                        false));
                                                                        action.failFromEffect();
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_referendum")
                                                        .name("Yoruba Shrine: Lock to Fail Referendum")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING),
                                                                        hasImpulse(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.view().currentReferendum()
                                                                                                        .filter(ref -> ref
                                                                                                                        .castVotesFor() == 0
                                                                                                                        && ref.castVotesAgainst() == 0
                                                                                                                        && ref.ballotsFor() == 0
                                                                                                                        && ref.ballotsAgainst() == 0
                                                                                                                        && !ref.optionalBoolean(
                                                                                                                                        Attributes.AUTO_PASSED,
                                                                                                                                        false))
                                                                                                        .filter(ref -> referendumChoosesControlledReadyBanuHaqim(
                                                                                                                        game,
                                                                                                                        ref,
                                                                                                                        subject.id()))
                                                                                                        .isPresent()))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                                shrine.set(Attributes.LOCKED, true);
                                                                game.view().currentReferendum().ifPresent(ref -> {
                                                                        ref.callingMinion()
                                                                                        .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                        false));
                                                                        ref.action()
                                                                                        .flatMap(ActionView::actingMinion)
                                                                                        .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                        false));
                                                                        ref.failFromEffect();
                                                                });
                                                        }))));

        add(cards, CardBuilder.create("102202")
                                        .name("Young Bloods")
                                        .type("Ally")
                                        .life(3)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102203")
                        .name("Zaire River Ferry")
                        .type("Equipment")
                        .clan("Lasombra")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102204")
                        .name("Zapaderin")
                        .type("Action Modifier")
                        .clan("Ravnos")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(readyWithBlood(1))));

        add(cards, ModifierReactionFactories.zephyr("102205"));

        add(cards, CardBuilder.create("102206")
                                        .name("Zillah's Tears")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102207")
                                        .name("Zillah's Valley")
                                        .type("Master")
                                        .poolCost(5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(5),
                                                                        hasUncontrolledVampireMatching(hasMinCapacity(8))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.UNCONTROLLED)
                                                                        .candidates(actionView -> actionView.game().views()
                                                                                        .filter(v -> actionView.controllerId()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.UNCONTROLLED)
                                                                                        .filter(v -> isVampire().test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> hasMinCapacity(8).test(
                                                                                                        actionView.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                View target = game.getView(
                                                                                actionView.mandatoryId(Attributes.TARGET_CARD));
                                                                if (target.optionalEnum(Attributes.REGION, Region.class,
                                                                                null) == Region.UNCONTROLLED) {
                                                                        StandardGameActions.gainBlood(target, 4);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CombatWave23Factories.zipGun("102208"));
    }

    /**
     * Registers part 4 of LibraryCardsVtoZ (4 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, EquipmentActionWave14Factories.zipLine("102209"));

        add(cards, AllyRetainerFactories.zombie("102210"));

        add(cards, CardBuilder.create("102211")
                                        .name("Zoning Board")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102212")
                                        .name("Zoo Hunting Ground")
                                        .type("Master")
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));
    }
}
