package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;
import static net.vekn.vtes.cards.StandardCardsActions.hasAttachedCardId;
import static net.vekn.vtes.cards.StandardCardsActions.add;

/**
 * Registry shard (Parts 9-12) for standard Action library cards.
 */
final class StandardCardsActionsPart3 {

        private StandardCardsActionsPart3() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart9(cards);
                registerPart10(cards);
                registerPart11(cards);
                registerPart12(cards);
        }

        private static void registerPart9(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101589")
                                .name("Reindoctrination")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101593")
                                .name("Release of the Shackled Soul")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101603")
                                .name("Renewed Vigor")
                                .type("Action")
                                .disciplines("obe for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101604")
                                .name("Repair the Undead Flesh")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101609")
                                .name("Resilient Mind")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101613")
                                .name("Restoration")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .ifPresent(m -> StandardGameActions
                                                                                                .gainBloodCapped(m,
                                                                                                                2))))
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .ifPresent(m -> StandardGameActions
                                                                                                .gainBloodCapped(m,
                                                                                                                3))))
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101615")
                                .name("Restructure")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101616")
                                .name("Resume the Coil")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(allOf(isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101617")
                                .name("Resurrection")
                                .type("Action")
                                .disciplines("obe val")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101618")
                                .name("Retain the Quick Blood")
                                .type("Action")
                                .disciplines("cel qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("cel", "qui"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("cel", "qui"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101621")
                                .name("Reunion Kamut")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101624")
                                .name("Revelation of Ecstasy")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101625")
                                .name("Revelation of the Sire")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile(), hasNotClan("Caitiff")))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101627")
                                .name("Revelations")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        PlayerView prey = action.actingPlayer()
                                                                                        .map(PlayerView::prey)
                                                                                        .filter(p -> !p.isOusted())
                                                                                        .orElse(null);
                                                                        if (prey == null) {
                                                                                return;
                                                                        }
                                                                        action.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.HAND)
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .controllerId()))
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.ASH_HEAP);
                                                                                                prey.reconcile();
                                                                                                game.reconcile();
                                                                                        });
                                                                }))
                                                .assignable(vampireWith("aus"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> {
                                                                        if (subject == null) {
                                                                                return false;
                                                                        }
                                                                        PlayerView prey = game.view()
                                                                                        .player(subject.controllerId())
                                                                                        .prey();
                                                                        return prey != null && !prey.isOusted()
                                                                                        && !prey.hand().isEmpty();
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                PlayerView prey = actionView.game().view()
                                                                                .player(actionView.controllerId())
                                                                                .prey();
                                                                if (prey == null || prey.isOusted()) {
                                                                        return false;
                                                                }
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.HAND
                                                                                                && prey.id().equals(v
                                                                                                                .controllerId()))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                }))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        PlayerView prey = action.actingPlayer()
                                                                                        .map(PlayerView::prey)
                                                                                        .filter(p -> !p.isOusted())
                                                                                        .orElse(null);
                                                                        View card = action.optionalId(
                                                                                        Attributes.SOURCE_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .orElse(null);
                                                                        if (prey != null && card != null) {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                prey.attachView(card);
                                                                                game.reconcile();
                                                                        }
                                                                }))
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(readyWithBlood(1)))
                                .providedGameAction(GameActionDefinitionBuilder.create("101627:burn")
                                                .name("Revelations: Burn Card")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.SOURCE_CARD)
                                                                                .or(() -> action.optionalId(
                                                                                                Attributes.TARGET_CARD))
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(card -> {
                                                                                        StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card);
                                                                                        game.reconcile();
                                                                                })))
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && isReadyAndUnlocked().test(game, subject))));

                add(cards, CardBuilder.create("101632")
                                .name("Rewilding")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveRewildingAction))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.stealLocationTargetValidator())
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        (game, subject) -> game != null && subject != null
                                                                                && existsViewMatching(allOf(
                                                                                                isLocationPermanent(),
                                                                                                (g, v) -> !subject
                                                                                                                .controllerId()
                                                                                                                .equals(v.controllerId())))
                                                                                                .test(game, subject)))));

                add(cards, CardBuilder.create("101634")
                                .name("Riddle Phantastique")
                                .type("Action")
                                .clan("Kiasyd")
                                .bloodCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Kiasyd"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101638")
                                .name("Rise of the Fallen")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isMinion(), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101641")
                                .name("Ritual Challenge")
                                .type("Action")
                                .clan("Gangrel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101652")
                                .name("Root of Vitality")
                                .type("Action")
                                .disciplines("vic")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("vic"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("vic"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101657")
                                .name("Rubicon")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101661")
                                .name("Rumble")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101664")
                                .name("Rutor's Hand")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Rutor's Hand [tha]")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveRutorsHand(
                                                                                                game, action, false)))
                                                .assignable(vampireWith("tha"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101664")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Rutor's Hand [THA]")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveRutorsHand(
                                                                                                game, action, true)))
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101664")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("101664:unlock")
                                                .name("Rutor's Hand: Lock to Unlock Vampire")
                                                .use()
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(
                                                                                provider.attachedToId().orElse(null))
                                                                && isReady().test(game, subject)
                                                                && isLocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.MINION_PHASE_ACTION
                                                                && subject.controllerId()
                                                                                .equals(game.view().activePlayerId()))
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                        av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                                        game.reconcile();
                                                })));

                add(cards, CardBuilder.create("101672")
                                .name("Sacrificial Lamb")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101680")
                                .name("Sanguine Instruction")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101688")
                                .name("Scarlet Lore")
                                .type("Action")
                                .disciplines("myt nec")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101690")
                                .name("SchreckNET")
                                .type("Action")
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101698")
                                .name("Scouting Mission")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("101700")
                                .name("Scrounging")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101713")
                                .name("Seeds of Corruption")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(2)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101716")
                                .name("Sense Death")
                                .type("Action")
                                .disciplines("val ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("val"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101720")
                                .name("Sense Vitality")
                                .type("Action")
                                .disciplines("val for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("val"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101721")
                                .name("Sensory Deprivation")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101722")
                                .name("Sensory Overload")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101731")
                                .name("Set's Curse")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101746")
                                .name("Shadow Twin")
                                .type("Action")
                                .disciplines("obt")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obt"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obt"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101739")
                                .name("Shadow of Taint")
                                .type("Action")
                                .disciplines("val dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("val"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101740")
                                .name("Shadow of the Beast")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101747")
                                .name("Shadowed Eyes")
                                .type("Action")
                                .disciplines("aus obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "obt"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "obt"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101755")
                                .name("Shared Nightmare")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101757")
                                .name("Shatter the Gate")
                                .type("Action")
                                .clan("Baali")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireOfClan("Baali"),
                                                        isInfernal(),
                                                        hasMinCapacity(9)))
                                                .usable(isReadyAndUnlocked())));
        }

        private static void registerPart10(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101759")
                                .name("Shattering")
                                .type("Action")
                                .disciplines("chi dem pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101761")
                                .name("Shattering Crescendo")
                                .type("Action")
                                .disciplines("mel pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101762")
                                .name("Sheepdog")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101763")
                                .name("Shell Break")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101765")
                                .name("Shepherd's Innocence")
                                .type("Action")
                                .disciplines("ani")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101772")
                                .name("Show of Force")
                                .type("Action")
                                .disciplines("pot pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true))
                                                .assignable(vampireWithAll("pot", "pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true))
                                                .assignable(vampireWithAllSuperior("pot", "pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102295")
                                .name("Shroud of Decay")
                                .type("Action")
                                .disciplines("obl")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveShroudOfDecayInferior))
                                                .assignable(vampireWith("obl"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveShroudOfDecaySuperior))
                                                .assignable(vampireWithSuperior("obl"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasPreySevenAshHeapCards()))));

                add(cards, CardBuilder.create("101777")
                                .name("Sibyl's Tongue")
                                .type("Action")
                                .clan("Malkavian antitribu")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Malkavian antitribu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101784")
                                .name("Siphon")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101787")
                                .name("Sires Command, Childer Inherit")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101788")
                                .name("Sixth Tradition: Destruction")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101789")
                                .name("Skaald")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireOfClan("Gangrel"),
                                                        isNonTitled(),
                                                        hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101796")
                                .name("Skullduggery")
                                .type("Action")
                                .disciplines("obf pre pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101801")
                                .name("Slaughtering the Herd")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveBleedAction))
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(2))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.targetMinion()
                                                                                                .ifPresent(target -> {
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        card.set(Attributes.ACTING_MINION,
                                                                                                                        action.actingMinionId());
                                                                                                        target.attachView(
                                                                                                                        card);
                                                                                                        game.reconcile();
                                                                                                }))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY, Region.TORPOR)
                                                                .candidates(av -> {
                                                                        PlayerView actorPlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        UUID predId = actorPlayer.predatorId();
                                                                        if (predId == null) {
                                                                                return List.of();
                                                                        }
                                                                        return av.game().views()
                                                                                        .filter(v -> predId.equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> anyOf(isReady(),
                                                                                                        inRegion(Region.TORPOR))
                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(
                                                        readyWithBlood(2),
                                                        (game, subject) -> {
                                                                        if (game == null || subject == null) {
                                                                                return false;
                                                                        }
                                                                        UUID predId = game.view()
                                                                                        .player(subject.controllerId())
                                                                                        .predatorId();
                                                                        return predId != null && game.views().anyMatch(
                                                                                        v -> predId.equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        v)
                                                                                                        && anyOf(isReady(),
                                                                                                                        inRegion(Region.TORPOR))
                                                                                                                        .test(game, v));
                                                                }))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("101801:burn_self")
                                                .name("Slaughtering the Herd: Burn 4 Blood to Burn")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(
                                                        inPhase(Phase.MINION),
                                                        isActivePlayer(),
                                                        isReady(),
                                                        canPayBlood(4)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                .map(subject.id()::equals)
                                                                                .orElse(false))
                                                .evaluate((game, av) -> av.subject().ifPresent(vampire -> {
                                                        StandardGameActions.payBlood(vampire, 4);
                                                        av.provider().ifPresent(card -> {
                                                                vampire.detachView(card);
                                                                card.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                        });
                                                        game.view().appendActionLogDetail(
                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                        .orElse(null),
                                                                        "burned 4 blood to burn Slaughtering the Herd");
                                                })))
                                .trigger(TriggerDefinitionBuilder.create("101801:burn_on_caster_leave_ready")
                                                .name("Slaughtering the Herd: Burn When Acting Vampire Leaves Ready")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(card -> {
                                                                        if (!card.isInPlay()) {
                                                                                return;
                                                                        }
                                                                        UUID leftId = context.subjectId();
                                                                        if (leftId != null
                                                                                        && card.optionalId(
                                                                                                        Attributes.ACTING_MINION)
                                                                                                        .map(leftId::equals)
                                                                                                        .orElse(false)) {
                                                                                card.optionalId(Attributes.ATTACHED_TO)
                                                                                                .filter(game::hasView)
                                                                                                .ifPresent(hostId -> game
                                                                                                                .getView(hostId)
                                                                                                                .detachView(card));
                                                                                card.burn(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        }
                                                                }))));

                add(cards, CardBuilder.create("101803")
                                .name("Sleep of Reason")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101806")
                                .name("Sleight of Hand")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101809")
                                .name("Smash and Grab")
                                .type("Action")
                                .disciplines("ani dem pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed((game, action) -> StandardGameActions
                                                                                .isTargetControlledByOtherPlayer(
                                                                                                game,
                                                                                                action,
                                                                                                Attributes.TARGET_CARD))
                                                                .resolveAction((game, action) -> action.targetCard()
                                                                                .filter(t -> t.isInPlay()
                                                                                                && !t.isContested()
                                                                                                && (isAlly().test(game, t)
                                                                                                                || t.optionalCard()
                                                                                                                                .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false)))
                                                                                .ifPresent(target -> {
                                                                                        int remaining = Math.max(
                                                                                                        0,
                                                                                                        target.optionalInteger(
                                                                                                                        Attributes.LIFE,
                                                                                                                        0) - 2);
                                                                                        target.set(Attributes.LIFE,
                                                                                                        remaining);
                                                                                        if (remaining <= 0) {
                                                                                                StandardGameActions
                                                                                                                .burnPermanentToAshHeap(
                                                                                                                                game,
                                                                                                                                target);
                                                                                        }
                                                                                })))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY, Region.IN_PLAY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ((isAlly().test(av.game(), v)
                                                                                                                && isReady().test(av.game(), v))
                                                                                                                || v.optionalCard()
                                                                                                                                .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false)))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && game.views()
                                                                                .anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ((isAlly().test(game, v)
                                                                                                                && isReady().test(game, v))
                                                                                                                || v.optionalCard()
                                                                                                                                .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false))))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.targetCard()
                                                                                .filter(t -> isLocationPermanent()
                                                                                                .test(game, t))
                                                                                .ifPresent(target -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                target))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.IN_PLAY)
                                                                .candidates(av -> {
                                                                        PlayerView actorPlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        UUID predId = actorPlayer.predatorId();
                                                                        UUID preyId = actorPlayer.preyId();
                                                                        return av.game().views()
                                                                                        .filter(v -> isLocationPermanent()
                                                                                                        .test(av.game(), v)
                                                                                                        && !actorPlayer.id()
                                                                                                                        .equals(v.controllerId())
                                                                                                        && (v.controllerId()
                                                                                                                        .equals(predId)
                                                                                                                        || v.controllerId()
                                                                                                                                        .equals(preyId)))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> {
                                                                        if (game == null || subject == null) {
                                                                                return false;
                                                                        }
                                                                        PlayerView actorPlayer = game.view()
                                                                                        .player(subject.controllerId());
                                                                        UUID predId = actorPlayer.predatorId();
                                                                        UUID preyId = actorPlayer.preyId();
                                                                        return game.views().anyMatch(
                                                                                        v -> isLocationPermanent()
                                                                                                        .test(game, v)
                                                                                                        && !actorPlayer.id()
                                                                                                                        .equals(v.controllerId())
                                                                                                        && (v.controllerId()
                                                                                                                        .equals(predId)
                                                                                                                        || v.controllerId()
                                                                                                                                        .equals(preyId)));
                                                                }))));

                add(cards, CardBuilder.create("101819")
                                .name("Social Charm")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101826")
                                .name("Song of Pan")
                                .type("Action")
                                .clan("Kiasyd")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Kiasyd"))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101828")
                                .name("Songs of the Distant Vitae")
                                .type("Action")
                                .disciplines("qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("qui"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("qui"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101830")
                                .name("Soul Decoration")
                                .type("Action")
                                .disciplines("obf vic")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("obf", "vic"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("obf", "vic"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101831")
                                .name("Soul Feasting")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101834")
                                .name("Soul Painting")
                                .type("Action")
                                .disciplines("aus pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "pre"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "pre"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101835")
                                .name("Soul Scan")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101833")
                                .name("Soul of the Earth")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101838")
                                .name("Sowing Dissension")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101844")
                                .name("Speed of Thought")
                                .type("Action")
                                .disciplines("cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("cel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("cel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101845")
                                .name("Spell of Life")
                                .type("Action")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101848")
                                .name("Spirit Marionette")
                                .type("Action")
                                .disciplines("obe dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102297")
                                .name("Split the Veil")
                                .type("Action")
                                .clan("Hecata")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        card.set(Attributes.COUNTERS,
                                                                                                        2);
                                                                                        game.reconcile();
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "entered play with 2 counters");
                                                                                })))
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102297:burn_counter")
                                                .name("Split the Veil: Burn 1 Counter")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                        inPhase(Phase.UNLOCK),
                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                        isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject instanceof PlayerView player
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && player.id().equals(provider.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                && !player.isUsedInRound("102297:2"))
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        PlayerView player = av.controller().as(PlayerView.class);
                                                        card.markUsedThisTurn();
                                                        if (!player.isUsedInRound("102297:1")) {
                                                                player.markUsedInRound("102297:1");
                                                        } else {
                                                                player.markUsedInRound("102297:2");
                                                        }
                                                        int remaining = Math.max(0,
                                                                        card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                        - 1);
                                                        card.set(Attributes.COUNTERS, remaining);
                                                        if (remaining == 0) {
                                                                card.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                                boolean hasTarget = player.ashHeap().stream()
                                                                                .anyMatch(v -> v.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(
                                                                                                                                                c))
                                                                                                .orElse(false));
                                                                if (hasTarget) {
                                                                        StandardGameActions.openFollowUpPrompt(
                                                                                        game,
                                                                                        StandardGameActions.SPLIT_THE_VEIL_RESURRECT,
                                                                                        player.id(),
                                                                                        player.id(),
                                                                                        null);
                                                                }
                                                        }
                                                }))));

                add(cards, CardBuilder.create("101865")
                                .name("Steal the Mind")
                                .type("Action")
                                .disciplines("myt dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101866")
                                .name("Stealing Years")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101895")
                                .name("Sudario Refraction")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101897")
                                .name("Summon History")
                                .type("Action")
                                .disciplines("tem")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101898")
                                .name("Summon Soul")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101900")
                                .name("Summon the Abyss")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obt"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obt"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101901")
                                .name("Summon the Serpent")
                                .type("Action")
                                .clan("Ministry")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101903")
                                .name("Sunrise Service")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101911")
                                .name("Suspension of Disbelief")
                                .type("Action")
                                .disciplines("chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101946")
                                .name("Tattoo Signal")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(isReadyAndUnlocked())));
        }

        private static void registerPart11(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101947")
                                .name("Taunt the Caged Beast")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101954")
                                .name("Temptation")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101964")
                                .name("Thanks for the Donation")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100030")
                                .name("The Ailing Spirit")
                                .type("Action")
                                .disciplines("obe dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100147")
                                .name("The Becoming")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100278")
                                .name("The Call")
                                .type("Action")
                                .disciplines("aus dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100633")
                                .name("The Embrace")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100665")
                                .name("The Eternal Mask")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100786")
                                .name("The Framing")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("102290")
                                .name("The Gate of Acheron")
                                .type("Action")
                                .clan("Hecata")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        card.set(Attributes.COUNTERS,
                                                                                                        1);
                                                                                        game.checkContest(card);
                                                                                        game.reconcile();
                                                                                })))
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable(isReadyAndUnlocked()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:unlock_counter")
                                                .name("The Gate of Acheron: Add 1 Counter")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                        isPlayer(),
                                                        inPhase(Phase.UNLOCK),
                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                        isActivePlayer(),
                                                        (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && activePlayer.id().equals(provider.controllerId()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        card.set(Attributes.COUNTERS,
                                                                                        card.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) + 1);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:resolve_unlock")
                                                .name("The Gate of Acheron: Remove Ash Heap Cards / Burn Pool")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                        isPlayer(),
                                                        inPhase(Phase.UNLOCK),
                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                        isActivePlayer(),
                                                        (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && activePlayer.id()
                                                                                .equals(game.view().player(
                                                                                                provider.controllerId())
                                                                                                .preyId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(0)
                                                                .max(av -> {
                                                                        PlayerView activePlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        int counters = av.provider()
                                                                                        .map(c -> c.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))
                                                                                        .orElse(0);
                                                                        int libAshCount = (int) av.game().views()
                                                                                        .filter(v -> activePlayer.id()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.OWNER)
                                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP
                                                                                                        && v.optionalCard()
                                                                                                                        .map(c -> !c.isCrypt())
                                                                                                                        .orElse(false))
                                                                                        .count();
                                                                        return Math.min(counters, libAshCount);
                                                                })
                                                                .split(
                                                                                av -> av.provider()
                                                                                                .map(c -> c.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0))
                                                                                                .orElse(0),
                                                                                "pool",
                                                                                "cards")
                                                                .unit("ash heap library cards to remove")
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView activePlayer = game.view().player(
                                                                                        actionView.controllerId());
                                                                        int counters = card.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                return;
                                                                        }
                                                                        card.markUsedThisTurn();
                                                                        int chosenRemove = actionView.optionalInteger(
                                                                                        Attributes.AMOUNT, 0);
                                                                        List<View> libraryAshHeap = new ArrayList<>(game
                                                                                        .views()
                                                                                        .filter(v -> activePlayer.id()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.OWNER)
                                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP
                                                                                                        && v.optionalCard()
                                                                                                                        .map(c -> !c.isCrypt())
                                                                                                                        .orElse(false))
                                                                                        .toList());
                                                                        int actualRemove = Math.min(
                                                                                        Math.max(0, chosenRemove),
                                                                                        Math.min(counters,
                                                                                                        libraryAshHeap.size()));
                                                                        for (int i = 0; i < actualRemove; i++) {
                                                                                int idx = ThreadLocalRandom.current()
                                                                                                .nextInt(libraryAshHeap
                                                                                                                .size());
                                                                                View chosen = libraryAshHeap
                                                                                                .remove(idx);
                                                                                chosen.moveTo(Region.REMOVED);
                                                                        }
                                                                        int poolToBurn = counters - actualRemove;
                                                                        if (poolToBurn > 0) {
                                                                                StandardGameActions.payPool(game,
                                                                                                activePlayer,
                                                                                                poolToBurn);
                                                                        }
                                                                        activePlayer.reconcile();
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:add_counter")
                                                .name("The Gate of Acheron: Add 1 Counter")
                                                .action(ActionDefinition.builder("102290:add_counter")
                                                                .baseStealth(1)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested())
                                                                                .ifPresent(card -> card.set(
                                                                                                Attributes.COUNTERS,
                                                                                                card.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0)
                                                                                                                + 1))))
                                                .assignable(allOf(vampireOfClan("Hecata"), hasMinCapacity(4)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && isReadyAndUnlocked().test(game, subject)))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:burn")
                                                .name("The Gate of Acheron: Burn")
                                                .action(ActionDefinition.builder("102290:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card.burn(
                                                                                                Region.ASH_HEAP))))
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("100894")
                                .name("The Haunting")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101263")
                                .name("The Name Forgotten")
                                .type("Action")
                                .disciplines("tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101371")
                                .name("The Path of the Scorched Heart")
                                .type("Action")
                                .clan("True Brujah")
                                .frenzyImmune()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("True Brujah"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102232")
                                .name("The Platinum Protocol")
                                .type("Action")
                                .disciplines("obf pre pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(vampireWithAll("obf", "pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(vampireWithAll("obf", "pro"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(vampireWithAll("pre", "pro"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(
                                                        vampireWithAll("obf", "pre", "pro"),
                                                        hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101422")
                                .name("The Portrait")
                                .type("Action")
                                .clan("Toreador")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Toreador"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101620")
                                .name("The Return to Innocence")
                                .type("Action")
                                .bloodCost(4)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(4))));

                add(cards, CardBuilder.create("101863")
                                .name("The Status Perfectus")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101902")
                                .name("The Summoning")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102024")
                                .name("The Trick of the Danya")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102181")
                                .name("The Wildebeest")
                                .type("Action")
                                .clan("Ahrimane")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ahrimane"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102193")
                                .name("The World's a Canvas")
                                .type("Action")
                                .disciplines("dom obf vic")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101971")
                                .name("Thin-Blooded Seer")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile(), hasMaxCapacity(2)))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101972")
                                .name("Thing")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                uncontrolledVampireTargetValidator(
                                                                                allOf(isVampire(), hasClan("Gangrel"))))
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        hasUncontrolledVampireMatching(allOf(isVampire(),
                                                                                hasClan("Gangrel")))))));

                add(cards, CardBuilder.create("101973")
                                .name("Third Tradition: Progeny")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                                                        isNonSterile()))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101977")
                                .name("Threading the Path of Orpheus")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101981")
                                .name("Thrones Crumble")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101984")
                                .name("Tier of Souls")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveTierOfSoulsAction(game, action,
                                                                                                false)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .preyMinionWithBloodOrLifeTargetValidator())
                                                .assignable(vampireWith("ani"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasPreyMinionWithBloodOrLife())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveTierOfSoulsAction(game, action,
                                                                                                true)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .preyMinionWithBloodOrLifeTargetValidator())
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasPreyMinionWithBloodOrLife(),
                                                        (game, subject) -> !StandardGameActions
                                                                                .hasAttachedCard(subject, "101984"))))
                                .providedGameAction(StandardGameActions.burnInPlayCardAction("101984")));

                add(cards, CardBuilder.create("101997")
                                .name("Total Insanity")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102007")
                                .name("Trainer")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102013")
                                .name("Travelers Obey the Tenets")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.MAGAJI))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102025")
                                .name("Triole's Revenge")
                                .type("Action")
                                .clan("Brujah")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Brujah"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("102045")
                                .name("Truth of Blood")
                                .type("Action")
                                .disciplines("aus qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "qui"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "qui"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102046")
                                .name("Tumnimos")
                                .type("Action")
                                .clan("Ravnos")
                                .capacity(2)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireOfClan("Ravnos"),
                                                        isNonSterile(),
                                                        hasMinCapacity(5)))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("102306")
                                .name("Umbrous Clutch")
                                .type("Action")
                                .disciplines("obl")
                                .combatEffect(CombatEffectDefinition.builder("102306:maneuver")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWith("obl"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "102306:maneuver")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWithSuperior("obl"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102056")
                                .name("Unburdening the Bestial Soul")
                                .type("Action")
                                .disciplines("obe ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102063")
                                .name("Under Siege")
                                .type("Action")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.actingPlayer()
                                                                                                .ifPresent(player -> {
                                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                                        player.id());
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        3);
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        player.attachView(
                                                                                                                        card);
                                                                                                        game.checkContest(
                                                                                                                        card);
                                                                                                        player.reconcile();
                                                                                                }))))
                                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102063:block")
                                                .name("Under Siege: Burn 1 Counter to Unlock and Block with +1 Intercept")
                                                .use()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(allOf(
                                                        isReady(),
                                                        hasActiveAction(),
                                                        inActionState(
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT),
                                                        hasImpulse(),
                                                        not(isActingPlayer()),
                                                        (game, subject) -> {
                                                                        if (game == null || subject == null) {
                                                                                return false;
                                                                        }
                                                                        net.vekn.vtes.views.ActionView action = game
                                                                                        .view().currentAction()
                                                                                        .orElse(null);
                                                                        if (action == null
                                                                                        || action.isUsedInAction(
                                                                                                        "102063")) {
                                                                                return false;
                                                                        }
                                                                        if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
                                                                                return action.blockingMinionId()
                                                                                                .map(subject.id()::equals)
                                                                                                .orElse(false);
                                                                        }
                                                                        UUID ctrlId = subject.controllerId();
                                                                        return !action.hasDeclinedBlocks(ctrlId)
                                                                                        && !action.hasAttemptedBlock(
                                                                                                        subject.id())
                                                                                        && !action.isBlockingForbidden(
                                                                                                        subject)
                                                                                        && (action.currentBlockingPlayerId()
                                                                                                        .map(ctrlId::equals)
                                                                                                        .orElse(false)
                                                                                                        || (action.isCrossTableBlockWindowOpen()
                                                                                                                        && !action.isNormalBlockingPlayer(
                                                                                                                                        ctrlId)));
                                                                }))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) >= 1)
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject()
                                                                .ifPresent(vamp -> game.view().currentAction()
                                                                                .ifPresent(action -> {
                                                                                        action.markUsedInAction(
                                                                                                        "102063");
                                                                                        int remaining = card
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0)
                                                                                                        - 1;
                                                                                        if (remaining <= 0) {
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                0);
                                                                                                StandardGameActions
                                                                                                                .burnPermanentToAshHeap(
                                                                                                                                game,
                                                                                                                                card);
                                                                                        } else {
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                remaining);
                                                                                        }
                                                                                        vamp.set(Attributes.LOCKED,
                                                                                                        false);
                                                                                        if (action.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS) {
                                                                                                action.declareBlockFromReaction(
                                                                                                                vamp);
                                                                                        }
                                                                                        action.set(Attributes.INTERCEPT,
                                                                                                        action.optionalInteger(
                                                                                                                        Attributes.INTERCEPT,
                                                                                                                        0)
                                                                                                                        + 1);
                                                                                        game.view().appendActionLogDetail(
                                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                        .orElse(null),
                                                                                                        "burned 1 counter from Under Siege (+1 intercept)");
                                                                                }))))));

                add(cards, CardBuilder.create("102067")
                                .name("Undue Influence")
                                .type("Action")
                                .disciplines("chi pre qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102076")
                                .name("Unleash Hell's Fury")
                                .type("Action")
                                .disciplines("dai")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(readyWithPool(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(readyWithPool(2))));

                add(cards, CardBuilder.create("102082")
                                .name("Unwholesome Bond")
                                .type("Action")
                                .disciplines("san")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("san"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("san"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102093")
                                .name("Vaticination")
                                .type("Action")
                                .clan("True Brujah")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("True Brujah"))
                                                .usable(isReadyAndUnlocked())));
        }

        private static void registerPart12(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102094")
                                .name("Vaulderie")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102112")
                                .name("Vermin Channel")
                                .type("Action")
                                .clan("Nosferatu antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu antitribu"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102118")
                                .name("Victim of Habit")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102122")
                                .name("Violation of Trust")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102125")
                                .name("Visionquest")
                                .type("Action")
                                .clan("Ahrimane")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ahrimane"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102135")
                                .name("Vulture's Buffet")
                                .type("Action")
                                .disciplines("spi obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("spi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("spi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102145")
                                .name("War Party")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102146")
                                .name("Warding the Beast")
                                .type("Action")
                                .disciplines("val pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("val"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102159")
                                .name("Waters of Duat")
                                .type("Action")
                                .clan("Ministry")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .putsVampireInPlay()
                                                                .resolveAction(StandardGameActions::resolveWatersOfDuat))
                                                .assignable(allOf(
                                                        vampireOfClan("Ministry"),
                                                        isNonSterile(),
                                                        hasMinCapacity(5)))
                                                .usable(readyWithBlood(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102160")
                                .name("Wave of Insanity")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102165")
                                .name("Web of Knives Recruit")
                                .type("Action")
                                .clan("Banu Haqim")
                                .capacity(3)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("102172")
                                .name("Well-Marked")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102175")
                                .name("Whispers from the Dead")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102182")
                                .name("Will of the Council")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102187")
                                .name("Wise Spider")
                                .type("Action")
                                .clan("Akunanse")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Akunanse"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102206")
                                .name("Zillah's Tears")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102209")
                                .name("Zip Line")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));
        }

}
