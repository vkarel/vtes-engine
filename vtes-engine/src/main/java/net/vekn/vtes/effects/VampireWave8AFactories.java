package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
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

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 8A crypt vampires — completing the final 3 remaining
 * Group 7 vampires (bringing Group 7 to 100%) and the first 19 Group 1 vampires.
 */
public final class VampireWave8AFactories {

    private static final Set<CombatRange> BOTH_RANGES = EnumSet.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final String GIANTS_BLOOD_ID = "100824";

    private VampireWave8AFactories() {
    }

    // =========================================================================
    // Group 7 Final 3 Vampires (Completes Group 7 to 100%)
    // =========================================================================

    /**
     * Builds the ability of {@code Anarch Convert} ({@code 200076}): remove Anarch Convert from
     * the game to make a non-titled vampire you control Anarch and either gain 1 pool or draw 1
     * card from your crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder anarchConvertAbility() {
        return GameActionDefinitionBuilder.create("200076:convert")
                .name("Anarch Convert: Remove to Make Non-Titled Vampire Anarch")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(conv -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(conv.id()))
                                .filter(v -> conv.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !isTitled().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("POOL", "Gain 1 pool"),
                                new ArgumentPromptSpec.OptionItem("CRYPT", "Draw 1 crypt card")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && !isTitled().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(convert -> {
                    PlayerView ctrl = game.view().player(convert.controllerId());
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(target -> target.set(Attributes.SECT, Sect.ANARCH));
                    String opt = av.optionalString(Attributes.OPTION).orElse("POOL");
                    if ("CRYPT".equalsIgnoreCase(opt)) {
                        List<CardView> crypt = ctrl.crypt();
                        if (!crypt.isEmpty()) {
                            CardView top = crypt.getFirst();
                            top.set(Attributes.CONTROLLER, ctrl.id());
                            top.set(Attributes.BLOOD, 0);
                            top.moveTo(Region.UNCONTROLLED);
                        }
                    } else {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                    convert.burn(Region.REMOVED);
                    game.reconcile();
                }));
    }

    /**
     * Builds the ability of {@code Okulos} ({@code 201618}): once each turn, burn 1 blood to
     * draw 1 card (discarding down afterward if over maximum hand size).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder okulosDrawAbility() {
        String actionId = "201618:draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Okulos: Burn 1 Blood to Draw 1 Card")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && !game.view().player(subject.controllerId()).library().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, 1);
                    vamp.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(vamp.controllerId());
                    List<CardView> lib = ctrl.library();
                    if (!lib.isEmpty()) {
                        CardView top = lib.getFirst();
                        top.set(Attributes.INDEX, ctrl.hand().size());
                        top.moveTo(Region.HAND);
                        ctrl.reconcile();
                    }
                }));
    }

    /**
     * Builds the ability of {@code Silvian Popescu} ({@code 201706}): during your unlock phase
     * (even if Silvian is in torpor), move 1 blood from a Prince you control to Silvian.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder silvianUnlockBloodAbility() {
        String actionId = "201706:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silvian Popescu: Move 1 Blood from Controlled Prince")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(silvian -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(silvian.id()))
                                .filter(v -> silvian.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .evaluate((game, av) -> av.provider().ifPresent(silvian -> {
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(prince -> prince.optionalInteger(Attributes.BLOOD, 0) >= 1)
                            .ifPresent(prince -> {
                                StandardGameActions.payBlood(prince, 1);
                                StandardGameActions.gainBloodCapped(silvian, 1);
                                silvian.markUsedThisTurn(actionId);
                            });
                }));
    }

    // =========================================================================
    // Group 1 Part 1 (19 Iconic Group 1 Vampires)
    // =========================================================================

    /**
     * Builds the master-phase trigger of {@code Anson} ({@code 200107}): if Anson is ready during
     * controller's master phase, controller gets +1 master phase action (2 instead of 1).
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition ansonExtraMasterActionTrigger() {
        return TriggerDefinitionBuilder.create("200107:master_action")
                .onPhaseBegin(Phase.MASTER)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(anson -> {
                    if (anson.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || anson.isContested()
                            || !anson.controllerId().equals(
                                    game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(anson.controllerId());
                    if (ctrl != null) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 1) + 1);
                    }
                }))
                .build();
    }

    /**
     * Builds the dynamic bleed effect of {@code Appolonius} ({@code 200126}): +1 bleed for each
     * titled vampire controlled by the target Methuselah.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect appoloniusBleedEffect() {
        return new AttributeEffect() {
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
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null
                        || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID targetPlayerId = action.targetPlayerId().orElse(null);
                if (targetPlayerId == null) {
                    return value;
                }
                int titledCount = (int) host.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> isVampire().test(host.game(), v))
                        .filter(v -> isTitled().test(host.game(), v))
                        .count();
                if (titledCount <= 0) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + titledCount),
                        "+" + titledCount + " bleed from Appolonius");
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} Baron of London title effect for {@code Appolonius} ({@code 200126})
     * or Prince of Lisbon for {@code Masika} ({@code 200951}).
     *
     * @param title merged title granted when {@link Attributes#MERGED} is true
     * @param desc  description label
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mergedTitleEffect(Title title, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.TITLE;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return value.alter(title.name(), desc);
            }
        };
    }

    /**
     * Builds a {@code [MERGED]} city {@link AttributeEffect} granting {@code city} on
     * {@link Attributes#CITY} while the advanced vampire is merged and uncontested.
     *
     * @param city the city name associated with the merged Baron, Prince, or Archbishop title
     * @param desc human-readable explanation for the evaluated attribute
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mergedCityEffect(String city, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of("")).alter(city, desc);
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} enter-combat action for {@code Appolonius} ({@code 200126}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder appoloniusMergedRush() {
        return VampireAbilityFactories.enterCombatAction(
                "200126", "Appolonius (Merged): Enter Combat with a Minion", 0, 0,
                (actor, cand) -> actor.optionalBoolean(Attributes.MERGED, false));
    }

    /**
     * Builds the equipment pool-cost reduction of {@code Black Cat} ({@code 200201}): equipment
     * costs Black Cat 1 less pool (min 0).
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier blackCatEquipmentDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200201".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return "Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                    ? CostModifier.CostDelta.pool(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the action of {@code Dan Murdock} ({@code 200312}): search library for
     * {@code Giant's Blood} ({@code 100824}) and take it into hand, then shuffle library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder danMurdockSearchGiantsBlood() {
        return GameActionDefinitionBuilder.create("200312:search_giants_blood")
                .name("Dan Murdock: Search Library for Giant's Blood")
                .action(ActionDefinition.builder("200312:search_giants_blood")
                        .directed(false)
                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(player -> {
                            Optional<CardView> gb = player.library().stream()
                                    .filter(c -> GIANTS_BLOOD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .findFirst();
                            gb.ifPresent(card -> {
                                card.set(Attributes.INDEX, player.hand().size());
                                card.moveTo(Region.HAND);
                            });
                            List<CardView> remaining = new java.util.ArrayList<>(player.library());
                            Collections.shuffle(remaining);
                            for (int i = 0; i < remaining.size(); i++) {
                                remaining.get(i).set(Attributes.INDEX, i);
                            }
                            player.reconcile();
                        })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
    }

    /**
     * Builds the unlock-phase ability of {@code Dr. Jest} ({@code 200375}): if Dr. Jest was
     * unlocked at the start of your turn, make your prey discard 1 random card and redraw to hand
     * size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder drJestUnlockDiscard() {
        String actionId = "200375:unlock_discard";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dr. Jest: Prey Discards 1 Random Card and Redraws")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.DR_JEST_ELIGIBLE, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !game.view().player(subject.id()).prey().hand().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jest -> {
                    jest.set(Attributes.DR_JEST_ELIGIBLE, (String) null);
                    PlayerView prey = game.view().player(jest.controllerId()).prey();
                    List<CardView> hand = prey.hand();
                    if (!hand.isEmpty()) {
                        CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                        victim.moveTo(Region.ASH_HEAP);
                        prey.reconcile();
                        int targetSize = prey.effectiveHandSize();
                        while (prey.hand().size() < targetSize && !prey.library().isEmpty()) {
                            CardView draw = prey.library().getFirst();
                            draw.set(Attributes.INDEX, prey.hand().size());
                            draw.moveTo(Region.HAND);
                            prey.reconcile();
                        }
                    }
                }));
    }

    /**
     * Builds the enter-combat action of {@code Ebanezer Roush} ({@code 200398}): +2 stealth Ⓓ
     * enter combat with a vampire of capacity below 4 controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ebanezerRush() {
        return VampireAbilityFactories.enterCombatAction(
                "200398", "Ebanezer Roush: Enter Combat with Young Vampire (+2 Stealth)", 2, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value() < 4
                        && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, cand));
    }

    /**
     * Builds the crypt-peek ability of {@code Grendel the Worm-Eaten} ({@code 200539}): while
     * ready, look at the top card of controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder grendelPeekCrypt() {
        return GameActionDefinitionBuilder.create("200539:peek_crypt")
                .name("Grendel: Look at Top Card of Your Crypt")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(grendel -> {
                    List<CardView> crypt = game.view().player(grendel.controllerId()).crypt();
                    if (!crypt.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, crypt.getFirst().id());
                    }
                }));
    }

    /**
     * Builds the torpor trigger of {@code Hasina Kesi} ({@code 200577}): burn 1 pool each time
     * Hasina enters torpor.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition hasinaEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("200577:torpor_burn")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(hasina -> {
                    PlayerView ctrl = game.view().player(hasina.controllerId());
                    if (ctrl != null) {
                        StandardGameActions.payPool(game, ctrl, 1);
                    }
                }))
                .build();
    }

    /**
     * Builds the unlock-phase ability of {@code Heather Florent} ({@code 200579}): instead of
     * gaining 1 pool from The Edge during unlock phase, put 1 blood on Heather (usable in torpor).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder heatherEdgeBloodAbility() {
        return GameActionDefinitionBuilder.create("200579:edge_blood")
                .name("Heather Florent: Move Edge Pool to Heather as Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && controlsEdge().test(game, subject)
                        && !game.view().isEdgeUnlockUsed())
                .evaluate((game, av) -> av.provider().ifPresent(heather -> {
                    game.view().set(Attributes.EDGE_UNLOCK_USED, true);
                    StandardGameActions.gainBloodCapped(heather, 1);
                }));
    }

    /**
     * Builds the hunt stealth penalty of {@code Igo the Hungry} ({@code 200625}): does not get
     * the usual +1 stealth on the standard hunt action.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect igoNoHuntStealthEffect() {
        return new AttributeEffect() {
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
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null
                        || !StandardGameActions.HUNT.equals(action.actionDefinitionId())
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur - 1), "-1 hunt stealth (Igo the Hungry)");
            }
        };
    }

    /**
     * Builds the action of {@code Jazz Wentworth} ({@code 200684}): if The Edge is not controlled,
     * take a +1 stealth action to gain control of The Edge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jazzTakeEdgeAction() {
        return GameActionDefinitionBuilder.create("200684:take_edge")
                .name("Jazz Wentworth: Gain Control of The Edge (+1 Stealth)")
                .action(ActionDefinition.builder("200684:take_edge")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (game.view().optionalId(Attributes.EDGE_HOLDER).isEmpty()) {
                                game.view().set(Attributes.EDGE_HOLDER, action.actingPlayerId());
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, s) -> game != null && game.view().optionalId(Attributes.EDGE_HOLDER).isEmpty()));
    }

    /**
     * Builds the innate 1R strike of {@code Lazarus} ({@code 200820}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder lazarusRangedStrike() {
        return CombatEffectDefinition.builder("200820:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        "200820:strike", StrikeKind.SPECIAL, 1, DamageType.NORMAL, BOTH_RANGES, false, false));
    }

    /**
     * Builds the innate maneuver of {@code Lazarus (ADV)} ({@code 200821}): 1 optional maneuver
     * each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder lazarusAdvManeuver() {
        return CombatEffectDefinition.builder("200821:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200821:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the {@code [MERGED]} press ability of {@code Lazarus (ADV)} ({@code 200821}): once
     * each combat during press step, burn 1 blood for a press to continue combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lazarusAdvMergedPress() {
        String actionId = "200821:merged_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lazarus (Merged): Burn 1 Blood for Press to Continue")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200821:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .variableBloodCost((game, av) -> 1)
                .assignable(allOf(isVampire(), isMerged()))
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.PRESS)
                                        .filter(c -> !c.id().toString().equals(
                                                subject.optionalString("usedCombat:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedCombat:" + actionId, c.id().toString()))));
    }

    /**
     * Builds the innate steal-equipment strike of {@code Lucian} ({@code 200870}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder lucianStealEquipmentStrike() {
        return CombatEffectDefinition.builder("200870:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200870:steal_equipment", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            Optional<View> equip = opp.attachedViews().stream()
                                    .filter(att -> att.isInPlay() && !att.isContested())
                                    .filter(att -> att.optionalCard()
                                            .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false))
                                    .findFirst();
                            equip.ifPresent(item -> {
                                opp.detachView(item);
                                item.set(Attributes.CONTROLLER, striker.controllerId());
                                striker.attachView(item);
                                game.reconcile();
                            });
                        })
                        .build());
    }

    /**
     * Builds the combat-ending ability of {@code Mariel, Lady Thunder} ({@code 200929}): before
     * range in a combat not involving Mariel, lock Mariel (even in torpor) to end that combat and
     * inflict 1 unpreventable damage on each combatant and their retainers after combat ends.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marielEndCombatAbility() {
        return GameActionDefinitionBuilder.create("200929:end_combat")
                .name("Mariel, Lady Thunder: Lock to End Combat and Inflict 1 Post-Combat Damage")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> !c.isCombatant(provider.id()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mariel -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            mariel.set(Attributes.LOCKED, true);
                            combat.set(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, true);
                            combat.enterEndOfCombat();
                        })));
    }

    /**
     * Builds the intercept ability of {@code Masika} ({@code 200951}): once each action, discard
     * a political action card from hand to give a controlled minion +1 intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder masikaDiscardForIntercept() {
        String actionId = "200951:discard_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Masika: Discard Political Action Card for +1 Intercept")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(masika -> av.game().view()
                                .player(masika.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Political Action"))
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.stealth() > a.intercept())
                                .filter(a -> a.blockingMinion()
                                        .map(b -> subject.id().equals(b.controllerId()))
                                        .orElse(false))
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Political Action"))
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                game.view().player(masika.controllerId()).reconcile();
                            });
                    game.view().currentAction().ifPresent(action -> {
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                        masika.set("usedAction:" + actionId, action.id().toString());
                    });
                }));
    }

    /**
     * Returns a lightweight marker {@link AttributeEffect} for passive engine-hooked vampires
     * ({@code Dancin' Dana (ADV)}, {@code Justine}, {@code Melissa Barton}) so their special-text
     * implementation is explicitly declared on the {@link Card}.
     *
     * @param attribute marker attribute key (non-colliding informational tag)
     * @param note      human-readable summary
     * @return no-op passive {@link AttributeEffect}
     */
    public static AttributeEffect passiveAbilityMarker(String attribute, String note) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }
        };
    }
}
