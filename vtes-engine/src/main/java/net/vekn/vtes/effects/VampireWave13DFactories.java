package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Wave 13D vampire special-text abilities (completing Any, G1, and G7
 * vampires to 100%):
 * <ul>
 *   <li>{@code 201052} New Blood (ANY): as New Blood enters play during your influence phase,
 *       choose any circle and draw 1 card from your crypt</li>
 *   <li>{@code 200304} Crusher (G1): once each combat, may dodge as a strike costing 1 blood</li>
 *   <li>{@code 200950} Masika (G1): during any Methuselah's discard phase, may unlock (even in torpor)</li>
 *   <li>{@code 201694} Diana Iadanza (G7): during a referendum she calls, burn 1 blood to cancel
 *       a reaction card as played</li>
 *   <li>{@code 201782} Djeneba (G7): in combat, strike cards cost the opposing minion +1 blood or life</li>
 *   <li>{@code 201697} Ian Carfax (G7): once each turn after combat ends, may unlock if opposing minion
 *       is not ready</li>
 *   <li>{@code 201700} Lucinde, Alastor (G7): master phase burn 1 blood to choose a vampire; this turn
 *       controlled Camarilla vampires can enter combat with that vampire as a directed action</li>
 *   <li>{@code 201619} Victoria Ash (G7): while ready, discard 1 card during a bleed action to give
 *       an acting Banu Haqim +1 bleed</li>
 * </ul>
 */
public final class VampireWave13DFactories {

    /** Serialized boolean attribute on {@code New Blood} once its influence-phase enter-play trigger has been armed. */
    public static final String NEW_BLOOD_ENTER_PLAY_HANDLED = "newBloodEnterPlayHandled";

    /** Serialized boolean attribute on {@code New Blood} while its mandatory circle choice &amp; crypt draw is pending. */
    public static final String NEW_BLOOD_CIRCLE_PENDING = "newBloodCirclePending";

    /** Serialized string attribute storing the Blood Brother circle chosen for {@code New Blood}. */
    public static final String NEW_BLOOD_CIRCLE = "newBloodCircle";

    /** Serialized boolean marker on {@code Crusher} tracking once-per-combat dodge usage. */
    public static final String CRUSHER_DODGE_USED = MarkerLifetime.COMBAT_END.key("crusherDodgeUsed");

    /** Serialized boolean marker on {@code Masika} tracking once-per-discard-phase unlock usage. */
    public static final String MASIKA_UNLOCKED_THIS_DISCARD =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("masikaUnlockedThisDiscard");

    /** Serialized boolean marker on {@code Ian Carfax} when eligible to unlock after combat. */
    public static final String IAN_CARFAX_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ianCarfaxUnlockReady");

    /** Serialized comma-separated UUID marker on {@code Lucinde, Alastor} storing vampires marked this turn. */
    public static final String LUCINDE_MARKED_TARGETS =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucindeMarkedTargets");

    private VampireWave13DFactories() {
    }

    /**
     * Builds the mandatory enter-play circle choice and crypt draw of {@code New Blood}
     * ({@code 201052}): as New Blood enters play during controller's influence phase, choose any
     * Blood Brother circle (or a unique circle of one) and draw 1 card from controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder newBloodChooseCircle() {
        return GameActionDefinitionBuilder.create("201052:choose_circle")
                .name("New Blood: Choose Circle and Draw 1 Crypt Card")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(NEW_BLOOD_CIRCLE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a circle for New Blood")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("Budapest", "Budapest Circle"),
                                new ArgumentPromptSpec.OptionItem("Chicago", "Chicago Circle"),
                                new ArgumentPromptSpec.OptionItem("Kiev", "Kiev Circle"),
                                new ArgumentPromptSpec.OptionItem("Mexico City", "Mexico City Circle"),
                                new ArgumentPromptSpec.OptionItem("Torrance", "Torrance Circle"),
                                new ArgumentPromptSpec.OptionItem("Unique", "Unique Circle of One")))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(NEW_BLOOD_CIRCLE_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(newBlood -> {
                    String circle = av.optionalString(NEW_BLOOD_CIRCLE).orElse("Unique");
                    newBlood.set(NEW_BLOOD_CIRCLE, circle);
                    if (!"Unique".equalsIgnoreCase(circle)) {
                        newBlood.set(Card.SUBTYPE, circle);
                    }
                    newBlood.set(NEW_BLOOD_CIRCLE_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null) {
                        ctrl.drawCryptCard();
                    }
                    game.reconcile();
                }));
    }

    /**
     * Builds the once-per-combat 1-blood dodge strike of {@code Crusher} ({@code 200304}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder crusherDodgeStrike() {
        return GameActionDefinitionBuilder.create("200304:dodge")
                .name("Crusher: Burn 1 Blood for Strike: Dodge (Once Each Combat)")
                .combat(CombatEffectDefinition.builder("200304:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200304:dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build())
                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(crusher -> {
                            StandardGameActions.payBlood(crusher, 1);
                            crusher.set(CRUSHER_DODGE_USED, true);
                        })))
                .assignable(isVampire())
                .usable((game, provider, subject) -> subject != null
                        && provider != null
                        && provider.id().equals(subject.id())
                        && !subject.isContested()
                        && canPayBlood(1).test(game, subject)
                        && !subject.optionalBoolean(CRUSHER_DODGE_USED, false)
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES && c.isCombatant(subject.id()))
                                .isPresent());
    }

    /**
     * Builds the discard-phase unlock ability of {@code Masika} ({@code 200950}): during any
     * Methuselah's discard phase, Masika may unlock (usable even while in torpor per LSJ 20011022).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder masikaDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200950:discard_unlock")
                .name("Masika: Unlock During Discard Phase")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.optionalBoolean(MASIKA_UNLOCKED_THIS_DISCARD, false)
                        && game.view().phase() == Phase.DISCARD
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    masika.set(Attributes.LOCKED, false);
                    masika.set(MASIKA_UNLOCKED_THIS_DISCARD, true);
                }));
    }

    /**
     * Builds the referendum reaction-cancel ability of {@code Diana Iadanza} ({@code 201694}):
     * during a referendum she calls, Diana can burn 1 blood to cancel a reaction card as it is
     * played (cost is still paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dianaCancelReferendumReaction() {
        return GameActionDefinitionBuilder.create("201694:cancel_referendum_reaction")
                .name("Diana Iadanza: Burn 1 Blood to Cancel Reaction Card During Her Referendum")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    ReferendumView referendum = game.view().currentReferendum().orElse(null);
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (referendum == null || pending == null) {
                        return false;
                    }
                    boolean dianaCalled = referendum.callingMinionId()
                            .map(provider.id()::equals)
                            .orElse(false);
                    if (!dianaCalled) {
                        return false;
                    }
                    Card pendingCard = pending.provider().flatMap(View::optionalCard).orElse(null);
                    if (pendingCard == null) {
                        return false;
                    }
                    String type = pendingCard.get(Card.TYPE);
                    return pending.definition().type() == GameActionType.REACTION
                            || (type != null && type.contains("Reaction"));
                })
                .evaluate((game, av) -> av.provider().ifPresent(diana -> {
                    if (diana.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(diana, 1);
                        av.cancelParent();
                    }
                }));
    }

    /**
     * Builds the combat strike-card cost surcharge modifier of {@code Djeneba} ({@code 201782}):
     * in combat, strike cards cost the opposing minion +1 blood or life.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier djenebaStrikeCardCostModifier() {
        return context -> {
            Game game = context.game();
            if (game == null
                    || context.actionType() != GameActionType.COMBAT
                    || context.payingMinion() == null
                    || context.card() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.sourceCardView() != null) {
                Region srcRegion = context.sourceCardView().optionalEnum(Attributes.REGION, Region.class, null);
                if (srcRegion == Region.READY || srcRegion == Region.IN_PLAY || srcRegion == Region.TORPOR) {
                    return CostModifier.CostDelta.ZERO;
                }
            }
            boolean isStrikeCard = context.card().gameActions(game)
                    .anyMatch(def -> def.combatEffectDefinition()
                            .flatMap(CombatEffectDefinition::strikeDefinition)
                            .isPresent());
            if (!isStrikeCard) {
                return CostModifier.CostDelta.ZERO;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(context.payingMinion().id())) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID oppId = combat.opposingMinionId(context.payingMinion().id());
            if (oppId == null || !game.hasView(oppId)) {
                return CostModifier.CostDelta.ZERO;
            }
            View opp = game.getView(oppId);
            if (!opp.isContested()
                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && "201782".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.blood(1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the post-combat unlock ability of {@code Ian Carfax} ({@code 201697}): once each turn
     * after a combat involving Ian ends, he can unlock if the opposing minion is not ready.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ianCarfaxPostCombatUnlock() {
        String actionId = "201697:post_combat_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ian Carfax: Unlock After Combat (Opposing Minion Not Ready)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(IAN_CARFAX_UNLOCK_READY, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(ian -> {
                    ian.set(Attributes.LOCKED, false);
                    ian.set(IAN_CARFAX_UNLOCK_READY, (String) null);
                    ian.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the master-phase marking ability of {@code Lucinde, Alastor} ({@code 201700}): during
     * controller's master phase, Lucinde (ready or in torpor per LSJ 20011022) can burn 1 blood to
     * choose an in-play vampire; this turn, Camarilla vampires controlled by Lucinde's controller
     * can enter combat with that vampire as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucindeMarkVampire() {
        return GameActionDefinitionBuilder.create("201700:mark_vampire")
                .name("Lucinde, Alastor: Burn 1 Blood to Mark a Vampire for Camarilla Enter-Combat")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire to mark for Camarilla enter-combat this turn")
                        .entityTypes(EntityType.MINION)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .filter(v -> !v.isContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.views().anyMatch(v ->
                                (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                        && !v.isContested()
                                        && isVampire().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(lucinde -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    StandardGameActions.payBlood(lucinde, 1);
                    Set<String> existing = parseMarkedTargetIds(lucinde);
                    existing.add(targetId.toString());
                    lucinde.set(LUCINDE_MARKED_TARGETS, String.join(",", existing));
                }));
    }

    /**
     * Builds the directed enter-combat action granted by {@code Lucinde, Alastor} ({@code 201700})
     * to Camarilla vampires controlled by Lucinde's controller against vampires marked this turn.
     *
     * @param actionId unique game action definition identifier
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucindeEnterCombatMarked(String actionId) {
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lucinde, Alastor: Enter Combat with Marked Vampire (D)")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire marked by Lucinde, Alastor to enter combat with")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(lucinde -> eligibleLucindeTargets(av.game(), lucinde,
                                        av.subject().map(View::id).orElse(null)))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(isReadyAndUnlocked(), hasSect(Sect.CAMARILLA)))
                .usable((game, provider, subject) -> provider != null
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId())
                        && !eligibleLucindeTargets(game, provider, subject.id()).isEmpty());
    }

    private static Set<String> parseMarkedTargetIds(View lucinde) {
        String raw = lucinde.optionalString(LUCINDE_MARKED_TARGETS).orElse("");
        Set<String> result = new LinkedHashSet<>();
        if (!raw.isBlank()) {
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .forEach(result::add);
        }
        return result;
    }

    private static List<UUID> eligibleLucindeTargets(Game game, View lucinde, UUID actingId) {
        Set<String> marked = parseMarkedTargetIds(lucinde);
        if (marked.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actingId))
                .filter(v -> marked.contains(v.id().toString()))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the bleed-boost ability of {@code Victoria Ash} ({@code 201619}): while Victoria is
     * ready, discard 1 card during a bleed action (before resolution) to give an acting Banu Haqim
     * +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder victoriaAshDiscardForBleed() {
        return GameActionDefinitionBuilder.create("201619:discard_for_bleed")
                .name("Victoria Ash: Discard 1 Card to Give Acting Banu Haqim +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose 1 card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    if (ctrl == null || ctrl.hand().isEmpty()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.actionKind() != ActionKind.BLEED) {
                        return false;
                    }
                    ActionState step = action.state();
                    if (step == ActionState.RESOLVING || step == ActionState.RESOLVED
                            || step == ActionState.POST_ACTION) {
                        return false;
                    }
                    return action.actingMinion()
                            .filter(actor -> hasClan("Banu Haqim").test(game, actor))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    UUID cardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), cardId);
                    game.view().currentAction().ifPresent(action ->
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1));
                }));
    }
}
