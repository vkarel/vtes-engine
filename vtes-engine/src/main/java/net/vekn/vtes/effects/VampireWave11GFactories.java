package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11G.
 * <p>
 * Covers 10 Group 2 Part 1 vampires:
 * <ul>
 *   <li>{@code 200466} Fida'i (does not unlock as normal via {@link VampireLifecycleRules}; during controller's unlock phase, a ready controlled Banu Haqim with capacity &ge; 7 can burn 1 blood to unlock this Fida'i)</li>
 *   <li>{@code 200477} Franciscus (burned without going to torpor if taking &gt; 3 damage in a single combat via {@link VampireCombatRules})</li>
 *   <li>{@code 200614} Husamettin (after burning a vampire with a contract on them, search library for a Master: Discipline card and put it on him, then shuffle)</li>
 *   <li>{@code 200616} Ian Forestal (plays Discipline cards as basic; each attached Master: Discipline card grants superior via {@link CardRequirements})</li>
 *   <li>{@code 200653} Jack Dawson (when moved from uncontrolled to ready, may equip a weapon card from hand paying normal cost)</li>
 *   <li>{@code 200654} Jack Dawson (ADV) (burn 1 blood for 1 limited additional strike usable only with a weapon he used this round; first strike vs werewolves via {@link VampireCombatRules})</li>
 *   <li>{@code 200670} Jan Pieterzoon (ADV) (burn 3 blood to cancel a Gehenna card as played; [MERGED] +3 votes while Independent or Anarch and any Gehenna cards are in play via {@link VampireReferendumRules})</li>
 *   <li>{@code 200705} Jimmy Dunn (cannot be contested; if a second Jimmy enters play, burn the first Jimmy instead of contesting via {@link Game#checkContest} and {@link VampireLifecycleRules})</li>
 *   <li>{@code 200770} Kemintiri (ADV) ([MERGED] 3 votes titled via {@link VampireReferendumRules}; meets Camarilla, Ventrue, and/or Justicar requirements via {@link CardRequirements})</li>
 *   <li>{@code 200788} Klaus van der Veken (cancel the effects of one of your prey's hunting grounds during prey's unlock phase)</li>
 * </ul>
 */
public final class VampireWave11GFactories {

    /** Combat integer attribute accumulating unprevented damage inflicted on {@code Franciscus} ({@code 200477}) during the current combat. */
    public static final String FRANCISCUS_COMBAT_DAMAGE = "franciscusCombatDamage";

    /** Minion integer attribute counting pending library Master: Discipline searches earned by {@code Husamettin} ({@code 200614}). */
    public static final String HUSAMETTIN_DISCIPLINE_SEARCH_COUNT = "husamettinDisciplineSearchCount";

    /** Argument key storing the library Master: Discipline card UUID chosen by {@code Husamettin} ({@code 200614}). */
    public static final String HUSAMETTIN_DISCIPLINE_CARD = "husamettinDisciplineCard";

    /** Boolean flag tracking that {@code Jack Dawson} ({@code 200653}) was observed in the uncontrolled region. */
    public static final String JACK_DAWSON_WAS_UNCONTROLLED = "jackDawsonWasUncontrolled";

    /** Boolean flag indicating {@code Jack Dawson}'s ({@code 200653}) on-ready weapon equip trigger has already been armed. */
    public static final String JACK_DAWSON_EQUIP_HANDLED = "jackDawsonEquipHandled";

    /** Boolean flag indicating {@code Jack Dawson} ({@code 200653}) may currently equip a weapon from hand after entering ready. */
    public static final String JACK_DAWSON_EQUIP_READY = "jackDawsonEquipReady";

    /** Monotonic enter-play sequence attribute used to identify the older {@code Jimmy Dunn} ({@code 200705}) to burn instead of contesting. */
    public static final String JIMMY_DUNN_ENTER_SEQ = "jimmyDunnEnterSeq";

    /** Minion boolean attribute recording that {@code Klaus van der Veken} ({@code 200788}) already cancelled one of his prey's hunting grounds this turn. */
    public static final String KLAUS_CANCELLED_THIS_TURN = "klausCancelledThisTurn";

    /** Known KRCG card IDs of Contract cards that attach to minions ({@code Husamettin} {@code 200614}). */
    public static final Set<String> CONTRACT_CARD_IDS = Set.of(
            "100355", // Clandestine Contract
            "100420", // Contract
            "100546", // Dirty Contract
            "100880", // Hand Contract
            "101487"  // Priority Contract
    );

    private VampireWave11GFactories() {
    }

    /**
     * Tests whether {@code view} represents a Contract card (by known KRCG ID, subtype, or name).
     *
     * @param view attached card view, may be null
     * @return {@code true} if {@code view} is a Contract card
     */
    public static boolean isContractCard(View view) {
        if (view == null || !view.isInPlay()) {
            return false;
        }
        String cardId = view.optionalString(Attributes.CARD_ID).orElse(null);
        if (cardId != null && CONTRACT_CARD_IDS.contains(cardId)) {
            return true;
        }
        Card card = view.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        String subtype = card.get(Card.SUBTYPE);
        if (subtype != null && subtype.toLowerCase(Locale.ROOT).contains("contract")) {
            return true;
        }
        String name = card.name();
        return name != null && name.toLowerCase(Locale.ROOT).contains("contract");
    }

    /**
     * Builds the unlock-phase ability of {@code Fida'i} ({@code 200466}): during controller's
     * unlock phase, any ready Banu Haqim controlled by Fida'i's controller with capacity 7 or more
     * can burn 1 blood to unlock this Fida'i.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fidaiUnlockByElderBanuHaqim() {
        return GameActionDefinitionBuilder.create("200466:unlock_fidai")
                .name("Fida'i: Burn 1 Blood from Ready Banu Haqim (Cap 7+) to Unlock")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(fidai -> findEligibleBanuHaqimUnlockers(av.game(), fidai))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findEligibleBanuHaqimUnlockers(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(fidai -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(elder -> {
                            if (elder.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(elder, 1);
                            fidai.set(Attributes.LOCKED, false);
                        })));
    }

    private static List<UUID> findEligibleBanuHaqimUnlockers(Game game, View fidai) {
        UUID ctrlId = fidai.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Banu Haqim").test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 7)
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the library-search ability of {@code Husamettin} ({@code 200614}): after Husamettin
     * burns a vampire with a contract on them, search controller's library for a Master: Discipline
     * card and put it on him (shuffling afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder husamettinSearchDiscipline() {
        return GameActionDefinitionBuilder.create("200614:search_discipline")
                .name("Husamettin: Search Library for Master Discipline Card")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(HUSAMETTIN_DISCIPLINE_CARD)
                        .description("Choose a Master: Discipline card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(h -> findEligibleLibraryDisciplineCards(av.game(), h))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0) > 0
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findEligibleLibraryDisciplineCards(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(husamettin -> {
                    int remaining = husamettin.optionalInteger(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0);
                    if (remaining <= 0) {
                        return;
                    }
                    View chosen = av.optionalId(HUSAMETTIN_DISCIPLINE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    PlayerView ctrl = game.view().player(husamettin.controllerId());
                    if (chosen == null || ctrl == null) {
                        return;
                    }
                    String granted = chosen.optionalCard()
                            .map(c -> c.get(Card.DISCIPLINE_GRANTED))
                            .orElse(null);
                    if (granted != null && !granted.isBlank()) {
                        if (!StandardGameActions.applyDisciplineMaster(game, husamettin, chosen, granted)) {
                            return;
                        }
                    } else {
                        chosen.moveTo(Region.IN_PLAY);
                        husamettin.attachView(chosen);
                    }
                    game.checkContest(chosen);
                    int next = remaining - 1;
                    husamettin.set(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, next > 0 ? String.valueOf(next) : null);
                    shuffleLibrary(ctrl);
                    husamettin.reconcile();
                    ctrl.reconcile();
                }));
    }

    private static List<UUID> findEligibleLibraryDisciplineCards(Game game, View husamettin) {
        PlayerView ctrl = game.view().player(husamettin.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> {
                    Card card = c.optionalCard().orElse(null);
                    if (card == null || (!card.isDisciplineMaster() && !StandardGameActions.isDisciplineCard(c))) {
                        return false;
                    }
                    String granted = card.get(Card.DISCIPLINE_GRANTED);
                    return granted == null || granted.isBlank()
                            || CardRequirements.canReceiveDisciplineMaster(granted).test(game, husamettin);
                })
                .map(View::id)
                .toList();
    }

    private static void shuffleLibrary(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.library());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }

    /**
     * Builds the on-ready weapon equip ability of {@code Jack Dawson} ({@code 200653}): when moved
     * from uncontrolled to ready, controller may equip him with a weapon card from hand (paying
     * normal blood/pool cost).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jackDawsonEquipWeaponOnReady() {
        return GameActionDefinitionBuilder.create("200653:equip_weapon_on_ready")
                .name("Jack Dawson: Equip Weapon from Hand on Entering Ready")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(j -> findAffordableWeaponsInHand(av.game(), j))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(JACK_DAWSON_EQUIP_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findAffordableWeaponsInHand(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jack -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(jack.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            if (ctrl == null || def == null) {
                                return;
                            }
                            int bloodCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
                            int poolCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
                            if (jack.optionalInteger(Attributes.BLOOD, 0) < bloodCost || ctrl.pool() < poolCost) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(jack, bloodCost);
                            }
                            if (poolCost > 0) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            weapon.moveTo(Region.READY);
                            jack.attachView(weapon);
                            game.checkContest(weapon);
                            jack.set(JACK_DAWSON_EQUIP_READY, (String) null);
                            game.reconcile();
                        })));
    }

    private static List<UUID> findAffordableWeaponsInHand(Game game, View jack) {
        PlayerView ctrl = game.view().player(jack.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int blood = jack.optionalInteger(Attributes.BLOOD, 0);
        int pool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> card.weaponDefinition().isPresent()
                        && CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST) <= blood
                        && CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) <= pool).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the weapon additional-strike ability of {@code Jack Dawson (ADV)} ({@code 200654}):
     * burn 1 blood to get 1 limited additional strike, only usable to strike with a weapon he used
     * this round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jackDawsonAdvWeaponAdditionalStrike() {
        String actionId = "200654:weapon_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jack Dawson (ADV): Burn 1 Blood for 1 Limited Additional Strike with Used Weapon")
                .combat(CombatEffectDefinition.builder("200654:weapon_add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(jackId -> {
                            View jack = game.hasView(jackId) ? game.getView(jackId) : null;
                            UUID usedWeaponId = findWeaponUsedThisRound(combat, jack).orElse(null);
                            if (jack == null
                                    || usedWeaponId == null
                                    || jack.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !combat.canGainLimitedAdditionalStrike(jackId)) {
                                return;
                            }
                            StandardGameActions.payBlood(jack, 1);
                            combat.addLimitedAdditionalStrike(jackId);
                            combat.set(combat.isActingMinion(jackId)
                                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, usedWeaponId);
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .filter(c -> c.canGainLimitedAdditionalStrike(subject.id()))
                                        .flatMap(c -> findWeaponUsedThisRound(c, subject))
                                        .isPresent()));
    }

    private static Optional<UUID> findWeaponUsedThisRound(CombatView combat, View jack) {
        if (combat == null || jack == null) {
            return Optional.empty();
        }
        Optional<UUID> declaredWeapon = combat.declaredStrike(jack.id())
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .filter(wid -> jack.attachedViews().stream()
                        .anyMatch(att -> wid.equals(att.id()) && att.isInPlay() && !att.isContested()));
        if (declaredWeapon.isPresent()) {
            return declaredWeapon;
        }
        return jack.attachedViews().stream()
                .filter(att -> att.isInPlay() && !att.isContested())
                .filter(att -> att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .map(View::id)
                .filter(combat::hasUsedWeaponThisRound)
                .findFirst();
    }

    /**
     * Builds the Gehenna cancellation ability of {@code Jan Pieterzoon (ADV)} ({@code 200670}):
     * burn 3 blood to cancel a Gehenna card as it is played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder janPieterzoonAdvCancelGehenna() {
        return GameActionDefinitionBuilder.create("200670:cancel_gehenna")
                .name("Jan Pieterzoon (ADV): Burn 3 Blood to Cancel Gehenna Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 3
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inWindow(GameWindow.CANCEL_WINDOW).test(game, subject)
                        && hasPriority().test(game, subject)
                        && isCancelWindowGehennaCard(game))
                .evaluate((game, av) -> av.provider().ifPresent(jan -> {
                    if (jan.optionalInteger(Attributes.BLOOD, 0) < 3) {
                        return;
                    }
                    StandardGameActions.payBlood(jan, 3);
                    av.cancelParent();
                }));
    }

    private static boolean isCancelWindowGehennaCard(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        return parent.provider().flatMap(View::optionalCard)
                .or(() -> parent.subject().flatMap(View::optionalCard))
                .map(Card::isGehenna)
                .orElse(false);
    }

    /**
     * Builds the hunting-ground cancellation ability of {@code Klaus van der Veken}
     * ({@code 200788}): during prey's unlock phase, cancel the effects of one of prey's hunting
     * grounds for that unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder klausCancelPreyHuntingGround() {
        return GameActionDefinitionBuilder.create("200788:cancel_prey_hunting_ground")
                .name("Klaus van der Veken: Cancel One of Your Prey's Hunting Grounds")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.provider()
                                .map(klaus -> findCancellablePreyHuntingGrounds(av.game(), klaus))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    if (prey == null || prey.isOusted() || !prey.id().equals(activeId)) {
                        return false;
                    }
                    if (provider.optionalBoolean(KLAUS_CANCELLED_THIS_TURN, false)) {
                        return false;
                    }
                    return !findCancellablePreyHuntingGrounds(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(klaus -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(hg -> {
                            hg.set(Attributes.HUNTING_GROUND_USED, 1);
                            klaus.set(KLAUS_CANCELLED_THIS_TURN, true);
                        })));
    }

    private static List<UUID> findCancellablePreyHuntingGrounds(Game game, View klaus) {
        PlayerView ctrl = game.view().player(klaus.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isHuntingGround).orElse(false))
                .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0)
                .map(View::id)
                .toList();
    }
}
