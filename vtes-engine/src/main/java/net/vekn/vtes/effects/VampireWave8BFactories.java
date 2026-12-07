package net.vekn.vtes.effects;

import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 8B crypt vampires — completing the remaining 19 Group 1
 * vampires and bringing Group 1 to 100% special-text coverage.
 */
public final class VampireWave8BFactories {

    private VampireWave8BFactories() {
    }

    /**
     * Builds a reusable conditional combat strength bonus against opposing vampires of a given
     * clan (used by {@code Rake} {@code 201155} for +1 strength vs Ventrue, and reusable across
     * other clan-hatred vampires).
     *
     * @param targetClan opposing vampire clan name (e.g. {@code "Ventrue"})
     * @param bonus      strength delta
     * @param desc       human-readable modifier label
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect strengthBonusVsClan(String targetClan, int bonus, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return value;
                }
                View opp = host.game().getView(oppId);
                if (!hasClan(targetClan).test(host.game(), opp)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + bonus), desc);
            }
        };
    }

    /**
     * Builds the enter-combat action of {@code Roxanne, Rectrix of the 13th Floor} ({@code 201207}):
     * +1 stealth Ⓓ enter combat with a vampire of capacity below 4 controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder roxanneRush() {
        return VampireAbilityFactories.enterCombatAction(
                "201207", "Roxanne: Enter Combat with Young Vampire (+1 Stealth)", 1, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value() < 4
                        && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, cand));
    }

    /**
     * Builds the unlock-phase blood-transfer ability of {@code Sabine Lafitte} ({@code 201217}):
     * during controller's unlock phase (even in torpor), move 1 blood from Sabine to any controlled
     * Tremere.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sabineUnlockBloodAbility() {
        String actionId = "201217:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sabine Lafitte: Move 1 Blood to Controlled Tremere")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(sabine -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(sabine.id()))
                                .filter(v -> sabine.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> hasClan("Tremere").test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && hasClan("Tremere").test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(sabine -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(ignored -> sabine.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(sabine, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            sabine.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the permanent post-diablerie strength bonus of {@code Smudge the Ignored}
     * ({@code 201301}): +1 strength after diablerizing an older vampire for the first time.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect smudgeDiablerieStrengthEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()
                        || !host.optionalBoolean(Attributes.SMUDGE_DIABLERIE_BONUS, false)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength (Smudge diablerie)");
            }
        };
    }

    /**
     * Builds the torpor trigger of {@code Sylvester Simms} ({@code 201329}): if Sylvester goes
     * into torpor, each Methuselah burns 1 pool.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition sylvesterEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("201329:torpor_pool_burn")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> {
                    if (game.view().players() == null) {
                        return;
                    }
                    for (PlayerView player : game.view().players()) {
                        if (!player.isOusted()) {
                            StandardGameActions.payPool(game, player, 1);
                        }
                    }
                })
                .build();
    }

    /**
     * Builds the unlock-phase library-peek ability of {@code Tiberius, The Scandalmonger}
     * ({@code 201371}): if Tiberius is ready during controller's unlock phase, look at the top card
     * in controller's prey's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tiberiusUnlockPeekPreyLibrary() {
        return GameActionDefinitionBuilder.create("201371:peek_prey_library")
                .name("Tiberius: Look at Top Card of Prey's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !game.view().player(subject.id()).prey().library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tiberius -> {
                    List<CardView> preyLib = game.view().player(tiberius.controllerId()).prey().library();
                    if (!preyLib.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, preyLib.getFirst().id());
                    }
                }));
    }

    /**
     * Builds the library-peek ability of {@code Tusk, The Talebearer} ({@code 201395}): while Tusk
     * is ready, look at the top card of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tuskPeekLibrary() {
        return GameActionDefinitionBuilder.create("201395:peek_library")
                .name("Tusk: Look at Top Card of Your Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tusk -> {
                    List<CardView> lib = game.view().player(tusk.controllerId()).library();
                    if (!lib.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, lib.getFirst().id());
                    }
                }));
    }

    /**
     * Builds the action-declaration stealth ability of {@code Tusk, The Talebearer (ADV)}
     * ({@code 201396}): during the declaration of Tusk's action, burn the top card of controller's
     * library; if it requires Obfuscate ({@code obf}), Tusk gets +1 stealth for the current action;
     * otherwise Tusk burns 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tuskAdvBurnTopForStealth() {
        String actionId = "201396:burn_top_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tusk (ADV): Burn Top Library Card for +1 Stealth (if [obf])")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> a.state() == ActionState.DECLARED
                                                || a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED)
                                        .filter(a -> !a.id().toString().equals(
                                                subject.optionalString("usedAction:" + actionId).orElse(null)))
                                        .isPresent()
                                && !game.view().player(subject.controllerId()).library().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(tusk -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    PlayerView ctrl = game.view().player(tusk.controllerId());
                    if (action == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    CardView top = ctrl.library().getFirst();
                    boolean requiresObf = top.optionalCard()
                            .map(c -> c.get(Disciplines.OBFUSCATE))
                            .filter(v -> !v.isBlank())
                            .isPresent();
                    top.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    tusk.set("usedAction:" + actionId, action.id().toString());
                    if (requiresObf) {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    } else if (tusk.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(tusk, 1);
                    }
                }));
    }

    /**
     * Builds the unlock-phase defection trigger of {@code Uriah Winter} ({@code 201415}): if
     * controller's prey has more pool than controller at the beginning of controller's unlock phase
     * (even if Uriah is in torpor), prey takes control of Uriah.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition uriahUnlockDefectTrigger() {
        return TriggerDefinitionBuilder.create("201415:unlock_defect")
                .onPhaseBegin(Phase.UNLOCK)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(uriah -> {
                    if (!uriah.isInPlay() || uriah.isContested()) {
                        return;
                    }
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    if (activeId == null || !activeId.equals(uriah.controllerId())) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(activeId);
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey != null && !prey.id().equals(ctrl.id()) && prey.pool() > ctrl.pool()) {
                        uriah.set(Attributes.CONTROLLER, prey.id());
                        game.reconcile();
                    }
                }))
                .build();
    }

    /**
     * Builds the enter-combat action of {@code Wynn} ({@code 201476}): +1 stealth Ⓓ enter combat
     * with a vampire controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wynnRush() {
        return VampireAbilityFactories.enterCombatAction(
                "201476", "Wynn: Enter Combat with Predator/Prey Vampire (+1 Stealth)", 1, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, cand));
    }

    /**
     * Builds the {@code [MERGED]} combat ability of {@code Zack North (ADV)} ({@code 201499}):
     * once each round of combat, burn 1 blood to make the damage from Zack's hand strikes
     * aggravated for that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder zackNorthAdvMergedAggHand() {
        String actionId = "201499:merged_agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zack North (Merged): Burn 1 Blood for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .variableBloodCost((game, av) -> 1)
                .assignable(allOf(isVampire(), isMerged()))
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                || c.step() == CombatStep.DETERMINE_RANGE
                                                || c.step() == CombatStep.BEFORE_STRIKES
                                                || c.step() == CombatStep.CHOOSE_STRIKES
                                                || c.step() == CombatStep.RESOLVE_STRIKES)
                                        .filter(c -> !(c.id() + ":" + c.round()).equals(
                                                subject.optionalString("usedRound:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedRound:" + actionId, c.id() + ":" + c.round()))));
    }
}
