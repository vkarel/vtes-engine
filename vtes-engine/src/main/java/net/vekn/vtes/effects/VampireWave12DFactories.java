package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 Part 2 vampire special-text abilities introduced in Wave 12D.
 * <p>
 * Covers 20 Group 2 Part 2 vampires:
 * <ul>
 *   <li>{@code 200793} Krassimir (once/turn unlock and end action before block resolution; cannot use {@code [cel]} cards)</li>
 *   <li>{@code 200811} Lambach (ADV) (+1 stealth search library for Eye of Hazimel and equip free; MERGED unlock after putting vampire in play)</li>
 *   <li>{@code 200824} Le Dinh Tho (+1 stealth D look at another Methuselah's hand &amp; discard 1 card; -1 stealth hunting)</li>
 *   <li>{@code 200826} Leandro (other Methuselah's unlock phase: burn 1 pool or lose all transfers in next influence phase)</li>
 *   <li>{@code 200830} Lena Rowe (cannot receive any title via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200899} Makarios, The Seducer (D action put seduction counter on prey's Ventrue/Brujah; burn as action; cannot be blocked by them)</li>
 *   <li>{@code 200913} Marciana Giovanni, Investigator (bleed actions cost +1 blood; lock during action to let non-Sabbat vampire burn 1 blood for +1 intercept)</li>
 *   <li>{@code 201520} Nefertiti (ADV) (+1 stealth search crypt for Aabbt Kindred to uncontrolled; MERGED unlock in minion phase)</li>
 *   <li>{@code 201094} Pariah (master phase discard master or lock; no undirected actions except hunt; D enter combat with any minion)</li>
 *   <li>{@code 201136} Pugfar (Flight; burn 1 blood to give controlled Tremere antitribu a press)</li>
 *   <li>{@code 201137} Qadir ul-Ghani (+1 stealth 1-blood action: change clan to any other clan)</li>
 *   <li>{@code 201143} Qufur am-Heru (if burned from play, move from ash heap to uncontrolled during next influence phase)</li>
 *   <li>{@code 201173} Reg Driscoll (after successful equip, move equipment to any ready minion you control)</li>
 *   <li>{@code 201243} Sarrasine (ADV) (MERGED unlock phase put 1 corruption counter on prey's minion)</li>
 *   <li>{@code 201244} Sascha Vykos (once/turn after opposing vampire in combat goes to torpor, +2 hand size until EOT)</li>
 *   <li>{@code 201245} Sascha Vykos (ADV) (draw 1 card after another Methuselah plays a master; MERGED Sabbat Cardinal)</li>
 *   <li>{@code 201312} Stanislava (opposing retainers lose abilities in combat; allies cannot block her)</li>
 *   <li>{@code 201327} Sutekh, The Dark God (+1 pool after any successful recruit of a mummy ally; unlock phase move 1 blood between Sutekh &amp; another Ministry)</li>
 *   <li>{@code 201359} Terry (once/combat burn 1 blood for a press)</li>
 *   <li>{@code 201378} Tom (cards requiring {@code [san]} cost +1 blood)</li>
 * </ul>
 */
public final class VampireWave12DFactories {

    /** KRCG card ID for {@code Eye of Hazimel} ({@code Lambach (ADV)} {@code 200811}). */
    public static final String CARD_EYE_OF_HAZIMEL = "100678";

    /** KRCG card ID for {@code Aabbt Kindred} ({@code Nefertiti (ADV)} {@code 201520}). */
    public static final String CARD_AABBT_KINDRED = "200001";

    /** Choice argument key for {@code Leandro} ({@code 200826}) unlock-phase penalty choice. */
    public static final String LEANDRO_CHOICE = "leandroChoice";

    /** Player boolean flag indicating {@code Leandro} ({@code 200826}) unlock-phase choice is pending. */
    public static final String LEANDRO_CHOICE_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("leandroChoicePending");

    /** Player boolean flag causing loss of all transfers in next influence phase ({@code Leandro} {@code 200826}). */
    public static final String LEANDRO_LOSE_TRANSFERS = "leandroLoseTransfers";

    /** Minion integer counter tracking seduction counters from {@code Makarios, The Seducer} ({@code 200899}). */
    public static final String MAKARIOS_SEDUCTION_COUNTERS = "makariosSeductionCounters";

    /** Action UUID attribute storing vampire chosen by {@code Marciana Giovanni} ({@code 200913}) for +1 intercept. */
    public static final String MARCIANA_INTERCEPT_TARGET = "marcianaInterceptTarget";

    /** Action UUID attribute storing vampire who burned 1 blood via {@code Marciana Giovanni} ({@code 200913}). */
    public static final String MARCIANA_INTERCEPT_RECIPIENT = "marcianaInterceptRecipient";

    /** Action integer bonus intercept granted by {@code Marciana Giovanni} ({@code 200913}) to {@link #MARCIANA_INTERCEPT_RECIPIENT}. */
    public static final String MARCIANA_INTERCEPT_BONUS = "marcianaInterceptBonus";

    /** Choice argument key for {@code Qadir ul-Ghani} ({@code 201137}) new clan selection. */
    public static final String QADIR_NEW_CLAN = "qadirNewClan";

    /** Boolean flag on {@code Qufur am-Heru} ({@code 201143}) allowing return from ash heap in next influence phase. */
    public static final String QUFUR_RETURN_ELIGIBLE = MarkerLifetime.DISCARD_PHASE_END_OWNER.key("qufurReturnEligible");

    /** UUID attribute on {@code Reg Driscoll} ({@code 201173}) tracking just-equipped equipment movable to another minion. */
    public static final String REG_DRISCOLL_EQUIPPED_CARD = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("regDriscollEquippedCard");

    /** Boolean flag on {@code Sascha Vykos} ({@code 201244}) arming the +2 hand size EOT bonus after combat torpor. */
    public static final String SASCHA_HAND_SIZE_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeReady");

    /** Boolean flag on {@code Sascha Vykos} ({@code 201244}) tracking once-per-turn hand size bonus usage. */
    public static final String SASCHA_HAND_SIZE_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeUsed");

    /** Integer counter on {@code Sascha Vykos (ADV)} ({@code 201245}) tracking pending optional draws after opposing masters. */
    public static final String SASCHA_ADV_DRAW_COUNT = "saschaAdvDrawCount";

    /** Choice argument key for {@code Sutekh} ({@code 201327}) unlock-phase blood movement direction. */
    public static final String SUTEKH_DIRECTION = "sutekhDirection";

    /** Argument key for library/crypt card search target in Wave 12D actions. */
    public static final String SEARCH_CARD = "searchCard";

    private VampireWave12DFactories() {
    }

    /**
     * Builds the once-per-turn block-escape ability of {@code Krassimir} ({@code 200793}):
     * if Krassimir is blocked, he can unlock and end the action before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krassimirEscapeBlock() {
        String actionId = "200793:escape_block";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Krassimir: Unlock and End Blocked Action")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedThisTurn(actionId)) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !subject.id().equals(act.actingMinionId())
                                    || act.blockingMinionId().isEmpty()) {
                                return false;
                            }
                            return act.state() == ActionState.ACTION_BLOCKED
                                    || (act.state() == ActionState.BLOCK_ATTEMPT
                                            && act.intercept() >= act.stealth());
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(krassimir -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act == null) {
                        return;
                    }
                    krassimir.set(Attributes.LOCKED, false);
                    krassimir.markUsedThisTurn(actionId);
                    act.failFromEffect();
                }));
    }

    /**
     * Builds the {@code +1} stealth search-and-equip action of {@code Lambach (ADV)}
     * ({@code 200811}): search library for {@code Eye of Hazimel} ({@code 100678}) and equip it
     * at no cost (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lambachAdvSearchEyeOfHazimel() {
        return GameActionDefinitionBuilder.create("200811:search_eye_of_hazimel")
                .name("Lambach (ADV): Search Library for Eye of Hazimel and Equip Free (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View lambach = action.actingMinion().orElse(null);
                            View eye = action.optionalId(SEARCH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (lambach == null || eye == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(lambach.controllerId());
                            eye.set(Attributes.CONTROLLER, lambach.controllerId());
                            eye.moveTo(Region.IN_PLAY);
                            lambach.attachView(eye);
                            if (ctrl != null) {
                                shuffleLibrary(ctrl);
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(SEARCH_CARD)
                        .description("Choose Eye of Hazimel from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject()
                                .map(l -> findLibraryCardsById(av.game(), l.controllerId(), CARD_EYE_OF_HAZIMEL))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findLibraryCardsById(game, subject.controllerId(), CARD_EYE_OF_HAZIMEL).isEmpty()));
    }

    /**
     * Builds the optional {@code [MERGED]} post-action unlock ability of {@code Lambach (ADV)}
     * ({@code 200811}): in the {@link ActionState#POST_ACTION} step after Lambach successfully
     * performs an action to put a vampire in play, Lambach can unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lambachAdvMergedPostActionUnlock() {
        String actionId = "200811:merged_post_action_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lambach (ADV) [MERGED]: Unlock After Putting Vampire in Play")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    return provider.id().equals(action.actingMinionId())
                            && action.definition().putsVampireInPlay();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lambach -> {
                    lambach.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the {@code +1} stealth directed hand-discard action of {@code Le Dinh Tho}
     * ({@code 200824}): look at another Methuselah's hand and discard 1 card from it (that
     * Methuselah draws back up to hand size).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder leDinhThoDiscardHandCard() {
        return GameActionDefinitionBuilder.create("200824:discard_hand_card")
                .name("Le Dinh Tho: Discard a Card from Another Methuselah's Hand (+1 Stealth D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            PlayerView target = action.targetPlayerId()
                                    .map(game.view()::player)
                                    .filter(p -> !p.isOusted())
                                    .orElse(null);
                            View card = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (target == null || card == null
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                                return;
                            }
                            card.moveTo(Region.ASH_HEAP);
                            card.set(Attributes.INDEX, target.ashHeap().size());
                            target.reconcile();
                            while (target.hand().size() < target.handSize() && !target.library().isEmpty()) {
                                drawTopLibraryCard(target);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(tho -> findOtherPlayersWithHand(av.game(), tho.controllerId()))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.optionalId(Attributes.TARGET_PLAYER)
                                .map(av.game().view()::player)
                                .map(p -> p.hand().stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findOtherPlayersWithHand(game, subject.controllerId()).isEmpty()));
    }

    private static List<UUID> findOtherPlayersWithHand(Game game, UUID actorCtrl) {
        if (game.view().players() == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(actorCtrl) && !p.hand().isEmpty())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase penalty choice of {@code Leandro} ({@code 200826}): during each
     * other Methuselah's unlock phase while Leandro is ready, that Methuselah chooses either to
     * burn 1 pool or to lose all transfers during their next influence phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder leandroUnlockChoice() {
        return GameActionDefinitionBuilder.create("200826:unlock_choice")
                .name("Leandro: Burn 1 Pool or Lose All Transfers")
                .use()
                .argument(OptionChoiceArgument.builder(LEANDRO_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 pool or lose all transfers")
                        .options(av -> av.subject()
                                .filter(PlayerView.class::isInstance)
                                .map(PlayerView.class::cast)
                                .map(p -> p.pool() >= 1
                                        ? List.of(
                                                new ArgumentPromptSpec.OptionItem("burn_pool", "Burn 1 pool"),
                                                new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers"))
                                        : List.of(
                                                new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers")))
                                .orElse(List.of(new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers"))))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView p
                        && !p.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, p)
                        && p.optionalBoolean(LEANDRO_CHOICE_PENDING, false))
                .evaluate((game, av) -> av.subject()
                        .filter(PlayerView.class::isInstance)
                        .map(PlayerView.class::cast)
                        .ifPresent(p -> {
                            String choice = av.optionalString(LEANDRO_CHOICE).orElse("lose_transfers");
                            if ("burn_pool".equals(choice) && p.pool() >= 1) {
                                StandardGameActions.payPool(game, p, 1);
                            } else {
                                p.set(LEANDRO_LOSE_TRANSFERS, true);
                            }
                            p.set(LEANDRO_CHOICE_PENDING, (String) null);
                        }));
    }

    /**
     * Builds the directed seduction-counter action of {@code Makarios, The Seducer}
     * ({@code 200899}): put a seduction counter on a Ventrue or Brujah controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder makariosPutSeductionCounter() {
        return GameActionDefinitionBuilder.create("200899:put_seduction")
                .name("Makarios: Put Seduction Counter on Prey's Ventrue or Brujah (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(
                                        MAKARIOS_SEDUCTION_COUNTERS,
                                        target.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(m -> findPreyVentrueOrBrujah(av.game(), m))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyVentrueOrBrujah(game, subject).isEmpty()));
    }

    /**
     * Builds the undirected action allowing a seduced vampire to burn a seduction counter placed
     * by {@code Makarios, The Seducer} ({@code 200899}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder makariosBurnSeductionCounter() {
        return GameActionDefinitionBuilder.create("200899:burn_seduction")
                .name("Burn Seduction Counter")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            int cur = actor.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0);
                            if (cur > 1) {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, cur - 1);
                            } else {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, (String) null);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && subject.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0) > 0));
    }

    private static List<UUID> findPreyVentrueOrBrujah(Game game, View makarios) {
        PlayerView ctrl = game.view().player(makarios.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Ventrue").test(game, v) || hasClan("Brujah").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the action-window intercept-grant ability of {@code Marciana Giovanni, Investigator}
     * ({@code 200913}): during an action, lock Marciana and choose a non-Sabbat vampire to allow
     * that vampire to burn 1 blood to get {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marcianaGrantIntercept() {
        return GameActionDefinitionBuilder.create("200913:grant_intercept")
                .name("Marciana Giovanni: Lock to Allow Non-Sabbat Vampire +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyNonSabbatVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction().isPresent()
                        && !findReadyNonSabbatVampires(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(marciana -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (act == null || targetId == null) {
                        return;
                    }
                    marciana.set(Attributes.LOCKED, true);
                    act.set(MARCIANA_INTERCEPT_TARGET, targetId);
                }));
    }

    /**
     * Builds the burn-1-blood-for-+1-intercept follow-up usable by the vampire chosen by
     * {@code Marciana Giovanni, Investigator} ({@code 200913}) during the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marcianaUseIntercept() {
        return GameActionDefinitionBuilder.create("200913:use_intercept")
                .name("Marciana Giovanni Grant: Burn 1 Blood for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            return act != null
                                    && act.optionalId(MARCIANA_INTERCEPT_TARGET)
                                            .map(subject.id()::equals)
                                            .orElse(false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act == null || vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    act.set(MARCIANA_INTERCEPT_RECIPIENT, vamp.id());
                    act.set(MARCIANA_INTERCEPT_BONUS,
                            act.optionalInteger(MARCIANA_INTERCEPT_BONUS, 0) + 1);
                    act.set(MARCIANA_INTERCEPT_TARGET, (UUID) null);
                }));
    }

    private static List<UUID> findReadyNonSabbatVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code +1} stealth crypt-search action of {@code Nefertiti (ADV)}
     * ({@code 201520}): search crypt for {@code Aabbt Kindred} ({@code 200001}), shuffle, reveal,
     * and move it to controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nefertitiAdvSearchAabbtKindred() {
        return GameActionDefinitionBuilder.create("201520:search_aabbt_kindred")
                .name("Nefertiti (ADV): Search Crypt for Aabbt Kindred (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View nef = action.actingMinion().orElse(null);
                            View aabbt = action.optionalId(SEARCH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (nef == null || aabbt == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(nef.controllerId());
                            aabbt.moveTo(Region.UNCONTROLLED);
                            aabbt.set(Attributes.BLOOD, 0);
                            if (ctrl != null) {
                                shuffleCrypt(ctrl);
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(SEARCH_CARD)
                        .description("Choose an Aabbt Kindred card from your crypt")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.subject()
                                .map(n -> findCryptCardsById(av.game(), n.controllerId(), CARD_AABBT_KINDRED))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findCryptCardsById(game, subject.controllerId(), CARD_AABBT_KINDRED).isEmpty()));
    }

    /**
     * Builds the {@code [MERGED]} minion-phase unlock ability of {@code Nefertiti (ADV)}
     * ({@code 201520}): once during controller's minion phase, unlock Nefertiti.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nefertitiAdvMergedUnlock() {
        String actionId = "201520:merged_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nefertiti (ADV MERGED): Unlock During Minion Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(nef -> {
                    nef.set(Attributes.LOCKED, false);
                    nef.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the master-phase upkeep ability of {@code Pariah} ({@code 201094}): during
     * controller's master phase, discard a master card from hand or lock Pariah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pariahMasterPhaseUpkeep() {
        String actionId = "201094:master_phase_upkeep";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pariah: Discard a Master Card or Lock Pariah")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .map(p -> findHandMasterCards(av.game(), p.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(pariah -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId != null && game.hasView(cardId)) {
                        View card = game.getView(cardId);
                        PlayerView ctrl = game.view().player(pariah.controllerId());
                        card.moveTo(Region.ASH_HEAP);
                        if (ctrl != null) {
                            card.set(Attributes.INDEX, ctrl.ashHeap().size());
                            ctrl.reconcile();
                        }
                    } else {
                        pariah.set(Attributes.LOCKED, true);
                    }
                    pariah.markUsedThisTurn(actionId);
                }));
    }

    private static List<UUID> findHandMasterCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the combat press-grant ability of {@code Pugfar} ({@code 201136}): burn 1 blood
     * from Pugfar to give a Tremere antitribu you control a press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pugfarGrantTremereAntiPress() {
        return GameActionDefinitionBuilder.create("201136:grant_press")
                .name("Pugfar: Burn 1 Blood to Give Controlled Tremere antitribu 1 Press")
                .combat(CombatEffectDefinition.builder("201136:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201136:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && !subject.id().equals(provider.id())
                        && provider.controllerId().equals(subject.optionalId(Attributes.CONTROLLER).orElse(null))
                        && hasClan("Tremere antitribu").test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(pugfar -> StandardGameActions.payBlood(pugfar, 1)));
    }

    /**
     * Builds the {@code +1} stealth clan-change action of {@code Qadir ul-Ghani} ({@code 201137}):
     * cost 1 blood; change Qadir's clan to any other clan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder qadirChangeClan() {
        return GameActionDefinitionBuilder.create("201137:change_clan")
                .name("Qadir ul-Ghani: Change Clan (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View qadir = action.actingMinion().orElse(null);
                            String rawClan = action.optionalString(QADIR_NEW_CLAN).orElse(null);
                            if (qadir == null || rawClan == null || rawClan.isBlank()
                                    || qadir.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            String displayClan = rawClan;
                            try {
                                displayClan = Clan.valueOf(rawClan).displayName();
                            } catch (IllegalArgumentException ignored) {
                                // Already a display name
                            }
                            StandardGameActions.payBlood(qadir, 1);
                            qadir.set(Attributes.CLAN, displayClan);
                        }))
                .argument(OptionChoiceArgument.clan(QADIR_NEW_CLAN, av -> {
                    String currentClan = av.subject()
                            .flatMap(s -> s.optionalString(Attributes.CLAN)
                                    .or(() -> s.optionalCard().map(c -> c.get(Card.CLAN))))
                            .orElse("");
                    return java.util.Arrays.stream(Clan.values())
                            .filter(c -> !c.displayName().equalsIgnoreCase(currentClan))
                            .toList();
                }))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1));
    }

    /**
     * Builds the influence-phase ash-heap revival ability of {@code Qufur am-Heru}
     * ({@code 201143}): if Qufur was burned from play, move him from owner's ash heap to owner's
     * uncontrolled region during owner's next influence phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder qufurReturnToUncontrolled() {
        return GameActionDefinitionBuilder.create("201143:return_to_uncontrolled")
                .name("Qufur am-Heru: Return from Ash Heap to Uncontrolled Region")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && provider.optionalBoolean(QUFUR_RETURN_ELIGIBLE, false)
                        && subject != null
                        && subject.id().equals(provider.ownerId())
                        && game.view().phase() == Phase.INFLUENCE
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(qufur -> {
                    qufur.moveTo(Region.UNCONTROLLED);
                    qufur.set(Attributes.BLOOD, 0);
                    qufur.set(Attributes.LOCKED, false);
                    qufur.set(Attributes.CONTROLLER, qufur.ownerId());
                    qufur.set(QUFUR_RETURN_ELIGIBLE, (String) null);
                    game.reconcile();
                }));
    }

    /**
     * Builds the post-equip transfer ability of {@code Reg Driscoll} ({@code 201173}): after Reg
     * performs a successful equip action, move the equipment to any ready minion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder regDriscollMoveEquipment() {
        return GameActionDefinitionBuilder.create("201173:move_equipment")
                .name("Reg Driscoll: Move Equipped Equipment to Another Ready Minion")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(reg -> findOtherControlledReadyMinions(av.game(), reg))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalId(REG_DRISCOLL_EQUIPPED_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(eq -> eq.isInPlay()
                                        && provider.id().equals(eq.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                .isPresent()
                        && !findOtherControlledReadyMinions(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(reg -> {
                    UUID eqId = reg.optionalId(REG_DRISCOLL_EQUIPPED_CARD).orElse(null);
                    UUID destId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (eqId == null || destId == null || !game.hasView(eqId) || !game.hasView(destId)) {
                        return;
                    }
                    View eq = game.getView(eqId);
                    View dest = game.getView(destId);
                    reg.detachView(eq);
                    dest.attachView(eq);
                    reg.set(REG_DRISCOLL_EQUIPPED_CARD, (UUID) null);
                    game.reconcile();
                }));
    }

    private static List<UUID> findOtherControlledReadyMinions(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code [MERGED]} unlock-phase corruption-counter ability of
     * {@code Sarrasine (ADV)} ({@code 201243}): if ready during controller's unlock phase, put 1
     * corruption counter on a minion controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sarrasineAdvMergedCorruption() {
        String actionId = "201243:merged_unlock_corruption";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sarrasine (ADV MERGED): Put 1 Corruption Counter on Prey's Minion")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(s -> findPreyReadyMinions(av.game(), s))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findPreyReadyMinions(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(sar -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.addCorruptionCounter(target, sar.controllerId(), 1);
                            sar.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findPreyReadyMinions(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-turn hand-size bonus of {@code Sascha Vykos, The Angel of Caine}
     * ({@code 201244}): after a vampire in combat with Sascha goes to torpor, controller can get
     * {@code +2} hand size until end of turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saschaTorporHandSize() {
        return GameActionDefinitionBuilder.create("201244:torpor_hand_size")
                .name("Sascha Vykos: +2 Hand Size Until End of Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(SASCHA_HAND_SIZE_READY, false)
                        && !provider.optionalBoolean(SASCHA_HAND_SIZE_USED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(sascha -> {
                    PlayerView ctrl = game.view().player(sascha.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    ctrl.set(Attributes.HAND_SIZE, ctrl.optionalInteger(Attributes.HAND_SIZE, 7) + 2);
                    ctrl.set(Attributes.TEMP_HAND_SIZE_EOT,
                            ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 2);
                    sascha.set(SASCHA_HAND_SIZE_READY, (String) null);
                    sascha.set(SASCHA_HAND_SIZE_USED, true);
                }));
    }

    /**
     * Builds the optional card-draw ability of {@code Sascha Vykos, The Angel of Caine (ADV)}
     * ({@code 201245}): if Sascha is ready, controller can draw 1 card after another Methuselah
     * plays a master card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saschaAdvDrawAfterMaster() {
        return GameActionDefinitionBuilder.create("201245:draw_after_master")
                .name("Sascha Vykos (ADV): Draw 1 Card After Opposing Master")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sascha -> {
                    PlayerView ctrl = game.view().player(sascha.controllerId());
                    int count = sascha.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0);
                    if (ctrl == null || count < 1 || ctrl.library().isEmpty()) {
                        return;
                    }
                    drawTopLibraryCard(ctrl);
                    if (count > 1) {
                        sascha.set(SASCHA_ADV_DRAW_COUNT, count - 1);
                    } else {
                        sascha.set(SASCHA_ADV_DRAW_COUNT, (String) null);
                    }
                }));
    }

    /**
     * Builds the unlock-phase blood-movement ability of {@code Sutekh, The Dark God}
     * ({@code 201327}): during controller's unlock phase, move 1 blood between Sutekh and another
     * ready Ministry you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sutekhUnlockMoveBlood() {
        String actionId = "201327:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sutekh: Move 1 Blood Between Sutekh and Another Ministry")
                .use()
                .argument(OptionChoiceArgument.builder(SUTEKH_DIRECTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose direction to move 1 blood")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("from_sutekh", "Move 1 blood from Sutekh"),
                                new ArgumentPromptSpec.OptionItem("to_sutekh", "Move 1 blood to Sutekh")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Ministry vampire you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(s -> findOtherControlledMinistry(
                                        av.game(), s, av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh")))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && (!findOtherControlledMinistry(game, provider, "from_sutekh").isEmpty()
                                || !findOtherControlledMinistry(game, provider, "to_sutekh").isEmpty()))
                .evaluate((game, av) -> av.provider().ifPresent(sutekh -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(other -> {
                            String dir = av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh");
                            if ("to_sutekh".equals(dir)) {
                                if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(other, 1);
                                    StandardGameActions.gainBloodCapped(sutekh, 1);
                                    sutekh.markUsedThisTurn(actionId);
                                }
                            } else {
                                if (sutekh.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(sutekh, 1);
                                    StandardGameActions.gainBloodCapped(other, 1);
                                    sutekh.markUsedThisTurn(actionId);
                                }
                            }
                        })));
    }

    private static List<UUID> findOtherControlledMinistry(Game game, View sutekh, String dir) {
        UUID ctrlId = sutekh.controllerId();
        boolean fromSutekh = !"to_sutekh".equals(dir);
        if (fromSutekh && sutekh.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(sutekh.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Ministry").test(game, v))
                .filter(v -> fromSutekh || v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat press ability of {@code Terry} ({@code 201359}): burn 1 blood
     * to get a press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder terryCombatPress() {
        String actionId = "201359:combat_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Terry: Burn 1 Blood for a Press")
                .combat(CombatEffectDefinition.builder("201359:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201359:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.PRESS),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .evaluate((game, av) -> av.subject().ifPresent(terry -> {
                    StandardGameActions.payBlood(terry, 1);
                    terry.markUsedInCombat(actionId);
                }));
    }

    /**
     * Cost modifier for {@code Tom} ({@code 201378}): cards that require Sanguinus ({@code [san]})
     * cost Tom 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier tomSanguinusSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201378".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String san = ctx.card().get(Disciplines.SANGUINUS);
            return (san != null && !san.isBlank())
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    private static List<UUID> findLibraryCardsById(Game game, UUID playerId, String cardId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findCryptCardsById(Game game, UUID playerId, String cardId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

    private static void drawTopLibraryCard(PlayerView player) {
        player.reconcile();
        if (player.library().isEmpty()) {
            return;
        }
        CardView top = player.library().stream()
                .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                .orElse(player.library().getFirst());
        int nextHandIdx = player.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        top.moveTo(Region.HAND);
        top.set(Attributes.INDEX, nextHandIdx);
        player.reconcile();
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

    private static void shuffleCrypt(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.crypt());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }
}
