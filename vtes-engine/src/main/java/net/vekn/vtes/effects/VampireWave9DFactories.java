package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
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
 * Reusable ability factories for Wave 9D Group 5 crypt vampires (20 special-text Group 5
 * vampires).
 */
public final class VampireWave9DFactories {

    /** Serialized boolean attribute marking a wraith ally as seen for {@code Paolo Sardenzo}. */
    public static final String WRAITH_ENTERED_TRACKED = "wraithEnteredTracked";

    /** KRCG card IDs of Blood Brothers belonging to the Kiev circle. */
    private static final Set<String> KIEV_CIRCLE_IDS = Set.of(
            "200319", // Danylo
            "200497", // Gavrylo
            "200799", // Kyrylo
            "201105", // Pavlo
            "201459"  // Volo
    );

    private VampireWave9DFactories() {
    }

    /**
     * Builds the once-per-round combat ability of {@code Lady Vadislava} ({@code 201516}): burn
     * 1 blood to make the damage from her hand strikes aggravated that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ladyVadislavaAggravatedHand() {
        String actionId = "201516:agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lady Vadislava: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder("201516:agg_effect")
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
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombatRound(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, 1);
                    vamp.markUsedInCombatRound(actionId);
                }));
    }

    /**
     * Builds the once-per-combat dodge ability of {@code Marcia Felicia Licinia}
     * ({@code 200912}): burn 1 blood to strike: dodge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marciaBurnForDodge() {
        String actionId = "200912:dodge_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcia Felicia Licinia: Burn 1 Blood to Strike: Dodge")
                .combat(CombatEffectDefinition.builder("200912:dodge_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200912:dodge", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(marcia -> {
                    StandardGameActions.payBlood(marcia, 1);
                    marcia.markUsedInCombat(actionId);
                }));
    }

    /**
     * Builds the unlock-phase transfer ability of {@code Pavlo} ({@code 201105}): during your
     * unlock phase, move 1 blood from Pavlo to a ready Blood Brother of the Kiev circle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pavloUnlockBloodTransfer() {
        String actionId = "201105:kiev_blood_transfer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pavlo: Move 1 Blood to a Ready Kiev Circle Blood Brother")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(pavlo -> av.game().views()
                                .filter(v -> isOtherReadyKievBrother(pavlo, v))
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
                        && game.views().anyMatch(v -> isOtherReadyKievBrother(provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(pavlo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(pavlo, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            pavlo.markUsedThisTurn(actionId);
                        })));
    }

    private static boolean isOtherReadyKievBrother(View pavlo, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(pavlo.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && KIEV_CIRCLE_IDS.contains(v.optionalString(Attributes.CARD_ID).orElse(""));
    }

    /**
     * Builds the steal-minion combat strike of {@code Pentweret} ({@code 201109}): in combat with
     * an ally costing 3 or fewer blood or pool or a vampire with capacity 3 or less, burn 2 blood
     * to strike: steal that minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pentweretStealStrike() {
        String actionId = "201109:steal_strike_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pentweret: Burn 2 Blood to Strike: Steal Opposing Minion")
                .combat(CombatEffectDefinition.builder("201109:steal_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("201109:steal_minion", StrikeKind.SPECIAL)
                                .allowedRanges(CombatRange.CLOSE)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        View opp = game.getView(oppId);
                                        PlayerView ctrl = game.view().player(striker.controllerId());
                                        if (ctrl != null && isPentweretTarget(game, opp)) {
                                            StandardGameActions.transferPermanentControl(game, opp, ctrl);
                                        }
                                    }
                                })
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(2),
                        (game, subject) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (subject == null || combat == null || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && isPentweretTarget(game, game.getView(oppId));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(pent -> StandardGameActions.payBlood(pent, 2)));
    }

    private static boolean isPentweretTarget(Game game, View v) {
        if (v == null || !v.isInPlay() || v.isContested()) {
            return false;
        }
        if (isVampire().test(game, v)) {
            return v.integerValue(Attributes.CAPACITY, 0).value() <= 3;
        }
        if (isAlly().test(game, v)) {
            Card c = v.optionalCard().orElse(null);
            if (c == null) {
                return false;
            }
            int total = CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)
                    + CardCostCalculator.parsePrintedCost(c, Card.POOL_COST);
            return total <= 3;
        }
        return false;
    }

    /**
     * Builds the conditional {@code +1 bleed} {@link AttributeEffect} of {@code Rurik Rakoczy}
     * ({@code 201519}): while {@code Ludmijla Rakoczy} ({@code 200879}) is ready, Rurik gets
     * +1 bleed.
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    public static AttributeEffect rurikLudmijlaBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested() || host.game() == null) {
                    return current;
                }
                boolean ludmijlaReady = host.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && "200879".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                if (!ludmijlaReady) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 bleed from Rurik Rakoczy (Ludmijla ready)");
            }
        };
    }

    /**
     * Builds the dynamic {@code +1 bleed per unique hunting ground in play} {@link AttributeEffect}
     * of {@code Santaleous} ({@code 201235}).
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    public static AttributeEffect santaleousHuntingGroundBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested() || host.game() == null) {
                    return current;
                }
                int uniqueHgs = (int) host.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalCard()
                                .map(c -> c.isUnique() && c.isHuntingGround())
                                .orElse(false))
                        .count();
                if (uniqueHgs <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + uniqueHgs),
                                "+" + uniqueHgs + " bleed from Santaleous (unique hunting grounds)");
            }
        };
    }

    /**
     * Builds the cancel-master ability of {@code Santaleous} ({@code 201235}): burn 3 blood in
     * {@link GameWindow#CANCEL_WINDOW} to cancel a master card as it is played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder santaleousCancelMaster() {
        String actionId = "201235:cancel_master";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Santaleous: Burn 3 Blood to Cancel Master Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 3
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    return pending != null && pending.definition().type() == GameActionType.MASTER;
                })
                .evaluate((game, av) -> av.provider().ifPresent(sant -> {
                    StandardGameActions.payBlood(sant, 3);
                    av.cancelParent();
                }));
    }

    /**
     * Builds the enter-combat action of {@code Shiloh Marie, Vengeance} ({@code 201284}): enter
     * combat with a younger vampire as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder shilohRushYounger() {
        return VampireAbilityFactories.enterCombatAction(
                "201284", "Shiloh Marie, Vengeance: Enter Combat with Younger Vampire", 0, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

    /**
     * Builds the mandatory unlock-phase ability of {@code Shiloh Marie, Vengeance}
     * ({@code 201284}): if ready during your unlock phase, another ready vampire you control takes
     * 1 unpreventable damage.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder shilohUnlockDamage() {
        String actionId = "201284:unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shiloh Marie, Vengeance: Deal 1 Unpreventable Damage to Another Controlled Vampire")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(shiloh -> av.game().views()
                                .filter(v -> isOtherReadyControlledVampire(av.game(), shiloh, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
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
                        && game.views().anyMatch(v -> isOtherReadyControlledVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(shiloh -> {
                    shiloh.markUsedThisTurn(actionId);
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(target -> applyOneDamageToMinion(game, target));
                }));
    }

    private static boolean isOtherReadyControlledVampire(Game game, View self, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(self.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && self.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v);
    }

    /**
     * Applies 1 point of normal/environmental damage to a vampire or ally outside combat.
     *
     * @param game   current game instance
     * @param minion damaged minion view
     */
    static void applyOneDamageToMinion(Game game, View minion) {
        if (minion == null || !minion.isInPlay()) {
            return;
        }
        if (isVampire().test(game, minion)) {
            int blood = minion.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= 1) {
                minion.set(Attributes.BLOOD, blood - 1);
            } else if (minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        } else {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - 1;
            if (life <= 0) {
                minion.burn(Region.ASH_HEAP);
            } else {
                minion.set(Attributes.LIFE, life);
            }
        }
    }

    /**
     * Builds the post-equip unlock ability of {@code Synner-G} ({@code 201332}): during the
     * resolve-action ({@link ActionState#POST_ACTION}) step of a successful action in which
     * Synner-G equipped with an electronic equipment, unlock Synner-G.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder synnerGUnlock() {
        String actionId = "201332:equip_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Synner-G: Unlock After Equipping Electronic Equipment")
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
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    return action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .map(Card::isElectronic)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(synner -> {
                    synner.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the discard-master-to-rush action of {@code Talbot} ({@code 201336}): discard a
     * master card from hand to attempt to enter combat with a ready minion as a +1 stealth Ⓓ
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder talbotDiscardMasterRush() {
        String actionId = "201336:discard_master_rush";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Talbot: Discard Master Card to Enter Combat (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .hand().stream()
                                .filter(VampireWave9DFactories::isMasterCard)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.id().equals(actor.id()))
                                .filter(v -> isVampire().test(av.game(), v) || isAlly().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).hand().stream()
                                        .anyMatch(VampireWave9DFactories::isMasterCard)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.id().equals(actor.id())
                                        && (isVampire().test(game, v) || isAlly().test(game, v)))))
                .evaluate((game, av) -> av.subject().ifPresent(actor -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(id -> game.getView(id, CardView.class))
                        .ifPresent(masterCard -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            ctrl.discardCard(masterCard);
                            if (!ctrl.library().isEmpty()) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                            }
                        })));
    }

    private static boolean isMasterCard(View v) {
        return v.optionalCard()
                .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Builds the special bleed action of {@code The Arcadian} ({@code 200127}): bleed with
     * +1 bleed as a +1 stealth Ⓓ action that costs 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theArcadianBleedAction() {
        String actionId = "200127:special_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Arcadian: Bleed with +1 Bleed and +1 Stealth (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.BLEED)
                        .baseStealth(1)
                        .baseBleed(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && !actor.isUsedThisTurn(actionId)));
    }

    /**
     * Builds the Edge-burn blood-gain ability of {@code The Medic} ({@code 200968}): during your
     * turn, burn The Edge to add 1 blood to an Anarch you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theMedicBurnEdgeForBlood() {
        String actionId = "200968:burn_edge_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Medic: Burn The Edge to Add 1 Blood to an Anarch You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(medic -> av.game().views()
                                .filter(v -> isReadyControlledAnarch(av.game(), medic.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.views().anyMatch(v -> isReadyControlledAnarch(game, subject.id(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(medic -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(anarch -> {
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            StandardGameActions.gainBloodCapped(anarch, 1);
                        })));
    }

    private static boolean isReadyControlledAnarch(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && hasSect(Sect.ANARCH).test(game, v);
    }

    /**
     * Builds the burn-location action of {@code Themistocles} ({@code 201361}): burn a location
     * as a Ⓓ action that costs 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder themistoclesBurnLocationAction() {
        String actionId = "201361:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Themistocles: Burn a Location (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                            action.targetCard().ifPresent(target -> {
                                target.burn(Region.ASH_HEAP);
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && !actor.controllerId()
                                                .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    /**
     * Builds the political action of {@code Undele} ({@code 201409}): call a referendum to move
     * two minion cards from your ash heap to your hand as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder undeleRetrieveTwoMinionCardsPolitical() {
        String actionId = "201409:retrieve_two_minion_cards";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Undele: Call Referendum to Move 2 Minion Cards from Ash Heap to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("201409:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(2, 2)
                                .candidates(av -> {
                                    PlayerView caller = av.game().view().player(av.controllerId());
                                    if (caller == null) {
                                        return List.of();
                                    }
                                    return caller.ashHeap().stream()
                                            .filter(VampireWave9DFactories::isMinionLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .resolvePassed((game, ref) -> ref.callingPlayer().ifPresent(ctrl -> {
                            List<UUID> ids = parseUuidList(ref.optionalString(Attributes.TARGET_CARD).orElse(""));
                            for (UUID cid : ids) {
                                if (game.hasView(cid)) {
                                    CardView cv = game.getView(cid, CardView.class);
                                    if (cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                        cv.set(Attributes.INDEX, ctrl.hand().size());
                                        cv.moveTo(Region.HAND);
                                    }
                                }
                            }
                            ctrl.reconcile();
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).ashHeap().stream()
                                        .filter(VampireWave9DFactories::isMinionLibraryCard)
                                        .count() >= 2));
    }

    private static boolean isMinionLibraryCard(View v) {
        return v.optionalCard()
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null
                            && !"Master".equalsIgnoreCase(type)
                            && !"Event".equalsIgnoreCase(type)
                            && !"Vampire".equalsIgnoreCase(type)
                            && !"Imbued".equalsIgnoreCase(type);
                })
                .orElse(false);
    }

    /**
     * Builds the master-card pool surcharge {@link CostModifier} of {@code Walker Grimes}
     * ({@code 201462}): master cards played by Walker's controller targeting Walker cost +1 pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier walkerGrimesMasterSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.actionType() != GameActionType.MASTER
                    || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            GameActionView ga = ctx.game().view().currentGameAction().orElse(null);
            if (ga == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID targetMinionId = ga.optionalId(Attributes.TARGET_MINION)
                    .or(() -> Optional.ofNullable(ga.parent()).flatMap(p -> p.optionalId(Attributes.TARGET_MINION)))
                    .orElse(null);
            if (targetMinionId == null || !ctx.game().hasView(targetMinionId)) {
                return CostModifier.CostDelta.ZERO;
            }
            View target = ctx.game().getView(targetMinionId);
            boolean isControllersWalker = !target.isContested()
                    && "201462".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                    && ctx.payingPlayer().id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
            return isControllersWalker ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the discard-phase unlock ability of {@code William Thorbecke} ({@code 201470}):
     * during your discard phase, burn 2 blood to unlock a minion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder williamDiscardUnlockMinion() {
        String actionId = "201470:discard_unlock_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("William Thorbecke: Burn 2 Blood to Unlock a Minion You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(william -> av.game().views()
                                .filter(v -> isLockedControlledMinion(av.game(), william.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isLockedControlledMinion(game, subject.id(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(william -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(william, 2);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

    private static boolean isLockedControlledMinion(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && (isVampire().test(game, v) || isAlly().test(game, v));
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
