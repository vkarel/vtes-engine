package net.vekn.vtes.effects;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 8 Action cards (bleed actions, enter-combat rushes,
 * permanent destruction, damage/lock/torpor, rescue/blood/pool gain, and buff actions).
 */
public final class ActionCardFactories {

    private static final String ACTION_TYPE = "Action";

    private ActionCardFactories() {
    }

    // -------------------------------------------------------------------------
    // Group 1: Bleed Actions (6 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Gremlins} ({@code 100856}): {@code [dom]} D bleed +1 bleed;
     * {@code [myt]} +1 stealth D burn non-melee equipment; {@code [MYT]} +1 stealth D bleed +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gremlins(String id) {
        BiPredicate<Game, View> nonMeleeEquipment = (game, v) -> isEquipment(v)
                && v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() != WeaponDefinition.WeaponType.MELEE)
                        .orElse(true);
        return actionCard(id, "Gremlins", "myt dom", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnTargetCard(game, action)))
                        .argument(inPlayCardArgument(nonMeleeEquipment))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(nonMeleeEquipment))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Loss} ({@code 101124}): cost 1 blood; {@code [qui]} D burn an equipment or
     * location on a minion controlled by your predator or prey; {@code [QUI]} D bleed +2 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder loss(String id) {
        BiPredicate<View, View> targetOnPredOrPreyMinion = (actor, v) -> {
            if (!isEquipment(v) && !isLocationPermanent().test(actor.game(), v)) {
                return false;
            }
            return v.optionalId(Attributes.ATTACHED_TO)
                    .flatMap(hostId -> actor.game().views().filter(h -> hostId.equals(h.id())).findFirst())
                    .filter(host -> isMinion().test(actor.game(), host)
                            && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, host))
                    .isPresent();
        };
        return actionCard(id, "Loss", "qui", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardFactories::burnTargetCard))
                        .argument(actorScopedCardArgument(targetOnPredOrPreyMinion))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(targetOnPredOrPreyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Skullduggery} ({@code 101796}): Anarch; {@code [obf]} D bleed +1 stealth +
     * optional maneuver if blocked; {@code [pre]} D bleed +1 bleed; {@code [pro]} D bleed +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder skullduggery(String id) {
        return actionCard(id, "Skullduggery", "obf pre pro", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Rayzeel's Song} ({@code 101555}): {@code [ani]} burn 1 blood to unlock an ally;
     * {@code [val]} D bleed +1 bleed; {@code [VAL]} +1 stealth add 1 life to damaged ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rayzeelsSong(String id) {
        BiPredicate<Game, View> lockedAlly = allOf(isAlly(), isReady(), isLocked());
        BiPredicate<Game, View> damagedAlly = ActionCardFactories::isDamagedAlly;
        return actionCard(id, "Rayzeel's Song", "val ani", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    action.targetMinion().ifPresent(ally -> ally.set(Attributes.LOCKED, false));
                                }))
                        .argument(inPlayMinionArgument(lockedAlly))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(lockedAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("val"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> healAllyLife(ally, 1))))
                        .argument(inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly))));
    }

    /**
     * Builds {@code Flurry of Action} ({@code 100752}): {@code [cel]} D bleed + draw 2 cards on
     * success (discard down to hand size afterward); {@code [CEL]} D bleed + unlock on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flurryOfAction(String id) {
        return actionCard(id, "Flurry of Action", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingPlayer().ifPresent(p -> {
                                        int draws = Math.min(2, p.library().size());
                                        if (draws > 0) {
                                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(
                                                    game, p.id(), draws);
                                        }
                                    });
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Night Moves} ({@code 101283}): {@code [obf]} D bleed predator or prey at +3
     * stealth (excess above 1 pool ignored); {@code [OBF]} as above at +6 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nightMoves(String id) {
        return actionCard(id, "Night Moves", "obf", 0)
                .gameAction(nightMovesAction(3, vampireWith("obf")))
                .gameAction(nightMovesAction(6, vampireWithSuperior("obf")));
    }

    private static GameActionDefinitionBuilder nightMovesAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .bleed()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            int bleed = action.bleedAmount();
                            if (bleed > 1) {
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - (bleed - 1));
                            }
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            List<UUID> targets = new java.util.ArrayList<>(2);
                            if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                targets.add(ctrl.prey().id());
                            }
                            if (ctrl.predator() != null && !ctrl.predator().isOusted()
                                    && !targets.contains(ctrl.predator().id())) {
                                targets.add(ctrl.predator().id());
                            }
                            return targets;
                        })
                        .build())
                .assignable(assignable)
                .usable(isReadyAndUnlocked());
    }

    // -------------------------------------------------------------------------
    // Group 2: Enter Combat / Rush Actions (5 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Dive Bomb} ({@code 100561}): +1 stealth, {@code [FLIGHT]} D enter combat with
     * a minion; acting minion gets 1 optional maneuver in round 1; if blocked, blocker gets 1
     * optional press in round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder diveBomb(String id) {
        BiPredicate<Game, View> hasFlight = (game, subject) -> subject != null
                && subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() != null;
        return actionCard(id, "Dive Bomb", "fli", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":blocker_press")
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":blocker_press"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(otherReadyMinionArgument((actor, target) -> isMinion().test(actor.game(), target)))
                        .assignable(allOf(isMinion(), hasFlight))
                        .usable(allOf(isReadyAndUnlocked(),
                                existsOtherReadyMinion((actor, target) -> isMinion().test(actor.game(), target)))));
    }

    /**
     * Builds {@code Purity of the Beast} ({@code 101522}): +1 stealth D enter combat with an ally
     * controlled by your prey; acting vampire gets +2 strength in that combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder purityOfTheBeast(String id) {
        BiPredicate<View, View> preyAlly = (actor, target) -> isAlly().test(actor.game(), target)
                && isControlledByPrey(actor, target);
        return actionCard(id, "Purity of the Beast", null, 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 2, "Purity of the Beast: +2 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(otherReadyMinionArgument(preyAlly))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), existsOtherReadyMinion(preyAlly))));
    }

    /**
     * Builds {@code Sense Death} ({@code 101716}): +1 stealth; {@code [ani]} D enter combat with
     * younger vampire; {@code [val]} D enter combat with any minion + optional press;
     * {@code [VAL]} + optional maneuver too.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseDeath(String id) {
        BiPredicate<View, View> youngerVamp = (actor, target) -> isVampire().test(actor.game(), target)
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<View, View> anyMinion = (actor, target) -> isMinion().test(actor.game(), target);
        return actionCard(id, "Sense Death", "val ani", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(otherReadyMinionArgument(youngerVamp))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherReadyMinion(youngerVamp))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(otherReadyMinionArgument(anyMinion))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherReadyMinion(anyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(otherReadyMinionArgument(anyMinion))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherReadyMinion(anyMinion))));
    }

    /**
     * Builds {@code Blood Hunt} ({@code 100202}) or {@code War Party} ({@code 102145}): +1 stealth
     * directed action attaching this card to an untitled/eligible vampire; vampires may enter combat
     * with the attached vampire as a +1 stealth directed action.
     *
     * @param id               KRCG card identifier
     * @param name             printed card name
     * @param actorRequirement requirement on the acting vampire
     * @param excludedTitles   titles that cannot be targeted
     * @param otherPlayerOnly  {@code true} for {@code Blood Hunt} (only another Methuselah's vampires)
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bountyHuntAction(
            String id,
            String name,
            BiPredicate<Game, View> actorRequirement,
            List<Title> excludedTitles,
            boolean otherPlayerOnly) {
        BiPredicate<Game, View> validTarget = (game, v) -> {
            if (!isVampire().test(game, v) || !isReady().test(game, v)) {
                return false;
            }
            Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
            return title == null || !excludedTitles.contains(title);
        };
        return actionCard(id, name, null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .argument(inPlayMinionArgument(validTarget))
                        .assignable(actorRequirement)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(validTarget))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name(name + ": Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(pid -> game.views().filter(v -> pid.equals(v.id())).findFirst())
                                            .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                            .ifPresent(hostId -> action.set(Attributes.TARGET_MINION, hostId));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested() || subject == null) {
                                return false;
                            }
                            View host = provider.optionalId(Attributes.ATTACHED_TO)
                                    .flatMap(hid -> game.views().filter(v -> hid.equals(v.id())).findFirst())
                                    .orElse(null);
                            if (host == null || host.id().equals(subject.id())
                                    || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                return false;
                            }
                            return !otherPlayerOnly || !subject.controllerId().equals(host.controllerId());
                        }));
    }

    // -------------------------------------------------------------------------
    // Group 3: Burn Permanent / Damage / Torpor / Lock Actions (9 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Arson} ({@code 100094}): do not replace until after action; D burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder arson(String id) {
        return actionCard(id, "Arson", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> burnTargetCard(game, action)))
                        .delayReplacementAfterAction()
                        .argument(inPlayCardArgument(isLocationPermanent()))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent()))));
    }

    /**
     * Builds {@code Poison the Well of Life} ({@code 101407}): +1 stealth; {@code [qui]} D burn a
     * hunting ground; {@code [QUI]} D burn all hunting grounds controlled by other Methuselahs.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder poisonTheWellOfLife(String id) {
        BiPredicate<Game, View> isHuntingGround = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isHuntingGround).orElse(false);
        return actionCard(id, "Poison the Well of Life", "qui", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnTargetCard(game, action)))
                        .argument(inPlayCardArgument(isHuntingGround))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isHuntingGround))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID actorCtrl = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> isHuntingGround.test(game, v))
                                            .filter(v -> !actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .toList()
                                            .forEach(hg -> StandardGameActions.burnPermanentToAshHeap(game, hg));
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isHuntingGround.test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))))));
    }

    /**
     * Builds {@code Release of the Shackled Soul} ({@code 101593}): cost 1; {@code [nec]} D burn an
     * ally or retainer controlled by your prey; {@code [NEC]} as above with +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder releaseOfTheShackledSoul(String id) {
        BiPredicate<View, View> preyAllyOrRetainer = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && isControlledByPrey(actor, v)
                && (isAlly().test(actor.game(), v) || isRetainer(v));
        return actionCard(id, "Release of the Shackled Soul", "nec", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardFactories::burnTargetCard))
                        .argument(actorScopedCardArgument(preyAllyOrRetainer))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(preyAllyOrRetainer))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(ActionCardFactories::burnTargetCard))
                        .argument(actorScopedCardArgument(preyAllyOrRetainer))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(preyAllyOrRetainer))));
    }

    /**
     * Builds {@code Principia Discordia} ({@code 101486}): +1 stealth, Anarch; {@code [aus]} D burn
     * equipment; {@code [qui]} D burn 1 blood from unlocked vampire &amp; lock it; {@code [ser]} D
     * steal 1 blood from ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder principiaDiscordia(String id) {
        BiPredicate<Game, View> unlockedVamp = allOf(isVampire(), isReady(), isUnlocked());
        BiPredicate<Game, View> readyVampWithBlood = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v) && v.optionalInteger(Attributes.BLOOD, 0) >= 1;
        return actionCard(id, "Principia Discordia", "aus qui ser", 0)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnTargetCard(game, action)))
                        .argument(inPlayCardArgument((game, v) -> isEquipment(v)))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching((game, v) -> isEquipment(v)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                    }
                                    target.set(Attributes.LOCKED, true);
                                })))
                        .argument(inPlayMinionArgument(unlockedVamp))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(unlockedVamp))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.actingMinion().ifPresent(actor -> {
                                            if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                                StandardGameActions.gainBloodCapped(actor, 1);
                                            }
                                        }))))
                        .argument(otherReadyMinionArgument((actor, target) -> readyVampWithBlood.test(actor.game(), target)))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                existsOtherReadyMinion((actor, target) -> readyVampWithBlood.test(actor.game(), target)))));
    }

    /**
     * Builds {@code The World's a Canvas} ({@code 102193}): cost 2, Anarch; {@code [dom]} D burn
     * floor(blood/2) on uncontrolled crypt card of prey; {@code [obf]} +1 stealth D burn a location;
     * {@code [vic]} D burn 4 blood from ready titled non-Anarch vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theWorldsACanvas(String id) {
        BiPredicate<View, View> preyUncontrolledWithBlood = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && isControlledByPrey(actor, v)
                && v.optionalInteger(Attributes.BLOOD, 0) >= 2;
        BiPredicate<Game, View> titledNonAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && isTitled().test(game, v)
                && !hasSect(Sect.ANARCH).test(game, v);
        return actionCard(id, "The World's a Canvas", "dom obf vic", 2)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                                        .ifPresent(crypt -> {
                                            int burn = crypt.optionalInteger(Attributes.BLOOD, 0) / 2;
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(crypt, burn);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> preyUncontrolledWithBlood.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> preyUncontrolledWithBlood.test(subject, v)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(ActionCardFactories::burnTargetCard))
                        .argument(inPlayCardArgument(isLocationPermanent()))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(isLocationPermanent()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    int burn = Math.min(4, target.optionalInteger(Attributes.BLOOD, 0));
                                    if (burn > 0) {
                                        StandardGameActions.payBlood(target, burn);
                                    }
                                })))
                        .argument(inPlayMinionArgument(titledNonAnarch))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(titledNonAnarch))));
    }

    /**
     * Builds {@code Nosferatu Performance Art} ({@code 101301}): cost 2, Nosferatu (+1 stealth if
     * capacity > 5); D send a Toreador to torpor OR burn a location requiring Toreador.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuPerformanceArt(String id) {
        BiPredicate<Game, View> targetToreadorOrLoc = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && ((isVampire().test(game, v) && isReady().test(game, v) && hasClan("Toreador").test(game, v))
                        || (isLocationPermanent().test(game, v)
                                && v.optionalCard()
                                        .map(c -> "Toreador".equalsIgnoreCase(c.get(Card.CLAN)))
                                        .orElse(false)));
        return actionCard(id, "Nosferatu Performance Art", null, 2)
                .clan("Nosferatu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth((game, action) -> action.actingMinion()
                                        .map(a -> a.integerValue(Attributes.CAPACITY, 0).value() > 5 ? 1 : 0)
                                        .orElse(0))
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                                        .ifPresent(target -> {
                                            if (isVampire().test(game, target)) {
                                                game.queue().push(Events.changeMinionRegion(
                                                        target.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                            } else {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> targetToreadorOrLoc.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(targetToreadorOrLoc))));
    }

    /**
     * Builds {@code Horseshoes} ({@code 100937}): {@code [pot]} D inflict 1 unpreventable damage
     * on a ready minion; {@code [POT]} D inflict 2 unpreventable damage on a ready minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder horseshoes(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        return actionCard(id, "Horseshoes", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> inflictUnpreventableDamage(game, t, 1))))
                        .argument(inPlayMinionArgument(readyMinion))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> inflictUnpreventableDamage(game, t, 2))))
                        .argument(inPlayMinionArgument(readyMinion))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion))));
    }

    /**
     * Builds {@code Jar the Soul} ({@code 101021}): +1 stealth; {@code [nec]} D lock a ready
     * minion; {@code [NEC]} as above and burn 1 blood or life from the target minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jarTheSoul(String id) {
        BiPredicate<Game, View> readyUnlockedMinion = allOf(isMinion(), isReady(), isUnlocked());
        return actionCard(id, "Jar the Soul", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> {
                                    t.set(Attributes.LOCKED, true);
                                    if (isAlly().test(game, t)) {
                                        int life = Math.max(0, t.optionalInteger(Attributes.LIFE, 0) - 1);
                                        t.set(Attributes.LIFE, life);
                                        if (life <= 0) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    t.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                        }
                                    } else if (t.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(t, 1);
                                    }
                                })))
                        .argument(inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))));
    }

    /**
     * Builds {@code Sleep of Reason} ({@code 101803}): cost 2; {@code [dem]} D send a younger
     * vampire with 0 or 1 blood to torpor; {@code [DEM]} any vampire with 0 or 1 blood to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sleepOfReason(String id) {
        BiPredicate<View, View> youngerLowBlood = (actor, target) -> isVampire().test(actor.game(), target)
                && target.optionalInteger(Attributes.BLOOD, 0) <= 1
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<View, View> anyLowBlood = (actor, target) -> isVampire().test(actor.game(), target)
                && target.optionalInteger(Attributes.BLOOD, 0) <= 1;
        return actionCard(id, "Sleep of Reason", "dem", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> game.queue().push(
                                        Events.changeMinionRegion(t.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                        .argument(otherReadyMinionArgument(youngerLowBlood))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(2), existsOtherReadyMinion(youngerLowBlood))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> game.queue().push(
                                        Events.changeMinionRegion(t.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                        .argument(otherReadyMinionArgument(anyLowBlood))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(2), existsOtherReadyMinion(anyLowBlood))));
    }

    // -------------------------------------------------------------------------
    // Group 4: Torpor Rescue, Blood Gain, Pool Gain & Buff Actions (12 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Healing Touch} ({@code 100901}): cost 1, +1 stealth; {@code [cel]} unlock a
     * younger controlled vampire; {@code [obe]} add up to 2 life to a damaged ally; {@code [OBE]}
     * rescue a vampire from torpor and add 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder healingTouch(String id) {
        BiPredicate<View, View> youngerControlledLocked = (actor, target) -> isVampire().test(actor.game(), target)
                && isLocked().test(actor.game(), target)
                && actor.controllerId().equals(target.controllerId())
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<Game, View> damagedAlly = ActionCardFactories::isDamagedAlly;
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return actionCard(id, "Healing Touch", "obe cel", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, false))))
                        .argument(otherReadyMinionArgument(youngerControlledLocked))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(readyWithBlood(1), existsOtherReadyMinion(youngerControlledLocked))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> healAllyLife(ally, 2))))
                        .argument(inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(damagedAlly))))
                .gameAction(rescueTorporAction(1, 1, vampireWithSuperior("obe"), torporVamp));
    }

    /**
     * Builds {@code Root of Vitality} ({@code 101652}): +1 stealth; {@code [vic]} rescue a vampire
     * from torpor; {@code [VIC]} add 1 life to a damaged ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rootOfVitality(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        BiPredicate<Game, View> damagedAlly = ActionCardFactories::isDamagedAlly;
        return actionCard(id, "Root of Vitality", "vic", 0)
                .gameAction(rescueTorporAction(0, 0, vampireWith("vic"), torporVamp))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> healAllyLife(ally, 1))))
                        .argument(inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly))));
    }

    /**
     * Builds {@code Sense Vitality} ({@code 101720}): +1 stealth; {@code [for]} acting vampire
     * gains 2 blood; {@code [val]} rescue a vampire from torpor; {@code [VAL]} rescue + 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseVitality(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return actionCard(id, "Sense Vitality", "val for", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 2))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(rescueTorporAction(0, 0, vampireWith("val"), torporVamp))
                .gameAction(rescueTorporAction(0, 1, vampireWithSuperior("val"), torporVamp));
    }

    /**
     * Builds a simple +1 stealth pool-gain action ({@code Art Scam} {@code 100099} or
     * {@code Dark Mirror of the Mind} {@code 100494}).
     *
     * @param id         KRCG card identifier
     * @param name       printed card name
     * @param clan       optional required clan, or {@code null}
     * @param assignable acting minion requirement
     * @param poolGain   pool gained on success
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gainPoolAction(
            String id, String name, String clan, BiPredicate<Game, View> assignable, int poolGain) {
        CardBuilder b = actionCard(id, name, null, 0);
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        return b.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingPlayer()
                                .ifPresent(p -> p.set(Attributes.POOL, p.pool() + poolGain))))
                .assignable(assignable)
                .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Blood Feast} ({@code 100200}): cost 1, +1 stealth, archbishop/priscus/cardinal/regent;
     * each ready Sabbat vampire you control gains 1 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodFeast(String id) {
        return actionCard(id, "Blood Feast", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    UUID ctrlId = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Entrenching} ({@code 100653}): +1 stealth; if acting vampire has 4 or more blood,
     * gains 4 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder entrenching(String id) {
        return actionCard(id, "Entrenching", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .filter(actor -> actor.optionalInteger(Attributes.BLOOD, 0) >= 4)
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 4))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(4))));
    }

    /**
     * Builds {@code Enforcer} ({@code 100642}): +1 stealth, Osebo; attach to acting Osebo for
     * +1 strength (max 1 Enforcer per minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enforcer(String id) {
        return actionCard(id, "Enforcer", null, 0)
                .clan("Osebo")
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor ->
                                        action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                            game.reconcile();
                                        }))))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                        && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))));
    }

    /**
     * Builds {@code The Call} ({@code 100278}): +1 stealth; {@code [aus][dem]} add 2 blood to a
     * younger vampire with Dementation in your uncontrolled region; {@code [AUS][DEM]} add 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCall(String id) {
        BiPredicate<View, View> youngerUncDem = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasDiscipline("dem").test(actor.game(), v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        return actionCard(id, "The Call", "aus dem", 0)
                .gameAction(addBloodToUncontrolledAction(2, vampireWithAll("aus", "dem"), youngerUncDem))
                .gameAction(addBloodToUncontrolledAction(3, vampireWithAllSuperior("aus", "dem"), youngerUncDem));
    }

    /**
     * Builds {@code Reunion Kamut} ({@code 101621}): +1 stealth, Black Hand; move 2 blood from the
     * blood bank to a Black Hand vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reunionKamut(String id) {
        BiPredicate<View, View> uncBlackHand = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v);
        return actionCard(id, "Reunion Kamut", null, 0)
                .gameAction(addBloodToUncontrolledAction(2, allOf(isVampire(), isBlackHand()), uncBlackHand));
    }

    /**
     * Builds {@code Belonging Grants Protection} ({@code 100150}): +1 stealth, magaji; unlock
     * another ready Laibon OR move 2 blood to a younger Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder belongingGrantsProtection(String id) {
        BiPredicate<View, View> otherLockedLaibon = (actor, target) -> isVampire().test(actor.game(), target)
                && hasSect(Sect.LAIBON).test(actor.game(), target)
                && isLocked().test(actor.game(), target);
        BiPredicate<View, View> youngerUncLaibon = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        return actionCard(id, "Belonging Grants Protection", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, false))))
                        .argument(otherReadyMinionArgument(otherLockedLaibon))
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherReadyMinion(otherLockedLaibon))))
                .gameAction(addBloodToUncontrolledAction(2, vampireWithTitle(Title.MAGAJI), youngerUncLaibon));
    }

    /**
     * Builds {@code Dismemberment of Osiris} ({@code 100556}): cost 1; {@code [ser]} D burn a titled
     * vampire in torpor (not diablerie) and each ready vampire of that clan burns 1 blood;
     * {@code [SER]} as above and the titled vampire's controller burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dismembermentOfOsiris(String id) {
        BiPredicate<Game, View> titledInTorpor = allOf(isVampire(), isInTorpor(), isTitled());
        return actionCard(id, "Dismemberment of Osiris", "ser", 1)
                .gameAction(dismembermentMode(false, vampireWith("ser"), titledInTorpor))
                .gameAction(dismembermentMode(true, vampireWithSuperior("ser"), titledInTorpor));
    }

    private static GameActionDefinitionBuilder dismembermentMode(
            boolean burnPool, BiPredicate<Game, View> assignable, BiPredicate<Game, View> titledInTorpor) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(victim -> {
                            String clan = victim.value(Attributes.CLAN).value();
                            UUID victimCtrlId = victim.optionalId(Attributes.CONTROLLER).orElse(null);
                            game.queue().push(Events.changeMinionRegion(
                                    victim.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            if (clan != null && !clan.isBlank()) {
                                game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> isVampire().test(game, v) && hasClan(clan).test(game, v))
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .forEach(v -> StandardGameActions.payBlood(v, 1));
                            }
                            if (burnPool && victimCtrlId != null) {
                                PlayerView ctrl = game.view().player(victimCtrlId);
                                if (!ctrl.isOusted()) {
                                    StandardGameActions.payPool(game, ctrl, 1);
                                }
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> titledInTorpor.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(titledInTorpor)));
    }

    // -------------------------------------------------------------------------
    // Shared Helpers
    // -------------------------------------------------------------------------

    private static CardBuilder actionCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(ACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    private static GameActionDefinitionBuilder rescueTorporAction(
            int bloodCost, int bonusBlood, BiPredicate<Game, View> assignable, BiPredicate<Game, View> torporFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .rescue()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .ifPresent(target -> {
                                    StandardGameActions.moveRescuedVampireToReady(game, target);
                                    if (bonusBlood > 0) {
                                        StandardGameActions.gainBloodCapped(target, bonusBlood);
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> torporFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked(),
                        existsViewMatching(torporFilter)));
    }

    private static GameActionDefinitionBuilder addBloodToUncontrolledAction(
            int bloodAmount, BiPredicate<Game, View> assignable, BiPredicate<View, View> targetFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                .ifPresent(v -> StandardGameActions.gainBlood(v, bloodAmount))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> targetFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                        && game.views().anyMatch(v -> targetFilter.test(subject, v))));
    }

    private static EntityChoiceArgument inPlayCardArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT, EntityType.MINION)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT, EntityType.MINION)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested())
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument inPlayMinionArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument otherReadyMinionArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested())
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.id().equals(actor.id()))
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static BiPredicate<Game, View> existsOtherReadyMinion(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.id().equals(subject.id())
                && filter.test(subject, v));
    }

    private static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && filter.test(subject, v));
    }

    private static boolean isEquipment(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

    private static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

    private static boolean isControlledByPrey(View actor, View target) {
        if (actor == null || target == null || actor.game() == null) {
            return false;
        }
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        PlayerView prey = ctrl.prey();
        return prey != null && prey.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    private static boolean isDamagedAlly(Game game, View v) {
        if (v == null || !isAlly().test(game, v) || !isReady().test(game, v)) {
            return false;
        }
        int starting = v.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
        return v.optionalInteger(Attributes.LIFE, 0) < starting;
    }

    private static void healAllyLife(View ally, int amount) {
        int starting = ally.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

    private static void burnTargetCard(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                .ifPresent(target -> {
                    if (isMinion().test(game, target)) {
                        game.queue().push(Events.changeMinionRegion(
                                target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, target);
                    }
                });
    }

    private static void payActionBloodCost(ActionView action, int cost) {
        if (cost > 0) {
            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, cost));
        }
    }

    private static void inflictUnpreventableDamage(Game game, View target, int amount) {
        if (isAlly().test(game, target)) {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }
}
