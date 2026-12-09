package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 20 Minion Action cards (52 cards across
 * {@code StandardCardsActionsPart1}, {@code Part2}, and {@code Part3}): bleed/hunt/diablerie
 * actions, equipment/retainer plays, clan/sect permanent buffs, hand/crypt/ash-heap manipulation,
 * and persistent minion/location attachments.
 */
public final class ActionWave20Factories {

    private static final String ACTION_TYPE = "Action";
    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String BLOOD_BROTHER_CLAN = "Blood Brother";
    private static final String ORUN_ID = "101331";

    private ActionWave20Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsActionsPart1 (20 cards)
    // =========================================================================

    /**
     * Builds {@code 419 Operation} ({@code 100002}): +1 stealth, Osebo; put in play; during your
     * unlock phase move 1 pool from prey to this card or move all counters from this card to your
     * pool; prey can burn the Edge to take counters and burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder operation419(String id) {
        return actionCard(id, "419 Operation", null, "Osebo", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":siphon")
                        .name("419 Operation: Move 1 Pool from Prey to Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (game, s) -> game.view().phase() == Phase.UNLOCK))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().player(subject.id()).prey().pool() > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey.pool() > 0) {
                                StandardGameActions.payPool(game, prey, 1);
                                card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect")
                        .name("419 Operation: Collect Pool Counters")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (game, s) -> game.view().phase() == Phase.UNLOCK))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                card.set(Attributes.COUNTERS, (String) null);
                                addPool(game.view().player(av.controllerId()), n);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prey_burn_edge")
                        .name("419 Operation: Burn Edge to Reclaim Pool and Burn Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(game.view().player(provider.controllerId()).prey().id(), subject.id())
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView prey = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                addPool(prey, n);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    /**
     * Builds {@code Abactor} ({@code 100004}): +1 stealth hunt action at +4 hunt; after
     * successful resolution, calls a blood hunt referendum on the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder abactor(String id) {
        return actionCard(id, "Abactor", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    addBloodUpToCapacity(actor, 5);
                                    if (isVampire().test(game, actor)) {
                                        StandardGameActions.startBloodHuntReferendum(game, actor, actor.controllerId());
                                    }
                                })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Anarch Secession} ({@code 100057}): +1 stealth; ready non-Anarch titled
     * vampire becomes Anarch (if city title, becomes Baron of same city); untitled minions cannot
     * block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anarchSecession(String id) {
        return actionCard(id, "Anarch Secession", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    actor.set(Attributes.SECT, Sect.ANARCH);
                                    Optional<String> city = Optional.ofNullable(actor.value(Attributes.CITY, null).value())
                                            .filter(s -> !s.isBlank())
                                            .or(() -> actor.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                            .or(() -> actor.optionalCard().map(c -> c.get(Card.CITY))
                                                    .filter(s -> s != null && !s.isBlank()));
                                    if (city.isPresent()) {
                                        actor.set(Attributes.TITLE, Title.BARON);
                                        attachActionCardToView(game, action, actor, card -> {
                                            card.set(Attributes.TITLE, Title.BARON);
                                            card.set(Attributes.CITY, city.get());
                                        });
                                    }
                                })))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Anonymous Freight} ({@code 100072}): +3 stealth equip action; vampire equips
     * a non-location equipment card from hand (requirements and cost apply as normal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anonymousFreight(String id) {
        return actionCard(id, "Anonymous Freight", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> equipOrEmployFromHand(game, action, 0, 0)))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !nonLocationEquipmentInHand(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> nonLocationEquipmentInHand(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Blackmail} ({@code 100173}): {@code [obf]} D lock a ready vampire;
     * {@code [OBF]} D put on a ready vampire (cannot block acting vampire; attached vampire may
     * burn 2 blood during unlock phase to burn this card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackmail(String id) {
        return actionCard(id, "Blackmail", "obf", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(v -> v.set(Attributes.LOCKED, true))))
                        .assignable(vampireWith("obf"))
                        .usable(isReadyAndUnlocked())
                        .argument(readyVampireTargetArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReadyAndUnlocked())
                        .argument(readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Blackmail: Burn 2 Blood to Burn Card")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(2)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && game.view().phase() == Phase.UNLOCK
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                        }));
    }

    /**
     * Builds {@code Blithe Acceptance} ({@code 100191}): 1 blood; {@code [obf]} attach to acting
     * vampire (+1 stealth; burn if entering combat; max 1); {@code [OBF]} as above, may burn 1
     * blood instead of burning card when entering combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blitheAcceptance(String id) {
        return actionCard(id, "Blithe Acceptance", "obf", null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, 1, "Blithe Acceptance (+1 stealth)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 1)))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Blood Bond} ({@code 100194}): 2 blood, +1 stealth D action; put this card on
     * any vampire; attached vampire cannot block the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodBond(String id) {
        return actionCard(id, "Blood Bond", null, null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))
                        .argument(readyVampireTargetArg()));
    }

    /**
     * Builds {@code Brutal Influence} ({@code 100263}): 1 blood; {@code [pot]} D bleed at +1
     * bleed (+X bleed by locking X Orun); {@code [POT]} +1 stealth: lock X Orun to move X blood
     * from blood bank to a younger Laibon in uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brutalInfluence(String id) {
        return actionCard(id, "Brutal Influence", "pot", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(actor -> {
                                        int locked = lockAllUnlockedOrun(actor);
                                        if (locked > 0) {
                                            action.set(Attributes.BLEED_AMOUNT,
                                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 1) + locked);
                                        }
                                    });
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("pot"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    int locked = lockAllUnlockedOrun(actor);
                                    if (locked > 0) {
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> findView(game, cid))
                                                .ifPresent(unc -> addBlood(unc, locked));
                                    }
                                })))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> countUnlockedOrun(s) > 0 && !youngerUncontrolledLaibon(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerUncontrolledLaibon(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Carrion Coffin} ({@code 100300}): {@code [pro]} attach to acting vampire
     * (burn 1 blood at end of any turn to unlock; any vampire can burn as D action);
     * {@code [PRO]} as above at +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carrionCoffin(String id) {
        return actionCard(id, "Carrion Coffin", "pro", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWith("pro"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Carrion Coffin: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payBlood(s, 1);
                            s.set(Attributes.LOCKED, false);
                        })))
                .providedGameAction(burnCardAsDirectedAction(id, "Carrion Coffin"));
    }

    /**
     * Builds {@code Celestial Harmony} ({@code 100313}): +1 stealth; {@code [aus]} D choose a
     * Methuselah to reveal all but one card in hand; {@code [AUS]} all Methuselahs reveal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder celestialHarmony(String id) {
        return actionCard(id, "Celestial Harmony", "aus", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(tp -> action.set(Attributes.OPTION,
                                                "revealed:" + tp.id() + ":" + Math.max(0, tp.hand().size() - 1)))))
                        .assignable(vampireWith("aus"))
                        .usable(isReadyAndUnlocked())
                        .argument(otherPlayerArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    int total = game.view().players().stream()
                                            .filter(p -> !p.isOusted())
                                            .mapToInt(p -> Math.max(0, p.hand().size() - 1))
                                            .sum();
                                    action.set(Attributes.OPTION, "revealedAll:" + total);
                                }))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Chair of Hades} ({@code 100318}): +1 stealth; {@code [nec]} D remove a mortal
     * or ghoul (ally or retainer) from the game; {@code [NEC]} D remove a non-wraith ally or
     * retainer or vampire with capacity 2 or less from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chairOfHades(String id) {
        return actionCard(id, "Chair of Hades", "nec", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> removeTargetFromGame(game, action)))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !chairOfHadesTargets(game, false).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> chairOfHadesTargets(av.game(), false).stream()
                                        .map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> removeTargetFromGame(game, action)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !chairOfHadesTargets(game, true).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> chairOfHadesTargets(av.game(), true).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Cheat the Fates} ({@code 100336}): 3 blood; {@code [pre]} D bleed +2;
     * {@code [tem]} D bleed (non-Temporis minions cannot block); {@code [TEM]} as {@code [tem]}
     * and unlock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cheatTheFates(String id) {
        return actionCard(id, "Cheat the Fates", "tem pre", null, 3, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(readyWithBlood(3)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("tem"))
                        .usable(readyWithBlood(3)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyWithBlood(3)));
    }

    /**
     * Builds {@code Consecration Rites} ({@code 100413}): +1 stealth, Sabbat titled; attach to a
     * controlled location; burn this card to cause an action directed at that location to fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder consecrationRites(String id) {
        return actionCard(id, "Consecration Rites", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(loc -> attachActionCardToView(game, action, loc, card -> { }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !controlledLocations(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> controlledLocations(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_action")
                        .name("Consecration Rites: Burn to Fail Action Targeting Location")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || !Objects.equals(provider.controllerId(), subject.id())) {
                                return false;
                            }
                            UUID locId = provider.attachedToId().orElse(null);
                            return locId != null && game.view().currentAction()
                                    .map(a -> locId.equals(a.optionalId(Attributes.TARGET_CARD).orElse(null)))
                                    .orElse(false);
                        }));
    }

    /**
     * Builds {@code Corruption} ({@code 100430}): +1 stealth, Ministry; D put 1 corruption
     * counter on a minion controlled by prey; if counters &gt;= capacity/cost, burn counters and
     * steal the minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder corruption(String id) {
        return actionCard(id, "Corruption", null, "Ministry", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> {
                                            int now = target.optionalInteger(Attributes.CORRUPTION_COUNTERS, 0) + 1;
                                            target.set(Attributes.CORRUPTION_COUNTERS, now);
                                            int threshold = isVampire().test(game, target)
                                                    ? capacityOf(target)
                                                    : allyCost(target);
                                            if (threshold > 0 && now >= threshold) {
                                                target.set(Attributes.CORRUPTION_COUNTERS, 0);
                                                target.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                game.reconcile();
                                            }
                                        })))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !preyMinions(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Deep Cover Agent} ({@code 100514}): +1 stealth, Seraph, Burn Option, Unique;
     * D attach to younger ready vampire (controller keeps control; during unlock peek host's
     * controller's hand; host can burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deepCoverAgent(String id) {
        return actionCard(id, "Deep Cover Agent", null, null, 0, 0, true, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.CONTROLLER, action.actingPlayerId())))))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !youngerReadyVampires(game, s).isEmpty()))
                        .argument(youngerReadyVampireArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Deep Cover Agent: Look at Controller's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (g, s) -> g.view().phase() == Phase.UNLOCK))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .evaluate((game, av) -> av.provider().flatMap(View::attachedToId)
                                .flatMap(hid -> findView(game, hid))
                                .ifPresent(host -> {
                                    PlayerView hostCtrl = game.view().player(host.controllerId());
                                    av.provider().ifPresent(p -> p.set(Attributes.OPTION,
                                            "peek:" + hostCtrl.id() + ":" + hostCtrl.hand().size()));
                                })))
                .providedGameAction(burnCardAsDirectedAction(id, "Deep Cover Agent"));
    }

    /**
     * Builds {@code Destructive Secrets} ({@code 100531}): 1 blood, +1 stealth, Nosferatu; D
     * choose any minion — chosen minion cannot block Nosferatu until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder destructiveSecrets(String id) {
        return actionCard(id, "Destructive Secrets", null, "Nosferatu", 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> target.set(Attributes.CANNOT_BLOCK_CLAN, "Nosferatu"))))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(readyWithBlood(1))
                        .argument(anyReadyMinionArg()));
    }

    /**
     * Builds {@code Dream World} ({@code 100587}): {@code [pre]} D bleed at +1 bleed;
     * {@code [PRE]} +1 stealth: each of your minions gets +1 bleed for remainder of turn (once
     * per turn at superior).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dreamWorld(String id) {
        return actionCard(id, "Dream World", "pre", null, 0, 0, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || !Objects.equals(provider.controllerId(), host.controllerId())
                                || !isMinion().test(provider.game(), host)) {
                            return current;
                        }
                        int base = parseInt(current.value(), 1);
                        return current.alter(String.valueOf(base + 1), "Dream World (+1 bleed)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Earth-Feeder} ({@code 100603}): +2 stealth hunt action, Laibon; if hunt
     * succeeds, attach to acting Laibon (+1 stealth when hunting; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder earthFeeder(String id) {
        return actionCard(id, "Earth-Feeder", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    addBloodUpToCapacity(actor, 1);
                                    if (notHasAttachedCard(id).test(game, actor)) {
                                        attachActionCardToView(game, action, actor, card -> { });
                                    }
                                })))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hunt_stealth")
                        .name("Earth-Feeder: +1 Stealth on Hunt")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Earth-Feeder"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Eternal Vigilance} ({@code 100666}): 1 blood, +1 stealth, Sabbat titled;
     * attach to acting vampire (during an action, burn 1 blood to unlock; burn on torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eternalVigilance(String id) {
        return actionCard(id, "Eternal Vigilance", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":wake_block")
                        .name("Eternal Vigilance: Burn 1 Blood to Unlock")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> findView(game, sid))
                                        .ifPresent(s -> {
                                            StandardGameActions.payBlood(s, 1);
                                            s.set(Attributes.LOCKED, false);
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Exile} ({@code 100673}): 2 blood, +1 stealth; {@code [pre]} D lock an ally
     * or younger vampire and unlock acting vampire; {@code [PRE]} D lock X Orun to send a vampire
     * with capacity &lt;= 2X to owner's uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder exile(String id) {
        return actionCard(id, "Exile", "pre", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(t -> t.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !allyOrYoungerReadyMinions(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> allyOrYoungerReadyMinions(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    int locked = lockAllUnlockedOrun(actor);
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .filter(t -> capacityOf(t) <= 2 * locked)
                                            .ifPresent(t -> {
                                                if (t instanceof CardView cv) {
                                                    cv.moveTo(Region.UNCONTROLLED);
                                                    game.reconcile();
                                                }
                                            });
                                })))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(readyWithBlood(2), (game, s) -> countUnlockedOrun(s) > 0))
                        .argument(readyVampireTargetArg()));
    }

    // =========================================================================
    // Part 2: StandardCardsActionsPart2 (22 cards)
    // =========================================================================

    /**
     * Builds {@code Fire Dance} ({@code 100733}): +1 stealth, Sabbat titled; attach to Sabbat
     * vampire (once each combat may treat aggravated damage as normal; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fireDance(String id) {
        return actionCard(id, "Fire Dance", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .filter(t -> notHasAttachedCard(id).test(game, t))
                                        .ifPresent(t -> attachActionCardToView(game, action, t, card -> { }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(isReadyAndUnlocked())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v)
                                                && notHasAttachedCard(id).test(av.game(), v))
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":treat_normal")
                        .name("Fire Dance: Treat Aggravated Damage as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":agg_normal")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id)))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentCombat()
                                        .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + id))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Fire on the Mountain} ({@code 100735}): +1 stealth, Laibon; D diablerize a
     * locked vampire in torpor; +2 votes in resulting blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fireOnTheMountain(String id) {
        return actionCard(id, "Fire on the Mountain", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .diablerie()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View victim = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .orElse(null);
                                    if (actor != null && victim != null) {
                                        int vBlood = victim.optionalInteger(Attributes.BLOOD, 0);
                                        if (vBlood > 0) {
                                            victim.set(Attributes.BLOOD, 0);
                                            addBlood(actor, vBlood);
                                        }
                                        game.queue().push(Events.changeMinionRegion(
                                                victim.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        var ref = StandardGameActions.startBloodHuntReferendum(
                                                game, actor, actor.controllerId());
                                        if (ref != null) {
                                            ref.addMinionBonusVotes(actor.id(), 2);
                                        }
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !lockedTorporVampires(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> lockedTorporVampires(av.game()).stream().map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Harvest Rites} ({@code 100889}): 1 blood, +1 stealth, Sabbat; attach to
     * acting vampire (once each turn when hunting, gain 1 additional blood; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder harvestRites(String id) {
        return actionCard(id, "Harvest Rites", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bonus_blood")
                        .name("Harvest Rites: Gain 1 Additional Blood on Hunt")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(a -> addBloodUpToCapacity(a, 1))))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

    /**
     * Builds {@code Haven Hunting} ({@code 100896}): +1 stealth, Anarch; put in play; burn at
     * end of combat involving an Anarch you control (both ready) to start another combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder havenHunting(String id) {
        return actionCard(id, "Haven Hunting", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recombat")
                        .name("Haven Hunting: Burn to Continue Combat")
                        .combat(CombatEffectDefinition.builder(id + ":recombat_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> {
                                    combat.setPressContinues(true);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                })
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentCombat()
                                        .map(c -> c.isCombatant(subject.id()) && c.areBothCombatantsReadyAndStaying())
                                        .orElse(false)));
    }

    /**
     * Builds {@code Hidden Pathways} ({@code 100917}): 1 blood; {@code [obf]} put in play (your
     * minions get +1 stealth on non-bleed actions directed at prey; any minion can burn as D
     * action; max 1); {@code [OBF]} as above at +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hiddenPathways(String id) {
        return actionCard(id, "Hidden Pathways", "obf", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireWith("obf"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Hidden Pathways: +1 Stealth on Non-Bleed Action vs Prey")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Hidden Pathways"))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentAction()
                                        .map(a -> a.isDirected() && a.definition().actionKind() != ActionKind.BLEED
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)))
                .providedGameAction(burnCardAsDirectedAction(id, "Hidden Pathways"));
    }

    /**
     * Builds {@code Hive Mind} ({@code 100931}): 1 blood, +1 stealth; {@code [san]} unlock this
     * Blood Brother and another ready Blood Brother of same circle; {@code [SAN]} add 3 blood to
     * a Blood Brother of same circle in uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hiveMind(String id) {
        return actionCard(id, "Hive Mind", "san", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(bb -> bb.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("san"), hasClan(BLOOD_BROTHER_CLAN)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !otherReadyCircleBloodBrothers(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> otherReadyCircleBloodBrothers(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(unc -> addBlood(unc, 3))))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(BLOOD_BROTHER_CLAN)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !uncontrolledCircleBloodBrothers(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> uncontrolledCircleBloodBrothers(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Illegalism} ({@code 100952}): Anarch, multi-discipline D bleed: {@code [cel]}
     * unlock if successful, {@code [chi]} +1 stealth, {@code [pre]} +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder illegalism(String id) {
        return actionCard(id, "Illegalism", "cel chi pre", null, 0, 0, false, false)
                .gameAction(illegalismOption(true, false, false))
                .gameAction(illegalismOption(false, true, false))
                .gameAction(illegalismOption(false, false, true))
                .gameAction(illegalismOption(true, true, false))
                .gameAction(illegalismOption(true, false, true))
                .gameAction(illegalismOption(false, true, true))
                .gameAction(illegalismOption(true, true, true));
    }

    private static GameActionDefinitionBuilder illegalismOption(boolean cel, boolean chi, boolean pre) {
        List<String> discs = new ArrayList<>();
        if (cel) {
            discs.add("cel");
        }
        if (chi) {
            discs.add("chi");
        }
        if (pre) {
            discs.add("pre");
        }
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .bleed(pre ? 1 : 0)
                .baseStealth(chi ? 1 : 0)
                .directed(true)
                .resolveAction((game, action) -> {
                    StandardGameActions.resolveBleedAction(game, action);
                    if (cel) {
                        action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                    }
                });
        BiPredicate<Game, View> discReq = discs.size() == 1
                ? vampireWith(discs.getFirst())
                : vampireWithAll(discs.toArray(String[]::new));
        return GameActionDefinitionBuilder.create()
                .action(ad)
                .assignable(allOf(discReq, hasSect(Sect.ANARCH)))
                .usable(isReadyAndUnlocked());
    }

    /**
     * Builds {@code Jack of Both Sides} ({@code 101016}): 1 blood, +2 stealth; vampire equips or
     * employs an equipment or retainer from hand with cost reduced by 1 pool or up to 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jackOfBothSides(String id) {
        return actionCard(id, "Jack of Both Sides", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> equipOrEmployFromHand(game, action, 1, 2)))
                        .assignable(isVampire())
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !equipmentOrRetainersInHand(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> equipmentOrRetainersInHand(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Kaymakli Barrier} ({@code 101034}): 1 pool, Unique; D attach to younger ready
     * vampire (controller keeps control; cannot block undirected actions; directed actions cost
     * +1 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kaymakliBarrier(String id) {
        return actionCard(id, "Kaymakli Barrier", null, null, 0, 1, true, false)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasBarrier = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(v -> v.isInPlay()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    return hasBarrier && ctx.actionType() == net.vekn.vtes.enums.GameActionType.ACTION
                            ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.CONTROLLER, action.actingPlayerId())))))
                        .assignable(isVampire())
                        .usable(allOf(readyWithPool(1), (game, s) -> !youngerReadyVampires(game, s).isEmpty()))
                        .argument(youngerReadyVampireArg()));
    }

    /**
     * Builds {@code Mantle of the Bestial Majesty} ({@code 101161}): 1 blood, +1 stealth;
     * {@code [pro]} unlock acting vampire and hand strikes are aggravated until next unlock;
     * {@code [PRO]} as above, and +1 strength until next unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mantleOfTheBestialMajesty(String id) {
        return actionCard(id, "Mantle of the Bestial Majesty", "pro", null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Mantle of the Bestial Majesty (+1 strength)",
                        Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    a.set(Attributes.LOCKED, false);
                                    attachActionCardToView(game, action, a,
                                            card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR));
                                })))
                        .assignable(vampireWith("pro"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    a.set(Attributes.LOCKED, false);
                                    attachActionCardToView(game, action, a,
                                            card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR));
                                })))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Masai Blood Milk} ({@code 101176}): 1 blood, +1 stealth, Laibon, Unique;
     * attach to acting Laibon; burn as +1 stealth action for permanent +1 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masaiBloodMilk(String id) {
        return actionCard(id, "Masai Blood Milk", null, null, 1, 0, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":drink")
                        .name("Masai Blood Milk: Burn for +1 Strength")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> a.set(
                                            Attributes.STRENGTH, a.optionalInteger(Attributes.STRENGTH, 1) + 1));
                                    findActionSource(game, action)
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Mass Reality} ({@code 101185}): 2 blood; {@code [chi]} put in play (minions
     * you control inflict +1 weapon damage each strike; any minion can burn as D action);
     * {@code [CHI]} +2 weapon damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder massReality(String id) {
        return actionCard(id, "Mass Reality", "chi", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.COUNTERS, 1))))
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.COUNTERS, 2))))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(2)))
                .providedGameAction(burnCardAsDirectedAction(id, "Mass Reality"));
    }

    /**
     * Builds {@code Mind of a Child} ({@code 101212}): 3 blood; {@code [dem]} D attach to a
     * vampire (cannot play cards requiring Disciplines; burn as +1 stealth action); {@code [DEM]}
     * as above, and -1 capacity (min 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mindOfAChild(String id) {
        return actionCard(id, "Mind of a Child", "dem", null, 3, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, -1, "Mind of a Child (-1 capacity)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .assignable(vampireWith("dem"))
                        .usable(readyWithBlood(3))
                        .argument(readyVampireTargetArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(readyWithBlood(3))
                        .argument(readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Mind of a Child")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

    /**
     * Builds {@code Patagia: Flaps Allowing Limited Flight} ({@code 101357}): 1 blood, +1 stealth,
     * Nosferatu; attach to acting Nosferatu (optional maneuver each combat + once each combat burn
     * 1 blood for Flight; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder patagia(String id) {
        return actionCard(id, "Patagia: Flaps Allowing Limited Flight", null, "Nosferatu", 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":maneuver_flight")
                        .name("Patagia: Maneuver / Burn 1 Blood for Flight")
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View subj = game.getView(sid);
                                    if (subj.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(subj, 1);
                                        subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                    }
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Praetorian Backer} ({@code 101446}): 1 pool, +1 stealth, Seraph, Unique Title;
     * attach to a non-Black Hand Sabbat vampire with capacity &gt; 6 to grant Cardinal title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder praetorianBacker(String id) {
        BiPredicate<Game, View> eligibleTarget = (game, v) -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && vampireOfSect(Sect.SABBAT).test(game, v)
                && !isBlackHand().test(game, v)
                && capacityOf(v) > 6;
        return actionCard(id, "Praetorian Backer", null, null, 0, 1, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> {
                                            target.set(Attributes.TITLE, Title.CARDINAL);
                                            attachActionCardToView(game, action, target,
                                                    card -> card.set(Attributes.TITLE, Title.CARDINAL));
                                        })))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(readyWithPool(1),
                                (game, s) -> game.views().anyMatch(v -> eligibleTarget.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v))
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Precision} ({@code 101474}): +1 stealth; {@code [cel]} D prey discards a copy
     * of a named card if in hand; {@code [CEL]} as above, and if discarded may burn 1 blood to
     * burn 1 prey pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder precision(String id) {
        return actionCard(id, "Precision", "cel", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolvePrecision(game, action, false)))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked())
                        .argument(preyHandCardOptionalArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolvePrecision(game, action, true)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked())
                        .argument(preyHandCardOptionalArg()));
    }

    private static void resolvePrecision(Game game, ActionView action, boolean superior) {
        PlayerView prey = game.view().player(action.actingPlayerId()).prey();
        Optional<CardView> victim = action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> prey.hand().stream().filter(c -> cid.equals(c.id())).findFirst());
        if (victim.isPresent()) {
            victim.get().moveTo(Region.ASH_HEAP);
            if (superior) {
                action.actingMinion()
                        .filter(a -> a.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .ifPresent(a -> {
                            StandardGameActions.payBlood(a, 1);
                            StandardGameActions.payPool(game, prey, 1);
                        });
            }
        }
    }

    /**
     * Builds {@code Prison of the Mind} ({@code 101489}): 3 blood; {@code [dem]} +1 stealth D burn
     * an ally or retainer; {@code [DEM]} D attach to a vampire (-1 stealth, -2 intercept; burn
     * with three +1 stealth actions; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder prisonOfTheMind(String id) {
        return actionCard(id, "Prison of the Mind", "dem", null, 3, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Prison of the Mind (-1 stealth)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, -2, "Prison of the Mind (-2 intercept)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(t -> StandardGameActions.burnPermanentToAshHeap(game, t))))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(3), (game, s) -> !alliesAndRetainersInPlay(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> alliesAndRetainersInPlay(av.game()).stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .filter(t -> notHasAttachedCard(id).test(game, t))
                                        .ifPresent(t -> attachActionCardToView(game, action, t,
                                                card -> card.set(Attributes.COUNTERS, 3)))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(readyWithBlood(3))
                        .argument(readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":chip_burn")
                        .name("Prison of the Mind: Progress Toward Burning (3 Actions)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> findActionSource(game, action).ifPresent(card -> {
                                    int remaining = card.optionalInteger(Attributes.COUNTERS, 3) - 1;
                                    if (remaining <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    } else {
                                        card.set(Attributes.COUNTERS, remaining);
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

    /**
     * Builds {@code Psychic Projection} ({@code 101509}): +1 stealth; {@code [aus]} attach to
     * controlled minion (+2 intercept until unlock); {@code [AUS]} put in play (all your minions
     * get +1 intercept until next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psychicProjection(String id) {
        return actionCard(id, "Psychic Projection", "aus", null, 0, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 2, "Psychic Projection (+2 intercept)",
                        Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.INTERCEPT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                || !Objects.equals(provider.controllerId(), host.controllerId())
                                || !isMinion().test(provider.game(), host)) {
                            return current;
                        }
                        int base = parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 1), "Psychic Projection (+1 intercept)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(t -> attachActionCardToView(game, action, t,
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .assignable(vampireWith("aus"))
                        .usable(isReadyAndUnlocked())
                        .argument(controlledReadyMinionArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR))))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Psychic Veil} ({@code 101510}): 1 blood; {@code [obf]} all your vampires'
     * actions are at +1 stealth this turn; {@code [OBF]} all your minions' actions are at +1
     * stealth this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psychicVeil(String id) {
        return actionCard(id, "Psychic Veil", "obf", null, 1, 0, false, false)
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
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || !Objects.equals(provider.controllerId(), host.controllerId())) {
                            return current;
                        }
                        boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                        boolean eligible = sup
                                ? isMinion().test(provider.game(), host)
                                : isVampire().test(provider.game(), host);
                        if (!eligible) {
                            return current;
                        }
                        int base = parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 1), "Psychic Veil (+1 stealth)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR))))
                        .assignable(vampireWith("obf"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> putActionCardInPlayOnController(game, action,
                                        card -> card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Rave} ({@code 101549}): +1 stealth; move blood (or life) and/or equipment
     * from acting minion to another ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rave(String id) {
        return actionCard(id, "Rave", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View dest = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .orElse(null);
                                    if (actor != null && dest != null) {
                                        int amt = Math.min(
                                                action.optionalInteger(Attributes.AMOUNT, 1),
                                                actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (amt > 0) {
                                            StandardGameActions.payBlood(actor, amt);
                                            addBlood(dest, amt);
                                        }
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> findView(game, cid))
                                                .ifPresent(eq -> {
                                                    eq.set(Attributes.ATTACHED_TO, dest.id());
                                                    game.reconcile();
                                                });
                                    }
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !otherControlledReadyVampires(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> otherControlledReadyVampires(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.AMOUNT,
                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("0", "Move 0 blood"),
                                        new ArgumentPromptSpec.OptionItem("1", "Move 1 blood"),
                                        new ArgumentPromptSpec.OptionItem("2", "Move 2 blood"),
                                        new ArgumentPromptSpec.OptionItem("3", "Move 3 blood")))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(0, 1)
                                .candidates(av -> av.subject()
                                        .map(s -> equipmentOn(s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Red List} ({@code 101574}): ready titled non-Red List vampire; D choose a
     * ready ally or ready younger vampire — becomes Red List (cannot block this action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redList(String id) {
        return actionCard(id, "Red List", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(t -> t.set(Card.RED_LIST, true))))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !allyOrYoungerReadyMinions(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> allyOrYoungerReadyMinions(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Redistribution} ({@code 101579}): +1 stealth; {@code [san]} acting Blood
     * Brother gains 1 blood and moves blood/equipment among circle; {@code [SAN]} as above, and
     * unlocks acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redistribution(String id) {
        return actionCard(id, "Redistribution", "san", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveRedistribution(game, action, false)))
                        .assignable(vampireWith("san"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalCircleBloodBrotherArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveRedistribution(game, action, true)))
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalCircleBloodBrotherArg()));
    }

    private static void resolveRedistribution(Game game, ActionView action, boolean unlock) {
        action.actingMinion().ifPresent(actor -> {
            addBloodUpToCapacity(actor, 1);
            action.optionalId(Attributes.TARGET_MINION)
                    .flatMap(tid -> findView(game, tid))
                    .ifPresent(bb -> {
                        if (actor.optionalInteger(Attributes.BLOOD, 0) > 1) {
                            StandardGameActions.payBlood(actor, 1);
                            addBlood(bb, 1);
                        }
                    });
            if (unlock) {
                actor.set(Attributes.LOCKED, false);
            }
        });
    }

    // =========================================================================
    // Part 3: StandardCardsActionsPart3 (10 cards)
    // =========================================================================

    /**
     * Builds {@code The Ailing Spirit} ({@code 100030}): {@code [dom]} D bleed +1; {@code [obe]}
     * D bleed +1 (Dementation/mortal/mage get -1 intercept); {@code [OBE]} +1 stealth D take
     * control of a Malkavian, Malkavian antitribu, mortal, or mage until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theAilingSpirit(String id) {
        return actionCard(id, "The Ailing Spirit", "obe dom", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("obe"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            game.reconcile();
                                        })))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> !ailingSpiritTargets(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> ailingSpiritTargets(av.game()).stream().map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Repair the Undead Flesh} ({@code 101604}): +3 stealth; {@code [for]} attach
     * to acting vampire (may mend aggravated combat damage for 3 blood/point; burn on torpor);
     * {@code [FOR]} 2 blood/point.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder repairTheUndeadFlesh(String id) {
        return actionCard(id, "Repair the Undead Flesh", "for", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 3)))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 2)))))
                        .assignable(vampireWithSuperior("for"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":mend_agg")
                        .name("Repair the Undead Flesh: Mend Aggravated Damage")
                        .combat(CombatEffectDefinition.builder(id + ":mend_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .mendingBloodCostPerPoint(2)
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Revelation of the Sire} ({@code 101625}): 1 blood, non-sterile non-Caitiff
     * vampire; attach to a younger Caitiff (becomes acting vampire's clan and gains +1 capacity).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revelationOfTheSire(String id) {
        return actionCard(id, "Revelation of the Sire", null, null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, 1, "Revelation of the Sire (+1 capacity)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    String clan = clanOf(actor);
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(target -> {
                                                if (!clan.isBlank()) {
                                                    target.set(Attributes.CLAN, clan);
                                                }
                                                attachActionCardToView(game, action, target, card -> { });
                                            });
                                })))
                        .assignable(allOf(isVampire(), isNonSterile(), hasNotClan("Caitiff")))
                        .usable(allOf(readyWithBlood(1), (game, s) -> !youngerCaitiff(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerCaitiff(av.game(), s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Scarlet Lore} ({@code 101688}): 2 blood; {@code [nec]} +1 stealth move a
     * minion card from ash heap to top of library; {@code [myt]} +1 stealth search library for a
     * minion card and place on top; {@code [MYT]} as {@code [myt]} at +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scarletLore(String id) {
        return actionCard(id, "Scarlet Lore", "myt nec", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).ashHeap())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).ashHeap())
                                        .stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).library())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).library())
                                        .stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).library())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).library())
                                        .stream().map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code SchreckNET} ({@code 101690}): +1 stealth, Unique, Nosferatu; if capacity
     * &gt;= 6, unlock acting vampire; put in play (lock when referendum succeeds to look at any
     * Methuselah's hand).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder schreckNet(String id) {
        return actionCard(id, "SchreckNET", null, "Nosferatu", 0, 0, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion()
                                            .filter(a -> capacityOf(a) >= 6)
                                            .ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    putActionCardInPlayOnController(game, action, null);
                                }))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("SchreckNET: Lock to Look at Methuselah's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .argument(otherPlayerArg())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_PLAYER)
                                    .map(pid -> game.view().player(pid))
                                    .ifPresent(tp -> card.set(Attributes.OPTION,
                                            "peek:" + tp.id() + ":" + tp.hand().size()));
                        })));
    }

    /**
     * Builds {@code Sensory Overload} ({@code 101722}): 1 blood; {@code [chi]} D attach to ready
     * minion (cannot perform actions or block; burn on host's discard phase); {@code [CHI]} burn
     * on controller's unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sensoryOverload(String id) {
        return actionCard(id, "Sensory Overload", "chi", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                            attachActionCardToView(game, action, t, card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                            });
                                        })))
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(1))
                        .argument(anyReadyMinionArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                            attachActionCardToView(game, action, t, card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
                                            });
                                        })))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(1))
                        .argument(anyReadyMinionArg()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .filter(src -> src.attachedToId()
                                        .flatMap(hid -> findView(game, hid))
                                        .map(h -> Objects.equals(h.controllerId(), game.view().activePlayerId()))
                                        .orElse(false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Shared Nightmare} ({@code 101755}): 3 blood; {@code [chi]} choose 1-2
     * predator/prey allies or younger vampires (cannot block or vote this turn); {@code [CHI]}
     * choose up to 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sharedNightmare(String id) {
        return actionCard(id, "Shared Nightmare", "chi", null, 3, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> markSharedNightmareTargets(game, action)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(3),
                                (game, s) -> !predatorOrPreyAllyOrYounger(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 2)
                                .candidates(av -> av.subject()
                                        .map(s -> predatorOrPreyAllyOrYounger(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> markSharedNightmareTargets(game, action)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyWithBlood(3),
                                (game, s) -> !predatorOrPreyAllyOrYounger(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 3)
                                .candidates(av -> av.subject()
                                        .map(s -> predatorOrPreyAllyOrYounger(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    private static void markSharedNightmareTargets(Game game, ActionView action) {
        String raw = action.optionalString(Attributes.TARGET_MINIONS).orElse("");
        for (String tok : raw.split(",")) {
            String trimmed = tok.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                findView(game, UUID.fromString(trimmed)).ifPresent(m -> {
                    m.set(Attributes.CANNOT_BLOCK_VAMPIRES, true);
                    m.set(Attributes.OPTION, "sharedNightmareNoVote");
                });
            } catch (IllegalArgumentException ignored) {
                // Ignore non-UUID token
            }
        }
    }

    /**
     * Builds {@code Soul Feasting} ({@code 101831}): +1 stealth; {@code [nec]} hunt, or burn a
     * wraith to hunt at +3 hunt; {@code [NEC]} as above with +1 additional hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulFeasting(String id) {
        return actionCard(id, "Soul Feasting", "nec", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveSoulFeasting(game, action, 0)))
                        .assignable(vampireWith("nec"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalWraithArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveSoulFeasting(game, action, 1)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalWraithArg()));
    }

    private static void resolveSoulFeasting(Game game, ActionView action, int supBonus) {
        action.actingMinion().ifPresent(actor -> {
            int bonus = 1 + supBonus;
            Optional<View> wraith = action.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findView(game, cid));
            if (wraith.isPresent()) {
                StandardGameActions.burnPermanentToAshHeap(game, wraith.get());
                bonus += 3;
            }
            addBloodUpToCapacity(actor, bonus);
        });
    }

    /**
     * Builds {@code Sudario Refraction} ({@code 101895}): +1 stealth, Giovanni; choose up to 3
     * library cards in your ash heap, move them to the top of your library, then discard 3 cards
     * at random.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sudarioRefraction(String id) {
        return actionCard(id, "Sudario Refraction", null, "Giovanni", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = game.view().player(action.actingPlayerId());
                                    String raw = action.optionalString(Attributes.TARGET_CARD).orElse("");
                                    for (String tok : raw.split(",")) {
                                        String trimmed = tok.trim();
                                        if (trimmed.isEmpty()) {
                                            continue;
                                        }
                                        try {
                                            findView(game, UUID.fromString(trimmed)).ifPresent(v -> {
                                                if (v instanceof CardView cv && cv.region() == Region.ASH_HEAP) {
                                                    cv.moveTo(Region.LIBRARY);
                                                    cv.set(Attributes.INDEX, 0);
                                                }
                                            });
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore non-UUID token
                                        }
                                    }
                                    game.reconcile();
                                    for (int i = 0; i < 3; i++) {
                                        List<CardView> hand = ctrl.hand();
                                        if (hand.isEmpty()) {
                                            break;
                                        }
                                        CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                        victim.moveTo(Region.ASH_HEAP);
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(isReadyAndUnlocked())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Violation of Trust} ({@code 102122}): +1 stealth action; burn a contract on a
     * minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder violationOfTrust(String id) {
        return actionCard(id, "Violation of Trust", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !contractsOnControlledMinions(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> contractsOnControlledMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder actionCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            int poolCost,
            boolean unique,
            boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(ACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (unique) {
            b.unique();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    private static Optional<View> findView(Game game, UUID id) {
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<View> findActionSource(Game game, ActionView action) {
        return action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .flatMap(cid -> findView(game, cid));
    }

    private static void putActionCardInPlayOnController(
            Game game, ActionView action, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                card.set(Attributes.ATTACHED_TO, action.actingPlayerId());
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.reconcile();
            }
        });
    }

    private static void attachActionCardToView(
            Game game, ActionView action, View host, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.reconcile();
            }
        });
    }

    private static GameActionDefinitionBuilder burnCardAsDirectedAction(String cardId, String cardName) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_directed")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .assignable(isMinion())
                .usable(isReadyAndUnlocked())
                .usable((game, provider, subject) -> provider != null && provider.isInPlay());
    }

    private static void addBlood(View minion, int amount) {
        if (amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    private static void addBloodUpToCapacity(View minion, int amount) {
        if (amount <= 0) {
            return;
        }
        int cur = minion.optionalInteger(Attributes.BLOOD, 0);
        int cap = capacityOf(minion);
        int next = cap > 0 ? Math.min(cap, cur + amount) : cur + amount;
        minion.set(Attributes.BLOOD, Math.max(cur, next));
    }

    private static void addPool(PlayerView player, int amount) {
        if (amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static int capacityOf(View minion) {
        return minion.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static String clanOf(View minion) {
        return minion.optionalString(Attributes.CLAN)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse("");
    }

    private static int circleOf(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

    private static int parseInt(String s, int fallback) {
        if (s == null || s.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int allyCost(View ally) {
        return ally.optionalCard()
                .map(c -> Math.max(1, CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                        + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(1);
    }

    private static int countUnlockedOrun(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && ORUN_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .count();
    }

    private static int lockAllUnlockedOrun(View subject) {
        int count = 0;
        for (View v : subject.attachedViews()) {
            if (v.isInPlay()
                    && ORUN_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && !v.optionalBoolean(Attributes.LOCKED, false)) {
                v.set(Attributes.LOCKED, true);
                count++;
            }
        }
        return count;
    }

    private static void equipOrEmployFromHand(Game game, ActionView action, int poolDiscount, int bloodDiscount) {
        View actor = action.actingMinion().orElse(null);
        View target = action.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findView(game, cid)).orElse(null);
        if (actor == null || !(target instanceof CardView card) || card.region() != Region.HAND) {
            return;
        }
        Card def = card.optionalCard().orElse(null);
        if (def != null) {
            int pCost = Math.max(0, CardCostCalculator.parsePrintedCost(def, Card.POOL_COST) - poolDiscount);
            int bCost = Math.max(0, CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST) - bloodDiscount);
            if (pCost > 0) {
                StandardGameActions.payPool(game, game.view().player(actor.controllerId()), pCost);
            }
            if (bCost > 0) {
                StandardGameActions.payBlood(actor, bCost);
            }
        }
        card.moveTo(Region.IN_PLAY);
        card.set(Attributes.CONTROLLER, actor.controllerId());
        actor.attachView(card);
        game.reconcile();
    }

    private static List<CardView> nonLocationEquipmentInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    String sub = card.get(Card.SUBTYPE);
                    return t != null && t.contains(EQUIPMENT_TYPE)
                            && (sub == null || !sub.toLowerCase().contains("location"));
                }).orElse(false))
                .toList();
    }

    private static List<CardView> equipmentOrRetainersInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    return t != null && (t.contains(EQUIPMENT_TYPE) || t.contains(RETAINER_TYPE));
                }).orElse(false))
                .toList();
    }

    private static List<View> equipmentOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(EQUIPMENT_TYPE))
                        .orElse(false))
                .toList();
    }

    private static List<View> controlledLocations(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isLocationPermanent().test(game, v))
                .toList();
    }

    private static List<View> preyMinions(Game game, UUID controllerId) {
        UUID preyId = game.view().player(controllerId).prey().id();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && preyId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .toList();
    }

    private static List<View> youngerReadyVampires(Game game, View subject) {
        int cap = capacityOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && capacityOf(v) < cap)
                .toList();
    }

    private static List<View> allyOrYoungerReadyMinions(Game game, View subject) {
        int cap = capacityOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && (isAlly().test(game, v)
                                || (isVampire().test(game, v) && capacityOf(v) < cap)))
                .toList();
    }

    private static List<View> youngerUncontrolledLaibon(Game game, View subject) {
        int cap = capacityOf(subject);
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> vampireOfSect(Sect.LAIBON).test(game, v) && capacityOf(v) < cap)
                .map(v -> (View) v)
                .toList();
    }

    private static List<View> chairOfHadesTargets(Game game, boolean superior) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> {
                    String sub = v.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
                    boolean wraith = sub != null && sub.toLowerCase().contains("wraith");
                    if (isAlly().test(game, v)) {
                        return !wraith;
                    }
                    boolean retainer = v.optionalCard()
                            .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(RETAINER_TYPE))
                            .orElse(false);
                    if (retainer) {
                        return !wraith;
                    }
                    return superior && isReady().test(game, v) && isVampire().test(game, v) && capacityOf(v) <= 2;
                })
                .toList();
    }

    private static void removeTargetFromGame(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> findView(game, cid))
                .ifPresent(v -> {
                    if (v instanceof CardView cv) {
                        cv.moveTo(Region.REMOVED);
                        game.reconcile();
                    }
                });
    }

    private static List<View> lockedTorporVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v instanceof CardView cv && cv.region() == Region.TORPOR
                        && isVampire().test(game, v)
                        && isLocked().test(game, v))
                .toList();
    }

    private static List<View> otherReadyCircleBloodBrothers(Game game, View subject) {
        int circle = circleOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && hasClan(BLOOD_BROTHER_CLAN).test(game, v)
                        && circleOf(v) == circle)
                .toList();
    }

    private static List<View> uncontrolledCircleBloodBrothers(Game game, View subject) {
        int circle = circleOf(subject);
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> hasClan(BLOOD_BROTHER_CLAN).test(game, v) && circleOf(v) == circle)
                .map(v -> (View) v)
                .toList();
    }

    private static List<View> otherControlledReadyVampires(Game game, View subject) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .toList();
    }

    private static List<View> alliesAndRetainersInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> isAlly().test(game, v) || v.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(RETAINER_TYPE))
                        .orElse(false))
                .toList();
    }

    private static List<View> ailingSpiritTargets(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested() && isReady().test(game, v))
                .filter(v -> hasClan("Malkavian").test(game, v)
                        || hasClan("Malkavian antitribu").test(game, v)
                        || isAlly().test(game, v))
                .toList();
    }

    private static List<View> youngerCaitiff(Game game, View subject) {
        int cap = capacityOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && hasClan("Caitiff").test(game, v)
                        && capacityOf(v) < cap)
                .toList();
    }

    private static List<CardView> minionLibraryCardsIn(List<CardView> zone) {
        return zone.stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()
                        && !"Master".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false))
                .toList();
    }

    private static void moveCardToTopOfLibrary(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> findView(game, cid))
                .ifPresent(v -> {
                    if (v instanceof CardView cv) {
                        cv.moveTo(Region.LIBRARY);
                        cv.set(Attributes.INDEX, 0);
                        game.reconcile();
                    }
                });
    }

    private static List<View> predatorOrPreyAllyOrYounger(Game game, View subject) {
        PlayerView ctrl = game.view().player(subject.controllerId());
        UUID preyId = ctrl.prey().id();
        UUID predId = ctrl.predator().id();
        int cap = capacityOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && (preyId.equals(v.controllerId()) || predId.equals(v.controllerId()))
                        && (isAlly().test(game, v)
                                || (isVampire().test(game, v) && capacityOf(v) < cap)))
                .toList();
    }

    private static List<View> contractsOnControlledMinions(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.attachedToId()
                                .flatMap(hid -> findView(game, hid))
                                .map(h -> controllerId.equals(h.controllerId()) && isMinion().test(game, h))
                                .orElse(false)
                        && v.optionalCard().map(c -> {
                            String name = c.name();
                            String sub = c.get(Card.SUBTYPE);
                            return (sub != null && sub.toLowerCase().contains("contract"))
                                    || (name != null && name.toLowerCase().contains("contract"));
                        }).orElse(false))
                .toList();
    }

    private static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isVampire().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument anyReadyMinionArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument controlledReadyMinionArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && av.controllerId().equals(v.controllerId())
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument youngerReadyVampireArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.subject()
                        .map(s -> youngerReadyVampires(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument otherPlayerArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument preyHandCardOptionalArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .selections(0, 1)
                .candidates(av -> av.game().view().player(av.controllerId()).prey().hand().stream()
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument optionalCircleBloodBrotherArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .map(s -> otherReadyCircleBloodBrothers(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument optionalWraithArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && v.optionalCard()
                                        .map(c -> c.get(Card.SUBTYPE) != null
                                                && c.get(Card.SUBTYPE).toLowerCase().contains("wraith"))
                                        .orElse(false))
                        .map(View::id).toList())
                .build();
    }
}
