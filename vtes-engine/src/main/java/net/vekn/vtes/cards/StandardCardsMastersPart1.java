package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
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
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.StandardCardsMasters.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.StandardCardsMasters.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.StandardCardsMasters.add;

/**
 * Registry shard (Parts 1-4) for standard Master library cards.
 */
final class StandardCardsMastersPart1 {

        private StandardCardsMastersPart1() {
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
                                                .usable(controlsReadyClan("Blood Brother"))));

                add(cards, CardBuilder.create("100018")
                                .name("Aching Beauty")
                                .type("Master")
                                .clan("Toreador")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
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
                                                .usable(controlsReadyClan("Giovanni"))));

                add(cards, CardBuilder.create("100025")
                                .name("Agent of Power")
                                .type("Master")
                                .disciplineMaster()
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100026")
                                .name("Aggressive Tactics")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("100035")
                                .name("Al's Army Apparatus")
                                .type("Master")
                                .location()
                                .clan("Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Brujah"))));

                add(cards, CardBuilder.create("100037")
                                .name("Alamut")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                .providedGameAction(GameActionDefinitionBuilder.create("100037:votes")
                                                .name("Alamut: Burn Counters for +X Votes")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING),
                                                                (game, subject) -> subject != null
                                                                                && game.views().anyMatch(v -> v
                                                                                                .optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && !v.isContested()
                                                                                                && subject.id().equals(
                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                .orElse(null))
                                                                                                && isVampire().test(
                                                                                                                game,
                                                                                                                v))))
                                                .usable((game, provider, subject) -> providerControlledBySubject()
                                                                .test(game, provider, subject)
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                                && !v.isContested()
                                                                                                && av.controllerId()
                                                                                                                .equals(v.optionalId(
                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                .orElse(null))
                                                                                                && isVampire().test(
                                                                                                                av.game(),
                                                                                                                v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(av -> 1)
                                                                .max(av -> Math.max(1, av.provider()
                                                                                .map(p -> p.optionalInteger(
                                                                                                Attributes.COUNTERS,
                                                                                                0))
                                                                                .orElse(0)))
                                                                .unit("counters")
                                                                .build())
                                                .evaluate((game, av) -> av.provider().ifPresent(alamut -> {
                                                        int available = alamut.optionalInteger(Attributes.COUNTERS, 0);
                                                        int spend = Math.min(available,
                                                                        av.optionalInteger(Attributes.AMOUNT, 0));
                                                        if (spend <= 0) {
                                                                return;
                                                        }
                                                        alamut.set(Attributes.COUNTERS, available - spend);
                                                        UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                        game.view().currentReferendum()
                                                                        .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                        targetId, spend));
                                                }))));

                add(cards, CardBuilder.create("100041")
                                .name("Alvusia")
                                .type("Master")
                                .clan("Tremere")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Tremere"))));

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
                                                .usable(canPayPool(1))));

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
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .selections(0, 2)
                                                                .maxSelections(av -> {
                                                                        PlayerView prey = av.game().view()
                                                                                        .player(av.controllerId())
                                                                                        .prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return 0;
                                                                        }
                                                                        int count = (int) av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .count();
                                                                        return Math.min(2, count);
                                                                })
                                                                .candidates(av -> {
                                                                        PlayerView prey = av.game().view()
                                                                                        .player(av.controllerId())
                                                                                        .prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return List.of();
                                                                        }
                                                                        return av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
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
                                                .master()));

                add(cards, CardBuilder.create("100067")
                                .name("Angel of Berlin")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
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
                                                .master()));

                add(cards, CardBuilder.create("100081")
                                .name("Arcane Library")
                                .type("Master")
                                .clan("Tremere")
                                .poolCost(2)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Tremere")))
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
                                                .master()));

                add(cards, CardBuilder.create("100085")
                                .name("Archon Investigation")
                                .type("Master")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(allOf(
                                                                canPayPool(3),
                                                                (game, subject) -> {
                                                                        ActionView action = game.view().currentAction()
                                                                                        .orElse(null);
                                                                        return action != null
                                                                                        && action.actionKind() == ActionKind.BLEED
                                                                                        && action.state() == net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED
                                                                                        && subject != null
                                                                                        && subject.id().equals(action
                                                                                                        .targetPlayerId()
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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Brujah")))));

                add(cards, CardBuilder.create("100104")
                                .name("Ascendance")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .master()));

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
                                                .master()));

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
                                                .master()));

                add(cards, CardBuilder.create("100141")
                                .name("Battle Frenzy")
                                .type("Master")
                                .frenzy()
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(controlsReadyClan("Osebo"))));

                add(cards, CardBuilder.create("100143")
                                .name("Bay and Howl")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Gangrel antitribu"))));

                add(cards, CardBuilder.create("100154")
                                .name("Bestial Visage")
                                .type("Master")
                                .attributeEffect(Attributes.STEALTH, -1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(existsViewMatching(allOf(
                                                                isVampire(),
                                                                hasClan("Gangrel antitribu"),
                                                                anyOf(isReady(), isInTorpor()))))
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
                                                .master()));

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
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())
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
                                                .usable(isReadyAndUnlocked())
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
                                                .usable(controlsReadyClan("Ravnos"))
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100181")
                                .name("Blessed Resilience")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100184")
                                .name("Blessing of the Beast")
                                .type("Master")
                                .clan("Ahrimane")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ahrimane"))));

                add(cards, CardBuilder.create("100186")
                                .name("Blessings of the Loa")
                                .type("Master")
                                .clan("Samedi")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Samedi"))));

                add(cards, CardBuilder.create("100188")
                                .name("Blind Spot")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100196")
                                .name("Blood Buff")
                                .type("Master")
                                .trifle()
                                .clan("Blood Brother")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Blood Brother"))));

                add(cards, CardBuilder.create("100199")
                                .name("Blood Doll")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(allOf(isVampire(), isReady())))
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
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                inWindow(GameWindow.MASTER_PHASE),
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
                                                .usable(allOf(
                                                                inPhase(Phase.MASTER),
                                                                inWindow(GameWindow.MASTER_PHASE),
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
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("100216")
                                .name("Blood Turnip")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

                add(cards, CardBuilder.create("100221")
                                .name("Blooding by the Code")
                                .type("Master")
                                .clan("Salubri antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Salubri antitribu")))));

                add(cards, CardBuilder.create("100242")
                                .name("Bounty")
                                .type("Master")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100245")
                                .name("Brainwash")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100247")
                                .name("Bravo")
                                .type("Master")
                                .archetype()
                                .gameAction(StandardGameActions.archetypeMaster()));

                add(cards, CardBuilder.create("100258")
                                .name("Brothers Grimm")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100260")
                                .name("Brujah Debate")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Brujah")))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100260:lock_brujah")
                                                .name("Brujah Debate: Lock Oldest Brujah")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.MASTER),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()
                                                                                && controlsReadyClan("Brujah")
                                                                                                .test(game, subject)))
                                                .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                provider, subject)
                                                                && providerNotUsedThisTurn("100260:lock").test(game,
                                                                                provider, subject))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> oldestReadyBrujahIds(
                                                                                av.game(), av.controllerId()))
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(
                                                                        p -> p.markUsedThisTurn("100260:lock"));
                                                        View target = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        target.set(Attributes.LOCKED, true);
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("100260:burn")
                                                .name("Brujah Debate: Burn")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                card))))
                                                .assignable(allOf(isMinion(), hasNotClan("Ventrue")))
                                                .usable(isReadyAndUnlocked())
                                                .usable(providerInPlay())));

                add(cards, CardBuilder.create("100261")
                                .name("Brujah Frenzy")
                                .type("Master")
                                .frenzy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("100268")
                                .name("Burden the Mind")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100269")
                                .name("Bureaucratic Overload")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .master()));

                add(cards, CardBuilder.create("100277")
                                .name("Cairo Int'l Airport")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("102269")
                                .name("Camarilla Conclave")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(
                                                                allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasAnyTitle(Title.INNER_CIRCLE,
                                                                                                Title.JUSTICAR))))));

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
                                                .master()));

                add(cards, CardBuilder.create("100302")
                                .name("Carthage Remembered")
                                .type("Master")
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Brujah")))));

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
                                .unique()
                                .location()
                                .clan("Ministry")
                                .poolCost(3)
                                .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Ministry")))
                                .providedGameAction(GameActionDefinitionBuilder.create("100311:corrupt")
                                                .name("Cave of Apples: Place Corruption Counter")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveCaveOfApplesAction))
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> {
                                                                        PlayerView prey = game.view()
                                                                                        .player(subject.controllerId())
                                                                                        .prey();
                                                                        if (prey == null || prey.isOusted()) {
                                                                                return false;
                                                                        }
                                                                        int actorCap = subject.integerValue(
                                                                                        Attributes.CAPACITY, 0).value();
                                                                        return game.views().anyMatch(v -> isReady()
                                                                                        .test(game, v)
                                                                                        && prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && (isAlly().test(game, v)
                                                                                                        || (isVampire().test(
                                                                                                                        game,
                                                                                                                        v)
                                                                                                                        && v.integerValue(
                                                                                                                                        Attributes.CAPACITY,
                                                                                                                                        0)
                                                                                                                                        .value() < actorCap)));
                                                                }))
                                                .usable(providerControlledBySubject())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> {
                                                                        PlayerView prey = av.game().view()
                                                                                        .player(av.controllerId())
                                                                                        .prey();
                                                                        View actor = av.subject().orElse(null);
                                                                        if (prey == null || prey.isOusted()
                                                                                        || actor == null) {
                                                                                return List.of();
                                                                        }
                                                                        int actorCap = actor.integerValue(
                                                                                        Attributes.CAPACITY, 0).value();
                                                                        return av.game().views()
                                                                                        .filter(v -> isReady().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isAlly().test(
                                                                                                        av.game(), v)
                                                                                                        || (isVampire().test(
                                                                                                                        av.game(),
                                                                                                                        v)
                                                                                                                        && v.integerValue(
                                                                                                                                        Attributes.CAPACITY,
                                                                                                                                        0)
                                                                                                                                        .value() < actorCap))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())));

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
                                                .usable(canPayPool(1))));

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
                                                .usable(controlsReadyClan("Kiasyd"))));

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
                                                .usable(controlsReadyClan("Tremere"))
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
                                                .usable(providerUnlocked())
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
                                                .usable(canPayPool(2))));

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
                                                .usable(controlsReadyVampireOfSect(Sect.SABBAT))));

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
                                                .assignable(vampireOfSect(Sect.ANARCH))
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
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Salubri antitribu")))));

                add(cards, CardBuilder.create("100383")
                                .name("Command Performance")
                                .type("Master")
                                .clan("Daughter of Cacophony")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Daughter of Cacophony")))));

                add(cards, CardBuilder.create("100385")
                                .name("Communal Haven: Cathedral")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Daughter of Cacophony")))));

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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100420")
                                .name("Contract")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100421")
                                .name("Convergence")
                                .type("Master")
                                .clan("Pander")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Pander"))));

                add(cards, CardBuilder.create("100424")
                                .name("Coroner's Contact")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100425")
                                .name("Corporal Reservoir")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Malkavian antitribu")))));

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
                                                .master()));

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
                                                .master()));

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
                                                .master()));

                add(cards, CardBuilder.create("100493")
                                .name("Dark Influences")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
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
                                                .assignable(vampireOfClan("Lasombra"))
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
                                                .assignable(vampireOfClan("Lasombra"))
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
                                                .master()));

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
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Ventrue antitribu")))));

                add(cards, CardBuilder.create("100526")
                                .name("Depravity")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .attributeEffect(Attributes.STRENGTH, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .master()));

                add(cards, CardBuilder.create("100535")
                                .name("Development")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100545")
                                .name("Direct Intervention")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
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
                                                .usable(controlsReadyClan("Samedi"))));

                add(cards, CardBuilder.create("100548")
                                .name("Dis Pater")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Giovanni"))));

                add(cards, CardBuilder.create("100572")
                                .name("Dominate")
                                .type("Master")
                                .disciplineMasterEffects("dom")
                                .gameAction(StandardGameActions.disciplineMaster("dom")));

                add(cards, CardBuilder.create("100574")
                                .name("Dominion")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100588")
                                .name("Dreams of the Sphinx")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))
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
                                                .usable(providerUnlockedControlledBySubject())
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
                                                .usable(allOf(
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
                                                .usable(allOf(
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
                                                .usable(hasCardsInCrypt())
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
                                                .usable(canPayPool(1))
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100631")
                                .name("Elysium: The Arboretum")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100632")
                                .name("Elysium: The Palace of Versailles")
                                .type("Master")
                                .unique()
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))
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
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("100646")
                                .name("Ennoia's Theater")
                                .type("Master")
                                .location()
                                .clan("Gangrel / Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(
                                                                allOf(isReady(), hasAnyClan("Gangrel",
                                                                                "Gangrel antitribu"))))));

                add(cards, CardBuilder.create("100654")
                                .name("Ephor")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))));

                add(cards, CardBuilder.create("100662")
                                .name("Esgrima")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100676")
                                .name("Extremis Boon")
                                .type("Master")
                                .boon()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("100691")
                                .name("Failsafe")
                                .type("Master")
                                .unique()
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(existsViewMatching(allOf(isVampire(), isReady())))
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
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("100721")
                                .name("Feral Spirit")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100722")
                                .name("Ferraille")
                                .type("Master")
                                .unique()
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ministry"))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100722:votes")
                                                .name("Ferraille: Burn 1 Pool for +3 Votes")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING),
                                                                canPayPool(1)))
                                                .usable(providerControlledBySubject())
                                                .usable(providerNotUsedThisTurn("100722:votes"))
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
                                                .evaluate((game, av) -> av.provider().ifPresent(ferraille -> {
                                                        ferraille.markUsedThisTurn("100722:votes");
                                                        PlayerView player = game.view().player(av.controllerId());
                                                        StandardGameActions.payPool(game, player, 1);
                                                        if (player.pool() > 0 && !player.isOusted()) {
                                                                VoteSide side = VoteSide.valueOf(
                                                                                av.mandatoryString(
                                                                                                Attributes.VOTE_SIDE));
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.castDirectVotes(
                                                                                                player.id(),
                                                                                                ferraille.id(),
                                                                                                side, 3));
                                                        }
                                                }))));

                add(cards, CardBuilder.create("100723")
                                .name("Festivo dello Estinto")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .master()));

                add(cards, CardBuilder.create("100740")
                                .name("Flames of Insurrection")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Malkavian")))));

                add(cards, CardBuilder.create("100774")
                                .name("Fortitude")
                                .type("Master")
                                .disciplineMasterEffects("for")
                                .gameAction(StandardGameActions.disciplineMaster("for")));

                add(cards, CardBuilder.create("100775")
                                .name("Fortschritt Library")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .assignable(vampireOfClan("Ravnos"))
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
                                                .usable(controlsReadyClan("Toreador antitribu"))));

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
                                                .usable(controlsReadyClan("Ventrue antitribu"))));

                add(cards, CardBuilder.create("100791")
                                .name("Frenzy")
                                .type("Master")
                                .frenzy()
                                .combatEffect(CombatEffectDefinition.builder("100791:effect")
                                                .duration(CombatEffectDuration.ROUND)
                                                .initialUses(-1)
                                                .equipmentForbidden(true)
                                                .pressToEndForbidden(true)
                                                .onAttach((game, combat, effect) -> combat.setPressContinues(true)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable((game, subject) -> game != null && game.view().currentCombat()
                                                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                                                .map(c -> java.util.stream.Stream
                                                                                .of(c.actingMinionId(),
                                                                                                c.defendingMinionId())
                                                                                .anyMatch(id -> !c.isFrenzyBlocked(id)
                                                                                                && game.hasView(id)
                                                                                                && isVampire().test(
                                                                                                                game,
                                                                                                                game.getView(id))))
                                                                .orElse(false))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().view().currentCombat()
                                                                                .map(c -> java.util.stream.Stream
                                                                                                .of(c.actingMinionId(),
                                                                                                                c.defendingMinionId())
                                                                                                .filter(id -> !c.isFrenzyBlocked(
                                                                                                                id)
                                                                                                                && av.game()
                                                                                                                                .hasView(id)
                                                                                                                && isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                av.game().getView(
                                                                                                                                                id)))
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                                                .ifPresent(targetId -> game.view().currentCombat()
                                                                                .ifPresent(combat -> {
                                                                                        CombatEffectDefinition def = game
                                                                                                        .combatEffectDefinitions()
                                                                                                        .byId("100791:effect");
                                                                                        CombatEffectView attached = CombatEffectView
                                                                                                        .builder(game)
                                                                                                        .combatId(combat.id())
                                                                                                        .definitionId(def.id())
                                                                                                        .duration(def.duration())
                                                                                                        .usesRemaining(def
                                                                                                                        .initialUses())
                                                                                                        .index(combat.nextEffectSequence())
                                                                                                        .subjectId(targetId)
                                                                                                        .sourceCardId(av.providerId()
                                                                                                                        .orElse(null))
                                                                                                        .cardId("100791")
                                                                                                        .build();
                                                                                        combat.reconcile();
                                                                                        def.onAttach(game, combat,
                                                                                                        attached);
                                                                                        StandardGameActions
                                                                                                        .discardPlayedMasterCard(
                                                                                                                        game,
                                                                                                                        av);
                                                                                        game.reconcile();
                                                                                })))));

                add(cards, CardBuilder.create("100793")
                                .name("From a Sinking Ship")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100794")
                                .name("Frontal Assault")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(isReadyAndUnlocked())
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
                                                .master()));
        }

}
