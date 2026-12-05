package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionState;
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
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Equipment library cards.
 */
final class StandardCardsEquipment {

    private static final Set<String> GRAPPLE_OR_AIM_CARD_IDS = Set.of(
            "102373", "100850", "100959", "101209", "101771",
            "101938", "101939", "101940", "101941", "101942");

    private StandardCardsEquipment() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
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
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 2, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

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
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100024")
                .name("Agate Talisman")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100045")
                .name("Ambulance")
                .type("Equipment")
                .vehicle()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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

        add(cards, CardBuilder.create("100130")
                .name("Bang Nakh \u2014 Tiger's Claws")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100133")
                .name("Banshee Ironwail")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100137")
                .name("Baseball Bat")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100139")
                .name("Bastard Sword")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100152")
                .name("Beretta 9mm")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100166")
                .name("Black Gloves")
                .type("Equipment")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("100175")
                .name("Blade of Bellona")
                .type("Equipment")
                .clan("Salubri antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(isReadyAndUnlocked())));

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

        add(cards, CardBuilder.create("100212")
                .name("Blood Tears of Kephran")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100223")
                .name("Bloodstone")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100226")
                .name("Blow Torch")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100229")
                .name("Body Bag")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100233")
                .name("Bomb")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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
                        .usable(readyWithPool(1)))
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
                                    && bearerId.equals(action.blockingMinionId().orElse(null));
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (bearerId == null || action == null) {
                                return;
                            }
                            View bearer = game.getView(bearerId);
                            if (canPayBlood(1).test(game, bearer)) {
                                StandardGameActions.payBlood(bearer, 1);
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            }
                        }))));

        add(cards, CardBuilder.create("100246")
                .name("Brass Knuckles")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100267")
                .name("Bundi")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100287")
                .name("Camera Phone")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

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

        add(cards, CardBuilder.create("100317")
                .name("Chainsaw")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100319")
                .name("Chalice of Kinship")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWithTitle(Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100325")
                .name("Changeling Skin Mask")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create("100374:bleed")
                        .name("Codex of the Edenic Groundskeepers: Bleed (1 Blood)")
                        .action(ActionDefinition.builder("100374:bleed")
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(m -> StandardGameActions.payBlood(m, 1));
                                    StandardGameActions.bleedActionDefinition().resolve(game, action);
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(readyWithBlood(1))
                        .usable(providerAttachedToSubject())));

        add(cards, CardBuilder.create("100379")
                .name("Combat Shotgun")
                .type("Equipment")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("100394")
                .name("Concoction of Vitality")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100422")
                .name("Cooler")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100487")
                .name("Dagger")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100499")
                .name("Dartmoor, England")
                .type("Equipment")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100516")
                .name("Deer Rifle")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100520")
                .name("Delivery Truck")
                .type("Equipment")
                .vehicle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100529")
                .name("Desert Eagle")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100591")
                .name("Drum of Xipe Totec")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100627")
                .name("Elixir of Distillation")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100641")
                .name("Enchanted Marionette")
                .type("Equipment")
                .clan("Malkavian antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Malkavian antitribu"))
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("102238")
                .name("Enhanced Coagulant")
                .type("Equipment")
                .subtype("Weapon")
                .poolCost(1)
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
                        .usable(readyWithPool(1))));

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
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 2, 0, null)))
                        .assignable(vampireOfClan("Tzimisce"))
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100739")
                .name("Flak Jacket")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100742")
                .name("Flamethrower")
                .type("Equipment")
                .poolCost(4)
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
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100811")
                .name("Gas-Powered Chainsaw")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100847")
                .name("Gran Madre di Dio, Italy")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100857")
                .name("Grenade")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100865")
                .name("Guarded Rubrics")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100882")
                .name("Hand of Conrad")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100898")
                .name("Hawg")
                .type("Equipment")
                .vehicle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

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
                        .usable(readyWithPool(1)))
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
                        .argument(net.vekn.vtes.effects.NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> Math.min(3, av.game().view().player(av.controllerId()).library().size()))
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

        add(cards, CardBuilder.create("100909")
                .name("Helicopter")
                .type("Equipment")
                .vehicle()
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("100930")
                .name("Highway Haven: RV")
                .type("Equipment")
                .vehicle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101007")
                .name("IR Goggles")
                .type("Equipment")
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
                        .usable(readyWithPool(1))));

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

        add(cards, CardBuilder.create("101002")
                .name("Inveraray, Scotland")
                .type("Equipment")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101014")
                .name("Ivory Bow")
                .type("Equipment")
                .poolCost(1)
                .unique()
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
                        .usable(readyWithPool(1))));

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
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 2, 0, null)))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101033")
                .name("Karavalanisha Vrana")
                .type("Equipment")
                .clan("Ravnos")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101035")
                .name("Kaymakli Fragment")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101037")
                .name("Kduva's Mask")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101039")
                .name("Kerrie")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(readyWithPool(1))));
    }

    private static void registerPart3(Map<String, Card> cards) {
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
                            CombatView combat = game.view().currentCombat().orElse(null);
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

        add(cards, CardBuilder.create("101065")
                .name("Kpist m/45")
                .type("Equipment")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("101073")
                .name("Laptop Computer")
                .type("Equipment")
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

        add(cards, CardBuilder.create("101080")
                .name("Learjet")
                .type("Equipment")
                .vehicle()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101081")
                .name("Leather Jacket")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101106")
                .name("Light Intensifying Goggles")
                .type("Equipment")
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

        add(cards, CardBuilder.create("101117")
                .name("Local 1111")
                .type("Equipment")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101135")
                .name("Lyndhurst Estate, New York")
                .type("Equipment")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(3))));

        add(cards, CardBuilder.create("101168")
                .name("Mark V")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101174")
                .name("Martinelli's Ring")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101190")
                .name("Meat Cleaver")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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

        add(cards, CardBuilder.create("101252")
                .name("Mummy's Tongue")
                .type("Equipment")
                .clan("Ministry")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Ministry"))
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101287")
                .name("Nightstick")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101289")
                .name("Nkishi")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101328")
                .name("Orb of Ulain")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101345")
                .name("Palatial Estate")
                .type("Equipment")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101398")
                .name("Phased Motion Detector")
                .type("Equipment")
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

        add(cards, CardBuilder.create("101656")
                .name("RPG Launcher")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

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

        add(cards, CardBuilder.create("101599")
                .name("Reliquary: Trinket")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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
                        .pressGrant(net.vekn.vtes.effects.PressGrant.builder("102359:press")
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
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101643")
                .name("Ritual Scalpel")
                .type("Equipment")
                .clan("Nagaraja")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Nagaraja"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101655")
                .name("Rowan Ring")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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

        add(cards, CardBuilder.create("101670")
                .name("Sacr\u00e9-C\u0153ur Cathedral, France")
                .type("Equipment")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101676")
                .name("San Lorenzo de El Escorial, Spain")
                .type("Equipment")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101677")
                .name("San Nicol\u00e1s de los Servitas")
                .type("Equipment")
                .clan("Lasombra")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Lasombra"))
                        .usable(readyWithBlood(2))));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101682")
                .name("Saturday-Night Special")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101685")
                .name("Sawed-Off Shotgun")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101703")
                .name("Seal of Veddartha")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasMinCapacity(6)))
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101715")
                .name("Sengir Dagger")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101732")
                .name("Shaal Fragment")
                .type("Equipment")
                .clan("Harbinger of Skulls")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101733")
                .name("Shackles of Enkidu")
                .type("Equipment")
                .clan("Gangrel")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Gangrel"))
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101767")
                .name("Shilmulo Tarot")
                .type("Equipment")
                .clan("Ravnos")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                    View equipment = action.sourceCard().orElse(null);
                                    if (equipment != null && equipment.isInPlay()) {
                                        PlayerView ctrl = game.getView(equipment.controllerId(), PlayerView.class);
                                        for (CardView card : ctrl.library().stream().limit(2).toList()) {
                                            card.moveTo(Region.REMOVED);
                                            card.set(Attributes.ATTACHED_TO, equipment.id());
                                        }
                                        game.reconcile();
                                    }
                                }))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create("101767:store")
                        .name("Shilmulo Tarot: Store Top Library Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().phase() == Phase.UNLOCK
                                && subject.id().equals(game.view().activePlayerId())
                                && provider.optionalInteger(Attributes.SHILMULO_TAROT_STORED_ROUND, -1)
                                        != game.view().optionalInteger(Attributes.ROUND, 1)
                                && !game.getView(provider.controllerId(), PlayerView.class).library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(equipment -> {
                            int round = game.view().optionalInteger(Attributes.ROUND, 1);
                            equipment.set(Attributes.SHILMULO_TAROT_STORED_ROUND, round);
                            PlayerView ctrl = game.getView(equipment.controllerId(), PlayerView.class);
                            ctrl.library().stream().findFirst().ifPresent(card -> {
                                card.moveTo(Region.REMOVED);
                                card.set(Attributes.ATTACHED_TO, equipment.id());
                            });
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create("101767:draw")
                        .name("Shilmulo Tarot: Draw Stored Card")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.provider()
                                        .map(eq -> eq.attachedViews().stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !provider.attachedViews().isEmpty()
                                && provider.attachedTo()
                                        .filter(bearer -> bearer.region() == Region.READY
                                                && hasClan("Ravnos").test(game, bearer))
                                        .isPresent())
                        .evaluate((game, av) -> {
                            UUID targetId = av.mandatoryId(Attributes.TARGET_CARD);
                            View target = game.getView(targetId);
                            if (target instanceof CardView cv) {
                                cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                cv.moveTo(Region.HAND);
                                game.reconcile();
                            }
                        })));

        add(cards, CardBuilder.create("101785")
                .name("Sire's Index Finger")
                .type("Equipment")
                .unique()
                .frenzyImmune()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101814")
                .name("Smoke Grenade")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101816")
                .name("Sniper Rifle")
                .type("Equipment")
                .subtype("Weapon")
                .poolCost(2)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "101816:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.LONG),
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 2, 0, null)))
                        .assignable(isMinion())
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("101816:set_long_range")
                        .name("Sniper Rifle: Set Range to Long")
                        .combat()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay() || provider.isContested()) {
                                return false;
                            }
                            if (!provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null
                                    || combat.round() != 1
                                    || combat.step() != CombatStep.BEFORE_RANGE
                                    || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)
                                    || !combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                    || !subject.id().equals(combat.defendingMinionId())) {
                                return false;
                            }
                            if (!combat.impulsePlayerId().map(subject.controllerId()::equals).orElse(false)) {
                                return false;
                            }
                            String eligible = combat.optionalString(Attributes.SNIPER_RIFLE_ELIGIBLE).orElse("");
                            return java.util.Arrays.stream(eligible.split(","))
                                    .map(String::trim)
                                    .anyMatch(provider.id().toString()::equals);
                        })
                        .evaluate((game, av) -> game.view().currentCombat().ifPresent(combat -> {
                            UUID minionId = av.subjectId().orElseThrow();
                            combat.setRangeBeforeDetermine(minionId, CombatRange.LONG, av.providerId().orElse(null));
                        }))));

        add(cards, CardBuilder.create("101832")
                .name("Soul Gem of Etrius")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101846")
                .name("Spike-Thrower")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101856")
                .name("Sport Bike")
                .type("Equipment")
                .vehicle()
                .poolCost(1)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), notHasAttachedCard("101856")))));

        add(cards, CardBuilder.create("101860")
                .name("Starshell Grenade Launcher")
                .type("Equipment")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101872")
                .name("Stolen Police Cruiser")
                .type("Equipment")
                .vehicle()
                .subtype("Vehicle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.optionalCard()
                                                .map(c -> "Vehicle".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                                .orElse(false)))))
                .providedGameAction(GameActionDefinitionBuilder.create("101872:burn")
                        .name("Stolen Police Cruiser: Burn Vehicle")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .variablePoolCost((game, action) -> 1)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                        .ifPresent(cruiser -> {
                                            net.vekn.vtes.views.View host = cruiser.attachedToId()
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, cruiser);
                                            if (host != null && host.isInPlay()
                                                    && hasSect(Sect.ANARCH).test(game, host)) {
                                                host.set(Attributes.LOCKED, true);
                                                host.set(Attributes.STUN_COUNTERS,
                                                        host.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(readyWithPool(1))
                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("101891")
                .name("Submachine Gun")
                .type("Equipment")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(4))));

        add(cards, CardBuilder.create("101919")
                .name("Sword of Judgment")
                .type("Equipment")
                .clan("Brujah antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("101920")
                .name("Sword of Nuln")
                .type("Equipment")
                .clan("Tremere")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Tremere"))
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101922")
                .name("Sword of Troile")
                .type("Equipment")
                .clan("Brujah")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Brujah"))
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("102261")
                .name("Sword of the Archangel")
                .type("Equipment")
                .clan("Salubri")
                .poolCost(2)
                .unique()
                .weapon(WeaponDefinition.builder(
                        StrikeDefinition.builder("102261:strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CombatRange.CLOSE)
                                .bonusDamage(1)
                                .damageType(DamageType.AGGRAVATED)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                    if (amount <= 0) {
                                        return;
                                    }
                                    combat.set(Attributes.SWORD_ARCHANGEL_STRUCK_BY, striker.id());
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                            .sourceKind(DamageSourceKind.MINION)
                                            .sourceEntityId(striker.id())
                                            .sourceCardId("102261")
                                            .damageType(DamageType.AGGRAVATED)
                                            .initialAmount(amount)
                                            .build());
                                })
                                .build())
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 2, 0, null)))
                        .assignable(vampireOfClan("Salubri"))
                        .usable(readyWithPool(2)))
                .providedGameAction(GameActionDefinitionBuilder.create("102261:cancel_grapple_or_aim")
                        .name("Sword of the Archangel: Cancel Grapple or Aim Card")
                        .use()
                        .assignable(vampireOfClan("Salubri"))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                    || !canPayBlood(1).test(game, subject)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())
                                    || provider.isUsedInCombat("cancel")) {
                                return false;
                            }
                            GameActionView currentGa = game.view().currentGameAction().orElse(null);
                            if (currentGa == null) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            if (!oppId.equals(currentGa.subjectId().orElse(null))) {
                                return false;
                            }
                            String playedCardId = currentGa.provider()
                                    .flatMap(p -> p.optionalString(Attributes.CARD_ID))
                                    .orElse(null);
                            return playedCardId != null && GRAPPLE_OR_AIM_CARD_IDS.contains(playedCardId);
                        })
                        .evaluate((game, actionView) -> {
                            actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            actionView.provider().ifPresent(p -> p.markUsedInCombat("cancel"));
                            actionView.cancelParent();
                        })));

        add(cards, CardBuilder.create("101931")
                .name("Talbot's Chainsaw")
                .type("Equipment")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("101932")
                .name("Talith")
                .type("Equipment")
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101936")
                .name("Tapestry of Blood")
                .type("Equipment")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(readyWithBlood(1))));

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

        add(cards, CardBuilder.create("100239")
                .name("The Book of Going Forth by Night")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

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

        add(cards, CardBuilder.create("101681")
                .name("The Sargon Fragment")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101781")
                .name("The Signet of King Saul")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101962")
                .name("The Textbook Damnation")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101985")
                .name("Tinglestripe")
                .type("Equipment")
                .disciplines("myt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWith("myt"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102015")
                .name("Treasured Samadji")
                .type("Equipment")
                .clan("Ravnos")
                .poolCost(1)
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 0, null)))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create("102015:dodge")
                        .name("Treasured Samadji: Strike: Dodge")
                        .use()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null
                                    || !subject.id().equals(provider.attachedToId().orElse(null))) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null
                                    && combat.isCombatant(subject.id())
                                    && combat.step() == CombatStep.CHOOSE_STRIKES
                                    && java.util.Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    && combat.declaredStrike(subject.id()).isEmpty()
                                    && !provider.isUsedInCombat("dodge");
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider ->
                                game.view().currentCombat().ifPresent(combat -> {
                                    provider.markUsedInCombat("dodge");
                                    combat.chooseStrike(
                                            av.controllerId(), StrikeKind.DODGE, null, provider.id(), null, false,
                                            false);
                                })))));

        add(cards, CardBuilder.create("102078")
                .name("Unlicensed Taxicab")
                .type("Equipment")
                .vehicle()
                .subtype("Vehicle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.optionalCard()
                                                .map(c -> "Vehicle".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                                .orElse(false))))));

        add(cards, CardBuilder.create("102102")
                .name("Veneficorum Artum Sanguis")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102114")
                .name("Vial of Elder Vitae")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102115")
                .name("Vial of Garou Blood")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102162")
                .name("Waxen Poetica")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102170")
                .name("Weirding Stone")
                .type("Equipment")
                .clan("Tzimisce")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Tzimisce"))
                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102179")
                .name("White Phosphorus Grenade")
                .type("Equipment")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(readyWithPool(1))));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102184")
                .name("Winchester Mansion")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102192")
                .name("Wooden Stake")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102196")
                .name("Writ of Acceptance")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102203")
                .name("Zaire River Ferry")
                .type("Equipment")
                .clan("Lasombra")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Lasombra"))
                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102384")
                .name("Lambreta")
                .type("Equipment")
                .vehicle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102391")
                .name("Vial of Zapathasura's Vitae")
                .type("Equipment")
                .clan("Ravnos")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(readyWithPool(1))));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
