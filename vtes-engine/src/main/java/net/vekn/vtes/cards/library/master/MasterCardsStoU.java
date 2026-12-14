package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasTitle;
import static net.vekn.vtes.cards.CardRequirements.hasUncontrolledVampireMatching;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (95 cards, alphabetical).
 */
public final class MasterCardsStoU {

    private MasterCardsStoU() {
    }

    /**
     * Registers part 1 of MasterCardsStoU (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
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
                                        .providedGameAction(StandardGameActions.saulotsHealingTouchHeal())
                                        .rescueCostModifier((game, source, actor, target) ->
                                                actor != null && target != null
                                                        && source.optionalId(Attributes.ATTACHED_TO)
                                                                .filter(actor.id()::equals).isPresent()
                                                        && !hasClan("Tremere").test(game, target)
                                                        ? -2
                                                        : 0));

        add(cards, seattleCommittee("101704"));

        add(cards, CardBuilder.create("101707")
                                        .name("Secret Horde")
                                        .type("Master")
                                        .investment()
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

        add(cards, theSecretLibraryOfAlexandria("101708"));

        add(cards, secretPassage("101710"));

        add(cards, CardBuilder.create("101711")
                                        .name("Secure Haven")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .subtype("Haven")
                                        .poolCost(1)
                                        .hostImmuneToOtherPlayerActions(false)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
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

        add(cards, senseVibrations("101719"));

        add(cards, sermonOfCaine("101726"));

        add(cards, CardBuilder.create("101728")
                                        .name("Serpentis")
                                        .type("Master")
                                        .disciplineMasterEffects("ser")
                                        .gameAction(StandardGameActions.disciplineMaster("ser")));

        add(cards, CardBuilder.create("101729")
                                        .name("Servitor of Irad")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, shakar("101748"));

        add(cards, shakarTheHunt("101749"));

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
                                                        (g, a) -> hasClan("Ventrue").test(g, a.actingMinion()) ? 1 : 0)));

        add(cards, CardBuilder.create("101768")
                                        .name("Shock Troops")
                                        .type("Master")
                                        .poolCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasAnyTitle(Title.ARCHBISHOP,
                                                                                                        Title.CARDINAL,
                                                                                                        Title.REGENT))))));

        add(cards, shortTermInvestment("101769"));

        add(cards, CardBuilder.create("101780")
                                        .name("Sight Beyond Sight")
                                        .type("Master")
                                        .clan("Salubri")
                                        .burnOption()
                                        .unique()
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Salubri"))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(hasClan("Salubri"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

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

        add(cards, slaveAuction("101802"));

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
                                        .sect(Sect.ANARCH)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyVampireOfSect(Sect.ANARCH)))));

        add(cards, CardBuilder.create("101811")
                                        .name("Smiling Jack, The Anarch")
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
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), (g, v) -> v.optionalInteger(
                                                                                        Attributes.BLOOD, 0) > 0),
                                                                        Region.READY))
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
                                                        .master()));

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
                                                        .master()));

        add(cards, CardBuilder.create("101823")
                                        .name("Sociopath")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, CardBuilder.create("101839")
                                        .name("The Spawning Pool")
                                        .type("Master")
                                        .location()
                                        .clan("Nosferatu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Nosferatu"))));

        add(cards, CardBuilder.create("101841")
                                        .name("Special Report")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, specialization("101842"));

        add(cards, spiritSummoningChamber("101849"));

        add(cards, spontaneousPower("101855"));

        add(cards, stPatricksCathedralNewYork("102390"));

        add(cards, CardBuilder.create("101862")
                                        .name("Static Virtue")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));
    }

    /**
     * Registers part 2 of MasterCardsStoU (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, steamTunnels("101868"));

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
                                                        .usable(controlsReadyClan("Nosferatu"))));

        add(cards, CardBuilder.create("101879")
                                        .name("Strained Vitae Supply")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, theStrangerAmongUs("101881"));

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
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101893")
                                        .name("Succubus Club")
                                        .type("Master")
                                        .location()
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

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
                                                        .usable(canPayPool(1))));

        add(cards, svadharma("101912"));

        add(cards, swissCut("101917"));

        add(cards, tabrizAssembly("101924"));

        add(cards, tajdid("101927"));

        add(cards, talonsOfTheDead("101933"));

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
                                                        .usable(allOf(
                                                                        canPayPool(3),
                                                                        controlsMinionMatching(
                                                                                        allOf(isReady(), isVampire(), hasTitle(
                                                                                                        Title.JUSTICAR)))))));

        add(cards, tendTheFlock("101956"));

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
                                        .path("Cathari")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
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

        add(cards, CardBuilder.create("101968")
                                        .name("Therbold Realty")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .costModifier(StandardGameActions.therboldRealtyCostModifier())
                                        .gameAction(StandardGameActions.locationPlay(0, null)));

        add(cards, thickerThanBlood("101969"));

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
                                                        .usable(canPayPool(3))));

        add(cards, CardBuilder.create("101989")
                                        .name("Toreador Grand Ball")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.grandBallUnblockable())
                                        .attributeEffect(new AttributeEffect() {
                                                @Override
                                                public boolean isGlobal() {
                                                        return true;
                                                }

                                                @Override
                                                public String attribute() {
                                                        return Attributes.DOES_NOT_UNLOCK;
                                                }

                                                @Override
                                                public boolean test(View provider, View host) {
                                                        return provider != null && host != null
                                                                        && host.id().equals(provider
                                                                                        .optionalId(Attributes.GRAND_BALL_LOCKED_VAMPIRE)
                                                                                        .orElse(null))
                                                                        && net.vekn.vtes.cards.CardRequirements
                                                                                        .evaluateWithoutPlayAsAliases(
                                                                                                        () -> hasClan("Toreador")
                                                                                                                        .test(host.game(),
                                                                                                                                        host));
                                                }

                                                @Override
                                                public Value<String> alter(Value<String> current) {
                                                        int next = Conversions.optionalInteger(current.value()).orElse(0) + 1;
                                                        return current.alter(String.valueOf(next), "Toreador Grand Ball");
                                                }
                                        })
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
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
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), hasClan("Toreador")), Region.READY))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                UUID firstId = av.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                return av.game().views()
                                                                                                .filter(v -> !v.id().equals(firstId)
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && av.controllerId()
                                                                                                                                .equals(v.optionalId(
                                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                                .orElse(null))
                                                                                                                && hasClan("Toreador")
                                                                                                                                .test(av.game(),
                                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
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
                                                                                game.getView(lockedId).set(Attributes.LOCKED, true);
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
                                                                        .baseStealth((game, action) -> hasClan("Nosferatu")
                                                                                        .test(game, action.actingMinion()) ? -1 : 0)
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

        add(cards, towerOfLondon("102001"));

        add(cards, CardBuilder.create("102002")
                                        .name("Toy Chest Test")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .description("Choose a Sabbat vampire with capacity below 4 to burn")
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isAnyContested()
                                                                                                        && isVampire().test(av.game(), v)
                                                                                                        && hasSect(Sect.SABBAT).test(av.game(), v)
                                                                                                        && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                                                                                        && !("201385".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                                                                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(av.game(), v)))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.optionalId(Attributes.TARGET_MINION)
                                                                        .filter(game::hasView)
                                                                        .map(game::getView)
                                                                        .filter(v -> v.isInPlay()
                                                                                        && !v.isAnyContested()
                                                                                        && isVampire().test(game, v)
                                                                                        && hasSect(Sect.SABBAT).test(game, v)
                                                                                        && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                                                                        && !("201385".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                                                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)))
                                                                        .ifPresent(v -> v.burn(Region.ASH_HEAP)))
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                        allOf(
                                                                                                        isReady(),
                                                                                                        isVampire(),
                                                                                                        hasSect(Sect.SABBAT),
                                                                                                        hasMinCapacity(5))),
                                                                (game, subject) -> game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isAnyContested()
                                                                                && isVampire().test(game, v)
                                                                                && hasSect(Sect.SABBAT).test(game, v)
                                                                                && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                                                                && !("201385".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                                                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)))))));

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
                                                        .master()));

        add(cards, CardBuilder.create("102009")
                                        .name("Transcendent Laibon")
                                        .type("Master")
                                        .sect(Sect.LAIBON)
                                        .burnOption()
                                        .burnOptionRequiredAttachments("100119:3,101334:3")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102017")
                                        .name("The Treatment")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ravnos")))));

        add(cards, CardBuilder.create("102018")
                                        .name("Treaty of Laibach")
                                        .type("Master")
                                        .clan("Ministry / Tremere")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                controlsReadyClan("Ministry"),
                                                                controlsReadyClan("Tremere")))));

        add(cards, CardBuilder.create("102020")
                                        .name("Tremere Convocation")
                                        .type("Master")
                                        .clan("Tremere")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Tremere"))));

        add(cards, CardBuilder.create("102023")
                                        .name("Tribute to the Master")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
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
    }

    /**
     * Registers part 3 of MasterCardsStoU (25 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102027")
                                        .name("Trophy: Chosen")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102028")
                                        .name("Trophy: Clan Respect")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, trophyDiablerie("102029"));

        add(cards, CardBuilder.create("102030")
                                        .name("Trophy: Discipline")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, trophyDomain("102031"));

        add(cards, trophyHuntingGround("102032"));

        add(cards, trophyLibrary("102033"));

        add(cards, trophyNoQuestions("102034"));

        add(cards, CardBuilder.create("102035")
                                        .name("Trophy: Progeny")
                                        .type("Master")
                                        .trophy()
                                        .capacity(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102036")
                                        .name("Trophy: Retainers")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, trophyRevered("102037"));

        add(cards, trophySafePassage("102038"));

        add(cards, trophyWealth("102039"));

        add(cards, CardBuilder.create("102040")
                                        .name("True Faith")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102049")
                                        .name("Twilight Camp")
                                        .type("Master")
                                        .makesAnarch()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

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

        add(cards, CardBuilder.create("102052")
                                        .name("Two Wrongs")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("102055")
                                        .name("Unacceptable Appearance")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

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
                                                        .usable(allOf(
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
                                                        .usable(controlsMinionMatching(
                                                                        allOf(isReady(), isImbued(), hasClan(
                                                                                        "Visionary"))))));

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

        add(cards, unnaturalDisaster("102080"));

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

        add(cards, usingTheAdvantage("102086"));
    }

private static final String BLOOD_BROTHER_CLAN = "Blood Brother";

private static final String CLAN_BAALI = "Baali";

private static final String CLAN_LASOMBRA = "Lasombra";

private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";

private static int circleOf(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

private static List<UUID> duplicateHandCardIds(PlayerView player) {
        Map<String, Long> counts = new java.util.HashMap<>();
        for (CardView c : player.hand()) {
            String cid = c.optionalString(Attributes.CARD_ID).orElse("");
            if (!cid.isBlank()) {
                counts.merge(cid, 1L, Long::sum);
            }
        }
        return player.hand().stream()
                .filter(c -> counts.getOrDefault(c.optionalString(Attributes.CARD_ID).orElse(""), 0L) >= 2)
                .map(View::id)
                .toList();
    }

private static GameActionDefinitionBuilder playUnattachedTrophy(int initialCounters) {
        return GameActionDefinitionBuilder.create()
                .master()
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    StandardGameActions.putPlayedMasterInPlay(game, av, player);
                    if (initialCounters > 0) {
                        av.provider().ifPresent(card -> card.set(Attributes.COUNTERS, initialCounters));
                    }
                    game.reconcile();
                });
    }

/**
     * Builds {@code Seattle Committee} ({@code 101704}): unique; during your master phase, lock to
     * make a ready non-titled, non-Anarch vampire you control Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder seattleCommittee(String id) {
        BiPredicate<Game, View> nonTitledNonAnarch = allOf(
                isReady(), isVampire(), not(isTitled()), not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Seattle Committee")
                .type(MasterCardHelpers.MASTER_TYPE)
                .makesAnarch()
                .unique()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":make_anarch")
                        .name("Seattle Committee: Make Vampire Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && nonTitledNonAnarch.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && nonTitledNonAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    card.set(Attributes.LOCKED, true);
                                    vamp.set(Attributes.SECT, Sect.ANARCH.name());
                                }))));
    }

/**
     * Builds {@code Secret Passage} ({@code 101710}): attach to a ready minion you control (burn
     * to fail a directed action targeting host while ready; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder secretPassage(String id) {
        return MasterCardHelpers.masterCard(id, "Secret Passage", null, 0, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":escape")
                        .name("Secret Passage: Burn to Fail Directed Action Targeting Host")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && isReady().test(game, subject)
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.isDirected()
                                                && subject.id().equals(a.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                        .orElse(false)));
    }

/**
     * Builds {@code Sense Vibrations} ({@code 101719}): Trifle; put on a Laibon with Auspex
     * {@code [aus]} (max 1 per vampire); lock during a referendum for +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder senseVibrations(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                hasSect(Sect.LAIBON),
                hasDiscipline("aus"),
                anyOf(isReady(), isInTorpor()),
                (game, v) -> v.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay() && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
        return CardBuilder.create(id)
                .name("Sense Vibrations")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Sense Vibrations: Lock for +1 Vote")
                        .use()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON), hasDiscipline("aus")))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            p.set(Attributes.LOCKED, true);
                            av.subject().ifPresent(laibon -> {
                                net.vekn.vtes.views.ReferendumView ref = game.view().mandatoryCurrentReferendum();
                                ref.addMinionBonusVotes(laibon.id(), 1);
                            });
                        })));
    }

/**
     * Builds {@code Sermon of Caine} ({@code 101726}): master; move any amount of blood from one
     * of your ready vampires to one or more of your other ready vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sermonOfCaine(String id) {
        return CardBuilder.create(id)
                .name("Sermon of Caine")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView player)) {
                                return false;
                            }
                            List<View> readyVamps = game.views()
                                    .filter(v -> player.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isVampire().test(game, v))
                                    .toList();
                            return readyVamps.size() >= 2
                                    && readyVamps.stream().anyMatch(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && !v.id().equals(srcId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> MasterCardHelpers.findView(av.game(), sid))
                                        .map(v -> Math.max(1, v.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            View src = av.optionalId(Attributes.TARGET_MINION).flatMap(i -> MasterCardHelpers.findView(game, i)).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).flatMap(i -> MasterCardHelpers.findView(game, i)).orElse(null);
                            if (src != null && dst != null && !src.id().equals(dst.id())) {
                                int avail = src.optionalInteger(Attributes.BLOOD, 0);
                                int move = Math.min(avail, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                                if (move > 0) {
                                    StandardGameActions.payBlood(src, move);
                                    StandardGameActions.gainBloodCapped(dst, move);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Shakar} ({@code 101748}): cost 1 pool; attach to a Black Hand vampire (max 1):
     * can enter combat with any younger non-Black Hand vampire as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shakar(String id) {
        return CardBuilder.create(id)
                .name("Shakar")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 1, null, allOf(isReady(), isVampire(), isBlackHand()), 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Shakar: Enter Combat with Younger Non-Black Hand Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> {
                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actor.id())
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && !isBlackHand().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                        && isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && !isBlackHand().test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value()
                                                < subject.integerValue(Attributes.CAPACITY, 0).value())));
    }

/**
     * Builds {@code Shakar: the Hunt} ({@code 101749}): unique contract, trifle, requires a ready
     * Black Hand vampire; put on a ready minion; any Black Hand vampire can enter combat with the
     * attached minion as a +1 stealth directed action; burn this card if the minion leaves ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shakarTheHunt(String id) {
        return CardBuilder.create(id)
                .name("Shakar: the Hunt")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(MasterCardHelpers.attachToAnyMinionAction(
                        0,
                        allOf(isMinion(), isReady()),
                        controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand()))))
                .trigger(TriggerDefinitionBuilder.create(id + ":host_leaves_ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            UUID hostId = src.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            if (hostId != null && hostId.equals(context.subjectId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        }))
                .providedGameAction(MasterCardHelpers.contractEnterCombatAction(
                        id + ":enter_combat",
                        "Shakar: the Hunt — Enter Combat",
                        allOf(isVampire(), isBlackHand()),
                        false,
                        false));
    }

/**
     * Builds {@code Short-Term Investment} ({@code 101769}): cost 1 pool, enters with 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shortTermInvestment(String id) {
        return MasterCardHelpers.investmentMaster(id, "Short-Term Investment", 1, null, (game, av) -> 3);
    }

/**
     * Builds {@code Slave Auction} ({@code 101802}): unique master, 1 pool; enters play with X
     * blood equal to the number of Methuselahs in the game; use a master phase action to move 1
     * blood from this card to your pool; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder slaveAuction(String id) {
        return CardBuilder.create(id)
                .name("Slave Auction")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(1))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int playersInGame = (int) game.view().players().stream()
                                    .filter(p -> !p.isOusted())
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (playersInGame <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, playersInGame);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":take_blood")
                        .name("Slave Auction: Move 1 Blood to Pool (Master Phase Action)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && player.masterActions() > 0
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int rem = card.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0 || ctrl.masterActions() <= 0) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            if (rem - 1 <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, rem - 1);
                            }
                        })));
    }

/**
     * Builds {@code Specialization} ({@code 101842}): unique master; during your unlock phase, lock
     * and discard two copies of the same card from your hand to gain 1 pool (draw afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder specialization(String id) {
        return CardBuilder.create(id)
                .name("Specialization")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_pair")
                        .name("Specialization: Lock & Discard Pair for +1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p
                                && !duplicateHandCardIds(p).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> duplicateHandCardIds(av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            CardView first = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .orElse(null);
                            if (first == null) {
                                return;
                            }
                            String targetCardId = first.optionalString(Attributes.CARD_ID).orElse("");
                            CardView second = ctrl.hand().stream()
                                    .filter(c -> !c.id().equals(first.id())
                                            && targetCardId.equals(c.optionalString(Attributes.CARD_ID).orElse("")))
                                    .findFirst()
                                    .orElse(null);
                            if (second == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ctrl.discardCard(first);
                            ctrl.discardCard(second);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            int draws = Math.min(2, ctrl.library().size());
                            if (draws > 0) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                            }
                        })));
    }

/**
     * Builds {@code Spirit Summoning Chamber} ({@code 101849}): Tremere antitribu unique location,
     * 2 pool; lock this card and burn 1 blood from a ready Tremere antitribu you control to search
     * your library for a minion card requiring Blood Sorcery, put it in hand, discard down, and
     * shuffle afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritSummoningChamber(String id) {
        Predicate<Card> thaMinionCard = c -> MasterCardHelpers.isMinionLibraryCard(c) && MasterCardHelpers.requiresDiscipline(c, Disciplines.BLOOD_SORCERY);
        return CardBuilder.create(id)
                .name("Spirit Summoning Chamber")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search")
                        .name("Spirit Summoning Chamber: Search Library for [tha] Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU).test(game, v)
                                        && canPayBlood(1).test(game, v))
                                && !MasterCardHelpers.libraryMatching(game, subject.id(), thaMinionCard).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan(MasterCardHelpers.CLAN_TREMERE_ANTITRIBU).test(av.game(), v)
                                                && canPayBlood(1).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> MasterCardHelpers.libraryMatching(av.game(), av.controllerId(), thaMinionCard))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .ifPresent(vamp -> {
                                    PlayerView ctrl = game.view().player(av.controllerId());
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payBlood(vamp, 1);
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                            .ifPresent(found -> {
                                                found.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                            });
                                    MasterCardHelpers.discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD_2).orElse(null));
                                    ctrl.shuffle(ctrl.library());
                                }))));
    }

/**
     * Builds {@code Spontaneous Power} ({@code 101855}): unique master, cost 2 pool, counts as
     * Master: Discipline; put on any vampire and choose a Discipline to gain +1 level.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spontaneousPower(String id) {
        return CardBuilder.create(id)
                .name("Spontaneous Power")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .disciplineMaster()
                .poolCost(2)
                .attributeEffect(MasterCardHelpers.dynamicChosenDisciplineEffect("Spontaneous Power"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                canPayPool(2),
                                existsViewMatching(allOf(isVampire(), isReady()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code St. Patrick's Cathedral, New York} ({@code 102390}): Lasombra unique location,
     * 1 pool; during your unlock phase, lock to look at and reorder the top 3 cards of your
     * library, optionally moving them to the bottom of your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stPatricksCathedralNewYork(String id) {
        return CardBuilder.create(id)
                .name("St. Patrick's Cathedral, New York")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_LASOMBRA)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_LASOMBRA)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":scry")
                        .name("St. Patrick's Cathedral: Look at & Reorder Top 3 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("KEEP_TOP", "Keep on top of library"),
                                        new ArgumentPromptSpec.OptionItem("MOVE_BOTTOM", "Move chosen cards to bottom of library")))
                                .selections(0, 1)
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(3).toList();
                            List<CardView> ordered = MasterCardHelpers.reorderSubset(top, MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            boolean toBottom = "MOVE_BOTTOM".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse("KEEP_TOP"));
                            if (toBottom) {
                                for (CardView c : ordered) {
                                    MasterCardHelpers.moveToBottomOfLibrary(ctrl, c);
                                }
                            } else {
                                MasterCardHelpers.applyTopLibraryOrder(ctrl, ordered);
                            }
                        })));
    }

/**
     * Builds {@code Steam Tunnels} ({@code 101868}): Nosferatu antitribu unique location; lock
     * during your master phase to look at the top 3 cards of your prey's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder steamTunnels(String id) {
        return CardBuilder.create(id)
                .name("Steam Tunnels")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU_ANTITRIBU)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_NOSFERATU_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Steam Tunnels: Look at Top 3 Cards of Prey's Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && MasterCardHelpers.preyOf(game, subject.id()).map(p -> !p.library().isEmpty()).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            MasterCardHelpers.preyOf(game, av.controllerId()).ifPresent(prey -> {
                                String peeked = prey.library().stream()
                                        .limit(3)
                                        .map(c -> c.id().toString())
                                        .reduce((a, b) -> a + "," + b)
                                        .orElse("");
                                loc.set(Attributes.OPTION, peeked);
                            });
                        })));
    }

/**
     * Builds {@code Svadharma} ({@code 101912}): Ravnos; add 2 blood to a ready Ravnos.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder svadharma(String id) {
        return CardBuilder.create(id)
                .name("Svadharma")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan("Ravnos"))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && vampireOfClan("Ravnos").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(r -> StandardGameActions.gainBloodCapped(r, 2));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Swiss Cut} ({@code 101917}): unique investment, Giovanni; enters with 2 blood;
     * master action moves 1 blood to your pool or to a ready Giovanni you control; gains 1 blood
     * whenever any Methuselah plays an investment card; burns when it has no blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swissCut(String id) {
        return CardBuilder.create(id)
                .name("Swiss Cut")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .investment()
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan("Giovanni"))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            av.provider().ifPresent(card -> card.set(Attributes.BLOOD, 2));
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.withdrawInvestmentBloodToPool(id, "Swiss Cut"))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":withdraw_giovanni")
                        .name("Swiss Cut: Move 1 Blood to Ready Giovanni")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && controlsReadyClan("Giovanni").test(game, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID ctrlId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(g, v) && hasClan("Giovanni").test(g, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            StandardGameActions.gainBloodCapped(target, 1);
                            if (remaining <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                card.moveTo(Region.ASH_HEAP);
                            } else {
                                card.set(Attributes.BLOOD, remaining);
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":investment_played")
                        .name("Swiss Cut: +1 Blood When Investment Played")
                        .onCardPlayed()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .ifPresent(swissCut -> {
                                    UUID playedEntityId = context.subjectId();
                                    String actionId = context.actionId().orElse(null);
                                    Card playedCard = context.sourceCardDefId()
                                            .map(defId -> game.cards().byId(defId))
                                            .orElse(null);
                                    if (playedEntityId == null
                                            || playedEntityId.equals(swissCut.id())
                                            || playedCard == null
                                            || !playedCard.isInvestment()
                                            || actionId == null
                                            || !playedCard.gameActionIds().contains(actionId)) {
                                        return;
                                    }
                                    swissCut.set(Attributes.BLOOD,
                                            swissCut.optionalInteger(Attributes.BLOOD, 0) + 1);
                                })));
    }

/**
     * Builds {@code Tabriz Assembly} ({@code 101924}): True Brujah, unique, burn option; +1 hand
     * size; during your unlock phase, a True Brujah you control can gain 1 blood; vampires can
     * call a +1 stealth referendum to burn this card (controller gets +1 vote in that referendum).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tabrizAssembly(String id) {
        return CardBuilder.create(id)
                .name("Tabriz Assembly")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("True Brujah")
                .burnOption()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("True Brujah")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Tabriz Assembly: True Brujah Gains 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan("True Brujah").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan("True Brujah").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(tb -> {
                                    card.set(Attributes.LOCKED, true);
                                    StandardGameActions.gainBloodCapped(tb, 1);
                                }))))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(id + ":burn_ref:ref", 1))
                .providedGameAction(MasterCardHelpers.referendumBurnMasterAction(
                        id + ":burn_ref", "Call Referendum to Burn Tabriz Assembly", isVampire()));
    }

/**
     * Builds {@code Tajdid} ({@code 101927}): Banu Haqim; once per game, lifts the Blood Curse
     * diablerie restriction on Banu Haqim for the rest of the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tajdid(String id) {
        return MasterCardHelpers.masterCard(id, "Tajdid", "Banu Haqim", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(controlsReadyClan("Banu Haqim"),
                                (game, s) -> !"tajdid".equals(game.view().optionalString(Attributes.OPTION).orElse(""))))
                        .evaluate((game, av) -> {
                            game.view().set(Attributes.OPTION, "tajdid");
                            game.views()
                                    .filter(v -> v.isInPlay() && hasClan("Banu Haqim").test(game, v))
                                    .forEach(v -> v.set(Card.BLOOD_CURSED, false));
                        }));
    }

/**
     * Builds {@code Talons of the Dead} ({@code 101933}): Gangrel antitribu, unique, cost 2 pool;
     * attach to a Gangrel antitribu you control: aggravated hand damage, directed actions cost +1
     * blood, controller may use a master phase action to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder talonsOfTheDead(String id) {
        return CardBuilder.create(id)
                .name("Talons of the Dead")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Gangrel antitribu")
                .poolCost(2)
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .costModifier(ctx -> {
                    if (ctx == null || ctx.payingMinion() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasTalons = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(att -> att.isInPlay() && !att.isContested()
                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!hasTalons) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    String cardType = ctx.card().get(Card.TYPE);
                    boolean isDirectedActionCard = cardType != null
                            && cardType.contains("Action")
                            && !cardType.contains("Modifier")
                            && ctx.game().view().currentAction().map(ActionView::isDirected).orElse(false);
                    return isDirectedActionCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 2, "Gangrel antitribu",
                        allOf(isReady(), vampireOfClan("Gangrel antitribu")), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_master")
                        .name("Talons of the Dead: Burn (Master Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

/**
     * Builds {@code Tend the Flock} ({@code 101956}): Baali master; choose a ready unlocked
     * infernal Baali you control to add 3 blood to a younger infernal vampire in your uncontrolled
     * region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tendTheFlock(String id) {
        BiPredicate<Game, View> infernalBaali = allOf(isReadyAndUnlocked(), vampireOfClan(CLAN_BAALI), isInfernal());
        return CardBuilder.create(id)
                .name("Tend the Flock")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_BAALI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsMinionMatching(infernalBaali),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !MasterCardHelpers.uncontrolledMatching(game, p.id(),
                                                v -> isVampire().test(game, v) && isInfernal().test(game, v)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && infernalBaali.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    int actorCap = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> MasterCardHelpers.findView(av.game(), tid))
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                            .orElse(Integer.MAX_VALUE);
                                    return MasterCardHelpers.uncontrolledMatching(av.game(), av.controllerId(),
                                            v -> isVampire().test(av.game(), v)
                                                    && isInfernal().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .ifPresent(unc -> unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + 3));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code The Secret Library of Alexandria} ({@code 101708}): 1 pool, Unique location,
     * Nosferatu; draw a card each time you successfully bleed your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSecretLibraryOfAlexandria(String id) {
        return MasterCardHelpers.masterCard(id, "The Secret Library of Alexandria", "Nosferatu", 1, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(1, controlsReadyClan("Nosferatu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("The Secret Library of Alexandria: Draw a Card")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView ctrl = game.view().player(action.actingPlayerId());
                                    if (!ctrl.library().isEmpty()) {
                                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                                    }
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.BLEED
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

/**
     * Builds {@code The Stranger Among Us} ({@code 101881}): master, 1 pool; search your crypt for
     * a scarce vampire and place it face-down in your uncontrolled region (shuffle afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theStrangerAmongUs(String id) {
        return MasterCardHelpers.searchCryptToUncontrolledMaster(
                id,
                "The Stranger Among Us",
                1,
                c -> c.isVampire() && c.isScarce(),
                0);
    }

/**
     * Builds {@code Thicker than Blood} ({@code 101969}): 2 pool, Blood Brother; move a unique
     * same-circle Blood Brother from uncontrolled region to ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thickerThanBlood(String id) {
        return MasterCardHelpers.masterCard(id, "Thicker than Blood", BLOOD_BROTHER_CLAN, 2, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(2), controlsReadyClan(BLOOD_BROTHER_CLAN),
                                (game, s) -> !uncontrolledSameCircleBloodBrothers(game, MasterCardHelpers.playerIdOf(s)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledSameCircleBloodBrothers(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.READY);
                                        game.reconcile();
                                    }
                                })));
    }

/**
     * Builds {@code Tower of London} ({@code 102001}): Giovanni, unique location, cost 2 pool; lock
     * after resolution of a successful action requiring Necromancy {@code [nec]} to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder towerOfLondon(String id) {
        BiPredicate<Game, View> necActionSucceeded = (game, s) -> game.view().currentAction()
                .filter(a -> a.outcome().map(o -> o == ActionOutcome.SUCCESSFUL).orElse(false))
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> c.get(Disciplines.NECROMANCY) != null)
                .orElse(false);
        return CardBuilder.create(id)
                .name("Tower of London")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Giovanni")
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Giovanni")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Tower of London: Lock for +1 Pool")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> StandardGameActions.gainActingPlayerPool(action, 1)))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), isActingMinion(), necActionSucceeded))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(loc -> loc.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Trophy: Diablerie} ({@code 102029}): Trophy; host gets +2 stealth on
     * diablerie and cannot have blood hunts called against them.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyDiablerie(String id) {
        return MasterCardHelpers.masterCard(id, "Trophy: Diablerie", null, 0, false, false, false, true)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v),
                        card -> card.attachedToId().flatMap(hid -> MasterCardHelpers.findView_Wave21(card.game(), hid))
                                .ifPresent(h -> h.set(Attributes.CANNOT_CALL_BLOOD_HUNT, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":diablerie_stealth")
                        .name("Trophy: Diablerie: +2 Stealth on Diablerie")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Trophy: Diablerie"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.DIABLERIE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

/**
     * Builds {@code Trophy: Domain} ({@code 102031}): +1 intercept; once each action, attached
     * vampire can burn 1 blood to unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyDomain(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Domain")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_block")
                        .name("Trophy: Domain: Burn 1 Blood to Unlock and Block")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> {
                                    effect.subject().ifPresent(vamp -> {
                                        StandardGameActions.payBlood(vamp, 1);
                                        vamp.set(Attributes.LOCKED, false);
                                    });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .map(a -> !a.id().toString().equals(
                                                provider.optionalString("usedAction:" + id).orElse(null)))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
    ActionView a = game.view().mandatoryCurrentAction();
    provider.set("usedAction:" + id, a.id().toString());
})));
    }

/**
     * Builds {@code Trophy: Hunting Ground} ({@code 102032}): Trophy, Hunting ground; during your
     * unlock phase, the attached vampire gains 2 blood from the blood bank (max 1 HG/turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyHuntingGround(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .huntingGround()
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Trophy: Hunting Ground: Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && subject != null
                                && subject.isInPlay()
                                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)
                                && subject.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(host -> {
                            provider.set(Attributes.HUNTING_GROUND_USED, 1);
                            host.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(host, 2);
                        }))));
    }

/**
     * Builds {@code Trophy: Library} ({@code 102033}): controller of attached vampire gets +2 hand size
     * (enforced in {@link PlayerView#handSize()}); max 2 per vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyLibrary(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Library")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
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
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || !(host instanceof PlayerView target)) {
                            return current;
                        }
                        boolean attachedToControlled = provider.optionalId(Attributes.ATTACHED_TO)
                                .filter(provider.game()::hasView)
                                .map(provider.game()::getView)
                                .filter(h -> h.isInPlay() && !h.isContested())
                                .map(h -> target.id().equals(h.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .orElse(false);
                        if (!attachedToControlled) {
                            return current;
                        }
                        int base = current.value() != null && !current.value().isBlank()
                                ? Integer.parseInt(current.value())
                                : 0;
                        return current.alter(Integer.toString(base + 2), "Trophy: Library");
                    }
                })
                .gameAction(playUnattachedTrophy(0));
    }

/**
     * Builds {@code Trophy: No Questions} ({@code 102034}): enters with 2 counters; when attached
     * vampire announces an action, may burn a counter to make the action unblockable; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyNoQuestions(String id) {
        return CardBuilder.create(id)
                .name("Trophy: No Questions")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .gameAction(playUnattachedTrophy(2))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unblockable")
                        .name("Trophy: No Questions: Burn Counter for Unblockable")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> true))
                        .assignable(isVampire())
                        .usable(allOf(isActingMinion(), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.COUNTERS, 2) > 0
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(trophy -> {
                            int remaining = trophy.optionalInteger(Attributes.COUNTERS, 2) - 1;
                            if (remaining <= 0) {
                                trophy.set(Attributes.COUNTERS, 0);
                                trophy.moveTo(Region.ASH_HEAP);
                            } else {
                                trophy.set(Attributes.COUNTERS, remaining);
                            }
                            game.reconcile();
                        })));
    }

/**
     * Builds {@code Trophy: Revered} ({@code 102037}): attached vampire gets +2 bleed; max 1 per vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyRevered(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Revered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(playUnattachedTrophy(0));
    }

/**
     * Builds {@code Trophy: Safe Passage} ({@code 102038}): while attached vampire is ready, cannot be
     * targeted by other Methuselahs' actions (enforced in {@link net.vekn.vtes.cards.CardRequirements#isBlockedByTargetingImmunity}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophySafePassage(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Safe Passage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .hostImmuneToOtherPlayerActions(true)
                .gameAction(playUnattachedTrophy(0));
    }

/**
     * Builds {@code Trophy: Wealth} ({@code 102039}): Trophy; enters with 5 counters that can
     * pay equipment blood or pool costs (burns when last counter removed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trophyWealth(String id) {
        return MasterCardHelpers.masterCard(id, "Trophy: Wealth", null, 0, false, false, false, true)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v),
                        card -> card.set(Attributes.COUNTERS, 5)));
    }

private static List<View> uncontrolledSameCircleBloodBrothers(Game game, UUID controllerId) {
        List<Integer> readyCircles = game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && hasClan(BLOOD_BROTHER_CLAN).test(game, v))
                .map(MasterCardsStoU::circleOf)
                .toList();
        return game.view().player(controllerId).uncontrolled().stream()
                .filter(v -> hasClan(BLOOD_BROTHER_CLAN).test(game, v) && readyCircles.contains(circleOf(v)))
                .map(v -> (View) v)
                .toList();
    }

/**
     * Builds {@code Unnatural Disaster} ({@code 102080}): cost 2 pool; burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder unnaturalDisaster(String id) {
        return CardBuilder.create(id)
                .name("Unnatural Disaster")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2), (game, s) -> game.views()
                                .anyMatch(v -> v.isInPlay() && v.optionalCard().map(Card::isLocation).orElse(false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && v.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Using the Advantage} ({@code 102086}): Nosferatu antitribu, cost 1 pool; during
     * your unlock phase, if you control The Edge, lock to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder usingTheAdvantage(String id) {
        return CardBuilder.create(id)
                .name("Using the Advantage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Nosferatu antitribu")
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Nosferatu antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":edge_pool")
                        .name("Using the Advantage: Gain 1 Pool (With Edge)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            MasterCardHelpers.gainPool(game.view().player(av.controllerId()), 1);
                        })));
    }
}
