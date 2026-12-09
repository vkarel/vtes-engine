package net.vekn.vtes.effects;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.Game;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Factory methods for Wave 25 — the final 9 remaining {@code Action Modifier / Combat}
 * cards in the VTES card pool (bringing the {@code Action Modifier / Combat} category to 100%).
 *
 * <ul>
 *   <li>{@code 100174} — Blade Clot</li>
 *   <li>{@code 100584} — Draught of the Soul</li>
 *   <li>{@code 101075} — Lay Low</li>
 *   <li>{@code 101382} — Penitent Resilience</li>
 *   <li>{@code 101479} — Predator's Transformation</li>
 *   <li>{@code 101736} — Shadow Boxing</li>
 *   <li>{@code 101797} — Slake the Thirst</li>
 *   <li>{@code 101836} — Soul Stealing</li>
 *   <li>{@code 101928} — Taking the Skin: Minion</li>
 * </ul>
 */
public final class ModifierCombatWave25Factories {

    private static final String BLOOD_BROTHERS_CLAN = "Blood Brothers";

    private ModifierCombatWave25Factories() {
    }

    /**
     * Builds {@code Blade Clot} ({@code 100174}): Anarch Action Modifier / Combat — only usable
     * when this Anarch diablerizes a vampire with capacity 7 or more. Put this card in play with
     * 3 clot counters. When an Anarch you control inflicts hand or melee weapon damage, you may
     * move a clot counter from this card to the opposing minion. A minion with a clot counter
     * goes to torpor (or burns if an ally) during its unlock phase; rescuing the vampire with an
     * older vampire burns all clot counters on it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bladeClot(String id) {
        BiPredicate<Game, View> diablerizedCap7InAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(a -> a.optionalInteger(Attributes.DIABLERIZED_CAPACITY, 0) >= 7)
                        .isPresent();
        BiPredicate<Game, View> diablerizedCap7InCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(c -> c.optionalInteger(Attributes.DIABLERIZED_CAPACITY, 0) >= 7)
                        .isPresent();

        return CardBuilder.create(id)
                .name("Blade Clot")
                .type("Action Modifier / Combat")
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Blade Clot (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> putBladeClotInPlay(game, card, action.actingPlayerId()))))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), diablerizedCap7InAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Blade Clot (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.sourceCardId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> eff.subject()
                                                .ifPresent(s -> putBladeClotInPlay(game, card, s.controllerId()))))
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(diablerizedCap7InCombat))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_clot")
                        .name("Blade Clot: Move Clot Counter to Opposing Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                                && findAnarchHandMeleeCombatant(game, provider.controllerId()).isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID anarchId = findAnarchHandMeleeCombatant(game, provider.controllerId()).orElse(null);
                            if (combat == null || anarchId == null) {
                                return;
                            }
                            int remaining = provider.optionalInteger(Attributes.CLOT_COUNTERS, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(anarchId);
                            if (oppId != null && game.hasView(oppId)) {
                                View opp = game.getView(oppId);
                                opp.set(Attributes.CLOT_COUNTERS, opp.optionalInteger(Attributes.CLOT_COUNTERS, 0) + 1);
                            }
                            provider.set(Attributes.CLOT_COUNTERS, remaining - 1);
                            combat.set(combat.isActingMinion(anarchId)
                                    ? Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING
                                    : Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Draught of the Soul} ({@code 100584}): {@code [aus][qui]} Action Modifier /
     * Combat — only usable after this acting vampire burns another vampire.
     * {@code [qui]} gain 1 blood; {@code [aus][qui]} also attach for +1 intercept;
     * {@code [AUS][QUI]} also +1 bleed against the burned vampire's controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder draughtOfTheSoul(String id) {
        AttributeEffect conditionalBleed = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (provider == null || host == null) {
                    return value;
                }
                UUID targetPlayer = provider.optionalId(Attributes.DRAUGHT_TARGET_PLAYER).orElse(null);
                if (targetPlayer == null) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null
                        || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())
                        || !targetPlayer.equals(action.targetPlayerId().orElse(null))) {
                    return value;
                }
                int current = Integer.parseInt(value.value());
                return value.alter(String.valueOf(current + 1), "+1 bleed from Draught of the Soul");
            }
        };

        return CardBuilder.create(id)
                .name("Draught of the Soul")
                .type("Action Modifier / Combat")
                .disciplines("aus qui")
                .attributeEffect(deltaEffect(Attributes.INTERCEPT, 1, "+1 intercept from Draught of the Soul"))
                .attributeEffect(conditionalBleed)
                .gameAction(draughtModifier(id + ":qui_mod", "Draught of the Soul [qui] (Action Modifier)",
                        vampireWith("qui"), false, false))
                .gameAction(draughtCombat(id + ":qui_combat", "Draught of the Soul [qui] (Combat)",
                        vampireWith("qui"), false, false))
                .gameAction(draughtModifier(id + ":aus_qui_mod", "Draught of the Soul [aus][qui] (Action Modifier)",
                        vampireWithAll("aus", "qui"), true, false))
                .gameAction(draughtCombat(id + ":aus_qui_combat", "Draught of the Soul [aus][qui] (Combat)",
                        vampireWithAll("aus", "qui"), true, false))
                .gameAction(draughtModifier(id + ":sup_mod", "Draught of the Soul [AUS][QUI] (Action Modifier)",
                        vampireWithAllSuperior("aus", "qui"), true, true))
                .gameAction(draughtCombat(id + ":sup_combat", "Draught of the Soul [AUS][QUI] (Combat)",
                        vampireWithAllSuperior("aus", "qui"), true, true));
    }

    /**
     * Builds {@code Lay Low} ({@code 101075}): Anarch Action Modifier / Combat, cost 1 blood —
     * only usable when a Blood Hunt referendum passes and would burn this Anarch. Moves this
     * Anarch to its permanent controller's uncontrolled region (breaking any temporary control
     * effects), preserving all attached cards and counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder layLow(String id) {
        return CardBuilder.create(id)
                .name("Lay Low")
                .type("Action Modifier / Combat")
                .sect(Sect.ANARCH)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Lay Low")
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                canPayBlood(1),
                                (game, subject) -> game != null
                                        && subject != null
                                        && subject.isInPlay()
                                        && game.view().currentReferendum()
                                                .filter(ref -> StandardGameActions.BLOOD_HUNT_REFERENDUM
                                                        .equals(ref.definition().id()))
                                                .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                                                .filter(ref -> ref.outcome().orElse(null) == ReferendumOutcome.PASSED)
                                                .filter(ref -> ref.optionalBoolean(
                                                        Attributes.BLOOD_HUNT_BURN_PENDING, false))
                                                .filter(ref -> Optional.of(subject.id()).equals(ref.targetMinionId()))
                                                .isPresent()))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (subject == null || ref == null) {
                                return;
                            }
                            StandardGameActions.payBlood(subject, 1);
                            ref.set(Attributes.BLOOD_HUNT_BURN_PENDING, false);
                            UUID permanentCtrl = subject.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO)
                                    .or(() -> subject.optionalId(Attributes.OWNER))
                                    .orElse(subject.controllerId());
                            if (permanentCtrl != null) {
                                subject.set(Attributes.CONTROLLER, permanentCtrl);
                            }
                            subject.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, (String) null);
                            subject.set(Attributes.LOCKED, false);
                            subject.moveTo(Region.UNCONTROLLED);
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(game.view()::player)
                                        .ifPresent(PlayerView::reconcile);
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Penitent Resilience} ({@code 101382}): {@code [for][obe]} Action Modifier /
     * Combat — {@code [for]} combat round: treat aggravated damage as normal and immune to Flash
     * Grenade; {@code [for][obe]} same for entire combat; {@code [FOR][OBE]} modifier as action
     * is announced: choose a vampire who cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder penitentResilience(String id) {
        return CardBuilder.create(id)
                .name("Penitent Resilience")
                .type("Action Modifier / Combat")
                .disciplines("for obe")
                .gameAction(GameActionDefinitionBuilder.create(id + ":for")
                        .name("Penitent Resilience [for]")
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":for_obe")
                        .name("Penitent Resilience [for][obe]")
                        .combat(CombatEffectDefinition.builder(id + ":for_obe")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWithAll("for", "obe")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Penitent Resilience [FOR][OBE]")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, candidate) -> candidate != null
                                        && Optional.of(candidate.id())
                                                .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithAllSuperior("for", "obe"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Predator's Transformation} ({@code 101479}): {@code [abo]} Reflex / Action
     * Modifier / Combat — {@code [abo]} Reflex: cancel a frenzy card played on this vampire;
     * {@code [abo]} Action Modifier as action is announced: +1 stealth even if not yet needed;
     * {@code [ABO]} Action Modifier / Combat when this vampire burns a minion controlled by your
     * prey (in combat or directed action, max 1/action): prey burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder predatorsTransformation(String id) {
        BiPredicate<Game, View> burnedPreyMinionInAction = (game, subject) -> game != null
                && subject != null
                && !subject.isUsedInAction(id + ":sup")
                && game.view().currentAction()
                        .filter(a -> a.isDirected())
                        .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(a -> isPreyPlayer(game, subject.controllerId(),
                                a.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                        .isPresent();
        BiPredicate<Game, View> burnedPreyMinionInCombat = (game, subject) -> game != null
                && subject != null
                && !subject.isUsedInAction(id + ":sup")
                && game.view().currentCombat()
                        .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(c -> isPreyPlayer(game, subject.controllerId(),
                                c.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                        .isPresent();

        return CardBuilder.create(id)
                .name("Predator's Transformation")
                .type("Action Modifier / Combat")
                .reflex()
                .disciplines("abo")
                .gameAction(cancelFrenzyOnSelfAction(id + ":reflex", "Predator's Transformation [abo] (Cancel Frenzy)"))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_mod")
                        .name("Predator's Transformation [abo] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Predator's Transformation"))
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Predator's Transformation [ABO] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInAction(id + ":sup");
                                    action.optionalId(Attributes.BURNED_MINION_CONTROLLER)
                                            .map(game.view()::player)
                                            .ifPresent(prey -> StandardGameActions.payPool(game, prey, 2));
                                })))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), burnedPreyMinionInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Predator's Transformation [ABO] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":sup_combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInAction(id + ":sup");
                                    combat.optionalId(Attributes.BURNED_MINION_CONTROLLER)
                                            .map(game.view()::player)
                                            .ifPresent(prey -> StandardGameActions.payPool(game, prey, 2));
                                }))
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(burnedPreyMinionInCombat));
    }

    /**
     * Builds {@code Shadow Boxing} ({@code 101736}): {@code [obf][pot]} Action Modifier / Combat —
     * {@code [obf][pot]} Combat: maneuver to close range OR press to continue combat;
     * {@code [OBF][POT]} Action Modifier: only usable after a combat resulting from a block when
     * the blocking minion is not ready; burn 1 blood to continue the action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowBoxing(String id) {
        return CardBuilder.create(id)
                .name("Shadow Boxing")
                .type("Action Modifier / Combat")
                .disciplines("obf pot")
                .gameAction(GameActionDefinitionBuilder.create(id + ":maneuver")
                        .name("Shadow Boxing [obf][pot] (Maneuver to Close)")
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("obf", "pot")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Shadow Boxing [obf][pot] (Press to Continue)")
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("obf", "pot")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Shadow Boxing [OBF][POT] (Continue Action)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableAfterBlocking()
                                .onAttach(StandardGameActions::applyGoGetterContinue))
                        .assignable(vampireWithAllSuperior("obf", "pot"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(ActionView::blockingMinion)
                                        .map(blocker -> blocker.optionalEnum(Attributes.REGION, Region.class, null)
                                                != Region.READY)
                                        .orElse(false))));
    }

    /**
     * Builds {@code Slake the Thirst} ({@code 101797}): {@code [san]} Action Modifier / Combat —
     * only usable after this Blood Brother gains blood. Choose another ready Blood Brother of the
     * same circle to gain the same amount of blood ({@code [san]} combat, {@code [SAN]} modifier).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder slakeTheThirst(String id) {
        BiPredicate<Game, View> eligibleBloodBrother = (game, subject) -> game != null
                && subject != null
                && hasClan(BLOOD_BROTHERS_CLAN).test(game, subject)
                && subject.optionalInteger(Attributes.LAST_BLOOD_GAINED, 0) > 0
                && !otherReadyCircleBloodBrothers(game, subject).isEmpty();
        GameActionArgument targetArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.subject()
                        .map(s -> otherReadyCircleBloodBrothers(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();

        return CardBuilder.create(id)
                .name("Slake the Thirst")
                .type("Action Modifier / Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Slake the Thirst [san] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                .build())
                        .argument(targetArg)
                        .assignable(allOf(vampireWith("san"), hasClan(BLOOD_BROTHERS_CLAN)))
                        .usable(eligibleBloodBrother))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Slake the Thirst [SAN] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null))))
                        .argument(targetArg)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(BLOOD_BROTHERS_CLAN)))
                        .usable(allOf(isReady(), eligibleBloodBrother)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod_post")
                        .name("Slake the Thirst [SAN] (Post-Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null))))
                        .argument(targetArg)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(BLOOD_BROTHERS_CLAN)))
                        .usable(allOf(isReady(), eligibleBloodBrother)));
    }

    /**
     * Builds {@code Soul Stealing} ({@code 101836}): {@code [nec]} Action Modifier / Combat —
     * only usable if this vampire burns a vampire controlled by your prey. Gains blood equal to
     * half the burned vampire's capacity rounded down ({@code [nec]} action modifier,
     * {@code [NEC]} combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulStealing(String id) {
        BiPredicate<Game, View> burnedPreyVampInAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> a.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                        .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(a -> isPreyPlayer(game, subject.controllerId(),
                                a.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                        .isPresent();
        BiPredicate<Game, View> burnedPreyVampInCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .filter(c -> c.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                        .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                        .filter(c -> isPreyPlayer(game, subject.controllerId(),
                                c.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                        .isPresent();

        return CardBuilder.create(id)
                .name("Soul Stealing")
                .type("Action Modifier / Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Soul Stealing [nec] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    int gain = action.optionalInteger(Attributes.BURNED_MINION_CAPACITY, 0) / 2;
                                    if (gain > 0) {
                                        StandardGameActions.gainBloodCapped(subject, gain);
                                    }
                                })))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), burnedPreyVampInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Soul Stealing [NEC] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    int gain = combat.optionalInteger(Attributes.BURNED_MINION_CAPACITY, 0) / 2;
                                    if (gain > 0) {
                                        StandardGameActions.gainBloodCapped(subject, gain);
                                    }
                                }))
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(burnedPreyVampInCombat));
    }

    /**
     * Builds {@code Taking the Skin: Minion} ({@code 101928}): {@code [abo]} Reflex / Skin /
     * Action Modifier / Combat — {@code [abo]} Reflex: cancel a frenzy card played on this
     * vampire; {@code [abo]} Skin: play when this vampire burns a minion (max 1 skin on minion).
     * Attach to this vampire, unlock it, allow an additional bleed this turn, grant +1 bleed and
     * +1 stealth when bleeding, and burn this card during controller's discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder takingTheSkinMinion(String id) {
        BiPredicate<Game, View> noSkinAttached = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                        .filter(View::isInPlay)
                        .flatMap(v -> v.optionalCard().stream())
                        .noneMatch(c -> "Skin".equalsIgnoreCase(c.get(Card.SUBTYPE))
                                || c.name().startsWith("Taking the Skin:"));
        BiPredicate<Game, View> burnedMinionInAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                        .isPresent();
        BiPredicate<Game, View> burnedMinionInCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                        .isPresent();

        return CardBuilder.create(id)
                .name("Taking the Skin: Minion")
                .type("Action Modifier / Combat")
                .subtype("Skin")
                .reflex()
                .disciplines("abo")
                .attributeEffect(deltaEffect(
                        Attributes.BLEED_AMOUNT, 1, "+1 bleed from Taking the Skin: Minion"))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.BLEED
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        int current = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(current + 1),
                                "+1 stealth when bleeding from Taking the Skin: Minion");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(source -> {
                            StandardGameActions.burnPermanentToAshHeap(game, source);
                            game.reconcile();
                        }))
                        .build())
                .gameAction(cancelFrenzyOnSelfAction(id + ":reflex", "Taking the Skin: Minion [abo] (Cancel Frenzy)"))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Taking the Skin: Minion [abo] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    View card = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    attachSkinMinion(game, subject, card);
                                }))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), noSkinAttached, burnedMinionInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Taking the Skin: Minion [abo] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    View card = eff.sourceCardId()
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    attachSkinMinion(game, subject, card);
                                })
                                .build())
                        .assignable(vampireWith("abo"))
                        .usable(allOf(noSkinAttached, burnedMinionInCombat)));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static AttributeEffect deltaEffect(String attribute, int delta, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                int current = Integer.parseInt(value.value());
                return value.alter(String.valueOf(current + delta), description);
            }
        };
    }

    private static void putBladeClotInPlay(Game game, View card, UUID controllerId) {
        if (game == null || card == null || controllerId == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, controllerId);
        card.set(Attributes.CLOT_COUNTERS, 3);
        card.moveTo(Region.IN_PLAY);
        game.reconcile();
    }

    private static Optional<UUID> findAnarchHandMeleeCombatant(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return Optional.empty();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return Optional.empty();
        }
        if (combat.optionalBoolean(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING, false)
                && isControlledAnarch(game, combat.actingMinionId(), controllerId)) {
            return Optional.of(combat.actingMinionId());
        }
        if (combat.optionalBoolean(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false)
                && isControlledAnarch(game, combat.defendingMinionId(), controllerId)) {
            return Optional.of(combat.defendingMinionId());
        }
        return Optional.empty();
    }

    private static boolean isControlledAnarch(Game game, UUID minionId, UUID controllerId) {
        if (minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View minion = game.getView(minionId);
        return controllerId.equals(minion.controllerId())
                && vampireOfSect(Sect.ANARCH).test(game, minion);
    }

    private static GameActionDefinitionBuilder draughtModifier(
            String defId, String name, BiPredicate<Game, View> assignable, boolean attach, boolean superior) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .modifier(ActionEffectDefinition.modifier()
                        .usablePostAction()
                        .onAttach((game, action, eff) -> {
                            View subject = eff.subject().orElse(null);
                            View card = eff.optionalId(Attributes.SOURCE_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            UUID burnedCtrl = action.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null);
                            applyDraught(game, subject, card, burnedCtrl, attach, superior);
                        }))
                .assignable(assignable)
                .usable(allOf(
                        isReady(),
                        (game, subject) -> game != null
                                && subject != null
                                && game.view().currentAction()
                                        .filter(a -> a.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                                        .filter(a -> Optional.of(subject.id())
                                                .equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                                        .isPresent()));
    }

    private static GameActionDefinitionBuilder draughtCombat(
            String defId, String name, BiPredicate<Game, View> assignable, boolean attach, boolean superior) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                        .onAttach((game, combat, eff) -> {
                            View subject = eff.subject().orElse(null);
                            View card = eff.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            UUID burnedCtrl = combat.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null);
                            applyDraught(game, subject, card, burnedCtrl, attach, superior);
                        })
                        .build())
                .assignable(assignable)
                .usable((game, subject) -> game != null
                        && subject != null
                        && game.view().currentCombat()
                                .filter(c -> c.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                                .filter(c -> Optional.of(subject.id())
                                        .equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                                .isPresent());
    }

    private static void applyDraught(
            Game game, View subject, View card, UUID burnedControllerId, boolean attach, boolean superior) {
        if (game == null || subject == null) {
            return;
        }
        StandardGameActions.gainBloodCapped(subject, 1);
        if (attach && card != null) {
            card.set(Attributes.CONTROLLER, subject.controllerId());
            if (superior && burnedControllerId != null) {
                card.set(Attributes.DRAUGHT_TARGET_PLAYER, burnedControllerId);
            }
            card.moveTo(Region.IN_PLAY);
            subject.attachView(card);
            game.reconcile();
        }
    }

    private static GameActionDefinitionBuilder cancelFrenzyOnSelfAction(String defId, String name) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .use()
                .assignable(vampireWith("abo"))
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        isReady(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            GameActionView ga = game.view().currentGameAction().orElse(null);
                            if (ga == null
                                    || !ga.provider().flatMap(View::optionalCard).map(Card::isFrenzy).orElse(false)) {
                                return false;
                            }
                            return subject != null
                                    && (Optional.of(subject.id()).equals(ga.subjectId())
                                            || Optional.of(subject.id())
                                                    .equals(ga.optionalId(Attributes.TARGET_MINION)));
                        }))
                .evaluate((game, av) -> {
                    av.cancelParent();
                    av.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        card.optionalId(Attributes.OWNER)
                                .map(game.view()::player)
                                .ifPresent(PlayerView::reconcile);
                    });
                });
    }

    private static boolean isPreyPlayer(Game game, UUID controllerId, UUID targetPlayerId) {
        if (game == null || controllerId == null || targetPlayerId == null) {
            return false;
        }
        PlayerView ctrl = game.view().player(controllerId);
        return ctrl != null && targetPlayerId.equals(ctrl.prey().id());
    }

    private static List<View> otherReadyCircleBloodBrothers(Game game, View subject) {
        if (game == null || subject == null || !hasClan(BLOOD_BROTHERS_CLAN).test(game, subject)) {
            return List.of();
        }
        UUID ctrlId = subject.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> hasClan(BLOOD_BROTHERS_CLAN).test(game, v))
                .toList();
    }

    private static void applySlakeTheThirst(Game game, View subject, UUID targetId) {
        if (game == null || subject == null || targetId == null || !game.hasView(targetId)) {
            return;
        }
        int gained = subject.optionalInteger(Attributes.LAST_BLOOD_GAINED, 0);
        if (gained > 0) {
            StandardGameActions.gainBloodCapped(game.getView(targetId), gained);
        }
    }

    private static void attachSkinMinion(Game game, View subject, View card) {
        if (game == null || subject == null || card == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        subject.set(Attributes.LOCKED, false);
        subject.set(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN,
                subject.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0) + 1);
        String prohibited = subject.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (!prohibited.isBlank()) {
            String filtered = Arrays.stream(prohibited.split(","))
                    .map(String::trim)
                    .filter(tok -> !tok.isEmpty() && !StandardGameActions.BLEED.equals(tok))
                    .collect(Collectors.joining(","));
            subject.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, filtered.isEmpty() ? null : filtered);
        }
        game.reconcile();
    }
}
