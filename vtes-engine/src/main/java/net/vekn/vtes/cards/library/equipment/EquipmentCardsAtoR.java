package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Equipment library card registrations (123 cards, alphabetical A–R).
 * Complex card implementations and remediations live in {@link EquipmentShard1StubHelpersAtoC},
 * {@link EquipmentShard1StubHelpersDtoK}, and {@link EquipmentShard1StubHelpersKtoR}.
 */
public final class EquipmentCardsAtoR {

    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    private EquipmentCardsAtoR() {
    }

    /**
     * Registers part 1 of EquipmentCardsAtoR (35 cards: {@code .44 Magnum} through {@code Chalice of Kinship}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100001")
                .name(".44 Magnum")
                .type("Equipment")
                .poolCost(2)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "100001:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.NORMAL,
                                        BOTH_RANGES,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder("100001:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 2, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100003")
                .name("Aaron's Feeding Razor")
                .type("Equipment")
                .poolCost(1)
                .unique()
                .attributeEffect(Attributes.HUNT_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersAtoC.agateTalisman("100024"));

        add(cards, CardBuilder.create("100032")
                .name("AK-47")
                .type("Equipment")
                .poolCost(5)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "100032:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.NORMAL,
                                        BOTH_RANGES,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .limitedAdditionalStrikeWithSelf(true)
                        .maneuverGrant(ManeuverGrant.builder("100032:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 5, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(5))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(EquipmentCardHelpers.optionalSelfWeaponAdditionalStrikeAction("100032")));

        add(cards, EquipmentShard1StubHelpersAtoC.ambulance("100045"));
        add(cards, EquipmentShard1StubHelpersAtoC.amuletOfTemporalPerception("100048"));
        add(cards, EquipmentShard1StubHelpersAtoC.anAnarchManifesto("100053"));
        add(cards, EquipmentShard1StubHelpersAtoC.theAncestorsTalisman("100063"));
        add(cards, EquipmentShard1StubHelpersAtoC.theAnkaraCitadelTurkey("100071"));
        add(cards, EquipmentShard1StubHelpersAtoC.argentBaton("100086"));

        add(cards, CardBuilder.create("100107")
                .name("Assault Rifle")
                .type("Equipment")
                .poolCost(5)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "100107:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        4,
                                        DamageType.NORMAL,
                                        BOTH_RANGES,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder("100107:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 5, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(5))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersAtoC.balefulDoll("100127"));
        add(cards, EquipmentCardHelpers.meleeWeapon(
                "100130", "Bang Nakh — Tiger's Claws", 2, 2, DamageType.NORMAL, false, false));
        add(cards, EquipmentShard1StubHelpersAtoC.bansheeIronwail("100133"));
        add(cards, baseballBat("100137"));
        add(cards, EquipmentCardHelpers.meleeWeapon(
                "100139", "Bastard Sword", 1, 1, DamageType.NORMAL, false, false));
        add(cards, EquipmentShard1StubHelpersAtoC.beretta9mm("100152"));
        add(cards, blackGloves("100166"));
        add(cards, bladeOfBellona("100175"));
        add(cards, EquipmentShard1StubHelpersAtoC.bladeOfEnoch("100176"));
        add(cards, EquipmentShard1StubHelpersAtoC.bloodShield("100209"));
        add(cards, EquipmentShard1StubHelpersAtoC.bloodTearsOfKephran("100212"));
        add(cards, EquipmentShard1StubHelpersAtoC.bloodstone("100223"));
        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                "100226", "Blow Torch", 2, 1, DamageType.AGGRAVATED, false, false));
        add(cards, EquipmentShard1StubHelpersAtoC.bodyBag("100229"));
        add(cards, EquipmentShard1StubHelpersAtoC.bomb("100233"));
        add(cards, EquipmentShard1StubHelpersAtoC.theBookOfGoingForthByNight("100239"));
        add(cards, EquipmentShard1StubHelpersAtoC.bowlOfConvergence("100243"));
        add(cards, EquipmentCardHelpers.meleeWeapon(
                "100246", "Brass Knuckles", 0, 1, DamageType.NORMAL, false, true));
        add(cards, EquipmentShard1StubHelpersAtoC.bundi("100267"));
        add(cards, EquipmentShard1StubHelpersAtoC.cameraPhone("100287"));
        add(cards, EquipmentShard1StubHelpersAtoC.canopicJar("100291"));
        add(cards, EquipmentShard1StubHelpersAtoC.catacombs("100306"));
        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                "100317", "Chainsaw", 2, 3, DamageType.NORMAL, false, true));
        add(cards, EquipmentShard1StubHelpersAtoC.chaliceOfKinship("100319"));
    }

    /**
     * Registers part 2 of EquipmentCardsAtoR (30 cards: {@code Changeling Skin Mask} through {@code Helicopter}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, EquipmentShard1StubHelpersAtoC.changelingSkinMask("100325"));
        add(cards, EquipmentShard1StubHelpersAtoC.cloakOfTheAbalone("100361"));
        add(cards, EquipmentShard1StubHelpersAtoC.codexOfTheDamned("100373"));
        add(cards, EquipmentShard1StubHelpersAtoC.codexOfTheEdenicGroundskeepers("100374"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "100379", "Combat Shotgun", 3, 3, DamageType.NORMAL, false, true, false, false, 1, false));
        add(cards, EquipmentShard1StubHelpersAtoC.concoctionOfVitality("100394"));
        add(cards, EquipmentShard1StubHelpersDtoK.cooler("100422"));
        add(cards, EquipmentShard1StubHelpersDtoK.theCrimsonSentinel("100448"));
        add(cards, EquipmentShard1StubHelpersDtoK.theCrusaderSword("100474"));
        add(cards, EquipmentShard1StubHelpersDtoK.dagger("100487"));
        add(cards, EquipmentShard1StubHelpersDtoK.dartmoorEngland("100499"));
        add(cards, deerRifle("100516"));
        add(cards, EquipmentShard1StubHelpersDtoK.deliveryTruck("100520"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "100529", "Desert Eagle", 1, 2, DamageType.NORMAL, false, false, false, 1));
        add(cards, EquipmentShard1StubHelpersDtoK.drumOfXipeTotec("100591"));
        add(cards, EquipmentShard1StubHelpersDtoK.elixirOfDistillation("100627"));
        add(cards, EquipmentShard1StubHelpersDtoK.enchantedMarionette("100641"));
        add(cards, EquipmentShard1StubHelpersDtoK.enhancedCoagulant("102238"));

        add(cards, CardBuilder.create("100657")
                .name("Erebus Mask")
                .type("Equipment")
                .clan("Harbinger of Skulls")
                .poolCost(1)
                .burnOption()
                .unique()
                .attributeEffect(Attributes.STEALTH, 1,
                        host -> host != null && hasClan(Clan.HARBINGER_OF_SKULLS).test(host.game(), host))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersDtoK.eyeOfHazimel("100678"));

        add(cards, CardBuilder.create("100720")
                .name("Femur of Toomler")
                .type("Equipment")
                .clan("Tzimisce")
                .poolCost(2)
                .unique()
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(
                                        "100720:strike",
                                        1,
                                        DamageType.AGGRAVATED,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 2, 0, null)))
                        .assignable(vampireOfClan(Clan.TZIMISCE))
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersDtoK.flakJacket("100739"));

        add(cards, CardBuilder.create("100742")
                .name("Flamethrower")
                .type("Equipment")
                .poolCost(4)
                .notGun()
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "100742:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.AGGRAVATED,
                                        BOTH_RANGES,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 4, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(4))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersDtoK.flamingCandle("100743"));
        add(cards, EquipmentShard1StubHelpersDtoK.flashGrenade("100745"));
        add(cards, EquipmentShard1StubHelpersDtoK.foldableMachineGun("100754"));
        add(cards, EquipmentShard1StubHelpersDtoK.garrote("100810"));
        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                "100811", "Gas-Powered Chainsaw", 1, 3, DamageType.NORMAL, true, true));
        add(cards, EquipmentShard1StubHelpersDtoK.granMadreDiDioItaly("100847"));
        add(cards, EquipmentCardHelpers.grenadeWeapon(
                "100857", "Grenade", 1, 3, DamageType.NORMAL, 1, DamageType.NORMAL));
        add(cards, EquipmentShard1StubHelpersDtoK.guardedRubrics("100865"));
        add(cards, EquipmentShard1StubHelpersDtoK.handOfConrad("100882"));
        add(cards, EquipmentShard1StubHelpersDtoK.hawg("100898"));
        add(cards, EquipmentShard1StubHelpersDtoK.heartOfNizchetus("100903"));
        add(cards, EquipmentShard1StubHelpersDtoK.helicopter("100909"));
    }

    /**
     * Registers part 3 of EquipmentCardsAtoR (30 cards: {@code Highway Haven: RV} through {@code Nkishi}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, EquipmentShard1StubHelpersDtoK.highwayHavenRv("100930"));
        add(cards, EquipmentShard1StubHelpersDtoK.improvisedFlamethrower("100964"));
        add(cards, EquipmentShard1StubHelpersDtoK.incriminatingVideotape("100972"));
        add(cards, EquipmentShard1StubHelpersDtoK.inscription("100989"));
        add(cards, EquipmentShard1StubHelpersDtoK.inverarayScotland("101002"));
        add(cards, EquipmentShard1StubHelpersDtoK.irGoggles("101007"));

        add(cards, CardBuilder.create("101014")
                .name("Ivory Bow")
                .type("Equipment")
                .poolCost(1)
                .unique()
                .notGun()
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "101014:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        1,
                                        DamageType.AGGRAVATED,
                                        BOTH_RANGES,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersDtoK.jarOfSkinEaters("101020"));
        add(cards, EquipmentShard1StubHelpersDtoK.joumlonsAxe("101025"));
        add(cards, EquipmentShard1StubHelpersDtoK.journalOfHrorsh("101026"));

        add(cards, CardBuilder.create("101032")
                .name("Kali's Fang")
                .type("Equipment")
                .clan("Banu Haqim")
                .poolCost(2)
                .unique()
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(
                                        "101032:strike",
                                        1,
                                        DamageType.AGGRAVATED,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 2, 0, null)))
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersDtoK.karavalanishaVrana("101033"));
        add(cards, EquipmentShard1StubHelpersKtoR.kaymakliFragment("101035"));
        add(cards, EquipmentShard1StubHelpersKtoR.kduvasMask("101037"));
        add(cards, EquipmentShard1StubHelpersKtoR.kerrie("101039"));
        add(cards, EquipmentShard1StubHelpersKtoR.kevlarVest("101040"));
        add(cards, EquipmentShard1StubHelpersKtoR.kpistM45("101065"));
        add(cards, EquipmentShard1StubHelpersKtoR.lambreta("102384"));

        add(cards, CardBuilder.create("101073")
                .name("Laptop Computer")
                .type("Equipment")
                .electronic()
                .poolCost(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), notHasAttachedCard("101073")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentShard1StubHelpersKtoR.learjet("101080"));
        add(cards, EquipmentShard1StubHelpersKtoR.leatherJacket("101081"));
        add(cards, EquipmentShard1StubHelpersKtoR.lightIntensifyingGoggles("101106"));
        add(cards, EquipmentShard1StubHelpersKtoR.livingManse("101114"));
        add(cards, EquipmentShard1StubHelpersKtoR.livingWoodStaff("101115"));
        add(cards, EquipmentShard1StubHelpersKtoR.local1111("101117"));
        add(cards, EquipmentShard1StubHelpersKtoR.lyndhurstEstateNewYork("101135"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "101168", "Mark V", 2, 4, DamageType.NORMAL, false, true, false, true, 1, false));
        add(cards, EquipmentShard1StubHelpersKtoR.martinellisRing("101174"));
        add(cards, EquipmentCardHelpers.meleeWeapon(
                "101190", "Meat Cleaver", 1, 1, DamageType.NORMAL, false, false));
        add(cards, EquipmentShard1StubHelpersKtoR.meatHook("101191"));
        add(cards, EquipmentShard1StubHelpersKtoR.mokoleBlood("101232"));
        add(cards, EquipmentShard1StubHelpersKtoR.monocleOfClarity("101240"));
        add(cards, EquipmentShard1StubHelpersKtoR.mummysTongue("101252"));
        add(cards, EquipmentShard1StubHelpersKtoR.nightstick("101287"));
        add(cards, EquipmentShard1StubHelpersKtoR.nkishi("101289"));
    }

    /**
     * Registers part 4 of EquipmentCardsAtoR ({@code Orb of Ulain} through {@code Ruins of Villers Abbey, Belgium}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, EquipmentShard1StubHelpersKtoR.orbOfUlain("101328"));
        add(cards, EquipmentShard1StubHelpersKtoR.palatialEstate("101345"));
        add(cards, EquipmentShard1StubHelpersKtoR.phasedMotionDetector("101398"));
        add(cards, EquipmentShard1StubHelpersKtoR.pier13PortOfBaltimore("101400"));
        add(cards, EquipmentShard1StubHelpersKtoR.poker("101408"));
        add(cards, EquipmentShard1StubHelpersKtoR.polarisCoach("101409"));
        add(cards, EquipmentShard1StubHelpersKtoR.powderOfRigidity("101427"));
        add(cards, EquipmentShard1StubHelpersKtoR.reliquaryAkunanseRemains("101596"));
        add(cards, EquipmentShard1StubHelpersKtoR.reliquaryBiague("101597"));
        add(cards, EquipmentShard1StubHelpersKtoR.reliquaryShangoRemains("101598"));
        add(cards, EquipmentShard1StubHelpersKtoR.reliquaryTrinket("101599"));
        add(cards, EquipmentShard1StubHelpersKtoR.righteousBlade("102359"));
        add(cards, EquipmentShard1StubHelpersKtoR.ritualGoblet("102243"));
        add(cards, EquipmentShard1StubHelpersKtoR.ritualScalpel("101643"));
        add(cards, EquipmentShard1StubHelpersKtoR.rowanRing("101655"));
        add(cards, EquipmentCardHelpers.rangedWeapon(
                "101656", "RPG Launcher", 2, 6, DamageType.NORMAL, false, false, false, true, 2, true));
        add(cards, EquipmentShard1StubHelpersKtoR.ruinsOfCeoris("101658"));
        add(cards, EquipmentShard1StubHelpersKtoR.ruinsOfVillersAbbeyBelgium("101660"));
    }

    /**
     * Builds {@code Baseball Bat} ({@code 100137}): melee weapon dealing {@code strength+1} damage;
     * do not replace until after this action; if the action to equip succeeds, unlock acting minion
     * at the end of the turn.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder baseballBat(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id,
                        "Baseball Bat",
                        1,
                        false,
                        isMinion(),
                        true,
                        (game, actor) -> actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true))
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE));
    }

    /**
     * Builds {@code Black Gloves} ({@code 100166}): unique melee weapon dealing
     * {@code strength+1} aggravated damage each strike; the bearer takes 1 normal damage during
     * strike resolution when this weapon is used, at most once per combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackGloves(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(1)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                        if (amount > 0) {
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(id)
                                    .damageType(DamageType.AGGRAVATED)
                                    .initialAmount(amount)
                                    .build());
                        }
                    }
                    String selfToken = (source != null ? source.id() : striker.id()) + ":blackGlovesSelf";
                    if (!combat.hasCombatUsedAction(selfToken)) {
                        combat.markCombatUsedAction(selfToken);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(striker.id())
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(source != null ? source.id() : striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(1)
                                .build());
                    }
                })
                .build();
        return EquipmentCardHelpers.baseEquipBuilder(id, "Black Gloves", 3, true, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE));
    }

    /**
     * Builds {@code Blade of Bellona} ({@code 100175}): Salubri antitribu melee weapon dealing
     * {@code strength+1} damage with 1 optional maneuver each combat usable only to go to close range.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bladeOfBellona(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Blade of Bellona", 0, false, vampireOfClan(Clan.SALUBRI_ANTITRIBU), false, null)
                .clan("Salubri antitribu")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.CLOSE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Deer Rifle} ({@code 100516}): cost 2 pool; gun weapon dealing 1R damage each
     * strike, with two optional maneuvers each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deerRifle(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Deer Rifle", 2, 0, false, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(StrikeDefinition.fixedDamage(
                                id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL, BOTH_RANGES, false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver_1")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver_2")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }
}
