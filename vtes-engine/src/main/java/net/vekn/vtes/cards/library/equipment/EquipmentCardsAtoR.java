package net.vekn.vtes.cards.library.equipment;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.combat.PendingRegionChange;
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
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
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
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasAttachedVehicle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasTrait;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatRange;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Equipment library card registrations (123 cards, alphabetical).
 */
public final class EquipmentCardsAtoR {

    private EquipmentCardsAtoR() {
    }

    /**
     * Registers part 1 of EquipmentCardsAtoR (35 cards).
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
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100001:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .actionKind(net.vekn.vtes.enums.ActionKind.EQUIP)
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100003")
                        .name("Aaron's Feeding Razor")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .attributeEffect(Attributes.HUNT_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, agateTalisman("100024"));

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
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100032:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 5, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(5))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100045")
                        .name("Ambulance")
                        .type("Equipment")
                        .vehicle()
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100048")
                        .name("Amulet of Temporal Perception")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100053")
                        .name("Anarch Manifesto, An")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100063")
                        .name("The Ancestor's Talisman")
                        .type("Equipment")
                        .clan("Banu Haqim")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100071")
                        .name("The Ankara Citadel, Turkey")
                        .type("Equipment")
                        .clan("Tremere")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere"))
                                .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100086")
                        .name("Argent Baton")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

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
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100107:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 5, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(5))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100127")
                        .name("Baleful Doll")
                        .type("Equipment")
                        .disciplines("nec")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("nec"))
                                .usable(readyWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("nec"))
                                .usable(readyWithBlood(1))));

        add(cards, EquipmentCardHelpers.meleeWeapon(
                        "100130", "Bang Nakh \u2014 Tiger's Claws", 2, 2, DamageType.NORMAL, false, false));

        add(cards, CardBuilder.create("100133")
                        .name("Banshee Ironwail")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, baseballBat("100137"));

        add(cards, EquipmentCardHelpers.meleeWeapon(
                        "100139", "Bastard Sword", 1, 1, DamageType.NORMAL, false, false));

        add(cards, CardBuilder.create("100152")
                        .name("Beretta 9mm")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, blackGloves("100166"));

        add(cards, bladeOfBellona("100175"));

        add(cards, CardBuilder.create("100176")
                        .name("Blade of Enoch")
                        .type("Equipment")
                        .unique()
                        .frenzyImmune()
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100209")
                        .name("Blood Shield")
                        .type("Equipment")
                        .clan("Osebo")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Osebo"))
                                .usable(readyWithPool(2))));

        add(cards, bloodTearsOfKephran("100212"));

        add(cards, CardBuilder.create("100223")
                        .name("Bloodstone")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                        "100226", "Blow Torch", 2, 1, DamageType.AGGRAVATED, false, false));

        add(cards, CardBuilder.create("100229")
                        .name("Body Bag")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(isReadyAndUnlocked())));

        add(cards, bomb("100233"));

        add(cards, CardBuilder.create("100239")
                        .name("The Book of Going Forth by Night")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100243")
                        .name("Bowl of Convergence")
                        .type("Equipment")
                        .unique()
                        .poolCost(1)
                        .attributeEffect(Attributes.INTERCEPT, 1,
                                host -> host != null && hasDiscipline("aus").test(host.game(), host))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100243:aus_intercept")
                                .name("Bowl of Convergence [AUS]: Burn 1 Blood for +1 Intercept")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    if (bearerId == null) {
                                        return false;
                                    }
                                    View bearer = game.getView(bearerId);
                                    if (!bearer.isInPlay() || bearer.isContested()
                                            || !hasSuperiorDiscipline("aus").test(game, bearer)
                                            || !canPayBlood(1).test(game, bearer)) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    return action != null
                                            && action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT
                                            && bearerId.equals(action.blockingMinionId().orElse(null))
                                            && action.stealth() > action.intercept();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    if (bearerId == null || action == null) {
                                        return;
                                    }
                                    View bearer = game.getView(bearerId);
                                    if (canPayBlood(1).test(game, bearer)) {
                                        StandardGameActions.payBlood(bearer, 1);
                                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    }
                                }))));

        add(cards, EquipmentCardHelpers.meleeWeapon(
                        "100246", "Brass Knuckles", 0, 1, DamageType.NORMAL, false, true));

        add(cards, CardBuilder.create("100267")
                        .name("Bundi")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, cameraPhone("100287"));

        add(cards, CardBuilder.create("100291")
                        .name("Canopic Jar")
                        .type("Equipment")
                        .disciplines("ser")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("ser"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("ser"))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100306")
                        .name("Catacombs")
                        .type("Equipment")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))));

        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                        "100317", "Chainsaw", 2, 3, DamageType.NORMAL, false, true));

        add(cards, chaliceOfKinship("100319"));
    }

    /**
     * Registers part 2 of EquipmentCardsAtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, changelingSkinMask("100325"));

        add(cards, CardBuilder.create("100361")
                        .name("Cloak of the Abalone")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100373")
                        .name("Codex of the Damned")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100374")
                        .name("Codex of the Edenic Groundskeepers")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .actionModifier(LibraryActionModifiers.codexBleedAndStealthModifier())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100374:bleed")
                                .name("Codex of the Edenic Groundskeepers: Bleed (1 Blood)")
                                .action(ActionDefinition.builder("100374:bleed")
                                        .bleed()
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.payBlood(action.actingMinion(), 1);
                                            StandardGameActions.bleedActionDefinition().resolve(game, action);
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))
                                .usable(providerAttachedToSubject())));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "100379", "Combat Shotgun", 3, 3, DamageType.NORMAL, false, false, false, 1));

        add(cards, CardBuilder.create("100394")
                        .name("Concoction of Vitality")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, cooler("100422"));

        add(cards, CardBuilder.create("100448")
                        .name("The Crimson Sentinel")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100474")
                        .name("The Crusader Sword")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isMinion(), anyOf(hasTrait("trueFaith"), isImbued())))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100487")
                        .name("Dagger")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, dartmoorEngland("100499"));

        add(cards, deerRifle("100516"));

        add(cards, CardBuilder.create("100520")
                        .name("Delivery Truck")
                        .type("Equipment")
                        .vehicle()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "100529", "Desert Eagle", 1, 2, DamageType.NORMAL, false, false, false, 1));

        add(cards, drumOfXipeTotec("100591"));

        add(cards, CardBuilder.create("100627")
                        .name("Elixir of Distillation")
                        .type("Equipment")
                        .sect(Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(isReadyAndUnlocked())));

        add(cards, enchantedMarionette("100641"));

        add(cards, CardBuilder.create("102238")
                        .name("Enhanced Coagulant")
                        .type("Equipment")
                        .subtype("Weapon")
                        .poolCost(1)
                        .trigger(LibraryActionModifiers.enhancedCoagulantHuntCleanupTrigger())
                        .weapon(WeaponDefinition.builder(
                                StrikeDefinition.builder("102238:strike", StrikeKind.WEAPON_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId("102238")
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(3)
                                                        .unpreventable(true)
                                                        .build());
                                            }
                                            if (source != null) {
                                                View opposingMinion = game.getView(combat.opposingMinionId(striker.id()));
                                                if (isVampire().test(game, opposingMinion)) {
                                                    source.set(Attributes.ATTACHED_TO, opposingMinion.id());
                                                    source.set(Attributes.CONTROLLER, opposingMinion.controllerId());
                                                    source.set(Attributes.COAGULANT_PENALTY, true);
                                                    game.reconcile();
                                                }
                                            }
                                        })
                                        .build()))
                        .costModifier(ctx -> {
                            View actor = ctx.payingMinion();
                            Card played = ctx.card();
                            if (ctx.game() == null || actor == null || played == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean requiresDiscipline = Disciplines.ALL.stream()
                                    .anyMatch(d -> played.get(d) != null);
                            if (!requiresDiscipline) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean hasPenalty = actor.attachedViews().stream()
                                    .anyMatch(v -> v.isInPlay()
                                            && !v.isContested()
                                            && "102238".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                            && v.optionalBoolean(Attributes.COAGULANT_PENALTY, false));
                            return hasPenalty ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                        })
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100657")
                        .name("Erebus Mask")
                        .type("Equipment")
                        .clan("Harbinger of Skulls")
                        .poolCost(1)
                        .burnOption()
                        .unique()
                        .attributeEffect(Attributes.STEALTH, 1,
                                host -> "Harbinger of Skulls".equals(host.value(Attributes.CLAN).value()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100678")
                        .name("Eye of Hazimel")
                        .type("Equipment")
                        .poolCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(3))));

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
                                        .actionKind(net.vekn.vtes.enums.ActionKind.EQUIP)
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(readyWithPool(2))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, flakJacket("100739"));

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
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 4, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(4))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100743")
                        .name("Flaming Candle")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                            game.view().set(Attributes.FLAMING_CANDLE_EQUIPPED, true);
                                        }))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> game != null
                                                && !game.view().optionalBoolean(Attributes.FLAMING_CANDLE_EQUIPPED, false)
                                                && game.views().noneMatch(v -> "100743"
                                                        .equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                        && (v.isInPlay()
                                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100743:unblockable")
                                .name("Flaming Candle: Burn for Unblockable by Vampires")
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock((game, action, effect, blocker) -> isVampire().test(game, blocker)))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isActingMinion(),
                                        inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                                        canPayBlood(1)))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                .map(subject.id()::equals)
                                                .orElse(false))
                                .evaluate((game, av) -> {
                                    av.subject().ifPresent(vampire -> {
                                        StandardGameActions.payBlood(vampire, 1);
                                        av.provider().ifPresent(candle -> {
                                            vampire.detachView(candle);
                                            candle.burn(Region.ASH_HEAP);
                                        });
                                    });
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "unblockable by vampires");
                                })));

        add(cards, CardBuilder.create("100745")
                        .name("Flash Grenade")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100754")
                        .name("Foldable Machine Gun")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100810")
                        .name("Garrote")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentCardHelpers.fixedCloseWeapon(
                        "100811", "Gas-Powered Chainsaw", 1, 3, DamageType.NORMAL, true, true));

        add(cards, CardBuilder.create("100847")
                        .name("Gran Madre di Dio, Italy")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentCardHelpers.grenadeWeapon(
                        "100857", "Grenade", 0, 3, DamageType.NORMAL, 1, DamageType.NORMAL));

        add(cards, guardedRubrics("100865"));

        add(cards, handOfConrad("100882"));

        add(cards, hawg("100898"));

        add(cards, CardBuilder.create("100903")
                        .name("Heart of Nizchetus")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100903:draw")
                                .name("Heart of Nizchetus: Draw up to 3 Cards")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null
                                            || !subject.id().equals(provider.controllerId())
                                            || !subject.id().equals(game.view().activePlayerId())
                                            || game.view().phase() != Phase.UNLOCK) {
                                        return false;
                                    }
                                    boolean bearerReady = provider.attachedTo()
                                            .map(b -> b.region() == Region.READY && !b.isContested())
                                            .orElse(false);
                                    if (!bearerReady || provider.isUsedInRound()) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    return ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) == 0
                                            && !ctrl.library().isEmpty();
                                })
                                .argument(net.vekn.vtes.effects.arguments.NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(1)
                                        .max(av -> Math.min(3, av.game().view().player(av.controllerId()).library().size()))
                                        .unit("cards")
                                        .build())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    provider.markUsedInRound();
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    int requested = Math.min(av.optionalInteger(Attributes.AMOUNT, 1), ctrl.library().size());
                                    int drawn = 0;
                                    for (int i = 0; i < requested; i++) {
                                        List<CardView> lib = ctrl.library();
                                        if (lib.isEmpty()) {
                                            break;
                                        }
                                        CardView top = lib.getFirst();
                                        top.set(Attributes.INDEX, ctrl.hand().size());
                                        top.moveTo(Region.HAND);
                                        ctrl.reconcile();
                                        drawn++;
                                    }
                                    ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, drawn);
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("100903:bottom")
                                .name("Heart of Nizchetus: Put Card on Bottom of Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && subject.id().equals(provider.controllerId())
                                        && subject.id().equals(game.view().activePlayerId())
                                        && game.view().phase() == Phase.UNLOCK
                                        && game.view().player(provider.controllerId())
                                                .optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0
                                        && !game.view().player(provider.controllerId()).hand().isEmpty())
                                .mandatory((game, subject) -> subject instanceof PlayerView p
                                        && p.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0)
                                .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    View card = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                                    int nextIndex = ctrl.library().stream()
                                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                                            .max()
                                            .orElse(-1) + 1;
                                    card.set(Attributes.INDEX, nextIndex);
                                    card.moveTo(Region.LIBRARY);
                                    int remaining = Math.max(0,
                                            ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) - 1);
                                    ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, remaining);
                                    ctrl.reconcile();
                                }))));

        add(cards, helicopter("100909"));
    }

    /**
     * Registers part 3 of EquipmentCardsAtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100930")
                        .name("Highway Haven: RV")
                        .type("Equipment")
                        .vehicle()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100964")
                        .name("Improvised Flamethrower")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100972")
                        .name("Incriminating Videotape")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100989")
                        .name("Inscription")
                        .type("Equipment")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("tha"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("tha"))
                                .usable(isReadyAndUnlocked())));

        add(cards, inverarayScotland("101002"));

        add(cards, irGoggles("101007"));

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
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101020")
                        .name("Jar of Skin Eaters")
                        .type("Equipment")
                        .clan("Tremere / Tremere antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasAnyClan("Tremere", "Tremere antitribu")))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101025")
                        .name("Joumlon's Axe")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101026")
                        .name("Journal of Hrorsh")
                        .type("Equipment")
                        .clan("Salubri")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Salubri"))
                                .usable(isReadyAndUnlocked())));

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
                                        .actionKind(net.vekn.vtes.enums.ActionKind.EQUIP)
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(readyWithPool(2))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, karavalanishaVrana("101033"));

        add(cards, CardBuilder.create("101035")
                        .name("Kaymakli Fragment")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, kduvasMask("101037"));

        add(cards, CardBuilder.create("101039")
                        .name("Kerrie")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101040")
                        .name("Kevlar Vest")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(
                                        readyWithPool(1),
                                        (game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && "101040".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))))
                        .providedGameAction(GameActionDefinitionBuilder.create("101040:prevent_damage")
                                .name("Kevlar Vest: Prevent Damage (2 Gun / 1 Other)")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (bearerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                        return false;
                                    }
                                    if (combat.id().equals(provider.optionalId("kevlarUsedCombatId").orElse(null))) {
                                        return false;
                                    }
                                    return combat.pendingDamagePackets().stream()
                                            .anyMatch(p -> p.remaining() > 0
                                                    && !p.unpreventable()
                                                    && bearerId.equals(p.targetMinionId()));
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    CombatView combat = game.view().mandatoryCurrentCombat();
                                    if (bearerId == null || combat == null) {
                                        return;
                                    }
                                    DamagePacket pkt = combat.pendingDamagePackets().stream()
                                            .filter(p -> p.remaining() > 0
                                                    && !p.unpreventable()
                                                    && bearerId.equals(p.targetMinionId()))
                                            .findFirst()
                                            .orElse(null);
                                    if (pkt != null) {
                                        boolean isGunStrike = pkt.sourceKind() == DamageSourceKind.MINION
                                                && pkt.sourceCardId() != null
                                                && java.util.Optional.ofNullable(game.cards().byId(pkt.sourceCardId()))
                                                        .flatMap(Card::weaponDefinition)
                                                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                                        .orElse(false);
                                        int amount = isGunStrike ? 2 : 1;
                                        provider.set("kevlarUsedCombatId", combat.id());
                                        combat.applyExternalPrevention(pkt.packetId(), amount);
                                    }
                                }))));

        add(cards, kpistM45("101065"));

        add(cards, lambreta("102384"));

        add(cards, CardBuilder.create("101073")
                        .name("Laptop Computer")
                        .type("Equipment")
                        .electronic()
                        .poolCost(1)
                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(readyWithPool(1), notHasAttachedCard("101073")))));

        add(cards, learjet("101080"));

        add(cards, leatherJacket("101081"));

        add(cards, CardBuilder.create("101106")
                        .name("Light Intensifying Goggles")
                        .type("Equipment")
                        .electronic()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101114")
                        .name("Living Manse")
                        .type("Equipment")
                        .location()
                        .clan("Tzimisce")
                        .bloodCost(1)
                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 1, 0, 0, null)))
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null
                                                && subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                                        && !att.isContested()
                                                        && "101114".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101114:end_combat")
                                .name("Living Manse: Burn to End Combat")
                                .use()
                                .assignable(isVampire())
                                .usable(allOf(
                                        hasActiveCombat(),
                                        inCombatStep(CombatStep.BEFORE_RANGE),
                                        hasCombatImpulse(),
                                        isCombatant()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                .map(subject.id()::equals)
                                                .orElse(false))
                                .evaluate((game, av) -> {
                                    av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    game.view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("101115")
                        .name("Living Wood Staff")
                        .type("Equipment")
                        .clan("Avenger")
                        .convictionCost("X")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isImbued(), hasClan("Avenger")))
                                .usable(isReadyAndUnlocked())));

        add(cards, local1111("101117"));

        add(cards, CardBuilder.create("101135")
                        .name("Lyndhurst Estate, New York")
                        .type("Equipment")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(3))));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "101168", "Mark V", 2, 4, DamageType.NORMAL, false, false, true, 1));

        add(cards, CardBuilder.create("101174")
                        .name("Martinelli's Ring")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentCardHelpers.meleeWeapon(
                        "101190", "Meat Cleaver", 1, 1, DamageType.NORMAL, false, false));

        add(cards, CardBuilder.create("101191")
                        .name("Meat Hook")
                        .type("Equipment")
                        .combatEffect(CombatEffectDefinition.builder("101191:press")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.builder("101191:strike", StrikeKind.WEAPON_STRIKE)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .bonusDamage(1)
                                                .damageType(DamageType.NORMAL)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                                    if (amount > 0) {
                                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                                .packetId(combat.nextDamageSequence())
                                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                                .sourceKind(DamageSourceKind.MINION)
                                                                .sourceEntityId(striker.id())
                                                                .sourceCardId("101191")
                                                                .damageType(DamageType.NORMAL)
                                                                .initialAmount(amount)
                                                                .build());
                                                    }
                                                    if (combat.range() == CombatRange.CLOSE
                                                            && source != null
                                                            && !source.isUsedInCombat("101191:press")) {
                                                        source.markUsedInCombat("101191:press");
                                                        CombatEffectView.builder(game)
                                                                .combatId(combat.id())
                                                                .definitionId("101191:press")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .usesRemaining(1)
                                                                .index(combat.nextEffectSequence())
                                                                .subjectId(striker.id())
                                                                .sourceCardId(source.id())
                                                                .cardId("101191")
                                                                .build();
                                                        combat.reconcile();
                                                    }
                                                })
                                                .build())
                                .weaponType(WeaponDefinition.WeaponType.MELEE)
                                .oncePerRound(true))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101191:destroy")
                                .name("Meat Hook: Destroy Weapon (1 Blood, First Strike)")
                                .combat(CombatEffectDefinition.builder("101191:destroy")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101191:destroy", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .firstStrike(true)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                        return;
                                                    }
                                                    UUID oppId = combat.opposingMinionId(striker.id());
                                                    source.optionalId(Attributes.SOURCE_CARD)
                                                            .filter(game::hasView)
                                                            .map(game::getView)
                                                            .filter(hook -> hook.isInPlay()
                                                                    && !hook.isContested()
                                                                    && oppId.equals(
                                                                            hook.optionalId(Attributes.ATTACHED_TO)
                                                                                    .orElse(null)))
                                                            .ifPresent(hook -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, hook);
                                                                combat.recordCombatLog("STRIKE", striker.id(),
                                                                        "Destroyed Meat Hook");
                                                            });
                                                })
                                                .build()))
                                .variableBloodCost((game, av) -> 1)
                                .assignable(vampireWith("pot"))
                                .usable(allOf(inCombatRange(CombatRange.CLOSE), canPayBlood(1)))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                        && c.range() == CombatRange.CLOSE
                                                        && c.isCombatant(subject.id())
                                                        && c.declaredStrike(subject.id()).isEmpty()
                                                        && provider.attachedToId()
                                                                .map(host -> c.opposingMinionId(subject.id()).equals(host))
                                                                .orElse(false))
                                                .isPresent())));

        add(cards, CardBuilder.create("101232")
                        .name("Mokol\u00e9 Blood")
                        .type("Equipment")
                        .clan("Ministry")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Ministry"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101240")
                        .name("Monocle of Clarity")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, mummysTongue("101252"));

        add(cards, CardBuilder.create("101287")
                        .name("Nightstick")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101289")
                        .name("Nkishi")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 4 of EquipmentCardsAtoR (18 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101328")
                        .name("Orb of Ulain")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, palatialEstate("101345"));

        add(cards, CardBuilder.create("101398")
                        .name("Phased Motion Detector")
                        .type("Equipment")
                        .electronic()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101400")
                        .name("Pier 13, Port of Baltimore")
                        .type("Equipment")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(2))));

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

        add(cards, CardBuilder.create("101427")
                        .name("Powder of Rigidity")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101596")
                        .name("Reliquary: Akunanse Remains")
                        .type("Equipment")
                        .clan("Akunanse")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Akunanse"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101597")
                        .name("Reliquary: Biague")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101598")
                        .name("Reliquary: Shango Remains")
                        .type("Equipment")
                        .clan("Banu Haqim")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(isReadyAndUnlocked())));

        add(cards, reliquaryTrinket("101599"));

        add(cards, CardBuilder.create("102359")
                        .name("Righteous Blade")
                        .type("Equipment")
                        .clan("Salubri")
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.meleeBonus(
                                                "102359:strike",
                                                1,
                                                DamageType.NORMAL,
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.MELEE)
                                .pressGrant(net.vekn.vtes.effects.combat.PressGrant.builder("102359:press")
                                        .direction(net.vekn.vtes.enums.PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(vampireOfClan("Salubri"))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102243")
                        .name("Ritual Goblet")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101643")
                        .name("Ritual Scalpel")
                        .type("Equipment")
                        .clan("Nagaraja")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Nagaraja"))
                                .usable(isReadyAndUnlocked())));

        add(cards, rowanRing("101655"));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "101656", "RPG Launcher", 2, 6, DamageType.NORMAL, false, false, true, 2));

        add(cards, CardBuilder.create("101658")
                        .name("Ruins of Ceoris")
                        .type("Equipment")
                        .clan("Tremere antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere antitribu"))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101660")
                        .name("Ruins of Villers Abbey, Belgium")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));
    }

private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

private static final String REACTION_TYPE = "Reaction";

/**
     * Builds {@code Agate Talisman} ({@code 100024}): max 1 per vampire; requires capacity 4+;
     * bearer may lock during polling before votes are cast to gain {@code +1} vote.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder agateTalisman(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Agate Talisman")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 0, null)))
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Agate Talisman: Lock for +1 Vote")
                        .use()
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null || !isReady().test(game, subject)
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && ref.castVotesFor() == 0
                                    && ref.castVotesAgainst() == 0;
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            ReferendumView ref = game.view().mandatoryCurrentReferendum();
                            if (ref != null) {
                                av.subject().ifPresent(bearer -> ref.addMinionBonusVotes(bearer.id(), 1));
                            }
                        }));
    }

private static List<UUID> ashHeapVampireIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id)
                .toList();
    }

private static CardBuilder baseVehicleBuilder(
            String id,
            String name,
            int poolCost,
            java.util.function.BiConsumer<Game, net.vekn.vtes.views.ActionView> onEquipAction) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle();
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        return builder.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, poolCost, 0, null);
                            if (onEquipAction != null) {
                                onEquipAction.accept(game, action);
                            }
                        }))
                .assignable(isMinion())
                .usable(allOf(
                        poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked(),
                        not(hasAttachedVehicle()))));
    }

/**
     * Builds {@code Baseball Bat} ({@code 100137}): melee weapon dealing {@code strength+1} damage;
     * do not replace until after the equip action, and if the equip action succeeds, unlock the
     * acting minion at the end of the turn.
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
        return EquipmentCardHelpers.baseEquipBuilder(id, "Blade of Bellona", 0, false, vampireOfClan("Salubri antitribu"), false, null)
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
     * Builds {@code Blood Tears of Kephran} ({@code 100212}): unique equipment; bearer may burn it
     * to prevent 2 damage in combat or gain 2 blood (capped at capacity).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodTearsOfKephran(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Blood Tears of Kephran", 0, true, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent")
                        .name("Blood Tears of Kephran: Burn to Prevent 2 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isPreventActionUsable(game, provider, subject, false, false)) {
                                return false;
                            }
                            return provider.attachedToId()
                                    .map(game::getView)
                                    .map(bearer -> isVampire().test(game, bearer))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            int remainingToPrevent = 2;
                            for (DamagePacket pkt : combat.pendingDamagePackets()) {
                                if (remainingToPrevent <= 0) {
                                    break;
                                }
                                if (pkt.remaining() > 0 && !pkt.unpreventable()
                                        && bearerId.equals(pkt.targetMinionId())) {
                                    int prevent = Math.min(remainingToPrevent, pkt.remaining());
                                    combat.applyExternalPrevention(pkt.packetId(), prevent);
                                    remainingToPrevent -= prevent;
                                }
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Blood Tears of Kephran: Burn to Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 2));
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

/**
     * Builds {@code Bomb} ({@code 100233}): {@code 5R} strike that also inflicts 5 damage on the
     * bearer and burns after use, plus a directed action to burn a location and burn the Bomb.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bomb(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(5)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(5)
                                .build());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(striker.id())
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(source != null ? source.id() : striker.id())
                            .sourceCardId(id)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(5)
                            .build());
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        BiPredicate<Game, View> isInPlayLocation = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isLocation).orElse(false);
        return EquipmentCardHelpers.baseEquipBuilder(id, "Bomb", 1, false, isMinion(), false, null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Bomb: Burn Location")
                        .action(ActionDefinition.builder()
                                .baseStealth(0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .map(game::getView)
                                            .filter(v -> isInPlayLocation.test(game, v))
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                    action.sourceCard()
                                            .or(() -> action.actingMinion().attachedViews().stream()
                                                    .filter(v -> v.isInPlay()
                                                            && !v.isContested()
                                                            && id.equals(v.optionalString(Attributes.CARD_ID)
                                                                    .orElse(null)))
                                                    .findFirst())
                                            .ifPresent(bombView -> StandardGameActions.burnPermanentToAshHeap(game, bombView));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.PERMANENT, EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isInPlayLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> isInPlayLocation.test(game, v))));
    }

/**
     * Builds {@code Camera Phone} ({@code 100287}): electronic equipment providing a directed
     * bleed action at {@code +1} bleed where no other equipment may increase the bleed amount.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cameraPhone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Camera Phone", 0, false, isMinion(), false, null)
                .electronic()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Camera Phone: Bleed (+1 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseBleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int otherEquipBleed = actor.attachedViews().stream()
                                            .filter(att -> att.isInPlay() && !att.isContested())
                                            .filter(att -> !id.equals(att.optionalString(Attributes.CARD_ID)
                                                    .orElse(null)))
                                            .filter(att -> att.optionalCard()
                                                    .map(c -> EquipmentCardHelpers.EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                                                    .orElse(false))
                                            .mapToInt(att -> equipmentBleedBonus(actor, att))
                                            .sum();
                                    if (otherEquipBleed > 0) {
                                        int current = action.optionalInteger(Attributes.BLEED_AMOUNT, 0);
                                        action.set(Attributes.BLEED_AMOUNT, current - otherEquipBleed);
                                    }
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

/**
     * Builds {@code Chalice of Kinship} ({@code 100319}): unique equipment requiring a ready
     * Priscus, Cardinal, or Regent; provides a {@code +1} stealth action to give each other ready
     * Sabbat vampire you control 1 blood from the blood bank.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chaliceOfKinship(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> titledReq = vampireWithTitle(Title.CARDINAL, Title.PRISCUS, Title.REGENT);
        return EquipmentCardHelpers.baseEquipBuilder(id, "Chalice of Kinship", 1, true, titledReq, false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Chalice of Kinship: +1 Blood to Other Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    UUID ctrlId = actor.controllerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> !v.id().equals(actor.id()))
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(titledReq)
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

/**
     * Builds {@code Changeling Skin Mask} ({@code 100325}): unique equipment granting superior
     * Obfuscate ({@code OBF}); bearer may burn it for {@code +2} intercept on the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder changelingSkinMask(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Changeling Skin Mask", 1, true, isMinion(), false, null)
                .attributeEffect(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Changeling Skin Mask: Burn for +2 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Changeling Skin Mask: +2 intercept")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction().isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

/**
     * Builds {@code Cooler} ({@code 100422}): cost 1 pool; put 4 blood counters on this card.
     * During your unlock phase, if the bearer is a ready vampire, you may move 1 blood from this
     * card to the bearer (once per unlock phase). Burn when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cooler(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Cooler", 1, 0, false, false, false, null, isMinion(),
                (game, action) -> action.sourceCard().ifPresent(c -> c.set(Attributes.BLOOD, 4)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Cooler: Move 1 Blood to Bearer")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.UNLOCK
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.isUsedThisTurn()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int counters = card.optionalInteger(Attributes.BLOOD, 0);
                            if (counters <= 0) {
                                return;
                            }
                            card.markUsedThisTurn();
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1));
                            int remaining = counters - 1;
                            card.set(Attributes.BLOOD, remaining);
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        })));
    }

/**
     * Builds {@code Dartmoor, England} ({@code 100499}): cost 2 blood, unique equipment-location.
     * Bearer gets {@code +1} stealth on any action requiring Animalism or Protean.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dartmoorEngland(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Dartmoor, England", 0, 2, true, true, false, null, isVampire(), null)
                .attributeEffect(
                        Attributes.STEALTH,
                        1,
                        host -> host != null && host.game().view().currentAction()
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .flatMap(ActionView::sourceCard)
                                .flatMap(View::optionalCard)
                                .map(c -> c.get(Disciplines.ANIMALISM) != null || c.get(Disciplines.PROTEAN) != null)
                                .orElse(false));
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

/**
     * Builds {@code Drum of Xipe Totec} ({@code 100591}): cost 2 pool, unique equipment; bearer
     * gets superior Celerity ({@code CEL}) and 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder drumOfXipeTotec(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Drum of Xipe Totec", 2, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.CELERITY, DisciplineLevel.SUPERIOR)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

/**
     * Builds {@code Enchanted Marionette} ({@code 100641}): unique Malkavian antitribu equipment
     * granting {@code +1} bleed and {@code +1} stealth during bleed actions.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder enchantedMarionette(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Enchanted Marionette", 3, true, vampireOfClan("Malkavian antitribu"), false, null)
                .clan("Malkavian antitribu")
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .attributeEffect(
                        Attributes.STEALTH,
                        1,
                        host -> host != null && host.game().view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .isPresent());
    }

private static int equipmentBleedBonus(View host, View equipment) {
        return equipment.optionalCard()
                .map(card -> card.attributeEffects().stream()
                        .filter(e -> Attributes.BLEED_AMOUNT.equals(e.attribute()))
                        .mapToInt(e -> {
                            try {
                                int after = Integer.parseInt(e.alter(host, Value.of("0")).value());
                                return Math.max(0, after);
                            } catch (NumberFormatException ignored) {
                                return 0;
                            }
                        })
                        .sum())
                .orElse(0);
    }

private static DamagePacket firstPreventablePacket(CombatView combat, UUID bearerId, boolean strikeDamageOnly) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && bearerId.equals(p.targetMinionId())
                        && (!strikeDamageOnly || p.sourceKind() == DamageSourceKind.MINION))
                .findFirst()
                .orElse(null);
    }

/**
     * Builds {@code Flak Jacket} ({@code 100739}): prevents 1 preventable damage each combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder flakJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Flak Jacket", 1, false, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_damage")
                        .name("Flak Jacket: Prevent 1 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isPreventActionUsable(game, provider, subject, true, false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            DamagePacket pkt = firstPreventablePacket(combat, bearerId, false);
                            if (pkt != null) {
                                combat.markCombatUsedAction(provider.id() + ":prevent");
                                combat.applyExternalPrevention(pkt.packetId(), 1);
                            }
                        })));
    }

/**
     * Builds {@code Guarded Rubrics} ({@code 100865}): cost 1 pool, unique equipment requiring a
     * ready Black Hand vampire; bearer may bleed at {@code +2} bleed as a D action costing 1 blood;
     * while bearer is ready, Gehenna cards cost 1 additional pool to play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder guardedRubrics(String id) {
        BiPredicate<Game, View> blackHandVamp = allOf(isVampire(), isBlackHand());
        return EquipmentCardHelpers.baseEquipBuilder(id, "Guarded Rubrics", 1, 0, true, false, false, null, blackHandVamp, null)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null
                            || !Boolean.parseBoolean(ctx.card().get(Card.GEHENNA))) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasReadyBearer = ctx.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .anyMatch(eq -> eq.attachedToId()
                                    .flatMap(bid -> LibraryCardSupport.findView_ActionWave14(ctx.game(), bid))
                                    .filter(b -> isReady().test(ctx.game(), b))
                                    .isPresent());
                    return hasReadyBearer ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Guarded Rubrics: Bleed (+2 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    LibraryCardSupport.payActionBloodCost(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)));
    }

/**
     * Builds {@code Hand of Conrad} ({@code 100882}): cost 1 pool, unique equipment; bearer gets
     * superior Potence ({@code POT}) and may move a vampire from controller's ash heap to
     * uncontrolled region as an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder handOfConrad(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Hand of Conrad", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.POTENCE, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_vampire")
                        .name("Hand of Conrad: Move Vampire from Ash Heap to Uncontrolled")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                        .ifPresent(vamp -> {
                                            vamp.set(Attributes.BLOOD, 0);
                                            vamp.set(Attributes.LOCKED, false);
                                            vamp.moveTo(Region.UNCONTROLLED);
                                            action.actingPlayer().reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && !ashHeapVampireIds(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds {@code Hawg} ({@code 100898}): vehicle granting an optional press each combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hawg(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Hawg", 0, null)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

/**
     * Builds {@code Helicopter} ({@code 100909}): vehicle that locks when equipped; after resolving
     * a successful action, bearer may lock Helicopter to unlock.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder helicopter(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Helicopter", 3, (game, action) -> action.sourceCard()
                .ifPresent(card -> card.set(Attributes.LOCKED, true)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Helicopter: Lock to Unlock After Successful Action")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Inveraray, Scotland} ({@code 101002}): cost 1 blood, unique equipment-location.
     * Bearer may move 1 blood to this card as an action (max 3 blood); bearer gets {@code +X} bleed
     * where X is the blood on this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inverarayScotland(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Inveraray, Scotland", 0, 1, true, true, false, null, isVampire(), null)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null) {
                            return current;
                        }
                        int bonus = host.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                .sum();
                        if (bonus <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + bonus), "Inveraray, Scotland (+" + bonus + " bleed)");
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Inveraray, Scotland: Move 1 Blood to Location")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.attachedViews().stream()
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(loc -> {
                                            int current = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (current < 3 && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(actor, 1);
                                                loc.set(Attributes.BLOOD, current + 1);
                                            }
                                        });
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) < 3));
    }

/**
     * Builds {@code IR Goggles} ({@code 101007}): electronic equipment granting 1 optional maneuver
     * each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder irGoggles(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "IR Goggles", 0, 0, false, false, false, null, isMinion(), null)
                .electronic()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

private static boolean isPreventActionUsable(
            Game game, View provider, View subject, boolean oncePerCombat, boolean strikeDamageOnly) {
        if (game == null || provider == null || !provider.isInPlay() || provider.isContested()
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        UUID bearerId = provider.attachedToId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (bearerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return false;
        }
        if (oncePerCombat && combat.hasCombatUsedAction(provider.id() + ":prevent")) {
            return false;
        }
        return firstPreventablePacket(combat, bearerId, strikeDamageOnly) != null;
    }

/**
     * Builds {@code Karavalanisha Vrana} ({@code 101033}): cost 2 pool, unique Ravnos equipment.
     * Bearer may add 2 blood to a younger Ravnos in controller's uncontrolled region as a +1 stealth
     * action costing 1 blood; cards requiring Chimerstry cost this Ravnos 1 fewer blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder karavalanishaVrana(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Karavalanisha Vrana", 2, 0, true, false, false, "Ravnos",
                vampireOfClan("Ravnos"), null)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View payer = ctx.payingMinion();
                    if (!hasClan("Ravnos").test(ctx.game(), payer)
                            || ctx.card().get(Disciplines.CHIMERSTRY) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean bears = payer.attachedViews().stream()
                            .anyMatch(a -> a.isInPlay() && !a.isContested()
                                    && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)));
                    return bears ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Karavalanisha Vrana: Add 2 Blood to Younger Uncontrolled Ravnos")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    LibraryCardSupport.payActionBloodCost(action, 1);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                            .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                    unc.optionalInteger(Attributes.BLOOD, 0) + 2));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> LibraryCardSupport.youngerUncontrolledClanIds(av.game(), av.subject().orElse(null), "Ravnos"))
                                .build())
                        .assignable(vampireOfClan("Ravnos"))
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && !LibraryCardSupport.youngerUncontrolledClanIds(game, subject, "Ravnos").isEmpty()));
    }

/**
     * Builds {@code Kduva's Mask} ({@code 101037}): cost 2 pool, unique equipment requiring a ready
     * Laibon. Grants {@code +1} bleed and {@code +2} votes; reaction cards requiring Auspex cost
     * 1 additional blood while bearer is acting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kduvasMask(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Kduva's Mask", 2, 0, true, false, false, null,
                vampireOfSect(Sect.LAIBON), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .attributeEffect(Attributes.VOTES, 2,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (!REACTION_TYPE.equalsIgnoreCase(ctx.card().get(Card.TYPE))
                            || ctx.card().get(Disciplines.AUSPEX) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean actingHasMask = ctx.game().view().currentAction()
                            .map(ActionView::actingMinion)
                            .filter(actor -> hasSect(Sect.LAIBON).test(ctx.game(), actor))
                            .filter(actor -> actor.attachedViews().stream()
                                    .anyMatch(a -> a.isInPlay() && !a.isContested()
                                            && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null))))
                            .isPresent();
                    return actingHasMask ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                });
    }

/**
     * Builds {@code Kpist m/45} ({@code 101065}): 1R gun with an optional maneuver each combat and
     * a self-restricted limited additional strike when striking with this gun.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kpistM45(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Kpist m/45", 3, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL, EquipmentCardHelpers.BOTH_RANGES, false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .limitedAdditionalStrikeWithSelf(true)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

/**
     * Builds {@code Lambreta} ({@code 102384}): vehicle; while bearer is acting, lock Lambreta to
     * give a blocking minion {@code -1} intercept for the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lambreta(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Lambreta", 0, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":minus_intercept")
                        .name("Lambreta: Lock for -1 Intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, -1, "Lambreta: -1 intercept")))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Learjet} ({@code 101080}): vehicle costing 1 pool (max 1 vehicle per minion);
     * each time you draw to replace a card this minion played as an acting minion, you may draw an
     * additional card (and discard down to hand size afterward).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder learjet(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Learjet", 1, null)
                .trigger(TriggerDefinitionBuilder.create(id + ":acting_replace_extra_draw")
                        .name("Learjet: Unlock Extra Draw After Acting Minion Replaces Card")
                        .onCardPutInHand()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .ifPresent(learjet -> {
                                    UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                                    UUID playingMinionId = context.playingMinionId().orElse(null);
                                    if (drawingPlayerId == null || playingMinionId == null
                                            || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                            || !drawingPlayerId.equals(learjet.controllerId())
                                            || !learjet.attachedToId().filter(playingMinionId::equals).isPresent()) {
                                        return;
                                    }
                                    boolean isActingMinion = game.view().currentAction()
                                            .map(a -> playingMinionId.equals(a.actingMinionId()))
                                            .orElse(false);
                                    if (isActingMinion) {
                                        learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":extra_draw")
                        .name("Learjet: Draw 1 Additional Card (Discard Down)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && provider.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)
                                && subject instanceof net.vekn.vtes.views.PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(learjet -> {
                            learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                            net.vekn.vtes.views.PlayerView player = av.controller()
                                    .as(net.vekn.vtes.views.PlayerView.class);
                            player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                        })));
    }

/**
     * Builds {@code Leather Jacket} ({@code 101081}): max 1 per minion; unlocks bearer at end of
     * turn if equipped successfully; bearer may burn it to prevent all damage from opposing strike.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder leatherJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Leather Jacket")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                    action.actingMinion().set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_strike")
                        .name("Leather Jacket: Burn to Prevent All Strike Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isPreventActionUsable(game, provider, subject, false, true))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            DamagePacket pkt = firstPreventablePacket(combat, bearerId, true);
                            if (pkt != null) {
                                combat.applyExternalPrevention(pkt.packetId(), pkt.remaining());
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                        })));
    }

/**
     * Builds {@code Local 1111} ({@code 101117}): cost 2 blood, unique equipment-location requiring
     * a ready Sabbat vampire. Bearer may move 2 blood from the blood bank to any other ready Sabbat
     * vampire as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder local1111(String id) {
        BiPredicate<View, View> otherReadySabbat = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v);
        return EquipmentCardHelpers.baseEquipBuilder(id, "Local 1111", 0, 2, true, true, false, null,
                vampireOfSect(Sect.SABBAT), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Local 1111: Add 2 Blood to Another Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 2))))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(otherReadySabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && LibraryCardSupport.existsActorScopedView(otherReadySabbat).test(game, subject)));
    }

/**
     * Builds {@code Mummy's Tongue} ({@code 101252}): cost 1 pool, unique Ministry equipment.
     * Bearer can burn this card during controller's master phase to lock any ready vampire; that
     * vampire does not unlock as normal during their next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mummysTongue(String id) {
        BiPredicate<Game, View> anyReadyVampire = allOf(isVampire(), isReady());
        return EquipmentCardHelpers.baseEquipBuilder(id, "Mummy's Tongue", 1, 0, true, false, false, "Ministry",
                vampireOfClan("Ministry"), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("Mummy's Tongue: Burn to Lock Vampire (Skip Next Unlock)")
                        .use()
                        .argument(LibraryCardSupport.inPlayMinionArgument(anyReadyVampire))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.MASTER
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && existsViewMatching(anyReadyVampire).test(game, subject))
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(game, tid))
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, true);
                                        target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

/**
     * Builds {@code Palatial Estate} ({@code 101345}): cost 2 blood, unique equipment-location.
     * During your master phase, the vampire with this location gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder palatialEstate(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Palatial Estate", 0, 2, true, true, false, null, isVampire(), null)
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":master_blood")
                        .name("Palatial Estate: Gain 1 Blood in Master Phase")
                        .onPhaseBegin(Phase.MASTER)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .flatMap(View::attachedToId)
                                .flatMap(bid -> LibraryCardSupport.findView_ActionWave14(game, bid))
                                .filter(b -> isVampire().test(game, b) && isReady().test(game, b))
                                .ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1))));
    }

/**
     * Builds {@code Reliquary: Trinket} ({@code 101599}): cost 1 pool, max 1 per minion.
     * If bearer is a ready Laibon, controller gets {@code +1} hand size; bearer may discard up to
     * 3 cards from hand as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reliquaryTrinket(String id) {
        return CardBuilder.create(id)
                .name("Reliquary: Trinket")
                .type(LibraryCardSupport.EQUIPMENT_TYPE)
                .poolCost(1)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.HAND_SIZE,
                        1,
                        "Reliquary: Trinket (+1 hand size)",
                        host -> host != null && isReady().test(host.game(), host)
                                && hasSect(Sect.LAIBON).test(host.game(), host)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Reliquary: Trinket: Discard Up to 3 Cards")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    for (UUID cardId : LibraryCardSupport.parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                        LibraryCardSupport.findView_ActionWave14(game, cardId)
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                        && ctrl.id().equals(c.controllerId()))
                                                .ifPresent(c -> c.moveTo(Region.ASH_HEAP));
                                    }
                                    ctrl.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && !game.view().player(subject.controllerId()).hand().isEmpty()));
    }

/**
     * Builds {@code Rowan Ring} ({@code 101655}): unique melee weapon whose strike sends the
     * opposing vampire to torpor, transfers the card to that vampire, and prevents them from
     * unlocking normally while in torpor.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rowanRing(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = game.getView(oppId);
                    if (opp == null || !isVampire().test(game, opp)) {
                        return;
                    }
                    combat.recordPendingRegionChange(
                            new PendingRegionChange(opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    if (source != null) {
                        striker.detachView(source);
                        source.set(Attributes.CONTROLLER, opp.controllerId());
                        opp.attachView(source);
                        game.reconcile();
                    }
                })
                .build();
        return EquipmentCardHelpers.baseEquipBuilder(id, "Rowan Ring", 1, true, isMinion(), false, null)
                .attributeEffect(Attributes.NO_UNLOCK_IN_TORPOR, 1)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE));
    }
}
