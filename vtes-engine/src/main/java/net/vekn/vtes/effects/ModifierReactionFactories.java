package net.vekn.vtes.effects;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.actingMinionMatches;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 5 Action Modifiers and Reactions (stealth, bleed,
 * votes, post-action unlocks, intercept, and bleed reduction).
 */
public final class ModifierReactionFactories {

    private static final String ACTION_MODIFIER_TYPE = "Action Modifier";
    private static final String REACTION_TYPE = "Reaction";

    private ModifierReactionFactories() {
    }

    // -------------------------------------------------------------------------
    // Wave 5A: Action Modifiers (15 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Animal Magnetism} ({@code 100069}): during referendum,
     * {@code [ani][obf]} +1 vote; {@code [ANI][OBF]} +3 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder animalMagnetism(String id) {
        return modifierCard(id, "Animal Magnetism", "ani obf", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 1, "+1 vote from Animal Magnetism"))
                        .assignable(allOf(vampireWith("ani"), vampireWith("obf")))
                        .usable(allOf(isReady(), referendumVotingWindow())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Animal Magnetism"))
                        .assignable(allOf(vampireWithSuperior("ani"), vampireWithSuperior("obf")))
                        .usable(allOf(isReady(), referendumVotingWindow())));
    }

    /**
     * Builds {@code Truth of a Thousand Lies} ({@code 102044}): cost 2; {@code [ser]} +2 bleed (limited);
     * {@code [SER]} post-action after successful action: unlock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder truthOfAThousandLies(String id) {
        return modifierCard(id, "Truth of a Thousand Lies", "ser", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Truth of a Thousand Lies")
                                .limitedBleed())
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(2), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(2), outcomeIs(ActionOutcome.SUCCESSFUL))));
    }

    /**
     * Builds {@code Inevitability of the Void} ({@code 100974}): during bleed action,
     * {@code [aus][nec]} +1 bleed (limited); {@code [AUS][NEC]} +1 bleed per 10 cards in target's ash heap (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inevitabilityOfTheVoid(String id) {
        return modifierCard(id, "Inevitability of the Void", "aus nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Inevitability of the Void")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("aus"), vampireWith("nec")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .onAttach((game, action, effect) -> {
                                    int bonus = action.targetPlayer()
                                            .map(p -> p.ashHeap().size() / 10)
                                            .orElse(0);
                                    if (bonus > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, bonus);
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("aus"), vampireWithSuperior("nec")))
                        .usable(allOf(isReady(), isBleedAction())));
    }

    /**
     * Builds {@code Virtuosa} ({@code 102124}): cost 3; {@code [pre]} +1 stealth;
     * {@code [mel]} bleed action: +2 bleed (limited) or +1 stealth and +2 bleed (limited);
     * {@code [MEL]} as action is announced: unblockable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder virtuosa(String id) {
        return modifierCard(id, "Virtuosa", "mel pre", 3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Virtuosa"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(3), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Virtuosa")
                                .limitedBleed())
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), canPayBlood(3), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Virtuosa")
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Virtuosa")
                                .limitedBleed())
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), canPayBlood(3), isBleedAction(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> true))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), canPayBlood(3))));
    }

    /**
     * Builds {@code Empowering the Puppet King} ({@code 100639}): cost 1; during a bleed action by
     * another minion, {@code [dom]} ready unlocked vampire gives +1 bleed (limited);
     * {@code [DOM]} usable by ready locked vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder empoweringThePuppetKing(String id) {
        return modifierCard(id, "Empowering the Puppet King", "dom", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Empowering the Puppet King")
                                .limitedBleed())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), isBleedAction(), notActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Empowering the Puppet King")
                                .limitedBleed())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction(), notActingMinion())));
    }

    /**
     * Builds {@code Ensemble} ({@code 100649}): cost 1, Daughter of Cacophony; during bleed action,
     * +X bleed (limited) where X is ready unlocked Daughters of Cacophony you control, and lock all
     * ready Daughters of Cacophony you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ensemble(String id) {
        return modifierCard(id, "Ensemble", null, 1)
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .onAttach((game, action, effect) -> action.actingMinion().ifPresent(actor -> {
                                    UUID ctrlId = actor.controllerId();
                                    List<View> readyDaughters = game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v)
                                                    && hasClan("Daughter of Cacophony").test(game, v))
                                            .toList();
                                    int unlockedCount = (int) readyDaughters.stream()
                                            .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                            .count();
                                    if (unlockedCount > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, unlockedCount);
                                    }
                                    readyDaughters.forEach(v -> v.set(Attributes.LOCKED, true));
                                })))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())));
    }

    /**
     * Builds {@code Adhocracy} ({@code 100022}): requires Anarch; {@code [ani]} +1 bleed (limited);
     * {@code [chi]} polling step +3 votes; {@code [pot]} if blocked, +1 strength in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder adhocracy(String id) {
        return modifierCard(id, "Adhocracy", "ani chi pot", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 1, "Adhocracy: +1 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Adhocracy")
                                .limitedBleed())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("ani")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Adhocracy"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(allOf(isReady(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str")))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pot")))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Smoke and Mirrors} ({@code 101813}): requires Anarch; {@code [chi]} +1 stealth +
     * optional maneuver if blocked; {@code [obf]} +2 stealth (not bleed/political);
     * {@code [obt]} blocking vampire gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder smokeAndMirrors(String id) {
        return modifierCard(id, "Smoke and Mirrors", "chi obf obt", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Smoke and Mirrors")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver")))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Smoke and Mirrors"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("obf")))
                        .usable(allOf(isReady(), canGainStealth(), notBleedOrPolitical())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Smoke and Mirrors"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("obt")))
                        .usable(allOf(isReady(), blockingMinionIsVampire())));
    }

    /**
     * Builds {@code Zephyr} ({@code 102205}): post-action after unsuccessful (blocked) action;
     * {@code [cel]} unlock at end of turn; {@code [CEL]} unlock immediately.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zephyr(String id) {
        return modifierCard(id, "Zephyr", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true))))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), outcomeIs(ActionOutcome.BLOCKED))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), outcomeIs(ActionOutcome.BLOCKED))));
    }

    /**
     * Builds {@code As the Crow} ({@code 100102}): post-action after successful action, max 1/turn,
     * {@code [FLIGHT]}: unlock this minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder asTheCrow(String id) {
        BiPredicate<Game, View> hasFlight = (game, subject) -> subject != null
                && subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() != null;
        return modifierCard(id, "As the Crow", "fli", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion().ifPresent(actor -> {
                                    actor.set(Attributes.LOCKED, false);
                                    markUsedThisTurn(game, actor, id);
                                })))
                        .assignable(allOf(isMinion(), hasFlight))
                        .usable(allOf(isReady(), outcomeIs(ActionOutcome.SUCCESSFUL), notUsedThisTurn(id))));
    }

    /**
     * Builds {@code Seraph's Second} ({@code 101724}): requires ready Seraph, post-action when a
     * non-Seraph Black Hand vampire acted, max 1/turn: unlock the acting Black Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder seraphsSecond(String id) {
        BiPredicate<Game, View> actingIsNonSeraphBlackHand = (game, subject) -> game != null
                && game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .filter(actor -> isVampire().test(game, actor)
                                && isBlackHand().test(game, actor)
                                && !isSeraph().test(game, actor))
                        .isPresent();
        return modifierCard(id, "Seraph's Second", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                    effect.subject().ifPresent(seraph -> markUsedThisTurn(game, seraph, id));
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReady(), actingIsNonSeraphBlackHand, notUsedThisTurn(id))));
    }

    /**
     * Builds {@code Backroom Deal} ({@code 102370}): requires ready Primogen, max 1 per action;
     * +1 stealth for acting Primogen, or non-acting ready Primogen gives acting Camarilla vampire +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder backroomDeal(String id) {
        BiPredicate<Game, View> notYetPlayedThisAction = (game, subject) -> game != null
                && game.view().currentAction()
                        .map(a -> a.attachedEffects().stream()
                                .noneMatch(e -> id.equals(e.optionalCardId().orElse(null))))
                        .orElse(false);
        return modifierCard(id, "Backroom Deal", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Backroom Deal"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), canGainStealth(), notYetPlayedThisAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Backroom Deal"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(
                                isReady(),
                                actingCanGainStealth(),
                                notActingMinion(),
                                notYetPlayedThisAction,
                                actingMinionMatches(vampireOfSect(Sect.CAMARILLA)))));
    }

    /**
     * Builds {@code Mole's Tunneling} ({@code 101234}): cost 1; {@code [ani]} -1 intercept if ally or
     * younger vampire blocks; {@code [spi]} +1 stealth; {@code [SPI]} burn 1 extra blood for +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder molesTunneling(String id) {
        BiPredicate<Game, View> blockerIsAllyOrYounger = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .flatMap(ActionView::blockingMinion)
                        .filter(b -> isAlly().test(game, b)
                                || (isVampire().test(game, b)
                                        && b.integerValue(Attributes.CAPACITY, 0).value()
                                                < subject.integerValue(Attributes.CAPACITY, 0).value()))
                        .isPresent();
        return modifierCard(id, "Mole's Tunneling", "spi ani", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Mole's Tunneling"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1), blockerIsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mole's Tunneling"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Mole's Tunneling")
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.payBlood(actor, 1))))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), canPayBlood(2), canGainStealth())));
    }

    /**
     * Builds {@code Hag's Wrinkles} ({@code 100877}): equip actions only; {@code [obf]} +2 stealth;
     * {@code [thn]} unlock on successful equip; {@code [THN]} +1 stealth and unlock on successful equip.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hagsWrinkles(String id) {
        BiPredicate<Game, View> isEquipAction = (game, subject) -> game != null
                && game.view().currentAction()
                        .flatMap(ActionView::sourceCard)
                        .flatMap(View::optionalCard)
                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false);
        return modifierCard(id, "Hag's Wrinkles", "thn obf", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Hag's Wrinkles"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isEquipAction, canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), isEquipAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Hag's Wrinkles")
                                .onSuccess((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), isEquipAction)));
    }

    /**
     * Builds {@code Innocent Bystander} ({@code 100987}): Ventrue antitribu; on successful bleed,
     * remove the top card of the target Methuselah's crypt from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder innocentBystander(String id) {
        return modifierCard(id, "Innocent Bystander", null, 0)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, effect) -> action.targetPlayer().ifPresent(target -> {
                                    List<CardView> crypt = target.crypt();
                                    if (!crypt.isEmpty()) {
                                        crypt.getFirst().moveTo(Region.REMOVED);
                                        target.reconcile();
                                    }
                                })))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(isReady(), isBleedAction())));
    }

    // -------------------------------------------------------------------------
    // Wave 5B: Reactions (15 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Dread Gaze} ({@code 100586}): during referendum,
     * {@code [pre]} +2 votes; {@code [PRE]} +4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dreadGaze(String id) {
        return reactionCard(id, "Dread Gaze", "pre", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Dread Gaze"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), referendumVotingWindow())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 4, "+4 votes from Dread Gaze"))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), referendumVotingWindow())));
    }

    /**
     * Builds {@code Surprise Influence} ({@code 101909}): requires ready vampire; during referendum, +2 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder surpriseInfluence(String id) {
        return reactionCard(id, "Surprise Influence", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Surprise Influence"))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), referendumVotingWindow())));
    }

    /**
     * Builds {@code Ears of the Hare} ({@code 100599}): {@code [pro]} burn 1 blood for +1 intercept;
     * {@code [spi]} +1 intercept; {@code [SPI]} +2 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder earsOfTheHare(String id) {
        return reactionCard(id, "Ears of the Hare", "spi pro", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ears of the Hare")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ears of the Hare"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Ears of the Hare"))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Legwork} ({@code 101093}): cost 1, do not replace until next unlock phase;
     * +1 intercept, not usable if vampire has more than 0 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legwork(String id) {
        BiPredicate<Game, View> zeroIntercept = (game, subject) -> subject != null
                && subject.integerValue(Attributes.INTERCEPT, 0).value() <= 0
                && game != null
                && game.view().currentAction().map(a -> a.intercept() <= 0).orElse(true);
        return reactionCard(id, "Legwork", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Legwork"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), zeroIntercept)));
    }

    /**
     * Builds {@code Sonar} ({@code 101824}): do not replace until discard phase;
     * {@code [pro]} +1 intercept during directed action; {@code [PRO]} +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sonar(String id) {
        return reactionCard(id, "Sonar", "pro", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sonar"))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sonar"))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Eyes of the Night} ({@code 100685}): {@code [obt]} +1 intercept;
     * {@code [OBT]} +1 intercept + optional maneuver or press in resulting combat if blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyesOfTheNight(String id) {
        return reactionCard(id, "Eyes of the Night", "obt", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver_or_press")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Night"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Night")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver_or_press")))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Quicken Sight} ({@code 101531}): {@code [aus][cel]} +1 intercept + optional maneuver
     * in resulting combat; {@code [AUS][CEL]} +2 intercept + optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quickenSight(String id) {
        return reactionCard(id, "Quicken Sight", "aus cel", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Quicken Sight")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver")))
                        .assignable(allOf(vampireWith("aus"), vampireWith("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Quicken Sight")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver")))
                        .assignable(allOf(vampireWithSuperior("aus"), vampireWithSuperior("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Eyes of the Dead} ({@code 100684}): when blocking a diablerie against one of your
     * vampires, {@code [nec]} +1 intercept; {@code [NEC]} +2 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyesOfTheDead(String id) {
        BiPredicate<Game, View> diablerieAgainstController = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .filter(a -> a.actionKind() == ActionKind.DIABLERIE)
                        .flatMap(ActionView::targetMinion)
                        .filter(victim -> subject.controllerId().equals(victim.controllerId()))
                        .isPresent();
        return reactionCard(id, "Eyes of the Dead", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Dead"))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), diablerieAgainstController)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Eyes of the Dead"))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), diablerieAgainstController)));
    }

    /**
     * Builds {@code The Deadliest Sin} ({@code 100505}): requires ready vampire during diablerie;
     * +2 intercept and +2 strength in resulting combat if blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theDeadliestSin(String id) {
        BiPredicate<Game, View> isDiablerie = (game, subject) -> game != null
                && game.view().currentAction()
                        .map(a -> a.actionKind() == ActionKind.DIABLERIE)
                        .orElse(false);
        return reactionCard(id, "The Deadliest Sin", null, 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 2, "The Deadliest Sin: +2 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from The Deadliest Sin")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":str")))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDiablerie)));
    }

    /**
     * Builds {@code Emboldened Councilor} ({@code 102379}): requires Primogen; +1 intercept, or
     * locked Primogen unlocks and attempts to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder emboldenedCouncilor(String id) {
        return reactionCard(id, "Emboldened Councilor", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Emboldened Councilor"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), isLocked())));
    }

    /**
     * Builds {@code Covincraft} ({@code 100437}): Kiasyd; reduce bleed against you by 1, or during a
     * referendum gain 4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder covincraft(String id) {
        return reactionCard(id, "Covincraft", null, 0)
                .clan("Kiasyd")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Covincraft"))
                        .assignable(vampireOfClan("Kiasyd"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 4, "+4 votes from Covincraft"))
                        .assignable(vampireOfClan("Kiasyd"))
                        .usable(allOf(isReady(), referendumVotingWindow())));
    }

    /**
     * Builds {@code Folderol} ({@code 100755}): {@code [aus]} burn 1 blood to reduce bleed against you by 1;
     * {@code [myt]} reduce bleed against you by 1; {@code [MYT]} reduce bleed against any Methuselah by 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder folderol(String id) {
        return reactionCard(id, "Folderol", "myt aus", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol"))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol"))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReadyToReact(), isBleedAction())));
    }

    /**
     * Builds {@code Keep it Simple} ({@code 101038}): cost 1; reduce bleed against you by 1 for each
     * point of stealth the acting minion currently has.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder keepItSimple(String id) {
        return reactionCard(id, "Keep it Simple", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> {
                                    int stealth = Math.max(0, action.stealth());
                                    if (stealth > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, -stealth);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Ecstasy} ({@code 100610}): {@code [ser]} reduce bleed against you by 1;
     * {@code [SER]} reduce bleed by 1, and if bleed resolves for 0 or less, acting minion burns 1 blood/life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ecstasy(String id) {
        return reactionCard(id, "Ecstasy", "ser", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ecstasy"))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ecstasy")
                                .onSuccess((game, action, effect) -> {
                                    if (action.bleedAmount() <= 0) {
                                        action.actingMinion().ifPresent(actor -> {
                                            if (isAlly().test(game, actor)) {
                                                int life = actor.optionalInteger(Attributes.LIFE, 0);
                                                actor.set(Attributes.LIFE, Math.max(0, life - 1));
                                            } else {
                                                StandardGameActions.payBlood(actor, 1);
                                            }
                                        });
                                    }
                                }))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Nest of Eagles} ({@code 101274}): Banu Haqim; not usable vs Banu Haqim or Flight;
     * reduce bleed against you by 1, or by 3 if acting minion is an ally or vampire with capacity 5 or less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nestOfEagles(String id) {
        BiPredicate<Game, View> legalActor = (game, subject) -> game != null
                && game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .filter(actor -> !hasClan("Banu Haqim").test(game, actor)
                                && actor.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null)
                        .isPresent();
        return reactionCard(id, "Nest of Eagles", null, 0)
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> action.actingMinion().ifPresent(actor -> {
                                    boolean smallOrAlly = isAlly().test(game, actor)
                                            || (isVampire().test(game, actor)
                                                    && actor.integerValue(Attributes.CAPACITY, 0).value() <= 5);
                                    effect.set(Attributes.BLEED_AMOUNT, smallOrAlly ? -3 : -1);
                                })))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), legalActor)));
    }

    // -------------------------------------------------------------------------
    // Shared Helpers
    // -------------------------------------------------------------------------

    private static CardBuilder modifierCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(ACTION_MODIFIER_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    private static CardBuilder reactionCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(REACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    private static BiPredicate<Game, View> referendumVotingWindow() {
        return allOf(hasActiveReferendum(), inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING));
    }

    private static BiPredicate<Game, View> outcomeIs(ActionOutcome expected) {
        return (game, subject) -> game != null
                && game.view().currentAction()
                        .map(a -> a.outcome().orElse(null) == expected)
                        .orElse(false);
    }

    private static BiPredicate<Game, View> actingCanGainStealth() {
        BiPredicate<Game, View> base = allOf(hasActiveAction(), hasImpulse(), hasBlockingMinion());
        return (game, subject) -> base.test(game, subject)
                && game.view().currentAction()
                        .map(a -> a.intercept() >= a.stealth())
                        .orElse(false);
    }

    private static BiPredicate<Game, View> notActingMinion() {
        return (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                        .map(a -> !subject.id().equals(a.actingMinionId()))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> notBleedOrPolitical() {
        return (game, subject) -> game != null
                && game.view().currentAction()
                        .map(a -> a.actionKind() != ActionKind.BLEED && a.actionKind() != ActionKind.POLITICAL)
                        .orElse(false);
    }

    private static BiPredicate<Game, View> blockingMinionIsVampire() {
        return (game, subject) -> game != null
                && game.view().currentAction()
                        .flatMap(ActionView::blockingMinion)
                        .filter(b -> isVampire().test(game, b))
                        .isPresent();
    }

    private static void markUsedThisTurn(Game game, View subject, String cardId) {
        if (subject != null) {
            subject.markUsedThisTurn(cardId);
        }
    }

    private static BiPredicate<Game, View> notUsedThisTurn(String cardId) {
        return (game, subject) -> subject != null && !subject.isUsedThisTurn(cardId);
    }
}
