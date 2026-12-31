package net.vekn.vtes.cards.library.imbued;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;

import java.util.Map;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.*;

/**
 * Standard Imbued library card registrations (17 cards, alphabetical).
 */
public final class ImbuedCards {

    private ImbuedCards() {
    }

    /**
     * Registers part 1 of ImbuedCards (17 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ImbuedPowersWave2.abjure("100007"));

        add(cards, ImbuedPowersWave2.champion("100322"));

        add(cards, ImbuedPowerHelpers.discern("100551"));

        add(cards, ImbuedPowersWave2.donate("100575"));

        add(cards, ImbuedPowersWave2.foresee("100764"));

        add(cards, ImbuedPowersWave2.hide("100919"));

        add(cards, ImbuedPowerHelpers.illuminate("100953"));

        add(cards, ImbuedPowerHelpers.inspire("100991"));

        add(cards, ImbuedPowerHelpers.project("101492"));

        add(cards, CardBuilder.create("101557")
                .name("React with Conviction")
                .type("Conviction")
                .gameAction(convictionAttachAction("101557", "Put React with Conviction on Imbued"))
                .providedGameAction(GameActionDefinitionBuilder.create("101557:cancel")
                        .name("React with Conviction: Burn to Cancel")
                        .use()
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && hasPriority().test(game, subject)
                                && isReactWithConvictionCancelTarget(game, subject))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            av.cancelParent();
                            game.reconcile();
                        })));

        add(cards, ImbuedPowerHelpers.rejuvenate("101592"));

        add(cards, ImbuedPowerHelpers.respire("101611"));

        add(cards, CardBuilder.create("101705")
                .name("Second Sight")
                .type("Conviction")
                .gameAction(convictionAttachAction("101705", "Put Second Sight on Imbued"))
                .providedGameAction(GameActionDefinitionBuilder.create("101705:intercept")
                        .name("Second Sight: Burn for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Second Sight"))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReady().test(game, subject)
                                && !subject.isUsedInAction("101705")
                                && game.view().currentAction()
                                .map(a -> a.actingMinion())
                                .map(actor -> !isImbued().test(game, actor))
                                .orElse(false)
                                && canGainIntercept().test(game, subject))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.markUsedInAction("101705"));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create("101705:stealth")
                        .name("Second Sight: Burn for -1 Monster Intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept for monsters (Second Sight)",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(m -> !isImbued().test(game, m))
                                                .orElse(false)))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !subject.isUsedInAction("101705")
                                && isActingMinion().test(game, subject))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.markUsedInAction("101705"));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        })));

        add(cards, ImbuedPowersWave2.shame("101752"));

        add(cards, CardBuilder.create("101886")
                .name("Strike with Conviction")
                .type("Conviction")
                .gameAction(convictionAttachAction("101886", "Put Strike with Conviction on Imbued"))
                .providedGameAction(GameActionDefinitionBuilder.create("101886:combat")
                        .name("Strike with Conviction: Burn for +1 Strike Damage")
                        .combat(CombatEffectDefinition.builder("101886:combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101886:hand_bonus", 1, DamageType.NORMAL, false, false, false))
                                .build())
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentCombat()
                                .filter(c -> c.isCombatant(subject.id()))
                                .map(c -> game.getView(c.opposingMinionId(subject.id())))
                                .map(opp -> !isImbued().test(game, opp))
                                .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create("101886:bleed")
                        .name("Strike with Conviction: Bleed at +1")
                        .action(ActionDefinition.builder("101886:bleed")
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(
                                            card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    StandardGameActions.resolveBleedAction(game, action);
                                    game.reconcile();
                                }))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty())));

        add(cards, ImbuedPowersWave2.surge("101908"));

        add(cards, ImbuedPowerHelpers.vigilance("102120"));
    }
}
