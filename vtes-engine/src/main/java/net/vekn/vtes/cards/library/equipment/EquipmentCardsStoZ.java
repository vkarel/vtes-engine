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
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Equipment library card registrations (43 cards, alphabetical).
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

        add(cards, theSargonFragment("101681"));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "101682", "Saturday-Night Special", 1, 1, DamageType.NORMAL, true, false, false, 1));

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "101685", "Sawed-Off Shotgun", 2, 3, DamageType.NORMAL, false, true, false, 1));

        add(cards, CardBuilder.create("101703")
                        .name("Seal of Veddartha")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                .usable(readyWithPool(1))));

        add(cards, EquipmentCardHelpers.meleeWeapon(
                        "101715", "Sengir Dagger", 2, 0, DamageType.AGGRAVATED, true, false));

        add(cards, shaalFragment("101732"));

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
                                .name("Shilmulo Tarot: Draw Stored Card (or Library)")
                                .use()
                                .optionalLibraryDrawSource()
                                .drawReplacementSelfDeclinable(true)
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .selections(0, 1)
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
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    java.util.Optional<UUID> targetOpt = av.optionalId(Attributes.TARGET_CARD);
                                    if (targetOpt.isPresent() && game.hasView(targetOpt.get())) {
                                        View target = game.getView(targetOpt.get());
                                        if (target instanceof CardView cv) {
                                            cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                            cv.set(Attributes.INDEX, player.hand().size());
                                            cv.moveTo(Region.HAND);
                                            game.reconcile();
                                            return;
                                        }
                                    }
                                    StandardGameActions.declineCurrentDrawReplacement(player, av);
                                })));

        add(cards, CardBuilder.create("101781")
                        .name("The Signet of King Saul")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, smokeGrenade("101814"));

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
                                .evaluate((game, av) -> {
    CombatView combat = game.view().mandatoryCurrentCombat();
                                    UUID minionId = av.subjectId().orElseThrow();
                                    combat.setRangeBeforeDetermine(minionId, CombatRange.LONG, av.providerId().orElse(null));
                                })));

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
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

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
                        .actionModifier(LibraryActionModifiers.stolenPoliceCruiserModifier())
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
                                                            .map(game::getView)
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

        add(cards, EquipmentCardHelpers.rangedWeapon(
                        "101891", "Submachine Gun", 4, 3, DamageType.NORMAL, true, false, false, 1));

        add(cards, swordOfJudgment("101919"));

        add(cards, CardBuilder.create("101920")
                        .name("Sword of Nuln")
                        .type("Equipment")
                        .clan("Tremere")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere"))
                                .usable(readyWithPool(1))));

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
                                    return currentGa.provider()
                                            .flatMap(View::optionalCard)
                                            .map(c -> c.isGrapple() || c.isAim())
                                            .orElse(false);
                                })
                                .evaluate((game, actionView) -> {
                                    actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    actionView.provider().ifPresent(p -> p.markUsedInCombat("cancel"));
                                    actionView.cancelParent();
                                })));

        add(cards, CardBuilder.create("101922")
                        .name("Sword of Troile")
                        .type("Equipment")
                        .clan("Brujah")
                        .poolCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Brujah"))
                                .usable(readyWithPool(3))));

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

        add(cards, CardBuilder.create("101962")
                        .name("The Textbook Damnation")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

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
                                        {
                                            CombatView combat = game.view().mandatoryCurrentCombat();
                                            provider.markUsedInCombat("dodge");
                                            combat.chooseStrike(
                                                    av.controllerId(), StrikeKind.DODGE, null, provider.id(), null, false,
                                                    false);
                                        }))));

        add(cards, CardBuilder.create("102078")
                        .name("Unlicensed Taxicab")
                        .type("Equipment")
                        .vehicle()
                        .subtype("Vehicle")
                        .actionModifier(LibraryActionModifiers.attachedHuntOrRecruitOrEmployStealth(1))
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

        add(cards, veneficorumArtumSanguis("102102"));

        add(cards, CardBuilder.create("102114")
                        .name("Vial of Elder Vitae")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, vialOfGarouBlood("102115"));
    }

    /**
     * Registers part 2 of EquipmentCardsStoZ (8 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102391")
                        .name("Vial of Zapathasura's Vitae")
                        .type("Equipment")
                        .clan("Ravnos")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("102162")
                        .name("Waxen Poetica")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102170")
                        .name("Weirding Stone")
                        .type("Equipment")
                        .clan("Tzimisce")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(readyWithBlood(1))));

        add(cards, EquipmentCardHelpers.grenadeWeapon(
                        "102179", "White Phosphorus Grenade", 1, 2, DamageType.AGGRAVATED, 1, DamageType.AGGRAVATED));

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

        add(cards, writOfAcceptance("102196"));

        add(cards, CardBuilder.create("102203")
                        .name("Zaire River Ferry")
                        .type("Equipment")
                        .clan("Lasombra")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(readyWithBlood(2))));
    }

/**
     * Builds {@code Shaal Fragment} ({@code 101732}): unique Harbinger of Skulls equipment with
     * burn option; {@code +2} hand size; any vampire can steal this equipment as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shaalFragment(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Shaal Fragment", 0, 0, true, false, true, "Harbinger of Skulls",
                vampireOfClan("Harbinger of Skulls"), null)
                .attributeEffect(Attributes.HAND_SIZE, 2)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Shaal Fragment: Steal Equipment")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(eq -> LibraryCardSupport.transferEquipmentOrRetainer(game, eq, actor));
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && !provider.attachedToId().map(subject.id()::equals).orElse(false)));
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

/**
     * Builds {@code Sword of Judgment} ({@code 101919}): unique Brujah antitribu melee weapon
     * dealing {@code strength+1} damage and granting 1 optional limited additional strike each round.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swordOfJudgment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Sword of Judgment", 2, true, vampireOfClan("Brujah antitribu"), false, null)
                .clan("Brujah antitribu")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .limitedAdditionalStrikes(1));
    }

/**
     * Builds {@code The Sargon Fragment} ({@code 101681}): cost 1 pool, unique equipment.
     * Bearer gets superior Necromancy ({@code NEC}) and may move a library card from controller's
     * ash heap to hand as an action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSargonFragment(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "The Sargon Fragment", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":retrieve")
                        .name("The Sargon Fragment: Move Library Card from Ash Heap to Hand")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    LibraryCardSupport.payActionBloodCost(action, 1);
                                    LibraryCardSupport.retrieveAshHeapLibraryCard(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> LibraryCardSupport.ashHeapLibraryCardIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && !LibraryCardSupport.ashHeapLibraryCardIds(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds {@code Veneficorum Artum Sanguis} ({@code 102102}): unique equipment; bearer gets
     * superior Blood Sorcery ({@code THA}); any Tremere or Tremere antitribu may enter combat with
     * the bearer as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder veneficorumArtumSanguis(String id) {
        BiPredicate<Game, View> tremereReq = anyOf(vampireOfClan("Tremere"), vampireOfClan("Tremere antitribu"));
        return EquipmentCardHelpers.baseEquipBuilder(id, "Veneficorum Artum Sanguis", 0, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Veneficorum Artum Sanguis: Enter Combat with Bearer")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .findFirst()
                                            .flatMap(View::attachedToId)
                                            .ifPresent(bid -> action.set(Attributes.TARGET_MINION, bid));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(tremereReq)
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId()
                                        .filter(bid -> !bid.equals(subject.id()))
                                        .flatMap(bid -> LibraryCardSupport.findView_ActionWave14(game, bid))
                                        .filter(b -> isReady().test(game, b))
                                        .isPresent()));
    }

/**
     * Builds {@code Vial of Garou Blood} ({@code 102115}): cost 1 pool equipment. Bearer may burn
     * it before range is chosen in a round of combat to get {@code +1} strength and 1 limited
     * additional strike each round for the remainder of combat; cannot use other equipment cards
     * for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vialOfGarouBlood(String id) {
        CombatEffectDefinition.Builder garouEffect = CombatEffectDefinition.builder(id + ":effect")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.STRENGTH, 1, "Vial of Garou Blood (+1 strength)"))
                .limitedAdditionalStrike(true)
                .equipmentForbidden(true)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .filter(combat::canGainLimitedAdditionalStrike)
                        .ifPresent(combat::addLimitedAdditionalStrike));
        return EquipmentCardHelpers.baseEquipBuilder(id, "Vial of Garou Blood", 1, 0, false, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Vial of Garou Blood: Burn for +1 Strength & Additional Strike")
                        .combat(garouEffect)
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                && c.isCombatant(subject.id()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

/**
     * Builds {@code Writ of Acceptance} ({@code 102196}): equipment making the bearer considered a
     * Camarilla vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder writOfAcceptance(String id) {
        return EquipmentCardHelpers.baseEquipBuilder(id, "Writ of Acceptance", 0, 0, false, false, false, null, isMinion(), null)
                .attributeEffect(EnumAttributeEffect.set(
                        Attributes.SECT, Sect.CAMARILLA, "Camarilla from Writ of Acceptance"));
    }
}
