package net.vekn.vtes.cards.library.master;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isScarce;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (99 cards, alphabetical).
 */
public final class MasterCardsItoO {

    private MasterCardsItoO() {
    }

    /**
     * Registers part 1 of MasterCardsItoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, illegalSearchAndSeizure("100951"));

        add(cards, inMemoryOfTheTwoLands("100967"));

        add(cards, inbaseDiscotekFrankfurt("100968"));

        add(cards, CardBuilder.create("100969")
                                        .name("Inceptor")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, infamousInsurgent("100975"));

        add(cards, infamousWarlock("100976"));

        add(cards, infernalPact("100979"));

        add(cards, CardBuilder.create("100984")
                                        .name("Information Highway")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, informationNetwork("100985"));

        add(cards, instability("100993"));

        add(cards, CardBuilder.create("100996")
                                        .name("Institution Hunting Ground")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, insuranceScam("100997"));

        add(cards, intoTheFire("101000"));

        add(cards, ishtarriWarlord("101012"));

        add(cards, islandOfYiaros("101013"));

        add(cards, CardBuilder.create("101019")
                                        .name("Jake Washington")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101024")
                                        .name("Joseph Pander")
                                        .type("Master")
                                        .clan("Pander")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Pander"))));

        add(cards, CardBuilder.create("101030")
                                        .name("Jungle Hunting Ground")
                                        .type("Master")
                                        .clan("Akunanse")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Akunanse", 1))
                                        .providedGameAction(StandardGameActions.jungleHuntingGroundAddBlood())
                                        .providedGameAction(StandardGameActions.jungleHuntingGroundMoveBlood()));

        add(cards, kaymakliNightmares("101036"));

        add(cards, CardBuilder.create("101042")
                                        .name("The Khabar: Community")
                                        .type("Master")
                                        .unique()
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.khabarCommunityStealth())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Banu Haqim")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101042:burn")
                                                        .name("The Khabar: Community (Burn)")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, khobarTowersAlKhubar("101048"));

        add(cards, CardBuilder.create("101054")
                                        .name("Kindred Society Games")
                                        .type("Master")
                                        .clan("Toreador")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Toreador"))));

        add(cards, CardBuilder.create("101059")
                                        .name("King's Rising")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, kingstonPenitentiary("101060"));

        add(cards, CardBuilder.create("101067")
                                        .name("KRCG News Radio")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.krcgIntercept())
                                        .providedGameAction(StandardGameActions.krcgInterceptOther()));

        add(cards, CardBuilder.create("101068")
                                        .name("Kumpania")
                                        .type("Master")
                                        .unique()
                                        .clan("Ravnos")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101068:intercept")
                                                        .name("Kumpania: Lock for +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Kumpania"))
                                                        .assignable(allOf(vampireOfClan("Ravnos"), hasMinCapacity(5)))
                                                        .usable(isReady())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(k -> k.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("101070")
                                        .name("The Labyrinth")
                                        .type("Master")
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101070:use")
                                                        .name("The Labyrinth: +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from The Labyrinth"))
                                                        .assignable(vampireOfClan("Nosferatu"))
                                                        .usable(allOf(isActingMinion(), canGainStealth()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(
                                                                                        Attributes.HUNTING_GROUND_CANCELLED,
                                                                                        false)
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider().ifPresent(
                                                                        provider -> provider.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("101074")
                                        .name("Last Stand")
                                        .type("Master")
                                        .poolCost(6)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(6))));

        add(cards, lazareneInquisitor("101076"));

        add(cards, CardBuilder.create("101078")
                                        .name("Leadership Vacuum")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101084")
                                        .name("Left for Dead")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, legacyOfCaine("101086"));

        add(cards, legendaryVampire("101091"));

        add(cards, CardBuilder.create("101095")
                                        .name("Lesser Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, letterFromVienna("101097"));
    }

    /**
     * Registers part 2 of MasterCardsItoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101100")
                                        .name("Libertas")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.libertasAlliesCannotBlockAnarch())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyVampireOfSect(Sect.ANARCH)))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isReady(), vampireOfSect(Sect.ANARCH)),
                                                                        Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, CardBuilder.create("101102")
                                        .name("Library Hunting Ground")
                                        .type("Master")
                                        .clan("Tzimisce")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Tzimisce", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101103")
                                        .name("Life Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101104")
                                        .name("Life in the City")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.lifeInTheCityMaster()));

        add(cards, CardBuilder.create("101108")
                                        .name("Lilith's Blessing")
                                        .type("Master")
                                        .poolCost(1)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101110")
                                        .name("The Line")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .alternateCostSource(StandardGameActions.theLineAlternateCostSource())
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.theLinePayBlood())
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.THE_LINE_STEAL,
                                                        "Steal The Line",
                                                        isVampire(),
                                                        null)));

        add(cards, liquidation("101112"));

        add(cards, londonEveningStar("101120"));

        add(cards, CardBuilder.create("101121")
                                        .name("Loner")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

        add(cards, theLouvreParis("101127"));

        add(cards, CardBuilder.create("101133")
                                        .name("Lupine Assault")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101136")
                                        .name("Maabara")
                                        .type("Master")
                                        .location()
                                        .clan("Harbinger of Skulls")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Harbinger of Skulls"))));

        add(cards, CardBuilder.create("101139")
                                        .name("Madness Network")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, CardBuilder.create("101140")
                                        .name("Madness of the Bard")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Malkavian")))));

        add(cards, CardBuilder.create("101145")
                                        .name("Major Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101149")
                                        .name("Maleficia")
                                        .type("Master")
                                        .trifle()
                                        .disciplineMasterEffects("mal")
                                        .gameAction(StandardGameActions.disciplineMaster("mal")));

        add(cards, malkavianDementia("101150"));

        add(cards, CardBuilder.create("101151")
                                        .name("Malkavian Derangement: Alternate Personality")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, malkavianDerangementParanoia("101152"));

        add(cards, CardBuilder.create("101153")
                                        .name("Malkavian Game")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian antitribu"))));

        add(cards, CardBuilder.create("101155")
                                        .name("Malkavian Prank")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, theMalkavianSevenMiseries("101157"));

        add(cards, CardBuilder.create("101158")
                                        .name("Malkavian Time Auction")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, CardBuilder.create("101163")
                                        .name("Mapatano Utando")
                                        .type("Master")
                                        .clan("Akunanse")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Akunanse"))));

        add(cards, CardBuilder.create("101171")
                                        .name("Market Square")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Banu Haqim")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101171:intercept")
                                                        .name("Market Square: +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Market Square"))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(
                                                                                        Attributes.HUNTING_GROUND_CANCELLED,
                                                                                        false)
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, theMarrakeshCodex("101172"));

        add(cards, CardBuilder.create("101183")
                                        .name("Masquerade Endangered")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101187")
                                        .name("The Mausoleum, Venice")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Giovanni")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Giovanni")))))
                                        .providedGameAction(StandardGameActions.mausoleumVeniceVotes()));

        add(cards, mbareMarketHarare("101189"));

        add(cards, CardBuilder.create("102252")
                                        .name("Meditative Grove")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .clan("Salubri")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Salubri", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasClan("Salubri")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102252:cancel_frenzy")
                                                        .name("Meditative Grove: Lock to Cancel Frenzy Card")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(
                                                                                        Attributes.HUNTING_GROUND_CANCELLED,
                                                                                        false)
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                                                        && hasPriority().test(game, subject)
                                                                        && StandardGameActions
                                                                                        .isFrenzyPlayedOnControlledSalubri(game,
                                                                                                        subject.id()))
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                av.cancelParent();
                                                        })));

        add(cards, CardBuilder.create("101198")
                                        .name("Memories of Mortality")
                                        .type("Master")
                                        .poolCost(1)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, metroUnderground("101207"));

        add(cards, CardBuilder.create("101210")
                                        .name("Millicent Smith, Puritan Vampire Hunter")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101217")
                                        .name("Minion Tap")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        (game, subject) -> subject instanceof PlayerView player
                                                                                        && player.pool() >= StandardGameActions
                                                                                                        .countControlledCardsInPlay(
                                                                                                                        game,
                                                                                                                        player.id(),
                                                                                                                        StandardGameActions.CARD_VILLEIN),
                                                                        controlsMinionMatching(allOf(
                                                                                        isVampire(),
                                                                                        anyOf(isReady(), isInTorpor()),
                                                                                        canPayBlood(1)))))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(anyOf(isReady(), isInTorpor()), canPayBlood(1)),
                                                                        Region.READY, Region.TORPOR))
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(1)
                                                                        .max(actionView -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> actionView.game().views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .map(target -> target.optionalInteger(
                                                                                                        Attributes.BLOOD, 0))
                                                                                        .orElse(0))
                                                                        .unit("blood")
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                int villeinSurcharge = StandardGameActions
                                                                                .countControlledCardsInPlay(
                                                                                                game, player.id(),
                                                                                                StandardGameActions.CARD_VILLEIN);
                                                                if (villeinSurcharge > 0) {
                                                                        StandardGameActions.payPool(game, player,
                                                                                        villeinSurcharge);
                                                                }
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                int requested = actionView.optionalInteger(Attributes.AMOUNT,
                                                                                0);
                                                                int moved = Math.min(Math.max(0, requested),
                                                                                target.optionalInteger(Attributes.BLOOD, 0));
                                                                if (moved > 0) {
                                                                        StandardGameActions.payBlood(target, moved);
                                                                        player.set(Attributes.POOL, player.pool() + moved);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("101219")
                                        .name("Minor Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));
    }

    /**
     * Registers part 3 of MasterCardsItoO (29 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101225")
                                        .name("Misdirection")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        existsViewMatching(allOf(isMinion(),
                                                                                        isReadyAndUnlocked()))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        isReadyAndUnlocked(), Region.READY))
                                                        .evaluate((game, actionView) -> {
                                                                game.getView(actionView.mandatoryId(Attributes.TARGET_MINION))
                                                                                .set(Attributes.LOCKED, true);
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, mistrust("101228"));

        add(cards, CardBuilder.create("102240")
                                        .name("The Mithraeum, London")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102241")
                                        .name("Mithraic Cultist")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101229")
                                        .name("Mob Connections")
                                        .type("Master")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101229:press")
                                                        .name("Mob Connections: Lock for 1 Press to Continue")
                                                        .combat(net.vekn.vtes.effects.combat.CombatEffectDefinition
                                                                        .builder("101229:press_eff")
                                                                        .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(net.vekn.vtes.effects.combat.PressGrant
                                                                                        .builder("press")
                                                                                        .direction(net.vekn.vtes.enums.PressDirection.CONTINUE)
                                                                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                        && game.view().currentCombat()
                                                                                        .filter(c -> c.step() == CombatStep.PRESS)
                                                                                        .filter(c -> c.isCombatant(
                                                                                                        subject.id()))
                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(mc -> mc.set(Attributes.LOCKED, true))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101229:burn")
                                                        .name("Burn Mob Connections")
                                                        .action(ActionDefinition.builder("101229:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("102242")
                                        .name("Mobile HQ, Operation Antigen")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, momentumsEdge("101237"));

        add(cards, monasteryOfShadows("101238"));

        add(cards, CardBuilder.create("101242")
                                        .name("Monster")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(true, false)));

        add(cards, CardBuilder.create("101243")
                                        .name("Morgue Hunting Ground")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Giovanni", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101253")
                                        .name("Mundane")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101267")
                                        .name("Necromancy")
                                        .type("Master")
                                        .disciplineMasterEffects("nec")
                                        .gameAction(StandardGameActions.disciplineMaster("nec")));

        add(cards, CardBuilder.create("101277")
                                        .name("New Carthage")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah")
                                        .actionModifier(LibraryActionModifiers.newCarthageBleedBonus())
                                        .referendumModifier(LibraryActionModifiers.newCarthageVoteModifier())
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Brujah"))));

        add(cards, newInTown("101278"));

        add(cards, nocturnTheater("101294"));

        add(cards, CardBuilder.create("101295")
                                        .name("Nod")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101298")
                                        .name("Nosferatu Hosting")
                                        .type("Master")
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

        add(cards, nosferatuKingdom("101300"));

        add(cards, CardBuilder.create("101303")
                                        .name("Not to Be")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, oathOfLoyalty("101308"));

        add(cards, CardBuilder.create("101310")
                                        .name("Obfuscate")
                                        .type("Master")
                                        .disciplineMasterEffects("obf")
                                        .gameAction(StandardGameActions.disciplineMaster("obf")));

        add(cards, CardBuilder.create("102277")
                                        .name("Oblivion")
                                        .type("Master")
                                        .disciplineMasterEffects("obl")
                                        .gameAction(StandardGameActions.disciplineMaster("obl")));

        add(cards, CardBuilder.create("101311")
                                        .name("Obsession")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101312")
                                        .name("Obtenebration")
                                        .type("Master")
                                        .disciplineMasterEffects("obt")
                                        .gameAction(StandardGameActions.disciplineMaster("obt")));

        add(cards, CardBuilder.create("101326")
                                        .name("Opium Den")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Ministry")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101326:use")
                                                        .name("Opium Den: +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from Opium Den"))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(allOf(isActingMinion(), canGainStealth()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(
                                                                                        Attributes.HUNTING_GROUND_CANCELLED,
                                                                                        false)
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider().ifPresent(
                                                                        provider -> provider.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("101331")
                                        .name("Orun")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, outOfControl("101335"));

        add(cards, outOfTheFryingPan("101336"));

        add(cards, CardBuilder.create("101341")
                                        .name("Oxford University, England")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Brujah")))))
                                        .providedGameAction(StandardGameActions.oxfordUniversityVotes()));
    }

private static final List<String> ALL_VAMPIRE_DISCIPLINES = List.of(
            Disciplines.ABOMBWE, Disciplines.ANIMALISM, Disciplines.AUSPEX,
            Disciplines.BLOOD_SORCERY, Disciplines.CELERITY, Disciplines.CHIMERSTRY,
            Disciplines.DAIMOINON, Disciplines.DEMENTATION, Disciplines.DOMINATE,
            Disciplines.FORTITUDE, Disciplines.MELPOMINEE, Disciplines.MYTHERCERIA,
            Disciplines.NECROMANCY, Disciplines.OBEAH, Disciplines.OBFUSCATE,
            Disciplines.OBLIVION, Disciplines.OBTENEBRATION, Disciplines.POTENCE,
            Disciplines.PRESENCE, Disciplines.PROTEAN, Disciplines.QUIETUS,
            Disciplines.SANGUINUS, Disciplines.SERPENTIS, Disciplines.SPIRITUS,
            Disciplines.TEMPORIS, Disciplines.THANATOSIS, Disciplines.VALEREN,
            Disciplines.VICISSITUDE, Disciplines.VISCERATIKA);

private static final String CLAN_HARBINGER = "Harbinger of Skulls";

private static final String CLAN_MINISTRY = "Ministry";

private static GameActionDefinitionBuilder attachToControlledMinionAction(
            int poolCost, BiPredicate<Game, View> targetPred) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayPool(poolCost));
        }
        return b.usable(controlsMinionMatching(targetPred))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && v.isInPlay() && !v.isContested()
                                        && targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
    }

private static List<UUID> controlledLocations(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<View> heavyWeaponsInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(card -> {
                            WeaponDefinition wd = card.weaponDefinition().orElse(null);
                            if (wd == null) {
                                return false;
                            }
                            if (CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) > 2) {
                                return true;
                            }
                            StrikeDefinition sd = wd.strike();
                            return sd.damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                                    || sd.fixedDamage().orElse(0) > 3;
                        }).orElse(false))
                .toList();
    }

/**
     * Builds {@code Illegal Search and Seizure} ({@code 100951}): burn a weapon costing &gt; 2
     * pool or inflicting aggravated or &gt; 3 damage; bearer takes 1 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder illegalSearchAndSeizure(String id) {
        return MasterCardHelpers.masterCard(id, "Illegal Search and Seizure", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !heavyWeaponsInPlay(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> heavyWeaponsInPlay(av.game()).stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                .ifPresent(w -> {
                                    Optional<View> bearer = w.attachedToId().flatMap(bid -> MasterCardHelpers.findView_Wave21(game, bid));
                                    StandardGameActions.burnPermanentToAshHeap(game, w);
                                    bearer.ifPresent(b -> MasterCardHelpers.applyUnpreventableDamage(game, b, 1));
                                })));
    }

/**
     * Builds {@code In Memory of the Two Lands} ({@code 100967}): unique master; enters play with
     * 1 counter per Ministry and mummy you control; during an action burn 1 counter to give a
     * mummy you control +1 bleed or +1 strength; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inMemoryOfTheTwoLands(String id) {
        return CardBuilder.create(id)
                .name("In Memory of the Two Lands")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(MasterCardHelpers.actionScopedStrengthEffect(id, "In Memory of the Two Lands"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int count = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && v.isInPlay() && !v.isContested()
                                            && (vampireOfClan(CLAN_MINISTRY).test(game, v) || isMummy(v)))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (count <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, count);
                                }
                            });
                        }))
                .providedGameAction(MasterCardHelpers.counterBuffAction(
                        id + ":buff",
                        "In Memory of the Two Lands: Burn Counter for Mummy +1 Bleed or +1 Strength",
                        (game, v) -> isReady().test(game, v) && isMummy(v)));
    }

/**
     * Builds {@code Inbase Discotek, Frankfurt} ({@code 100968}): 2 pool, Unique location; lock
     * to give a vampire who hunted +1 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inbaseDiscotekFrankfurt(String id) {
        return MasterCardHelpers.masterCard(id, "Inbase Discotek, Frankfurt", null, 2, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hunt_blood")
                        .name("Inbase Discotek, Frankfurt: Lock for +1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && !MasterCardHelpers.readyVampires(game).isEmpty())
                        .argument(MasterCardHelpers.readyVampireTargetArg())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                    .ifPresent(v -> MasterCardHelpers.addBloodUpToCapacity(v, 1));
                        }));
    }

/**
     * Builds {@code Infamous Insurgent} ({@code 100975}): Unique; attach to a Red List Anarch
     * vampire (+2 votes, infernal; unlock a ready Anarch during minion phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infamousInsurgent(String id) {
        return MasterCardHelpers.masterCard(id, "Infamous Insurgent", null, 0, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 2, "Infamous Insurgent (+2 votes)"))
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && vampireOfSect(Sect.ANARCH).test(game, v)
                                && isRedList().test(game, v),
                        card -> card.attachedToId().flatMap(hid -> MasterCardHelpers.findView_Wave21(card.game(), hid))
                                .ifPresent(h -> h.set(Card.INFERNAL, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Infamous Insurgent: Unlock a Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (g, s) -> g.view().phase() == Phase.MINION))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                    .ifPresent(v -> v.set(Attributes.LOCKED, false));
                        }));
    }

/**
     * Builds {@code Infamous Warlock} ({@code 100976}): put on a Tremere antitribu with a title;
     * cannot cast votes or ballots (enforced in {@link net.vekn.vtes.views.ReferendumView}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infamousWarlock(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(), hasClan("Tremere antitribu"), isTitled(), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Infamous Warlock")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, false));
    }

/**
     * Builds {@code Infernal Pact} ({@code 100979}): Tremere antitribu unique master, 1 pool; put
     * on a Tremere antitribu you control and choose a Discipline; that vampire can play cards
     * requiring that Discipline as though they have it at superior.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infernalPact(String id) {
        return CardBuilder.create(id)
                .name("Infernal Pact")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean appliesTo(String attribute, View provider, View host) {
                        return provider != null
                                && attribute != null
                                && attribute.equals(provider.optionalString(Attributes.OPTION).orElse(null))
                                && test(provider, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        String desc = "Superior discipline from Infernal Pact";
                        return current != null
                                ? current.alter(DisciplineLevel.SUPERIOR.name(), desc)
                                : Value.of(DisciplineLevel.SUPERIOR.name(), desc);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), controlsReadyClan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && v.isInPlay() && !v.isContested()
                                                && vampireOfClan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(optionItems(ALL_VAMPIRE_DISCIPLINES))
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View host = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Information Network} ({@code 100985}): Nosferatu antitribu, unique, cost 1
     * pool; lock to give a Nosferatu antitribu you control +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder informationNetwork(String id) {
        return CardBuilder.create(id)
                .name("Information Network")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Nosferatu antitribu")
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Nosferatu antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Information Network: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Information Network"))
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Instability} ({@code 100993}): master, once per turn; only usable if your prey
     * controls the Edge or the Edge is uncontrolled; your prey may take the Edge if uncontrolled;
     * you gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder instability(String id) {
        return CardBuilder.create(id)
                .name("Instability")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            if (wasPlayedThisTurn(game, id)) {
                                return false;
                            }
                            Optional<UUID> holder = game.view().edgeHolderId();
                            Optional<PlayerView> prey = MasterCardHelpers.preyOf(game, ctrl.id());
                            return prey.isPresent()
                                    && (holder.isEmpty() || holder.get().equals(prey.get().id()));
                        })
                        .evaluate((game, av) -> {
                            markPlayedThisTurn(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (game.view().edgeHolderId().isEmpty()) {
                                MasterCardHelpers.preyOf(game, ctrl.id()).ifPresent(prey -> game.view().setEdgeHolder(prey.id()));
                            }
                            MasterCardHelpers.gainPool(ctrl, 2);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Insurance Scam} ({@code 100997}): master; put in play; during your turn, lock
     * this card and burn X locations you control to gain X pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder insuranceScam(String id) {
        return CardBuilder.create(id)
                .name("Insurance Scam")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_locations")
                        .name("Insurance Scam: Lock & Burn Locations for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && !controlledLocations(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 20)
                                .candidates(av -> controlledLocations(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> targets = MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""));
                            int burned = 0;
                            for (UUID tid : targets) {
                                View loc = MasterCardHelpers.findView(game, tid).orElse(null);
                                if (loc != null && loc.isInPlay()
                                        && ctrl.id().equals(loc.controllerId())
                                        && loc.optionalCard().map(Card::isLocation).orElse(false)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                                    burned++;
                                }
                            }
                            if (burned > 0) {
                                card.set(Attributes.LOCKED, true);
                                MasterCardHelpers.gainPool(ctrl, burned);
                            }
                        })));
    }

/**
     * Builds {@code Into the Fire} ({@code 101000}): Trifle; choose ready non-Sabbat vampire you
     * control -> becomes Sabbat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder intoTheFire(String id) {
        return sectChangeTrifleMaster(id, "Into the Fire", hasNotSect(Sect.SABBAT), Sect.SABBAT);
    }

private static boolean isMummy(View v) {
        return v.optionalCard()
                .map(c -> "Mummy".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

/**
     * Builds {@code Ishtarri Warlord} ({@code 101012}): Ishtarri, cost 1 pool; attach to an
     * Ishtarri you control (max 1): optional maneuver or press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ishtarriWarlord(String id) {
        return CardBuilder.create(id)
                .name("Ishtarri Warlord")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Ishtarri")
                .poolCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 1, "Ishtarri", allOf(isReady(), vampireOfClan("Ishtarri")), 1));
    }

/**
     * Builds {@code Island of Yiaros} ({@code 101013}): 2 pool, Unique location, Ventrue; lock
     * to give a striking vampire you control +X strength where X = votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder islandOfYiaros(String id) {
        return MasterCardHelpers.masterCard(id, "Island of Yiaros", "Ventrue", 2, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(2, controlsReadyClan("Ventrue")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote_strength")
                        .name("Island of Yiaros: Lock for +X Strength (X = Votes)")
                        .combat(CombatEffectDefinition.builder(id + ":str_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    eff.subjectId().ifPresent(sid -> {
                                        View vamp = game.getView(sid);
                                        int votes = vamp.integerValue(Attributes.VOTES, 0).value();
                                        if (votes > 0) {
                                            eff.set(Attributes.COUNTERS, votes);
                                        }
                                    });
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.controllerId())));
    }

/**
     * Builds {@code Kaymakli Nightmares} ({@code 101036}): master, once per game; all Methuselahs
     * return uncontrolled crypt cards to their crypts (blood on them moves to pool, cards on them
     * are burned), shuffle their crypts, and move the same number of cards back to uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kaymakliNightmares(String id) {
        return CardBuilder.create(id)
                .name("Kaymakli Nightmares")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !MasterCardHelpers.wasPlayedOncePerGame(game, id))
                        .evaluate((game, av) -> {
                            MasterCardHelpers.markPlayedOncePerGame(game, id);
                            for (PlayerView player : game.view().players()) {
                                if (player.isOusted()) {
                                    continue;
                                }
                                List<CardView> uncontrolled = game.views()
                                        .filter(CardView.class::isInstance)
                                        .map(CardView.class::cast)
                                        .filter(c -> player.id().equals(c.controllerId())
                                                && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                        .toList();
                                int count = uncontrolled.size();
                                if (count == 0) {
                                    continue;
                                }
                                int refunded = 0;
                                for (CardView unc : uncontrolled) {
                                    refunded += unc.optionalInteger(Attributes.BLOOD, 0);
                                    unc.set(Attributes.BLOOD, 0);
                                    for (View att : List.copyOf(unc.attachedViews())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, att);
                                    }
                                    unc.moveTo(Region.CRYPT);
                                }
                                if (refunded > 0) {
                                    MasterCardHelpers.gainPool(player, refunded);
                                }
                                player.reconcile();
                                player.shuffle(player.crypt());
                                List<CardView> crypt = player.crypt();
                                int toMove = Math.min(count, crypt.size());
                                for (int i = 0; i < toMove; i++) {
                                    crypt.get(i).moveTo(Region.UNCONTROLLED);
                                }
                                player.reconcile();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Khobar Towers, Al-Khubar} ({@code 101048}): Ministry, unique location, cost 2
     * pool; during your unlock phase, lock to remove a ready minion you control from the game and
     * gain X pool (capacity or cost).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder khobarTowersAlKhubar(String id) {
        return CardBuilder.create(id)
                .name("Khobar Towers, Al-Khubar")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Ministry")
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Ministry")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_for_pool")
                        .name("Khobar Towers: Remove Ready Minion for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v) && isMinion().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(minion -> {
                                    loc.set(Attributes.LOCKED, true);
                                    int poolGain = isVampire().test(game, minion)
                                            ? minion.integerValue(Attributes.CAPACITY, 0).value()
                                            : minion.optionalCard()
                                                    .map(c -> Math.max(
                                                            parseIntOrZero(c.get(Card.POOL_COST)),
                                                            parseIntOrZero(c.get(Card.BLOOD_COST))))
                                                    .orElse(0);
                                    minion.moveTo(Region.REMOVED);
                                    if (poolGain > 0) {
                                        MasterCardHelpers.gainPool(game.view().player(av.controllerId()), poolGain);
                                    }
                                    game.reconcile();
                                }))));
    }

/**
     * Builds {@code Kingston Penitentiary, Ontario} ({@code 101060}): unique location, cost 4 pool,
     * Hunting ground; during your unlock phase move 1 blood to a ready vampire you control; any other
     * Methuselah may give you 1 pool during their unlock phase to lock this card and move 1 blood to
     * a ready vampire they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kingstonPenitentiary(String id) {
        return CardBuilder.create(id)
                .name("Kingston Penitentiary, Ontario")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(4)
                .gameAction(MasterLocationActions.huntingGroundPlay(4, null))
                .providedGameAction(MasterLocationActions.huntingGroundGainBlood())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rent")
                        .name("Kingston Penitentiary: Pay 1 Pool to Controller for 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, v)
                                        && v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID activeId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(g, v))
                                            .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView payer = game.view().player(av.controllerId());
                            PlayerView owner = game.view().player(provider.controllerId());
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            StandardGameActions.payPool(game, payer, 1);
                            owner.set(Attributes.POOL, owner.pool() + 1);
                            provider.set(Attributes.LOCKED, true);
                            target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                        })));
    }

/**
     * Builds {@code Lazarene Inquisitor} ({@code 101076}): Harbinger of Skulls unique master (burn
     * option); put on a ready Harbinger of Skulls you control; attached vampire can burn up to 2
     * blood from a ready vampire as a +1 stealth directed action; any Sabbat vampire can burn this
     * card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lazareneInquisitor(String id) {
        BiPredicate<Game, View> validHost = allOf(isReady(), vampireOfClan(CLAN_HARBINGER));
        return CardBuilder.create(id)
                .name("Lazarene Inquisitor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_HARBINGER)
                .burnOption()
                .gameAction(attachToControlledMinionAction(0, validHost))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inquire")
                        .name("Lazarene Inquisitor: Burn up to 2 Blood from Ready Vampire")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                        .ifPresent(target -> {
                                            int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                            int burn = Math.min(cur, Math.min(2, Math.max(1, action.optionalInteger(Attributes.AMOUNT, 2))));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(target, burn);
                                            }
                                        })))
                        .assignable(vampireOfClan(CLAN_HARBINGER))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null), subject.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> 2)
                                .unit("blood")
                                .build()))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Lazarene Inquisitor", vampireOfSect(Sect.SABBAT), 0, null));
    }

/**
     * Builds {@code Legacy of Caine} ({@code 101086}): attach to another Methuselah's vampire
     * with capacity &gt; 6 (cannot hunt normally; may hunt by stealing 1 blood as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legacyOfCaine(String id) {
        return MasterCardHelpers.masterCard(id, "Legacy of Caine", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersCapAbove6Vampires(game, MasterCardHelpers.playerIdOf(s)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> otherPlayersCapAbove6Vampires(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CANNOT_HUNT, true);
                                    MasterCardHelpers.attachMasterToView(game, av, target, null);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("Legacy of Caine: Steal 1 Blood from Another Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid)).orElse(null);
                                    if (actor != null && target != null
                                            && target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(target, 1);
                                        MasterCardHelpers.addBloodUpToCapacity(actor, 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .argument(MasterCardHelpers.readyVampireTargetArg()));
    }

/**
     * Builds {@code Legendary Vampire} ({@code 101091}): 2 pool, Unique; attach to vampire with
     * capacity 7 or more (+2 bleed, +2 votes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legendaryVampire(String id) {
        return MasterCardHelpers.masterCard(id, "Legendary Vampire", null, 2, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 2, "Legendary Vampire (+2 bleed)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 2, "Legendary Vampire (+2 votes)"))
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(2, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && hasMinCapacity(7).test(game, v), null));
    }

/**
     * Builds {@code Letter from Vienna} ({@code 101097}): lock all ready Tremere.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder letterFromVienna(String id) {
        return CardBuilder.create(id)
                .name("Letter from Vienna")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            game.views()
                                    .filter(v -> isReady().test(game, v) && vampireOfClan("Tremere").test(game, v))
                                    .forEach(v -> v.set(Attributes.LOCKED, true));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Liquidation} ({@code 101112}): do not replace until your discard phase; burn 7
     * cards from the top of your library to gain 3 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder liquidation(String id) {
        return CardBuilder.create(id)
                .name("Liquidation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && p.library().size() >= 7)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<CardView> lib = ctrl.library();
                            int toBurn = Math.min(7, lib.size());
                            for (int i = 0; i < toBurn; i++) {
                                lib.get(i).moveTo(Region.ASH_HEAP);
                            }
                            MasterCardHelpers.gainPool(ctrl, 3);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code London Evening Star, Tabloid Newspaper} ({@code 101120}): unique location, cost
     * 3 pool; lock to give any minion +1 intercept for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder londonEveningStar(String id) {
        return CardBuilder.create(id)
                .name("London Evening Star, Tabloid Newspaper")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("London Evening Star: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from London Evening Star"))
                        .assignable(isMinion())
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Malkavian Dementia} ({@code 101150}): take control of another Methuselah's
     * ready Malkavian until your next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder malkavianDementia(String id) {
        return MasterCardHelpers.masterCard(id, "Malkavian Dementia", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersReadyClan(game, MasterCardHelpers.playerIdOf(s), "Malkavian").isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersReadyClan(av.game(), av.controllerId(), "Malkavian")
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CONTROLLER, av.controllerId());
                                    game.reconcile();
                                })));
    }

/**
     * Builds {@code Malkavian Derangement: Paranoia} ({@code 101152}): attach to a Malkavian
     * antitribu (cannot perform actions; vampires may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder malkavianDerangementParanoia(String id) {
        return MasterCardHelpers.masterCard(id, "Malkavian Derangement: Paranoia", null, 0, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && hasClan("Malkavian antitribu").test(game, v),
                        card -> card.attachedToId().flatMap(hid -> MasterCardHelpers.findView_Wave21(card.game(), hid))
                                .ifPresent(h -> h.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*"))))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "Malkavian Derangement: Paranoia", 0, true));
    }

private static void markPlayedThisTurn(Game game, String cardId) {
        game.view().markUsedThisTurn("m:" + cardId);
    }

/**
     * Builds {@code Mbare Market, Harare} ({@code 101189}): unique location, cost 3 pool; lock to
     * add 1 blood from the bank to a Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mbareMarketHarare(String id) {
        return MasterCardHelpers.uncontrolledBloodLocation(
                id, "Mbare Market, Harare", null, 3, null, Sect.LAIBON, false);
    }

/**
     * Builds {@code Metro Underground} ({@code 101207}): unique location; during your discard
     * phase, lock and burn 1 pool to unlock a vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder metroUnderground(String id) {
        return CardBuilder.create(id)
                .name("Metro Underground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Metro Underground: Burn 1 Pool to Unlock Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payPool(game, game.view().player(av.controllerId()), 1);
                                    vamp.set(Attributes.LOCKED, false);
                                }))));
    }

/**
     * Builds {@code Mistrust} ({@code 101228}): 1 pool; burn a scarce vampire in torpor or move
     * a ready scarce vampire to owner's uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mistrust(String id) {
        return MasterCardHelpers.masterCard(id, "Mistrust", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), (game, s) -> !scarceVampiresInPlay(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> scarceVampiresInPlay(av.game()).stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(v -> {
                                    if (isInTorpor().test(game, v)) {
                                        game.queue().push(Events.changeMinionRegion(
                                                v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    } else if (v instanceof CardView cv) {
                                        cv.moveTo(Region.UNCONTROLLED);
                                        game.reconcile();
                                    }
                                })));
    }

/**
     * Builds {@code Momentum's Edge} ({@code 101237}): unique, requires 1+ victory points; during
     * your unlock phase, lock to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder momentumsEdge(String id) {
        return CardBuilder.create(id)
                .name("Momentum's Edge")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(StandardGameActions.locationPlay(
                        0, (game, s) -> s instanceof PlayerView p && p.victoryPoints() >= 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Momentum's Edge: Gain 1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(MasterCardHelpers.unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            MasterCardHelpers.gainPool(game.view().player(av.controllerId()), 1);
                        })));
    }

/**
     * Builds {@code Monastery of Shadows} ({@code 101238}): unique location, cost 3 pool; +1 hand
     * size; lock to give a vampire with capacity 8 or more +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder monasteryOfShadows(String id) {
        return CardBuilder.create(id)
                .name("Monastery of Shadows")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Monastery of Shadows: +1 Stealth (Cap 8+)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Monastery of Shadows"))
                        .assignable(allOf(isVampire(), hasMinCapacity(8)))
                        .usable(allOf(isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code New in Town} ({@code 101278}): Unique; attach to a vampire with capacity
     * below 8 (-1 stealth; attached vampire may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder newInTown(String id) {
        return MasterCardHelpers.masterCard(id, "New in Town", null, 0, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.STEALTH, -1, "New in Town (-1 stealth)"))
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) < 8, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn New in Town")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

/**
     * Builds {@code Nocturn Theater} ({@code 101294}): unique location, cost 2 pool; during your
     * unlock phase, lock this card and a ready vampire you control to lock a minion controlled by
     * your prey; any titled vampire can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nocturnTheater(String id) {
        return CardBuilder.create(id)
                .name("Nocturn Theater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_prey_minion")
                        .name("Nocturn Theater: Lock Prey Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> {
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                    || !(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            UUID preyId = ctrl.prey().id();
                            boolean hasOwnUnlockedVamp = game.views().anyMatch(v -> ctrl.id().equals(v.controllerId())
                                    && isReadyAndUnlocked().test(game, v) && isVampire().test(game, v));
                            boolean hasPreyUnlockedMinion = game.views().anyMatch(v -> preyId.equals(v.controllerId())
                                    && isReadyAndUnlocked().test(game, v) && isMinion().test(game, v));
                            return hasOwnUnlockedVamp && hasPreyUnlockedMinion;
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID preyId = av.game().view().player(av.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> preyId.equals(v.controllerId())
                                                    && isReadyAndUnlocked().test(av.game(), v)
                                                    && isMinion().test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_MINION_2)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(own -> own.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(preyMinion -> preyMinion.set(Attributes.LOCKED, true));
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Nocturn Theater", allOf(isVampire(), isTitled()), 0));
    }

/**
     * Builds {@code Nosferatu Kingdom} ({@code 101300}): Nosferatu antitribu, unique location,
     * cost 2 pool; during your influence phase, lock to add 1 blood to a Nosferatu antitribu in
     * your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nosferatuKingdom(String id) {
        return MasterCardHelpers.uncontrolledBloodLocation(
                id, "Nosferatu Kingdom", "Nosferatu antitribu", 2, "Nosferatu antitribu", null, true);
    }

/**
     * Builds {@code Oath of Loyalty} ({@code 101308}): attach to a Banu Haqim controlled by
     * another Methuselah (cannot bleed you; another Banu Haqim may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder oathOfLoyalty(String id) {
        return MasterCardHelpers.masterCard(id, "Oath of Loyalty", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !otherPlayersReadyClan(game, MasterCardHelpers.playerIdOf(s), "Banu Haqim").isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersReadyClan(av.game(), av.controllerId(), "Banu Haqim")
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(target -> MasterCardHelpers.attachMasterToView(game, av, target,
                                        card -> card.set(Attributes.TARGET_PLAYER, av.controllerId())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Oath of Loyalty")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

private static List<ArgumentPromptSpec.OptionItem> optionItems(String... values) {
        return optionItems(List.of(values));
    }

private static List<ArgumentPromptSpec.OptionItem> optionItems(List<String> values) {
        return values.stream()
                .map(v -> new ArgumentPromptSpec.OptionItem(v, v))
                .toList();
    }

private static List<View> otherPlayersCapAbove6Vampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) > 6)
                .toList();
    }

private static List<View> otherPlayersReadyClan(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && hasClan(clan).test(game, v))
                .toList();
    }

/**
     * Builds {@code Out of Control} ({@code 101335}): cost 2 pool, max 1/game; burn a Brujah
     * antitribu with capacity 5 or less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder outOfControl(String id) {
        String playedFlag = "played_once_" + id;
        BiPredicate<Game, View> smallBrujahAnti = (game, v) -> vampireOfClan("Brujah antitribu").test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() <= 5;
        return CardBuilder.create(id)
                .name("Out of Control")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2),
                                (game, s) -> !game.view().optionalBoolean(playedFlag, false)
                                        && game.views().anyMatch(v -> smallBrujahAnti.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> smallBrujahAnti.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            game.view().set(playedFlag, true);
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .ifPresent(vid -> game.queue().push(
                                            Events.changeMinionRegion(vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Out of the Frying Pan} ({@code 101336}): Trifle; choose ready Sabbat vampire you
     * control -> becomes Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder outOfTheFryingPan(String id) {
        return sectChangeTrifleMaster(id, "Out of the Frying Pan", hasSect(Sect.SABBAT), Sect.CAMARILLA);
    }

private static int parseIntOrZero(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

private static List<View> scarceVampiresInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v) && isScarce().test(game, v))
                .toList();
    }

/**
     * Builds a Trifle sect-change master ({@code Into the Fire} {@code 101000} -> Sabbat;
     * {@code Out of the Frying Pan} {@code 101336} -> Camarilla).
     *
     * @param id              KRCG card identifier
     * @param name            printed card name
     * @param targetFilter    additional filter on controlled ready vampire
     * @param destinationSect new sect assigned to the chosen vampire
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sectChangeTrifleMaster(
            String id,
            String name,
            BiPredicate<Game, View> targetFilter,
            Sect destinationSect) {
        BiPredicate<Game, View> fullFilter = allOf(isVampire(), isReady(), targetFilter);
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsMinionMatching(fullFilter))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID ctrlId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> fullFilter.test(g, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            target.set(Attributes.SECT, destinationSect.name());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code The Louvre, Paris} ({@code 101127}): Toreador, unique location; lock to lock a
     * Toreador (or any minion if controlling the Prince of Paris); minions can steal as a directed
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theLouvreParis(String id) {
        BiPredicate<Game, PlayerView> controlsPrinceOfParis = (game, player) -> game.views()
                .anyMatch(v -> player.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                        && "Paris".equalsIgnoreCase(v.optionalCard().map(c -> c.get(Card.CITY)).orElse("")));
        return CardBuilder.create(id)
                .name("The Louvre, Paris")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Toreador")
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("Toreador")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("The Louvre, Paris: Lock Toreador (or Minion with Prince of Paris)")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                    || !(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            boolean hasParis = controlsPrinceOfParis.test(game, ctrl);
                            return game.views().anyMatch(v -> isReadyAndUnlocked().test(game, v)
                                    && (hasParis ? isMinion().test(game, v) : vampireOfClan("Toreador").test(game, v)));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    boolean hasParis = controlsPrinceOfParis.test(av.game(), ctrl);
                                    return av.game().views()
                                            .filter(v -> isReadyAndUnlocked().test(av.game(), v)
                                                    && (hasParis
                                                            ? isMinion().test(av.game(), v)
                                                            : vampireOfClan("Toreador").test(av.game(), v)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(target -> {
                                    loc.set(Attributes.LOCKED, true);
                                    target.set(Attributes.LOCKED, true);
                                }))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Louvre, Paris", isMinion(), null));
    }

/**
     * Builds {@code The Malkavian Seven Miseries} ({@code 101157}): Malkavian master, 1 pool; any
     * minion attempting a political action gets -1 stealth; any non-Tremere minion can burn this
     * card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theMalkavianSevenMiseries(String id) {
        return CardBuilder.create(id)
                .name("The Malkavian Seven Miseries")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .poolCost(1)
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
                    public boolean test(View provider, View host) {
                        return host instanceof ActionView action
                                && action.actionKind() == ActionKind.POLITICAL;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 stealth from The Malkavian Seven Miseries");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn The Malkavian Seven Miseries",
                        allOf(isMinion(), not(hasClan(MasterCardHelpers.CLAN_TREMERE))),
                        0,
                        null));
    }

/**
     * Builds {@code The Marrakesh Codex} ({@code 101172}): unique master; lock to look at and
     * reorder the top 4 cards of your library; any vampire may steal this card for their
     * controller as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theMarrakeshCodex(String id) {
        return CardBuilder.create(id)
                .name("The Marrakesh Codex")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reorder")
                        .name("The Marrakesh Codex: Look at & Reorder Top 4 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 4)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(4)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            card.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(4).toList();
                            List<CardView> ordered = MasterCardHelpers.reorderSubset(top, MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            MasterCardHelpers.applyTopLibraryOrder(ctrl, ordered);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Marrakesh Codex", isVampire(), null));
    }

private static boolean wasPlayedThisTurn(Game game, String cardId) {
        return game.view().isUsedThisTurn("m:" + cardId);
    }
}
