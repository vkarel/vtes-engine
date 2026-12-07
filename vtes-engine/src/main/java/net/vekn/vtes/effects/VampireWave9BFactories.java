package net.vekn.vtes.effects;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 9B Group 5 crypt vampires (20 special-text Group 5
 * vampires).
 */
public final class VampireWave9BFactories {

    /** Serialized UUID attribute on {@code Alex Wilkins} naming the Methuselah he just bled. */
    public static final String ALEX_WILKINS_STEAL_PLAYER = "alexWilkinsStealPlayer";

    /** Serialized integer attribute storing graft counters placed by {@code Dr. Morrow}. */
    public static final String GRAFT_COUNTERS = "graftCounters";

    /** Serialized boolean attribute on {@code Dr. Solomon Grey} once his enter-play pool burn fires. */
    public static final String SOLOMON_ENTER_PLAY_PAID = "solomonEnterPlayPaid";

    /** Serialized boolean attribute on {@code Gold Pan Dan} when eligible to unlock after combat. */
    public static final String GOLD_PAN_DAN_UNLOCK_READY = "goldPanDanUnlockReady";

    /** Serialized UUID attribute on {@code Hecate} naming the Methuselah she just bled. */
    public static final String HECATE_BLEED_TARGET = "hecateBleedTarget";

    /** Serialized boolean attribute marking a master location as already seen for {@code Joseph DiGiaccomo}. */
    public static final String LOCATION_ENTERED_TRACKED = "locationEnteredTracked";

    private static final Set<String> ELECTRONIC_EQUIPMENT_IDS = Set.of(
            "100287", // Camera Phone
            "101007", // IR Goggles
            "101073", // Laptop Computer
            "101398"  // Phased Motion Detector
    );

    private VampireWave9BFactories() {
    }

    /**
     * Builds the post-bleed steal ability of {@code Alex Wilkins} ({@code 200048}): if Alex
     * successfully bleeds, the target Methuselah can burn 1 additional pool to steal him after
     * resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alexWilkinsStealOption() {
        String actionId = "200048:steal_alex";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alex Wilkins: Burn 1 Pool to Steal Alex")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.optionalId(ALEX_WILKINS_STEAL_PLAYER).map(subject.id()::equals).orElse(false)
                        && game.view().player(subject.id()).pool() >= 1)
                .evaluate((game, av) -> av.provider().ifPresent(alex -> av.subject().ifPresent(targetPlayer -> {
                    alex.set(ALEX_WILKINS_STEAL_PLAYER, (UUID) null);
                    PlayerView thief = game.view().player(targetPlayer.id());
                    StandardGameActions.payPool(game, thief, 1);
                    StandardGameActions.transferPermanentControl(game, alex, thief);
                })));
    }

    /**
     * Builds the search-location action of {@code Danylo} ({@code 200319}): search your library
     * for a location (excluding locquipments), reveal it, and move it to your hand as an action
     * costing 1 pool (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder danyloSearchLocationAction() {
        String actionId = "200319:search_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Danylo: Search Library for a Location (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            if (ctrl == null) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            action.targetCard().ifPresent(card -> {
                                if (card instanceof CardView cv) {
                                    cv.set(Attributes.INDEX, ctrl.hand().size());
                                    cv.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                }
                            });
                            ctrl.shuffle(ctrl.library());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .library().stream()
                                .filter(VampireWave9BFactories::isPureLocationCard)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).pool() >= 1
                                && game.view().player(actor.controllerId()).library().stream()
                                        .anyMatch(VampireWave9BFactories::isPureLocationCard)));
    }

    private static boolean isPureLocationCard(View v) {
        return v.optionalCard()
                .map(c -> c.isLocation() && !isEquipmentCard(c))
                .orElse(false);
    }

    /**
     * Builds the steal-equipment action of {@code Darius Shirazi} ({@code 201640}): steal a
     * non-electronic, non-vehicle, non-weapon equipment as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dariusStealEquipmentAction() {
        String actionId = "201640:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Darius Shirazi: Steal Non-Electronic, Non-Vehicle, Non-Weapon Equipment")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View target = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || target == null) {
                                return;
                            }
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            target.set(Attributes.ATTACHED_TO, actor.id());
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isDariusStealTarget(actor.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.views().anyMatch(v -> isDariusStealTarget(actor.controllerId(), v))));
    }

    private static boolean isDariusStealTarget(UUID actorCtrlId, View v) {
        if (v == null || !v.isInPlay() || v.isContested()) {
            return false;
        }
        if (actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        Card card = v.optionalCard().orElse(null);
        if (card == null || !isEquipmentCard(card)) {
            return false;
        }
        return card.weaponDefinition().isEmpty() && !card.isVehicle() && !isElectronicEquipment(card);
    }

    private static boolean isElectronicEquipment(Card card) {
        if (ELECTRONIC_EQUIPMENT_IDS.contains(card.id())) {
            return true;
        }
        String lower = card.name() != null ? card.name().toLowerCase(Locale.ROOT) : "";
        return lower.contains("ir goggles")
                || lower.contains("laptop")
                || lower.contains("phased motion")
                || lower.contains("camera phone")
                || lower.contains("cell phone")
                || lower.contains("electronic")
                || lower.contains("computer")
                || lower.contains("radar");
    }

    /**
     * Builds the referendum action of {@code Dmitra Ilyanova} ({@code 200349}): call a referendum
     * to distribute 4 blood from the blood bank among one or more ready vampires as a +1 stealth
     * political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dmitraDistributeBloodPolitical() {
        String actionId = "200349:distribute_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dmitra Ilyanova: Call Referendum to Distribute 4 Blood (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200349:ref")
                        .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .exactTotal(av -> 4)
                                .minTargets(1)
                                .minPerTarget(1)
                                .unit("blood")
                                .build())
                        .resolvePassed((game, ref) -> {
                            String raw = ref.optionalString(Attributes.ALLOCATIONS).orElse("");
                            Map<UUID, Integer> alloc = StandardGameActions.parseAllocations(raw);
                            for (Map.Entry<UUID, Integer> entry : alloc.entrySet()) {
                                if (game.hasView(entry.getKey()) && entry.getValue() > 0) {
                                    View vamp = game.getView(entry.getKey());
                                    if (vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && isVampire().test(game, vamp)) {
                                        StandardGameActions.gainBloodCapped(vamp, entry.getValue());
                                    }
                                }
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
    }

    /**
     * Builds the combat press-grant ability of {@code Don Caravelli} ({@code 200360}): once each
     * combat involving another vampire you control, during the press step, Don can burn 1 blood
     * to give that vampire 1 press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder donCaravelliGivePress() {
        String actionId = "200360:give_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Don Caravelli: Burn 1 Blood to Give Controlled Vampire 1 Press")
                .combat(CombatEffectDefinition.builder("200360:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200360:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedInCombat(actionId)
                        && subject != null
                        && !subject.id().equals(provider.id())
                        && provider.controllerId().equals(subject.optionalId(Attributes.CONTROLLER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(don -> {
                    StandardGameActions.payBlood(don, 1);
                    don.markUsedInCombat(actionId);
                }));
    }

    /**
     * Builds the graft-counter action of {@code Dr. Morrow, The Skindoctor} ({@code 200381}):
     * put 1 graft counter on an ally as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder drMorrowGraftAction() {
        String actionId = "200381:graft_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dr. Morrow: Put 1 Graft Counter on an Ally")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> ally.set(
                                GRAFT_COUNTERS, ally.optionalInteger(GRAFT_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isReadyOpposingAlly(av.game(), actor.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views()
                                .anyMatch(v -> isReadyOpposingAlly(game, actor.controllerId(), v))));
    }

    private static boolean isReadyOpposingAlly(Game game, UUID actorCtrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isAlly().test(game, v);
    }

    /**
     * Builds the retrieve-political-card action of {@code Drozodny} ({@code 200389}): move a
     * political action card from your ash heap to your hand as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder drozodnyRetrievePoliticalAction() {
        String actionId = "200389:retrieve_political";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Drozodny: Move Political Action Card from Ash Heap to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> action.targetCard()
                                .ifPresent(card -> {
                                    if (card instanceof CardView cv
                                            && cv.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP) {
                                        cv.set(Attributes.INDEX, ctrl.hand().size());
                                        cv.moveTo(Region.HAND);
                                        ctrl.reconcile();
                                    }
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .ashHeap().stream()
                                .filter(VampireWave9BFactories::isPoliticalActionCard)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).ashHeap().stream()
                                        .anyMatch(VampireWave9BFactories::isPoliticalActionCard)));
    }

    private static boolean isPoliticalActionCard(View v) {
        return v.optionalCard()
                .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Builds the lock-to-unlock ability of {@code Fustuk} ({@code 200486}): lock Fustuk (even in
     * torpor) to unlock a Tremere antitribu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fustukLockToUnlockTremereAntitribu() {
        String actionId = "200486:unlock_tremere_anti";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fustuk: Lock to Unlock a Tremere antitribu")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(fustuk -> av.game().views()
                                .filter(v -> isLockedTremereAntitribu(av.game(), fustuk, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.views().anyMatch(v -> isLockedTremereAntitribu(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(fustuk -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            fustuk.set(Attributes.LOCKED, true);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

    private static boolean isLockedTremereAntitribu(Game game, View fustuk, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(fustuk.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && hasClan("Tremere antitribu").test(game, v);
    }

    /**
     * Builds the steal-blood-or-life action of {@code Gabrielle di Righetti} ({@code 200489}):
     * steal 2 blood or life (becoming blood) from a ready minion as a +1 stealth Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gabrielleStealBloodOrLifeAction() {
        String actionId = "200489:steal_blood_life";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gabrielle di Righetti: Steal 2 Blood or Life (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null) {
                                return;
                            }
                            if (isVampire().test(game, target)) {
                                int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) - stolen);
                                    StandardGameActions.gainBloodCapped(actor, stolen);
                                }
                            } else {
                                int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, currentLife);
                                if (stolen > 0) {
                                    int remaining = currentLife - stolen;
                                    if (remaining <= 0) {
                                        target.burn(Region.ASH_HEAP);
                                    } else {
                                        target.set(Attributes.LIFE, remaining);
                                    }
                                    StandardGameActions.gainBloodCapped(actor, stolen);
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v) || isAlly().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && (isVampire().test(game, v) || isAlly().test(game, v)))));
    }

    /**
     * Builds the unlock-phase ability of {@code Gerald FitzGerald} ({@code 200507}): during your
     * unlock phase, burn 1 blood to make a younger non-titled Sabbat vampire you control Black
     * Hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder geraldMakeBlackHand() {
        String actionId = "200507:make_black_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gerald FitzGerald: Burn 1 Blood to Make Younger Sabbat Vampire Black Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(gerald -> av.game().views()
                                .filter(v -> isGeraldBlackHandTarget(av.game(), gerald, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isGeraldBlackHandTarget(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(gerald -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(gerald, 1);
                            target.set(Card.BLACK_HAND, "true");
                            gerald.markUsedThisTurn(actionId);
                        })));
    }

    private static boolean isGeraldBlackHandTarget(Game game, View gerald, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(gerald.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && gerald.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && hasSect(Sect.SABBAT).test(game, v)
                && !isTitled().test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                        < gerald.integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Builds the special hunt action of {@code Giovanni del Georgio} ({@code 200521}): remove two
     * copies of the same card in your prey's ash heap from the game to hunt with +2 hunt as a
     * +1 stealth undirected action (once per turn).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder giovanniAshHeapHuntAction() {
        String actionId = "200521:ash_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giovanni del Georgio: Remove 2 Copies in Prey's Ash Heap for +2 Hunt (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.HUNT)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View chosen = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || chosen == null || ctrl.prey() == null) {
                                return;
                            }
                            String targetCardId = chosen.optionalString(Attributes.CARD_ID).orElse(null);
                            if (targetCardId == null) {
                                return;
                            }
                            List<CardView> copies = ctrl.prey().ashHeap().stream()
                                    .filter(c -> targetCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .limit(2)
                                    .toList();
                            if (copies.size() < 2) {
                                return;
                            }
                            for (CardView copy : copies) {
                                copy.moveTo(Region.REMOVED);
                            }
                            ctrl.prey().reconcile();
                            actor.markUsedThisTurn(actionId);
                            int amount = action.huntAmount() + 2;
                            StandardGameActions.gainBloodCapped(actor, amount);
                            VampireSpecialRules.onHuntBloodGained(game, action, actor, amount);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(actor -> duplicateCardsInPreyAshHeap(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !duplicateCardsInPreyAshHeap(game, actor).isEmpty()));
    }

    private static List<UUID> duplicateCardsInPreyAshHeap(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.prey() == null) {
            return List.of();
        }
        List<CardView> preyAsh = ctrl.prey().ashHeap();
        Map<String, Long> counts = preyAsh.stream()
                .map(c -> c.optionalString(Attributes.CARD_ID).orElse(""))
                .filter(id -> !id.isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return preyAsh.stream()
                .filter(c -> counts.getOrDefault(c.optionalString(Attributes.CARD_ID).orElse(""), 0L) >= 2)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the post-combat unlock ability of {@code Gold Pan Dan} ({@code 200527}): once each
     * turn, after a combat involving Dan ends, if the opposing minion is not ready, Dan can burn
     * 1 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder goldPanDanUnlock() {
        String actionId = "200527:post_combat_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gold Pan Dan: Burn 1 Blood to Unlock After Combat")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(GOLD_PAN_DAN_UNLOCK_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(dan -> {
                    StandardGameActions.payBlood(dan, 1);
                    dan.set(Attributes.LOCKED, false);
                    dan.set(GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                    dan.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the post-bleed mill ability of {@code Hecate} ({@code 200580}): burn the top card of
     * the target Methuselah's library after Hecate bleeds successfully.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder hecateBurnTopLibrary() {
        String actionId = "200580:burn_top_library";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hecate: Burn Top Card of Bled Methuselah's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    UUID targetPid = provider.optionalId(HECATE_BLEED_TARGET).orElse(null);
                    if (targetPid == null) {
                        return false;
                    }
                    PlayerView target = game.view().player(targetPid);
                    return target != null && !target.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(hecate -> {
                    UUID targetPid = hecate.optionalId(HECATE_BLEED_TARGET).orElse(null);
                    hecate.set(HECATE_BLEED_TARGET, (UUID) null);
                    if (targetPid != null) {
                        PlayerView target = game.view().player(targetPid);
                        if (target != null && !target.library().isEmpty()) {
                            CardView top = target.library().getFirst();
                            top.set(Attributes.INDEX, target.ashHeap().size());
                            top.moveTo(Region.ASH_HEAP);
                            target.reconcile();
                        }
                    }
                }));
    }

    /**
     * Builds the weapon cost discount {@link CostModifier} of {@code Izhim abd Azrael}
     * ({@code 200650}): weapons cost Izhim 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier izhimWeaponDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200650".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    || ctx.card().weaponDefinition().isEmpty()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the directed steal-equipment action of {@code Jayakumar} ({@code 200682}): steal an
     * equipment as a Ⓓ action that costs 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jayakumarStealEquipmentAction() {
        String actionId = "200682:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jayakumar: Steal an Equipment (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View target = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || target == null) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 2);
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            target.set(Attributes.ATTACHED_TO, actor.id());
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> v.optionalCard().map(VampireWave9BFactories::isEquipmentCard).orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalCard().map(VampireWave9BFactories::isEquipmentCard).orElse(false))));
    }

    private static boolean isEquipmentCard(Card card) {
        String type = card != null ? card.get(Card.TYPE) : null;
        return type != null && type.contains("Equipment");
    }
}
