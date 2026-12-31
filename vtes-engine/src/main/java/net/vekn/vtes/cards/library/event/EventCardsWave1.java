package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Wave 1 Event card implementations (12 passive, cost, vote, sect, and trait Event cards).
 */
final class EventCardsWave1 {

    private EventCardsWave1() {
    }

    /**
     * Builds {@code The Bitter and Sweet Story} ({@code 100163}):
     * {@code Each Methuselah gets +2 hand size for each victory point he or she has.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theBitterAndSweetStory(String id) {
        return CardBuilder.create(id)
                .name("The Bitter and Sweet Story")
                .type(CardTypes.EVENT)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.HAND_SIZE;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        return provider != null && provider.isActiveInPlay()
                                && host instanceof PlayerView p && !p.isOusted() && p.victoryPoints() > 0;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (!(host instanceof PlayerView p) || p.victoryPoints() <= 0) {
                            return current;
                        }
                        int bonus = 2 * p.victoryPoints();
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + bonus),
                                "+" + bonus + " from The Bitter and Sweet Story");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Blood Cult Awareness Network} ({@code 100198}):
     * {@code Inquisition. Requires a ready imbued in play. Whenever there are any ready imbued in play,
     * any action to put a vampire or ghoul in play or to add counters to an uncontrolled vampire gets
     * -1 stealth and costs an additional blood or life.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder bloodCultAwarenessNetwork(String id) {
        return CardBuilder.create(id)
                .name("Blood Cult Awareness Network")
                .type(CardTypes.EVENT)
                .actionModifier(EventCardHelpers.bcanStealthModifier())
                .costModifier(CostModifier.activePermanent((source, ctx) -> {
                    if (ctx == null || ctx.game() == null
                            || ctx.actionType() != GameActionType.ACTION
                            || ctx.payingMinion() == null
                            || !EventCardHelpers.hasReadyImbuedInPlay(ctx.game())) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    GameActionDefinition def = ctx.gameActionDefinition();
                    ActionDefinition actionDef = def != null
                            ? ctx.game().actionDefinitions().findById(def.id()).orElse(null)
                            : null;
                    return EventCardHelpers.isBcanAffectedAction(ctx.game(), actionDef, ctx.card())
                            ? CostModifier.CostDelta.blood(1)
                            : CostModifier.CostDelta.ZERO;
                }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .usable((game, subject) -> EventCardHelpers.hasReadyImbuedInPlay(game)));
    }

    /**
     * Builds {@code Break the Code} ({@code 100248}):
     * {@code Gehenna. Imbued get -1 intercept when attempting to block monsters. A ready monster
     * can enter combat with an imbued as a (D) action.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder breakTheCode(String id) {
        BiPredicate<Game, View> readyOtherImbued = allOf(
                isImbued(), isReady(), (g, v) -> v != null && !v.isAnyContested());
        return CardBuilder.create(id)
                .name("Break the Code")
                .type(CardTypes.EVENT)
                .gehenna()
                .actionModifier(ActionModifier.blockerIntercept((game, action, source, actor, blocker) ->
                        source != null && source.isActiveInPlay()
                                && isImbued().test(game, blocker)
                                && isMonster().test(game, actor)
                                ? -1 : 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Break the Code: Enter Combat with Imbued")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(readyOtherImbued))
                        .assignable(isMonster())
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> actor != null
                                && game.views().anyMatch(v -> readyOtherImbued.test(game, v)
                                && !actor.controllerId().equals(v.optionalControllerId().orElse(null)))))
                        .usable((game, provider, subject) -> provider != null && provider.isActiveInPlay()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Fall of the Camarilla} ({@code 100695}):
     * {@code Gehenna. Requires 3 or more other Gehenna events in play. Do not replace as long as this
     * card is in play. There is no Camarilla. Instead, Camarilla vampires are considered Independent.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder fallOfTheCamarilla(String id) {
        return CardBuilder.create(id)
                .name("Fall of the Camarilla")
                .type(CardTypes.EVENT)
                .gehenna()
                .attributeEffect(sectFallOverride(Sect.CAMARILLA, "Fall of the Camarilla"))
                .attributeEffect(sectTitleSuppression(Sect.CAMARILLA, "Fall of the Camarilla"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(3)));
    }

    /**
     * Builds {@code Fall of the Sabbat} ({@code 100696}):
     * {@code Gehenna. Requires 3 or more other Gehenna events in play. Not usable if a ready vampire
     * is Black Hand. Do not replace as long as this card is in play. There is no Sabbat. Instead,
     * Sabbat vampires are considered Independent.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder fallOfTheSabbat(String id) {
        return CardBuilder.create(id)
                .name("Fall of the Sabbat")
                .type(CardTypes.EVENT)
                .gehenna()
                .attributeEffect(sectFallOverride(Sect.SABBAT, "Fall of the Sabbat"))
                .attributeEffect(sectTitleSuppression(Sect.SABBAT, "Fall of the Sabbat"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer())
                        .usable(allOf(
                                EventCardHelpers.requiresGehennaEventsInPlay(3),
                                (game, subject) -> game != null && game.views().noneMatch(v ->
                                        v.isInReadyRegion()
                                                && !v.isAnyContested()
                                                && isVampire().test(game, v)
                                                && isBlackHand().test(game, v)))));
    }

    /**
     * Builds {@code The Fourth Cycle} ({@code 100781}):
     * {@code Requires 2 or more Gehenna events in play. After this card enters play, burn all
     * Gehenna events and conviction cards, then send all vampires with capacity 3 or less to torpor.
     * Gehenna events cannot be played.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theFourthCycle(String id) {
        return CardBuilder.create(id)
                .name("The Fourth Cycle")
                .type(CardTypes.EVENT)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(2))
                        .evaluate((game, av) -> {
                            int burnedGehenna = 0;
                            int burnedConvictions = 0;
                            List<View> allViews = game.views().toList();
                            for (View v : allViews) {
                                if (!v.isInPlay()) {
                                    continue;
                                }
                                Card c = v.optionalCard().orElse(null);
                                if (c == null) {
                                    continue;
                                }
                                if (c.isGehenna() && CardTypes.EVENT.equalsIgnoreCase(c.get(Card.TYPE))) {
                                    v.burn(Region.ASH_HEAP);
                                    burnedGehenna++;
                                } else if (isConvictionCard(c)) {
                                    v.burn(Region.ASH_HEAP);
                                    burnedConvictions++;
                                }
                            }
                            int torpored = 0;
                            for (View v : game.views().toList()) {
                                if (v.isInReadyRegion()
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value() <= 3) {
                                    v.moveTo(Region.TORPOR);
                                    v.set(Attributes.LOCKED, true);
                                    torpored++;
                                }
                            }
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + burnedGehenna + " Gehenna event(s), "
                                            + burnedConvictions + " conviction card(s); sent "
                                            + torpored + " vampire(s) to torpor");
                        }));
    }

    /**
     * Builds {@code Narrow Minds} ({@code 101265}):
     * {@code Inconnu. Do not replace until your next unlock phase. Minion cards that change the
     * target of a bleed action cost +1 blood or life.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder narrowMinds(String id) {
        return CardBuilder.create(id)
                .name("Narrow Minds")
                .type(CardTypes.EVENT)
                .costModifier(CostModifier.activePermanent((source, ctx) ->
                        EventCardHelpers.isBleedRedirectMinionCard(ctx)
                                ? CostModifier.CostDelta.blood(1)
                                : CostModifier.CostDelta.ZERO))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code The Slow Withering} ({@code 101807}):
     * {@code Gehenna. Requires 1 or more other Gehenna events in play. Do not replace until a
     * vampire commits diablerie. Cards requiring 1 or more Disciplines at the superior level cost
     * +1 blood. Vampires who commit diablerie ignore this effect until a Gehenna event is played.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theSlowWithering(String id) {
        return CardBuilder.create(id)
                .name("The Slow Withering")
                .type(CardTypes.EVENT)
                .gehenna()
                .costModifier(CostModifier.activePermanent((source, ctx) -> {
                    if (ctx == null || !EventCardHelpers.requiresSuperiorDiscipline(ctx)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View actor = ctx.payingMinion();
                    if (actor != null && actor.optionalBoolean(Attributes.DIABLERIE_GEHENNA_IMMUNE, false)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return CostModifier.CostDelta.blood(1);
                }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_DIABLERIE)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1)));
    }

    /**
     * Builds {@code Torpid Blood} ({@code 101994}):
     * {@code Gehenna. Do not replace until a vampire moves from torpor to the ready region.
     * Actions performed by vampires in torpor cost +1 blood. Rescuing an older vampire from torpor
     * costs +1 blood.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder torpidBlood(String id) {
        return CardBuilder.create(id)
                .name("Torpid Blood")
                .type(CardTypes.EVENT)
                .gehenna()
                .costModifier(CostModifier.activePermanent((source, ctx) -> {
                    if (ctx == null || ctx.actionType() != GameActionType.ACTION
                            || ctx.payingMinion() == null
                            || !ctx.payingMinion().isInTorpor()
                            || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    // Self-rescue cost is handled by rescueCostModifier below so it is not double-counted
                    GameActionDefinition def = ctx.gameActionDefinition();
                    if (def != null && (StandardGameActions.RESCUE_SELF.equals(def.id())
                            || StandardGameActions.RESCUE.equals(def.id()))) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return CostModifier.CostDelta.blood(1);
                }))
                .rescueCostModifier((game, source, actor, target) -> {
                    if (source == null || !source.isActiveInPlay() || actor == null || target == null) {
                        return 0;
                    }
                    if (actor.isInTorpor() && isVampire().test(game, actor)) {
                        return 1;
                    }
                    if (!actor.id().equals(target.id())
                            && isVampire().test(game, target)
                            && target.integerValue(Attributes.CAPACITY, 0).value()
                            > actor.integerValue(Attributes.CAPACITY, 0).value()) {
                        return 1;
                    }
                    return 0;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_TORPOR_TO_READY)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code The Unmasking} ({@code 102079}):
     * {@code Gehenna. Do not replace until your next discard phase. Allies get +1 intercept against
     * vampires.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theUnmasking(String id) {
        return CardBuilder.create(id)
                .name("The Unmasking")
                .type(CardTypes.EVENT)
                .gehenna()
                .actionModifier(ActionModifier.blockerIntercept((game, action, source, actor, blocker) ->
                        source != null && source.isActiveInPlay()
                                && isAlly().test(game, blocker)
                                && isVampire().test(game, actor)
                                ? 1 : 0))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Urban Jungle} ({@code 102085}):
     * {@code Inconnu. Blood hunt referendums get an additional 2 votes against the referendum.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder urbanJungle(String id) {
        return CardBuilder.create(id)
                .name("Urban Jungle")
                .type(CardTypes.EVENT)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int referendumVoteDelta(
                            Game game, ReferendumView referendum, View source, VoteSide side) {
                        return source != null && source.isActiveInPlay()
                                && referendum != null && referendum.isBloodHunt()
                                && side == VoteSide.AGAINST
                                ? 2 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Wormwood} ({@code 102194}):
     * {@code Gehenna. Requires 1 or more other Gehenna events in play. Do not replace until your next
     * discard phase. This card comes into play with 10 counters. After another Gehenna event is
     * played, burn 1 counter from this card. Vampires with capacity greater than X are considered
     * vampires with capacity X (minimum of 1), where X is the number of counters on this card.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder wormwood(String id) {
        return CardBuilder.create(id)
                .name("Wormwood")
                .type(CardTypes.EVENT)
                .gehenna()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.CAPACITY;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        return provider != null && provider.isActiveInPlay()
                                && host != null
                                && host.optionalCard().map(Card::isVampire).orElse(false);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || current == null || current.value() == null) {
                            return current;
                        }
                        int capLimit = Math.max(1, provider.optionalInteger(Attributes.COUNTERS, 0));
                        int curCap;
                        try {
                            curCap = Integer.parseInt(current.value().trim());
                        } catch (NumberFormatException ignored) {
                            return current;
                        }
                        if (curCap <= capLimit) {
                            return current;
                        }
                        return current.alter(String.valueOf(capLimit),
                                "capped to " + capLimit + " by Wormwood");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.COUNTERS, 10));
                            EventCardHelpers.drainExcessBloodForCapacityCeiling(game);
                        }));
    }

    private static AttributeEffect sectFallOverride(Sect fallenSect, String cardName) {
        Objects.requireNonNull(fallenSect, "fallenSect is null");
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.SECT;
            }

            @Override
            public boolean test(View provider, View host) {
                return provider != null && provider.isActiveInPlay()
                        && host != null
                        && host.optionalCard().map(Card::isVampire).orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (current != null && fallenSect.name().equalsIgnoreCase(current.value())) {
                    return current.alter(Sect.INDEPENDENT.name(), "Independent (" + cardName + ")");
                }
                return current;
            }
        };
    }

    private static AttributeEffect sectTitleSuppression(Sect fallenSect, String cardName) {
        Objects.requireNonNull(fallenSect, "fallenSect is null");
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.TITLE;
            }

            @Override
            public boolean test(View provider, View host) {
                return provider != null && provider.isActiveInPlay()
                        && host != null
                        && host.optionalCard().map(Card::isVampire).orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (current == null || current.value() == null || current.value().isBlank()) {
                    return current;
                }
                try {
                    Title title = Title.valueOf(current.value().trim().toUpperCase());
                    if (title.sect() == fallenSect) {
                        return current.alter("", "title suppressed (" + cardName + ")");
                    }
                } catch (IllegalArgumentException ignored) {
                    // non-standard title string
                }
                return current;
            }
        };
    }

    private static boolean isConvictionCard(Card card) {
        String type = card.get(Card.TYPE);
        return type != null && (CardTypes.CONVICTION.equalsIgnoreCase(type)
                || type.toLowerCase().contains("conviction"));
    }
}
