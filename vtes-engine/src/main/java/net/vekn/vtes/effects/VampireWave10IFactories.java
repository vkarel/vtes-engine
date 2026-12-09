package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10I (final Group 3
 * wave).
 * <p>
 * Covers active abilities and combat effects for the final 15 Group 3 vampires:
 * <ul>
 *   <li>{@code 200204} Blackhorse Tanner (once/turn place just-drawn card on bottom of library &amp; draw a new card)</li>
 *   <li>{@code 200590} Henry Taylor (after action resolution, move a combat card Henry played from ash heap to top of library)</li>
 *   <li>{@code 200733} Juggler (once/combat at long range burn 1 blood to strike: dodge + limited additional strike; once/combat burn 1 blood for maneuver)</li>
 *   <li>{@code 200758} Karsh (ADV) (play Blood Hunt from hand or ash heap as a prince; +3 votes in blood hunt referendums; cannot block infernal vampires; MERGED Imperator 3 votes +1 intercept)</li>
 *   <li>{@code 200779} Khalu (burn 5 blood reflex to cancel a minion card played by predator or prey, no cost paid)</li>
 *   <li>{@code 200942} Marthe Dizier (when combat involving Marthe ends, burn 1 blood to move a combat card she played from ash heap to hand)</li>
 *   <li>{@code 200982} Michael Luther (lock during referendum to force a Camarilla vampire's votes/ballots; draw 1 &amp; discard down when entering combat)</li>
 *   <li>{@code 200985} Midget (while acting or in combat, animal retainers lose their abilities — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201001} Mithras (+2 votes via {@link VampireSpecialRules}; once/action burn 2 blood reflex to cancel a reaction card played by a younger vampire)</li>
 *   <li>{@code 201040} Nedal, The Careless (combat cards Nedal plays are not replaced until controller's next unlock phase — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201148} Rachel Brandywine (end of discard phase: shuffle cards discarded during that discard phase back into library)</li>
 *   <li>{@code 201299} Smallpox Griet (hand damage in consecutive rounds gives pox counter; 1 damage on unlock; burn all pox counters when Smallpox leaves ready — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201326} Sundown (ADV) (MERGED polling step: discard a political action card to force any vampire to abstain)</li>
 *   <li>{@code 201456} Vlad Tepes (plays/uses cards requiring a title or sect as if meeting that requirement — via {@link CardRequirements})</li>
 *   <li>{@code 201492} Yseult (after replacing a [mel] card Yseult played, draw 1 additional card; cannot block vampires capacity 5+ via {@link VampireSpecialRules})</li>
 * </ul>
 */
public final class VampireWave10IFactories {

    /** Serialized vampire attribute storing the UUID of the last card drawn by {@code Blackhorse Tanner}'s controller. */
    public static final String BLACKHORSE_LAST_DRAWN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("blackhorseLastDrawn");

    /** Serialized CSV of combat card entity UUIDs played by {@code Henry Taylor} ({@code 200590}) during the action. */
    public static final String HENRY_COMBAT_CARDS = "henryCombatCards";

    /** Serialized CSV of combat card entity UUIDs played by {@code Marthe Dizier} ({@code 200942}) during the active combat. */
    public static final String MARTHE_COMBAT_CARDS = "martheCombatCards";

    /** Serialized CSV of combat card entity UUIDs recoverable by {@code Marthe Dizier} after combat ends. */
    public static final String MARTHE_RECOVERABLE_CARDS = "martheRecoverableCards";

    /** Serialized player attribute counting combat cards played by {@code Nedal, The Careless} ({@code 201040}) awaiting unlock replacement. */
    public static final String NEDAL_DELAYED_DRAWS = "nedalDelayedDraws";

    /** Serialized CSV of card entity UUIDs discarded during controller's discard phase while {@code Rachel Brandywine} ({@code 201148}) is ready. */
    public static final String RACHEL_DISCARDED_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("rachelDiscardedCards");

    /** Serialized combat attribute tracking the last round in which {@code Smallpox Griet} ({@code 201299}) inflicted hand damage. */
    public static final String SMALLPOX_LAST_HAND_ROUND = "smallpoxLastHandRound";

    /** Serialized minion attribute counting pox counters placed by {@code Smallpox Griet} ({@code 201299}). */
    public static final String SMALLPOX_POX_COUNTERS = "smallpoxPoxCounters";

    /** Serialized vampire flag set when {@code Yseult} ({@code 201492}) plays a {@code [mel]} card awaiting replacement. */
    public static final String YSEULT_MEL_PLAYED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("yseultMelPlayed");

    /** Serialized vampire flag set after controller replaces a {@code [mel]} card played by {@code Yseult} ({@code 201492}). */
    public static final String YSEULT_EXTRA_DRAW_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("yseultExtraDrawReady");

    private static final String JUGGLER_DODGE_USED_COMBAT = "jugglerDodgeUsedCombat";
    private static final String MICHAEL_DRAWN_COMBAT = "michaelDrawnCombat";
    private static final String MITHRAS_CANCELLED_ACTION = "mithrasCancelledAction";
    private static final String BLOOD_HUNT_CARD_ID = "100202";

    private VampireWave10IFactories() {
    }

    /**
     * Builds the once-per-turn redraw ability of {@code Blackhorse Tanner} ({@code 200204}): once
     * each turn when controller draws a card from their library, place that card on the bottom of
     * their library and draw a new card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder blackhorseBottomRedraw() {
        String actionId = "200204:bottom_redraw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Blackhorse Tanner: Place Drawn Card on Bottom of Library and Draw a New Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    UUID drawnId = provider.optionalId(BLACKHORSE_LAST_DRAWN).orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (drawnId == null || ctrl == null || !game.hasView(drawnId) || ctrl.library().isEmpty()) {
                        return false;
                    }
                    View drawn = game.getView(drawnId);
                    return drawn.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl.id().equals(drawn.optionalId(Attributes.CONTROLLER).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(bh -> {
                    UUID drawnId = bh.optionalId(BLACKHORSE_LAST_DRAWN).orElse(null);
                    PlayerView ctrl = game.view().player(bh.controllerId());
                    if (drawnId == null || ctrl == null || !game.hasView(drawnId) || ctrl.library().isEmpty()) {
                        return;
                    }
                    View drawn = game.getView(drawnId);
                    if (drawn.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                        return;
                    }
                    bh.markUsedThisTurn(actionId);
                    bh.set(BLACKHORSE_LAST_DRAWN, (UUID) null);
                    int bottomIndex = ctrl.library().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .max()
                            .orElse(-1) + 1;
                    drawn.set(Attributes.INDEX, bottomIndex);
                    drawn.moveTo(Region.LIBRARY);
                    ctrl.reconcile();
                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                }));
    }

    /**
     * Builds the post-action combat-card recovery ability of {@code Henry Taylor} ({@code 200590}):
     * after resolution of an action, move a combat card Henry played during that action from
     * controller's ash heap to the top of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder henryRecoverCombatCard() {
        return GameActionDefinitionBuilder.create("200590:recover_combat_card")
                .name("Henry Taylor: Move a Combat Card Played During the Action from Ash Heap to Top of Library")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(h -> findRecoverableCardsInAshHeap(av.game(), h, HENRY_COMBAT_CARDS))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentAction().isEmpty()
                        && !findRecoverableCardsInAshHeap(game, provider, HENRY_COMBAT_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(henry -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(henry.controllerId());
                            if (ctrl == null
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            for (CardView libCard : ctrl.library()) {
                                libCard.set(Attributes.INDEX, libCard.optionalInteger(Attributes.INDEX, 0) + 1);
                            }
                            card.set(Attributes.INDEX, 0);
                            card.moveTo(Region.LIBRARY);
                            henry.set(HENRY_COMBAT_CARDS, (String) null);
                            ctrl.reconcile();
                        })));
    }

    /**
     * Builds the once-per-combat maneuver combat effect of {@code Juggler} ({@code 200733}): burn
     * 1 blood to get an optional maneuver.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder jugglerManeuverCombatEffect() {
        return CombatEffectDefinition.builder("200733:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("200733:maneuver")
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build());
    }

    /**
     * Builds the once-per-combat long-range dodge + limited additional strike ability of
     * {@code Juggler} ({@code 200733}): if range is long, burn 1 blood to strike: dodge and gain a
     * limited additional strike.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jugglerLongRangeDodgeAndStrike() {
        return GameActionDefinitionBuilder.create("200733:long_dodge_add_strike")
                .name("Juggler: Burn 1 Blood at Long Range to Strike: Dodge + Limited Additional Strike")
                .combat(CombatEffectDefinition.builder("200733:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200733:dodge", StrikeKind.DODGE)
                                .allowedRanges(CombatRange.LONG)
                                .build())
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(juggler -> {
                                    if (juggler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(juggler, 1);
                                        juggler.set(JUGGLER_DODGE_USED_COMBAT, combat.id().toString());
                                        combat.addLimitedAdditionalStrike(juggler.id());
                                    }
                                })))
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.isCombatant(subject.id())
                            && combat.range() == CombatRange.LONG
                            && (combat.step() == CombatStep.BEFORE_STRIKES
                                    || combat.step() == CombatStep.CHOOSE_STRIKES)
                            && !combat.id().toString().equals(
                                    subject.optionalString(JUGGLER_DODGE_USED_COMBAT).orElse(null));
                });
    }

    /**
     * Builds the Blood Hunt action of {@code Karsh (ADV)} ({@code 200758}): play a card named
     * {@code Blood Hunt} ({@code 100202}) from controller's hand or ash heap as a prince.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder karshAdvPlayBloodHunt() {
        String actionId = "200758:play_blood_hunt";
        List<Title> excludedTitles = List.of(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE);
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karsh (ADV): Play Blood Hunt from Hand or Ash Heap as a Prince")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                action.targetCard()
                                        .filter(c -> BLOOD_HUNT_CARD_ID.equals(
                                                c.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .ifPresent(bhCard -> {
                                            boolean fromHand = bhCard.optionalEnum(
                                                    Attributes.REGION, Region.class, null) == Region.HAND;
                                            UUID ownerId = bhCard.controllerId();
                                            bhCard.moveTo(Region.IN_PLAY);
                                            target.attachView(bhCard);
                                            bhCard.syncProvidedGameActions();
                                            game.reconcile();
                                            if (fromHand && ownerId != null) {
                                                GameEventHandler.enqueueDrawToHandSize(game, ownerId);
                                            }
                                        }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .candidates(av -> findBloodHuntCards(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findBloodHuntTargets(av.game(), excludedTitles))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !findBloodHuntCards(game, actor.controllerId()).isEmpty()
                                && !findBloodHuntTargets(game, excludedTitles).isEmpty()));
    }

    private static List<UUID> findBloodHuntCards(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        ctrl.hand().stream()
                .filter(c -> BLOOD_HUNT_CARD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(CardView::id)
                .forEach(result::add);
        ctrl.ashHeap().stream()
                .filter(c -> BLOOD_HUNT_CARD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(CardView::id)
                .forEach(result::add);
        return result;
    }

    private static List<UUID> findBloodHuntTargets(Game game, List<Title> excludedTitles) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> {
                    Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    return title == null || !excludedTitles.contains(title);
                })
                .map(View::id)
                .toList();
    }

    /**
     * Builds the reflex cancel ability of {@code Khalu} ({@code 200779}): burn 5 blood to cancel a
     * minion card played by controller's predator or prey as it is played (no cost is paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder khaluCancelPredPreyCard() {
        return GameActionDefinitionBuilder.create("200779:cancel_pred_prey_card")
                .name("Khalu: Burn 5 Blood to Cancel Minion Card Played by Predator or Prey")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 5
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (pending == null || ctrl == null) {
                        return false;
                    }
                    UUID pendingCtrlId = pending.controllerId();
                    boolean byPredOrPrey = pendingCtrlId != null
                            && ((ctrl.predator() != null && pendingCtrlId.equals(ctrl.predator().id()))
                                    || (ctrl.prey() != null && pendingCtrlId.equals(ctrl.prey().id())));
                    if (!byPredOrPrey) {
                        return false;
                    }
                    GameActionType type = pending.definition().type();
                    boolean isMinionCardType = type == GameActionType.ACTION
                            || type == GameActionType.MODIFIER
                            || type == GameActionType.REACTION
                            || type == GameActionType.COMBAT;
                    boolean hasLibraryCard = pending.provider().flatMap(View::optionalCard).isPresent();
                    return isMinionCardType && hasLibraryCard;
                })
                .evaluate((game, av) -> av.provider().ifPresent(khalu -> {
                    if (khalu.optionalInteger(Attributes.BLOOD, 0) >= 5) {
                        StandardGameActions.payBlood(khalu, 5);
                        av.cancelParent();
                    }
                }));
    }

    /**
     * Builds the post-combat card recovery ability of {@code Marthe Dizier} ({@code 200942}): when
     * a combat involving Marthe ends, burn 1 blood to move a card she played during that combat
     * from controller's ash heap to controller's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder martheRecoverCombatCard() {
        return GameActionDefinitionBuilder.create("200942:recover_combat_card")
                .name("Marthe Dizier: Burn 1 Blood to Move a Combat Card She Played from Ash Heap to Hand")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(m -> findRecoverableCardsInAshHeap(av.game(), m, MARTHE_RECOVERABLE_CARDS))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && !findRecoverableCardsInAshHeap(game, provider, MARTHE_RECOVERABLE_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(marthe -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(marthe.controllerId());
                            if (ctrl == null
                                    || marthe.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payBlood(marthe, 1);
                            card.set(Attributes.INDEX, ctrl.hand().size());
                            card.moveTo(Region.HAND);
                            marthe.set(MARTHE_RECOVERABLE_CARDS, (String) null);
                            ctrl.reconcile();
                        })));
    }

    /**
     * Builds the referendum vote-forcing ability of {@code Michael Luther} ({@code 200982}): lock
     * Michael during a referendum to change the votes and ballots of a Camarilla vampire to votes
     * and ballots of controller's choice.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder michaelLockForceCamarillaVotes() {
        return GameActionDefinitionBuilder.create("200982:lock_force_cam_votes")
                .name("Michael Luther: Lock to Force a Camarilla Vampire's Votes and Ballots")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyCamarillaVampires(av.game()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && !findReadyCamarillaVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> game.view().currentReferendum()
                        .ifPresent(ref -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .ifPresent(targetId -> {
                                    if (michael.optionalBoolean(Attributes.LOCKED, false)) {
                                        return;
                                    }
                                    VoteSide side = av.optionalString(Attributes.VOTE_SIDE)
                                            .map(VoteSide::valueOf)
                                            .orElse(VoteSide.FOR);
                                    michael.set(Attributes.LOCKED, true);
                                    ref.forceMinionVotesAndBallots(targetId, side);
                                }))));
    }

    private static List<UUID> findReadyCamarillaVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the combat-entry draw/discard ability of {@code Michael Luther} ({@code 200982}):
     * when Michael enters combat, draw 1 card and discard down to hand size afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder michaelCombatDraw() {
        return GameActionDefinitionBuilder.create("200982:combat_draw")
                .name("Michael Luther: Draw 1 Card and Discard Down to Hand Size When Entering Combat")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return combat != null
                            && combat.isCombatant(provider.id())
                            && !combat.id().toString().equals(
                                    provider.optionalString(MICHAEL_DRAWN_COMBAT).orElse(null))
                            && ctrl != null
                            && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            PlayerView ctrl = game.view().player(michael.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            michael.set(MICHAEL_DRAWN_COMBAT, combat.id().toString());
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                        })));
    }

    /**
     * Builds the once-per-action reflex cancel ability of {@code Mithras} ({@code 201001}): once
     * each action Mithras performs, burn 2 blood to cancel a reaction card as it is played by a
     * younger vampire (no cost is paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mithrasCancelYoungerReaction() {
        return GameActionDefinitionBuilder.create("201001:cancel_younger_reaction")
                .name("Mithras: Burn 2 Blood to Cancel Reaction Card Played by a Younger Vampire")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    ActionView ongoing = game.view().currentAction().orElse(null);
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (ongoing == null || pending == null) {
                        return false;
                    }
                    boolean mithrasActing = ongoing.actingMinion()
                            .map(a -> provider.id().equals(a.id()))
                            .orElse(false);
                    if (!mithrasActing
                            || ongoing.id().toString().equals(
                                    provider.optionalString(MITHRAS_CANCELLED_ACTION).orElse(null))
                            || pending.definition().type() != GameActionType.REACTION
                            || pending.provider().flatMap(View::optionalCard).isEmpty()) {
                        return false;
                    }
                    View reactingMinion = pending.subject().orElse(null);
                    if (reactingMinion == null || !CardRequirements.isVampire().test(game, reactingMinion)) {
                        return false;
                    }
                    int mithrasCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    int reactorCap = reactingMinion.integerValue(Attributes.CAPACITY, 0).value();
                    return reactorCap < mithrasCap;
                })
                .evaluate((game, av) -> av.provider().ifPresent(mithras -> game.view().currentAction()
                        .ifPresent(ongoing -> {
                            if (mithras.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(mithras, 2);
                                mithras.set(MITHRAS_CANCELLED_ACTION, ongoing.id().toString());
                                av.cancelParent();
                            }
                        })));
    }

    /**
     * Builds the discard-phase library-return ability of {@code Rachel Brandywine} ({@code 201148}):
     * if Rachel is ready at the end of controller's discard phase, place cards discarded during
     * that discard phase back into controller's library and shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rachelShuffleDiscarded() {
        return GameActionDefinitionBuilder.create("201148:shuffle_discarded")
                .name("Rachel Brandywine: Shuffle Cards Discarded This Discard Phase into Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && !findRecoverableCardsInAshHeap(game, provider, RACHEL_DISCARDED_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(rachel -> {
                    PlayerView ctrl = game.view().player(rachel.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    List<UUID> toReturn = findRecoverableCardsInAshHeap(game, rachel, RACHEL_DISCARDED_CARDS);
                    int nextIdx = ctrl.library().size();
                    for (UUID id : toReturn) {
                        View card = game.getView(id);
                        card.set(Attributes.INDEX, nextIdx++);
                        card.moveTo(Region.LIBRARY);
                    }
                    rachel.set(RACHEL_DISCARDED_CARDS, (String) null);
                    ctrl.reconcile();
                    if (!toReturn.isEmpty()) {
                        ctrl.shuffle(ctrl.library());
                        ctrl.reconcile();
                    }
                }));
    }

    /**
     * Builds the {@code [MERGED]} referendum abstention ability of {@code Sundown (ADV)}
     * ({@code 201326}): if Sundown is ready during the polling step of any referendum, discard a
     * political action card to force any vampire to abstain.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sundownAdvMergedAbstain() {
        return GameActionDefinitionBuilder.create("201326:merged_abstain")
                .name("Sundown (MERGED): Discard a Political Action Card to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> findPoliticalActionCardsInHand(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findNonAbstainingReadyVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !findPoliticalActionCardsInHand(game, provider.controllerId()).isEmpty()
                            && !findNonAbstainingReadyVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sundown -> game.view().currentReferendum()
                        .ifPresent(ref -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(polCard -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vampId -> {
                                            PlayerView ctrl = game.view().player(sundown.controllerId());
                                            if (ctrl == null
                                                    || polCard.optionalEnum(Attributes.REGION, Region.class, null)
                                                            != Region.HAND) {
                                                return;
                                            }
                                            polCard.moveTo(Region.ASH_HEAP);
                                            ctrl.reconcile();
                                            ref.cancelMinionVotesAndAbstain(vampId, "Sundown (ADV)");
                                        })))));
    }

    private static List<UUID> findPoliticalActionCardsInHand(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    private static List<UUID> findNonAbstainingReadyVampires(Game game) {
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Melpominee replacement extra-draw ability of {@code Yseult} ({@code 201492}):
     * after controller replaces a card requiring Melpominee {@code [mel]} that Yseult played, draw
     * 1 additional card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder yseultMelExtraDraw() {
        return GameActionDefinitionBuilder.create("201492:mel_extra_draw")
                .name("Yseult: Draw 1 Additional Card After Replacing a [mel] Card Yseult Played")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(YSEULT_EXTRA_DRAW_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(yseult -> {
                    yseult.set(YSEULT_EXTRA_DRAW_READY, (String) null);
                    PlayerView ctrl = game.view().player(yseult.controllerId());
                    if (ctrl != null && !ctrl.library().isEmpty()) {
                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    }
                }));
    }

    /**
     * Builds the mandatory unlock-phase environmental damage game action provided by
     * {@code Smallpox Griet} ({@code 201299}): each in-play minion with one or more pox counters
     * takes 1 environmental damage during its controller's unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder smallpoxUnlockDamage() {
        String actionId = "201299:pox_unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Smallpox Griet: Take 1 Damage From Pox Counter")
                .use()
                .mandatory()
                .assignable(CardRequirements.isMinion())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.isInPlay()
                        && !subject.isContested()
                        && subject.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0
                        && !subject.isUsedThisTurn(actionId)
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && subject.optionalId(Attributes.CONTROLLER)
                                .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.subject().ifPresent(infected -> {
                    infected.markUsedThisTurn(actionId);
                    if (CardRequirements.isVampire().test(game, infected)) {
                        int blood = infected.optionalInteger(Attributes.BLOOD, 0);
                        if (blood >= 1) {
                            StandardGameActions.payBlood(infected, 1);
                        } else if (infected.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                            infected.moveTo(Region.TORPOR);
                        }
                    } else if (CardRequirements.isAlly().test(game, infected)) {
                        int life = infected.optionalInteger(Attributes.LIFE, 0);
                        if (life <= 1) {
                            infected.set(Attributes.LIFE, 0);
                            infected.burn(Region.ASH_HEAP);
                        } else {
                            infected.set(Attributes.LIFE, life - 1);
                        }
                    }
                }));
    }

    /**
     * Appends {@code cardId} to a comma-separated UUID list attribute on {@code target}.
     *
     * @param target    entity view owning the attribute
     * @param attribute serialized attribute key
     * @param cardId    entity UUID to append
     */
    public static void appendCardId(View target, String attribute, UUID cardId) {
        if (target == null || attribute == null || cardId == null) {
            return;
        }
        String existing = target.optionalString(attribute).orElse("");
        String idStr = cardId.toString();
        if (existing.isBlank()) {
            target.set(attribute, idStr);
        } else if (!existing.contains(idStr)) {
            target.set(attribute, existing + "," + idStr);
        }
    }

    private static List<UUID> findRecoverableCardsInAshHeap(Game game, View provider, String attrKey) {
        String raw = provider.optionalString(attrKey).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        UUID ctrlId = provider.controllerId();
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed);
                if (game.hasView(id)) {
                    View card = game.getView(id);
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrlId.equals(card.optionalId(Attributes.OWNER).orElse(null))) {
                        result.add(id);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Skip malformed token
            }
        }
        return result;
    }
}
