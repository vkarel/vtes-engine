package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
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
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.StandardCardsMasters.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.StandardCardsMasters.armBlackThroneForContract;
import static net.vekn.vtes.cards.StandardCardsMasters.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.StandardCardsMasters.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.StandardCardsMasters.add;

/**
 * Registry shard (Parts 10-14) for standard Master library cards.
 */
final class StandardCardsMastersPart3 {

        private StandardCardsMastersPart3() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart10(cards);
                registerPart11(cards);
                registerPart12(cards);
                registerPart13(cards);
                registerPart14(cards);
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

                add(cards, CardBuilder.create("101719")
                                .name("Sense Vibrations")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101726")
                                .name("Sermon of Caine")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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

                add(cards, CardBuilder.create("101748")
                                .name("Shakar")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("101749")
                                .name("Shakar: the Hunt")
                                .type("Master")
                                .trifle()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                isBlackHand())))));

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
                                                .usable(controlsMinionMatching(
                                                                allOf(
                                                                                isReady(),
                                                                                isVampire(),
                                                                                hasAnyTitle(Title.ARCHBISHOP,
                                                                                                Title.CARDINAL,
                                                                                                Title.REGENT))))));

                add(cards, CardBuilder.create("101769")
                                .name("Short-Term Investment")
                                .type("Master")
                                .investment()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .usable(canPayPool(1))));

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

                add(cards, CardBuilder.create("101841")
                                .name("Special Report")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("101842")
                                .name("Specialization")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101849")
                                .name("Spirit Summoning Chamber")
                                .type("Master")
                                .location()
                                .clan("Tremere antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Tremere antitribu")))));

                add(cards, CardBuilder.create("101855")
                                .name("Spontaneous Power")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("101862")
                                .name("Static Virtue")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

                add(cards, CardBuilder.create("101868")
                                .name("Steam Tunnels")
                                .type("Master")
                                .location()
                                .clan("Nosferatu antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Nosferatu antitribu"))));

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

                add(cards, CardBuilder.create("101912")
                                .name("Svadharma")
                                .type("Master")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ravnos"))));

                add(cards, CardBuilder.create("101917")
                                .name("Swiss Cut")
                                .type("Master")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Giovanni"))));

                add(cards, CardBuilder.create("101924")
                                .name("Tabriz Assembly")
                                .type("Master")
                                .clan("True Brujah")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("True Brujah"))));

                add(cards, CardBuilder.create("101927")
                                .name("Tajdid")
                                .type("Master")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Banu Haqim"))));

                add(cards, CardBuilder.create("101933")
                                .name("Talons of the Dead")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(2),
                                                                controlsReadyClan("Gangrel antitribu")))));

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
        }

        private static void registerPart11(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101956")
                                .name("Tend the Flock")
                                .type("Master")
                                .clan("Baali")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Baali"))));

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

                add(cards, CardBuilder.create("100023")
                                .name("The Admonitions")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100052")
                                .name("The Anarch Free Press")
                                .type("Master")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                        canPayPool(1),
                                                        controlsReadyVampireOfSect(Sect.ANARCH)))
                                                .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                .ifPresent(p -> StandardGameActions
                                                                                .putPlayedMasterInPlay(game, av, p))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100052:intercept")
                                                .name("The Anarch Free Press: +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from The Anarch Free Press"))
                                                .assignable(vampireOfSect(Sect.ANARCH))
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
                                                .usable(controlsReadyClan("Toreador antitribu"))));

                add(cards, CardBuilder.create("100098")
                                .name("The Art of Pain")
                                .type("Master")
                                .clan("Toreador antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                        canPayPool(2),
                                                        controlsReadyClan("Toreador antitribu")))));

                add(cards, CardBuilder.create("100135")
                                .name("The Barrens")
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
                                .providedGameAction(GameActionDefinitionBuilder.create("100135:use")
                                                .name("The Barrens: Discard and Draw")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                        isActivePlayer(),
                                                        (game, subject) -> subject instanceof PlayerView pv
                                                                                && !pv.hand().isEmpty()))
                                                .usable(providerUnlocked())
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
                                .unique()
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                .providedGameAction(GameActionDefinitionBuilder.create("100172:votes")
                                                .name("The Black Throne: Lock for +2 Votes")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING)))
                                                .usable(providerUnlockedControlledBySubject())
                                                .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                        throne.set(Attributes.LOCKED, true);
                                                        game.view().currentReferendum()
                                                                        .ifPresent(ref -> ref.addPlayerBonusVotes(
                                                                                        av.controllerId(), 2));
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100172:contract_pool")
                                                .name("The Black Throne: Lock for 1 Pool (Contract Completed)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable((game, provider, subject) -> providerUnlockedControlledBySubject()
                                                                .test(game, provider, subject)
                                                                && provider.optionalBoolean(
                                                                                Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                                false))
                                                .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                        throne.set(Attributes.LOCKED, true);
                                                        throne.set(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                        (String) null);
                                                        if (av.controller() instanceof PlayerView player
                                                                        && !player.isOusted()) {
                                                                player.set(Attributes.POOL, player.pool() + 1);
                                                        }
                                                })))
                                .trigger(TriggerDefinitionBuilder.create("100172:contract_leave_ready")
                                                .name("The Black Throne: Contract Target Left Ready")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> {
                                                        UUID leavingId = context.subjectId();
                                                        if (leavingId == null) {
                                                                return;
                                                        }
                                                        game.views()
                                                                        .filter(v -> leavingId.equals(v.id()))
                                                                        .findFirst()
                                                                        .ifPresent(leaving -> leaving.attachedViews()
                                                                                        .forEach(att -> armBlackThroneForContract(
                                                                                                        game, att)));
                                                })));

                add(cards, CardBuilder.create("102236")
                                .name("The British Museum, London")
                                .type("Master")
                                .location()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

                add(cards, CardBuilder.create("100348")
                                .name("The Church of Vindicated Faith")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .usable(controlsReadyClan("Ministry"))));

                add(cards, CardBuilder.create("100490")
                                .name("The Damned")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("100543")
                                .name("The Diamond Thunderbolt")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("100656")
                                .name("The Erciyes Fragments")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("100667")
                                .name("The Eternals of Sirius")
                                .type("Master")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(4))));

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
                                                .master()));

                add(cards, CardBuilder.create("101042")
                                .name("The Khabar: Community")
                                .type("Master")
                                .unique()
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Banu Haqim")))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        game.checkContest(card);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("101042:burn")
                                                .name("The Khabar: Community (Burn)")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                card))))
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())
                                                .usable(providerInPlay())));

                add(cards, CardBuilder.create("101070")
                                .name("The Labyrinth")
                                .type("Master")
                                .clan("Nosferatu")
                                .poolCost(1)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))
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
                                                .assignable(vampireOfClan("Nosferatu"))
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
                                                .usable(controlsReadyClan("Toreador"))));

                add(cards, CardBuilder.create("101157")
                                .name("The Malkavian Seven Miseries")
                                .type("Master")
                                .clan("Malkavian")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Malkavian")))));

                add(cards, CardBuilder.create("101172")
                                .name("The Marrakesh Codex")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(canPayPool(1))));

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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Banu Haqim")))));

                add(cards, CardBuilder.create("101359")
                                .name("The Path of Bone")
                                .type("Master")
                                .clan("Giovanni")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Giovanni")))));

                add(cards, CardBuilder.create("101362")
                                .name("The Path of Harmony")
                                .type("Master")
                                .clan("Ahrimane")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ahrimane")))));

                add(cards, CardBuilder.create("101363")
                                .name("The Path of Lilith")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("101364")
                                .name("The Path of Metamorphosis")
                                .type("Master")
                                .clan("Tzimisce")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Tzimisce")))));

                add(cards, CardBuilder.create("101365")
                                .name("The Path of Night")
                                .type("Master")
                                .clan("Lasombra")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Lasombra")))));

                add(cards, CardBuilder.create("101366")
                                .name("The Path of Paradox")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ravnos")))));

                add(cards, CardBuilder.create("101367")
                                .name("The Path of Retribution")
                                .type("Master")
                                .clan("Salubri antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                        canPayPool(1),
                                                        controlsReadyClan("Salubri antitribu")))));

                add(cards, CardBuilder.create("101368")
                                .name("The Path of Service")
                                .type("Master")
                                .clan("Gargoyle")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Gargoyle")))));

                add(cards, CardBuilder.create("101369")
                                .name("The Path of Tears")
                                .type("Master")
                                .clan("Salubri")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Salubri")))));

                add(cards, CardBuilder.create("101373")
                                .name("The Path of Typhon")
                                .type("Master")
                                .clan("Ministry")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ministry")))));
        }

        private static void registerPart12(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101370")
                                .name("The Path of the Feral Heart")
                                .type("Master")
                                .clan("Gangrel antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                        canPayPool(1),
                                                        controlsReadyClan("Gangrel antitribu")))));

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
                                                .usable(controlsReadyClan("Ministry"))));

                add(cards, CardBuilder.create("101653")
                                .name("The Rose Foundation")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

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
                                                .usable(controlsReadyClan("Nosferatu"))));

                add(cards, CardBuilder.create("101881")
                                .name("The Stranger Among Us")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("102017")
                                .name("The Treatment")
                                .type("Master")
                                .clan("Ravnos")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ravnos")))));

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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Blood Brother")))));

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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Giovanni")))));

                add(cards, CardBuilder.create("102002")
                                .name("Toy Chest Test")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .master()));

                add(cards, CardBuilder.create("102009")
                                .name("Transcendent Laibon")
                                .type("Master")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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

                add(cards, CardBuilder.create("102029")
                                .name("Trophy: Diablerie")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102030")
                                .name("Trophy: Discipline")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102031")
                                .name("Trophy: Domain")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102032")
                                .name("Trophy: Hunting Ground")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102033")
                                .name("Trophy: Library")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102034")
                                .name("Trophy: No Questions")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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

                add(cards, CardBuilder.create("102037")
                                .name("Trophy: Revered")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102038")
                                .name("Trophy: Safe Passage")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102039")
                                .name("Trophy: Wealth")
                                .type("Master")
                                .trophy()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
        }

        private static void registerPart13(Map<String, Card> cards) {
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

                add(cards, CardBuilder.create("102080")
                                .name("Unnatural Disaster")
                                .type("Master")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(2))));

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
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyClan("Nosferatu antitribu")))));

                add(cards, CardBuilder.create("102088")
                                .name("Vampiric Disease")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102092")
                                .name("Vast Wealth")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(isReadyAndUnlocked())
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
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Ventrue")))));

                add(cards, CardBuilder.create("102109")
                                .name("Ventrue Headquarters")
                                .type("Master")
                                .clan("Ventrue")
                                .poolCost(1)
                                .unique()
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))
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
                                .investment()
                                .clan("Ventrue antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsReadyClan("Ventrue antitribu"))));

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
                                                .master()));

                add(cards, CardBuilder.create("102119")
                                .name("Vigil: The Thin Line")
                                .type("Master")
                                .clan("Defender")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(controlsMinionMatching(
                                                                allOf(isReady(), isImbued(), hasClan(
                                                                                "Defender"))))));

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
                                                .master()));

                add(cards, CardBuilder.create("102126")
                                .name("Visit from the Capuchin")
                                .type("Master")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("102133")
                                .name("Vox Senis")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("102134")
                                .name("Vulnerability")
                                .type("Master")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))));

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
                                                .masterOutOfTurn()));

                add(cards, CardBuilder.create("102149")
                                .name("Warsaw Station")
                                .type("Master")
                                .unique()
                                .location()
                                .clan("Nosferatu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(2), controlsReadyClan("Nosferatu")))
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
                                .watchtower()
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102156")
                                .name("Watchtower: Four Ride Forth")
                                .type("Master")
                                .watchtower()
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102158")
                                .name("Watchtower: The Wolves Feed")
                                .type("Master")
                                .watchtower()
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                isSeraph()))))));

                add(cards, CardBuilder.create("102166")
                                .name("Week of Nightmares")
                                .type("Master")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                controlsReadyClan("Ravnos"),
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
                                                .assignable(vampireOfClan("Ravnos"))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> subject != null
                                                                                && game.views().anyMatch(v -> v
                                                                                                .optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && !v.isContested()
                                                                                                && !v.id().equals(
                                                                                                                subject.id())
                                                                                                && isVampire().test(
                                                                                                                game, v)
                                                                                                && hasClan("Ravnos")
                                                                                                                .test(game, v)
                                                                                                && canPayBlood(1).test(
                                                                                                                game,
                                                                                                                v))))
                                                .usable(providerInPlay())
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
                                                .master()));

                add(cards, CardBuilder.create("102180")
                                .name("Wider View")
                                .type("Master")
                                .trifle()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(canPayPool(1))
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
                                                .masterOutOfTurn()));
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
                                .unique()
                                .location()
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_action")
                                                .name("Yoruba Shrine: Lock to Fail Directed Action")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                ActionState.SELECT_BLOCKERS),
                                                                hasImpulse(),
                                                                (game, subject) -> subject != null
                                                                                && game.view().currentAction()
                                                                                                .filter(ActionView::isDirected)
                                                                                                .filter(a -> a.blockAttempt() == 0
                                                                                                                && a.attachedEffects()
                                                                                                                                .stream()
                                                                                                                                .allMatch(e -> e.definition()
                                                                                                                                                .isAsActionIsAnnounced()))
                                                                                                .flatMap(ActionView::targetMinion)
                                                                                                .filter(target -> isControlledReadyBanuHaqim(
                                                                                                                game,
                                                                                                                target,
                                                                                                                subject.id()))
                                                                                                .isPresent()))
                                                .usable(providerUnlockedControlledBySubject())
                                                .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                        shrine.set(Attributes.LOCKED, true);
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.actingMinion()
                                                                                .ifPresent(actor -> actor.set(
                                                                                                Attributes.LOCKED,
                                                                                                false));
                                                                action.failFromEffect();
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_referendum")
                                                .name("Yoruba Shrine: Lock to Fail Referendum")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveReferendum(),
                                                                inReferendumState(ReferendumState.POLLING),
                                                                hasImpulse(),
                                                                (game, subject) -> subject != null
                                                                                && game.view().currentReferendum()
                                                                                                .filter(ref -> ref
                                                                                                                .castVotesFor() == 0
                                                                                                                && ref.castVotesAgainst() == 0
                                                                                                                && ref.ballotsFor() == 0
                                                                                                                && ref.ballotsAgainst() == 0
                                                                                                                && !ref.optionalBoolean(
                                                                                                                                Attributes.AUTO_PASSED,
                                                                                                                                false))
                                                                                                .filter(ref -> referendumChoosesControlledReadyBanuHaqim(
                                                                                                                game,
                                                                                                                ref,
                                                                                                                subject.id()))
                                                                                                .isPresent()))
                                                .usable(providerUnlockedControlledBySubject())
                                                .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                        shrine.set(Attributes.LOCKED, true);
                                                        game.view().currentReferendum().ifPresent(ref -> {
                                                                ref.callingMinion()
                                                                                .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                false));
                                                                ref.action()
                                                                                .flatMap(ActionView::actingMinion)
                                                                                .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                false));
                                                                ref.failFromEffect();
                                                        });
                                                }))));

                add(cards, CardBuilder.create("102207")
                                .name("Zillah's Valley")
                                .type("Master")
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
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
                                                .usable(canPayPool(1))));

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
                                                .usable(controlsReadyClan("Brujah"))));

                add(cards, CardBuilder.create("102371")
                                .name("Bar \u00daltimo Trago, Campina Grande")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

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
                                                .usable(canPayPool(1))));

                add(cards, CardBuilder.create("102377")
                                .name("Destilaria Estrela da Para\u00edba")
                                .type("Master")
                                .location()
                                .clan("Nosferatu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

                add(cards, CardBuilder.create("102378")
                                .name("Double Spiral Corporation")
                                .type("Master")
                                .location()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102387")
                                .name("Palavra Sagrada, Rio de Janeiro")
                                .type("Master")
                                .location()
                                .clan("Caitiff")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Caitiff")))));

                add(cards, CardBuilder.create("102366")
                                .name("Porto de Santos")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102388")
                                .name("Respected Representative")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()));

                add(cards, CardBuilder.create("102390")
                                .name("St. Patrick's Cathedral, New York")
                                .type("Master")
                                .location()
                                .clan("Lasombra")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(canPayPool(1), controlsReadyClan("Lasombra")))));

                add(cards, CardBuilder.create("102369")
                                .name("The Art Hole, New York")
                                .type("Master")
                                .location()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                allOf(isReady(), isVampire(), hasTitle(
                                                                                                Title.PRIMOGEN)))))));
        }

}
