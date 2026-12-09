package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Factory methods for Wave 25 — the final 15 remaining {@code Action Modifier / Reaction}
 * cards in the VTES card pool (bringing the {@code Action Modifier / Reaction} category to 100%).
 *
 * <ul>
 *   <li>{@code 100034} — Akunanse Kholo</li>
 *   <li>{@code 100828} — Gift of Sleep</li>
 *   <li>{@code 100874} — Guruhi Kholo</li>
 *   <li>{@code 100878} — Hall of Hades' Court</li>
 *   <li>{@code 100927} — High Orun</li>
 *   <li>{@code 101011} — Ishtarri Kholo</li>
 *   <li>{@code 101141} — Madrigal</li>
 *   <li>{@code 101230} — Mob Rule</li>
 *   <li>{@code 101332} — Osebo Kholo</li>
 *   <li>{@code 101494} — Promise of 1528</li>
 *   <li>{@code 101503} — Provision of the Silsila</li>
 *   <li>{@code 101998} — Touch of Clarity</li>
 *   <li>{@code 102070} — Unexpected Coalition</li>
 *   <li>{@code 102073} — Unholy Radiance</li>
 *   <li>{@code 102100} — Velvet Tongue</li>
 * </ul>
 */
public final class ModifierReactionWave25Factories {

    private static final String ORUN_CARD_ID = "101331";
    private static final String BRUJAH_ANTITRIBU = "Brujah antitribu";

    private ModifierReactionWave25Factories() {
    }

    /**
     * Builds a Laibon Kholo title card ({@code Akunanse Kholo 100034}, {@code Guruhi Kholo 100874},
     * {@code Ishtarri Kholo 101011}, {@code Osebo Kholo 101332}): only usable during a referendum,
     * usable by a locked vampire. Attaches to this ready untitled Laibon of {@code clan} (when no
     * older ready untitled Laibon of {@code clan} exists) to grant the unique Laibon title of Kholo
     * (2 votes). Relocates automatically to the oldest ready untitled Laibon of {@code clan} when
     * its host leaves play or an older eligible candidate enters play.
     *
     * @param id   KRCG card identifier
     * @param name card display name
     * @param clan required Laibon clan name
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kholo(String id, String name, String clan) {
        BiPredicate<Game, View> eligibleKholo = (game, subject) -> game != null
                && subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && hasSect(Sect.LAIBON).test(game, subject)
                && hasClan(clan).test(game, subject)
                && !isTitled().test(game, subject)
                && isOldestReadyUntitledLaibonOfClan(game, subject, clan)
                && inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name(name)
                .type("Action Modifier / Reaction")
                .clan(clan)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.TITLE;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value.alter(Title.KHOLO.name(), name + " (Kholo, 2 votes)");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":relocate_leave")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .ifPresent(card -> relocateKholoIfNeeded(
                                        game, card, clan, ctx.subjectId())))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":relocate_enter")
                        .type(TriggerType.CARD_ENTER_PLAY)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .ifPresent(card -> relocateKholoIfNeeded(game, card, clan, null)))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name(name + " (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null))))
                        .assignable(allOf(vampireOfClan(clan), vampireOfSect(Sect.LAIBON)))
                        .usable(eligibleKholo))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name(name + " (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null))))
                        .assignable(allOf(vampireOfClan(clan), vampireOfSect(Sect.LAIBON)))
                        .usable(eligibleKholo));
    }

    /**
     * Builds {@code Gift of Sleep} ({@code 100828}): {@code [obe]/[obf]} Action Modifier /
     * Reaction — {@code [obf]} or {@code [OBE]} modifier: +1 stealth; {@code [obe]} modifier or
     * reaction when about to enter combat with an ally: lock that ally and end the action
     * immediately (do not lock this vampire if blocking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giftOfSleep(String id) {
        BiPredicate<Game, View> aboutToEnterCombatWithAlly = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                        .map(a -> {
                            View opp = opposingCombatCandidate(a, subject);
                            return opp != null && isAlly().test(game, opp);
                        })
                        .orElse(false);

        return CardBuilder.create(id)
                .name("Gift of Sleep")
                .type("Action Modifier / Reaction")
                .disciplines("obe obf")
                .gameAction(GameActionDefinitionBuilder.create(id + ":obf")
                        .name("Gift of Sleep [obf] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Gift of Sleep"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_mod")
                        .name("Gift of Sleep [obe] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> resolveGiftOfSleep(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), aboutToEnterCombatWithAlly)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_react")
                        .name("Gift of Sleep [obe] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> resolveGiftOfSleep(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyToReact(), aboutToEnterCombatWithAlly)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_sup")
                        .name("Gift of Sleep [OBE] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Gift of Sleep"))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), canGainStealth())));
    }

    /**
     * Builds {@code Hall of Hades' Court} ({@code 100878}): {@code [tem]/[dom]} Action Modifier /
     * Reaction, cost 1 blood — polling step of a political action.
     * {@code [dom]} (ID {@code "100878"}): cap 5+, +2 votes; {@code [tem]}: cancel reaction played
     * by a younger vampire without {@code [tem]}; {@code [TEM]}: Multiplier (ready unlocked vampire
     * other than acting vampire) doubling acting vampire's votes when tallying results.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hallOfHadesCourt(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && subject != null
                && inPoliticalPollingReferendum(game);
        BiPredicate<Game, View> multiplierUsable = (game, subject) -> pollingPolitical.test(game, subject)
                && isReadyAndUnlocked().test(game, subject)
                && canPayBlood(1).test(game, subject)
                && game.view().currentAction()
                        .filter(a -> !subject.id().equals(a.actingMinionId()))
                        .filter(a -> !a.optionalBoolean(Attributes.MULTIPLIER_PLAYED, false))
                        .isPresent();

        return CardBuilder.create(id)
                .name("Hall of Hades' Court")
                .type("Action Modifier / Reaction")
                .disciplines("tem dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Hall of Hades' Court [dom] (+2 Votes)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Hall of Hades' Court"))
                        .assignable(allOf(vampireWith("dom"), hasMinCapacity(5)))
                        .usable(allOf(isReady(), canPayBlood(1), pollingPolitical)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Hall of Hades' Court [tem] (Cancel Reaction)")
                        .use()
                        .assignable(vampireWith("tem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                (game, subject) -> {
                                    if (!inPoliticalPollingReferendum(game)) {
                                        return false;
                                    }
                                    GameActionView ga = game.view().currentGameAction().orElse(null);
                                    if (ga == null || ga.definition().type() != GameActionType.REACTION) {
                                        return false;
                                    }
                                    View reacting = ga.subject().orElse(null);
                                    if (reacting == null || !isVampire().test(game, reacting)) {
                                        return false;
                                    }
                                    int myCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                                    int theirCap = reacting.integerValue(Attributes.CAPACITY, 0).value();
                                    return theirCap < myCap && !vampireWith("tem").test(game, reacting);
                                }))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            av.cancelParent();
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(game.view()::player)
                                        .ifPresent(PlayerView::reconcile);
                            });
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":multiplier_mod")
                        .name("Hall of Hades' Court [TEM] (Multiplier — Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> applyHallMultiplier(game, action)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(multiplierUsable))
                .gameAction(GameActionDefinitionBuilder.create(id + ":multiplier_react")
                        .name("Hall of Hades' Court [TEM] (Multiplier — Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> applyHallMultiplier(game, action)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(multiplierUsable));
    }

    /**
     * Builds {@code High Orun} ({@code 100927}): Burn Option, requires a Laibon with 3+ Orun.
     * For the remainder of this action, cards requiring any Disciplines cost this Laibon 1 less
     * blood, and controller's hand size is +1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highOrun(String id) {
        BiPredicate<Game, View> hasThreeOrun = (game, subject) -> countOrunOn(subject) >= 3;
        CostModifier disciplineDiscount = ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean requiresDisc = Disciplines.ALL.stream().anyMatch(d -> ctx.card().get(d) != null);
            if (!requiresDisc) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID minionId = ctx.payingMinion().id();
            boolean activeOnMinion = ctx.game().view().currentAction()
                    .map(a -> a.attachedEffects().stream().anyMatch(e -> id.equals(e.optionalCardId().orElse(null))
                            && Optional.of(minionId).equals(e.subjectId())))
                    .orElse(false);
            return activeOnMinion ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
        };

        return CardBuilder.create(id)
                .name("High Orun")
                .type("Action Modifier / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("High Orun (Action Modifier)")
                        .modifier(highOrunEffect(ActionEffectDefinition.modifier(), disciplineDiscount))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), hasThreeOrun)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("High Orun (Reaction)")
                        .reaction(highOrunEffect(ActionEffectDefinition.reaction(), disciplineDiscount))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyToReact(), hasThreeOrun)));
    }

    /**
     * Builds {@code Madrigal} ({@code 101141}): {@code [mel]/[pre]} Action Modifier / Reaction —
     * polling step of a political action before votes and ballots are cast. {@code [pre]} reaction
     * or {@code [mel]} modifier/reaction: +2 votes; {@code [MEL]} modifier/reaction: +2 votes and
     * once results are tallied, vampires casting votes/ballots in agreement with this vampire gain
     * 1 blood while vampires casting votes/ballots in opposition burn 1 blood (no effect if this
     * vampire abstains).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder madrigal(String id) {
        BiPredicate<Game, View> pollingBeforeVotes = (game, subject) -> game != null
                && inPoliticalPollingBeforeVotes(game);

        return CardBuilder.create(id)
                .name("Madrigal")
                .type("Action Modifier / Reaction")
                .disciplines("mel pre")
                .gameAction(GameActionDefinitionBuilder.create(id + ":pre")
                        .name("Madrigal [pre] (+2 Votes)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mel_mod")
                        .name("Madrigal [mel] (+2 Votes — Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mel_react")
                        .name("Madrigal [mel] (+2 Votes — Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Madrigal [MEL] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal")
                                .onReferendumResolved(ModifierReactionWave25Factories::resolveMadrigalSuperior))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_react")
                        .name("Madrigal [MEL] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal")
                                .onReferendumResolved(ModifierReactionWave25Factories::resolveMadrigalSuperior))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)));
    }

    /**
     * Builds {@code Mob Rule} ({@code 101230}): Action Modifier / Reaction — only usable during a
     * referendum. Enables {@link StandardGameActions#MOB_RULE_BURN_BLOOD} for the referendum so
     * each vampire with capacity above 4 can burn blood to gain +1 vote per blood (+2 per blood if
     * capacity above 7).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mobRule(String id) {
        BiPredicate<Game, View> duringReferendum = (game, subject) -> game != null
                && inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name("Mob Rule")
                .type("Action Modifier / Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Mob Rule (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.MOB_RULE_ACTIVE, true))))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), duringReferendum)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Mob Rule (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.MOB_RULE_ACTIVE, true))))
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), duringReferendum)));
    }

    /**
     * Builds {@code Promise of 1528} ({@code 101494}): Giovanni Action Modifier / Reaction —
     * usable by a locked Giovanni when about to enter combat with a Camarilla vampire, when the
     * target of a Camarilla vampire's directed action, or during polling of a political action
     * called by a Camarilla vampire choosing this Giovanni in its terms. Immediately ends the
     * action (do not lock this Giovanni if blocking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder promiseOf1528(String id) {
        BiPredicate<Game, View> combatWithCamarilla = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                        .map(a -> {
                            View opp = opposingCombatCandidate(a, subject);
                            return opp != null && vampireOfSect(Sect.CAMARILLA).test(game, opp);
                        })
                        .orElse(false);
        BiPredicate<Game, View> targetedOrPolledByCamarilla = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            View actor = action.actingMinion().orElse(null);
            if (actor == null || !vampireOfSect(Sect.CAMARILLA).test(game, actor)) {
                return false;
            }
            if (action.isDirected() && Optional.of(subject.id()).equals(action.targetMinionId())) {
                return true;
            }
            return game.view().currentReferendum()
                    .filter(ref -> ref.state() == ReferendumState.POLLING)
                    .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                    .filter(ref -> Optional.of(subject.id()).equals(ref.targetMinionId())
                            || subject.id().toString().equals(ref.optionalString(Attributes.TARGET).orElse("")))
                    .isPresent();
        };

        return CardBuilder.create(id)
                .name("Promise of 1528")
                .type("Action Modifier / Reaction")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Promise of 1528 (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(allOf(isReady(), combatWithCamarilla)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react_blocked")
                        .name("Promise of 1528 (Reaction — Combat)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(allOf(isReady(), combatWithCamarilla)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Promise of 1528 (Reaction — Directed / Referendum)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(allOf(isReady(), targetedOrPolledByCamarilla)));
    }

    /**
     * Builds {@code Provision of the Silsila} ({@code 101503}): Banu Haqim Action Modifier /
     * Reaction — only usable after a combat involving this ready Banu Haqim (even locked) and a
     * non-ready minion with a Contract choosing this Banu Haqim. Gains enough blood to reach full
     * capacity and burns the contract if still in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder provisionOfTheSilsila(String id) {
        return CardBuilder.create(id)
                .name("Provision of the Silsila")
                .type("Action Modifier / Reaction")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Provision of the Silsila")
                        .use()
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null
                                        && subject.optionalId(Attributes.PROVISION_SILSILA_CONTRACT_CARD).isPresent()))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            if (subject == null) {
                                return;
                            }
                            UUID contractId = subject.optionalId(Attributes.PROVISION_SILSILA_CONTRACT_CARD)
                                    .orElse(null);
                            subject.set(Attributes.PROVISION_SILSILA_CONTRACT_CARD, (String) null);
                            int capacity = subject.integerValue(Attributes.CAPACITY, 0).value();
                            int current = subject.optionalInteger(Attributes.BLOOD, 0);
                            if (capacity > current) {
                                StandardGameActions.gainBloodCapped(subject, capacity - current);
                            }
                            if (contractId != null && game.hasView(contractId)) {
                                View contract = game.getView(contractId);
                                if (contract.isInPlay()) {
                                    StandardGameActions.burnPermanentToAshHeap(game, contract);
                                }
                            }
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
     * Builds {@code Touch of Clarity} ({@code 101998}): {@code [dem]} Action Modifier / Reaction,
     * cost 1 blood — usable by a ready unlocked vampire other than the acting minion in
     * {@link GameWindow#CANCEL_WINDOW} to cancel a non-combat card requiring {@code dem},
     * {@code dom}, or {@code pre} as it is played (cost not paid). {@code [dem]} locks this
     * vampire; {@code [DEM]} does not lock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder touchOfClarity(String id) {
        BiPredicate<Game, View> canCancelDemDomPre = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            if (game.view().currentAction()
                    .map(a -> subject.id().equals(a.actingMinionId()))
                    .orElse(false)) {
                return false;
            }
            GameActionView ga = game.view().currentGameAction().orElse(null);
            if (ga == null || ga.definition().type() == GameActionType.COMBAT) {
                return false;
            }
            Card playedCard = ga.provider().flatMap(View::optionalCard).orElse(null);
            if (playedCard == null) {
                return false;
            }
            String type = playedCard.get(Card.TYPE);
            if (type != null && "Combat".equalsIgnoreCase(type.trim())) {
                return false;
            }
            return CardRequirements.gameActionUsesAnyDiscipline(
                    ga, java.util.Set.of(Disciplines.DEMENTATION, Disciplines.DOMINATE, Disciplines.PRESENCE));
        };

        return CardBuilder.create(id)
                .name("Touch of Clarity")
                .type("Action Modifier / Reaction")
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Touch of Clarity [dem]")
                        .use()
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, true)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Touch of Clarity [DEM]")
                        .use()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, false)));
    }

    /**
     * Builds {@code Unexpected Coalition} ({@code 102070}): Brujah antitribu Action Modifier /
     * Reaction — polling step of a political action. Each Brujah antitribu gets +1 vote; when
     * tallying results, if this Brujah antitribu abstains or any Brujah antitribu casts votes or
     * ballots in opposition to it, none of the additional votes from this card are counted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unexpectedCoalition(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && inPoliticalPollingReferendum(game);

        return CardBuilder.create(id)
                .name("Unexpected Coalition")
                .type("Action Modifier / Reaction")
                .clan(BRUJAH_ANTITRIBU)
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Unexpected Coalition (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.set(
                                                        Attributes.UNEXPECTED_COALITION_SUBJECT, s.id())))))
                        .assignable(vampireOfClan(BRUJAH_ANTITRIBU))
                        .usable(allOf(isReady(), pollingPolitical)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Unexpected Coalition (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.set(
                                                        Attributes.UNEXPECTED_COALITION_SUBJECT, s.id())))))
                        .assignable(vampireOfClan(BRUJAH_ANTITRIBU))
                        .usable(allOf(isReadyToReact(), pollingPolitical)));
    }

    /**
     * Builds {@code Unholy Radiance} ({@code 102073}): Burn Option, requires a Laibon with 3+ Orun.
     * Only usable during a referendum; usable by a locked Laibon. Gain 4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unholyRadiance(String id) {
        BiPredicate<Game, View> eligible = (game, subject) -> game != null
                && subject != null
                && countOrunOn(subject) >= 3
                && inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name("Unholy Radiance")
                .type("Action Modifier / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Unholy Radiance (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 4, "+4 votes from Unholy Radiance"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), eligible)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Unholy Radiance (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 4, "+4 votes from Unholy Radiance"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), eligible)));
    }

    /**
     * Builds {@code Velvet Tongue} ({@code 102100}): {@code [ser]} Action Modifier / Reaction —
     * polling step of a political action. {@code [ser]}: put 1 corruption counter on a minion
     * casting votes or ballots in this referendum; {@code [SER]} (before votes and ballots are
     * cast): minions with any corruption counters cannot cast votes or ballots during this
     * referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder velvetTongue(String id) {
        GameActionArgument voterTargetArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.game().view().currentReferendum()
                        .map(ref -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> ref.hasMinionCastVotesOrBallots(v.id()))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
        BiPredicate<Game, View> hasCastVoter = (game, subject) -> game != null
                && inPoliticalPollingReferendum(game)
                && game.view().currentReferendum()
                        .map(ref -> !ref.castVotes().isEmpty() || !ref.castBallots().isEmpty())
                        .orElse(false);
        BiPredicate<Game, View> beforeVotes = (game, subject) -> game != null
                && inPoliticalPollingBeforeVotes(game);

        return CardBuilder.create(id)
                .name("Velvet Tongue")
                .type("Action Modifier / Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_mod")
                        .name("Velvet Tongue [ser] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applyVelvetTongueInf(game, eff)))
                        .argument(voterTargetArg)
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), hasCastVoter)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_react")
                        .name("Velvet Tongue [ser] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> applyVelvetTongueInf(game, eff)))
                        .argument(voterTargetArg)
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), hasCastVoter)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Velvet Tongue [SER] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.CORRUPTED_CANNOT_VOTE, true))))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), beforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_react")
                        .name("Velvet Tongue [SER] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.CORRUPTED_CANNOT_VOTE, true))))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), beforeVotes)));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static boolean inActiveNonAutoPassReferendum(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                        || ref.state() == ReferendumState.POLLING)
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .isPresent();
    }

    private static boolean inPoliticalPollingReferendum(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING)
                .filter(ref -> ref.actionId().isPresent())
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .isPresent();
    }

    private static boolean inPoliticalPollingBeforeVotes(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING)
                .filter(ref -> ref.actionId().isPresent())
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .filter(ref -> ref.castVotes().isEmpty() && ref.castBallots().isEmpty())
                .isPresent();
    }

    private static int countOrunOn(View subject) {
        if (subject == null) {
            return 0;
        }
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> ORUN_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static boolean isOldestReadyUntitledLaibonOfClan(Game game, View candidate, String clan) {
        int cap = candidate.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> !v.id().equals(candidate.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(clan).test(game, v))
                .filter(v -> !isTitled().test(game, v))
                .noneMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap);
    }

    private static void attachKholo(Game game, View subject, UUID cardId) {
        if (game == null || subject == null || cardId == null || !game.hasView(cardId)) {
            return;
        }
        View card = game.getView(cardId);
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        game.reconcile();
    }

    private static void relocateKholoIfNeeded(Game game, View kholoCard, String clan, UUID leavingMinionId) {
        if (game == null || kholoCard == null || !kholoCard.isInPlay()) {
            return;
        }
        View currentHost = kholoCard.attachedTo().orElse(null);
        boolean hostLeaving = currentHost != null && currentHost.id().equals(leavingMinionId);
        boolean hostStillValid = currentHost != null
                && !hostLeaving
                && currentHost.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !currentHost.isContested()
                && hasSect(Sect.LAIBON).test(game, currentHost)
                && hasClan(clan).test(game, currentHost);
        int hostCap = hostStillValid ? currentHost.integerValue(Attributes.CAPACITY, 0).value() : -1;

        Optional<View> bestCandidate = game.views()
                .filter(v -> currentHost == null || !v.id().equals(currentHost.id()))
                .filter(v -> !v.id().equals(leavingMinionId))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(clan).test(game, v))
                .filter(v -> !isTitled().test(game, v))
                .max(Comparator.comparingInt(v -> v.integerValue(Attributes.CAPACITY, 0).value()));

        if (bestCandidate.isPresent()) {
            View nextHost = bestCandidate.get();
            int nextCap = nextHost.integerValue(Attributes.CAPACITY, 0).value();
            if (!hostStillValid || nextCap > hostCap) {
                if (currentHost != null) {
                    currentHost.detachView(kholoCard);
                }
                kholoCard.set(Attributes.CONTROLLER, nextHost.controllerId());
                nextHost.attachView(kholoCard);
                game.reconcile();
            }
        }
    }

    private static View opposingCombatCandidate(ActionView action, View subject) {
        if (action == null || subject == null) {
            return null;
        }
        if (subject.id().equals(action.actingMinionId())) {
            return action.blockingMinion().orElse(null);
        }
        if (Optional.of(subject.id()).equals(action.blockingMinionId())) {
            return action.actingMinion().orElse(null);
        }
        return null;
    }

    private static void resolveGiftOfSleep(Game game, ActionView action, View subject) {
        if (game == null || action == null || subject == null) {
            return;
        }
        View opp = opposingCombatCandidate(action, subject);
        if (opp != null) {
            opp.set(Attributes.LOCKED, true);
        }
        endActionImmediately(game, action, subject);
    }

    private static void endActionImmediately(Game game, ActionView action, View subject) {
        if (game == null || action == null) {
            return;
        }
        if (subject != null && Optional.of(subject.id()).equals(action.blockingMinionId())) {
            subject.set(Attributes.LOCKED, false);
        }
        game.view().currentReferendum().ifPresent(ReferendumView::finishCancelledAndCleanup);
        action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
        action.fail();
    }

    private static void applyHallMultiplier(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.set(Attributes.MULTIPLIER_PLAYED, true);
        game.view().currentReferendum().ifPresent(ref -> ref.set(Attributes.DOUBLE_ACTING_VOTES, true));
    }

    private static ActionEffectDefinition.Builder highOrunEffect(
            ActionEffectDefinition.Builder builder, CostModifier discount) {
        return builder
                .costModifier(discount)
                .onAttach((game, action, eff) -> eff.subject().ifPresent(s -> {
                    PlayerView ctrl = game.view().player(s.controllerId());
                    if (ctrl != null) {
                        int baseHand = ctrl.optionalInteger(Attributes.HAND_SIZE, 7);
                        ctrl.set(Attributes.HAND_SIZE, baseHand + 1);
                        eff.set(Attributes.AMOUNT, 1);
                    }
                }))
                .onResolution((game, action, eff) -> {
                    if (eff.optionalInteger(Attributes.AMOUNT, 0) > 0) {
                        eff.set(Attributes.AMOUNT, 0);
                        eff.subject().ifPresent(s -> {
                            PlayerView ctrl = game.view().player(s.controllerId());
                            if (ctrl != null) {
                                int curHand = ctrl.optionalInteger(Attributes.HAND_SIZE, 7);
                                ctrl.set(Attributes.HAND_SIZE, Math.max(1, curHand - 1));
                            }
                        });
                    }
                });
    }

    private static void resolveMadrigalSuperior(Game game, ReferendumView ref, View effectView) {
        if (game == null || ref == null || effectView == null) {
            return;
        }
        UUID subjectId = effectView.optionalId(Attributes.SUBJECT).orElse(null);
        VoteSide mySide = ref.primaryVoteSideOfMinion(subjectId);
        if (mySide == null) {
            return;
        }
        Set<UUID> voters = new LinkedHashSet<>();
        for (ReferendumView.CastVote cv : ref.castVotes()) {
            if ("MINION".equals(cv.kind()) && cv.sourceId() != null) {
                voters.add(cv.sourceId());
            }
        }
        for (ReferendumView.CastBallotEntry cb : ref.castBallots()) {
            if (cb.minionId() != null) {
                voters.add(cb.minionId());
            }
        }
        for (UUID vid : voters) {
            if (!game.hasView(vid)) {
                continue;
            }
            View voter = game.getView(vid);
            if (!isVampire().test(game, voter) || !voter.isInPlay()) {
                continue;
            }
            VoteSide theirSide = ref.primaryVoteSideOfMinion(vid);
            if (theirSide == null) {
                continue;
            }
            if (theirSide == mySide) {
                StandardGameActions.gainBloodCapped(voter, 1);
            } else {
                StandardGameActions.payBlood(voter, 1);
            }
        }
    }

    private static void resolveTouchOfClarity(Game game, GameActionView av, boolean lockSubject) {
        av.subject().ifPresent(s -> {
            StandardGameActions.payBlood(s, 1);
            if (lockSubject) {
                s.set(Attributes.LOCKED, true);
            }
        });
        av.cancelParent();
        av.provider().ifPresent(card -> {
            card.moveTo(Region.ASH_HEAP);
            card.optionalId(Attributes.OWNER)
                    .map(game.view()::player)
                    .ifPresent(PlayerView::reconcile);
        });
    }

    private static void applyVelvetTongueInf(Game game, View eff) {
        if (game == null || eff == null) {
            return;
        }
        UUID subjectCtrl = eff.optionalId(Attributes.SUBJECT)
                .filter(game::hasView)
                .map(id -> game.getView(id).controllerId())
                .orElse(null);
        UUID targetId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (subjectCtrl != null && targetId != null && game.hasView(targetId)) {
            StandardGameActions.addCorruptionCounter(game.getView(targetId), subjectCtrl, 1);
        }
    }
}
