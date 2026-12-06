package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.StandardCardsMasters.armBlackThroneForContract;
import static net.vekn.vtes.cards.StandardCardsMasters.add;

/**
 * Registry shard (Parts 5-9) for standard Master library cards.
 */
final class StandardCardsMastersPart2 {

        private StandardCardsMastersPart2() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart5(cards);
                registerPart6(cards);
                registerPart7(cards);
                registerPart8(cards);
                registerPart9(cards);
        }

        private static void registerPart5(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100800")
                                .name("Game of Malkav")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Malkavian"))
                                                .evaluate(StandardGameActions::resolveGameOfMalkav)));

                add(cards, CardBuilder.create("100803")
                                .name("Gang Territory")
                                .type("Master")
                                .location()
                                .clan("Brujah antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Brujah antitribu")))));

                add(cards, CardBuilder.create("100804")
                                .name("Gangrel Atavism")
                                .type("Master")
                                .attributeEffect(Attributes.BLEED_AMOUNT, -1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(existsViewMatching(allOf(
                                                                isVampire(),
                                                                hasClan("Gangrel"),
                                                                anyOf(isReady(), isInTorpor()))))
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
                                                .usable(controlsReadyClan("Gangrel antitribu"))));

                add(cards, CardBuilder.create("100807")
                                .name("Gangrel Revel")
                                .type("Master")
                                .unique()
                                .clan("Gangrel")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Gangrel")))
                                                .evaluate((game, actionView) -> Optional
                                                                .ofNullable(actionView.controller())
                                                                .ifPresent(player -> StandardGameActions
                                                                                .putPlayedMasterInPlay(
                                                                                                game, actionView,
                                                                                                player))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100807:burn")
                                                .name("Gangrel Revel: Burn")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                card))))
                                                .assignable(allOf(isMinion(), hasNotClan("Ravnos")))
                                                .usable(isReadyAndUnlocked())
                                                .usable(providerInPlay())));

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
                                                .usable((game, subject) -> game != null
                                                                && !game.view().optionalBoolean(
                                                                                Attributes.GIANTS_BLOOD_PLAYED,
                                                                                false)
                                                                && game.views().anyMatch(
                                                                                v -> isVampire().test(
                                                                                                game, v)
                                                                                                && anyOf(isReady(),
                                                                                                                inRegion(Region.TORPOR))
                                                                                                                .test(game, v)))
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
                                                .argument(StandardGameActions
                                                                .controlledUnlockedUnmergedVampireArgument(
                                                                                Attributes.TARGET_MINION))
                                                .usable(controlsMinionMatching(allOf(
                                                                isVampire(),
                                                                not(isLocked()),
                                                                not(isMerged()))))
                                                .evaluate(StandardGameActions::resolveGiftOfExperience)));

                add(cards, CardBuilder.create("100830")
                                .name("Giovanni Discrimination")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100831")
                                .name("Gird Minions")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100837")
                                .name("Glass Walker Pact")
                                .type("Master")
                                .clan("Giovanni")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Giovanni")))));

                add(cards, CardBuilder.create("100839")
                                .name("Glutton")
                                .type("Master")
                                .clan("Ishtarri")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ishtarri"))));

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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Ravnos")))));

                add(cards, CardBuilder.create("100848")
                                .name("Grand Temple of Set")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Ministry")))));

                add(cards, CardBuilder.create("100853")
                                .name("Great Symposium")
                                .type("Master")
                                .clan("Kiasyd")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Kiasyd"))));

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
                                                .usable(allOf(
                                                                canPayPool(2),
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
                                                .master()));

                add(cards, CardBuilder.create("100870")
                                .name("Guinea-Bissau Carnival")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100871")
                                .name("Gurchon Hall")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .master()));

                add(cards, CardBuilder.create("100880")
                                .name("Hand Contract")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100883")
                                .name("Hanging Fermata")
                                .type("Master")
                                .clan("Daughter of Cacophony")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(controlsReadyClan("Daughter of Cacophony"))));

                add(cards, CardBuilder.create("100884")
                                .name("Haqim's Law: Judgment")
                                .type("Master")
                                .trifle()
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Banu Haqim"))));

                add(cards, CardBuilder.create("102226")
                                .name("Haqim's Law: Retribution")
                                .type("Master")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Banu Haqim"))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game, actionView,
                                                                                actionView.controller())))
                                .providedGameAction(GameActionDefinitionBuilder.create("102226:bleed")
                                                .name("Haqim's Law: Retribution: Discard Combat Card for +1 Bleed")
                                                .use()
                                                .assignable(vampireOfClan("Banu Haqim"))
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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Tzimisce")))));

                add(cards, CardBuilder.create("100897")
                                .name("Haven Uncovered")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable((game, subject) -> game != null && game.views()
                                                                .anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION,
                                                                                Region.class,
                                                                                null) == Region.READY
                                                                                && isVampire().test(
                                                                                                game,
                                                                                                v)))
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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Banu Haqim")))));

                add(cards, CardBuilder.create("100908")
                                .name("Heidelberg Castle, Germany")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("100926")
                                .name("High Museum of Art, Atlanta")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100938")
                                .name("Hospital Food")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

                add(cards, CardBuilder.create("100939")
                                .name("Hostile Takeover")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))));

                add(cards, CardBuilder.create("100940")
                                .name("Houngan")
                                .type("Master")
                                .clan("Samedi")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Samedi")))));

                add(cards, CardBuilder.create("100942")
                                .name("House of Sorrow")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100943")
                                .name("Humanitas")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100951")
                                .name("Illegal Search and Seizure")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100967")
                                .name("In Memory of the Two Lands")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100968")
                                .name("Inbase Discotek, Frankfurt")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));
        }

        private static void registerPart6(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100969")
                                .name("Inceptor")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100975")
                                .name("Infamous Insurgent")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100976")
                                .name("Infamous Warlock")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100979")
                                .name("Infernal Pact")
                                .type("Master")
                                .clan("Tremere antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Tremere antitribu")))));

                add(cards, CardBuilder.create("100984")
                                .name("Information Highway")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Nosferatu antitribu")))));

                add(cards, CardBuilder.create("100993")
                                .name("Instability")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .master()));

                add(cards, CardBuilder.create("101000")
                                .name("Into the Fire")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101012")
                                .name("Ishtarri Warlord")
                                .type("Master")
                                .clan("Ishtarri")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ishtarri")))));

                add(cards, CardBuilder.create("101013")
                                .name("Island of Yiaros")
                                .type("Master")
                                .location()
                                .clan("Ventrue")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Ventrue")))));

                add(cards, CardBuilder.create("101019")
                                .name("Jake Washington")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101024")
                                .name("Joseph Pander")
                                .type("Master")
                                .clan("Pander")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Pander"))));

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
                                                .master()));

                add(cards, CardBuilder.create("101048")
                                .name("Khobar Towers, Al-Khubar")
                                .type("Master")
                                .location()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Ministry")))));

                add(cards, CardBuilder.create("101054")
                                .name("Kindred Society Games")
                                .type("Master")
                                .clan("Toreador")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Toreador"))));

                add(cards, CardBuilder.create("101059")
                                .name("King's Rising")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101060")
                                .name("Kingston Penitentiary, Ontario")
                                .type("Master")
                                .location()
                                .huntingGround()
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(4))));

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
                                                .assignable(allOf(vampireOfClan("Ravnos"), hasMinCapacity(5)))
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
                                                .usable(canPayPool(6))));

                add(cards, CardBuilder.create("101076")
                                .name("Lazarene Inquisitor")
                                .type("Master")
                                .clan("Harbinger of Skulls")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Harbinger of Skulls"))));

                add(cards, CardBuilder.create("101078")
                                .name("Leadership Vacuum")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101084")
                                .name("Left for Dead")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101086")
                                .name("Legacy of Caine")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101091")
                                .name("Legendary Vampire")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101095")
                                .name("Lesser Boon")
                                .type("Master")
                                .boon()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101097")
                                .name("Letter from Vienna")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101100")
                                .name("Libertas")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyVampireOfSect(Sect.ANARCH)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(
                                                                                allOf(isReady(),
                                                                                                vampireOfSect(Sect.ANARCH))))
                                                .evaluate((game, actionView) -> StandardGameActions
                                                                .putPlayedMasterInPlay(
                                                                                game,
                                                                                actionView,
                                                                                game.getView(actionView.mandatoryId(
                                                                                                Attributes.TARGET_MINION))))));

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
                                .boon()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101112")
                                .name("Liquidation")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101120")
                                .name("London Evening Star, Tabloid Newspaper")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(3))));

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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101136")
                                .name("Maabara")
                                .type("Master")
                                .location()
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Harbinger of Skulls"))));
        }

        private static void registerPart7(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101139")
                                .name("Madness Network")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Malkavian"))));

                add(cards, CardBuilder.create("101140")
                                .name("Madness of the Bard")
                                .type("Master")
                                .clan("Malkavian")
                                .poolCost(2)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Malkavian")))));

                add(cards, CardBuilder.create("101145")
                                .name("Major Boon")
                                .type("Master")
                                .boon()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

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
                                                .master()));

                add(cards, CardBuilder.create("101151")
                                .name("Malkavian Derangement: Alternate Personality")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101152")
                                .name("Malkavian Derangement: Paranoia")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101153")
                                .name("Malkavian Game")
                                .type("Master")
                                .clan("Malkavian antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Malkavian antitribu"))));

                add(cards, CardBuilder.create("101155")
                                .name("Malkavian Prank")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Malkavian"))));

                add(cards, CardBuilder.create("101158")
                                .name("Malkavian Time Auction")
                                .type("Master")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Malkavian"))));

                add(cards, CardBuilder.create("101163")
                                .name("Mapatano Utando")
                                .type("Master")
                                .clan("Akunanse")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Akunanse"))));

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
                                                .assignable(vampireOfClan("Banu Haqim"))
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
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101189")
                                .name("Mbare Market, Harare")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(3))));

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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101207")
                                .name("Metro Underground")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101210")
                                .name("Millicent Smith, Puritan Vampire Hunter")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101217")
                                .name("Minion Tap")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(1)
                                                                .max(actionView -> actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> actionView.game().views()
                                                                                                .filter(v -> id.equals(
                                                                                                                v.id()))
                                                                                                .findFirst())
                                                                                .map(target -> target.optionalInteger(
                                                                                                Attributes.BLOOD, 0))
                                                                                .orElse(0))
                                                                .unit("blood")
                                                                .build())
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
                                .boon()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101225")
                                .name("Misdirection")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("102241")
                                .name("Mithraic Cultist")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable((game, subject) -> game != null && subject != null
                                                                && game.view().currentCombat()
                                                                                .filter(c -> c.step() == CombatStep.PRESS)
                                                                                .filter(c -> c.isCombatant(
                                                                                                subject.id()))
                                                                                .isPresent())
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
                                                .usable(isReadyAndUnlocked())
                                                .usable(providerInPlay())));

                add(cards, CardBuilder.create("102242")
                                .name("Mobile HQ, Operation Antigen")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101237")
                                .name("Momentum's Edge")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101238")
                                .name("Monastery of Shadows")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(3))));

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
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101267")
                                .name("Necromancy")
                                .type("Master")
                                .disciplineMasterEffects("nec")
                                .gameAction(StandardGameActions.disciplineMaster("nec")));

                add(cards, CardBuilder.create("101277")
                                .name("New Carthage")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Brujah")
                                .poolCost(3)
                                .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Brujah"))));

                add(cards, CardBuilder.create("101278")
                                .name("New in Town")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101294")
                                .name("Nocturn Theater")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101295")
                                .name("Nod")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101298")
                                .name("Nosferatu Hosting")
                                .type("Master")
                                .clan("Nosferatu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

                add(cards, CardBuilder.create("101300")
                                .name("Nosferatu Kingdom")
                                .type("Master")
                                .location()
                                .clan("Nosferatu antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Nosferatu antitribu")))));

                add(cards, CardBuilder.create("101303")
                                .name("Not to Be")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101308")
                                .name("Oath of Loyalty")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(canPayPool(2))));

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
                                                .assignable(vampireOfClan("Ministry"))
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
                                                .master()));

                add(cards, CardBuilder.create("101335")
                                .name("Out of Control")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101336")
                                .name("Out of the Frying Pan")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(controlsReadyClan("Toreador antitribu"))));

                add(cards, CardBuilder.create("101347")
                                .name("Pallid")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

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
                                                .usable(controlsReadyClan("Ventrue"))));

                add(cards, CardBuilder.create("101352")
                                .name("Paris Opera House")
                                .type("Master")
                                .location()
                                .clan("Daughter of Cacophony")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Daughter of Cacophony")))));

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
                                                .master()));

                add(cards, CardBuilder.create("101361")
                                .name("Path of Evil Revelations")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101372")
                                .name("Path of the Void")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101383")
                                .name("Pentex\u2122 Loves You!")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101384")
                                .name("Pentex\u2122 Subversion")
                                .type("Master")
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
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
                                                .usable(canPayPool(3))));

                add(cards, CardBuilder.create("101401")
                                .name("Piper")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable((game, subject) -> subject instanceof PlayerView player
                                                                && !StandardGameActions
                                                                                .piperEligibleAnarchs(
                                                                                                game,
                                                                                                player)
                                                                                .isEmpty())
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
                                                .master()));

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
                                                .master()));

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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Lasombra")))));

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
                                                .usable(controlsReadyClan("Lasombra"))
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101432")
                                .name("Powerbase: Berlin")
                                .type("Master")
                                .location()
                                .clan("Ventrue")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ventrue"))));

                add(cards, CardBuilder.create("101433")
                                .name("Powerbase: Cape Verde")
                                .type("Master")
                                .location()
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Giovanni"))));

                add(cards, CardBuilder.create("101434")
                                .name("Powerbase: Chicago")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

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
                                                .usable(isReadyAndUnlocked())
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
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101439")
                                .name("Powerbase: Montreal")
                                .type("Master")
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(isReadyAndUnlocked())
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101441")
                                .name("Powerbase: Rome")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101442")
                                .name("Powerbase: Savannah")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101443")
                                .name("Powerbase: Tshwane")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

                add(cards, CardBuilder.create("101444")
                                .name("Powerbase: Washington, D.C.")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101445")
                                .name("Powerbase: Z\u00fcrich")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(allOf(
                                                                controlsReadyClan("Banu Haqim"),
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
                                                                                        && v.integerValue(
                                                                                                        Attributes.CONTRACTS_FORBIDDEN,
                                                                                                        0)
                                                                                                        .value() <= 0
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
                                                                                                        && v.integerValue(
                                                                                                                        Attributes.CONTRACTS_FORBIDDEN,
                                                                                                                        0)
                                                                                                                        .value() <= 0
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
                                                .assignable(vampireOfClan("Banu Haqim"))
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
                                                                        armBlackThroneForContract(game, contract);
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
                                                .usable(controlsMinionsMatching(2,
                                                                allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasPath("Power and the Inner Voice"))))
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
                                                .master()));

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
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101502")
                                .name("Protracted Investment")
                                .type("Master")
                                .investment()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101504")
                                .name("Proxy Kissed")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(controlsReadyClan("Giovanni"))));

                add(cards, CardBuilder.create("101520")
                                .name("Purchase Pact")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(
                                                                allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasAnyTitle(Title.ARCHBISHOP,
                                                                                                Title.CARDINAL,
                                                                                                Title.PRISCUS,
                                                                                                Title.REGENT))))));

                add(cards, CardBuilder.create("101385")
                                .name("P\u00e8re Lachaise, France")
                                .type("Master")
                                .location()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(3))));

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
                                                .usable(controlsReadyClan("Kiasyd"))));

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
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101577")
                                .name("Redeem the Lost Soul")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101580")
                                .name("Redline")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101584")
                                .name("Regarhagan's Hold")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101586")
                                .name("Regenerative Blood")
                                .type("Master")
                                .clan("Samedi")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Samedi")))));

                add(cards, CardBuilder.create("101587")
                                .name("Regent")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .attributeEffect(Attributes.TITLE, Title.REGENT)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())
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
                                                .master()));

                add(cards, CardBuilder.create("101607")
                                .name("Research")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101619")
                                .name("Retribution")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101647")
                                .name("Rogue")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101659")
                                .name("Ruins of Charizel")
                                .type("Master")
                                .location()
                                .clan("Baali")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Baali"))));

                add(cards, CardBuilder.create("101654")
                                .name("R\u00f6tschreck")
                                .type("Master")
                                .frenzy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable((game, subject) -> game != null && game.view().currentCombat()
                                                                .map(c -> c.isRotschreckTargetEligible(
                                                                                c.actingMinionId())
                                                                                || c.isRotschreckTargetEligible(
                                                                                                c.defendingMinionId()))
                                                                .orElse(false))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().view().currentCombat()
                                                                                .map(c -> java.util.stream.Stream
                                                                                                .of(c.actingMinionId(),
                                                                                                                c.defendingMinionId())
                                                                                                .filter(c::isRotschreckTargetEligible)
                                                                                                .toList())
                                                                                .orElse(List.of()))
                                                                .build())
                                                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                                                .ifPresent(targetId -> {
                                                                        View target = game.getView(targetId);
                                                                        StandardGameActions.putPlayedMasterInPlay(game,
                                                                                        av, target);
                                                                        game.view().currentCombat()
                                                                                        .ifPresent(combat -> {
                                                                                                combat.set(Attributes.ROTSCHRECK_PENDING_TARGET,
                                                                                                                targetId);
                                                                                                combat.enterEndOfCombat();
                                                                                        });
                                                                        game.reconcile();
                                                                }))));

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
                                                .master()));

                add(cards, CardBuilder.create("101707")
                                .name("Secret Horde")
                                .type("Master")
                                .poolCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(0)
                                                                .max(av -> av.game().view().player(av.controllerId())
                                                                                .pool())
                                                                .unit("pool")
                                                                .build())
                                                .variablePoolCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                                                .evaluate((game, av) -> {
                                                        PlayerView player = game.view().player(av.controllerId());
                                                        int x = av.optionalInteger(Attributes.AMOUNT, 0);
                                                        if (x <= 0) {
                                                                StandardGameActions.discardPlayedMasterCard(game, av);
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "Secret Horde (X=0) burns immediately");
                                                        } else {
                                                                StandardGameActions.putPlayedMasterInPlay(game, av,
                                                                                player);
                                                                av.provider().ifPresent(
                                                                                card -> card.set(Attributes.BLOOD,
                                                                                                2 * x));
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "Secret Horde enters with " + (2 * x)
                                                                                                + " blood");
                                                        }
                                                        game.reconcile();
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("101707:withdraw")
                                                .name("Secret Horde: Move 1 Blood to Pool")
                                                .master()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                                                        PlayerView player = game.view().player(av.controllerId());
                                                        player.set(Attributes.POOL, player.pool() + 1);
                                                        if (remaining <= 0) {
                                                                card.set(Attributes.BLOOD, 0);
                                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                        } else {
                                                                card.set(Attributes.BLOOD, remaining);
                                                        }
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("101710")
                                .name("Secret Passage")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));
        }

}
