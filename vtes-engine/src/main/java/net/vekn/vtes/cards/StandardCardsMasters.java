package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Master library cards.
 */
final class StandardCardsMasters {

        private static int smilingJackPaidThisTurn(View provider) {
                int paid = 0;
                while (provider.isUsedThisTurn("paid_" + (paid + 1))) {
                        paid++;
                }
                return paid;
        }

        private StandardCardsMasters() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart1(cards);
                registerPart2(cards);
                registerPart3(cards);
                registerPart4(cards);
                registerPart5(cards);
                registerPart6(cards);
                registerPart7(cards);
                registerPart8(cards);
                registerPart9(cards);
                registerPart10(cards);
                registerPart11(cards);
                registerPart12(cards);
                registerPart13(cards);
                registerPart14(cards);
        }

        private static void registerPart1(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100009")
                                .name("Abombwe")
                                .type("Master")
                                .trifle()
                                .disciplineMasterEffects("abo")
                                .gameAction(StandardGameActions.disciplineMaster("abo")));

                add(cards, CardBuilder.create("100012")
                                .name("Absolution of the Diabolist")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasAnyTitle(Title.INNER_CIRCLE,
                                                                                                                Title.JUSTICAR)))))));

                add(cards, CardBuilder.create("100015")
                                .name("Academic Hunting Ground")
                                .type("Master")
                                .clan("Tremere")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Tremere", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100017")
                                .name("Achilles' Heel")
                                .type("Master")
                                .clan("Blood Brother")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Blood Brother")))))));

                add(cards, CardBuilder.create("100018")
                                .name("Aching Beauty")
                                .type("Master")
                                .clan("Toreador")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Toreador")))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.controlledVampireTargetValidator(
                                                                                allOf(isReady(), hasClan("Toreador"))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION))))));

                add(cards, CardBuilder.create("100019")
                                .name("Acquired Ventrue Assets")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("100025")
                                .name("Agent of Power")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100026")
                                .name("Aggressive Tactics")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100035")
                                .name("Al's Army Apparatus")
                                .type("Master")
                                .location()
                                .clan("Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("100037")
                                .name("Alamut")
                                .type("Master")
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("100041")
                                .name("Alvusia")
                                .type("Master")
                                .clan("Tremere")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Tremere")))))));

                add(cards, CardBuilder.create("100049")
                                .name("Amusement Park Hunting Ground")
                                .type("Master")
                                .clan("Brujah antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100050")
                                .name("Anachronism")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100054")
                                .name("Anarch Railroad")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.locationStealthUse(
                                                StandardGameActions.ANARCH_RAILROAD_STEALTH,
                                                "Anarch Railroad",
                                                hasSect(Sect.ANARCH),
                                                false)));

                add(cards, CardBuilder.create("100055")
                                .name("Anarch Revolt")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100055:unlock_burn")
                                                .name("Anarch Revolt: Burn 1 Pool")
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
                                                                && !controlsMinionMatching(
                                                                                allOf(isReady(), hasSect(Sect.ANARCH)))
                                                                                .test(game, activePlayer))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        StandardGameActions.payPool(game, actionView
                                                                                        .controller()
                                                                                        .as(PlayerView.class), 1);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100055:burn")
                                                .name("Anarch Revolt: Burn")
                                                .political(ReferendumDefinition.builder("100055:burn")
                                                                .resolvePassed((game, referendum) -> referendum
                                                                                .sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                card)))
                                                                .build())
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("100058")
                                .name("Anarch Troublemaker")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100058:lock_vampires")
                                                .name("Anarch Troublemaker: Give Control & Lock Vampires")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.view().phase() == Phase.UNLOCK
                                                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                && isActivePlayer().test(game, subject)
                                                                && Optional.ofNullable(
                                                                                game.view().player(subject.id()).prey())
                                                                                .filter(prey -> !prey.isOusted())
                                                                                .isPresent())
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        PlayerView prey = av.game().view().player(av.controllerId())
                                                                        .prey();
                                                        if (prey == null || prey.isOusted()) {
                                                                return false;
                                                        }
                                                        String[] parts = valueStr.split(",");
                                                        if (parts.length < 1 || parts.length > 2) {
                                                                return false;
                                                        }
                                                        java.util.Set<UUID> seen = new java.util.HashSet<>();
                                                        for (String part : parts) {
                                                                try {
                                                                        UUID targetId = UUID.fromString(part.trim());
                                                                        if (!seen.add(targetId)) {
                                                                                return false;
                                                                        }
                                                                        boolean valid = av.game().views()
                                                                                        .filter(v -> targetId
                                                                                                        .equals(v.id()))
                                                                                        .findFirst()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> !v.optionalBoolean(
                                                                                                        Attributes.LOCKED,
                                                                                                        false))
                                                                                        .isPresent();
                                                                        if (!valid) {
                                                                                return false;
                                                                        }
                                                                } catch (IllegalArgumentException e) {
                                                                        return false;
                                                                }
                                                        }
                                                        return true;
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(card.controllerId());
                                                                        PlayerView prey = ctrl.prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return;
                                                                        }
                                                                        String raw = actionView.optionalString(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .orElse("");
                                                                        for (String part : raw.split(",")) {
                                                                                if (!part.isBlank()) {
                                                                                        UUID targetId = UUID.fromString(
                                                                                                        part.trim());
                                                                                        game.views()
                                                                                                        .filter(v -> targetId
                                                                                                                        .equals(v.id()))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(v -> v
                                                                                                                        .set(Attributes.LOCKED,
                                                                                                                                        true));
                                                                                }
                                                                        }
                                                                        card.set(Attributes.CONTROLLER, prey.id());
                                                                        card.revokeProvidedGameActions();
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100058:burn_equipment")
                                                .name("Anarch Troublemaker: Give Control & Burn Equipment")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.view().phase() == Phase.UNLOCK
                                                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                && isActivePlayer().test(game, subject)
                                                                && Optional.ofNullable(
                                                                                game.view().player(subject.id()).prey())
                                                                                .filter(prey -> !prey.isOusted())
                                                                                .filter(prey -> game.views().anyMatch(
                                                                                                eq -> eq.isInPlay()
                                                                                                                && eq.optionalCard()
                                                                                                                                .map(c -> "Equipment"
                                                                                                                                                .equals(c.get(Card.TYPE)))
                                                                                                                                .orElse(false)
                                                                                                                && eq.attachedTo()
                                                                                                                                .map(host -> prey
                                                                                                                                                .id()
                                                                                                                                                .equals(
                                                                                                                                                                host.optionalId(Attributes.CONTROLLER)
                                                                                                                                                                                .orElse(null)))
                                                                                                                                .orElse(false)))
                                                                                .isPresent())
                                                .argumentValidator(Attributes.TARGET_CARD, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        PlayerView prey = av.game().view().player(av.controllerId())
                                                                        .prey();
                                                        if (prey == null || prey.isOusted()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID eqId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> eqId.equals(v.id())
                                                                                                && v.isInPlay())
                                                                                .findFirst()
                                                                                .filter(eq -> eq.optionalCard()
                                                                                                .map(c -> "Equipment"
                                                                                                                .equals(c.get(Card.TYPE)))
                                                                                                .orElse(false))
                                                                                .filter(eq -> eq.attachedTo()
                                                                                                .map(host -> prey.id()
                                                                                                                .equals(
                                                                                                                                host.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(card.controllerId());
                                                                        PlayerView prey = ctrl.prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return;
                                                                        }
                                                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(eq -> eq.burn(
                                                                                                        Region.ASH_HEAP));
                                                                        card.set(Attributes.CONTROLLER, prey.id());
                                                                        card.revokeProvidedGameActions();
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100061")
                                .name("Ancestor Spirit")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100067")
                                .name("Angel of Berlin")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(controlsMinionMatching(allOf(isReady(), isImbued())))));

                add(cards, CardBuilder.create("100070")
                                .name("Animalism")
                                .type("Master")
                                .disciplineMasterEffects("ani")
                                .gameAction(StandardGameActions.disciplineMaster("ani")));

                add(cards, CardBuilder.create("100073")
                                .name("Antediluvian Awakening")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100081")
                                .name("Arcane Library")
                                .type("Master")
                                .clan("Tremere")
                                .poolCost(2)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Tremere")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100081:use")
                                                .name("Arcane Library: Put Blood on Uncontrolled Tremere")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.INFLUENCE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && provider.controllerId().equals(player.id())
                                                                && existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                hasClan("Tremere"),
                                                                                inRegion(Region.UNCONTROLLED),
                                                                                (g, v) -> player.id().equals(
                                                                                                v.controllerId())))
                                                                                .test(game, subject))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.uncontrolledVampireTargetValidator(
                                                                                hasClan("Tremere")))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        StandardGameActions.gainBloodCapped(target, 1);
                                                                }))));

                add(cards, CardBuilder.create("100082")
                                .name("Arcanum Chapterhouse, Alexandria")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100085")
                                .name("Archon Investigation")
                                .type("Master")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(allOf(canPayPool(3), (game, subject) -> {
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        return action != null
                                                                        && action.actionKind() == ActionKind.BLEED
                                                                        && action.state() == net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED
                                                                        && subject != null
                                                                        && subject.id().equals(action.targetPlayerId()
                                                                                        .orElse(null))
                                                                        && action.bleedAmount() >= 4;
                                                }))
                                                .evaluate((game, av) -> game.view().currentAction()
                                                                .ifPresent(action -> {
                                                                        game.queue().push(Events.changeMinionRegion(
                                                                                        action.actingMinionId(),
                                                                                        Region.ASH_HEAP,
                                                                                        net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                        action.failAction();
                                                                }))));

                add(cards, CardBuilder.create("100095")
                                .name("Art Museum")
                                .type("Master")
                                .clan("Toreador")
                                .poolCost(2)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Toreador")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100095:use")
                                                .name("Art Museum: Put Blood on Uncontrolled Toreador")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.INFLUENCE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && provider.controllerId().equals(player.id())
                                                                && existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                hasClan("Toreador"),
                                                                                inRegion(Region.UNCONTROLLED),
                                                                                (g, v) -> player.id().equals(
                                                                                                v.controllerId())))
                                                                                .test(game, subject))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.uncontrolledVampireTargetValidator(
                                                                                hasClan("Toreador")))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        StandardGameActions.gainBloodCapped(target, 1);
                                                                }))));

                add(cards, CardBuilder.create("100101")
                                .name("Artistically Inept")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("100104")
                                .name("Ascendance")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        player.set(Attributes.POOL, player.pool() + 1);
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("100106")
                                .name("Ashur Tablets")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100108")
                                .name("Asylum Hunting Ground")
                                .type("Master")
                                .clan("Malkavian")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100114")
                                .name("Auspex")
                                .type("Master")
                                .disciplineMasterEffects("aus")
                                .gameAction(StandardGameActions.disciplineMaster("aus")));

                add(cards, CardBuilder.create("100120")
                                .name("Aye")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100126")
                                .name("Backways")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Gangrel")
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2, controlsMinionMatching(allOf(isReady(), hasClan("Gangrel")))))
                                .providedGameAction(StandardGameActions.locationStealthUse(
                                                StandardGameActions.BACKWAYS_STEALTH,
                                                "Backways",
                                                hasClan("Gangrel"),
                                                true)));

                add(cards, CardBuilder.create("100136")
                                .name("Base Hunting Ground")
                                .type("Master")
                                .clan("Osebo")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Osebo", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100140")
                                .name("Bastille Opera House")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100141")
                                .name("Battle Frenzy")
                                .type("Master")
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(controlsMinionMatching(allOf(isReady(), hasClan("Osebo"))))));

                add(cards, CardBuilder.create("100143")
                                .name("Bay and Howl")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Gangrel antitribu")))))));

                add(cards, CardBuilder.create("100154")
                                .name("Bestial Visage")
                                .type("Master")
                                .attributeEffect(Attributes.STEALTH, -1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                hasClan("Gangrel antitribu"),
                                                                                anyOf(isReady(), isInTorpor())))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(
                                                                                allOf(isVampire(), hasClan(
                                                                                                "Gangrel antitribu"),
                                                                                                anyOf(isReady(), isInTorpor()))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION))))));

                add(cards, CardBuilder.create("100156")
                                .name("Betrayer")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102287")
                                .name("Biotech Company Hunting Ground")
                                .type("Master")
                                .clan("Hecata")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Hecata", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100165")
                                .name("Black Forest Base")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                hasSect(Sect.SABBAT)))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100165:pol")
                                                .name("Black Forest Base: Call Referendum (+2 Pool)")
                                                .political(ReferendumDefinition.builder("100165:pol")
                                                                .resolvePassed((game, ref) -> ref.callingPlayer()
                                                                                .ifPresent(p -> p.set(Attributes.POOL,
                                                                                                p.pool() + 2))))
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn("100165:pol"))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(bfb -> bfb.markUsedThisTurn("100165:pol"))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100165:burn")
                                                .name("Black Forest Base: Burn Location (Changeling)")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(bfb -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                bfb))))
                                                .assignable(allOf(
                                                                isAlly(),
                                                                (game, subject) -> subject != null
                                                                                && subject.optionalCard()
                                                                                                .map(c -> "Changeling"
                                                                                                                .equalsIgnoreCase(
                                                                                                                                c.get(Card.SUBTYPE)))
                                                                                                .orElse(false)))
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isAlly().test(game, subject)
                                                                && subject.optionalCard()
                                                                                .map(c -> "Changeling".equalsIgnoreCase(
                                                                                                c.get(Card.SUBTYPE)))
                                                                                .orElse(false))));

                add(cards, CardBuilder.create("102351")
                                .name("Black Market Cache")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ravnos")))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.LIBRARY)
                                                                .selections(0, 3)
                                                                .candidates(av -> {
                                                                        if (!(av.controller() instanceof PlayerView player)) {
                                                                                return List.of();
                                                                        }
                                                                        return player.library().stream()
                                                                                        .filter(c -> c.optionalCard()
                                                                                                        .map(card -> "Equipment"
                                                                                                                        .equals(card.get(
                                                                                                                                        Card.TYPE))
                                                                                                                        && !card.isUnique())
                                                                                                        .orElse(false))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(cache -> {
                                                        PlayerView player = av.controller().as(PlayerView.class);
                                                        cache.set(Attributes.CONTROLLER, player.id());
                                                        cache.moveTo(Region.IN_PLAY);
                                                        player.attachView(cache);
                                                        game.checkContest(cache);
                                                        String raw = av.optionalString(Attributes.TARGET_CARD)
                                                                        .orElse("");
                                                        int cachedCount = 0;
                                                        if (!raw.isBlank()) {
                                                                for (String token : raw.split(",")) {
                                                                        String trimmed = token.trim();
                                                                        if (trimmed.isEmpty()) {
                                                                                continue;
                                                                        }
                                                                        UUID id = UUID.fromString(trimmed);
                                                                        if (game.hasView(id)) {
                                                                                View equip = game.getView(id);
                                                                                equip.moveTo(Region.REMOVED);
                                                                                cache.attachView(equip);
                                                                                cachedCount++;
                                                                        }
                                                                }
                                                        }
                                                        player.reconcile();
                                                        player.shuffle(player.library());
                                                        cache.reconcile();
                                                        if (cachedCount == 0 || cache.attachedViews().isEmpty()) {
                                                                StandardGameActions.burnPermanentToAshHeap(game, cache);
                                                        }
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102351:draw")
                                                .name("Black Market Cache: Draw Cached Equipment (or Library)")
                                                .use()
                                                .replacementDraw()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (!(subject instanceof PlayerView player)
                                                                        || provider == null) {
                                                                return false;
                                                        }
                                                        return provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && player.id().equals(provider.controllerId())
                                                                        && !provider.attachedViews().isEmpty();
                                                })
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .selections(0, 1)
                                                                .candidates(av -> av.provider()
                                                                                .map(cache -> cache.attachedViews()
                                                                                                .stream()
                                                                                                .map(View::id)
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        PlayerView player = av.controller().as(PlayerView.class);
                                                        View cache = av.provider().orElse(null);
                                                        Optional<UUID> chosenOpt = av
                                                                        .optionalId(Attributes.TARGET_CARD);
                                                        if (chosenOpt.isPresent() && game.hasView(chosenOpt.get())) {
                                                                View equip = game.getView(chosenOpt.get());
                                                                if (cache != null) {
                                                                        cache.detachView(equip);
                                                                }
                                                                equip.set(Attributes.ATTACHED_TO, (String) null);
                                                                equip.set(Attributes.INDEX, player.hand().size());
                                                                equip.moveTo(Region.HAND);
                                                                if (cache != null) {
                                                                        cache.reconcile();
                                                                        if (cache.attachedViews().isEmpty()) {
                                                                                StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                cache);
                                                                        }
                                                                }
                                                                player.reconcile();
                                                        } else if (!player.library().isEmpty()) {
                                                                View top = player.library().getFirst();
                                                                top.set(Attributes.INDEX, player.hand().size());
                                                                top.moveTo(Region.HAND);
                                                                player.reconcile();
                                                        }
                                                })));
        }

        private static void registerPart2(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100178")
                                .name("Bleeding the Vine")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100181")
                                .name("Blessed Resilience")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100184")
                                .name("Blessing of the Beast")
                                .type("Master")
                                .clan("Ahrimane")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ahrimane")))))));

                add(cards, CardBuilder.create("100186")
                                .name("Blessings of the Loa")
                                .type("Master")
                                .clan("Samedi")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Samedi")))))));

                add(cards, CardBuilder.create("100188")
                                .name("Blind Spot")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100196")
                                .name("Blood Buff")
                                .type("Master")
                                .trifle()
                                .clan("Blood Brother")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Blood Brother")))))));

                add(cards, CardBuilder.create("100199")
                                .name("Blood Doll")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isVampire(), isReady()))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.controlledVampireTargetValidator(
                                                                                isReady()))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION)))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100199:blood_to_pool")
                                                .name("Blood Doll: Move 1 Blood to Pool")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        actionView.subject().ifPresent(host -> {
                                                                                StandardGameActions.payBlood(host, 1);
                                                                                if (host.controller() instanceof PlayerView ctrl) {
                                                                                        ctrl.set(Attributes.POOL, ctrl
                                                                                                        .pool() + 1);
                                                                                }
                                                                        });
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100199:pool_to_blood")
                                                .name("Blood Doll: Move 1 Pool to Blood")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && subject.controller() instanceof PlayerView ctrl
                                                                && ctrl.pool() >= 1
                                                                && subject.optionalInteger(Attributes.BLOOD,
                                                                                0) < subject
                                                                                                .optionalInteger(
                                                                                                                Attributes.CAPACITY,
                                                                                                                0))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        actionView.subject().ifPresent(host -> {
                                                                                if (host.controller() instanceof PlayerView ctrl
                                                                                                && ctrl.pool() >= 1) {
                                                                                        StandardGameActions.payPool(
                                                                                                        game, ctrl, 1);
                                                                                        StandardGameActions
                                                                                                        .gainBloodCapped(
                                                                                                                        host,
                                                                                                                        1);
                                                                                }
                                                                        });
                                                                }))));

                add(cards, CardBuilder.create("100207")
                                .name("Blood Puppy")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100216")
                                .name("Blood Turnip")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.ANARCH)))))));

                add(cards, CardBuilder.create("100221")
                                .name("Blooding by the Code")
                                .type("Master")
                                .clan("Salubri antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Salubri antitribu")))))));

                add(cards, CardBuilder.create("100242")
                                .name("Bounty")
                                .type("Master")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100245")
                                .name("Brainwash")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100247")
                                .name("Bravo")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster()));

                add(cards, CardBuilder.create("100258")
                                .name("Brothers Grimm")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100260")
                                .name("Brujah Debate")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("100261")
                                .name("Brujah Frenzy")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("100268")
                                .name("Burden the Mind")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100269")
                                .name("Bureaucratic Overload")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102311")
                                .name("Burial Site Hunting Ground")
                                .type("Master")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.huntingGroundPlay(
                                                2,
                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                hasPath("Death and the Soul")))))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100275")
                                .name("Cadet")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100277")
                                .name("Cairo Int'l Airport")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("102269")
                                .name("Camarilla Conclave")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasAnyTitle(Title.INNER_CIRCLE,
                                                                                                                Title.JUSTICAR)))))));

                add(cards, CardBuilder.create("100288")
                                .name("Campground Hunting Ground")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100292")
                                .name("Capitalist")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

                add(cards, CardBuilder.create("102298")
                                .name("Cappadocian Crypt")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Hecata")
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))))));

                add(cards, CardBuilder.create("100297")
                                .name("Carfax Abbey")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2,
                                                controlsMinionMatching(
                                                                allOf(isReady(), isVampire(), hasSect(Sect.ANARCH)))))
                                .providedGameAction(StandardGameActions.carfaxAbbeyGainBlood()));

                add(cards, CardBuilder.create("100299")
                                .name("Carnivale")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100302")
                                .name("Carthage Remembered")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("100303")
                                .name("Carver's Meat Packing and Storage")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("100303:add_blood")
                                                .name("Carver's Meat Packing: Add X Blood")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.MASTER),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && player.id().equals(provider.controllerId())
                                                                && game.views().anyMatch(v -> v.optionalInteger(
                                                                                Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                && game.views().anyMatch(v -> player.id().equals(
                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                && isVampire().test(game, v)))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> {
                                                                        Game g = av.game();
                                                                        UUID ctrlId = av.controllerId();
                                                                        return g.views()
                                                                                        .filter(v -> ctrlId.equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && isVampire().test(
                                                                                                                        g,
                                                                                                                        v))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        int hostageVamps = (int) game.views()
                                                                                        .filter(v -> v.optionalInteger(
                                                                                                        Attributes.HOSTAGE_COUNTERS,
                                                                                                        0) > 0)
                                                                                        .count();
                                                                        if (hostageVamps <= 0
                                                                                        || provider.optionalBoolean(
                                                                                                        Attributes.LOCKED,
                                                                                                        false)) {
                                                                                return;
                                                                        }
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        StandardGameActions.gainBloodCapped(target,
                                                                                        hostageVamps);
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100303:burn_hostage")
                                                .name("Carver's Meat Packing: Burn 2 Blood to Clear Hostage Counters")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isReady(),
                                                                canPayBlood(2),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && game.views().anyMatch(v -> v.optionalInteger(
                                                                                Attributes.HOSTAGE_COUNTERS, 0) > 0))
                                                .variableBloodCost((game, av) -> 2)
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.TORPOR)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalInteger(
                                                                                                Attributes.HOSTAGE_COUNTERS,
                                                                                                0) > 0)
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, actionView) -> {
                                                        actionView.subject().ifPresent(
                                                                        s -> StandardGameActions.payBlood(s, 2));
                                                        View target = game.getView(actionView
                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                        target.set(Attributes.HOSTAGE_COUNTERS, (String) null);
                                                        game.reconcile();
                                                }))
                                .trigger(TriggerDefinitionBuilder.create("100303:hostage_on_torpor")
                                                .name("Carver's Meat Packing: Place Hostage Counter")
                                                .onMinionEnterTorpor()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> {
                                                        UUID minionId = context.subjectId();
                                                        if (minionId == null || !game.hasView(minionId)) {
                                                                return;
                                                        }
                                                        View minion = game.getView(minionId);
                                                        if (isVampire().test(game, minion)
                                                                        && minion.integerValue(Attributes.CAPACITY, 0)
                                                                                        .value() <= 3) {
                                                                minion.set(Attributes.HOSTAGE_COUNTERS,
                                                                                minion.optionalInteger(
                                                                                                Attributes.HOSTAGE_COUNTERS,
                                                                                                0) + 1);
                                                        }
                                                }))
                                .trigger(TriggerDefinitionBuilder.create("100303:clear_hostages")
                                                .name("Carver's Meat Packing: Clear Hostage Counters")
                                                .onCardLeavePlay()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> game.views()
                                                                .filter(v -> v.optionalInteger(
                                                                                Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                .forEach(v -> v.set(Attributes.HOSTAGE_COUNTERS,
                                                                                (String) null)))));

                add(cards, CardBuilder.create("100310")
                                .name("Cavalier")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster()));

                add(cards, CardBuilder.create("100311")
                                .name("Cave of Apples")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(3),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("100312")
                                .name("Celerity")
                                .type("Master")
                                .disciplineMasterEffects("cel")
                                .gameAction(StandardGameActions.disciplineMaster("cel")));

                add(cards, CardBuilder.create("100314")
                                .name("Census Taker")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100315")
                                .name("Centralized Background Check")
                                .type("Master")
                                .unique()
                                .location()
                                .costModifier(StandardGameActions.centralizedBackgroundCheckCostModifier())
                                .gameAction(StandardGameActions.locationPlay(0, null)));

                add(cards, CardBuilder.create("100326")
                                .name("Chanjelin Ward")
                                .type("Master")
                                .clan("Kiasyd")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Kiasyd")))))));

                add(cards, CardBuilder.create("100327")
                                .name("Channel 10")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.channel10Intercept()));

                add(cards, CardBuilder.create("100329")
                                .name("Chantry")
                                .type("Master")
                                .clan("Tremere")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Tremere")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100329:use")
                                                .name("Chantry: Rescue Tremere from Torpor")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                isActivePlayer(),
                                                                existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                hasClan("Tremere"),
                                                                                inRegion(Region.TORPOR))),
                                                                anyOf(
                                                                                canPayPool(1),
                                                                                controlsMinionMatching(allOf(
                                                                                                isReady(),
                                                                                                hasClan("Tremere"),
                                                                                                canPayBlood(1))))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(
                                                                                allOf(isVampire(), hasClan("Tremere"),
                                                                                                inRegion(Region.TORPOR))))
                                                .evaluate((game, actionView) -> {
                                                        actionView.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                        Optional.ofNullable(actionView.controller())
                                                                        .filter(PlayerView.class::isInstance)
                                                                        .map(PlayerView.class::cast)
                                                                        .ifPresent(player -> {
                                                                                if (player.pool() >= 1) {
                                                                                        StandardGameActions.payPool(
                                                                                                        game, player,
                                                                                                        1);
                                                                                } else {
                                                                                        player.controlledPermanents()
                                                                                                        .stream()
                                                                                                        .filter(m -> isReady()
                                                                                                                        .test(game, m)
                                                                                                                        && hasClan("Tremere")
                                                                                                                                        .test(game, m)
                                                                                                                        && canPayBlood(1)
                                                                                                                                        .test(game, m))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(m -> StandardGameActions
                                                                                                                        .payBlood(m, 1));
                                                                                }
                                                                        });
                                                        View target = game.getView(actionView
                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                        target.moveTo(Region.READY);
                                                        target.optionalId(Attributes.CONTROLLER)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .filter(PlayerView.class::isInstance)
                                                                        .map(PlayerView.class::cast)
                                                                        .ifPresent(PlayerView::reconcile);
                                                })));

                add(cards, CardBuilder.create("100332")
                                .name("Charisma")
                                .type("Master")
                                .unique()
                                .costModifier(StandardGameActions.charismaCostModifier())
                                .gameAction(StandardGameActions.charismaPlay()));

                add(cards, CardBuilder.create("100339")
                                .name("Children of Osiris")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100342")
                                .name("Chimerstry")
                                .type("Master")
                                .disciplineMasterEffects("chi")
                                .gameAction(StandardGameActions.disciplineMaster("chi")));
        }

        private static void registerPart3(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100347")
                                .name("Church of the Order of St. Blaise")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.SABBAT)))))));

                add(cards, CardBuilder.create("100351")
                                .name("City Gangrel Connections")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Gangrel antitribu")
                                .attributeEffect(Attributes.VOTES, 1)
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Gangrel antitribu"))))));

                add(cards, CardBuilder.create("100366")
                                .name("Club Illusion")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("100366:bleed")
                                                .name("Club Illusion: Burn 1 Blood for +1 Bleed")
                                                .modifier(ActionEffectDefinition.modifier()
                                                                .delta(Attributes.BLEED_AMOUNT, 1,
                                                                                "+1 bleed from Club Illusion"))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(
                                                                isActingMinion(),
                                                                isBleedAction(),
                                                                inActionState(
                                                                                net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS),
                                                                hasNoBlockingMinion(),
                                                                canPayBlood(1)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && game.view().currentAction()
                                                                                .map(a -> !a.isUsedInAction("100366"))
                                                                                .orElse(false))
                                                .evaluate((game, av) -> {
                                                        av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                                        game.view().currentAction()
                                                                        .ifPresent(a -> a.markUsedInAction("100366"));
                                                })));

                add(cards, CardBuilder.create("100367")
                                .name("Club Zombie")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(4)
                                .gameAction(StandardGameActions.locationPlay(4, null))
                                .providedGameAction(StandardGameActions.clubZombieIntercept())
                                .providedGameAction(StandardGameActions.clubZombieGainBlood()));

                add(cards, CardBuilder.create("100372")
                                .name("Code of Samiel")
                                .type("Master")
                                .clan("Salubri antitribu")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Salubri antitribu")))))));

                add(cards, CardBuilder.create("100383")
                                .name("Command Performance")
                                .type("Master")
                                .clan("Daughter of Cacophony")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Daughter of Cacophony")))))));

                add(cards, CardBuilder.create("100385")
                                .name("Communal Haven: Cathedral")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100386")
                                .name("Communal Haven: Temple")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1,
                                                (g, s) -> s instanceof PlayerView p
                                                                && StandardGameActions.countControlledCardsInPlay(
                                                                                g, p.id(),
                                                                                StandardGameActions.CARD_COMMUNAL_HAVEN_TEMPLE) == 0)));

                add(cards, CardBuilder.create("100402")
                                .name("Conductor")
                                .type("Master")
                                .clan("Daughter of Cacophony")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Daughter of Cacophony")))))));

                add(cards, CardBuilder.create("100407")
                                .name("Conniver")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

                add(cards, CardBuilder.create("100419")
                                .name("Contingency Planning")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100420")
                                .name("Contract")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100421")
                                .name("Convergence")
                                .type("Master")
                                .clan("Pander")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Pander")))))));

                add(cards, CardBuilder.create("100424")
                                .name("Coroner's Contact")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100425")
                                .name("Corporal Reservoir")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100426")
                                .name("Corporate Hunting Ground")
                                .type("Master")
                                .clan("Ventrue antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100438")
                                .name("Cracking the Wall")
                                .type("Master")
                                .clan("Malkavian antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Malkavian antitribu")))))));

                add(cards, CardBuilder.create("100442")
                                .name("Creep Show")
                                .type("Master")
                                .trifle()
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, true, true)));

                add(cards, CardBuilder.create("100444")
                                .name("Creepshow Casino")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.creepshowCasinoStealth()));

                add(cards, CardBuilder.create("100445")
                                .name("Crematorium")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Harbinger of Skulls")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1,
                                                controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Harbinger of Skulls")))))
                                .providedGameAction(StandardGameActions.crematoriumBurnVampire()));

                add(cards, CardBuilder.create("100480")
                                .name("Cultivated Blood Shortage")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100482")
                                .name("Curmudgeon")
                                .type("Master")
                                .trifle()
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, true, false))
                                .providedGameAction(StandardGameActions.curmudgeonChooseTarget()));

                add(cards, CardBuilder.create("100483")
                                .name("Curse of Nitocris")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102313")
                                .name("Cursed Abattoir")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                hasPath("Death and the Soul")))))
                                .providedGameAction(StandardGameActions.cursedAbattoirBleed())
                                .trigger(TriggerDefinitionBuilder.create("102313:zombie_burned")
                                                .name("Cursed Abattoir: Gain Counter on Zombie Burn")
                                                .onCardBurned()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(abattoir -> {
                                                                        UUID burnedId = context.subjectId();
                                                                        UUID prevCtrl = context.previousControllerId()
                                                                                        .orElse(null);
                                                                        if (burnedId == null || !game.hasView(burnedId)
                                                                                        || !abattoir.controllerId()
                                                                                                        .equals(prevCtrl)) {
                                                                                return;
                                                                        }
                                                                        boolean isZombie = game.getView(burnedId)
                                                                                        .optionalCard()
                                                                                        .map(c -> "Zombie"
                                                                                                        .equalsIgnoreCase(
                                                                                                                        c.get(Card.SUBTYPE)))
                                                                                        .orElse(false);
                                                                        if (isZombie) {
                                                                                abattoir.set(Attributes.COUNTERS,
                                                                                                abattoir.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) + 1);
                                                                        }
                                                                }))));

                add(cards, CardBuilder.create("100485")
                                .name("Dabbler")
                                .type("Master")
                                .trifle()
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

                add(cards, CardBuilder.create("100491")
                                .name("Danse Macabre")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100493")
                                .name("Dark Influences")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("102299")
                                .name("Dead Pool")
                                .type("Master")
                                .unique()
                                .clan("Lasombra")
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(allOf(isReady(), hasClan("Lasombra")))))
                                .trigger(TriggerDefinitionBuilder.create("102299:vampire_leave_ready")
                                                .name("Dead Pool: Add 1 Counter When Opposing Vampire Leaves Ready in Combat")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> {
                                                        UUID leavingId = context.subjectId();
                                                        if (leavingId == null || !game.hasView(leavingId)) {
                                                                return;
                                                        }
                                                        View leaving = game.getView(leavingId);
                                                        if (!isVampire().test(game, leaving)) {
                                                                return;
                                                        }
                                                        trigger.source(game)
                                                                        .filter(dp -> dp.isInPlay()
                                                                                        && !dp.isContested())
                                                                        .ifPresent(dp -> game.view().currentCombat()
                                                                                        .filter(combat -> combat
                                                                                                        .isCombatant(leavingId))
                                                                                        .map(combat -> combat
                                                                                                        .opposingMinionId(
                                                                                                                        leavingId))
                                                                                        .filter(game::hasView)
                                                                                        .map(game::getView)
                                                                                        .filter(opp -> dp.controllerId()
                                                                                                        .equals(
                                                                                                                        opp.optionalId(Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))
                                                                                        .filter(opp -> hasClan(
                                                                                                        "Lasombra")
                                                                                                        .test(game, opp))
                                                                                        .ifPresent(ignored -> dp.set(
                                                                                                        Attributes.COUNTERS,
                                                                                                        dp.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0)
                                                                                                                        + 1)));
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("102299:bleed")
                                                .name("Dead Pool: Burn 1 Counter for +2 Bleed")
                                                .use()
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(
                                                                isActingMinion(),
                                                                isBleedAction(),
                                                                inActionState(
                                                                                net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                                                                net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) >= 1)
                                                .evaluate((game, av) -> av.provider().ifPresent(dp -> {
                                                        dp.set(Attributes.COUNTERS,
                                                                        Math.max(0, dp.optionalInteger(
                                                                                        Attributes.COUNTERS, 0) - 1));
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.set(Attributes.BLEED_AMOUNT,
                                                                                action.optionalInteger(
                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                0) + 2);
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "+2 bleed");
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102299:votes")
                                                .name("Dead Pool: Burn 1 Counter for +2 Votes")
                                                .use()
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(
                                                                isReady(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) >= 1)
                                                .argument(OptionChoiceArgument.builder(
                                                                Attributes.VOTE_SIDE,
                                                                ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                .options(List.of(
                                                                                new ArgumentPromptSpec.OptionItem(
                                                                                                VoteSide.FOR.name(),
                                                                                                "For"),
                                                                                new ArgumentPromptSpec.OptionItem(
                                                                                                VoteSide.AGAINST.name(),
                                                                                                "Against")))
                                                                .build())
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(dp -> av.subject().ifPresent(vamp -> {
                                                                        dp.set(Attributes.COUNTERS,
                                                                                        Math.max(0, dp.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) - 1));
                                                                        VoteSide side = VoteSide.valueOf(
                                                                                        av.mandatoryString(
                                                                                                        Attributes.VOTE_SIDE)
                                                                                                        .toUpperCase());
                                                                        game.view().currentReferendum().ifPresent(
                                                                                        ref -> ref.castDirectVotes(
                                                                                                        av.controller().id(),
                                                                                                        vamp.id(),
                                                                                                        side,
                                                                                                        2));
                                                                })))));

                add(cards, CardBuilder.create("100506")
                                .name("Deal with the Devil")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100521")
                                .name("Dementation")
                                .type("Master")
                                .disciplineMasterEffects("dem")
                                .gameAction(StandardGameActions.disciplineMaster("dem")));

                add(cards, CardBuilder.create("100522")
                                .name("Demonstration")
                                .type("Master")
                                .clan("Ventrue antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Ventrue antitribu")))))));

                add(cards, CardBuilder.create("100526")
                                .name("Depravity")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .attributeEffect(Attributes.STRENGTH, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire()))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(actionView -> actionView.game().views()
                                                                                .filter(v -> actionView.controllerId()
                                                                                                .equals(v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> isReady().test(
                                                                                                actionView.game(), v))
                                                                                .filter(v -> isVampire().test(
                                                                                                actionView.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        card.set(Attributes.CONTROLLER,
                                                                                        actionView.controllerId());
                                                                        card.set(Attributes.LOCKED, false);
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        target.attachView(card);
                                                                        game.checkContest(card);
                                                                        target.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100533")
                                .name("Detection")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100535")
                                .name("Development")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100545")
                                .name("Direct Intervention")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inWindow(GameWindow.CANCEL_WINDOW),
                                                                currentActionIsMinionCard(),
                                                                canPayPool(1)))
                                                .evaluate((game, actionView) -> {
                                                        actionView.cancelParent();
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("100546")
                                .name("Dirty Contract")
                                .type("Master")
                                .clan("Samedi")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Samedi")))))));

                add(cards, CardBuilder.create("100548")
                                .name("Dis Pater")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("100572")
                                .name("Dominate")
                                .type("Master")
                                .disciplineMasterEffects("dom")
                                .gameAction(StandardGameActions.disciplineMaster("dom")));

                add(cards, CardBuilder.create("100574")
                                .name("Dominion")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100588")
                                .name("Dreams of the Sphinx")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100588:hand_size")
                                                .name("Dreams of the Sphinx: +2 Hand Size")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(card.controllerId());
                                                                        ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                        ctrl.optionalInteger(
                                                                                                        Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                                        0) + 2);
                                                                        lockAndTickDreamsOfTheSphinx(game, card);
                                                                        game.queue().push(Events
                                                                                        .drawToHandsize(ctrl.id()));
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100588:gain_pool")
                                                .name("Dreams of the Sphinx: Gain 1 Pool (Edge)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.view().phase() == Phase.UNLOCK
                                                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                && isActivePlayer().test(game, subject)
                                                                && Optional.of(subject.id()).equals(game.view()
                                                                                .optionalId(Attributes.EDGE_HOLDER)))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(card.controllerId());
                                                                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                                                        lockAndTickDreamsOfTheSphinx(game, card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100588:add_blood")
                                                .name("Dreams of the Sphinx: +1 Blood to Uncontrolled Vampire")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.UNCONTROLLED
                                                                                && subject.id().equals(v.optionalId(
                                                                                                Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && isVampire().test(game, v)))
                                                .argumentValidator(Attributes.TARGET_CARD, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.UNCONTROLLED)
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(v -> v.set(
                                                                                                        Attributes.BLOOD,
                                                                                                        v.optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0)
                                                                                                                        + 1));
                                                                        lockAndTickDreamsOfTheSphinx(game, card);
                                                                        game.reconcile();
                                                                }))));
        }

        private static void registerPart4(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100590")
                                .name("Drop Point Network")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isBlackHand()))))));

                add(cards, CardBuilder.create("100594")
                                .name("Dummy Corporation")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(StandardGameActions.dummyCorporationReduceBleed()));

                add(cards, CardBuilder.create("100541")
                                .name("D\u00eda de los Muertos")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                (game, subject) -> !game.view().optionalBoolean(
                                                                                Attributes.DIA_DE_LOS_MUERTOS_PLAYED,
                                                                                false)))
                                                .evaluate((game, actionView) -> {
                                                        game.view().set(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, true);
                                                        View ctrl = actionView.controller();
                                                        if (ctrl != null) {
                                                                ctrl.set(Attributes.DIA_DE_LOS_MUERTOS_ROUND,
                                                                                game.view().optionalInteger(
                                                                                                Attributes.ROUND, 0));
                                                        }
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("100606")
                                .name("Ebony Fox Hunt")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100609")
                                .name("Ecoterrorists")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Gangrel")
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2, controlsMinionMatching(allOf(isReady(), hasClan("Gangrel")))))
                                .providedGameAction(StandardGameActions.ecoterroristsAddBlood()));

                add(cards, CardBuilder.create("100616")
                                .name("Effective Management")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), hasCardsInCrypt()))
                                                .evaluate((game, actionView) -> {
                                                        actionView.controller().as(PlayerView.class).drawCryptCard();
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("100620")
                                .name("Elder Library")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .unique()
                                .attributeEffect(Attributes.HAND_SIZE, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                        player);
                                                })));

                add(cards, CardBuilder.create("100629")
                                .name("Elysian Fields")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Lasombra")
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2, controlsMinionMatching(allOf(isReady(), hasClan("Lasombra")))))
                                .providedGameAction(StandardGameActions.locationStealthUse(
                                                StandardGameActions.ELYSIAN_FIELDS_STEALTH,
                                                "Elysian Fields",
                                                hasClan("Lasombra"),
                                                true)));

                add(cards, CardBuilder.create("100630")
                                .name("Elysium: Sforzesco Castle")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100631")
                                .name("Elysium: The Arboretum")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100632")
                                .name("Elysium: The Palace of Versailles")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100632:votes")
                                                .name("Elysium: The Palace of Versailles (+1 Vote per Titled Camarilla)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.view().currentReferendum()
                                                                                .filter(ref -> ref
                                                                                                .state() == ReferendumState.POLLING)
                                                                                .isPresent())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        ReferendumView ref = game.view()
                                                                                        .currentReferendum()
                                                                                        .orElse(null);
                                                                        if (ref == null) {
                                                                                return;
                                                                        }
                                                                        card.set(Attributes.LOCKED, true);
                                                                        String existing = ref.optionalString(
                                                                                        Attributes.VERSAILLES_BONUS_PLAYERS)
                                                                                        .orElse("");
                                                                        String ctrlStr = card.controllerId().toString();
                                                                        ref.set(Attributes.VERSAILLES_BONUS_PLAYERS,
                                                                                        existing.isBlank() ? ctrlStr
                                                                                                        : existing + "," + ctrlStr);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100636")
                                .name("Emergency Preparations")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("100646")
                                .name("Ennoia's Theater")
                                .type("Master")
                                .location()
                                .clan("Gangrel / Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasAnyClan("Gangrel",
                                                                                                "Gangrel antitribu")))))));

                add(cards, CardBuilder.create("100654")
                                .name("Ephor")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("100662")
                                .name("Esgrima")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100676")
                                .name("Extremis Boon")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("100691")
                                .name("Failsafe")
                                .type("Master")
                                .unique()
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                        player);
                                                        actionView.subject().ifPresent(card -> {
                                                                game.checkContest(card);
                                                                card.syncProvidedGameActions();
                                                        });
                                                }))
                                .providedGameAction(StandardGameActions.failsafeBurnForPool()));

                add(cards, CardBuilder.create("100698")
                                .name("Fame")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                existsViewMatching(allOf(isVampire(), isReady()))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.readyVampireTargetValidator())
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION)))))
                                .trigger(TriggerDefinitionBuilder.create("100698:torpor_burn")
                                                .name("Fame (Enter Torpor)")
                                                .type(TriggerType.MINION_ENTER_TORPOR)
                                                .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.subject(game)
                                                                .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                                                .flatMap(ctrlId -> game.views()
                                                                                .filter(v -> ctrlId.equals(v.id()))
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .findFirst())
                                                                .ifPresent(ctrl -> StandardGameActions.payPool(game,
                                                                                ctrl, 3))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100698:unlock_burn")
                                                .name("Fame: Burn 1 Pool (In Torpor)")
                                                .use()
                                                .mandatory()
                                                .assignable(isVampire())
                                                .usable(allOf(
                                                                isVampire(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject != null
                                                                && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                .map(subject.id()::equals)
                                                                                .orElse(false)
                                                                && subject.optionalEnum(Attributes.REGION, Region.class,
                                                                                null) == Region.TORPOR)
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(fame -> {
                                                                        fame.markUsedThisTurn();
                                                                        StandardGameActions.payPool(game, actionView
                                                                                        .controller()
                                                                                        .as(PlayerView.class), 1);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("102289")
                                .name("Family Gathering")
                                .type("Master")
                                .trifle()
                                .clan("Hecata")
                                .gameAction(StandardGameActions.familyGatheringPlay()));

                add(cards, CardBuilder.create("100710")
                                .name("Fear of Mekhet")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100721")
                                .name("Feral Spirit")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100722")
                                .name("Ferraille")
                                .type("Master")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("100723")
                                .name("Festivo dello Estinto")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100724")
                                .name("Fetish Club Hunting Ground")
                                .type("Master")
                                .clan("Toreador antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Toreador antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100728")
                                .name("Filchware's Pawn Shop")
                                .type("Master")
                                .location()
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100740")
                                .name("Flames of Insurrection")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.ANARCH)))))));

                add(cards, CardBuilder.create("102354")
                                .name("Fleshforge Chamber")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Tzimisce")
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(allOf(isReady(), hasClan("Tzimisce")))))
                                .providedGameAction(StandardGameActions.fleshforgeStore()));

                add(cards, CardBuilder.create("100766")
                                .name("Forest of Shadows")
                                .type("Master")
                                .location()
                                .clan("Malkavian")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("100774")
                                .name("Fortitude")
                                .type("Master")
                                .disciplineMasterEffects("for")
                                .gameAction(StandardGameActions.disciplineMaster("for")));

                add(cards, CardBuilder.create("100775")
                                .name("Fortschritt Library")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100777")
                                .name("Fortune Teller Shop")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Ravnos")
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2, controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100777:use")
                                                .name("Fortune Teller Shop: +1 Stealth")
                                                .modifier(ActionEffectDefinition.modifier()
                                                                .delta(Attributes.STEALTH, 1,
                                                                                "+1 stealth from Fortune Teller Shop"))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(isActingMinion(), canGainStealth()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate(av -> av.provider().ifPresent(
                                                                provider -> provider.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("102323")
                                .name("Forward Momentum")
                                .type("Master")
                                .unique()
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(
                                                                allOf(isReady(), isVampire(), hasPath("Cathari")))))
                                .providedGameAction(StandardGameActions.forwardMomentumUnlock()));

                add(cards, CardBuilder.create("100779")
                                .name("Foundation Exhibit")
                                .type("Master")
                                .location()
                                .clan("Toreador antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Toreador antitribu")))))));

                add(cards, CardBuilder.create("100785")
                                .name("Fragment of the Book of Nod")
                                .type("Master")
                                .unique()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(StandardGameActions.fragmentDraw())
                                .providedGameAction(StandardGameActions.stealLocationAction(
                                                StandardGameActions.FRAGMENT_STEAL,
                                                "Steal Fragment of the Book of Nod",
                                                isVampire(),
                                                null)));

                add(cards, CardBuilder.create("100787")
                                .name("Framing an Ancient Grudge")
                                .type("Master")
                                .clan("Ventrue antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Ventrue antitribu")))))));

                add(cards, CardBuilder.create("100791")
                                .name("Frenzy")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("100793")
                                .name("From a Sinking Ship")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100794")
                                .name("Frontal Assault")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                .ifPresent(p -> StandardGameActions
                                                                                .putPlayedMasterInPlay(game, av, p))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100794:enter_combat")
                                                .name("Frontal Assault: Enter Combat with Prey's Minion")
                                                .action(ActionDefinition.builder()
                                                                .enterCombat()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.targetMinionId()
                                                                                .ifPresent(tId -> CombatView
                                                                                                .createFromAction(game,
                                                                                                                action,
                                                                                                                tId,
                                                                                                                false))))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !provider.controllerId().equals(
                                                                                        subject.controllerId())) {
                                                                return false;
                                                        }
                                                        PlayerView prey = game.view().player(subject.controllerId())
                                                                        .prey();
                                                        if (prey == null || prey.isOusted()) {
                                                                return false;
                                                        }
                                                        return game.views().anyMatch(v -> prey.id()
                                                                        .equals(v.optionalId(Attributes.CONTROLLER)
                                                                                        .orElse(null))
                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                        Region.class,
                                                                                        null) == Region.READY
                                                                        && isMinion().test(game, v));
                                                })
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> {
                                                                        Game g = av.game();
                                                                        PlayerView prey = g.view()
                                                                                        .player(av.controllerId())
                                                                                        .prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return java.util.List.of();
                                                                        }
                                                                        return g.views()
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && isMinion().test(
                                                                                                                        g,
                                                                                                                        v))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build()))
                                .trigger(TriggerDefinitionBuilder.create("100794:prey_minion_leave_ready")
                                                .name("Frontal Assault: Gain Pool on Prey Minion Burned or Torporized")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> {
                                                        Region toRegion = context.toRegion().orElse(null);
                                                        UUID removedCtrlId = context.previousControllerId()
                                                                        .orElse(null);
                                                        if (removedCtrlId == null
                                                                        || (toRegion != Region.TORPOR
                                                                                        && toRegion != Region.ASH_HEAP)) {
                                                                return;
                                                        }
                                                        trigger.source(game).ifPresent(src -> {
                                                                PlayerView ctrl = game.view()
                                                                                .player(src.controllerId());
                                                                if (ctrl != null && !ctrl.isOusted()
                                                                                && ctrl.prey() != null
                                                                                && removedCtrlId.equals(
                                                                                                ctrl.prey().id())) {
                                                                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                                                        ctrl.reconcile();
                                                                }
                                                        });
                                                }))
                                .trigger(TriggerDefinitionBuilder.create("100794:influence_burn")
                                                .name("Frontal Assault (Influence Phase)")
                                                .onPhaseBegin(Phase.INFLUENCE)
                                                .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(src -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(src.controllerId());
                                                                        PlayerView prey = ctrl.prey();
                                                                        int readyPreyMinions = (prey != null
                                                                                        && !prey.isOusted())
                                                                                                        ? (int) game.views()
                                                                                                                        .filter(v -> prey
                                                                                                                                        .id()
                                                                                                                                        .equals(v.optionalId(
                                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                                        .orElse(null))
                                                                                                                                        && v.optionalEnum(
                                                                                                                                                        Attributes.REGION,
                                                                                                                                                        Region.class,
                                                                                                                                                        null) == Region.READY
                                                                                                                                        && isMinion().test(
                                                                                                                                                        game,
                                                                                                                                                        v))
                                                                                                                        .count()
                                                                                                        : 0;
                                                                        src.burn(Region.ASH_HEAP);
                                                                        if (readyPreyMinions > 0) {
                                                                                StandardGameActions.payPool(game, ctrl,
                                                                                                readyPreyMinions);
                                                                        }
                                                                }))));

                add(cards, CardBuilder.create("100798")
                                .name("Galaric's Legacy")
                                .type("Master")
                                .trifle()
                                .attributeEffect(Attributes.SECT, Sect.ANARCH)
                                .gameAction(StandardGameActions.galaricsLegacyMaster()));

                add(cards, CardBuilder.create("100799")
                                .name("Gambit Accepted")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));
        }

        private static void registerPart5(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100800")
                                .name("Game of Malkav")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))
                                                .evaluate(StandardGameActions::resolveGameOfMalkav)));

                add(cards, CardBuilder.create("100803")
                                .name("Gang Territory")
                                .type("Master")
                                .location()
                                .clan("Brujah antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Brujah antitribu")))))));

                add(cards, CardBuilder.create("100804")
                                .name("Gangrel Atavism")
                                .type("Master")
                                .attributeEffect(Attributes.BLEED_AMOUNT, -1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                hasClan("Gangrel"),
                                                                                anyOf(isReady(), isInTorpor())))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(
                                                                                allOf(isVampire(), hasClan("Gangrel"),
                                                                                                anyOf(isReady(), isInTorpor()))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION))))));

                add(cards, CardBuilder.create("100805")
                                .name("Gangrel Conspiracy")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Gangrel antitribu"))))));

                add(cards, CardBuilder.create("100807")
                                .name("Gangrel Revel")
                                .type("Master")
                                .clan("Gangrel")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Gangrel")))))));

                add(cards, CardBuilder.create("100809")
                                .name("Garibaldi-Meucci Museum")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("100809:exchange")
                                                .name("Garibaldi-Meucci Museum: Exchange Hand Card for Anarch Card in Ash Heap")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED,
                                                                                        false)
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())
                                                                        || !subject.id().equals(
                                                                                        game.view().activePlayerId())
                                                                        || game.view().phase() != Phase.UNLOCK
                                                                        || !canPayPool(1).test(game, subject)) {
                                                                return false;
                                                        }
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        return !ctrl.hand().isEmpty()
                                                                        && ctrl.ashHeap().stream().anyMatch(
                                                                                        StandardGameActions::isAnarchCard);
                                                })
                                                .argument(StandardGameActions.handCardArgument(Attributes.SOURCE_CARD))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.ASH_HEAP)
                                                                .candidates(av -> av.provider()
                                                                                .map(p -> av.game().view().player(
                                                                                                p.controllerId())
                                                                                                .ashHeap().stream()
                                                                                                .filter(StandardGameActions::isAnarchCard)
                                                                                                .map(View::id)
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        provider.set(Attributes.LOCKED, true);
                                                        StandardGameActions.payPool(game, ctrl, 1);
                                                        View handCard = game.getView(
                                                                        av.mandatoryId(Attributes.SOURCE_CARD));
                                                        View ashCard = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_CARD));
                                                        handCard.set(Attributes.INDEX, ctrl.ashHeap().size());
                                                        handCard.moveTo(Region.ASH_HEAP);
                                                        ashCard.set(Attributes.INDEX, ctrl.hand().size());
                                                        ashCard.moveTo(Region.HAND);
                                                        ctrl.reconcile();
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100809:end_combat")
                                                .name("Garibaldi-Meucci Museum: End Anarch Combat")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED,
                                                                                        false)
                                                                        || subject == null
                                                                        || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        CombatView combat = game.view().currentCombat().orElse(null);
                                                        if (combat == null
                                                                        || combat.step() != CombatStep.BEFORE_RANGE) {
                                                                return false;
                                                        }
                                                        View acting = combat.actingMinion();
                                                        View defending = combat.defendingMinion();
                                                        boolean bothAnarchs = hasSect(Sect.ANARCH).test(game, acting)
                                                                        && hasSect(Sect.ANARCH).test(game, defending);
                                                        boolean controlsOne = provider.controllerId()
                                                                        .equals(acting.controllerId())
                                                                        || provider.controllerId().equals(
                                                                                        defending.controllerId());
                                                        return bothAnarchs && controlsOne;
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        provider.set(Attributes.LOCKED, true);
                                                        game.view().currentCombat()
                                                                        .ifPresent(CombatView::enterEndOfCombat);
                                                }))));

                add(cards, CardBuilder.create("100824")
                                .name("Giant's Blood")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                (game, subject) -> game != null
                                                                                && !game.view().optionalBoolean(
                                                                                                Attributes.GIANTS_BLOOD_PLAYED,
                                                                                                false)
                                                                                && game.views().anyMatch(
                                                                                                v -> isVampire().test(
                                                                                                                game, v)
                                                                                                                && anyOf(isReady(),
                                                                                                                                inRegion(Region.TORPOR))
                                                                                                                                .test(game, v))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY, Region.TORPOR)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> anyOf(isReady(),
                                                                                                inRegion(Region.TORPOR))
                                                                                                .test(av.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        game.view().set(Attributes.GIANTS_BLOOD_PLAYED, true);
                                                        View target = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        int cap = target.integerValue(Attributes.CAPACITY, 0).value();
                                                        int before = target.optionalInteger(Attributes.BLOOD, 0);
                                                        int gained = Math.max(0, cap - before);
                                                        if (gained > 0) {
                                                                target.set(Attributes.BLOOD, cap);
                                                                String name = target.optionalCard().map(Card::name)
                                                                                .orElse("Vampire");
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                name + " gained " + gained
                                                                                                + " blood (full capacity)");
                                                        }
                                                })));

                add(cards, CardBuilder.create("100826")
                                .name("Gift of Experience")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100830")
                                .name("Giovanni Discrimination")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100831")
                                .name("Gird Minions")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100837")
                                .name("Glass Walker Pact")
                                .type("Master")
                                .clan("Giovanni")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("100839")
                                .name("Glutton")
                                .type("Master")
                                .clan("Ishtarri")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ishtarri")))))));

                add(cards, CardBuilder.create("100842")
                                .name("Golconda: Inner Peace")
                                .type("Master")
                                .gameAction(StandardGameActions.golcondaPlay()));

                add(cards, CardBuilder.create("100843")
                                .name("Goodnight, Sweet Prince")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ravnos")))))));

                add(cards, CardBuilder.create("100848")
                                .name("Grand Temple of Set")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("100853")
                                .name("Great Symposium")
                                .type("Master")
                                .clan("Kiasyd")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Kiasyd")))))));

                add(cards, CardBuilder.create("100860")
                                .name("Grooming the Prot\u00e9g\u00e9")
                                .type("Master")
                                .gameAction(StandardGameActions.groomingTheProtegePlay()));

                add(cards, CardBuilder.create("100866")
                                .name("Guardian Angel")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(), isVampire()))))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(host -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        host.attachView(card);
                                                                                        game.reconcile();
                                                                                }))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100866:prevent_damage")
                                                .name("Guardian Angel: Prevent 1 Damage")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        UUID bearerId = provider.attachedToId().orElse(null);
                                                        CombatView combat = game.view().currentCombat().orElse(null);
                                                        if (bearerId == null || combat == null || combat
                                                                        .step() != CombatStep.DAMAGE_RESOLUTION) {
                                                                return false;
                                                        }
                                                        if (combat.id().equals(provider.optionalId(
                                                                        Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID)
                                                                        .orElse(null))) {
                                                                return false;
                                                        }
                                                        return combat.pendingDamagePackets().stream()
                                                                        .anyMatch(p -> p.remaining() > 0
                                                                                        && !p.unpreventable()
                                                                                        && bearerId.equals(p
                                                                                                        .targetMinionId()));
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        UUID bearerId = provider.attachedToId()
                                                                                        .orElse(null);
                                                                        CombatView combat = game.view().currentCombat()
                                                                                        .orElse(null);
                                                                        if (bearerId == null || combat == null) {
                                                                                return;
                                                                        }
                                                                        DamagePacket pkt = combat.pendingDamagePackets()
                                                                                        .stream()
                                                                                        .filter(p -> p.remaining() > 0
                                                                                                        && !p.unpreventable()
                                                                                                        && bearerId.equals(
                                                                                                                        p.targetMinionId()))
                                                                                        .findFirst()
                                                                                        .orElse(null);
                                                                        if (pkt != null) {
                                                                                provider.set(Attributes.GUARDIAN_ANGEL_PREVENT_COMBAT_ID,
                                                                                                combat.id());
                                                                                combat.applyExternalPrevention(
                                                                                                pkt.packetId(), 1);
                                                                        }
                                                                })))
                                .trigger(TriggerDefinitionBuilder.create("100866:torpor_burn")
                                                .name("Guardian Angel: Burn on Torpor")
                                                .type(TriggerType.MINION_ENTER_TORPOR)
                                                .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .filter(View::isInPlay)
                                                                .ifPresent(card -> card.burn(Region.ASH_HEAP)))
                                                .build()));

                add(cards, CardBuilder.create("100869")
                                .name("Guide and Mentor")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100870")
                                .name("Guinea-Bissau Carnival")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100871")
                                .name("Gurchon Hall")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(3),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasAnyTitle(Title.CARDINAL,
                                                                                                                Title.REGENT)))))));

                add(cards, CardBuilder.create("100872")
                                .name("Guru")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

                add(cards, CardBuilder.create("100876")
                                .name("Hackerspace")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100880")
                                .name("Hand Contract")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100883")
                                .name("Hanging Fermata")
                                .type("Master")
                                .clan("Daughter of Cacophony")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Daughter of Cacophony"))))));

                add(cards, CardBuilder.create("100884")
                                .name("Haqim's Law: Judgment")
                                .type("Master")
                                .trifle()
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("102226")
                                .name("Haqim's Law: Retribution")
                                .type("Master")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game, actionView,
                                                                                actionView.controller())))
                                .providedGameAction(GameActionDefinitionBuilder.create("102226:bleed")
                                                .name("Haqim's Law: Retribution: Discard Combat Card for +1 Bleed")
                                                .use()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                isActingMinion(),
                                                                isBleedAction(),
                                                                inActionState(
                                                                                net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS),
                                                                hasNoBlockingMinion()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && game.view().currentAction().isPresent()
                                                                && !provider.isUsedInAction()
                                                                && !StandardGameActions.eligibleCombatCardsInHand(
                                                                                game, provider.controllerId())
                                                                                .isEmpty())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.HAND)
                                                                .candidates(av -> av.provider()
                                                                                .map(p -> StandardGameActions
                                                                                                .eligibleCombatCardsInHand(
                                                                                                                av.game(),
                                                                                                                p.controllerId()))
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        UUID cardToDiscard = av.mandatoryId(Attributes.TARGET_CARD);
                                                        StandardGameActions.discardCardFromHandWithoutDraw(
                                                                        game, provider.controllerId(), cardToDiscard);
                                                        game.view().currentAction().ifPresent(action -> {
                                                                provider.markUsedInAction();
                                                                action.set(Attributes.BLEED_AMOUNT,
                                                                                action.optionalInteger(
                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                0) + 1);
                                                                action.reconcile();
                                                        });
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("100895")
                                .name("Haven Affinity")
                                .type("Master")
                                .clan("Tzimisce")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Tzimisce")))))));

                add(cards, CardBuilder.create("100897")
                                .name("Haven Uncovered")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER),
                                                                (game, subject) -> game != null && game.views()
                                                                                .anyMatch(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                                && isVampire().test(
                                                                                                                game,
                                                                                                                v))))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(host -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        host.attachView(card);
                                                                                        game.reconcile();
                                                                                }))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100897:enter_combat")
                                                .name("Haven Uncovered: Enter Combat")
                                                .action(ActionDefinition.builder("100897:enter_combat")
                                                                .enterCombat()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .flatMap(View::attachedToId)
                                                                                .ifPresent(hostId -> CombatView
                                                                                                .createFromAction(game,
                                                                                                                action,
                                                                                                                hostId,
                                                                                                                false)))
                                                                .build())
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && subject != null
                                                                && !subject.id().equals(
                                                                                provider.attachedToId().orElse(null))
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && provider.attachedTo()
                                                                                .filter(host -> host.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .isPresent()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100897:burn")
                                                .name("Haven Uncovered: Burn")
                                                .action(ActionDefinition.builder("100897:burn")
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card
                                                                                                .burn(Region.ASH_HEAP)))
                                                                .build())
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && subject != null
                                                                && subject.id().equals(
                                                                                provider.attachedToId().orElse(null))
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("100906")
                                .name("Heartblood of the Clan")
                                .type("Master")
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("100908")
                                .name("Heidelberg Castle, Germany")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100926")
                                .name("High Museum of Art, Atlanta")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100938")
                                .name("Hospital Food")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.ANARCH)))))));

                add(cards, CardBuilder.create("100939")
                                .name("Hostile Takeover")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("100940")
                                .name("Houngan")
                                .type("Master")
                                .clan("Samedi")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Samedi")))))));

                add(cards, CardBuilder.create("100942")
                                .name("House of Sorrow")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100943")
                                .name("Humanitas")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100951")
                                .name("Illegal Search and Seizure")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100967")
                                .name("In Memory of the Two Lands")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100968")
                                .name("Inbase Discotek, Frankfurt")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));
        }

        private static void registerPart6(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100969")
                                .name("Inceptor")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100975")
                                .name("Infamous Insurgent")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100976")
                                .name("Infamous Warlock")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100979")
                                .name("Infernal Pact")
                                .type("Master")
                                .clan("Tremere antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Tremere antitribu")))))));

                add(cards, CardBuilder.create("100984")
                                .name("Information Highway")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100985")
                                .name("Information Network")
                                .type("Master")
                                .clan("Nosferatu antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Nosferatu antitribu")))))));

                add(cards, CardBuilder.create("100993")
                                .name("Instability")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100996")
                                .name("Institution Hunting Ground")
                                .type("Master")
                                .clan("Malkavian antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("100997")
                                .name("Insurance Scam")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101000")
                                .name("Into the Fire")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101012")
                                .name("Ishtarri Warlord")
                                .type("Master")
                                .clan("Ishtarri")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ishtarri")))))));

                add(cards, CardBuilder.create("101013")
                                .name("Island of Yiaros")
                                .type("Master")
                                .location()
                                .clan("Ventrue")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("101019")
                                .name("Jake Washington")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101024")
                                .name("Joseph Pander")
                                .type("Master")
                                .clan("Pander")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Pander")))))));

                add(cards, CardBuilder.create("101030")
                                .name("Jungle Hunting Ground")
                                .type("Master")
                                .clan("Akunanse")
                                .poolCost(1)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Akunanse", 1))
                                .providedGameAction(StandardGameActions.jungleHuntingGroundAddBlood())
                                .providedGameAction(StandardGameActions.jungleHuntingGroundMoveBlood()));

                add(cards, CardBuilder.create("101067")
                                .name("KRCG News Radio")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.krcgIntercept())
                                .providedGameAction(StandardGameActions.krcgInterceptOther()));

                add(cards, CardBuilder.create("101036")
                                .name("Kaymakli Nightmares")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101048")
                                .name("Khobar Towers, Al-Khubar")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("101054")
                                .name("Kindred Society Games")
                                .type("Master")
                                .clan("Toreador")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Toreador")))))));

                add(cards, CardBuilder.create("101059")
                                .name("King's Rising")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101060")
                                .name("Kingston Penitentiary, Ontario")
                                .type("Master")
                                .location()
                                .huntingGround()
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(4)))));

                add(cards, CardBuilder.create("101068")
                                .name("Kumpania")
                                .type("Master")
                                .unique()
                                .clan("Ravnos")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1,
                                                controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101068:intercept")
                                                .name("Kumpania: Lock for +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from Kumpania"))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos"), hasMinCapacity(5)))
                                                .usable(isReady())
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(k -> k.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("101074")
                                .name("Last Stand")
                                .type("Master")
                                .poolCost(6)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(6)))));

                add(cards, CardBuilder.create("101076")
                                .name("Lazarene Inquisitor")
                                .type("Master")
                                .clan("Harbinger of Skulls")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Harbinger of Skulls")))))));

                add(cards, CardBuilder.create("101078")
                                .name("Leadership Vacuum")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101084")
                                .name("Left for Dead")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101086")
                                .name("Legacy of Caine")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101091")
                                .name("Legendary Vampire")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101095")
                                .name("Lesser Boon")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101097")
                                .name("Letter from Vienna")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101100")
                                .name("Libertas")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.ANARCH)))))));

                add(cards, CardBuilder.create("101102")
                                .name("Library Hunting Ground")
                                .type("Master")
                                .clan("Tzimisce")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Tzimisce", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101103")
                                .name("Life Boon")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101104")
                                .name("Life in the City")
                                .type("Master")
                                .trifle()
                                .gameAction(StandardGameActions.lifeInTheCityMaster()));

                add(cards, CardBuilder.create("101108")
                                .name("Lilith's Blessing")
                                .type("Master")
                                .poolCost(1)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101112")
                                .name("Liquidation")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101120")
                                .name("London Evening Star, Tabloid Newspaper")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("101121")
                                .name("Loner")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

                add(cards, CardBuilder.create("101133")
                                .name("Lupine Assault")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101136")
                                .name("Maabara")
                                .type("Master")
                                .location()
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Harbinger of Skulls")))))));
        }

        private static void registerPart7(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101139")
                                .name("Madness Network")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("101140")
                                .name("Madness of the Bard")
                                .type("Master")
                                .clan("Malkavian")
                                .poolCost(2)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("101145")
                                .name("Major Boon")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101149")
                                .name("Maleficia")
                                .type("Master")
                                .trifle()
                                .disciplineMasterEffects("mal")
                                .gameAction(StandardGameActions.disciplineMaster("mal")));

                add(cards, CardBuilder.create("101150")
                                .name("Malkavian Dementia")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101151")
                                .name("Malkavian Derangement: Alternate Personality")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101152")
                                .name("Malkavian Derangement: Paranoia")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101153")
                                .name("Malkavian Game")
                                .type("Master")
                                .clan("Malkavian antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Malkavian antitribu")))))));

                add(cards, CardBuilder.create("101155")
                                .name("Malkavian Prank")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("101158")
                                .name("Malkavian Time Auction")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("101163")
                                .name("Mapatano Utando")
                                .type("Master")
                                .clan("Akunanse")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Akunanse")))))));

                add(cards, CardBuilder.create("101171")
                                .name("Market Square")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1, controlsMinionMatching(allOf(isReady(), hasClan("Banu Haqim")))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101171:intercept")
                                                .name("Market Square: +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from Market Square"))
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate(av -> av.provider()
                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("101183")
                                .name("Masquerade Endangered")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101189")
                                .name("Mbare Market, Harare")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("102252")
                                .name("Meditative Grove")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .clan("Salubri")
                                .poolCost(2)
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Salubri", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasClan("Salubri")))
                                .providedGameAction(GameActionDefinitionBuilder.create("102252:cancel_frenzy")
                                                .name("Meditative Grove: Lock to Cancel Frenzy Card")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                                                && hasPriority().test(game, subject)
                                                                && StandardGameActions
                                                                                .isFrenzyPlayedOnControlledSalubri(game,
                                                                                                subject.id()))
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                        av.cancelParent();
                                                })));

                add(cards, CardBuilder.create("101198")
                                .name("Memories of Mortality")
                                .type("Master")
                                .poolCost(1)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101207")
                                .name("Metro Underground")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101210")
                                .name("Millicent Smith, Puritan Vampire Hunter")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101217")
                                .name("Minion Tap")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                (game, subject) -> subject instanceof PlayerView player
                                                                                && player.pool() >= StandardGameActions
                                                                                                .countControlledCardsInPlay(
                                                                                                                game,
                                                                                                                player.id(),
                                                                                                                StandardGameActions.CARD_VILLEIN),
                                                                controlsMinionMatching(allOf(
                                                                                isVampire(),
                                                                                anyOf(isReady(), isInTorpor()),
                                                                                canPayBlood(1)))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.controlledVampireTargetValidator(
                                                                                allOf(anyOf(isReady(), isInTorpor()),
                                                                                                canPayBlood(1))))
                                                .argumentValidator(Attributes.AMOUNT,
                                                                StandardGameActions.minionTapAmountValidator())
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        int villeinSurcharge = StandardGameActions
                                                                        .countControlledCardsInPlay(
                                                                                        game, player.id(),
                                                                                        StandardGameActions.CARD_VILLEIN);
                                                        if (villeinSurcharge > 0) {
                                                                StandardGameActions.payPool(game, player,
                                                                                villeinSurcharge);
                                                        }
                                                        View target = game.getView(actionView
                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                        int requested = actionView.optionalInteger(Attributes.AMOUNT,
                                                                        0);
                                                        int moved = Math.min(Math.max(0, requested),
                                                                        target.optionalInteger(Attributes.BLOOD, 0));
                                                        if (moved > 0) {
                                                                StandardGameActions.payBlood(target, moved);
                                                                player.set(Attributes.POOL, player.pool() + moved);
                                                        }
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("101219")
                                .name("Minor Boon")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101225")
                                .name("Misdirection")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                existsViewMatching(allOf(isMinion(),
                                                                                isReadyAndUnlocked()))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(
                                                                                isReadyAndUnlocked()))
                                                .evaluate((game, actionView) -> {
                                                        game.getView(actionView.mandatoryId(Attributes.TARGET_MINION))
                                                                        .set(Attributes.LOCKED, true);
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("101228")
                                .name("Mistrust")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102241")
                                .name("Mithraic Cultist")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101229")
                                .name("Mob Connections")
                                .type("Master")
                                .unique()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("101229:press")
                                                .name("Mob Connections: Lock for 1 Press to Continue")
                                                .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                .builder("101229:press_eff")
                                                                .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                .initialUses(1)
                                                                .usableSteps(CombatStep.PRESS)
                                                                .pressGrant(net.vekn.vtes.effects.PressGrant
                                                                                .builder("press")
                                                                                .direction(net.vekn.vtes.enums.PressDirection.CONTINUE)
                                                                                .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == CombatStep.PRESS)
                                                                                                .filter(c -> c.isCombatant(
                                                                                                                subject.id()))
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(mc -> mc.set(Attributes.LOCKED, true))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101229:burn")
                                                .name("Burn Mob Connections")
                                                .action(ActionDefinition.builder("101229:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                card))))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null)));

                add(cards, CardBuilder.create("102242")
                                .name("Mobile HQ, Operation Antigen")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101237")
                                .name("Momentum's Edge")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101238")
                                .name("Monastery of Shadows")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("101242")
                                .name("Monster")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(true, false)));

                add(cards, CardBuilder.create("101243")
                                .name("Morgue Hunting Ground")
                                .type("Master")
                                .clan("Giovanni")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Giovanni", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101253")
                                .name("Mundane")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101267")
                                .name("Necromancy")
                                .type("Master")
                                .disciplineMasterEffects("nec")
                                .gameAction(StandardGameActions.disciplineMaster("nec")));

                add(cards, CardBuilder.create("101277")
                                .name("New Carthage")
                                .type("Master")
                                .location()
                                .clan("Brujah")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(3),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("101278")
                                .name("New in Town")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101294")
                                .name("Nocturn Theater")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101295")
                                .name("Nod")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101298")
                                .name("Nosferatu Hosting")
                                .type("Master")
                                .clan("Nosferatu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))));

                add(cards, CardBuilder.create("101300")
                                .name("Nosferatu Kingdom")
                                .type("Master")
                                .location()
                                .clan("Nosferatu antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Nosferatu antitribu")))))));

                add(cards, CardBuilder.create("101303")
                                .name("Not to Be")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101308")
                                .name("Oath of Loyalty")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101310")
                                .name("Obfuscate")
                                .type("Master")
                                .disciplineMasterEffects("obf")
                                .gameAction(StandardGameActions.disciplineMaster("obf")));
        }

        private static void registerPart8(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102277")
                                .name("Oblivion")
                                .type("Master")
                                .disciplineMasterEffects("obl")
                                .gameAction(StandardGameActions.disciplineMaster("obl")));

                add(cards, CardBuilder.create("101311")
                                .name("Obsession")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101312")
                                .name("Obtenebration")
                                .type("Master")
                                .disciplineMasterEffects("obt")
                                .gameAction(StandardGameActions.disciplineMaster("obt")));

                add(cards, CardBuilder.create("101326")
                                .name("Opium Den")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Ministry")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1, controlsMinionMatching(allOf(isReady(), hasClan("Ministry")))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101326:use")
                                                .name("Opium Den: +1 Stealth")
                                                .modifier(ActionEffectDefinition.modifier()
                                                                .delta(Attributes.STEALTH, 1,
                                                                                "+1 stealth from Opium Den"))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(isActingMinion(), canGainStealth()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate(av -> av.provider().ifPresent(
                                                                provider -> provider.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("101331")
                                .name("Orun")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101335")
                                .name("Out of Control")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101336")
                                .name("Out of the Frying Pan")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101341")
                                .name("Oxford University, England")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Brujah")
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(allOf(isReady(), hasClan("Brujah")))))
                                .providedGameAction(StandardGameActions.oxfordUniversityVotes()));

                add(cards, CardBuilder.create("101344")
                                .name("Palace Hunting Ground")
                                .type("Master")
                                .clan("Guruhi")
                                .poolCost(1)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Guruhi", 1))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                allOf(hasClan("Guruhi"), canPayBlood(1)))));

                add(cards, CardBuilder.create("101346")
                                .name("Palla Grande")
                                .type("Master")
                                .clan("Toreador antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Toreador antitribu")))))));

                add(cards, CardBuilder.create("101347")
                                .name("Pallid")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101350")
                                .name("Papillon")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .poolCost(3)
                                .gameAction(StandardGameActions.huntingGroundPlay(
                                                3,
                                                controlsMinionMatching(allOf(
                                                                isReady(),
                                                                isVampire(),
                                                                hasAnyTitle(Title.BARON, Title.PRINCE,
                                                                                Title.ARCHBISHOP)))))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood(isTitled(), 2)));

                add(cards, CardBuilder.create("101351")
                                .name("Paragon")
                                .type("Master")
                                .clan("Ventrue")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("101352")
                                .name("Paris Opera House")
                                .type("Master")
                                .location()
                                .clan("Daughter of Cacophony")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Daughter of Cacophony")))))));

                add(cards, CardBuilder.create("101354")
                                .name("Park Hunting Ground")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ravnos", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101360")
                                .name("Path of Death and the Soul")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101361")
                                .name("Path of Evil Revelations")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101372")
                                .name("Path of the Void")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101383")
                                .name("Pentex\u2122 Loves You!")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101384")
                                .name("Pentex\u2122 Subversion")
                                .type("Master")
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2),
                                                                (game, subject) -> game != null && game.views()
                                                                                .anyMatch(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                                && isMinion().test(game,
                                                                                                                v))))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> isMinion().test(av.game(),
                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(host -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        host.attachView(card);
                                                                                        game.checkContest(card);
                                                                                        game.reconcile();
                                                                                }))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101384:burn")
                                                .name("Pentex\u2122 Subversion: Burn")
                                                .action(ActionDefinition.builder("101384:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card
                                                                                                .burn(Region.ASH_HEAP)))
                                                                .build())
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && !subject.id().equals(
                                                                                provider.attachedToId().orElse(null))
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("101388")
                                .name("Perfectionist")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster()));

                add(cards, CardBuilder.create("101394")
                                .name("Personal Involvement")
                                .type("Master")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("101401")
                                .name("Piper")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                (game, subject) -> subject instanceof PlayerView player
                                                                                && !StandardGameActions
                                                                                                .piperEligibleAnarchs(
                                                                                                                game,
                                                                                                                player)
                                                                                                .isEmpty()))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> StandardGameActions
                                                                                .piperEligibleAnarchs(
                                                                                                av.game(),
                                                                                                av.controller().as(
                                                                                                                PlayerView.class)))
                                                                .build())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.HAND)
                                                                .candidates(av -> {
                                                                        PlayerView player = av.controller()
                                                                                        .as(PlayerView.class);
                                                                        View anarch = av.optionalId(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .filter(av.game()::hasView)
                                                                                        .map(av.game()::getView)
                                                                                        .orElse(null);
                                                                        return StandardGameActions
                                                                                        .piperEligibleHandCards(
                                                                                                        av.game(),
                                                                                                        player, anarch);
                                                                })
                                                                .build())
                                                .evaluate(StandardGameActions::resolvePiperMaster)));

                add(cards, CardBuilder.create("101403")
                                .name("Playing for Keeps")
                                .type("Master")
                                .poolCost("X")
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101404")
                                .name("Poacher's Hunting Ground")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.huntingGroundPlay(0, null))
                                .providedGameAction(StandardGameActions.poachersHuntingGroundGainBlood()));

                add(cards, CardBuilder.create("101410")
                                .name("Police Department")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101415")
                                .name("Political Hunting Ground")
                                .type("Master")
                                .clan("Lasombra")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Lasombra", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101416")
                                .name("Political Seizure")
                                .type("Master")
                                .location()
                                .clan("Lasombra")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Lasombra")))))));

                add(cards, CardBuilder.create("101421")
                                .name("Port Hunting Ground")
                                .type("Master")
                                .clan("Ishtarri")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ishtarri", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101424")
                                .name("Potence")
                                .type("Master")
                                .disciplineMasterEffects("pot")
                                .gameAction(StandardGameActions.disciplineMaster("pot")));

                add(cards, CardBuilder.create("101430")
                                .name("Power Structure")
                                .type("Master")
                                .clan("Lasombra")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Lasombra")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101430:use")
                                                .name("Power Structure: +1 Vote to Each Lasombra")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && provider.controllerId().equals(player.id())
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && player.id().equals(v.optionalId(
                                                                                                Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Lasombra").test(game, v)))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        UUID ctrlId = actionView.controllerId();
                                                                        game.view().currentReferendum()
                                                                                        .ifPresent(ref -> game.views()
                                                                                                        .filter(v -> v.isInPlay()
                                                                                                                        && !v.isContested()
                                                                                                                        && ctrlId.equals(
                                                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                        .orElse(null))
                                                                                                                        && isVampire().test(
                                                                                                                                        game,
                                                                                                                                        v)
                                                                                                                        && hasClan("Lasombra")
                                                                                                                                        .test(game, v))
                                                                                                        .forEach(lasombra -> ref
                                                                                                                        .addMinionBonusVotes(
                                                                                                                                        lasombra.id(),
                                                                                                                                        1)));
                                                                }))));

                add(cards, CardBuilder.create("101431")
                                .name("Powerbase: Barranquilla")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101432")
                                .name("Powerbase: Berlin")
                                .type("Master")
                                .location()
                                .clan("Ventrue")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("101433")
                                .name("Powerbase: Cape Verde")
                                .type("Master")
                                .location()
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("101434")
                                .name("Powerbase: Chicago")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101435")
                                .name("Powerbase: Los Angeles")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("101435:discard_action")
                                                .name("Powerbase: Los Angeles: +1 Discard Phase Action")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && subject.id().equals(game.view().activePlayerId())
                                                                && game.view().phase() == Phase.DISCARD)
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        provider.set(Attributes.LOCKED, true);
                                                        ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() + 1);
                                                        ctrl.set(Attributes.POWERBASE_LA_DISCARD_USES,
                                                                        ctrl.optionalInteger(
                                                                                        Attributes.POWERBASE_LA_DISCARD_USES,
                                                                                        0) + 1);
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101435:unlock_anarch")
                                                .name("Powerbase: Los Angeles: Unlock Ready Anarch")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())
                                                                        || !subject.id().equals(
                                                                                        game.view().activePlayerId())
                                                                        || game.view().phase() != Phase.DISCARD) {
                                                                return false;
                                                        }
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        if (ctrl.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                        0) <= 0) {
                                                                return false;
                                                        }
                                                        return game.views().anyMatch(v -> v.optionalEnum(
                                                                        Attributes.REGION, Region.class,
                                                                        null) == Region.READY
                                                                        && !v.isContested()
                                                                        && ctrl.id().equals(v.controllerId())
                                                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                                                        && hasSect(Sect.ANARCH).test(game, v));
                                                })
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.provider()
                                                                                .map(p -> av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                                && !v.isContested()
                                                                                                                && p.controllerId()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && v.optionalBoolean(
                                                                                                                                Attributes.LOCKED,
                                                                                                                                false)
                                                                                                                && hasSect(Sect.ANARCH)
                                                                                                                                .test(av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        int pending = ctrl.optionalInteger(
                                                                        Attributes.POWERBASE_LA_UNLOCK_PENDING, 0);
                                                        if (pending > 0) {
                                                                ctrl.set(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                                pending - 1);
                                                        }
                                                        View target = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        target.set(Attributes.LOCKED, false);
                                                })))
                                .providedGameAction(StandardGameActions.stealLocationAction(
                                                "101435:steal",
                                                "Steal Powerbase: Los Angeles",
                                                allOf(isVampire(), hasSect(Sect.ANARCH)),
                                                null)));

                add(cards, CardBuilder.create("101436")
                                .name("Powerbase: Luanda")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.LAIBON)))))));

                add(cards, CardBuilder.create("101437")
                                .name("Powerbase: Madrid")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("101437:add_counter")
                                                .name("Powerbase: Madrid: Add 1 Counter")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId().equals(subject.id())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) <= 3
                                                                && !provider.isUsedThisTurn("101437:add_counter"))
                                                .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                        loc.markUsedThisTurn("101437:add_counter");
                                                        loc.set(Attributes.COUNTERS,
                                                                        loc.optionalInteger(Attributes.COUNTERS, 0)
                                                                                        + 1);
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101437:votes")
                                                .name("Powerbase: Madrid: Grant Votes to Titled Sabbat Vampire")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId().equals(subject.id())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                && game.views().anyMatch(v -> isReady().test(game, v)
                                                                                && isVampire().test(game, v)
                                                                                && hasSect(Sect.SABBAT).test(game, v)
                                                                                && isTitled().test(game, v)))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> isReady().test(
                                                                                                av.game(), v))
                                                                                .filter(v -> isVampire().test(
                                                                                                av.game(), v))
                                                                                .filter(v -> hasSect(Sect.SABBAT).test(
                                                                                                av.game(), v))
                                                                                .filter(v -> isTitled().test(
                                                                                                av.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                        int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
                                                        if (counters <= 0) {
                                                                return;
                                                        }
                                                        loc.set(Attributes.LOCKED, true);
                                                        UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                        game.view().currentReferendum()
                                                                        .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                        targetId, counters));
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101437:burn_counters")
                                                .name("Powerbase: Madrid: Burn All Counters")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(loc -> loc.set(
                                                                                                Attributes.COUNTERS,
                                                                                                0))))
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                && !provider.controllerId()
                                                                                .equals(subject.controllerId()))));

                add(cards, CardBuilder.create("101438")
                                .name("Powerbase: Mexico City")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101439")
                                .name("Powerbase: Montreal")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101439:use")
                                                .name("Powerbase: Montreal: Put Blood on Uncontrolled Vampire")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.INFLUENCE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && provider.controllerId().equals(player.id())
                                                                && existsViewMatching(allOf(
                                                                                isVampire(),
                                                                                inRegion(Region.UNCONTROLLED),
                                                                                (g, v) -> player.id().equals(
                                                                                                v.controllerId())))
                                                                                .test(game, subject))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.uncontrolledVampireTargetValidator(
                                                                                (g, v) -> true))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        StandardGameActions.gainBloodCapped(target, 1);
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101439:steal")
                                                .name("Steal Powerbase: Montreal")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.SOURCE_CARD)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(loc -> action.actingPlayer()
                                                                                                .ifPresent(player -> StandardGameActions
                                                                                                                .transferPermanentControl(
                                                                                                                                game,
                                                                                                                                loc,
                                                                                                                                player)))))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && !provider.controllerId()
                                                                                .equals(subject.controllerId()))));
        }

        private static void registerPart9(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102301")
                                .name("Powerbase: Munich")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Hecata")
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(allOf(isReady(), hasClan("Hecata")))))
                                .providedGameAction(StandardGameActions.powerbaseMunichToPool())
                                .providedGameAction(StandardGameActions.powerbaseMunichToVampire())
                                .providedGameAction(StandardGameActions.powerbaseMunichBurn()));

                add(cards, CardBuilder.create("101440")
                                .name("Powerbase: New York")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101441")
                                .name("Powerbase: Rome")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101442")
                                .name("Powerbase: Savannah")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101443")
                                .name("Powerbase: Tshwane")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.LAIBON)))))));

                add(cards, CardBuilder.create("101444")
                                .name("Powerbase: Washington, D.C.")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101445")
                                .name("Powerbase: Z\u00fcrich")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101480")
                                .name("Presence")
                                .type("Master")
                                .disciplineMasterEffects("pre")
                                .gameAction(StandardGameActions.disciplineMaster("pre")));

                add(cards, CardBuilder.create("101487")
                                .name("Priority Contract")
                                .type("Master")
                                .unique()
                                .trifle()
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim"))),
                                                                (game, subject) -> {
                                                                        if (game == null || !(subject instanceof PlayerView player)) {
                                                                                return false;
                                                                        }
                                                                        PlayerView prey = player.prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return false;
                                                                        }
                                                                        return game.views().anyMatch(v -> v
                                                                                        .optionalEnum(Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                        && isMinion().test(game, v)
                                                                                        && prey.id().equals(v
                                                                                                        .controllerId()));
                                                                }))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                                && isVampire().test(av
                                                                                                                .game(),
                                                                                                                v)
                                                                                                && hasClan("Banu Haqim")
                                                                                                                .test(av.game(), v)
                                                                                                && av.controllerId()
                                                                                                                .equals(v.controllerId()))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> {
                                                                        PlayerView ctrl = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        PlayerView prey = ctrl.prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return List.of();
                                                                        }
                                                                        return av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isMinion().test(
                                                                                                                        av.game(),
                                                                                                                        v)
                                                                                                        && prey.id().equals(
                                                                                                                        v.controllerId()))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        UUID hunterId = av.mandatoryId(Attributes.TARGET_MINION_2);
                                                        UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                        View target = game.getView(targetId);
                                                        card.set(Attributes.PRIORITY_CONTRACT_HUNTER, hunterId);
                                                        card.moveTo(Region.IN_PLAY);
                                                        target.attachView(card);
                                                        game.checkContest(card);
                                                        card.syncProvidedGameActions();
                                                        game.reconcile();
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101487:enter_combat")
                                                .name("Priority Contract: Enter Combat")
                                                .action(ActionDefinition.builder("101487:enter_combat")
                                                                .enterCombat()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .flatMap(View::attachedToId)
                                                                                .ifPresent(hostId -> CombatView
                                                                                                .createFromAction(
                                                                                                                game,
                                                                                                                action,
                                                                                                                hostId,
                                                                                                                false)))
                                                                .build())
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalId(
                                                                                Attributes.PRIORITY_CONTRACT_HUNTER)
                                                                                .map(subject.id()::equals)
                                                                                .orElse(false)
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && provider.attachedTo()
                                                                                .filter(host -> host.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .isPresent()))
                                .trigger(TriggerDefinitionBuilder.create("101487:leave_ready")
                                                .name("Priority Contract: Burn for 3 Pool When Target Leaves Ready")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(contract -> {
                                                                        PlayerView contractCtrl = game.view().player(
                                                                                        contract.controllerId());
                                                                        if (contractCtrl == null
                                                                                        || contractCtrl.isOusted()) {
                                                                                return;
                                                                        }
                                                                        contract.attachedTo().ifPresent(host -> host
                                                                                        .detachView(contract));
                                                                        contract.revokeProvidedGameActions();
                                                                        contract.set(Attributes.PRIORITY_CONTRACT_HUNTER,
                                                                                        (String) null);
                                                                        contract.set(Attributes.LOCKED, false);
                                                                        contract.moveTo(Region.ASH_HEAP);
                                                                        contractCtrl.set(Attributes.POOL,
                                                                                        contractCtrl.pool() + 3);
                                                                        contractCtrl.reconcile();
                                                                        contract.optionalId(Attributes.OWNER)
                                                                                        .filter(ownerId -> !ownerId
                                                                                                        .equals(contractCtrl
                                                                                                                        .id()))
                                                                                        .map(game.view()::player)
                                                                                        .ifPresent(PlayerView::reconcile);
                                                                }))));

                add(cards, CardBuilder.create("102334")
                                .name("Privileged Position")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionsMatching(2,
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasPath("Power and the Inner Voice")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player)))));

                add(cards, CardBuilder.create("101497")
                                .name("Prophecies of Gehenna")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101498")
                                .name("Protean")
                                .type("Master")
                                .disciplineMasterEffects("pro")
                                .gameAction(StandardGameActions.disciplineMaster("pro")));

                add(cards, CardBuilder.create("101500")
                                .name("Protected Resources")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101502")
                                .name("Protracted Investment")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101504")
                                .name("Proxy Kissed")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Giovanni"))))));

                add(cards, CardBuilder.create("101520")
                                .name("Purchase Pact")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasAnyTitle(Title.ARCHBISHOP,
                                                                                                                Title.CARDINAL,
                                                                                                                Title.PRISCUS,
                                                                                                                Title.REGENT)))))));

                add(cards, CardBuilder.create("101385")
                                .name("P\u00e8re Lachaise, France")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("101534")
                                .name("Quietus")
                                .type("Master")
                                .disciplineMasterEffects("qui")
                                .gameAction(StandardGameActions.disciplineMaster("qui")));

                add(cards, CardBuilder.create("101548")
                                .name("Ravager")
                                .type("Master")
                                .clan("Kiasyd")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Kiasyd")))))));

                add(cards, CardBuilder.create("101552")
                                .name("Ravnos Cache")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Ravnos")
                                .alternateCostSource(StandardGameActions.ravnosCacheAlternateCostSource())
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                .providedGameAction(StandardGameActions.ravnosCacheAddCounters())
                                .providedGameAction(StandardGameActions.ravnosCachePayPool())
                                .providedGameAction(StandardGameActions.ravnosCachePayBlood()));

                add(cards, CardBuilder.create("101553")
                                .name("Ravnos Carnival")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Ravnos")
                                .poolCost(1)
                                .alternateCostSource(StandardGameActions.ravnosCarnivalAlternateCostSource())
                                .gameAction(StandardGameActions.ravnosCarnivalPlay())
                                .providedGameAction(StandardGameActions.ravnosCarnivalPayBlood()));

                add(cards, CardBuilder.create("101564")
                                .name("Rebel")
                                .type("Master")
                                .trifle()
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, true)));

                add(cards, CardBuilder.create("101569")
                                .name("Recruitment")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101577")
                                .name("Redeem the Lost Soul")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101580")
                                .name("Redline")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101584")
                                .name("Regarhagan's Hold")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101586")
                                .name("Regenerative Blood")
                                .type("Master")
                                .clan("Samedi")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Samedi")))))));

                add(cards, CardBuilder.create("101587")
                                .name("Regent")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .attributeEffect(Attributes.TITLE, Title.REGENT)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasSect(Sect.SABBAT),
                                                                                hasMinCapacity(8)))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> isReady().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> hasSect(Sect.SABBAT)
                                                                                                .test(av.game(), v))
                                                                                .filter(v -> hasMinCapacity(8)
                                                                                                .test(av.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        card.set(Attributes.CONTROLLER,
                                                                                        actionView.controllerId());
                                                                        card.set(Attributes.LOCKED, false);
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        target.attachView(card);
                                                                        game.checkContest(card);
                                                                        target.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101587:enter_combat")
                                                .name("Regent: Enter Combat With Regent")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                .filter(game::hasView)
                                                                                .map(game::getView)
                                                                                .map(host -> isReady().test(game, host)
                                                                                                && !subject.controllerId()
                                                                                                                .equals(host.controllerId()))
                                                                                .orElse(false))
                                                .evaluate((game, av) -> av.provider()
                                                                .flatMap(p -> p.optionalId(Attributes.ATTACHED_TO))
                                                                .ifPresent(hostId -> av.set(Attributes.TARGET_MINION,
                                                                                hostId)))));

                add(cards, CardBuilder.create("101601")
                                .name("Remover")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101607")
                                .name("Research")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101619")
                                .name("Retribution")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101647")
                                .name("Rogue")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101659")
                                .name("Ruins of Charizel")
                                .type("Master")
                                .location()
                                .clan("Baali")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Baali")))))));

                add(cards, CardBuilder.create("101654")
                                .name("R\u00f6tschreck")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("102257")
                                .name("Saulot's Avenging Fist")
                                .type("Master")
                                .clan("Salubri")
                                .poolCost(2)
                                .unique()
                                .archetype()
                                .attributeEffect(Attributes.STRENGTH, 1)
                                .gameAction(StandardGameActions.salubriArchetypeMaster(2, false))
                                .providedGameAction(StandardGameActions.saulotsAvengingFistRush()));

                add(cards, CardBuilder.create("102258")
                                .name("Saulot's Guiding Wisdom")
                                .type("Master")
                                .clan("Salubri")
                                .poolCost(1)
                                .unique()
                                .archetype()
                                .attributeEffect(Attributes.TITLE, Title.VOTES_2)
                                .gameAction(StandardGameActions.salubriArchetypeMaster(1, true))
                                .providedGameAction(StandardGameActions.saulotsGuidingWisdomAbstain())
                                .providedGameAction(StandardGameActions.saulotsGuidingWisdomEndCombat()));

                add(cards, CardBuilder.create("102259")
                                .name("Saulot's Healing Touch")
                                .type("Master")
                                .clan("Salubri")
                                .unique()
                                .archetype()
                                .gameAction(StandardGameActions.salubriArchetypeMaster(0, false))
                                .providedGameAction(StandardGameActions.saulotsHealingTouchHeal()));

                add(cards, CardBuilder.create("101704")
                                .name("Seattle Committee")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101707")
                                .name("Secret Horde")
                                .type("Master")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101710")
                                .name("Secret Passage")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));
        }

        private static void registerPart10(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101711")
                                .name("Secure Haven")
                                .type("Master")
                                .unique()
                                .location()
                                .subtype("Haven")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(
                                                                                anyOf(isReady(), inRegion(
                                                                                                Region.TORPOR)),
                                                                                (game, minion) -> minion.attachedViews()
                                                                                                .stream()
                                                                                                .noneMatch(att -> att
                                                                                                                .isInPlay()
                                                                                                                && !att.isContested()
                                                                                                                && att.optionalCard()
                                                                                                                                .map(c -> "Haven"
                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                                c.get(Card.SUBTYPE)))
                                                                                                                                .orElse(false))))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY, Region.TORPOR)
                                                                .candidates(av -> {
                                                                        UUID ctrlId = av.controllerId();
                                                                        return av.game().views()
                                                                                        .filter(v -> ctrlId.equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isMinion().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> anyOf(isReady(),
                                                                                                        inRegion(Region.TORPOR))
                                                                                                        .test(av.game(), v))
                                                                                        .filter(v -> v.attachedViews()
                                                                                                        .stream()
                                                                                                        .noneMatch(att -> att
                                                                                                                        .isInPlay()
                                                                                                                        && !att.isContested()
                                                                                                                        && att.optionalCard()
                                                                                                                                        .map(c -> "Haven"
                                                                                                                                                        .equalsIgnoreCase(
                                                                                                                                                                        c.get(Card.SUBTYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        View target = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        StandardGameActions.putPlayedMasterInPlay(game, av, target);
                                                }))
                                .trigger(TriggerDefinitionBuilder.create("101711:burn_on_torpor")
                                                .name("Secure Haven: Burn When Host Goes to Torpor")
                                                .onMinionEnterTorpor()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(haven -> {
                                                                        if (!haven.isInPlay() || haven.isContested()) {
                                                                                return;
                                                                        }
                                                                        UUID torporedId = context.subjectId();
                                                                        if (torporedId != null
                                                                                        && haven.optionalId(
                                                                                                        Attributes.ATTACHED_TO)
                                                                                                        .map(torporedId::equals)
                                                                                                        .orElse(false)) {
                                                                                if (game.hasView(torporedId)) {
                                                                                        game.getView(torporedId)
                                                                                                        .detachView(haven);
                                                                                }
                                                                                haven.burn(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        }
                                                                }))));

                add(cards, CardBuilder.create("101719")
                                .name("Sense Vibrations")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101726")
                                .name("Sermon of Caine")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101728")
                                .name("Serpentis")
                                .type("Master")
                                .disciplineMasterEffects("ser")
                                .gameAction(StandardGameActions.disciplineMaster("ser")));

                add(cards, CardBuilder.create("101729")
                                .name("Servitor of Irad")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101748")
                                .name("Shakar")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101749")
                                .name("Shakar: the Hunt")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isBlackHand()))))));

                add(cards, CardBuilder.create("101753")
                                .name("Shanty Town Hunting Ground")
                                .type("Master")
                                .clan("Nosferatu antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Nosferatu antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101768")
                                .name("Shock Troops")
                                .type("Master")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasAnyTitle(Title.ARCHBISHOP,
                                                                                                                Title.CARDINAL,
                                                                                                                Title.REGENT)))))));

                add(cards, CardBuilder.create("101769")
                                .name("Short-Term Investment")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101780")
                                .name("Sight Beyond Sight")
                                .type("Master")
                                .clan("Salubri")
                                .burnOption()
                                .unique()
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Salubri")))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.controlledVampireTargetValidator(
                                                                                allOf(hasClan("Salubri"), anyOf(
                                                                                                isReady(),
                                                                                                isInTorpor()))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION))))));

                add(cards, CardBuilder.create("101802")
                                .name("Slave Auction")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101808")
                                .name("Slum Hunting Ground")
                                .type("Master")
                                .clan("Nosferatu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Nosferatu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101810")
                                .name("Smear Campaign")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.ANARCH)))))));

                add(cards, CardBuilder.create("101811")
                                .name("Smiling Jack, The Anarch")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101811:unlock_counter")
                                                .name("Smiling Jack, The Anarch: Move 1 Pool to Counter")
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
                                                                && activePlayer.id().equals(provider.controllerId())
                                                                && activePlayer.pool() >= 1)
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        PlayerView activePlayer = actionView
                                                                                        .controller()
                                                                                        .as(PlayerView.class);
                                                                        if (activePlayer.pool() >= 1) {
                                                                                StandardGameActions.payPool(game,
                                                                                                activePlayer, 1);
                                                                                card.set(Attributes.COUNTERS,
                                                                                                card.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) + 1);
                                                                        }
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101811:pay_pool")
                                                .name("Smiling Jack: Burn 1 Pool")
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
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && !activePlayer.id().equals(provider.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) > smilingJackPaidThisTurn(provider))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        int counters = card.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        int paid = smilingJackPaidThisTurn(card);
                                                                        if (paid < counters) {
                                                                                card.markUsedThisTurn(
                                                                                                "paid_" + (paid + 1));
                                                                                StandardGameActions.payPool(game,
                                                                                                actionView.controller()
                                                                                                                .as(PlayerView.class),
                                                                                                1);
                                                                                game.reconcile();
                                                                        }
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101811:pay_blood")
                                                .name("Smiling Jack: Burn 1 Blood from Vampire")
                                                .use()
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
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && !activePlayer.id().equals(provider.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) > smilingJackPaidThisTurn(provider)
                                                                && game.views().anyMatch(v -> subject.id().equals(
                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                && isVampire().test(game, v)
                                                                                && v.optionalInteger(Attributes.BLOOD,
                                                                                                0) > 0))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> v.optionalInteger(
                                                                                                Attributes.BLOOD,
                                                                                                0) > 0)
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        int counters = card.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        int paid = smilingJackPaidThisTurn(card);
                                                                        if (paid >= counters) {
                                                                                return;
                                                                        }
                                                                        actionView.optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(v -> {
                                                                                                StandardGameActions
                                                                                                                .payBlood(v, 1);
                                                                                                card.markUsedThisTurn(
                                                                                                                "paid_" + (paid + 1));
                                                                                                game.reconcile();
                                                                                        });
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101811:burn")
                                                .name("Smiling Jack, The Anarch: Burn")
                                                .action(ActionDefinition.builder("101811:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card
                                                                                                .burn(Region.ASH_HEAP)))
                                                                .build())
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("101820")
                                .name("Social Ladder")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101821")
                                .name("Society Hunting Ground")
                                .type("Master")
                                .clan("Toreador")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Toreador", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101822")
                                .name("Society of Leopold")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101823")
                                .name("Sociopath")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

                add(cards, CardBuilder.create("101841")
                                .name("Special Report")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101842")
                                .name("Specialization")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101849")
                                .name("Spirit Summoning Chamber")
                                .type("Master")
                                .location()
                                .clan("Tremere antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Tremere antitribu")))))));

                add(cards, CardBuilder.create("101855")
                                .name("Spontaneous Power")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("101862")
                                .name("Static Virtue")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasSect(
                                                                                                Sect.LAIBON)))))));

                add(cards, CardBuilder.create("101868")
                                .name("Steam Tunnels")
                                .type("Master")
                                .location()
                                .clan("Nosferatu antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Nosferatu antitribu")))))));

                add(cards, CardBuilder.create("101877")
                                .name("Storage Annex")
                                .type("Master")
                                .location()
                                .gameAction(StandardGameActions.storageAnnexPlay())
                                .providedGameAction(StandardGameActions.storageAnnexExchange()));

                add(cards, CardBuilder.create("101878")
                                .name("Storm Sewers")
                                .type("Master")
                                .location()
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))));

                add(cards, CardBuilder.create("101879")
                                .name("Strained Vitae Supply")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101884")
                                .name("Striga")
                                .type("Master")
                                .trifle()
                                .disciplineMasterEffects("str")
                                .gameAction(StandardGameActions.disciplineMaster("str")));

                add(cards, CardBuilder.create("101890")
                                .name("Subdued by the Blood")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("101893")
                                .name("Succubus Club")
                                .type("Master")
                                .location()
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101896")
                                .name("Sudden Reversal")
                                .type("Master")
                                .gameAction(StandardGameActions.suddenReversal()));

                add(cards, CardBuilder.create("101904")
                                .name("Sunset Strip, Hollywood")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101912")
                                .name("Svadharma")
                                .type("Master")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ravnos")))))));

                add(cards, CardBuilder.create("101917")
                                .name("Swiss Cut")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("101924")
                                .name("Tabriz Assembly")
                                .type("Master")
                                .clan("True Brujah")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("True Brujah")))))));

                add(cards, CardBuilder.create("101927")
                                .name("Tajdid")
                                .type("Master")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("101933")
                                .name("Talons of the Dead")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Gangrel antitribu")))))));

                add(cards, CardBuilder.create("101953")
                                .name("Temple Hunting Ground")
                                .type("Master")
                                .clan("Ministry")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ministry", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("101955")
                                .name("Temptation of Greater Power")
                                .type("Master")
                                .poolCost(3)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(3),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasTitle(
                                                                                                Title.JUSTICAR)))))));
        }

        private static void registerPart11(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101956")
                                .name("Tend the Flock")
                                .type("Master")
                                .clan("Baali")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Baali")))))));

                add(cards, CardBuilder.create("101958")
                                .name("Tension in the Ranks")
                                .type("Master")
                                .unique()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(StandardGameActions.tensionInTheRanksBurn())
                                .trigger(TriggerDefinitionBuilder.create("101958:minion_leave_ready")
                                                .name("Tension in the Ranks: Burn 1 Pool on Ready Minion Burned or Torporized")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> {
                                                        Region toRegion = context.toRegion().orElse(null);
                                                        if (toRegion != Region.TORPOR && toRegion != Region.ASH_HEAP) {
                                                                return;
                                                        }
                                                        context.previousControllerId()
                                                                        .filter(game::hasView)
                                                                        .map(id -> game.getView(id, PlayerView.class))
                                                                        .filter(ctrl -> !ctrl.isOusted())
                                                                        .ifPresent(ctrl -> StandardGameActions
                                                                                        .payPool(game, ctrl, 1));
                                                })));

                add(cards, CardBuilder.create("102343")
                                .name("Terrifying Visage")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                existsViewMatching(allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasPath("Cathari"),
                                                                                (game, v) -> v != null
                                                                                                && v.attachedViews().stream()
                                                                                                                .noneMatch(att -> att.isInPlay()
                                                                                                                                && "102343".equals(att
                                                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                                                .orElse(null)))))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> isReady().test(av.game(), v)
                                                                                                && isVampire().test(av.game(), v)
                                                                                                && hasPath("Cathari").test(av.game(), v)
                                                                                                && v.attachedViews().stream()
                                                                                                                .noneMatch(att -> att.isInPlay()
                                                                                                                                && "102343".equals(att
                                                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                                                .orElse(null))))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                                                        card.set(Attributes.CONTROLLER, target.controllerId());
                                                        card.moveTo(Region.IN_PLAY);
                                                        target.attachView(card);
                                                        target.reconcile();
                                                        av.controller().as(PlayerView.class).reconcile();
                                                }))));

                add(cards, CardBuilder.create("101965")
                                .name("Thaumaturgy")
                                .type("Master")
                                .disciplineMasterEffects("tha")
                                .gameAction(StandardGameActions.disciplineMaster("tha")));

                add(cards, CardBuilder.create("100023")
                                .name("The Admonitions")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100052")
                                .name("The Anarch Free Press")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(),
                                                                                                hasSect(Sect.ANARCH)))))
                                                .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                .ifPresent(p -> StandardGameActions
                                                                                .putPlayedMasterInPlay(game, av, p))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100052:intercept")
                                                .name("The Anarch Free Press: +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from The Anarch Free Press"))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate(av -> av.provider()
                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("100096")
                                .name("The Art of Love")
                                .type("Master")
                                .clan("Toreador antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Toreador antitribu")))))));

                add(cards, CardBuilder.create("100098")
                                .name("The Art of Pain")
                                .type("Master")
                                .clan("Toreador antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Toreador antitribu")))))));

                add(cards, CardBuilder.create("100135")
                                .name("The Barrens")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100135:use")
                                                .name("The Barrens: Discard and Draw")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isActivePlayer(),
                                                                (game, subject) -> subject instanceof PlayerView pv
                                                                                && !pv.hand().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.handCardArgumentValidator())
                                                .evaluate((game, actionView) -> {
                                                        actionView.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                        Optional.ofNullable(actionView.controller())
                                                                        .filter(PlayerView.class::isInstance)
                                                                        .map(PlayerView.class::cast)
                                                                        .ifPresent(player -> {
                                                                                UUID targetCardId = actionView
                                                                                                .mandatoryId(Attributes.TARGET_CARD);
                                                                                player.discardCard(targetCardId);
                                                                                player.drawCard();
                                                                        });
                                                })));

                add(cards, CardBuilder.create("100172")
                                .name("The Black Throne")
                                .type("Master")
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("102236")
                                .name("The British Museum, London")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("100348")
                                .name("The Church of Vindicated Faith")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isImbued()))))));

                add(cards, CardBuilder.create("100435")
                                .name("The Coven")
                                .type("Master")
                                .unique()
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                        player);
                                                        actionView.subject().ifPresent(card -> {
                                                                game.checkContest(card);
                                                                card.syncProvidedGameActions();
                                                        });
                                                }))
                                .providedGameAction(StandardGameActions.theCovenAddBlood())
                                .trigger(TriggerDefinitionBuilder.create("100435:handoff")
                                                .name("The Coven (Discard Handoff)")
                                                .onPhaseBegin(Phase.DISCARD)
                                                .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.subject(game)
                                                                .map(v -> v.as(PlayerView.class))
                                                                .ifPresent(ctrl -> trigger.source(game)
                                                                                .filter(coven -> coven.isInPlay()
                                                                                                && !coven.isContested())
                                                                                .ifPresent(coven -> ctrl.optionalId(
                                                                                                Attributes.PREDATOR)
                                                                                                .flatMap(predId -> game
                                                                                                                .views()
                                                                                                                .filter(v -> predId
                                                                                                                                .equals(v.id()))
                                                                                                                .filter(PlayerView.class::isInstance)
                                                                                                                .map(PlayerView.class::cast)
                                                                                                                .findFirst())
                                                                                                .ifPresent(predator -> {
                                                                                                        coven.set(Attributes.CONTROLLER,
                                                                                                                        predator.id());
                                                                                                        coven.set(Attributes.ATTACHED_TO,
                                                                                                                        predator.id());
                                                                                                        coven.syncProvidedGameActions();
                                                                                                        ctrl.reconcile();
                                                                                                        predator.reconcile();
                                                                                                }))))));

                add(cards, CardBuilder.create("100449")
                                .name("The Crocodile Temple")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("100490")
                                .name("The Damned")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("100543")
                                .name("The Diamond Thunderbolt")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("100656")
                                .name("The Erciyes Fragments")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("100667")
                                .name("The Eternals of Sirius")
                                .type("Master")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(4)))));

                add(cards, CardBuilder.create("100945")
                                .name("The Hungry Coyote")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null)));

                add(cards, CardBuilder.create("100946")
                                .name("The Hunt Club")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101042")
                                .name("The Khabar: Community")
                                .type("Master")
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("101070")
                                .name("The Labyrinth")
                                .type("Master")
                                .clan("Nosferatu")
                                .poolCost(1)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101070:use")
                                                .name("The Labyrinth: +1 Stealth")
                                                .modifier(ActionEffectDefinition.modifier()
                                                                .delta(Attributes.STEALTH, 1,
                                                                                "+1 stealth from The Labyrinth"))
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(isActingMinion(), canGainStealth()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate(av -> av.provider().ifPresent(
                                                                provider -> provider.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("101110")
                                .name("The Line")
                                .type("Master")
                                .unique()
                                .location()
                                .alternateCostSource(StandardGameActions.theLineAlternateCostSource())
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(StandardGameActions.theLinePayBlood())
                                .providedGameAction(StandardGameActions.stealLocationAction(
                                                StandardGameActions.THE_LINE_STEAL,
                                                "Steal The Line",
                                                isVampire(),
                                                null)));

                add(cards, CardBuilder.create("101127")
                                .name("The Louvre, Paris")
                                .type("Master")
                                .location()
                                .clan("Toreador")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Toreador")))))));

                add(cards, CardBuilder.create("101157")
                                .name("The Malkavian Seven Miseries")
                                .type("Master")
                                .clan("Malkavian")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Malkavian")))))));

                add(cards, CardBuilder.create("101172")
                                .name("The Marrakesh Codex")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101187")
                                .name("The Mausoleum, Venice")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Giovanni")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1, controlsMinionMatching(allOf(isReady(), hasClan("Giovanni")))))
                                .providedGameAction(StandardGameActions.mausoleumVeniceVotes()));

                add(cards, CardBuilder.create("102240")
                                .name("The Mithraeum, London")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101355")
                                .name("The Parthenon")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.parthenonExtraMaster()));

                add(cards, CardBuilder.create("101358")
                                .name("The Path of Blood")
                                .type("Master")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("101359")
                                .name("The Path of Bone")
                                .type("Master")
                                .clan("Giovanni")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("101362")
                                .name("The Path of Harmony")
                                .type("Master")
                                .clan("Ahrimane")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ahrimane")))))));

                add(cards, CardBuilder.create("101363")
                                .name("The Path of Lilith")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("101364")
                                .name("The Path of Metamorphosis")
                                .type("Master")
                                .clan("Tzimisce")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Tzimisce")))))));

                add(cards, CardBuilder.create("101365")
                                .name("The Path of Night")
                                .type("Master")
                                .clan("Lasombra")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Lasombra")))))));

                add(cards, CardBuilder.create("101366")
                                .name("The Path of Paradox")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ravnos")))))));

                add(cards, CardBuilder.create("101367")
                                .name("The Path of Retribution")
                                .type("Master")
                                .clan("Salubri antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Salubri antitribu")))))));

                add(cards, CardBuilder.create("101368")
                                .name("The Path of Service")
                                .type("Master")
                                .clan("Gargoyle")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Gargoyle")))))));

                add(cards, CardBuilder.create("101369")
                                .name("The Path of Tears")
                                .type("Master")
                                .clan("Salubri")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Salubri")))))));

                add(cards, CardBuilder.create("101373")
                                .name("The Path of Typhon")
                                .type("Master")
                                .clan("Ministry")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));
        }

        private static void registerPart12(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101370")
                                .name("The Path of the Feral Heart")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Gangrel antitribu")))))));

                add(cards, CardBuilder.create("101536")
                                .name("The Rack")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.rackPlay())
                                .providedGameAction(StandardGameActions.rackGainBlood())
                                .providedGameAction(StandardGameActions.rackSteal()));

                add(cards, CardBuilder.create("101562")
                                .name("The Realm of the Black Sun")
                                .type("Master")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ministry")))))));

                add(cards, CardBuilder.create("101653")
                                .name("The Rose Foundation")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("101662")
                                .name("The Rumor Mill, Tabloid Newspaper")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(StandardGameActions.rumorMillChoose())
                                .providedGameAction(StandardGameActions.rumorMillIntercept()));

                add(cards, CardBuilder.create("101708")
                                .name("The Secret Library of Alexandria")
                                .type("Master")
                                .location()
                                .clan("Nosferatu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))));

                add(cards, CardBuilder.create("102244")
                                .name("The Shard, London")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .alternateCostSource(StandardGameActions.theShardAlternateCostSource())
                                .gameAction(StandardGameActions.locationPlay(2, null))
                                .providedGameAction(StandardGameActions.theShardPayPool())
                                .providedGameAction(StandardGameActions.theShardPayBlood())
                                .providedGameAction(StandardGameActions.stealLocationAction(
                                                StandardGameActions.THE_SHARD_STEAL,
                                                "Steal The Shard, London",
                                                isVampire(),
                                                (g, a) -> a.actingMinion()
                                                                .filter(m -> hasClan("Ventrue").test(g, m))
                                                                .isPresent() ? 1 : 0)));

                add(cards, CardBuilder.create("101800")
                                .name("The Slaughterhouse")
                                .type("Master")
                                .location()
                                .clan("Harbinger of Skulls")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(StandardGameActions.locationPlay(
                                                1,
                                                controlsMinionMatching(
                                                                allOf(isReady(), hasClan("Harbinger of Skulls")))))
                                .providedGameAction(StandardGameActions.slaughterhouseBurnLibrary()));

                add(cards, CardBuilder.create("101839")
                                .name("The Spawning Pool")
                                .type("Master")
                                .location()
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))));

                add(cards, CardBuilder.create("101881")
                                .name("The Stranger Among Us")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102017")
                                .name("The Treatment")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ravnos")))))));

                add(cards, CardBuilder.create("101968")
                                .name("Therbold Realty")
                                .type("Master")
                                .unique()
                                .location()
                                .costModifier(StandardGameActions.therboldRealtyCostModifier())
                                .gameAction(StandardGameActions.locationPlay(0, null)));

                add(cards, CardBuilder.create("101969")
                                .name("Thicker than Blood")
                                .type("Master")
                                .clan("Blood Brother")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Blood Brother")))))));

                add(cards, CardBuilder.create("101980")
                                .name("Threestar Cab Company")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .poolCost(3)
                                .gameAction(StandardGameActions.locationPlay(3, null))
                                .providedGameAction(StandardGameActions.threestarAddBlood())
                                .providedGameAction(StandardGameActions.threestarToPool())
                                .providedGameAction(StandardGameActions.threestarToVampire()));

                add(cards, CardBuilder.create("101987")
                                .name("Tomb of Rameses III")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(3)))));

                add(cards, CardBuilder.create("101989")
                                .name("Toreador Grand Ball")
                                .type("Master")
                                .clan("Toreador")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                (game, subject) -> game != null && subject != null
                                                                                && game.views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY)
                                                                                                .filter(v -> subject
                                                                                                                .id()
                                                                                                                .equals(
                                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .filter(v -> hasClan(
                                                                                                                "Toreador")
                                                                                                                .test(game, v))
                                                                                                .count() >= 2))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> hasClan("Toreador")
                                                                                                .test(av.game(), v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .argumentValidator(Attributes.TARGET_MINION_2, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID firstId = av.optionalId(Attributes.TARGET_MINION)
                                                                                .orElse(null);
                                                                if (targetId.equals(firstId)) {
                                                                        return false;
                                                                }
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY)
                                                                                .filter(v -> av.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> hasClan("Toreador")
                                                                                                .test(av.game(), v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        UUID lockedId = actionView.optionalId(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .orElse(null);
                                                                        UUID unblockableId = actionView.optionalId(
                                                                                        Attributes.TARGET_MINION_2)
                                                                                        .orElse(null);
                                                                        if (lockedId == null || unblockableId == null) {
                                                                                return;
                                                                        }
                                                                        game.views().filter(
                                                                                        v -> lockedId.equals(v.id()))
                                                                                        .findFirst()
                                                                                        .ifPresent(v -> v.set(
                                                                                                        Attributes.LOCKED,
                                                                                                        true));
                                                                        card.set(Attributes.GRAND_BALL_LOCKED_VAMPIRE,
                                                                                        lockedId);
                                                                        card.set(Attributes.GRAND_BALL_UNBLOCKABLE_VAMPIRE,
                                                                                        unblockableId);
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101989:burn")
                                                .name("Toreador Grand Ball: Burn")
                                                .action(ActionDefinition.builder("101989:burn")
                                                                .baseStealth((game, action) -> action.actingMinion()
                                                                                .filter(actor -> hasClan("Nosferatu")
                                                                                                .test(game, actor))
                                                                                .map(ignored -> -1)
                                                                                .orElse(0))
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card
                                                                                                .burn(Region.ASH_HEAP)))
                                                                .build())
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("102001")
                                .name("Tower of London")
                                .type("Master")
                                .location()
                                .clan("Giovanni")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Giovanni")))))));

                add(cards, CardBuilder.create("102002")
                                .name("Toy Chest Test")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(
                                                                                                isReady(),
                                                                                                isVampire(),
                                                                                                hasSect(Sect.SABBAT),
                                                                                                hasMinCapacity(5)))))));

                add(cards, CardBuilder.create("102005")
                                .name("Traditionalist")
                                .type("Master")
                                .trifle()
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

                add(cards, CardBuilder.create("102006")
                                .name("Tragic Love Affair")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102009")
                                .name("Transcendent Laibon")
                                .type("Master")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102018")
                                .name("Treaty of Laibach")
                                .type("Master")
                                .clan("Ministry / Tremere")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Ministry"))),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Tremere")))))));

                add(cards, CardBuilder.create("102020")
                                .name("Tremere Convocation")
                                .type("Master")
                                .clan("Tremere")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Tremere")))))));

                add(cards, CardBuilder.create("102023")
                                .name("Tribute to the Master")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        int gained = 0;
                                                        for (View v : game.views()
                                                                        .filter(v -> v.optionalId(Attributes.CONTROLLER)
                                                                                        .map(player.id()::equals)
                                                                                        .orElse(false))
                                                                        .filter(v -> isVampire().test(game, v)
                                                                                        && isReady().test(game, v)
                                                                                        && v.optionalInteger(
                                                                                                        Attributes.BLOOD,
                                                                                                        0) >= 1)
                                                                        .toList()) {
                                                                StandardGameActions.payBlood(v, 1);
                                                                gained++;
                                                        }
                                                        if (gained > 0) {
                                                                player.set(Attributes.POOL, player.pool() + gained);
                                                        }
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("102027")
                                .name("Trophy: Chosen")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102028")
                                .name("Trophy: Clan Respect")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102029")
                                .name("Trophy: Diablerie")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102030")
                                .name("Trophy: Discipline")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102031")
                                .name("Trophy: Domain")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102032")
                                .name("Trophy: Hunting Ground")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102033")
                                .name("Trophy: Library")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102034")
                                .name("Trophy: No Questions")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102035")
                                .name("Trophy: Progeny")
                                .type("Master")
                                .capacity(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102036")
                                .name("Trophy: Retainers")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102037")
                                .name("Trophy: Revered")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102038")
                                .name("Trophy: Safe Passage")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102039")
                                .name("Trophy: Wealth")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102040")
                                .name("True Faith")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102049")
                                .name("Twilight Camp")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102050")
                                .name("Twisted Forest")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Gangrel antitribu")
                                .poolCost(2)
                                .gameAction(StandardGameActions.locationPlay(
                                                2,
                                                controlsMinionMatching(allOf(isReady(), hasClan("Gangrel antitribu")))))
                                .providedGameAction(StandardGameActions.locationStealthUse(
                                                StandardGameActions.TWISTED_FOREST_STEALTH,
                                                "Twisted Forest",
                                                hasClan("Gangrel antitribu"),
                                                true)));
        }

        private static void registerPart13(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102052")
                                .name("Two Wrongs")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("102055")
                                .name("Unacceptable Appearance")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102066")
                                .name("Underworld Hunting Ground")
                                .type("Master")
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Banu Haqim", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("102345")
                                .name("Unholy Sacrament")
                                .type("Master")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(3),
                                                                hasUncontrolledVampireMatching(allOf(
                                                                                hasSect(Sect.SABBAT), isTitled()))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.UNCONTROLLED)
                                                                .candidates(actionView -> actionView.game().views()
                                                                                .filter(v -> actionView.controllerId()
                                                                                                .equals(v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.UNCONTROLLED)
                                                                                .filter(v -> isVampire().test(
                                                                                                actionView.game(), v))
                                                                                .filter(v -> hasSect(Sect.SABBAT).test(
                                                                                                actionView.game(), v))
                                                                                .filter(v -> isTitled().test(
                                                                                                actionView.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, actionView) -> {
                                                        View target = game.getView(actionView
                                                                        .mandatoryId(Attributes.TARGET_CARD));
                                                        if (target.optionalEnum(Attributes.REGION, Region.class,
                                                                        null) == Region.UNCONTROLLED) {
                                                                StandardGameActions.gainBlood(target, 3);
                                                        }
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("102074")
                                .name("Unity")
                                .type("Master")
                                .clan("Visionary")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isImbued(), hasClan(
                                                                                                "Visionary")))))));

                add(cards, CardBuilder.create("102075")
                                .name("University Hunting Ground")
                                .type("Master")
                                .clan("Tremere antitribu")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Tremere antitribu", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("102080")
                                .name("Unnatural Disaster")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(2)))));

                add(cards, CardBuilder.create("102084")
                                .name("Uptown Hunting Ground")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("102086")
                                .name("Using the Advantage")
                                .type("Master")
                                .clan("Nosferatu antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Nosferatu antitribu")))))));

                add(cards, CardBuilder.create("102088")
                                .name("Vampiric Disease")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102092")
                                .name("Vast Wealth")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102092:equip")
                                                .name("Vast Wealth: Equip from Library")
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EQUIP)
                                                                .resolveAction(StandardGameActions::resolveVastWealthEquip))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(provider -> provider.set(Attributes.LOCKED,
                                                                                true)))));

                add(cards, CardBuilder.create("102108")
                                .name("Ventrue Directorate Assembly")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Ventrue")))))));

                add(cards, CardBuilder.create("102109")
                                .name("Ventrue Headquarters")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Ventrue")))))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102109:use")
                                                .name("Ventrue Headquarters: Cast 3 Votes")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject instanceof PlayerView player
                                                                && provider.controllerId().equals(player.id()))
                                                .argument(OptionChoiceArgument
                                                                .builder(Attributes.VOTE_SIDE,
                                                                                ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                .options(List.of(
                                                                                new ArgumentPromptSpec.OptionItem(
                                                                                                VoteSide.FOR.name(),
                                                                                                "For"),
                                                                                new ArgumentPromptSpec.OptionItem(
                                                                                                VoteSide.AGAINST.name(),
                                                                                                "Against")))
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        VoteSide side = VoteSide.valueOf(
                                                                                        actionView.mandatoryString(
                                                                                                        Attributes.VOTE_SIDE)
                                                                                                        .toUpperCase());
                                                                        game.view().currentReferendum().ifPresent(
                                                                                        ref -> ref.castDirectVotes(
                                                                                                        actionView.controller()
                                                                                                                        .id(),
                                                                                                        provider.id(),
                                                                                                        side, 3));
                                                                }))));

                add(cards, CardBuilder.create("102110")
                                .name("Ventrue Investment")
                                .type("Master")
                                .clan("Ventrue antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan(
                                                                                                "Ventrue antitribu")))))));

                add(cards, CardBuilder.create("102113")
                                .name("Vessel")
                                .type("Master")
                                .trifle()
                                .poolCost(1)
                                .gameAction(StandardGameActions.vesselMaster())
                                .providedGameAction(StandardGameActions.vesselBloodToPool())
                                .providedGameAction(StandardGameActions.vesselPoolToBlood()));

                add(cards, CardBuilder.create("102116")
                                .name("Vicissitude")
                                .type("Master")
                                .disciplineMasterEffects("vic")
                                .gameAction(StandardGameActions.disciplineMaster("vic")));

                add(cards, CardBuilder.create("102117")
                                .name("Vicissitude Poisoning")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102119")
                                .name("Vigil: The Thin Line")
                                .type("Master")
                                .clan("Defender")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isImbued(), hasClan(
                                                                                                "Defender")))))));

                add(cards, CardBuilder.create("102121")
                                .name("Villein")
                                .type("Master")
                                .trifle()
                                .gameAction(StandardGameActions.villeinMaster()));

                add(cards, CardBuilder.create("102123")
                                .name("Virolax Facility")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102126")
                                .name("Visit from the Capuchin")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.set(Attributes.COUNTERS, 4);
                                                                        card.set(Attributes.CAPUCHIN_SKIP_SELF_REPLACE,
                                                                                        true);
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102126:replace_draw")
                                                .name("Visit from the Capuchin: Burn Counter Instead of Replacing")
                                                .use()
                                                .replacementDraw()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (subject == null) {
                                                                return false;
                                                        }
                                                        View cap = provider != null
                                                                        ? provider
                                                                        : game.views()
                                                                                        .filter(v -> v.isInPlay() && !v
                                                                                                        .isContested())
                                                                                        .filter(v -> subject.id()
                                                                                                        .equals(
                                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> "102126".equals(
                                                                                                        v.optionalString(
                                                                                                                        Attributes.CARD_ID)
                                                                                                                        .orElse(null)))
                                                                                        .findFirst()
                                                                                        .orElse(null);
                                                        return cap != null
                                                                        && cap.isInPlay()
                                                                        && !cap.isContested()
                                                                        && subject.id().equals(cap.controllerId())
                                                                        && cap.optionalInteger(Attributes.COUNTERS,
                                                                                        0) > 0;
                                                })
                                                .evaluate((game, actionView) -> {
                                                        View cap = actionView.provider().orElseGet(() -> game.views()
                                                                        .filter(v -> v.isInPlay() && !v.isContested())
                                                                        .filter(v -> actionView.controllerId().equals(
                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                        .filter(v -> "102126".equals(
                                                                                        v.optionalString(
                                                                                                        Attributes.CARD_ID)
                                                                                                        .orElse(null)))
                                                                        .findFirst()
                                                                        .orElse(null));
                                                        if (cap != null) {
                                                                int remaining = cap.optionalInteger(Attributes.COUNTERS,
                                                                                0) - 1;
                                                                if (remaining <= 0) {
                                                                        cap.set(Attributes.COUNTERS, 0);
                                                                        cap.burn(Region.ASH_HEAP);
                                                                } else {
                                                                        cap.set(Attributes.COUNTERS, remaining);
                                                                }
                                                                game.reconcile();
                                                        }
                                                })));

                add(cards, CardBuilder.create("102132")
                                .name("Vox Domini")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("102133")
                                .name("Vox Senis")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("102134")
                                .name("Vulnerability")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102189")
                                .name("WMRH Talk Radio")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(StandardGameActions.wmrhIntercept()));

                add(cards, CardBuilder.create("102142")
                                .name("Wall Street Night, Financial Newspaper")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, null))
                                .providedGameAction(GameActionDefinitionBuilder.create("102142:intercept")
                                                .name("Wall Street Night: Lock for +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from Wall Street Night"))
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentAction()
                                                                                                .filter(a -> !a.isDirected())
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102142:steal_investment")
                                                .name("Wall Street Night: Move 1 Counter from Investment Card to Pool")
                                                .action(ActionDefinition.builder("102142:steal_investment")
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.targetCard()
                                                                                .filter(inv -> inv.isInPlay()
                                                                                                && !inv.isContested()
                                                                                                && inv.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) >= 1)
                                                                                .ifPresent(inv -> action.actingPlayer()
                                                                                                .ifPresent(player -> {
                                                                                                        inv.set(Attributes.COUNTERS,
                                                                                                                        inv.optionalInteger(
                                                                                                                                        Attributes.COUNTERS,
                                                                                                                                        0)
                                                                                                                                        - 1);
                                                                                                        player.set(Attributes.POOL,
                                                                                                                        player.pool() + 1);
                                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                                        "moved 1 counter from investment to pool");
                                                                                                }))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.IN_PLAY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested())
                                                                                .filter(v -> v.optionalInteger(
                                                                                                Attributes.COUNTERS,
                                                                                                0) >= 1)
                                                                                .filter(v -> {
                                                                                        String cid = v.optionalString(
                                                                                                        Attributes.CARD_ID)
                                                                                                        .orElse("");
                                                                                        return "101502".equals(cid)
                                                                                                        || "101707".equals(
                                                                                                                        cid)
                                                                                                        || "101769".equals(
                                                                                                                        cid)
                                                                                                        || "101917".equals(
                                                                                                                        cid)
                                                                                                        || "102110".equals(
                                                                                                                        cid);
                                                                                })
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && game.views()
                                                                                .anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) >= 1
                                                                                                && java.util.Set.of(
                                                                                                                "101502",
                                                                                                                "101707",
                                                                                                                "101769",
                                                                                                                "101917",
                                                                                                                "102110")
                                                                                                                .contains(v.optionalString(
                                                                                                                                Attributes.CARD_ID)
                                                                                                                                .orElse("")))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("102147")
                                .name("Warning Sirens")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));

                add(cards, CardBuilder.create("102149")
                                .name("Warsaw Station")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Nosferatu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(2),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102149:unlock_nosferatu")
                                                .name("Warsaw Station: Unlock Acting Nosferatu After Successful Undirected Action")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED,
                                                                                        false)
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        if (action == null || action.isDirected()
                                                                        || action.optionalBoolean(
                                                                                        Attributes.WARSAW_STATION_UNLOCK,
                                                                                        false)) {
                                                                return false;
                                                        }
                                                        return action.actingMinion()
                                                                        .filter(actor -> hasClan("Nosferatu").test(game,
                                                                                        actor))
                                                                        .isPresent();
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> game.view().currentAction()
                                                                                .ifPresent(action -> {
                                                                                        card.set(Attributes.LOCKED,
                                                                                                        true);
                                                                                        action.set(Attributes.WARSAW_STATION_UNLOCK,
                                                                                                        true);
                                                                                        game.reconcile();
                                                                                }))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102149:rescue_torpor")
                                                .name("Warsaw Station: Burn to Move Nosferatu from Torpor to Ready")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId())
                                                                && game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.TORPOR
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Nosferatu").test(game, v)))
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR)
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> hasClan("Nosferatu")
                                                                                                .test(av.game(), v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(vamp -> {
                                                                                        card.burn(Region.ASH_HEAP);
                                                                                        vamp.moveTo(Region.READY);
                                                                                        game.reconcile();
                                                                                })))));

                add(cards, CardBuilder.create("102150")
                                .name("Warzone Hunting Ground")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("102151")
                                .name("Wash")
                                .type("Master")
                                .trifle()
                                .gameAction(StandardGameActions.wash()));

                add(cards, CardBuilder.create("102152")
                                .name("Wasserschloss Anif, Austria")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Tremere")
                                .gameAction(StandardGameActions.locationPlay(
                                                0, controlsMinionMatching(allOf(isReady(), hasClan("Tremere")))))
                                .providedGameAction(StandardGameActions.wasserschlossAddBlood())
                                .providedGameAction(StandardGameActions.wasserschlossToUncontrolled())
                                .providedGameAction(StandardGameActions.wasserschlossBurn()));

                add(cards, CardBuilder.create("102153")
                                .name("Waste Management Operation")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Brujah antitribu")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(
                                                1,
                                                controlsMinionMatching(allOf(isReady(), hasClan("Brujah antitribu")))))
                                .providedGameAction(StandardGameActions.wasteManagementReturn()));

                add(cards, CardBuilder.create("102155")
                                .name("Watchtower: Chosen are Called")
                                .type("Master")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102156")
                                .name("Watchtower: Four Ride Forth")
                                .type("Master")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102158")
                                .name("Watchtower: The Wolves Feed")
                                .type("Master")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102166")
                                .name("Week of Nightmares")
                                .type("Master")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), hasClan("Ravnos"))),
                                                                (game, subject) -> !game.view().optionalBoolean(
                                                                                Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                false)))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> {
                                                                        game.view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                        true);
                                                                        StandardGameActions.putPlayedMasterInPlay(game,
                                                                                        actionView, player);
                                                                        actionView.provider()
                                                                                        .ifPresent(card -> card.set(
                                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                                        10));
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102166:hunt")
                                                .name("Week of Nightmares: Steal 1 Blood from Another Ravnos")
                                                .action(ActionDefinition.builder("102166:hunt")
                                                                .hunt()
                                                                .directed(true)
                                                                .baseStealth(1)
                                                                .resolveAction((game, action) -> {
                                                                        View actor = action.actingMinion().orElse(null);
                                                                        View target = action.targetMinion()
                                                                                        .orElse(null);
                                                                        if (actor != null && target != null
                                                                                        && canPayBlood(1).test(game,
                                                                                                        target)) {
                                                                                StandardGameActions.payBlood(target, 1);
                                                                                StandardGameActions.gainBloodCapped(
                                                                                                actor, 1);
                                                                        }
                                                                })
                                                                .build())
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                                                && game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.READY
                                                                                && !v.isContested()
                                                                                && !v.id().equals(subject.id())
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Ravnos").test(game, v)
                                                                                && canPayBlood(1).test(game, v))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.subject()
                                                                                .map(actor -> av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                                && !v.isContested()
                                                                                                                && !v.id().equals(
                                                                                                                                actor.id())
                                                                                                                && isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                && hasClan("Ravnos")
                                                                                                                                .test(av.game(), v)
                                                                                                                && canPayBlood(1)
                                                                                                                                .test(av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102166:move_counter")
                                                .name("Week of Nightmares: Move Nightmare Counter to a Ravnos")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalInteger(
                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                        0) <= 0
                                                                        || subject == null
                                                                        || !subject.id().equals(
                                                                                        game.view().activePlayerId())
                                                                        || game.view().phase() != Phase.UNLOCK) {
                                                                return false;
                                                        }
                                                        String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                        + ":" + subject.id();
                                                        if (marker.equals(game.view()
                                                                        .optionalString(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN)
                                                                        .orElse(null))) {
                                                                return false;
                                                        }
                                                        return game.views().anyMatch(v -> v.isInPlay()
                                                                        && !v.isContested()
                                                                        && isVampire().test(game, v)
                                                                        && hasClan("Ravnos").test(game, v));
                                                })
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                .regions(Region.READY, Region.TORPOR)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && isVampire().test(av
                                                                                                                .game(),
                                                                                                                v)
                                                                                                && hasClan("Ravnos")
                                                                                                                .test(av.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                        + ":" + av.controllerId();
                                                        game.view().set(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN,
                                                                        marker);
                                                        int remaining = Math.max(
                                                                        0,
                                                                        provider.optionalInteger(
                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                        0) - 1);
                                                        provider.set(Attributes.NIGHTMARE_COUNTERS, remaining);
                                                        View target = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        target.set(Attributes.NIGHTMARE_COUNTERS,
                                                                        target.optionalInteger(
                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                        0) + 1);
                                                        if (remaining <= 0) {
                                                                game.views()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && isVampire().test(
                                                                                                                game, v)
                                                                                                && hasClan("Ravnos")
                                                                                                                .test(game, v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                                0) > 0)
                                                                                .toList()
                                                                                .forEach(ravnos -> {
                                                                                        int counters = ravnos
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                                                        0);
                                                                                        ravnos.set(Attributes.NIGHTMARE_COUNTERS,
                                                                                                        (String) null);
                                                                                        if (ravnos.optionalInteger(
                                                                                                        Attributes.BLOOD,
                                                                                                        0) >= counters) {
                                                                                                StandardGameActions
                                                                                                                .payBlood(ravnos,
                                                                                                                                counters);
                                                                                        } else {
                                                                                                game.queue().push(Events
                                                                                                                .changeMinionRegion(
                                                                                                                                ravnos.id(),
                                                                                                                                Region.ASH_HEAP,
                                                                                                                                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                                        }
                                                                                });
                                                                PlayerView owner = game.view()
                                                                                .player(provider.ownerId());
                                                                provider.set(Attributes.INDEX, owner.ashHeap().size());
                                                                provider.moveTo(Region.ASH_HEAP);
                                                                owner.reconcile();
                                                        }
                                                }))));

                add(cards, CardBuilder.create("102167")
                                .name("Weeping Stone")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(3)
                                .attributeEffect(Attributes.HAND_SIZE, 1)
                                .gameAction(StandardGameActions.locationPlay(3, null))
                                .providedGameAction(StandardGameActions.weepingStoneGainBlood())
                                .providedGameAction(StandardGameActions.weepingStoneBurn()));

                add(cards, CardBuilder.create("102176")
                                .name("Whispers of the Nictuku")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102180")
                                .name("Wider View")
                                .type("Master")
                                .trifle()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))
                                                .evaluate((game, actionView) -> {
                                                        PlayerView player = actionView.controller()
                                                                        .as(PlayerView.class);
                                                        StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                        player);
                                                        actionView.subject().ifPresent(View::syncProvidedGameActions);
                                                }))
                                .providedGameAction(StandardGameActions.widerViewCycleCrypt())
                                .providedGameAction(StandardGameActions.widerViewBurnForPool()));

                add(cards, CardBuilder.create("102198")
                                .name("XTC-Laced Blood")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .assignable(isPlayer())));
        }

        private static void registerPart14(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102199")
                                .name("Yawp Court")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(StandardGameActions.locationPlay(
                                                0,
                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                hasSect(Sect.SABBAT))))));

                add(cards, CardBuilder.create("102201")
                                .name("Yoruba Shrine")
                                .type("Master")
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Banu Haqim")))))));

                add(cards, CardBuilder.create("102207")
                                .name("Zillah's Valley")
                                .type("Master")
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(5),
                                                                hasUncontrolledVampireMatching(hasMinCapacity(8))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.UNCONTROLLED)
                                                                .candidates(actionView -> actionView.game().views()
                                                                                .filter(v -> actionView.controllerId()
                                                                                                .equals(v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.UNCONTROLLED)
                                                                                .filter(v -> isVampire().test(
                                                                                                actionView.game(), v))
                                                                                .filter(v -> hasMinCapacity(8).test(
                                                                                                actionView.game(), v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, actionView) -> {
                                                        View target = game.getView(
                                                                        actionView.mandatoryId(Attributes.TARGET_CARD));
                                                        if (target.optionalEnum(Attributes.REGION, Region.class,
                                                                        null) == Region.UNCONTROLLED) {
                                                                StandardGameActions.gainBlood(target, 4);
                                                        }
                                                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                })));

                add(cards, CardBuilder.create("102211")
                                .name("Zoning Board")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102212")
                                .name("Zoo Hunting Ground")
                                .type("Master")
                                .clan("Gangrel")
                                .poolCost(2)
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel", 2))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

                add(cards, CardBuilder.create("102368")
                                .name("Academia de Campe\u00f5es, S\u00e3o Paulo")
                                .type("Master")
                                .location()
                                .clan("Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Brujah")))))));

                add(cards, CardBuilder.create("102371")
                                .name("Bar \u00daltimo Trago, Campina Grande")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102374")
                                .name("Circulatory System Outlet")
                                .type("Master")
                                .unique()
                                .location()
                                .huntingGround()
                                .gameAction(StandardGameActions.locationPlay(0, null))
                                .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                (g, v) -> v.optionalInteger(Attributes.BLOOD, 0) == 0))
                                .providedGameAction(StandardGameActions.stealLocationAction(
                                                StandardGameActions.CIRCULATORY_SYSTEM_STEAL,
                                                "Steal Circulatory System Outlet",
                                                isVampire(),
                                                null)));

                add(cards, CardBuilder.create("102375")
                                .name("Convento da Penha, Vila Velha")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.MASTER), canPayPool(1)))));

                add(cards, CardBuilder.create("102377")
                                .name("Destilaria Estrela da Para\u00edba")
                                .type("Master")
                                .location()
                                .clan("Nosferatu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Nosferatu")))))));

                add(cards, CardBuilder.create("102378")
                                .name("Double Spiral Corporation")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102387")
                                .name("Palavra Sagrada, Rio de Janeiro")
                                .type("Master")
                                .location()
                                .clan("Caitiff")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Caitiff")))))));

                add(cards, CardBuilder.create("102366")
                                .name("Porto de Santos")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102388")
                                .name("Respected Representative")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(inPhase(Phase.MASTER))));

                add(cards, CardBuilder.create("102390")
                                .name("St. Patrick's Cathedral, New York")
                                .type("Master")
                                .location()
                                .clan("Lasombra")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(),
                                                                                hasClan("Lasombra")))))));

                add(cards, CardBuilder.create("102369")
                                .name("The Art Hole, New York")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasTitle(
                                                                                                Title.PRIMOGEN)))))));
        }

        private static void lockAndTickDreamsOfTheSphinx(Game game, View card) {
                card.set(Attributes.LOCKED, true);
                int counters = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                if (counters >= 3) {
                        card.set(Attributes.COUNTERS, counters);
                        card.burn(Region.ASH_HEAP);
                } else {
                        card.set(Attributes.COUNTERS, counters);
                }
        }

        private static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
