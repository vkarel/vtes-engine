package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.Map;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (69 cards, alphabetical A–B).
 */
public final class MasterCardsAtoB {

    private MasterCardsAtoB() {
    }

    /**
     * Registers part 1 of MasterCardsAtoB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, MasterShard1StubHelpersA.abombwe("100009"));
        add(cards, MasterShard1StubHelpersA.absolutionOfTheDiabolist("100012"));
        add(cards, MasterShard1StubHelpersA.academiaDeCampeoesSaoPaulo("102368"));
        add(cards, clanHuntingGround("100015", "Academic Hunting Ground", "Tremere"));
        add(cards, MasterShard1StubHelpersA.achillesHeel("100017"));
        add(cards, MasterShard1StubHelpersA.achingBeauty("100018"));
        add(cards, MasterShard1StubHelpersA.acquiredVentrueAssets("100019"));
        add(cards, MasterShard1StubHelpersA.theAdmonitions("100023"));
        add(cards, MasterShard1StubHelpersA.agentOfPower("100025"));
        add(cards, aggressiveTactics("100026"));
        add(cards, MasterShard1StubHelpersA.alsArmyApparatus("100035"));
        add(cards, MasterShard1StubHelpersA.alamut("100037"));
        add(cards, MasterShard1StubHelpersA.alvusia("100041"));
        add(cards, clanHuntingGround("100049", "Amusement Park Hunting Ground", "Brujah antitribu"));
        add(cards, MasterShard1StubHelpersA.anachronism("100050"));
        add(cards, MasterShard1StubHelpersA.theAnarchFreePress("100052"));
        add(cards, MasterShard1StubHelpersA.anarchRailroad("100054"));
        add(cards, anarchRevolt("100055"));
        add(cards, MasterShard1StubHelpersA.anarchTroublemaker("100058"));
        add(cards, ancestorSpirit("100061"));
        add(cards, MasterShard1StubHelpersA.angelOfBerlin("100067"));
        add(cards, MasterShard1StubHelpersA.animalism("100070"));
        add(cards, MasterShard1StubHelpersA.antediluvianAwakening("100073"));
        add(cards, MasterShard1StubHelpersA.arcaneLibrary("100081"));
        add(cards, MasterShard1StubHelpersA.arcanumChapterhouseAlexandria("100082"));
        add(cards, MasterShard1StubHelpersA.archonInvestigation("100085"));
        add(cards, theArtHoleNewYork("102369"));
        add(cards, MasterShard1StubHelpersA.artMuseum("100095"));
        add(cards, MasterShard1StubHelpersA.theArtOfLove("100096"));
        add(cards, theArtOfPain("100098"));
        add(cards, MasterShard1StubHelpersA.artisticallyInept("100101"));
        add(cards, ascendance("100104"));
        add(cards, MasterShard1StubHelpersA.ashurTablets("100106"));
        add(cards, clanHuntingGround("100108", "Asylum Hunting Ground", "Malkavian"));
        add(cards, MasterShard1StubHelpersA.auspex("100114"));
    }

    /**
     * Registers part 2 of MasterCardsAtoB (34 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, MasterShard1StubHelpersA.aye("100120"));
        add(cards, backways("100126"));
        add(cards, MasterShard1StubHelpersA.barUltimoTragoCampinaGrande("102371"));
        add(cards, MasterShard1StubHelpersA.theBarrens("100135"));
        add(cards, clanHuntingGround("100136", "Base Hunting Ground", "Osebo"));
        add(cards, MasterShard1StubHelpersA.bastilleOperaHouse("100140"));
        add(cards, MasterShard1StubHelpersA.battleFrenzy("100141"));
        add(cards, MasterShard1StubHelpersA.bayAndHowl("100143"));
        add(cards, bestialVisage("100154"));
        add(cards, MasterShard1StubHelpersA.betrayer("100156"));
        add(cards, clanHuntingGround("102287", "Biotech Company Hunting Ground", "Hecata"));
        add(cards, MasterShard1StubHelpersB.blackForestBase("100165"));
        add(cards, MasterShard1StubHelpersB.blackMarketCache("102351"));
        add(cards, MasterShard1StubHelpersB.theBlackThrone("100172"));
        add(cards, MasterShard1StubHelpersB.bleedingTheVine("100178"));
        add(cards, MasterShard1StubHelpersB.blessedResilience("100181"));
        add(cards, MasterShard1StubHelpersB.blessingOfTheBeast("100184"));
        add(cards, MasterShard1StubHelpersB.blessingsOfTheLoa("100186"));
        add(cards, MasterShard1StubHelpersB.blindSpot("100188"));
        add(cards, bloodBuff("100196"));
        add(cards, MasterShard1StubHelpersB.bloodDoll("100199"));
        add(cards, MasterShard1StubHelpersB.bloodPuppy("100207"));
        add(cards, MasterShard1StubHelpersB.bloodTurnip("100216"));
        add(cards, MasterShard1StubHelpersB.bloodingByTheCode("100221"));
        add(cards, MasterShard1StubHelpersB.bounty("100242"));
        add(cards, MasterShard1StubHelpersB.brainwash("100245"));
        add(cards, MasterShard1StubHelpersB.bravo("100247"));
        add(cards, MasterShard1StubHelpersB.theBritishMuseumLondon("102236"));
        add(cards, MasterShard1StubHelpersB.brothersGrimm("100258"));
        add(cards, MasterShard1StubHelpersB.brujahDebate("100260"));
        add(cards, MasterShard1StubHelpersB.brujahFrenzy("100261"));
        add(cards, MasterShard1StubHelpersB.burdenTheMind("100268"));
        add(cards, MasterShard1StubHelpersB.bureaucraticOverload("100269"));
        add(cards, MasterShard1StubHelpersB.burialSiteHuntingGround("102311"));
    }

    private static CardBuilder clanHuntingGround(String id, String name, String clan) {
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(clan)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(clan, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    private static CardBuilder aggressiveTactics(String id) {
        return CardBuilder.create(id)
                .name("Aggressive Tactics")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .attributeEffect(Attributes.HAND_SIZE, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah for Aggressive Tactics")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_PLAYER)
                                .filter(game::hasView)
                                .map(id2 -> game.view().player(id2))
                                .filter(target -> !target.isOusted())
                                .ifPresent(target -> StandardGameActions.putPlayedMasterInPlay(game, av, target))))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Aggressive Tactics", isVampire(), 0));
    }

    private static CardBuilder anarchRevolt(String id) {
        return CardBuilder.create(id)
                .name("Anarch Revolt")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Anarch Revolt: Burn 1 Pool")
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
                                && !provider.isAnyContested()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && !controlsMinionMatching(
                                        allOf(isReady(), isVampire(), hasSect(Sect.ANARCH)))
                                        .test(game, activePlayer))
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.markUsedThisTurn();
                                    StandardGameActions.payPool(game, actionView
                                            .controller()
                                            .as(PlayerView.class), 1);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Anarch Revolt: Burn")
                        .action(net.vekn.vtes.effects.definitions.ActionDefinition.builder()
                                .political()
                                .baseStealth(1)
                                .directed(false))
                        .political(ReferendumDefinition.builder(id + ":burn")
                                .resolvePassed((game, referendum) -> referendum
                                        .sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions
                                                .burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)));
    }

    private static CardBuilder ancestorSpirit(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(), hasSect(Sect.LAIBON), hasMinCapacity(5), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Ancestor Spirit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, net.vekn.vtes.views.ReferendumView referendum,
                                               View source, View minion) {
                        return referendum.callingMinionId().map(minion.id()::equals).orElse(false)
                                && source.optionalId(Attributes.ATTACHED_TO).map(minion.id()::equals).orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, false));
    }

    private static CardBuilder theArtHoleNewYork(String id) {
        BiPredicate<Game, View> actionSucceeded = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.SUCCESSFUL)
                .orElse(false);
        return CardBuilder.create(id)
                .name("The Art Hole, New York")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsMinionMatching(allOf(isReady(), vampireWithTitle(Title.PRIMOGEN)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_primogen")
                        .name("The Art Hole, New York: Unlock Primogen")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), isLocked(), isActingMinion(), actionSucceeded))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Art Hole, New York",
                        allOf(isVampire(), isTitled(), hasSect(Sect.CAMARILLA)), null));
    }

    private static CardBuilder theArtOfPain(String id) {
        return CardBuilder.create(id)
                .name("The Art of Pain")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Toreador antitribu")
                .poolCost(2)
                .attributeEffect(Attributes.STRENGTH, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2), controlsReadyClan(Clan.TOREADOR_ANTITRIBU)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Toreador antitribu for The Art of Pain")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && vampireOfClan(Clan.TOREADOR_ANTITRIBU).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(vamp -> StandardGameActions.putPlayedMasterInPlay(game, av, vamp))));
    }

    private static CardBuilder ascendance(String id) {
        return CardBuilder.create(id)
                .name("Ascendance")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .description("Gain 1 pool")
                        .evaluate((game, actionView) -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            player.set(Attributes.POOL, player.pool() + 1);
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                        }));
    }

    private static CardBuilder backways(String id) {
        return CardBuilder.create(id)
                .name("Backways")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Gangrel")
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(
                        2, controlsMinionMatching(allOf(isReady(), hasClan(Clan.GANGREL)))))
                .providedGameAction(StandardGameActions.locationStealthUse(
                        StandardGameActions.BACKWAYS_STEALTH,
                        "Backways",
                        hasClan(Clan.GANGREL),
                        true));
    }

    private static CardBuilder bestialVisage(String id) {
        return CardBuilder.create(id)
                .name("Bestial Visage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(existsViewMatching(allOf(
                                isVampire(),
                                hasClan(Clan.GANGREL_ANTITRIBU),
                                anyOf(isReady(), isInTorpor()))))
                        .argument(StandardGameActions.minionTargetArgument(
                                allOf(isVampire(), hasClan(Clan.GANGREL_ANTITRIBU),
                                        anyOf(isReady(), isInTorpor())),
                                Region.READY, Region.TORPOR))
                        .evaluate((game, actionView) -> StandardGameActions.putPlayedMasterInPlay(
                                game,
                                actionView,
                                game.getView(actionView.mandatoryId(Attributes.TARGET_MINION)))));
    }

    private static CardBuilder bloodBuff(String id) {
        BiPredicate<Game, View> validHost = allOf(isVampire(), hasClan(Clan.BLOOD_BROTHER), isReady());
        return CardBuilder.create(id)
                .name("Blood Buff")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .clan("Blood Brother")
                .disciplineEffect("san")
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, true));
    }
}
