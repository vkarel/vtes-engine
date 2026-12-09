package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 Part 2 vampire special-text abilities introduced in Wave 12A.
 * <p>
 * Covers 25 Group 2 Part 2 vampires:
 * <ul>
 *   <li>{@code 200792} Kostantin, Baro of the Caravan (+1 stealth D action: steal an equipment)</li>
 *   <li>{@code 200797} Kyle Strathcona, Cardinal of Canada (unlock phase: move 1 blood to another controlled Sabbat vampire)</li>
 *   <li>{@code 200810} Lambach (once/combat burn 1 blood for aggravated hand strikes this round; +1 strength)</li>
 *   <li>{@code 200819} Lázár Dobrescu (D action: move 1 blood from prey's uncontrolled crypt card to own uncontrolled vampire)</li>
 *   <li>{@code 200832} Leon (Gangrel antitribu get -1 intercept against Leon via {@link VampireActionRules})</li>
 *   <li>{@code 200842} Lisette Vizquel (+1 intercept during diablerie actions via {@link VampireActionRules})</li>
 *   <li>{@code 200843} Lithrac (+2 controller votes on Blood Hunt against Lithrac via {@code BLOOD_HUNT_START} trigger; +1 stealth entering combat via {@link VampireActionRules})</li>
 *   <li>{@code 200874} Lucita (younger Sabbat vampires get -1 intercept against Lucita via {@link VampireActionRules})</li>
 *   <li>{@code 200889} Luther (+1 bleed vs controller of a ready Pander via {@link VampireActionRules})</li>
 *   <li>{@code 200911} March Halcyon (no Blood Hunt if diablerized via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200914} Marconius ([myt] cards cost -1 blood; +1 strength)</li>
 *   <li>{@code 200925} Marianna (other Methuselahs controlling a ready Giovanni burn 1 pool at unlock via {@link VampireLifecycleRules}; +1 strength vs Giovanni via {@link VampireCombatRules})</li>
 *   <li>{@code 200936} Mark (+1 intercept vs bleed actions via {@link VampireActionRules})</li>
 *   <li>{@code 200948} Mary the Black (once/round burn 1 blood for aggravated hand strikes that round; Infernal)</li>
 *   <li>{@code 200963} Matthias (while ready, Baali and Ministries get -1 bleed against controller via {@link VampireActionRules})</li>
 *   <li>{@code 200969} Melek (once/combat Strike: dodge; blood cursed)</li>
 *   <li>{@code 200972} Melisande (round 1 of combat: 1 optional limited additional strike)</li>
 *   <li>{@code 200980} Meshenka ([vic] cards cost -1 blood)</li>
 *   <li>{@code 200989} Miller Delmardigan, Teacher of Bahari ([cel] cards cost -1 blood; +1 strength)</li>
 *   <li>{@code 200995} Miriam Benyona (rescuing from torpor costs -1 blood via {@link VampireLifecycleRules}; unlock phase: move 1 blood to a ready vampire)</li>
 *   <li>{@code 201000} Mitchell, The Headhunter (rescuing Mitchell from torpor costs +1 blood via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201034} Nakova, Advocate of Golconda (if burned in combat, opposing minion takes 4 unpreventable damage via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201045} Nehsi (2 votes titled; 1 optional maneuver each combat)</li>
 *   <li>{@code 201051} Nettie Hale (+1 stealth employing retainers and recruiting allies via {@link VampireActionRules})</li>
 *   <li>{@code 201060} Nikolaus Vermeulen (unlock phase: move 1 blood to a Nosferatu in controller's uncontrolled region)</li>
 * </ul>
 */
public final class VampireWave12AFactories {

    /** Combat UUID marker tracking once-per-combat use of {@code Lambach} ({@code 200810}) aggravated hand strikes. */
    public static final String LAMBACH_USED_COMBAT = "lambachUsedCombat";

    /** Combat-round token ({@code combatId:round}) activating aggravated hand strikes for {@code Lambach} ({@code 200810}). */
    public static final String LAMBACH_AGG_ROUND = "lambachAggRound";

    /** Combat-round token ({@code combatId:round}) activating aggravated hand strikes for {@code Mary the Black} ({@code 200948}). */
    public static final String MARY_BLACK_AGG_ROUND = "maryBlackAggRound";

    /** Argument key for prey's uncontrolled crypt card targeted by {@code Lázár Dobrescu} ({@code 200819}). */
    public static final String LAZAR_SOURCE_UNCONTROLLED = "lazarSourceUncontrolled";

    /** Argument key for controller's uncontrolled vampire receiving blood from {@code Lázár Dobrescu} ({@code 200819}). */
    public static final String LAZAR_DEST_UNCONTROLLED = "lazarDestUncontrolled";

    private VampireWave12AFactories() {
    }

    /**
     * Builds the {@code +1} stealth directed action of {@code Kostantin, Baro of the Caravan}
     * ({@code 200792}): steal an equipment from a minion controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kostantinStealEquipment() {
        return GameActionDefinitionBuilder.create("200792:steal_equipment")
                .name("Kostantin: Steal an Equipment (+1 Stealth D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View kostantin = action.actingMinion().orElse(null);
                            View equip = action.targetCard().orElse(null);
                            if (kostantin == null || equip == null || !equip.isInPlay()) {
                                return;
                            }
                            equip.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(prevHost -> {
                                        prevHost.detachView(equip);
                                        prevHost.reconcile();
                                    });
                            equip.set(Attributes.CONTROLLER, kostantin.controllerId());
                            equip.moveTo(Region.READY);
                            kostantin.attachView(equip);
                            kostantin.reconcile();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.subject()
                                .map(k -> findStealableEquipment(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findStealableEquipment(game, subject).isEmpty()));
    }

    private static List<UUID> findStealableEquipment(Game game, View kostantin) {
        UUID ctrlId = kostantin.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.attachedToId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .isPresent())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase ability of {@code Kyle Strathcona, Cardinal of Canada}
     * ({@code 200797}): during controller's unlock phase, move 1 blood from Kyle to any other
     * controlled Sabbat vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kyleUnlockMoveBlood() {
        String actionId = "200797:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kyle Strathcona: Move 1 Blood to Another Controlled Sabbat Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(kyle -> findOtherControlledSabbatVampires(av.game(), kyle))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findOtherControlledSabbatVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(kyle -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (kyle.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(kyle, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            kyle.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOtherControlledSabbatVampires(Game game, View kyle) {
        UUID ctrlId = kyle.controllerId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.id().equals(kyle.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasSect(Sect.SABBAT).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat aggravated-hand-strike ability of {@code Lambach} ({@code 200810}):
     * burn 1 blood to make his hand strikes aggravated for the current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lambachAggHandStrike() {
        return GameActionDefinitionBuilder.create("200810:agg_hand_strike")
                .name("Lambach: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.isCombatant(provider.id())
                            && (combat.step() == CombatStep.BEFORE_STRIKES
                                    || combat.step() == CombatStep.CHOOSE_STRIKES)
                            && !combat.id().toString().equals(
                                    provider.optionalString(LAMBACH_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(lambach -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (lambach.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(lambach, 1);
                                lambach.set(LAMBACH_USED_COMBAT, combat.id().toString());
                                combat.attachEffect(
                                        StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                        lambach.id(),
                                        lambach.id(),
                                        lambach.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
    }

    /**
     * Builds the directed action of {@code Lázár Dobrescu} ({@code 200819}): move 1 blood from a
     * crypt card in prey's uncontrolled region to a vampire in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lazarMoveUncontrolledBlood() {
        return GameActionDefinitionBuilder.create("200819:move_uncontrolled_blood")
                .name("Lázár Dobrescu: Move 1 Blood from Prey's Uncontrolled Crypt to Own Uncontrolled")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View src = action.optionalId(LAZAR_SOURCE_UNCONTROLLED)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            View dst = action.optionalId(LAZAR_DEST_UNCONTROLLED)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (src == null || dst == null
                                    || src.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || dst.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || src.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            src.set(Attributes.BLOOD, src.optionalInteger(Attributes.BLOOD, 0) - 1);
                            dst.set(Attributes.BLOOD, dst.optionalInteger(Attributes.BLOOD, 0) + 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your prey")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(lazar -> findPreyIfEligibleForLazar(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(LAZAR_SOURCE_UNCONTROLLED)
                        .description("Choose an uncontrolled vampire controlled by your prey to take 1 blood from")
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(lazar -> findPreyUncontrolledWithBlood(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(LAZAR_DEST_UNCONTROLLED)
                        .description("Choose an uncontrolled vampire you control to receive 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(lazar -> findOwnUncontrolledVampires(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyIfEligibleForLazar(game, subject).isEmpty()));
    }

    private static List<UUID> findPreyIfEligibleForLazar(Game game, View lazar) {
        PlayerView ctrl = game.view().player(lazar.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        if (findPreyUncontrolledWithBlood(game, lazar).isEmpty()
                || findOwnUncontrolledVampires(game, lazar).isEmpty()) {
            return List.of();
        }
        return List.of(prey.id());
    }

    private static List<UUID> findPreyUncontrolledWithBlood(Game game, View lazar) {
        PlayerView ctrl = game.view().player(lazar.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isCrypt).orElse(true))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    private static List<UUID> findOwnUncontrolledVampires(Game game, View lazar) {
        UUID ctrlId = lazar.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-round aggravated-hand-strike ability of {@code Mary the Black}
     * ({@code 200948}): once each round, burn 1 blood to make the damage from her hand strikes
     * aggravated that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder maryTheBlackAggHandStrike() {
        return GameActionDefinitionBuilder.create("200948:agg_hand_strike")
                .name("Mary the Black: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || (combat.step() != CombatStep.BEFORE_STRIKES
                                    && combat.step() != CombatStep.CHOOSE_STRIKES)) {
                        return false;
                    }
                    return combat.attachedEffects().stream().noneMatch(e ->
                            StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE.equals(e.definition().id())
                                    && provider.id().equals(e.subjectId().orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(mary -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (mary.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(mary, 1);
                                combat.attachEffect(
                                        StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                        mary.id(),
                                        mary.id(),
                                        mary.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
    }

    /**
     * Builds the once-per-combat dodge strike of {@code Melek} ({@code 200969}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder melekDodgeCombatEffect() {
        return CombatEffectDefinition.builder("200969:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder("200969:dodge", StrikeKind.DODGE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

    /**
     * Builds the round-1 limited additional-strike ability of {@code Melisande} ({@code 200972}):
     * optional limited additional strike on the first round of combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder melisandeRound1AdditionalStrike() {
        String actionId = "200972:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Melisande: Gain 1 Optional Limited Additional Strike in Round 1")
                .combat(CombatEffectDefinition.builder("200972:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s)) {
                                combat.addLimitedAdditionalStrike(s);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentCombat()
                                        .filter(c -> c.round() == 1)
                                        .filter(c -> c.canGainLimitedAdditionalStrike(subject.id()))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(m -> m.markUsedInCombat(actionId)));
    }

    /**
     * Builds the unlock-phase ability of {@code Miriam Benyona} ({@code 200995}): during
     * controller's unlock phase, move 1 blood from Miriam to a ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder miriamUnlockMoveBlood() {
        String actionId = "200995:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Miriam Benyona: Move 1 Blood to a Ready Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(miriam -> findOtherReadyVampires(av.game(), miriam))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findOtherReadyVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(miriam -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (miriam.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(miriam, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            miriam.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOtherReadyVampires(Game game, View miriam) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(miriam.id()))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat optional maneuver of {@code Nehsi} ({@code 201045}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder nehsiManeuverCombatEffect() {
        return CombatEffectDefinition.builder("201045:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201045:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the unlock-phase ability of {@code Nikolaus Vermeulen} ({@code 201060}): during
     * controller's unlock phase, move 1 blood from Nikolaus to any Nosferatu in controller's
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nikolausUnlockMoveBlood() {
        String actionId = "201060:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nikolaus Vermeulen: Move 1 Blood to an Uncontrolled Nosferatu")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(nik -> findOwnUncontrolledNosferatu(av.game(), nik))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findOwnUncontrolledNosferatu(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(nik -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (nik.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(nik, 1);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                            nik.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOwnUncontrolledNosferatu(Game game, View nik) {
        UUID ctrlId = nik.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Nosferatu").test(game, v))
                .map(View::id)
                .toList();
    }
}
