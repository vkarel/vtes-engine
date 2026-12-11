package net.vekn.vtes.cards.library.imbued;

import java.util.Map;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.views.Attributes;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayConviction;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.convictionAttachAction;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.isReactWithConvictionCancelTarget;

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
        add(cards, CardBuilder.create("100007")
                        .name("Abjure")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("red"))));

        add(cards, CardBuilder.create("100322")
                        .name("Champion")
                        .type("Power")
                        .disciplines("def")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("def"))
                                .usable(allOf(isReady(), canPayConviction(2)))));

        add(cards, CardBuilder.create("100551")
                        .name("Discern")
                        .type("Power")
                        .disciplines("jud")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("jud"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100575")
                        .name("Donate")
                        .type("Power")
                        .disciplines("mar")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("mar"))
                                .usable(canPayConviction(1))));

        add(cards, CardBuilder.create("100764")
                        .name("Foresee")
                        .type("Power")
                        .disciplines("viz")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("viz"))
                                .usable(canPayConviction(1))));

        add(cards, CardBuilder.create("100919")
                        .name("Hide")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("100953")
                        .name("Illuminate")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .use()
                                .assignable(imbuedWith("inn"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100991")
                        .name("Inspire")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101492")
                        .name("Project")
                        .type("Power")
                        .disciplines("mar")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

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

        add(cards, CardBuilder.create("101592")
                        .name("Rejuvenate")
                        .type("Power")
                        .disciplines("def")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("def"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101611")
                        .name("Respire")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("red"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("red"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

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
                                                .flatMap(a -> a.actingMinion())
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

        add(cards, CardBuilder.create("101752")
                        .name("Shame")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("red"))
                                .usable(canPayConviction(2))));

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

        add(cards, CardBuilder.create("101908")
                        .name("Surge")
                        .type("Power")
                        .disciplines("ven")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("ven"))
                                .usable(canPayConviction(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("ven"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("102120")
                        .name("Vigilance")
                        .type("Power")
                        .disciplines("jud")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("jud"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("jud"))
                                .usable(allOf(isReady(), isLocked(), canPayConviction(1)))));
    }
}
