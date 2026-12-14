package net.vekn.vtes.cards.library.master;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasCardsInCrypt;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNoBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasNotClan;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.providerNotUsedThisTurn;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (78 cards, alphabetical).
 */
public final class MasterCardsEtoH {

    private MasterCardsEtoH() {
    }

    /**
     * Registers part 1 of MasterCardsEtoH (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ebonyFoxHunt("100606"));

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

        add(cards, elysiumSforzescoCastle("100630"));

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
                                                                                ReferendumView ref = game.view().mandatoryCurrentReferendum();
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

        add(cards, ennoiasTheater("100646"));

        add(cards, ephor("100654"));

        add(cards, CardBuilder.create("100656")
                                        .name("The Erciyes Fragments")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, esgrima("100662"));

        add(cards, theEternalsOfSirius("100667"));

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
                                                        .argument(StandardGameActions.readyVampireTargetArgument(
                                                                        Attributes.TARGET_MINION))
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
                                                                        && provider.attachedTo()
                                                                                        .map(host -> host.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .orElse(false))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(fame -> {
                                                                                fame.markUsedThisTurn();
                                                                                PlayerView affectedPlayer = actionView.subject()
                                                                                                .filter(PlayerView.class::isInstance)
                                                                                                .map(PlayerView.class::cast)
                                                                                                .orElseGet(() -> actionView
                                                                                                                .controller()
                                                                                                                .as(PlayerView.class));
                                                                                StandardGameActions.payPool(game,
                                                                                                affectedPlayer, 1);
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

        add(cards, feralSpirit("100721"));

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
                                        .sect(Sect.ANARCH)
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

        add(cards, fortschrittLibrary("100775"));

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
                                        .path("Cathari")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), isVampire(), hasPath("Cathari")))))
                                        .providedGameAction(StandardGameActions.forwardMomentumUnlock()));

        add(cards, foundationExhibit("100779"));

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

        add(cards, framingAnAncientGrudge("100787"));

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
    }

    /**
     * Registers part 2 of MasterCardsEtoH (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, fromASinkingShip("100793"));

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
                                        .makesAnarch()
                                        .trifle()
                                        .attributeEffect(Attributes.SECT, Sect.ANARCH)
                                        .gameAction(StandardGameActions.galaricsLegacyMaster()));

        add(cards, CardBuilder.create("100799")
                                        .name("Gambit Accepted")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100800")
                                        .name("Game of Malkav")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))
                                                        .evaluate(StandardGameActions::resolveGameOfMalkav)));

        add(cards, gangTerritory("100803"));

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
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Gangrel"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, gangrelConspiracy("100805"));

        add(cards, CardBuilder.create("100807")
                                        .name("Gangrel Revel")
                                        .type("Master")
                                        .unique()
                                        .clan("Gangrel")
                                        .poolCost(1)
                                        .combatModifier(LibraryActionModifiers.gangrelRevelStrength())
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
                                                                                                StandardGameActions::requiresAnarch);
                                                        })
                                                        .argument(StandardGameActions.handCardArgument(Attributes.SOURCE_CARD))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.ASH_HEAP)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(p -> av.game().view().player(
                                                                                                        p.controllerId())
                                                                                                        .ashHeap().stream()
                                                                                                        .filter(StandardGameActions::requiresAnarch)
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

        add(cards, giovanniDiscrimination("100830"));

        add(cards, girdMinions("100831"));

        add(cards, CardBuilder.create("100837")
                                        .name("Glass Walker Pact")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Giovanni")))));

        add(cards, glutton("100839"));

        add(cards, CardBuilder.create("100842")
                                        .name("Golconda: Inner Peace")
                                        .type("Master")
                                        .gameAction(StandardGameActions.golcondaPlay()));

        add(cards, goodnightSweetPrince("100843"));

        add(cards, CardBuilder.create("100848")
                                        .name("Grand Temple of Set")
                                        .type("Master")
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Ministry")))));

        add(cards, greatSymposium("100853"));

        add(cards, CardBuilder.create("100860")
                                        .name("Grooming the Prot\u00e9g\u00e9")
                                        .type("Master")
                                        .gameAction(StandardGameActions.groomingTheProtegePlay()));

        add(cards, CardBuilder.create("100866")
                                        .name("Guardian Angel")
                                        .type("Master")
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.guardianAngelBleedIntercept())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        controlsMinionMatching(allOf(isReady(), isVampire()))))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        isReady(), Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .map(game::getView)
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
                                                                                CombatView combat = game.view().mandatoryCurrentCombat();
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

        add(cards, gurchonHall("100871"));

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

        add(cards, handContract("100880"));

        add(cards, CardBuilder.create("100883")
                                        .name("Hanging Fermata")
                                        .type("Master")
                                        .clan("Daughter of Cacophony")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Daughter of Cacophony"))));

        add(cards, haqimsLawJudgment("100884"));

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

        add(cards, havenAffinity("100895"));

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
                                                        .argument(StandardGameActions.readyVampireTargetArgument(
                                                                        Attributes.TARGET_MINION))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .map(game::getView)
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

        add(cards, heartbloodOfTheClan("100906"));

        add(cards, heidelbergCastleGermany("100908"));
    }

    /**
     * Registers part 3 of MasterCardsEtoH (8 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, highMuseumOfArtAtlanta("100926"));

        add(cards, hospitalFood("100938"));

        add(cards, CardBuilder.create("100939")
                                        .name("Hostile Takeover")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))));

        add(cards, houngan("100940"));

        add(cards, houseOfSorrow("100942"));

        add(cards, humanitas("100943"));

        add(cards, CardBuilder.create("100945")
                                        .name("The Hungry Coyote")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.hungryCoyoteHuntBonus())
                                        .gameAction(StandardGameActions.locationPlay(2, null)));

        add(cards, theHuntClub("100946"));
    }

private static final String CLAN_KIASYD = "Kiasyd";

private static List<UUID> controlledVampiresInPlay(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

/**
     * Builds {@code Ebony Fox Hunt} ({@code 100606}): 1 pool, out-of-turn; cancel a blood hunt
     * called on a Black Hand vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ebonyFoxHunt(String id) {
        return MasterCardHelpers.masterCard(id, "Ebony Fox Hunt", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(canPayPool(1), MasterCardHelpers.hasActiveBloodHunt(),
                                controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand()))))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

private static List<UUID> eligibleFramingTargets(Game game, UUID controllerId) {
        boolean canAffordJusticar = game.view().player(controllerId).pool() >= 3;
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> {
                    Title t = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    return t == Title.PRINCE || t == Title.PRIMOGEN || (canAffordJusticar && t == Title.JUSTICAR);
                })
                .map(View::id)
                .toList();
    }

private static List<View> eligibleOldestReadyVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                .sorted(Comparator.comparingInt((View v) -> v.integerValue(Attributes.CAPACITY, 0).value()).reversed())
                .limit(2)
                .toList();
    }

/**
     * Builds {@code Elysium: Sforzesco Castle} ({@code 100630}): 1 pool, Unique location; lock
     * when a vampire you control blocks a Camarilla vampire to unlock the blocking vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder elysiumSforzescoCastle(String id) {
        return MasterCardHelpers.masterCard(id, "Elysium: Sforzesco Castle", null, 1, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":keep_unlocked")
                        .name("Elysium: Sforzesco Castle: Lock to Unlock Blocking Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .flatMap(ActionView::blockingMinion)
                                        .filter(b -> subject.id().equals(b.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            game.view().currentAction().flatMap(ActionView::blockingMinion)
                                    .ifPresent(b -> b.set(Attributes.LOCKED, false));
                        }));
    }

/**
     * Builds {@code Ennoia's Theater} ({@code 100646}): Gangrel / Gangrel antitribu, unique
     * location; lock for +1 hand size this turn OR lock during your influence phase for +1
     * transfer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ennoiasTheater(String id) {
        return CardBuilder.create(id)
                .name("Ennoia's Theater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Gangrel / Gangrel antitribu")
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(
                                allOf(isReady(), isVampire(), hasAnyClan("Gangrel", "Gangrel antitribu")))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hand_size")
                        .name("Ennoia's Theater: +1 Hand Size This Turn")
                        .use()
                        .assignable(isPlayer())
                        .usable(MasterCardHelpers.unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            PlayerView ctrl = game.view().player(loc.controllerId());
                            ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                    ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0) + 1);
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Ennoia's Theater: +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable(MasterCardHelpers.unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            PlayerView ctrl = game.view().player(loc.controllerId());
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                        })));
    }

/**
     * Builds {@code Ephor} ({@code 100654}): 1 pool, Unique, Ventrue; attach to Ventrue with
     * capacity 8 or more (+1 intercept, +1 vote).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ephor(String id) {
        return MasterCardHelpers.masterCard(id, "Ephor", "Ventrue", 1, true, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.INTERCEPT, 1, "Ephor (+1 intercept)"))
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 1, "Ephor (+1 vote)"))
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, controlsReadyClan("Ventrue"),
                        (game, v) -> isReady().test(game, v) && hasClan("Ventrue").test(game, v)
                                && hasMinCapacity(8).test(game, v), null));
    }

/**
     * Builds {@code Esgrima} ({@code 100662}): unique trifle; lock during referendum polling to
     * give 3 additional votes to a vampire with capacity > 6; during your discard phase, your
     * predator takes control of Esgrima.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder esgrima(String id) {
        return CardBuilder.create(id)
                .name("Esgrima")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Esgrima: +3 Votes to Vampire (Cap > 6)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && hasMinCapacity(7).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && hasMinCapacity(7).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .ifPresent(targetId -> {
                                    card.set(Attributes.LOCKED, true);
                                    game.view().mandatoryCurrentReferendum().addMinionBonusVotes(targetId, 3);
                                }))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_pass")
                        .name("Esgrima: Pass Control to Predator in Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    PlayerView pred = ctrl.predator();
                                    if (pred != null && !pred.id().equals(ctrl.id())) {
                                        StandardGameActions.transferPermanentControl(game, src, pred);
                                    }
                                })));
    }

/**
     * Builds {@code Feral Spirit} ({@code 100721}): put on a Gangrel or Gangrel antitribu you control;
     * becomes Ahrimane and Sabbat, gains +1 level of Spiritus {@code [spi]}, and becomes sterile.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder feralSpirit(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                anyOf(hasClan("Gangrel"), hasClan("Gangrel antitribu")),
                anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Feral Spirit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(stringOverrideEffect(Attributes.CLAN, "Ahrimane", "Clan Ahrimane from Feral Spirit"))
                .attributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.SABBAT, "Sabbat from Feral Spirit"))
                .disciplineEffect("spi")
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(Card.STERILE, "Sterile from Feral Spirit"))
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, true));
    }

/**
     * Builds {@code Fortschritt Library} ({@code 100775}): search library for a Gehenna event
     * card and add it to hand (once per game).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fortschrittLibrary(String id) {
        return MasterCardHelpers.masterCard(id, "Fortschritt Library", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !game.view().optionalBoolean(Attributes.OPTION, false)
                                && !gehennaEventsInLibrary(game.view().player(MasterCardHelpers.playerIdOf(s))).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> gehennaEventsInLibrary(av.game().view().player(av.controllerId()))
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.HAND);
                                        game.reconcile();
                                    }
                                })));
    }

/**
     * Builds {@code Foundation Exhibit} ({@code 100779}): Toreador antitribu unique location; each
     * non-titled Toreador antitribu you control gets +1 vote; any vampire can burn this card as a
     * directed action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder foundationExhibit(String id) {
        return CardBuilder.create(id)
                .name("Foundation Exhibit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return Objects.equals(provider.controllerId(), host.controllerId())
                                && isReady().test(game, host)
                                && vampireOfClan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU).test(game, host)
                                && !isTitled().test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Foundation Exhibit");
                    }
                })
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Foundation Exhibit", isVampire(), 1, null));
    }

/**
     * Builds {@code Framing an Ancient Grudge} ({@code 100787}): Ventrue antitribu; choose a Prince
     * or Primogen (free), or burn 3 pool to choose a Justicar; the chosen vampire loses his or her title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder framingAnAncientGrudge(String id) {
        return CardBuilder.create(id)
                .name("Framing an Ancient Grudge")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                controlsReadyClan("Ventrue antitribu"),
                                (game, subject) -> !eligibleFramingTargets(game, subject.id()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleFramingTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            Title title = target.enumValue(Attributes.TITLE, Title.class, null).value();
                            if (title == Title.JUSTICAR) {
                                StandardGameActions.payPool(game, game.view().player(av.controllerId()), 3);
                            }
                            target.set(Attributes.TITLE, "");
                            target.set(Attributes.CONTESTED_TITLE, (String) null);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code From a Sinking Ship} ({@code 100793}): cost 1 pool, max 1/game; take control
     * of a minion (not a vampire with capacity 7+) controlled by a Methuselah with 3 or fewer pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fromASinkingShip(String id) {
        String playedFlag = "played_once_" + id;
        BiPredicate<Game, View> eligibleTarget = (game, v) -> isMinion().test(game, v)
                && isReady().test(game, v)
                && (!isVampire().test(game, v) || v.integerValue(Attributes.CAPACITY, 0).value() < 7)
                && game.view().player(v.controllerId()).pool() <= 3;
        return CardBuilder.create(id)
                .name("From a Sinking Ship")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1),
                                (game, s) -> !game.view().optionalBoolean(playedFlag, false)
                                        && game.views().anyMatch(v -> eligibleTarget.test(game, v)
                                                && !s.id().equals(v.controllerId()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v)
                                                && !av.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            game.view().set(playedFlag, true);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(minion -> {
                                        minion.set(Attributes.CONTROLLER, ctrl.id());
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Gang Territory} ({@code 100803}): Brujah antitribu, unique location, cost 2
     * pool; during your influence phase, lock to add 1 blood to a Brujah antitribu in your
     * uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gangTerritory(String id) {
        return MasterCardHelpers.uncontrolledBloodLocation(
                id, "Gang Territory", "Brujah antitribu", 2, "Brujah antitribu", null, true);
    }

/**
     * Builds {@code Gangrel Conspiracy} ({@code 100805}): Gangrel antitribu, out-of-turn; cancel
     * a blood hunt called on a Gangrel antitribu.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gangrelConspiracy(String id) {
        return MasterCardHelpers.masterCard(id, "Gangrel Conspiracy", "Gangrel antitribu", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(controlsReadyClan("Gangrel antitribu"), MasterCardHelpers.hasActiveBloodHunt()))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

private static List<CardView> gehennaEventsInLibrary(PlayerView player) {
        return player.library().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    return t != null && t.contains("Event");
                }).orElse(false))
                .toList();
    }

/**
     * Builds {@code Giovanni Discrimination} ({@code 100830}): 1 pool, Unique; put in play (any
     * Giovanni burns +1 blood when attempting to block; any minion may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giovanniDiscrimination(String id) {
        return MasterCardHelpers.masterCard(id, "Giovanni Discrimination", null, 1, true, false, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(1, null))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "Giovanni Discrimination", 0, true));
    }

/**
     * Builds {@code Gird Minions} ({@code 100831}): master; move any number of blood counters from
     * your pool to one or more vampires you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder girdMinions(String id) {
        return CardBuilder.create(id)
                .name("Gird Minions")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                controlsMinionMatching(allOf(isVampire(), anyOf(isReady(), isInTorpor())))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledVampiresInPlay(av.game(), av.controllerId()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.game().view().player(av.controllerId()).pool()))
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int amount = Math.min(ctrl.pool(), Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                            if (amount > 0) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(vid -> MasterCardHelpers.findView(game, vid))
                                        .ifPresent(vamp -> {
                                            MasterCardHelpers.burnPool(game, ctrl, amount);
                                            StandardGameActions.gainBloodCapped(vamp, amount);
                                        });
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Glutton} ({@code 100839}): Ishtarri, unique, cost X pool (Gluttons in your ash
     * heap); lock to unlock a ready Ishtarri you control (who burns 1 blood); any vampire can burn
     * this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder glutton(String id) {
        return CardBuilder.create(id)
                .name("Glutton")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Ishtarri")
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(controlsReadyClan("Ishtarri"), (game, s) -> {
                            if (!(s instanceof PlayerView p)) {
                                return false;
                            }
                            int cost = (int) p.ashHeap().stream()
                                    .filter(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .count();
                            return p.pool() >= cost;
                        }))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int cost = (int) ctrl.ashHeap().stream()
                                    .filter(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .count();
                            if (cost > 0) {
                                StandardGameActions.payPool(game, ctrl, cost);
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Glutton: Unlock Ready Ishtarri (Burns 1 Blood)")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfClan("Ishtarri").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfClan("Ishtarri").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(ish -> {
                                    card.set(Attributes.LOCKED, true);
                                    ish.set(Attributes.LOCKED, false);
                                    if (ish.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(ish, 1);
                                    }
                                }))))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Glutton", isVampire(), 0));
    }

/**
     * Builds {@code Goodnight, Sweet Prince} ({@code 100843}): Ravnos, cost 2 pool; lock an
     * unlocked Ravnos you control; move top card of any Methuselah's crypt to their ash heap; if
     * Prince, gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder goodnightSweetPrince(String id) {
        return CardBuilder.create(id)
                .name("Goodnight, Sweet Prince")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Ravnos")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2),
                                controlsMinionMatching(allOf(isReadyAndUnlocked(), vampireOfClan("Ravnos"))),
                                (game, s) -> game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.crypt().isEmpty())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan("Ravnos").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(ravnos -> ravnos.set(Attributes.LOCKED, true));
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_PLAYER)
                                    .filter(game::hasView)
                                    .map(pid -> game.view().player(pid))
                                    .ifPresent(target -> {
                                        List<CardView> crypt = target.crypt();
                                        if (!crypt.isEmpty()) {
                                            CardView top = crypt.getFirst();
                                            boolean isPrince = top.optionalCard()
                                                    .map(c -> Title.PRINCE.name().equalsIgnoreCase(c.get(Card.TITLE)))
                                                    .orElse(false);
                                            top.moveTo(Region.ASH_HEAP);
                                            if (isPrince) {
                                                MasterCardHelpers.gainPool(ctrl, 2);
                                            }
                                            game.reconcile();
                                        }
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Great Symposium} ({@code 100853}): Kiasyd master, once per game; search your
     * crypt for a Kiasyd (shuffle afterward), move it to your uncontrolled region, then distribute
     * 3 blood from the blood bank among one or more Kiasyd in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder greatSymposium(String id) {
        return CardBuilder.create(id)
                .name("Great Symposium")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_KIASYD)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_KIASYD),
                                (game, subject) -> !MasterCardHelpers.wasPlayedOncePerGame(game, id)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.cryptMatching(av.game(), av.controllerId(),
                                        c -> c.isVampire() && CLAN_KIASYD.equalsIgnoreCase(c.get(Card.CLAN))))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.uncontrolledMatching(av.game(), av.controllerId(),
                                        v -> vampireOfClan(CLAN_KIASYD).test(av.game(), v)))
                                .build())
                        .evaluate((game, av) -> {
                            MasterCardHelpers.markPlayedOncePerGame(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            CardView moved = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .orElse(null);
                            if (moved != null) {
                                moved.moveTo(Region.UNCONTROLLED);
                                ctrl.reconcile();
                            }
                            ctrl.shuffle(ctrl.crypt());
                            View bloodTarget = av.optionalId(Attributes.TARGET_CARD_2)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .orElse(moved);
                            if (bloodTarget == null) {
                                List<UUID> kiasyds = MasterCardHelpers.uncontrolledMatching(game, ctrl.id(),
                                        v -> vampireOfClan(CLAN_KIASYD).test(game, v));
                                if (!kiasyds.isEmpty()) {
                                    bloodTarget = MasterCardHelpers.findView(game, kiasyds.getFirst()).orElse(null);
                                }
                            }
                            if (bloodTarget != null) {
                                bloodTarget.set(Attributes.BLOOD, bloodTarget.optionalInteger(Attributes.BLOOD, 0) + 3);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Gurchon Hall} ({@code 100871}): unique location, cost 3 pool, requires ready
     * Cardinal or Regent, Hunting ground; during your unlock phase, move 1 blood to each of the
     * two oldest ready vampires you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gurchonHall(String id) {
        BiPredicate<Game, View> req = controlsMinionMatching(
                allOf(isReady(), vampireWithTitle(Title.CARDINAL, Title.REGENT)));
        return CardBuilder.create(id)
                .name("Gurchon Hall")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(3)
                .gameAction(MasterLocationActions.huntingGroundPlay(3, req))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Gurchon Hall: Move 1 Blood to Two Oldest Ready Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !eligibleOldestReadyVampires(game, subject.id()).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID ctrlId = av.controllerId();
                            List<View> targets = eligibleOldestReadyVampires(game, ctrlId);
                            if (targets.isEmpty()) {
                                return;
                            }
                            provider.set(Attributes.HUNTING_GROUND_USED, 1);
                            for (View v : targets) {
                                v.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                                StandardGameActions.gainBloodCapped(v, 1);
                            }
                        })));
    }

/**
     * Builds {@code Hand Contract} ({@code 100880}): contract, trifle; put on any ready minion and
     * choose a Black Hand vampire; that Black Hand vampire may enter combat with the attached
     * minion as a +1 stealth directed action unless controlled by the same Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder handContract(String id) {
        return MasterCardHelpers.chosenVampireContract(
                id,
                "Hand Contract",
                null,
                true,
                false,
                allOf(isVampire(), isBlackHand()),
                isReady(),
                true);
    }

/**
     * Builds {@code Haqim's Law: Judgment} ({@code 100884}): Banu Haqim contract, trifle; lock a
     * ready Independent or Anarch Banu Haqim you control to put this card on a younger vampire;
     * any Independent or Anarch Banu Haqim can enter combat with the attached vampire as a +1
     * stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder haqimsLawJudgment(String id) {
        BiPredicate<Game, View> indOrAnarchBanu = allOf(
                isVampire(),
                hasClan(MasterCardHelpers.CLAN_BANU_HAQIM),
                anyOf(hasSect(Sect.INDEPENDENT), hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Haqim's Law: Judgment")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype("Contract")
                .trifle()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsMinionMatching(allOf(isReadyAndUnlocked(), indOrAnarchBanu)),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !youngerVampireTargetsFor(game, p.id(), indOrAnarchBanu).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && indOrAnarchBanu.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    int lockerCap = av.optionalId(Attributes.TARGET_MINION_2)
                                            .flatMap(lid -> MasterCardHelpers.findView(av.game(), lid))
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                            .orElse(Integer.MAX_VALUE);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && isVampire().test(av.game(), v)
                                                    && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < lockerCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(lid -> MasterCardHelpers.findView(game, lid))
                                    .ifPresent(locker -> locker.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host));
                        }))
                .providedGameAction(MasterCardHelpers.contractEnterCombatAction(
                        id + ":enter_combat",
                        "Haqim's Law: Judgment — Enter Combat",
                        indOrAnarchBanu,
                        false,
                        false));
    }

/**
     * Builds {@code Haven Affinity} ({@code 100895}): 1 pool, Unique, Tzimisce; attach to a
     * Tzimisce.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder havenAffinity(String id) {
        return MasterCardHelpers.masterCard(id, "Haven Affinity", "Tzimisce", 1, true, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, controlsReadyClan("Tzimisce"),
                        (game, v) -> isReady().test(game, v) && hasClan("Tzimisce").test(game, v), null));
    }

/**
     * Builds {@code Heartblood of the Clan} ({@code 100906}): Banu Haqim unique location, 1 pool;
     * any Banu Haqim can add 1 blood to this card as an action; during your influence phase, move
     * any amount of blood from this card to a Banu Haqim in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heartbloodOfTheClan(String id) {
        return CardBuilder.create(id)
                .name("Heartblood of the Clan")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Heartblood of the Clan: Add 1 Blood")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View loc = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(lid -> MasterCardHelpers.findView(game, lid))
                                            .orElse(null);
                                    if (actor != null && loc != null && actor.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(actor, 1);
                                        loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_to_uncontrolled")
                        .name("Heartblood of the Clan: Move Blood to Uncontrolled Banu Haqim")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && !MasterCardHelpers.uncontrolledMatching(game, player.id(),
                                        v -> vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(game, v)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> MasterCardHelpers.uncontrolledMatching(av.game(), av.controllerId(),
                                        v -> vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(av.game(), v)))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.provider()
                                        .map(p -> p.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(1)))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int avail = loc.optionalInteger(Attributes.BLOOD, 0);
                            int move = Math.min(avail, Math.max(1, av.optionalInteger(Attributes.AMOUNT, avail)));
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .ifPresent(unc -> {
                                        loc.set(Attributes.BLOOD, avail - move);
                                        unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + move);
                                    });
                        })));
    }

/**
     * Builds {@code Heidelberg Castle, Germany} ({@code 100908}): unique location, 2 pool; lock
     * outside an action to move blood, equipment, and/or retainers between any two ready vampires
     * you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heidelbergCastleGermany(String id) {
        return MasterCardHelpers.transferBetweenReadyVampiresLocation(
                id,
                "Heidelberg Castle, Germany",
                true,
                2,
                isVampire(),
                false,
                true);
    }

/**
     * Builds {@code High Museum of Art, Atlanta} ({@code 100926}): unique location; gain 4 pool
     * when put in play or when you gain control of it; any vampire can steal this location as a
     * directed action; burn 4 pool when you lose control of it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder highMuseumOfArtAtlanta(String id) {
        return CardBuilder.create(id)
                .name("High Museum of Art, Atlanta")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (!loc.isContested()) {
                                    MasterCardHelpers.gainPool(ctrl, 4);
                                }
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src != null && src.controllerId() != null) {
                                PlayerView ctrl = game.view().player(src.controllerId());
                                MasterCardHelpers.burnPool(game, ctrl, 4);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal High Museum of Art, Atlanta")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID newCtrlId = action.actingPlayerId();
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(lid -> MasterCardHelpers.findView(game, lid))
                                            .ifPresent(loc -> {
                                                UUID oldCtrlId = loc.controllerId();
                                                if (oldCtrlId != null && !oldCtrlId.equals(newCtrlId)) {
                                                    MasterCardHelpers.burnPool(game, game.view().player(oldCtrlId), 4);
                                                    PlayerView newCtrl = game.view().player(newCtrlId);
                                                    loc.set(Attributes.CONTROLLER, newCtrlId);
                                                    loc.set(Attributes.ATTACHED_TO, newCtrlId);
                                                    game.reconcile();
                                                    MasterCardHelpers.gainPool(newCtrl, 4);
                                                }
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

/**
     * Builds {@code Hospital Food} ({@code 100938}): Unique location, Anarch; lock on hunt action
     * to grant an Anarch +1 blood on successful hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hospitalFood(String id) {
        return MasterCardHelpers.masterCard(id, "Hospital Food", null, 0, true, true, false, false)
                .sect(Sect.ANARCH)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, controlsReadyVampireOfSect(Sect.ANARCH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bonus_hunt")
                        .name("Hospital Food: Lock for +1 Hunt Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && vampireOfSect(Sect.ANARCH).test(game, a.actingMinion()))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            game.view().currentAction().map(ActionView::actingMinion)
                                    .ifPresent(a -> MasterCardHelpers.addBloodUpToCapacity(a, 1));
                        }));
    }

/**
     * Builds {@code Houngan} ({@code 100940}): Samedi, unique, cost 1 pool; attach to ready Samedi
     * you control; during your unlock phase, attached Samedi gains 1 blood (and may lock to gain 1
     * additional blood); any other Samedi may move this card to self as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder houngan(String id) {
        return CardBuilder.create(id)
                .name("Houngan")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Samedi")
                .poolCost(1)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 1, "Samedi", allOf(isReady(), vampireOfClan("Samedi")), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain")
                        .name("Houngan: Attached Samedi Gains 1 Blood")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_gain")
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> isReady().test(game, v))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_gain");
                            src.optionalId(Attributes.ATTACHED_TO)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isReady().test(game, v))
                                    .ifPresent(samedi -> StandardGameActions.gainBloodCapped(samedi, 1));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_extra_blood")
                        .name("Houngan: Lock Samedi for +1 Blood")
                        .use()
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.subject().ifPresent(samedi -> {
                            samedi.set(Attributes.LOCKED, true);
                            StandardGameActions.gainBloodCapped(samedi, 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move")
                        .name("Houngan: Move to Self (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action
                                        .optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, actor.controllerId());
                                            actor.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        });
                                }))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && !Optional.of(subject.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))));
    }

/**
     * Builds {@code House of Sorrow} ({@code 100942}): 1 pool, Unique location; lock to unlock
     * any non-minion card you control (both skip next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder houseOfSorrow(String id) {
        return MasterCardHelpers.masterCard(id, "House of Sorrow", null, 1, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_card")
                        .name("House of Sorrow: Lock to Unlock Non-Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && !lockedNonMinionCards(game, subject.id(), provider.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> lockedNonMinionCards(av.game(), av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> {
                                p.set(Attributes.LOCKED, true);
                                p.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            });
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                    .ifPresent(c -> {
                                        c.set(Attributes.LOCKED, false);
                                        c.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                        }));
    }

/**
     * Builds {@code Humanitas} ({@code 100943}): Unique; attach to a ready vampire you control
     * (+1 stealth on rescue, cannot commit diablerie).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder humanitas(String id) {
        return MasterCardHelpers.masterCard(id, "Humanitas", null, 0, true, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rescue_stealth")
                        .name("Humanitas: +1 Stealth on Rescue")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Humanitas"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.RESCUE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

private static List<View> lockedNonMinionCards(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && !Objects.equals(v.id(), excludeId)
                        && !isMinion().test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false))
                .toList();
    }

private static AttributeEffect stringOverrideEffect(String attributeName, String newValue, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(newValue, description) : Value.of(newValue, description);
            }
        };
    }

/**
     * Builds {@code The Eternals of Sirius} ({@code 100667}): cost 4 pool; gain 5 pool if you
     * control a ready Ministry, OR add 5 blood to a Ministry with capacity 9+ in your uncontrolled
     * region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theEternalsOfSirius(String id) {
        BiPredicate<Game, View> uncontrolledBigMinistry = (game, v) -> isVampire().test(game, v)
                && hasClan("Ministry").test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() >= 9;
        return CardBuilder.create(id)
                .name("The Eternals of Sirius")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(4), controlsReadyClan("Ministry")))
                        .evaluate((game, av) -> {
                            MasterCardHelpers.gainPool(game.view().player(av.controllerId()), 5);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(4), (game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId())
                                        && uncontrolledBigMinistry.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && uncontrolledBigMinistry.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(v -> v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 5));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code The Hunt Club} ({@code 100946}): Unique; attach to any ready vampire (+1
     * stealth when attempting diablerie; cannot cast votes in own blood hunt).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theHuntClub(String id) {
        return MasterCardHelpers.masterCard(id, "The Hunt Club", null, 0, true, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":diablerie_stealth")
                        .name("The Hunt Club: +1 Stealth on Diablerie")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from The Hunt Club"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.DIABLERIE
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

private static List<UUID> youngerVampireTargetsFor(
            Game game, UUID playerId, BiPredicate<Game, View> lockerFilter) {
        int maxCap = game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && lockerFilter.test(game, v))
                .mapToInt(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                .max()
                .orElse(0);
        if (maxCap <= 0) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v)
                        && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < maxCap)
                .map(View::id)
                .toList();
    }
}
