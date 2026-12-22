package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.Map;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (73 cards, alphabetical C through D).
 * <p>
 * Card-specific stub implementations and remediations live in {@link MasterShard2StubHelpersC}
 * and {@link MasterShard2StubHelpersD}.
 */
public final class MasterCardsCtoD {

    private MasterCardsCtoD() {
    }

    /**
     * Registers part 1 of MasterCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, MasterShard2StubHelpersC.cadet("100275"));

        add(cards, MasterShard2StubHelpersC.cairoIntlAirport("100277"));

        add(cards, MasterShard2StubHelpersC.camarillaConclave("102269"));

        add(cards, CardBuilder.create("100288")
                .name("Campground Hunting Ground")
                .type("Master")
                .clan("Gangrel antitribu")
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel antitribu", 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100292")
                .name("Capitalist")
                .type("Master")
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, CardBuilder.create("102298")
                .name("Cappadocian Crypt")
                .type("Master")
                .unique()
                .location()
                .clan("Hecata")
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))))));

        add(cards, CardBuilder.create("100297")
                .name("Carfax Abbey")
                .type("Master")
                .sect(Sect.ANARCH)
                .unique()
                .location()
                .huntingGround()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(
                        2,
                        controlsMinionMatching(
                                allOf(isReady(), isVampire(), hasSect(Sect.ANARCH)))))
                .providedGameAction(StandardGameActions.carfaxAbbeyGainBlood()));

        add(cards, MasterShard2StubHelpersC.carnivale("100299"));

        add(cards, carthageRemembered("100302"));

        add(cards, MasterShard2StubHelpersC.carversMeatPackingAndStorage("100303"));

        add(cards, MasterShard2StubHelpersC.cavalier("100310"));

        add(cards, MasterShard2StubHelpersC.caveOfApples("100311"));

        add(cards, CardBuilder.create("100312")
                .name("Celerity")
                .type("Master")
                .disciplineMasterEffects("cel")
                .gameAction(StandardGameActions.disciplineMaster("cel")));

        add(cards, MasterShard2StubHelpersC.censusTaker("100314"));

        add(cards, CardBuilder.create("100315")
                .name("Centralized Background Check")
                .type("Master")
                .unique()
                .location()
                .costModifier(StandardGameActions.centralizedBackgroundCheckCostModifier())
                .gameAction(StandardGameActions.locationPlay(0, null)));

        add(cards, MasterShard2StubHelpersC.chanjelinWard("100326"));

        add(cards, CardBuilder.create("100327")
                .name("Channel 10")
                .type("Master")
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(StandardGameActions.channel10Intercept()));

        add(cards, MasterShard2StubHelpersC.chantry("100329"));

        add(cards, CardBuilder.create("100332")
                .name("Charisma")
                .type("Master")
                .unique()
                .costModifier(StandardGameActions.charismaCostModifier())
                .gameAction(StandardGameActions.charismaPlay()));

        add(cards, MasterShard2StubHelpersC.childrenOfOsiris("100339"));

        add(cards, CardBuilder.create("100342")
                .name("Chimerstry")
                .type("Master")
                .disciplineMasterEffects("chi")
                .gameAction(StandardGameActions.disciplineMaster("chi")));

        add(cards, MasterShard2StubHelpersC.churchOfTheOrderOfStBlaise("100347"));

        add(cards, MasterShard2StubHelpersC.churchOfVindicatedFaith("100348"));

        add(cards, CardBuilder.create("102374")
                .name("Circulatory System Outlet")
                .type("Master")
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                        (g, v) -> v.optionalInteger(Attributes.BLOOD, 0) == 0))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        StandardGameActions.CIRCULATORY_SYSTEM_STEAL,
                        "Steal Circulatory System Outlet",
                        isVampire(),
                        null)));

        add(cards, MasterShard2StubHelpersC.cityGangrelConnections("100351"));

        add(cards, MasterShard2StubHelpersC.clubIllusion("100366"));

        add(cards, MasterShard2StubHelpersC.clubZombie("100367"));

        add(cards, MasterShard2StubHelpersC.codeOfSamiel("100372"));

        add(cards, MasterShard2StubHelpersC.commandPerformance("100383"));

        add(cards, MasterCardHelpers.transferBetweenReadyVampiresLocation(
                "100385",
                "Communal Haven: Cathedral",
                false,
                1,
                vampireOfSect(Sect.SABBAT),
                true,
                false));

        add(cards, CardBuilder.create("100386")
                .name("Communal Haven: Temple")
                .type("Master")
                .location()
                .poolCost(1)
                .actionModifier(LibraryActionModifiers.communalHavenTempleIntercept())
                .gameAction(StandardGameActions.locationPlay(
                        1,
                        (g, s) -> s instanceof PlayerView p
                                && StandardGameActions.countControlledCardsInPlay(
                                g, p.id(),
                                StandardGameActions.CARD_COMMUNAL_HAVEN_TEMPLE) == 0)));

        add(cards, MasterShard2StubHelpersC.conductor("100402"));

        add(cards, MasterShard2StubHelpersC.conniver("100407"));

        add(cards, MasterShard2StubHelpersC.contingencyPlanning("100419"));

        add(cards, contract("100420"));
    }

    /**
     * Registers part 2 of MasterCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, MasterShard2StubHelpersC.conventoDaPenha("102375"));

        add(cards, MasterCardHelpers.clanBloodToUncontrolledMaster(
                "100421", "Convergence", "Pander"));

        add(cards, MasterCardHelpers.searchCryptToUncontrolledMaster(
                "100424",
                "Coroner's Contact",
                1,
                c -> c.isVampire() && MasterCardHelpers.CLAN_SAMEDI.equalsIgnoreCase(c.get(Card.CLAN)),
                1));

        add(cards, MasterShard2StubHelpersC.corporalReservoir("100425"));

        add(cards, CardBuilder.create("100426")
                .name("Corporate Hunting Ground")
                .type("Master")
                .clan("Ventrue antitribu")
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue antitribu", 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, MasterShard2StubHelpersC.theCoven("100435"));

        add(cards, MasterShard2StubHelpersC.crackingTheWall("100438"));

        add(cards, CardBuilder.create("100442")
                .name("Creep Show")
                .type("Master")
                .trifle()
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, true, true)));

        add(cards, CardBuilder.create("100444")
                .name("Creepshow Casino")
                .type("Master")
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(StandardGameActions.creepshowCasinoStealth()));

        add(cards, CardBuilder.create("100445")
                .name("Crematorium")
                .type("Master")
                .unique()
                .location()
                .clan("Harbinger of Skulls")
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1,
                        controlsMinionMatching(
                                allOf(isReady(), hasClan("Harbinger of Skulls")))))
                .providedGameAction(StandardGameActions.crematoriumBurnVampire()));

        add(cards, MasterShard2StubHelpersC.theCrocodileTemple("100449"));

        add(cards, MasterShard2StubHelpersC.cultivatedBloodShortage("100480"));

        add(cards, MasterShard2StubHelpersC.curmudgeon("100482"));

        add(cards, MasterShard2StubHelpersC.curseOfNitocris("100483"));

        add(cards, MasterShard2StubHelpersD.cursedAbattoir("102313"));

        add(cards, CardBuilder.create("100485")
                .name("Dabbler")
                .type("Master")
                .trifle()
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

        add(cards, MasterShard2StubHelpersD.theDamned("100490"));

        add(cards, MasterShard2StubHelpersD.danseMacabre("100491"));

        add(cards, MasterShard2StubHelpersD.darkInfluences("100493"));

        add(cards, MasterShard2StubHelpersD.deadPool("102299"));

        add(cards, MasterShard2StubHelpersD.dealWithTheDevil("100506"));

        add(cards, CardBuilder.create("100521")
                .name("Dementation")
                .type("Master")
                .disciplineMasterEffects("dem")
                .gameAction(StandardGameActions.disciplineMaster("dem")));

        add(cards, MasterShard2StubHelpersD.demonstration("100522"));

        add(cards, MasterShard2StubHelpersD.depravity("100526"));

        add(cards, MasterShard2StubHelpersD.destilariaEstrelaDaParaiba("102377"));

        add(cards, MasterShard2StubHelpersD.detection("100533"));

        add(cards, MasterShard2StubHelpersD.development("100535"));

        add(cards, MasterShard2StubHelpersD.theDiamondThunderbolt("100543"));

        add(cards, MasterShard2StubHelpersD.directIntervention("100545"));

        add(cards, MasterShard2StubHelpersD.dirtyContract("100546"));

        add(cards, MasterShard2StubHelpersD.disPater("100548"));

        add(cards, CardBuilder.create("100572")
                .name("Dominate")
                .type("Master")
                .disciplineMasterEffects("dom")
                .gameAction(StandardGameActions.disciplineMaster("dom")));

        add(cards, MasterShard2StubHelpersD.dominion("100574"));

        add(cards, MasterShard2StubHelpersD.doubleSpiralCorporation("102378"));

        add(cards, MasterShard2StubHelpersD.dreamsOfTheSphinx("100588"));
    }

    /**
     * Registers part 3 of MasterCardsCtoD (3 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, MasterShard2StubHelpersD.dropPointNetwork("100590"));

        add(cards, CardBuilder.create("100594")
                .name("Dummy Corporation")
                .type("Master")
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.dummyCorporationReduceBleed()));

        add(cards, CardBuilder.create("100541")
                .name("D\u00eda de los Muertos")
                .type("Master")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> !game.view().optionalBoolean(
                                Attributes.DIA_DE_LOS_MUERTOS_PLAYED,
                                false))
                        .evaluate((game, actionView) -> {
                            game.view().set(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, true);
                            View ctrl = actionView.controller();
                            if (ctrl != null) {
                                ctrl.set(Attributes.DIA_DE_LOS_MUERTOS_ROUND,
                                        game.view().optionalInteger(
                                                Attributes.ROUND, 0));
                            }
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                        })));
    }

    private static CardBuilder carthageRemembered(String id) {
        return CardBuilder.create(id)
                .name("Carthage Remembered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_BRUJAH)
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
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        View actor = action.actingMinion();
                        return game != null && actor != null
                                && vampireOfClan(MasterCardHelpers.CLAN_BRUJAH).test(game, actor)
                                && hasActualTitle(Title.PRINCE, Title.JUSTICAR).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 stealth from Carthage Remembered");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Carthage Remembered",
                        isMinion(),
                        0,
                        (game, action) -> {
                            View m = action.actingMinion();
                            return hasClan(MasterCardHelpers.CLAN_VENTRUE).test(game, m)
                                    || hasClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, m) ? -1 : 0;
                        }));
    }

    private static CardBuilder contract(String id) {
        // [LSJ 20080604]: Provided enter-combat action requires Banu Haqim even though playing
        // Contract itself does not require controlling a ready Banu Haqim.
        return MasterCardHelpers.chosenVampireContract(
                id,
                "Contract",
                null,
                false,
                false,
                allOf(isVampire(), hasClan(MasterCardHelpers.CLAN_BANU_HAQIM)),
                isReady(),
                false,
                MasterCardHelpers.CLAN_BANU_HAQIM);
    }
}
