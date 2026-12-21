package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.StrikeKind;

import java.util.Map;
import java.util.Objects;

import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Equipment library card registrations (43 cards, alphabetical S–Z).
 */
public final class EquipmentCardsStoZ {

    private EquipmentCardsStoZ() {
    }

    /**
     * Registers part 1 of EquipmentCardsStoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, EquipmentShard2StubHelpersStoT.sacreCoeurCathedral("101670"));
        add(cards, EquipmentShard2StubHelpersStoT.sanLorenzoDeElEscorial("101676"));
        add(cards, EquipmentShard2StubHelpersStoT.sanNicolasDeLosServitas("101677"));
        add(cards, EquipmentShard2StubHelpersStoT.theSargonFragment("101681"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "101682", "Saturday-Night Special", 1, 1, DamageType.NORMAL, true, false, false, 1));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "101685", "Sawed-Off Shotgun", 2, 3, DamageType.NORMAL, false, true, false, 1));
        add(cards, EquipmentShard2StubHelpersStoT.sealOfVeddartha("101703"));
        add(cards, EquipmentCardHelpers.meleeWeapon(
                "101715", "Sengir Dagger", 2, 0, DamageType.AGGRAVATED, true, false));
        add(cards, EquipmentShard2StubHelpersStoT.shaalFragment("101732"));
        add(cards, EquipmentShard2StubHelpersStoT.shacklesOfEnkidu("101733"));
        add(cards, EquipmentShard2StubHelpersStoT.shilmuloTarot("101767"));
        add(cards, EquipmentShard2StubHelpersStoT.theSignetOfKingSaul("101781"));
        add(cards, EquipmentShard2StubHelpersStoT.siresIndexFinger("101785"));
        add(cards, smokeGrenade("101814"));
        add(cards, EquipmentShard2StubHelpersStoT.sniperRifle("101816"));
        add(cards, EquipmentShard2StubHelpersStoT.soulGemOfEtrius("101832"));
        add(cards, EquipmentShard2StubHelpersStoT.spikeThrower("101846"));
        add(cards, EquipmentShard2StubHelpersStoT.sportBike("101856"));
        add(cards, EquipmentShard2StubHelpersStoT.starshellGrenadeLauncher("101860"));
        add(cards, EquipmentShard2StubHelpersStoT.stolenPoliceCruiser("101872"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "101891", "Submachine Gun", 4, 3, DamageType.NORMAL, true, false, false, 1));
        add(cards, EquipmentShard2StubHelpersStoT.swordOfJudgment("101919"));
        add(cards, EquipmentShard2StubHelpersStoT.swordOfNuln("101920"));
        add(cards, EquipmentShard2StubHelpersStoT.swordOfTheArchangel("102261"));
        add(cards, EquipmentShard2StubHelpersStoT.swordOfTroile("101922"));
        add(cards, EquipmentShard2StubHelpersStoT.talbotsChainsaw("101931"));
        add(cards, EquipmentShard2StubHelpersStoT.talith("101932"));
        add(cards, EquipmentShard2StubHelpersStoT.tapestryOfBlood("101936"));
        add(cards, EquipmentShard2StubHelpersStoT.theTextbookDamnation("101962"));
        add(cards, EquipmentShard2StubHelpersTtoZ.tinglestripe("101985"));
        add(cards, EquipmentShard2StubHelpersTtoZ.treasuredSamadji("102015"));
        add(cards, EquipmentShard2StubHelpersTtoZ.unlicensedTaxicab("102078"));
        add(cards, EquipmentShard2StubHelpersTtoZ.veneficorumArtumSanguis("102102"));
        add(cards, EquipmentShard2StubHelpersTtoZ.vialOfElderVitae("102114"));
        add(cards, EquipmentShard2StubHelpersTtoZ.vialOfGarouBlood("102115"));
    }

    /**
     * Registers part 2 of EquipmentCardsStoZ (8 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, EquipmentShard2StubHelpersTtoZ.vialOfZapathasurasVitae("102391"));
        add(cards, EquipmentShard2StubHelpersTtoZ.waxenPoetica("102162"));
        add(cards, EquipmentShard2StubHelpersTtoZ.weirdingStone("102170"));
        add(cards, EquipmentCardHelpers.grenadeWeapon(
                "102179", "White Phosphorus Grenade", 1, 2, DamageType.AGGRAVATED, 1, DamageType.AGGRAVATED));
        add(cards, EquipmentShard2StubHelpersTtoZ.winchesterMansion("102184"));
        add(cards, EquipmentShard2StubHelpersTtoZ.woodenStake("102192"));
        add(cards, EquipmentShard2StubHelpersTtoZ.writOfAcceptance("102196"));
        add(cards, EquipmentShard2StubHelpersTtoZ.zaireRiverFerry("102203"));
    }

    /**
     * Builds {@code Smoke Grenade} ({@code 101814}): long-range {@code Strike: combat ends} weapon
     * that burns after use.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder smokeGrenade(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.COMBAT_ENDS)
                .allowedRanges(EquipmentCardHelpers.LONG_ONLY)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        return EquipmentCardHelpers.baseEquipBuilder(id, "Smoke Grenade", 0, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.OTHER));
    }
}
