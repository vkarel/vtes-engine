package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.cards.Card;

import java.util.Map;

import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations ({@code 101344 Palace Hunting Ground} through
 * {@code 101654 Rötschreck}, 86 cards total).
 * <p>
 * Card definitions are split across {@link MasterShard5StubHelpersP1},
 * {@link MasterShard5StubHelpersPowerbase}, and {@link MasterShard5StubHelpersQtoR} to keep every
 * source file comfortably under the 300 KB limit.
 */
public final class MasterCardsPtoR {

    private MasterCardsPtoR() {
    }

    /**
     * Registers part 1 of MasterCardsPtoR (35 cards: {@code 101344 Palace Hunting Ground} through
     * {@code 101421 Port Hunting Ground}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, MasterShard5StubHelpersP1.palaceHuntingGround("101344"));
        add(cards, MasterShard5StubHelpersP1.palavraSagradaRioDeJaneiro("102387"));
        add(cards, MasterShard5StubHelpersP1.pallaGrande("101346"));
        add(cards, MasterShard5StubHelpersP1.pallid("101347"));
        add(cards, MasterShard5StubHelpersP1.papillon("101350"));
        add(cards, MasterShard5StubHelpersP1.paragon("101351"));
        add(cards, MasterShard5StubHelpersP1.parisOperaHouse("101352"));
        add(cards, MasterShard5StubHelpersP1.parkHuntingGround("101354"));
        add(cards, MasterShard5StubHelpersP1.theParthenon("101355"));
        add(cards, MasterShard5StubHelpersP1.thePathOfBlood("101358"));
        add(cards, MasterShard5StubHelpersP1.thePathOfBone("101359"));
        add(cards, MasterShard5StubHelpersP1.pathOfDeathAndTheSoul("101360"));
        add(cards, MasterShard5StubHelpersP1.pathOfEvilRevelations("101361"));
        add(cards, MasterShard5StubHelpersP1.thePathOfHarmony("101362"));
        add(cards, MasterShard5StubHelpersP1.thePathOfLilith("101363"));
        add(cards, MasterShard5StubHelpersP1.thePathOfMetamorphosis("101364"));
        add(cards, MasterShard5StubHelpersP1.thePathOfNight("101365"));
        add(cards, MasterShard5StubHelpersP1.thePathOfParadox("101366"));
        add(cards, MasterShard5StubHelpersP1.thePathOfRetribution("101367"));
        add(cards, MasterShard5StubHelpersP1.thePathOfService("101368"));
        add(cards, MasterShard5StubHelpersP1.thePathOfTears("101369"));
        add(cards, MasterShard5StubHelpersP1.thePathOfTheFeralHeart("101370"));
        add(cards, MasterShard5StubHelpersP1.pathOfTheVoid("101372"));
        add(cards, MasterShard5StubHelpersP1.thePathOfTyphon("101373"));
        add(cards, MasterShard5StubHelpersP1.pentexLovesYou("101383"));
        add(cards, MasterShard5StubHelpersP1.pentexSubversion("101384"));
        add(cards, MasterShard5StubHelpersP1.perfectionist("101388"));
        add(cards, MasterShard5StubHelpersP1.personalInvolvement("101394"));
        add(cards, MasterShard5StubHelpersP1.piper("101401"));
        add(cards, MasterShard5StubHelpersP1.playingForKeeps("101403"));
        add(cards, MasterShard5StubHelpersP1.poachersHuntingGround("101404"));
        add(cards, MasterShard5StubHelpersP1.policeDepartment("101410"));
        add(cards, MasterShard5StubHelpersP1.politicalHuntingGround("101415"));
        add(cards, MasterShard5StubHelpersP1.politicalSeizure("101416"));
        add(cards, MasterShard5StubHelpersP1.portHuntingGround("101421"));
    }

    /**
     * Registers part 2 of MasterCardsPtoR (35 cards: {@code 102366 Porto de Santos} through
     * {@code 101562 The Realm of the Black Sun}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, MasterShard5StubHelpersP1.portoDeSantos("102366"));
        add(cards, MasterShard5StubHelpersP1.potence("101424"));
        add(cards, MasterShard5StubHelpersPowerbase.powerStructure("101430"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseBarranquilla("101431"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseBerlin("101432"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseCapeVerde("101433"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseChicago("101434"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseLosAngeles("101435"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseLuanda("101436"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseMadrid("101437"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseMexicoCity("101438"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseMontreal("101439"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseMunich("102301"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseNewYork("101440"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseRome("101441"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseSavannah("101442"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseTshwane("101443"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseWashingtonDc("101444"));
        add(cards, MasterShard5StubHelpersPowerbase.powerbaseZurich("101445"));
        add(cards, MasterShard5StubHelpersPowerbase.presence("101480"));
        add(cards, MasterShard5StubHelpersPowerbase.priorityContract("101487"));
        add(cards, MasterShard5StubHelpersPowerbase.privilegedPosition("102334"));
        add(cards, MasterShard5StubHelpersPowerbase.propheciesOfGehenna("101497"));
        add(cards, MasterShard5StubHelpersPowerbase.protean("101498"));
        add(cards, MasterShard5StubHelpersPowerbase.protectedResources("101500"));
        add(cards, MasterShard5StubHelpersPowerbase.protractedInvestment("101502"));
        add(cards, MasterShard5StubHelpersPowerbase.proxyKissed("101504"));
        add(cards, MasterShard5StubHelpersPowerbase.purchasePact("101520"));
        add(cards, MasterShard5StubHelpersPowerbase.pereLachaiseFrance("101385"));
        add(cards, MasterShard5StubHelpersQtoR.quietus("101534"));
        add(cards, MasterShard5StubHelpersQtoR.theRack("101536"));
        add(cards, MasterShard5StubHelpersQtoR.ravager("101548"));
        add(cards, MasterShard5StubHelpersQtoR.ravnosCache("101552"));
        add(cards, MasterShard5StubHelpersQtoR.ravnosCarnival("101553"));
        add(cards, MasterShard5StubHelpersQtoR.theRealmOfTheBlackSun("101562"));
    }

    /**
     * Registers part 3 of MasterCardsPtoR (16 cards: {@code 101564 Rebel} through
     * {@code 101654 Rötschreck}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, MasterShard5StubHelpersQtoR.rebel("101564"));
        add(cards, MasterShard5StubHelpersQtoR.recruitment("101569"));
        add(cards, MasterShard5StubHelpersQtoR.redeemTheLostSoul("101577"));
        add(cards, MasterShard5StubHelpersQtoR.redline("101580"));
        add(cards, MasterShard5StubHelpersQtoR.regarhagansHold("101584"));
        add(cards, MasterShard5StubHelpersQtoR.regenerativeBlood("101586"));
        add(cards, MasterShard5StubHelpersQtoR.regent("101587"));
        add(cards, MasterShard5StubHelpersQtoR.remover("101601"));
        add(cards, MasterShard5StubHelpersQtoR.research("101607"));
        add(cards, MasterShard5StubHelpersQtoR.respectedRepresentative("102388"));
        add(cards, MasterShard5StubHelpersQtoR.retribution("101619"));
        add(cards, MasterShard5StubHelpersQtoR.rogue("101647"));
        add(cards, MasterShard5StubHelpersQtoR.theRoseFoundation("101653"));
        add(cards, MasterShard5StubHelpersQtoR.ruinsOfCharizel("101659"));
        add(cards, MasterShard5StubHelpersQtoR.theRumorMillTabloidNewspaper("101662"));
        add(cards, MasterShard5StubHelpersQtoR.rotschreck("101654"));
    }
}
