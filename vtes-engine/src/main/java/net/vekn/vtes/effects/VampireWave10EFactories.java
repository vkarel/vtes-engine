package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10E.
 * <p>
 * Covers active abilities, combat effects, and attribute effects for 20 Group 3 vampires:
 * <ul>
 *   <li>{@code 200137} Aristotle de Laurent (while ready, each Methuselah gets +1 hand size — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200223} Brunhilde (+1 bleed vs Methuselah controlling a ready Ventrue — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200248} Carna, The Princess Witch (unlock phase: burn one of her retainers to gain 2 blood)</li>
 *   <li>{@code 201204} Rosa Martínez (unlock phase: if another ready controlled vampire is a Regent, +1 blood — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201304} Soldat (burn The Edge to give any Black Hand vampire an optional maneuver)</li>
 *   <li>{@code 201333} Szechenyi Jolán, Mother of Horrors (after successful recruit/employ, can unlock during next discard phase)</li>
 *   <li>{@code 201375} Tobias Smith (action: give another non-titled controlled Sabbat vampire cap ≥ 6 the title of Bishop)</li>
 *   <li>{@code 201384} Torvus Bloodbeard (during any Methuselah's minion phase, burn The Edge to unlock Torvus)</li>
 *   <li>{@code 201397} Tyler (diablerie -> unlock &amp; +1 blood via {@link VampireSpecialRules}; once/turn burn 1 blood for +1 bleed or +1 vote)</li>
 *   <li>{@code 201423} Valkyrie (cannot perform directed actions unless Brunhilde is ready — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201434} Velya, The Flayer (once/combat during press step: discard [aus] card for 1 press)</li>
 *   <li>{@code 201435} Venere Carboni (if in torpor during unlock phase, burn 1 blood to move to ready region)</li>
 *   <li>{@code 201445} Victorine Lafourcade (when cap ≤ 4 vampire bleeds you, burn The Edge to fail action; 1 optional press each combat)</li>
 *   <li>{@code 201465} Weirich Waldburg (while ready, primogen you control get +1 stealth — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201469} William Biltmore (once/action burn 1 blood for +1 stealth)</li>
 *   <li>{@code 201478} Xaviar (ADV) (can unlock after a referendum called by him passes)</li>
 *   <li>{@code 201486} Yazid Tamari (ADV) (+1 stealth during directed actions via {@link VampireSpecialRules}; MERGED Anarch)</li>
 *   <li>{@code 201487} Yitzak (D action: lock a younger vampire and make it skip its next unlock)</li>
 *   <li>{@code 201502} Zayyat, The Sandstorm (+1 stealth action: move up to 3 blood to younger uncontrolled vampire; once/turn burn 2 blood for +2 stealth)</li>
 *   <li>{@code 201505} Zhara (leave torpor action costs 1 less blood — via {@link VampireSpecialRules})</li>
 * </ul>
 */
public final class VampireWave10EFactories {

    /** Serialized vampire attribute flag granting {@code Szechenyi Jolán} ({@code 201333}) a discard-phase unlock. */
    public static final String JOLAN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jolanUnlockReady");

    private static final String TYLER_ONCE_PER_TURN = "201397:once_per_turn";
    private static final String VELYA_USED_COMBAT = "velyaUsedCombat";
    private static final String WILLIAM_USED_ACTION = "williamStealthAction";
    private static final String GRANT_ACTIVE_ATTR = "wave10eGrantActive";

    private VampireWave10EFactories() {
    }

    /**
     * Builds the unlock-phase retainer-burning ability of {@code Carna, The Princess Witch}
     * ({@code 200248}): during your unlock phase, burn one of her retainers to gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder carnaBurnRetainerUnlock() {
        String actionId = "200248:unlock_burn_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Carna: Burn One of Her Retainers to Gain 2 Blood")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(VampireWave10EFactories::findAttachedRetainers)
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !findAttachedRetainers(provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(carna -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(retainer -> {
                            retainer.burn(Region.ASH_HEAP);
                            StandardGameActions.gainBloodCapped(carna, 2);
                        })));
    }

    private static List<UUID> findAttachedRetainers(View host) {
        return host.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the maneuver combat effect definition used by {@code Soldat} ({@code 201304}) when
     * burning The Edge to grant any Black Hand vampire an optional maneuver.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder soldatManeuverEffect() {
        return CombatEffectDefinition.builder("201304:maneuver_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("201304:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(GRANT_ACTIVE_ATTR, false))
                        .build());
    }

    /**
     * Builds the Edge-burning maneuver-granting ability of {@code Soldat} ({@code 201304}): burn
     * The Edge to give any Black Hand vampire in combat an optional maneuver.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder soldatBurnEdgeForManeuver() {
        return GameActionDefinitionBuilder.create("201304:edge_black_hand_maneuver")
                .name("Soldat: Burn The Edge to Give a Black Hand Vampire an Optional Maneuver")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> findCombatBlackHandVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && (combat.step() == CombatStep.BEFORE_RANGE || combat.step() == CombatStep.DETERMINE_RANGE)
                            && !findCombatBlackHandVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(soldat -> game.view().currentCombat()
                        .ifPresent(combat -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .ifPresent(targetId -> {
                                    if (!soldat.controllerId().equals(
                                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                        return;
                                    }
                                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                    grantTimedCombatEffectUse(game, combat, "201304:maneuver_effect",
                                            targetId, soldat.id(), "201304");
                                }))));
    }

    private static List<UUID> findCombatBlackHandVampires(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        return Stream.of(combat.actingMinionId(), combat.defendingMinionId())
                .filter(id -> id != null && game.hasView(id))
                .map(game::getView)
                .filter(v -> CardRequirements.isVampire().test(game, v)
                        && CardRequirements.isBlackHand().test(game, v))
                .map(View::id)
                .toList();
    }

    private static void grantTimedCombatEffectUse(
            Game game, CombatView combat, String defId, UUID targetId, UUID sourceId, String cardId) {
        CombatEffectView existing = combat.attachedEffects().stream()
                .filter(e -> defId.equals(e.definitionId()))
                .filter(e -> targetId.equals(e.subjectId().orElse(null)))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            existing.set(GRANT_ACTIVE_ATTR, true);
            existing.set(Attributes.USES_REMAINING, 1);
            return;
        }
        CombatEffectDefinition def = game.combatEffectDefinitions().byId(defId);
        CombatEffectView created = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .subjectId(targetId)
                .sourceCardId(sourceId)
                .cardId(cardId)
                .build();
        created.set(GRANT_ACTIVE_ATTR, true);
        combat.reconcile();
    }

    /**
     * Builds the discard-phase unlock ability of {@code Szechenyi Jolán, Mother of Horrors}
     * ({@code 201333}) after performing a successful recruit or employ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jolanDiscardUnlock() {
        return GameActionDefinitionBuilder.create("201333:discard_unlock")
                .name("Szechenyi Jolán: Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(JOLAN_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(jolan -> {
                    jolan.set(JOLAN_UNLOCK_READY, (String) null);
                    jolan.set(Attributes.LOCKED, false);
                }));
    }

    /**
     * Builds the Bishop-granting action of {@code Tobias Smith} ({@code 201375}): give another
     * non-titled Sabbat vampire you control with capacity 6 or more the title of Bishop.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tobiasGrantBishopAction() {
        String actionId = "201375:grant_bishop";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tobias Smith: Give Another Non-Titled Sabbat Vampire (Cap >= 6) Title of Bishop")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.TITLE, Title.BISHOP);
                                    game.checkTitleContest(target);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(tobias -> findBishopCandidates(av.game(), tobias))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findBishopCandidates(game, actor).isEmpty()));
    }

    private static List<UUID> findBishopCandidates(Game game, View tobias) {
        UUID ctrlId = tobias.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(tobias.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                .filter(v -> CardRequirements.isNonTitled().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 6)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Edge-burning unlock ability of {@code Torvus Bloodbeard} ({@code 201384}): during
     * any Methuselah's minion phase, burn The Edge to unlock Torvus.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder torvusBurnEdgeUnlock() {
        return GameActionDefinitionBuilder.create("201384:edge_unlock")
                .name("Torvus Bloodbeard: Burn The Edge to Unlock")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().phase() == Phase.MINION)
                .evaluate((game, av) -> av.provider().ifPresent(torvus -> {
                    if (torvus.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        torvus.set(Attributes.LOCKED, false);
                    }
                }));
    }

    /**
     * Builds the once-per-turn bleed boost of {@code Tyler} ({@code 201397}): burn 1 blood for
     * {@code +1} bleed (shares once-per-turn limit with {@link #tylerBurnBloodForVote()}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tylerBurnBloodForBleed() {
        return GameActionDefinitionBuilder.create("201397:burn_for_bleed")
                .name("Tyler: Burn 1 Blood for +1 Bleed (Once Per Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(TYLER_ONCE_PER_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED;
                })
                .evaluate((game, av) -> av.provider().ifPresent(tyler -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (tyler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(tyler, 1);
                                tyler.markUsedThisTurn(TYLER_ONCE_PER_TURN);
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the once-per-turn vote boost of {@code Tyler} ({@code 201397}): burn 1 blood for
     * {@code +1} vote during the polling step of a referendum (shares once-per-turn limit with
     * {@link #tylerBurnBloodForBleed()}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tylerBurnBloodForVote() {
        return GameActionDefinitionBuilder.create("201397:burn_for_vote")
                .name("Tyler: Burn 1 Blood for +1 Vote (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(TYLER_ONCE_PER_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(tyler -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            if (tyler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(tyler, 1);
                                tyler.markUsedThisTurn(TYLER_ONCE_PER_TURN);
                                ref.addMinionBonusVotes(tyler.id(), 1);
                            }
                        })));
    }

    /**
     * Builds the press combat effect definition used by {@code Velya, The Flayer} ({@code 201434})
     * when discarding an Auspex {@code [aus]} card during the press step.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder velyaPressEffect() {
        return CombatEffectDefinition.builder("201434:press_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .pressGrant(PressGrant.builder("201434:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(GRANT_ACTIVE_ATTR, false))
                        .build());
    }

    /**
     * Builds the once-per-combat Auspex-discard press ability of {@code Velya, The Flayer}
     * ({@code 201434}): during the press step, discard a card requiring Auspex {@code [aus]} to
     * gain 1 press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder velyaDiscardAusForPress() {
        return GameActionDefinitionBuilder.create("201434:discard_aus_press")
                .name("Velya, The Flayer: Discard [aus] Card for 1 Press (Once Per Combat)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(v -> findHandCardsWithDiscipline(av.game(), v.controllerId(), Disciplines.AUSPEX))
                                .orElse(List.of()))
                        .build())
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
                    return combat != null
                            && combat.step() == CombatStep.PRESS
                            && combat.isCombatant(provider.id())
                            && !combat.id().toString().equals(provider.optionalString(VELYA_USED_COMBAT).orElse(null))
                            && !findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(velya -> game.view().currentCombat()
                        .ifPresent(combat -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .ifPresent(cardId -> {
                                    PlayerView ctrl = game.view().player(velya.controllerId());
                                    game.getView(cardId).moveTo(Region.ASH_HEAP);
                                    if (ctrl != null) {
                                        ctrl.reconcile();
                                    }
                                    velya.set(VELYA_USED_COMBAT, combat.id().toString());
                                    grantTimedCombatEffectUse(game, combat, "201434:press_effect",
                                            velya.id(), velya.id(), "201434");
                                }))));
    }

    private static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the torpor-escape unlock ability of {@code Venere Carboni} ({@code 201435}): if
     * Venere is in torpor during your unlock phase, burn 1 blood to move to your ready region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder venereTorporUnlock() {
        String actionId = "201435:unlock_leave_torpor";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Venere Carboni: Burn 1 Blood During Unlock Phase to Move from Torpor to Ready")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK)
                .evaluate((game, av) -> av.provider().ifPresent(venere -> {
                    if (venere.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(venere, 1);
                        venere.markUsedThisTurn(actionId);
                        venere.moveTo(Region.READY);
                        game.reconcile();
                    }
                }));
    }

    /**
     * Builds the Edge-burning bleed-cancelling ability of {@code Victorine Lafourcade}
     * ({@code 201445}): when a vampire of capacity 4 or less is bleeding you, burn The Edge to
     * cause the action to fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder victorineBurnEdgeFailBleed() {
        return GameActionDefinitionBuilder.create("201445:edge_fail_bleed")
                .name("Victorine Lafourcade: Burn The Edge to Cause Bleed by Cap <= 4 Vampire to Fail")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED
                            || !provider.controllerId().equals(action.targetPlayerId().orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && actor.integerValue(Attributes.CAPACITY, 0).value() <= 4;
                })
                .evaluate((game, av) -> av.provider().ifPresent(victorine -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (victorine.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                action.failFromEffect();
                            }
                        })));
    }

    /**
     * Builds the once-per-combat optional press combat effect of {@code Victorine Lafourcade}
     * ({@code 201445}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder victorineOptionalPress() {
        return CombatEffectDefinition.builder("201445:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201445:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the once-per-action stealth boost of {@code William Biltmore} ({@code 201469}): burn
     * 1 blood to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder williamBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("201469:burn_for_stealth")
                .name("William Biltmore: Burn 1 Blood for +1 Stealth (Once Per Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth()
                            && !action.id().toString().equals(provider.optionalString(WILLIAM_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(william -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (william.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(william, 1);
                                william.set(WILLIAM_USED_ACTION, action.id().toString());
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the post-referendum unlock ability of {@code Xaviar (ADV)} ({@code 201478}): during
     * the {@link ReferendumState#POST_REFERENDUM} window after a referendum called by Xaviar
     * passes, his controller may unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder xaviarPostReferendumUnlock() {
        return GameActionDefinitionBuilder.create("201478:post_ref_unlock")
                .name("Xaviar (ADV): Unlock After Passing Referendum")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                        return false;
                    }
                    if (ref.state() != ReferendumState.POST_REFERENDUM
                            && game.view().currentWindow() != GameWindow.REFERENDUM_POST) {
                        return false;
                    }
                    return ref.callingMinionId()
                            .map(provider.id()::equals)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(xaviar -> {
                    xaviar.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the {@code [MERGED]} Anarch sect attribute effect of {@code Yazid Tamari (ADV)}
     * ({@code 201486}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect yazidMergedAnarchSect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of(Sect.SABBAT.name()))
                        .alter(Sect.ANARCH.name(), "Yazid Tamari (ADV) [MERGED: Anarch]");
            }
        };
    }

    /**
     * Builds the locking directed action of {@code Yitzak} ({@code 201487}): lock a younger
     * vampire and prevent it from unlocking as normal during its next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder yitzakLockYoungerAction() {
        String actionId = "201487:lock_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Yitzak: Lock a Younger Vampire (Skips Next Unlock)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(y -> findReadyYoungerVampires(av.game(), y))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findReadyYoungerVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findReadyYoungerVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(ref.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the uncontrolled blood-transfer action of {@code Zayyat, The Sandstorm}
     * ({@code 201502}): move up to 3 blood from Zayyat to a younger vampire in your uncontrolled
     * region as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder zayyatTransferToUncontrolled() {
        String actionId = "201502:transfer_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zayyat: Move Up to 3 Blood to a Younger Uncontrolled Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(zayyat ->
                                action.targetMinion().ifPresent(target -> {
                                    int requested = action.optionalString(Attributes.AMOUNT)
                                            .map(Integer::parseInt)
                                            .orElse(1);
                                    int moved = Math.min(Math.min(3, Math.max(0, requested)),
                                            zayyat.optionalInteger(Attributes.BLOOD, 0));
                                    if (moved > 0) {
                                        StandardGameActions.payBlood(zayyat, moved);
                                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                                    }
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(z -> findYoungerUncontrolledVampires(av.game(), z))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject().map(z -> Math.min(3, z.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && !findYoungerUncontrolledVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findYoungerUncontrolledVampires(Game game, View zayyat) {
        UUID ctrlId = zayyat.controllerId();
        int cap = zayyat.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-turn stealth boost of {@code Zayyat, The Sandstorm} ({@code 201502}):
     * burn 2 blood to get {@code +2} stealth for the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder zayyatBurn2For2Stealth() {
        String actionId = "201502:burn_2_stealth_2";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zayyat: Burn 2 Blood for +2 Stealth (Once Per Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zayyat -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (zayyat.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(zayyat, 2);
                                zayyat.markUsedThisTurn(actionId);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 2);
                            }
                        })));
    }
}
