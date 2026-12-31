package net.vekn.vtes.cards.library.imbued;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.imbued.ImbuedPowerHelpers.*;

/**
 * Wave 2 card builders for the remaining 7 Imbued {@code Power} library cards:
 * {@code 100007} (Abjure), {@code 100322} (Champion), {@code 100575} (Donate),
 * {@code 100764} (Foresee), {@code 100919} (Hide), {@code 101752} (Shame),
 * and {@code 101908} (Surge).
 */
public final class ImbuedPowersWave2 {

    /**
     * Follow-up game action ID for {@code Abjure} ({@code 100007}) optional conviction gain
     * when ending combat for a mortal other than the host imbued.
     */
    public static final String ABJURE_GAIN_CONVICTION = "100007:gain_conviction";

    private ImbuedPowersWave2() {
    }

    /**
     * Returns standalone follow-up {@link GameActionDefinition}s used by Wave 2 Imbued Powers.
     *
     * @return immutable list of follow-up definitions
     */
    public static List<GameActionDefinition> followUpDefinitions() {
        return List.of(abjureGainConvictionFollowUp());
    }

    /**
     * Builds {@code Abjure} ({@code 100007}):
     * {@code [COMBAT] Lock this imbued before range is determined to end a combat between a
     * monster and a mortal. If the mortal is a minion other than this imbued, you may move a
     * conviction [1 CONVICTION] to this imbued from your hand or ash heap.}
     * <p>
     * Can be used by an incapacitated imbued ({@code [LSJ 20081016]}).
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder abjure(String id) {
        String useId = id + ":abjure";
        return CardBuilder.create(id)
                .name("Abjure")
                .type(CardTypes.POWER)
                .disciplines("red")
                .gameAction(powerAttachAction(id, "Abjure", "red"))
                .providedGameAction(GameActionDefinitionBuilder.create(useId)
                        .name("Abjure: Lock to End Monster-vs-Mortal Combat")
                        .use()
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || subject.isAnyContested()
                                    || subject.optionalBoolean(Attributes.LOCKED, false)
                                    || game.view().currentGameAction().isPresent()
                                    || !game.view().currentWindow().isCombatWindow()) {
                                return false;
                            }
                            Region reg = subject.optionalEnum(Attributes.REGION, Region.class, null);
                            // [LSJ 20081016]: Can be used by a ready OR incapacitated imbued.
                            if (reg != Region.READY && reg != Region.INCAPACITATED) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                return false;
                            }
                            return findMortalInMonsterVsMortalCombat(game, combat) != null;
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (host == null || combat == null) {
                                return;
                            }
                            View mortal = findMortalInMonsterVsMortalCombat(game, combat);
                            if (mortal == null) {
                                return;
                            }
                            host.set(Attributes.LOCKED, true);
                            combat.enterEndOfCombat();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "locked to end combat");
                            if (!mortal.id().equals(host.id())
                                    && StandardGameActions.convictionCount(host)
                                    < StandardGameActions.MAX_IMBUED_CONVICTIONS) {
                                PlayerView ctrl = game.view().player(host.controllerId());
                                if (!handOrAshHeapConvictionIds(ctrl).isEmpty()) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game, ABJURE_GAIN_CONVICTION, host.controllerId(), host.id(), null);
                                }
                            }
                        }));
    }

    /**
     * Builds {@code Champion} ({@code 100322}):
     * {@code [REACTION] [2 CONVICTION] Only usable when a monster controlled by another Methuselah
     * is taking an action directed at you or an imbued controlled by any player. The action fails
     * and the acting monster enters combat with this imbued instead.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder champion(String id) {
        String rxnId = id + ":champion";
        return CardBuilder.create(id)
                .name("Champion")
                .type(CardTypes.POWER)
                .disciplines("def")
                .gameAction(powerAttachAction(id, "Champion", "def"))
                .providedGameAction(GameActionDefinitionBuilder.create(rxnId)
                        .name("Champion: Fail Action and Enter Combat (2 Conviction)")
                        .reaction(ActionEffectDefinition.reaction(rxnId))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !isReady().test(game, subject)
                                    || !canPayConviction(2).test(game, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !action.isDirected() || !isBeforeBlockAttempt(action)) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            if (actor == null || !isMonster().test(game, actor)
                                    || subject.controllerId().equals(actor.controllerId())) {
                                return false;
                            }
                            boolean directedAtController = action.targetPlayerId()
                                    .filter(subject.controllerId()::equals).isPresent();
                            boolean directedAtAnyImbued = action.targetMinion()
                                    .filter(t -> isImbued().test(game, t)).isPresent();
                            return directedAtController || directedAtAnyImbued;
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (host == null || action == null) {
                                return;
                            }
                            StandardGameActions.payConviction(host, 2);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "action failed; acting monster enters combat with "
                                            + host.optionalCard().map(Card::name).orElse("Imbued"));
                            action.failAndEnterCombat(host.id());
                        }));
    }

    /**
     * Builds {@code Donate} ({@code 100575}):
     * {@code [ACTION MODIFIER] [1 CONVICTION] Only usable during a bleed action by a ready imbued
     * other than the acting mortal. Burn this card to give the acting mortal you control +1 bleed
     * (limited). [REACTION] [1 CONVICTION] Burn this card to give another mortal you control +1
     * intercept. [COMBAT] [1 CONVICTION] Only usable by a ready imbued other than a mortal
     * combatant you control. Burn this card to give that combatant +1 strength for the remainder
     * of the action.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder donate(String id) {
        String bleedId = id + ":bleed";
        String interceptId = id + ":intercept";
        String strengthId = id + ":strength";
        return CardBuilder.create(id)
                .name("Donate")
                .type(CardTypes.POWER)
                .disciplines("mar")
                .gameAction(powerAttachAction(id, "Donate", "mar"))
                .providedGameAction(GameActionDefinitionBuilder.create(bleedId)
                        .name("Donate: Burn for +1 Bleed to Acting Mortal (1 Conviction)")
                        .modifier(ActionEffectDefinition.modifier(bleedId)
                                .usableByNonActingMinion()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Donate"))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !isReady().test(game, subject)
                                    || !canPayConviction(1).test(game, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || action.actionKind() != ActionKind.BLEED
                                    || action.state() == ActionState.RESOLVING
                                    || action.state() == ActionState.POST_ACTION) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor != null
                                    && !actor.id().equals(subject.id())
                                    && subject.controllerId().equals(actor.controllerId())
                                    && isMortal(game, actor);
                        })
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payConviction(s, 1));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(interceptId)
                        .name("Donate: Burn for +1 Intercept to Another Mortal (1 Conviction)")
                        .reaction(ActionEffectDefinition.reaction(interceptId)
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Donate")
                                .onAttach((game, action, eff) -> action.blockingMinionId()
                                        .ifPresent(bid -> eff.set(Attributes.SUBJECT, bid))))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !isReady().test(game, subject)
                                    || !canPayConviction(1).test(game, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            View blocker = action != null ? action.blockingMinion().orElse(null) : null;
                            return blocker != null
                                    && !blocker.id().equals(subject.id())
                                    && subject.controllerId().equals(blocker.controllerId())
                                    && isMortal(game, blocker)
                                    && canGainIntercept().test(game, blocker);
                        })
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payConviction(s, 1));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(strengthId)
                        .name("Donate: Burn for +1 Strength to Controlled Mortal Combatant (1 Conviction)")
                        .use()
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !isReady().test(game, subject)
                                    || !canPayConviction(1).test(game, subject)
                                    || game.view().currentGameAction().isPresent()
                                    || !game.view().currentWindow().isCombatWindow()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.isCombatant(subject.id())) {
                                return false;
                            }
                            return findControlledMortalCombatant(game, combat, subject) != null;
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (host == null || combat == null) {
                                return;
                            }
                            View target = findControlledMortalCombatant(game, combat, host);
                            if (target == null) {
                                return;
                            }
                            StandardGameActions.payConviction(host, 1);
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            int cur = target.optionalInteger(Attributes.DONATE_STRENGTH_BONUS, 0);
                            target.set(Attributes.DONATE_STRENGTH_BONUS, cur + 1);
                            game.reconcile();
                            String tName = target.optionalCard().map(Card::name).orElse("Mortal");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Donate to give " + tName + " +1 strength for remainder of action");
                        }));
    }

    /**
     * Builds {@code Foresee} ({@code 100764}):
     * {@code [COMBAT] [1 CONVICTION] Only usable before range is determined on the first round of
     * combat resulting from a block. Look at the opposing minion's controller's hand. You may then
     * choose to cancel combat. If you do, and this imbued was blocking, the action continues as
     * if unblocked.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder foresee(String id) {
        String combatId = id + ":foresee";
        return CardBuilder.create(id)
                .name("Foresee")
                .type(CardTypes.POWER)
                .disciplines("viz")
                .gameAction(powerAttachAction(id, "Foresee", "viz"))
                .providedGameAction(GameActionDefinitionBuilder.create(combatId)
                        .name("Foresee: Reveal Opponent Hand and Optionally Cancel Combat (1 Conviction)")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(combatId)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to cancel combat after looking at opposing controller's hand")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("CANCEL", "Cancel combat"),
                                        new ArgumentPromptSpec.OptionItem("CONTINUE", "Continue combat")))
                                .build())
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !canPayConviction(1).test(game, subject)
                                    || subject.isUsedInCombat(combatId)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.round() != 1
                                    || combat.step() != CombatStep.BEFORE_RANGE) {
                                return false;
                            }
                            return combat.parentAction()
                                    .filter(a -> a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                                    .isPresent();
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (host == null || combat == null) {
                                return;
                            }
                            StandardGameActions.payConviction(host, 1);
                            host.markUsedInCombat(combatId);
                            UUID oppId = combat.opposingMinionId(host.id());
                            String handDesc = "(empty)";
                            if (oppId != null && game.hasView(oppId)) {
                                UUID oppCtrlId = game.getView(oppId).controllerId();
                                PlayerView oppCtrl = oppCtrlId != null ? game.view().player(oppCtrlId) : null;
                                if (oppCtrl != null && !oppCtrl.hand().isEmpty()) {
                                    handDesc = oppCtrl.hand().stream()
                                            .map(c -> c.optionalCard().map(Card::name).orElse("Card"))
                                            .collect(Collectors.joining(", "));
                                }
                            }
                            String choice = av.optionalString(Attributes.OPTION).orElse("CONTINUE");
                            boolean cancel = "CANCEL".equalsIgnoreCase(choice);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "saw opponent hand [" + handDesc + "]"
                                            + (cancel ? " and canceled combat" : " and continued combat"));
                            if (cancel) {
                                boolean hostWasBlocker = combat.defendingMinionId().equals(host.id());
                                if (hostWasBlocker && combat.parentAction().isPresent()) {
                                    combat.cancelCombatAndContinueActionAsIfUnblocked();
                                } else {
                                    combat.enterEndOfCombat();
                                }
                            }
                        }));
    }

    /**
     * Builds {@code Hide} ({@code 100919}):
     * {@code Not usable by an imbued with Illuminate. [ACTION MODIFIER] [1 CONVICTION] Only usable
     * as the action is announced. Monsters get -1 intercept against this action. [REACTION]
     * [1 CONVICTION] Only usable during a monster's action directed at this imbued. The action
     * fails.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder hide(String id) {
        String modId = id + ":modifier";
        String failId = id + ":fail";
        return CardBuilder.create(id)
                .name("Hide")
                .type(CardTypes.POWER)
                .disciplines("inn")
                .gameAction(powerAttachAction(id, "Hide", "inn"))
                .providedGameAction(GameActionDefinitionBuilder.create(modId)
                        .name("Hide: Monsters Get -1 Intercept (1 Conviction)")
                        .modifier(ActionEffectDefinition.modifier(modId)
                                .asActionIsAnnounced()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept for monsters (Hide)",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(m -> isMonster().test(game, m))
                                                .orElse(false)))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && !hasAttachedCardId(subject, "100953")
                                && isReady().test(game, subject)
                                && isActingMinion().test(game, subject)
                                && canPayConviction(1).test(game, subject)
                                && !subject.isUsedInAction(modId))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payConviction(s, 1);
                            s.markUsedInAction(modId);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(failId)
                        .name("Hide: Fail Monster's Directed Action (1 Conviction)")
                        .reaction(ActionEffectDefinition.reaction(failId))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || hasAttachedCardId(subject, "100953")
                                    || !isReady().test(game, subject)
                                    || !canPayConviction(1).test(game, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !action.isDirected() || !isBeforeBlockAttempt(action)) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor != null && isMonster().test(game, actor)
                                    && action.targetMinionId().filter(subject.id()::equals).isPresent();
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (host == null || action == null) {
                                return;
                            }
                            StandardGameActions.payConviction(host, 1);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "monster's directed action failed (Hide)");
                            action.failFromEffect();
                        }));
    }

    /**
     * Builds {@code Shame} ({@code 101752}):
     * {@code [COMBAT] [2 CONVICTION] Only usable before strikes are chosen. Burn this card. The
     * opposing monster takes an amount of damage equal to his or her strength, then combat ends.
     * Not usable on an infernal minion, a vampire with capacity above 7, nor a vampire who has
     * Memories of Mortality or Humanitas.}
     * <p>
     * Damage is environmental ({@code [RTR 19970630]}).
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder shame(String id) {
        String combatId = id + ":shame";
        return CardBuilder.create(id)
                .name("Shame")
                .type(CardTypes.POWER)
                .disciplines("red")
                .gameAction(powerAttachAction(id, "Shame", "red"))
                .providedGameAction(GameActionDefinitionBuilder.create(combatId)
                        .name("Shame: Burn to Deal Opposing Monster's Strength as Environmental Damage and End Combat (2 Conviction)")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(combatId)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES)
                                .build())
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || !canPayConviction(2).test(game, subject)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return false;
                            }
                            return isEligibleShameTarget(game, game.getView(oppId));
                        })
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            View provider = av.provider().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (host == null || combat == null) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(host.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            int strength = combat.effectiveStrength(oppId);
                            StandardGameActions.payConviction(host, 2);
                            if (provider != null) {
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Shame for " + strength + " environmental damage; combat ends");
                            combat.dealEnvironmentalDamageAndEndCombat(
                                    oppId, provider != null ? provider.id() : host.id(), id, strength);
                        }));
    }

    /**
     * Builds {@code Surge} ({@code 101908}):
     * {@code [COMBAT][REACTION] [1 CONVICTION] Put three surge counters on this imbued. This
     * imbued may burn any number of surge counters to prevent that amount of non-aggravated
     * damage. Burn all surge counters on this imbued at the end of the action.}
     * <p>
     * Never prevents aggravated damage even if treated as normal ({@code [LSJ 20040812-2]} /
     * {@code [PIB 20130327]}).
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder surge(String id) {
        String combatId = id + ":combat";
        String reactionId = id + ":reaction";
        String preventId = id + ":prevent";
        return CardBuilder.create(id)
                .name("Surge")
                .type(CardTypes.POWER)
                .disciplines("ven")
                .gameAction(powerAttachAction(id, "Surge", "ven"))
                .providedGameAction(GameActionDefinitionBuilder.create(combatId)
                        .name("Surge: Add 3 Surge Counters in Combat (1 Conviction)")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(combatId)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND)
                                .build())
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && canPayConviction(1).test(game, subject)
                                && !subject.isUsedInCombat(combatId))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payConviction(s, 1);
                            s.markUsedInCombat(combatId);
                            int next = s.optionalInteger(Attributes.SURGE_COUNTERS, 0) + 3;
                            s.set(Attributes.SURGE_COUNTERS, next);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "added 3 surge counters (total " + next + ")");
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(reactionId)
                        .name("Surge: Add 3 Surge Counters as Reaction (1 Conviction)")
                        .reaction(ActionEffectDefinition.reaction(reactionId))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && isReady().test(game, subject)
                                && canPayConviction(1).test(game, subject)
                                && !subject.isUsedInAction(reactionId))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payConviction(s, 1);
                            s.markUsedInAction(reactionId);
                            int next = s.optionalInteger(Attributes.SURGE_COUNTERS, 0) + 3;
                            s.set(Attributes.SURGE_COUNTERS, next);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "added 3 surge counters (total " + next + ")");
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(preventId)
                        .name("Surge: Burn Surge Counters to Prevent Non-Aggravated Damage")
                        .use()
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> {
                            if (!isAttachedPowerActive(provider, subject)
                                    || subject.optionalInteger(Attributes.SURGE_COUNTERS, 0) <= 0
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION
                                    || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            return totalPreventableNormalDamage(combat, subject.id()) > 0;
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many surge counters to burn to prevent non-aggravated damage")
                                .min(1)
                                .max(av -> {
                                    View s = av.subject().orElse(null);
                                    CombatView c = av.game().view().currentCombat().orElse(null);
                                    if (s == null || c == null) {
                                        return 1;
                                    }
                                    return Math.max(1, Math.min(
                                            s.optionalInteger(Attributes.SURGE_COUNTERS, 0),
                                            totalPreventableNormalDamage(c, s.id())));
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (host == null || combat == null) {
                                return;
                            }
                            int available = host.optionalInteger(Attributes.SURGE_COUNTERS, 0);
                            int requested = av.optionalInteger(Attributes.AMOUNT, 0);
                            int toPrevent = Math.min(available, Math.min(requested,
                                    totalPreventableNormalDamage(combat, host.id())));
                            if (toPrevent <= 0) {
                                return;
                            }
                            int remainingToPrevent = toPrevent;
                            for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
                                if (remainingToPrevent <= 0) {
                                    break;
                                }
                                if (isSurgePreventablePacket(p, host.id())) {
                                    int take = Math.min(remainingToPrevent, p.remaining());
                                    combat.updateDamagePacket(p.withAdditionalPrevention(take));
                                    remainingToPrevent -= take;
                                }
                            }
                            int leftCounters = available - toPrevent;
                            host.set(Attributes.SURGE_COUNTERS,
                                    leftCounters > 0 ? Integer.toString(leftCounters) : null);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + toPrevent + " surge counter(s) to prevent "
                                            + toPrevent + " non-aggravated damage");
                        }));
    }

    // =========================================================================
    // Internal Helpers
    // =========================================================================

    private static GameActionDefinition abjureGainConvictionFollowUp() {
        return GameActionDefinitionBuilder.create(ABJURE_GAIN_CONVICTION)
                .name("Abjure: Move 1 Conviction from Hand or Ash Heap")
                .use()
                .assignable(isImbued())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Conviction card from your hand or ash heap to move to this imbued")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .minSelections(av -> 0)
                        .candidates(av -> av.subject()
                                .map(s -> handOrAshHeapConvictionIds(av.game().view().player(s.controllerId())))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> {
                    View imbued = av.subject().orElse(null);
                    UUID convId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (imbued != null && convId != null) {
                        moveConvictionFromHandOrAshHeap(
                                game, imbued, convId,
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                    }
                })
                .build();
    }

    private static View findMortalInMonsterVsMortalCombat(Game game, CombatView combat) {
        if (game == null || combat == null) {
            return null;
        }
        View acting = game.hasView(combat.actingMinionId()) ? game.getView(combat.actingMinionId()) : null;
        View defending = game.hasView(combat.defendingMinionId()) ? game.getView(combat.defendingMinionId()) : null;
        if (acting == null || defending == null) {
            return null;
        }
        if (isMonster().test(game, acting) && isMortal(game, defending)) {
            return defending;
        }
        if (isMonster().test(game, defending) && isMortal(game, acting)) {
            return acting;
        }
        return null;
    }

    private static boolean isBeforeBlockAttempt(ActionView action) {
        ActionState st = action.state();
        return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS
                || st == ActionState.BLOCKS_DECLINED;
    }

    private static View findControlledMortalCombatant(Game game, CombatView combat, View donor) {
        for (UUID cid : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (cid != null && !cid.equals(donor.id()) && game.hasView(cid)) {
                View candidate = game.getView(cid);
                if (donor.controllerId().equals(candidate.optionalControllerId().orElse(null))
                        && isMortal(game, candidate)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static boolean isEligibleShameTarget(Game game, View opp) {
        if (opp == null || !isMonster().test(game, opp)) {
            return false;
        }
        if (opp.optionalCard().map(Card::isInfernal).orElse(false)) {
            return false;
        }
        if (isVampire().test(game, opp)) {
            if (opp.integerValue(Attributes.CAPACITY, 0).value() > 7) {
                return false;
            }
            // Memories of Mortality (101189) or Humanitas (100942)
            if (hasAttachedCardId(opp, "101189") || hasAttachedCardId(opp, "100942")) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSurgePreventablePacket(DamagePacket p, UUID targetId) {
        return p != null
                && targetId.equals(p.targetMinionId())
                && p.remaining() > 0
                && p.damageType() == DamageType.NORMAL
                && !p.unpreventable()
                && !p.onlyEquipmentOrStrikePreventable()
                && (p.onlyPreventableByDisciplines() == null || p.onlyPreventableByDisciplines().isBlank());
    }

    private static int totalPreventableNormalDamage(CombatView combat, UUID targetId) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> isSurgePreventablePacket(p, targetId))
                .mapToInt(DamagePacket::remaining)
                .sum();
    }
}
