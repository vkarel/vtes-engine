package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 9E Group 5 crypt vampires (17 special-text Group 5
 * vampires).
 */
public final class VampireWave9EFactories {

    /** Serialized integer attribute storing founder counters on {@code Gwen Brand}. */
    public static final String GWEN_FOUNDER_COUNTERS = "gwenFounderCounters";

    /** Serialized boolean attribute marking {@code Seterpenre}'s enter-play discipline search pending. */
    public static final String SETERPENRE_ENTER_PENDING = "seterpenreEnterPending";

    /** Serialized boolean attribute marking {@code Seterpenre}'s enter-play ability triggered once. */
    public static final String SETERPENRE_ENTER_SEEN = "seterpenreEnterSeen";

    /** Serialized boolean attribute marking {@code Verbruch}'s enter-play Tremere crypt search pending. */
    public static final String VERBRUCH_ENTER_PENDING = "verbruchEnterPending";

    /** Serialized boolean attribute marking {@code Verbruch}'s enter-play ability triggered once. */
    public static final String VERBRUCH_ENTER_SEEN = "verbruchEnterSeen";

    /** Serialized comma-separated UUID list of vampires who hunted this turn for {@code The Ankou}. */
    public static final String ANKOU_HUNTED_TARGETS = "ankouHuntedTargets";

    /** KRCG card IDs of grapple and aim combat cards (matching Sword of the Archangel). */
    private static final Set<String> GRAPPLE_OR_AIM_CARD_IDS = Set.of(
            "102373", "100850", "100959", "101209", "101771",
            "101938", "101939", "101940", "101941", "101942");

    private VampireWave9EFactories() {
    }

    /**
     * Builds the blood-hunt cancel ability of {@code Count Zaroff} ({@code 200297}): burn 1 pool
     * to cancel a blood hunt called on Zaroff and move him to the uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder countZaroffCancelBloodHunt() {
        String actionId = "200297:cancel_blood_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Count Zaroff: Burn 1 Pool to Cancel Blood Hunt and Move to Uncontrolled")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().player(subject.id()).pool() < 1) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.isBloodHunt()
                            && ref.optionalId(Attributes.TARGET_MINION)
                                    .map(provider.id()::equals)
                                    .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(zaroff -> {
                    PlayerView ctrl = game.view().player(zaroff.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    game.view().currentReferendum().ifPresent(ReferendumView::cancel);
                    for (View att : List.copyOf(zaroff.attachedViews())) {
                        zaroff.detachView(att);
                        att.burn(Region.ASH_HEAP);
                    }
                    zaroff.set(Attributes.LOCKED, false);
                    zaroff.moveTo(Region.UNCONTROLLED);
                    ctrl.reconcile();
                    game.reconcile();
                }));
    }

    /**
     * Builds the directed burn-blood-or-life action of {@code Fairuza} ({@code 200454}): burn
     * 1 blood or life from a minion controlled by your prey as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fairuzaBurnPreyMinionAction() {
        String actionId = "200454:burn_prey_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fairuza: Burn 1 Blood or Life from a Prey's Minion")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            if (isVampire().test(game, target)) {
                                if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(target, 1);
                                }
                            } else {
                                int life = target.optionalInteger(Attributes.LIFE, 0) - 1;
                                if (life <= 0) {
                                    target.burn(Region.ASH_HEAP);
                                } else {
                                    target.set(Attributes.LIFE, life);
                                }
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isReadyPreyMinion(av.game(), actor, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views()
                                .anyMatch(v -> isReadyPreyMinion(game, actor, v))));
    }

    private static boolean isReadyPreyMinion(Game game, View actor, View cand) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.prey() == null || cand == null || !cand.isInPlay() || cand.isContested()) {
            return false;
        }
        return cand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && ctrl.prey().id().equals(cand.optionalId(Attributes.CONTROLLER).orElse(null))
                && (isVampire().test(game, cand) || isAlly().test(game, cand));
    }

    /**
     * Builds the mandatory unlock-phase founder-counter ability of {@code Gwen Brand}
     * ({@code 200553}): if any other Methuselah controls a Gehenna event during your unlock phase,
     * put 1 founder counter on Gwen.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gwenBrandUnlockCounter() {
        String actionId = "200553:founder_counter";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gwen Brand: Add 1 Founder Counter (Opponent Controls Gehenna)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && game.views().anyMatch(v -> v.isInPlay()
                                && v.optionalCard().map(Card::isGehenna).orElse(false)
                                && !subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))))
                .evaluate((game, av) -> av.provider().ifPresent(gwen -> {
                    gwen.markUsedThisTurn(actionId);
                    gwen.set(GWEN_FOUNDER_COUNTERS, gwen.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) + 1);
                }));
    }

    /**
     * Builds a dynamic {@code +1} integer {@link AttributeEffect} active on {@code Gwen Brand}
     * while she has 4 or more founder counters.
     *
     * @param attributeName target attribute (e.g. {@link Attributes#BLEED_AMOUNT} or {@link Attributes#CAPACITY})
     * @param defaultValue  fallback base integer value
     * @return dynamic {@link AttributeEffect}
     */
    public static AttributeEffect gwenNumericBonusEffect(String attributeName, int defaultValue) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()
                        || host.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) < 4) {
                    return current;
                }
                int base = current != null && current.value() != null
                        ? Integer.parseInt(current.value())
                        : defaultValue;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 " + attributeName + " from Gwen Brand (4+ founders)");
            }
        };
    }

    /**
     * Builds a dynamic superior-discipline {@link AttributeEffect} active on {@code Gwen Brand}
     * while she has 4 or more founder counters.
     *
     * @param discipline full discipline name from {@link Disciplines}
     * @return dynamic {@link AttributeEffect}
     */
    public static AttributeEffect gwenDisciplineBonusEffect(String discipline) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return discipline;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()
                        || host.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) < 4) {
                    return current;
                }
                return (current != null ? current : Value.of(DisciplineLevel.SUPERIOR.toString()))
                        .alter(DisciplineLevel.SUPERIOR.toString(),
                                "Superior " + discipline + " from Gwen Brand (4+ founders)");
            }
        };
    }

    /**
     * Builds the uncontrolled blood-addition action of {@code Mary Anne Blaire} ({@code 200946}):
     * add 2 blood to a vampire in your uncontrolled region as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder maryAnneAddUncontrolledBlood() {
        String actionId = "200946:add_uncontrolled_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mary Anne Blaire: Add 2 Blood to Uncontrolled Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetCard().ifPresent(uncontrolled -> {
                            if (uncontrolled.optionalEnum(Attributes.REGION, Region.class, null)
                                    == Region.UNCONTROLLED) {
                                uncontrolled.set(Attributes.BLOOD,
                                        uncontrolled.optionalInteger(Attributes.BLOOD, 0) + 2);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .uncontrolled().stream()
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !game.view().player(actor.controllerId()).uncontrolled().isEmpty()));
    }

    /**
     * Builds the cancel-grapple-or-aim ability of {@code Michaela} ({@code 200983}): once each
     * combat, burn 1 blood to cancel a grapple or aim card as it is played by an opposing minion,
     * and its cost is not paid.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder michaelaCancelGrappleOrAim() {
        String actionId = "200983:cancel_grapple_or_aim";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Michaela: Burn 1 Blood to Cancel Opposing Grapple or Aim Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)
                            || provider.isUsedInCombat(actionId)) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (pending == null) {
                        return false;
                    }
                    UUID oppId = combat.opposingMinionId(provider.id());
                    if (!oppId.equals(pending.subjectId().orElse(null))) {
                        return false;
                    }
                    String playedCardId = pending.provider()
                            .flatMap(p -> p.optionalString(Attributes.CARD_ID))
                            .orElse(null);
                    return playedCardId != null && GRAPPLE_OR_AIM_CARD_IDS.contains(playedCardId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(michaela -> {
                    StandardGameActions.payBlood(michaela, 1);
                    michaela.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

    /**
     * Builds the once-per-combat Orun-lock ability of {@code Ngozi Ekwensu} ({@code 201053}):
     * lock an Orun attached to Ngozi to make damage from her hand strikes aggravated for the
     * current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ngoziLockOrunAggravated() {
        String actionId = "201053:lock_orun_agg";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ngozi Ekwensu: Lock Attached Orun for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder("201053:agg_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isUsedInCombat(actionId)
                                && findUnlockedAttachedOrun(subject) != null))
                .evaluate((game, av) -> av.subject().ifPresent(ngozi -> {
                    View orun = findUnlockedAttachedOrun(ngozi);
                    if (orun != null) {
                        orun.set(Attributes.LOCKED, true);
                        ngozi.markUsedInCombat(actionId);
                    }
                }));
    }

    private static View findUnlockedAttachedOrun(View ngozi) {
        return ngozi.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> v.optionalCard()
                        .map(c -> "101331".equals(c.id())
                                || (c.name() != null && c.name().equalsIgnoreCase("Orun")))
                        .orElse(false))
                .findFirst()
                .orElse(null);
    }

    /**
     * Builds the blocked-hunt pre-range damage combat effect of {@code Portia} ({@code 201131}):
     * whenever her hunt is blocked, she takes 1 environmental damage before range in round 1.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder portiaBlockedHuntDamage() {
        return CombatEffectDefinition.builder("201131:blocked_hunt_dmg")
                .duration(CombatEffectDuration.COMBAT)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(portia -> {
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act != null
                                    && act.actionKind() == ActionKind.HUNT
                                    && portia.id().equals(act.actingMinionId())) {
                                VampireWave9DFactories.applyOneDamageToMinion(game, portia);
                            }
                        }));
    }

    /**
     * Builds the enter-play discipline-attachment ability of {@code Seterpenre} ({@code 201269}):
     * put up to 4 master Discipline cards on him from hand, ash heap, and/or library (shuffle
     * afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder seterpenreEnterPlayDisciplines() {
        String actionId = "201269:enter_play_disciplines";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Seterpenre: Attach Up to 4 Master Discipline Cards from Hand, Ash Heap, or Library")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP, Region.LIBRARY)
                        .selections(1, 4)
                        .candidates(av -> av.provider().map(seter -> findEligibleDisciplineCards(av.game(), seter))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(SETERPENRE_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findEligibleDisciplineCards(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(seter -> {
                    seter.set(SETERPENRE_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(seter.controllerId());
                    List<UUID> ids = parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    boolean touchedLibrary = false;
                    for (UUID cid : ids) {
                        if (!game.hasView(cid)) {
                            continue;
                        }
                        CardView card = game.getView(cid, CardView.class);
                        if (!StandardGameActions.isDisciplineCard(card)) {
                            continue;
                        }
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY) {
                            touchedLibrary = true;
                        }
                        card.moveTo(Region.IN_PLAY);
                        seter.attachView(card);
                    }
                    if (touchedLibrary && ctrl != null) {
                        ctrl.shuffle(ctrl.library());
                    }
                    if (ctrl != null) {
                        ctrl.reconcile();
                    }
                    game.reconcile();
                }));
    }

    private static List<UUID> findEligibleDisciplineCards(Game game, View seter) {
        PlayerView ctrl = game.view().player(seter.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (CardView c : ctrl.hand()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.ashHeap()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.library()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        return out;
    }

    /**
     * Builds the capacity-neutralization {@link AttributeEffect} of {@code Seterpenre}
     * ({@code 201269}): discipline cards attached to Seterpenre do not increase his capacity.
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#CAPACITY}
     */
    public static AttributeEffect seterpenreIgnoreDisciplineCapacityEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()) {
                    return current;
                }
                int discCount = (int) host.attachedViews().stream()
                        .filter(View::isInPlay)
                        .filter(StandardGameActions::isDisciplineCard)
                        .count();
                if (discCount <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 10;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base - discCount),
                                "Seterpenre ignores capacity bonus from " + discCount + " discipline card(s)");
            }
        };
    }

    /**
     * Builds the burn-hunting-vampire action of {@code The Ankou} ({@code 200101}): if any
     * vampire successfully hunts while The Ankou is ready and unlocked, The Ankou can burn that
     * vampire as a Ⓓ action that turn (even on another Methuselah's turn).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theAnkouBurnHunterAction() {
        String actionId = "200101:burn_hunter";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Ankou: Burn a Vampire That Hunted This Turn")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            target.burn(Region.ASH_HEAP);
                            game.reconcile();
                        })))
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(ankou -> ankouEligibleTargets(av.game(), ankou))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isReadyAndUnlocked(),
                        (game, ankou) -> ankou != null && !ankouEligibleTargets(game, ankou).isEmpty()));
    }

    private static List<UUID> ankouEligibleTargets(Game game, View ankou) {
        List<UUID> tracked = parseUuidList(ankou.optionalString(ANKOU_HUNTED_TARGETS).orElse(""));
        return tracked.stream()
                .filter(game::hasView)
                .filter(id -> {
                    View v = game.getView(id);
                    return v.isInPlay()
                            && !v.isContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.id().equals(ankou.id());
                })
                .toList();
    }

    /**
     * Builds the enter-play crypt-search ability of {@code Verbruch} ({@code 201436}): as Verbruch
     * enters play, search your crypt for a Tremere, reveal them, and move them to your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder verbruchSearchTremereCrypt() {
        String actionId = "201436:search_tremere_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Verbruch: Search Crypt for a Tremere and Move to Uncontrolled")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.provider().map(v -> findTremereInCrypt(av.game(), v)).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(VERBRUCH_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findTremereInCrypt(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(verbruch -> {
                    verbruch.set(VERBRUCH_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(verbruch.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .ifPresent(trem -> {
                                if (trem.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT) {
                                    trem.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                    trem.moveTo(Region.UNCONTROLLED);
                                    ctrl.shuffle(ctrl.crypt());
                                    ctrl.reconcile();
                                }
                            });
                }));
    }

    private static List<UUID> findTremereInCrypt(Game game, View verbruch) {
        PlayerView ctrl = game.view().player(verbruch.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> hasClan("Tremere").test(game, c))
                .map(View::id)
                .toList();
    }

    private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            UUID id = Conversions.toId(token.trim());
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }
}
