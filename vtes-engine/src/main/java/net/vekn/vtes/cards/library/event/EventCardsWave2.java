package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Wave 2 Event card implementations (11 phase- and turn-trigger Event cards) together with
 * their resolution-time follow-up decision definitions.
 */
public final class EventCardsWave2 {

    /**
     * Follow-up decision action ID for {@code Conquest of Humanity} ({@code 100409}): prey chooses
     * whether to burn 2 pool or burn the targeted location.
     */
    public static final String CONQUEST_PREY_DECISION = "100409:prey_decision";

    /**
     * Follow-up decision action ID for {@code Nightmares upon Nightmares} ({@code 101285}): active
     * Methuselah chooses whether to lock the next affected minion or discard a card.
     */
    public static final String NIGHTMARES_MINION_DECISION = "101285:minion_decision";

    /**
     * Follow-up decision action ID for {@code Nightmares upon Nightmares} ({@code 101285}): active
     * Methuselah chooses which card from hand to discard (not replaced until the master phase).
     */
    public static final String NIGHTMARES_DISCARD_CARD = "101285:discard_card";

    /**
     * Follow-up decision action ID for {@code Waiting Game} ({@code 102136}): Anarch's controller
     * chooses whether that Anarch burns 1 blood or becomes Camarilla.
     */
    public static final String WAITING_GAME_ANARCH_DECISION = "102136:anarch_decision";

    private static final String OPT_PAY_2_POOL = "PAY_2_POOL";
    private static final String OPT_BURN_LOCATION = "BURN_LOCATION";
    private static final String OPT_LOCK = "LOCK";
    private static final String OPT_DISCARD = "DISCARD";
    private static final String OPT_BURN_BLOOD = "BURN_BLOOD";
    private static final String OPT_BECOME_CAMARILLA = "BECOME_CAMARILLA";

    private EventCardsWave2() {
    }

    /**
     * Returns all follow-up decision {@link GameActionDefinition}s required by Wave 2 Event cards.
     *
     * @return immutable list of follow-up game action definitions
     */
    public static List<GameActionDefinition> followUpDefinitions() {
        return List.of(
                conquestPreyDecision(),
                nightmaresMinionDecision(),
                nightmaresDiscardCard(),
                waitingGameAnarchDecision());
    }

    /**
     * Builds {@code Anthelios, The Red Star} ({@code 100074}) [BANNED]:
     * {@code Gehenna. Once each master phase, a Methuselah can use a master phase action to
     * exchange a master card in his or her hand for one in his or her ash heap.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder antheliosTheRedStar(String id) {
        return CardBuilder.create(id)
                .name("Anthelios, The Red Star")
                .type(CardTypes.EVENT)
                .gehenna()
                .banned()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":exchange")
                        .name("Anthelios, The Red Star: Exchange Master Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.MASTER).test(game, p)
                                && inWindow(GameWindow.MASTER_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && hasMasterAction().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && p.hand().stream().anyMatch(EventCardsWave2::isMasterLibraryCard)
                                && p.ashHeap().stream().anyMatch(EventCardsWave2::isMasterLibraryCard))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master card in your hand to exchange")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    if (p == null) {
                                        return List.of();
                                    }
                                    return p.hand().stream()
                                            .filter(EventCardsWave2::isMasterLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose a Master card in your ash heap to put in your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    if (p == null) {
                                        return List.of();
                                    }
                                    return p.ashHeap().stream()
                                            .filter(EventCardsWave2::isMasterLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            View handCard = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View ashCard = av.optionalId(Attributes.TARGET_CARD_2)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay() || player == null
                                    || handCard == null || ashCard == null
                                    || !handCard.isInRegion(Region.HAND)
                                    || !ashCard.isInRegion(Region.ASH_HEAP)
                                    || player.masterActions() < 1) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.moveTo(Region.HAND);
                            ashCard.set(Attributes.INDEX, player.hand().size());
                            player.reconcile();
                            String handName = handCard.optionalCard().map(Card::name).orElse("Master card");
                            String ashName = ashCard.optionalCard().map(Card::name).orElse("Master card");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "exchanged " + handName + " for " + ashName);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Becoming of Ennoia} ({@code 100148}):
     * {@code Gehenna. Do not replace until your next discard phase. Requires at least two other
     * Gehenna cards controlled by other Methuselahs in play. During each Methuselah's unlock phase,
     * he or she chooses a ready vampire he or she controls. The chosen vampire takes 1 unpreventable
     * damage. <Earth Meld> cards cost 2 additional blood.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder becomingOfEnnoia(String id) {
        return CardBuilder.create(id)
                .name("Becoming of Ennoia")
                .type(CardTypes.EVENT)
                .gehenna()
                .costModifier(CostModifier.activePermanent((source, ctx) ->
                        ctx != null && ctx.card() != null && "100601".equals(ctx.card().id())
                                ? CostModifier.CostDelta.blood(2)
                                : CostModifier.CostDelta.ZERO))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_damage")
                        .name("Becoming of Ennoia: Choose Vampire for 1 Unpreventable Damage")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && game.views().anyMatch(v -> isReadyControlledVampire(game, v, p.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to take 1 unpreventable damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReadyControlledVampire(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || target == null || !target.isInReadyRegion()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            MinionActionResolvers.inflictNonCombatDamage(game, provider, target, 1, false);
                            game.reconcile();
                            String name = target.optionalCard().map(Card::name).orElse("Vampire");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    name + " took 1 unpreventable damage");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject != null
                                && EventCardHelpers.gehennaEventsControlledByOthersCount(game, subject.id()) >= 2));
    }

    /**
     * Builds {@code Blood Trade} ({@code 100215}):
     * {@code Gehenna. Burn all boons. No more boons can be put in play. During each Methuselah's
     * unlock phase, that Methuselah can move 1 blood from a vampire they control to a vampire
     * controlled by another Methuselah.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder bloodTrade(String id) {
        return CardBuilder.create(id)
                .name("Blood Trade")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Blood Trade: Move 1 Blood to Another Methuselah's Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && game.views().anyMatch(v -> isOwnVampireWithBlood(game, v, p.id()))
                                && game.views().anyMatch(v -> isOtherMethuselahInPlayVampire(game, v, p.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to move 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isOwnVampireWithBlood(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a vampire controlled by another Methuselah to receive 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isOtherMethuselahInPlayVampire(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View src = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || src == null || dst == null
                                    || src.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            StandardGameActions.payBlood(src, 1);
                            StandardGameActions.gainBloodCapped(dst, 1);
                            game.reconcile();
                            String srcName = src.optionalCard().map(Card::name).orElse("Vampire");
                            String dstName = dst.optionalCard().map(Card::name).orElse("Vampire");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "moved 1 blood from " + srcName + " to " + dstName);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            int burned = 0;
                            for (View v : game.views().toList()) {
                                if (v.isInPlay()
                                        && v.optionalCard().map(Card::isBoon).orElse(false)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, v);
                                    burned++;
                                }
                            }
                            if (burned > 0) {
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned " + burned + " boon(s)");
                            }
                        }));
    }

    /**
     * Builds {@code Conquest of Humanity} ({@code 100409}):
     * {@code Gehenna. Requires 2 or more other Gehenna events in play. Do not replace until your
     * next discard phase. During each Methuselah's unlock phase, that Methuselah can choose a
     * location controlled by their prey. The chosen location is burned unless its controller
     * burns 2 pool.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder conquestOfHumanity(String id) {
        return CardBuilder.create(id)
                .name("Conquest of Humanity")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":target_location")
                        .name("Conquest of Humanity: Target Prey's Location")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isActiveInPlay() || provider.isUsedThisTurn()
                                    || !(subject instanceof PlayerView p)
                                    || !inPhase(Phase.UNLOCK).test(game, p)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                    || !isActivePlayer().test(game, p)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView prey = p.prey();
                            return prey != null && !prey.isOusted()
                                    && game.views().anyMatch(v -> isControlledLocation(v, prey.id()));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location controlled by your prey (burned unless they burn 2 pool)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    PlayerView prey = p != null ? p.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isControlledLocation(v, prey.id()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View loc = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || loc == null || !loc.isInPlay()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            PlayerView locCtrl = game.view().player(loc.controllerId());
                            String locName = loc.optionalCard().map(Card::name).orElse("Location");
                            if (locCtrl == null || locCtrl.isOusted() || locCtrl.pool() < 2) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                                game.reconcile();
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned " + locName + " (controller cannot burn 2 pool)");
                                return;
                            }
                            Map<String, String> extra = new LinkedHashMap<>();
                            extra.put(Attributes.TARGET_CARD, loc.id().toString());
                            extra.put(Attributes.PROVIDER, provider.id().toString());
                            StandardGameActions.openFollowUpPrompt(
                                    game, CONQUEST_PREY_DECISION, locCtrl.id(), locCtrl.id(), null, extra);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(2)));
    }

    /**
     * Builds {@code Dragonbound} ({@code 100581}):
     * {@code Gehenna. Do not replace as long as this card is in play. During each Methuselah's
     * discard phase, that Methuselah burns 1 pool for each vampire in torpor they control.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder dragonbound(String id) {
        return CardBuilder.create(id)
                .name("Dragonbound")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_burn")
                        .name("Dragonbound: Burn 1 Pool per Vampire in Torpor")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.DISCARD).test(game, p)
                                && inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && countControlledTorporVampires(game, p.id()) > 0)
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay() || player == null) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            int count = countControlledTorporVampires(game, player.id());
                            if (count > 0) {
                                StandardGameActions.payPool(game, player, count);
                                game.reconcile();
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned " + count + " pool for " + count + " vampire(s) in torpor");
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code The New Inquisition} ({@code 101279}):
     * {@code Gehenna. Requires 1 or more other Gehenna events in play. Do not replace until a
     * titled vampire goes to torpor. During each Methuselah's unlock phase, that Methuselah can
     * choose a ready vampire controlled by their prey. The chosen vampire takes 1 unpreventable
     * environmental damage. Titled vampires can call a referendum to burn this card as a +1
     * stealth political action.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theNewInquisition(String id) {
        return CardBuilder.create(id)
                .name("The New Inquisition")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_damage")
                        .name("The New Inquisition: 1 Unpreventable Damage to Prey's Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isActiveInPlay() || provider.isUsedThisTurn()
                                    || !(subject instanceof PlayerView p)
                                    || !inPhase(Phase.UNLOCK).test(game, p)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                    || !isActivePlayer().test(game, p)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView prey = p.prey();
                            return prey != null && !prey.isOusted()
                                    && game.views().anyMatch(v -> isReadyControlledVampire(game, v, prey.id()));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire controlled by your prey to take 1 unpreventable environmental damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    PlayerView prey = p != null ? p.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isReadyControlledVampire(av.game(), v, prey.id()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || target == null || !target.isInReadyRegion()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            MinionActionResolvers.inflictNonCombatDamage(game, provider, target, 1, false);
                            game.reconcile();
                            String name = target.optionalCard().map(Card::name).orElse("Vampire");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    name + " took 1 unpreventable environmental damage");
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("The New Inquisition: Burn")
                        .action(ActionDefinition.builder()
                                .political()
                                .baseStealth(1)
                                .directed(false)
                                .requiresTitled(true))
                        .political(ReferendumDefinition.builder(id + ":burn")
                                .resolvePassed((game, referendum) -> referendum
                                        .sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions
                                                .burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && isTitled().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_TITLED_TO_TORPOR)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(1)));
    }

    /**
     * Builds {@code Nightmares upon Nightmares} ({@code 101285}):
     * {@code Gehenna. Do not replace until your next discard phase. During each Methuselah's unlock
     * phase, for each minion they control, they lock that minion unless they discard a card; cards
     * discarded this way are not replaced until the master phase. Mortal allies and vampires with
     * capacity greater than the number of Gehenna events in play ignore this effect.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder nightmaresUponNightmares(String id) {
        return CardBuilder.create(id)
                .name("Nightmares upon Nightmares")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_resolve")
                        .name("Nightmares upon Nightmares: Lock Minions or Discard")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && !nightmaresAffectedMinions(game, p.id()).isEmpty())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay() || player == null) {
                                return;
                            }
                            // [ANK 20250121]: triggers once per unlock phase; minions entering later are unaffected
                            provider.markUsedThisTurn();
                            List<UUID> queue = nightmaresAffectedMinions(game, player.id());
                            advanceNightmaresQueue(game, player, provider.id(), queue,
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Recalled to the Founder} ({@code 101566}):
     * {@code Gehenna. Requires 2 or more other Gehenna events in play. Do not replace as long as
     * this card is in play. During each Methuselah's unlock phase, if that Methuselah controls 3
     * or more vampires of the same clan, they burn one of those vampires. If that vampire's
     * capacity is 6 or more, that Methuselah ignores this effect until the end of the game.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder recalledToTheFounder(String id) {
        return CardBuilder.create(id)
                .name("Recalled to the Founder")
                .type(CardTypes.EVENT)
                .gehenna()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_vampire")
                        .name("Recalled to the Founder: Burn Vampire of Repeated Clan")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && !p.optionalBoolean(Attributes.RECALLED_TO_FOUNDER_IMMUNE, false)
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && !recalledEligibleVampires(game, p.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose one vampire from a clan of which you control 3 or more vampires to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> recalledEligibleVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || player == null || target == null
                                    || (!target.isInReadyRegion() && !target.isInTorpor())) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            int cap = target.integerValue(Attributes.CAPACITY, 0).value();
                            String name = target.optionalCard().map(Card::name).orElse("Vampire");
                            game.queue().push(Events.changeMinionRegion(
                                    target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            boolean immune = cap >= 6;
                            if (immune) {
                                player.set(Attributes.RECALLED_TO_FOUNDER_IMMUNE, true);
                            }
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + name + " (cap " + cap + ")"
                                            + (immune ? " — immune to Recalled to the Founder" : ""));
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer())
                        .usable(EventCardHelpers.requiresGehennaEventsInPlay(2)));
    }

    /**
     * Builds {@code Thirst} ({@code 101974}):
     * {@code Gehenna. After each Methuselah's minion phase ends, each ready vampire controlled by
     * that Methuselah with capacity less than the number of Gehenna events in play who did not
     * hunt during that minion phase burns 1 blood.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder thirst(String id) {
        return CardBuilder.create(id)
                .name("Thirst")
                .type(CardTypes.EVENT)
                .gehenna()
                .trigger(TriggerDefinitionBuilder.create(id + ":minion_phase_end")
                        .name("Thirst: Burn 1 Blood from Non-Hunting Vampires")
                        .onPhaseEnd(Phase.MINION)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    UUID endingPlayerId = context.subjectId() != null
                                            ? context.subjectId()
                                            : game.view().activePlayerId();
                                    if (endingPlayerId == null) {
                                        return;
                                    }
                                    int gehennaCount = StandardGameActions.gehennaEventsInPlayCount(game);
                                    List<String> affected = new ArrayList<>();
                                    for (View v : game.views().toList()) {
                                        if (!isReadyControlledVampire(game, v, endingPlayerId)) {
                                            continue;
                                        }
                                        if (v.integerValue(Attributes.CAPACITY, 0).value() >= gehennaCount) {
                                            continue;
                                        }
                                        if (v.optionalBoolean(Attributes.HUNTED_THIS_TURN, false)) {
                                            continue;
                                        }
                                        if (v.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(v, 1);
                                            affected.add(v.optionalCard().map(Card::name).orElse("Vampire"));
                                        }
                                    }
                                    if (!affected.isEmpty()) {
                                        game.reconcile();
                                        game.view().recordActionStatusLog(
                                                endingPlayerId,
                                                card.id(),
                                                id + ":minion_phase_end",
                                                "Thirst",
                                                "burned 1 blood from " + String.join(", ", affected));
                                    }
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code The Uncoiling} ({@code 102057}):
     * {@code Do not replace as long as this card is in play. During your discard phase, burn
     * another event at random. Other Methuselahs can use a discard phase action and burn X pool
     * to burn this card, where X is the number of other events in play.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder theUncoiling(String id) {
        return CardBuilder.create(id)
                .name("The Uncoiling")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_random_event")
                        .name("The Uncoiling: Burn Another Event at Random")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && inPhase(Phase.DISCARD).test(game, p)
                                && inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && !EventCardHelpers.otherEventsInPlay(game, provider.id()).isEmpty())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isActiveInPlay()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            List<View> others = EventCardHelpers.otherEventsInPlay(game, provider.id());
                            if (others.isEmpty()) {
                                return;
                            }
                            View chosen = others.get(ThreadLocalRandom.current().nextInt(others.size()));
                            String name = chosen.optionalCard().map(Card::name).orElse("Event");
                            StandardGameActions.burnPermanentToAshHeap(game, chosen);
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + name + " at random");
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_uncoiling")
                        .name("The Uncoiling: Burn X Pool to Burn The Uncoiling")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isActiveInPlay()
                                    || !(subject instanceof PlayerView p)
                                    || p.id().equals(provider.controllerId())
                                    || !inPhase(Phase.DISCARD).test(game, p)
                                    || !inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                                    || !isActivePlayer().test(game, p)
                                    || p.discardActions() < 1
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            int x = EventCardHelpers.otherEventsInPlay(game, provider.id()).size();
                            return p.pool() >= x;
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay()
                                    || player == null || player.discardActions() < 1) {
                                return;
                            }
                            int x = EventCardHelpers.otherEventsInPlay(game, provider.id()).size();
                            if (player.pool() < x) {
                                return;
                            }
                            player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                            if (x > 0) {
                                StandardGameActions.payPool(game, player, x);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + x + " pool to burn The Uncoiling");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_WHILE_IN_PLAY)
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Waiting Game} ({@code 102136}):
     * {@code Transient. Put this card in play with 10 counters. Whenever a non-Anarch vampire takes
     * an action, burn a counter from this card. Burn this card when it has no counters. During your
     * unlock phase, each anarch burns 1 blood or becomes Camarilla, and each ally burns 1 life.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder waitingGame(String id) {
        return CardBuilder.create(id)
                .name("Waiting Game")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_effect")
                        .name("Waiting Game: Anarchs Burn Blood or Join Camarilla & Allies Burn 1 Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty()
                                && hasWaitingGameTargets(game))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isActiveInPlay()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            int alliesHit = 0;
                            int autoCamarilla = 0;
                            List<UUID> anarchQueue = new ArrayList<>();
                            for (View v : game.views().toList()) {
                                if (!v.isInReadyRegion() || v.isAnyContested()) {
                                    continue;
                                }
                                if (isAlly().test(game, v)) {
                                    int life = Math.max(0, v.optionalInteger(Attributes.LIFE, 0) - 1);
                                    v.set(Attributes.LIFE, life);
                                    if (life <= 0) {
                                        game.queue().push(Events.changeMinionRegion(
                                                v.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                    }
                                    alliesHit++;
                                } else if (isVampire().test(game, v) && hasSect(Sect.ANARCH).test(game, v)) {
                                    if (v.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                        v.set(Attributes.SECT, Sect.CAMARILLA.name());
                                        autoCamarilla++;
                                    } else {
                                        anarchQueue.add(v.id());
                                    }
                                }
                            }
                            game.reconcile();
                            if (alliesHit > 0 || autoCamarilla > 0) {
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        alliesHit + " ally(s) burned 1 life"
                                                + (autoCamarilla > 0
                                                ? "; " + autoCamarilla + " empty Anarch(s) became Camarilla"
                                                : ""));
                            }
                            advanceWaitingGameQueue(game, provider.id(), anarchQueue);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> card.set(Attributes.COUNTERS, 10))));
    }

    // -------------------------------------------------------------------------
    // Follow-Up Decision Definitions
    // -------------------------------------------------------------------------

    private static GameActionDefinition conquestPreyDecision() {
        return GameActionDefinitionBuilder.create(CONQUEST_PREY_DECISION)
                .name("Conquest of Humanity: Burn 2 Pool or Burn Location")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Burn 2 pool to keep your location, or let it burn")
                        .options(av -> {
                            String locName = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(av.game()::hasView)
                                    .map(av.game()::getView)
                                    .flatMap(View::optionalCard)
                                    .map(Card::name)
                                    .orElse("location");
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            if (ctrl != null && ctrl.pool() >= 2) {
                                return List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_PAY_2_POOL, "Burn 2 pool to keep " + locName),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_BURN_LOCATION, "Burn " + locName));
                            }
                            return List.of(new ArgumentPromptSpec.OptionItem(
                                    OPT_BURN_LOCATION, "Burn " + locName));
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View loc = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (ctrl == null || loc == null || !loc.isInPlay()) {
                        return;
                    }
                    String locName = loc.optionalCard().map(Card::name).orElse("Location");
                    String opt = av.optionalString(Attributes.OPTION).orElse(OPT_BURN_LOCATION);
                    if (OPT_PAY_2_POOL.equals(opt) && ctrl.pool() >= 2) {
                        StandardGameActions.payPool(game, ctrl, 2);
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "burned 2 pool to keep " + locName);
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, loc);
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "burned " + locName);
                    }
                    game.reconcile();
                })
                .build();
    }

    private static GameActionDefinition nightmaresMinionDecision() {
        return GameActionDefinitionBuilder.create(NIGHTMARES_MINION_DECISION)
                .name("Nightmares upon Nightmares: Lock Minion or Discard Card")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock this minion or discard a card (not replaced until master phase)")
                        .options(av -> {
                            String minionName = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(av.game()::hasView)
                                    .map(av.game()::getView)
                                    .flatMap(View::optionalCard)
                                    .map(Card::name)
                                    .orElse("minion");
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            if (ctrl != null && !ctrl.hand().isEmpty()) {
                                return List.of(
                                        new ArgumentPromptSpec.OptionItem(OPT_LOCK, "Lock " + minionName),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_DISCARD, "Discard a card to keep " + minionName + " unlocked"));
                            }
                            return List.of(new ArgumentPromptSpec.OptionItem(OPT_LOCK, "Lock " + minionName));
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    View minion = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    UUID providerId = av.optionalId(Attributes.PROVIDER).orElse(null);
                    List<UUID> rest = EventCardHelpers.parseUuidQueue(
                            av.optionalString(Attributes.EVENT_FOLLOWUP_QUEUE).orElse(""));
                    if (player == null) {
                        return;
                    }
                    String opt = av.optionalString(Attributes.OPTION).orElse(OPT_LOCK);
                    if (OPT_DISCARD.equals(opt) && !player.hand().isEmpty()) {
                        Map<String, String> extra = new LinkedHashMap<>();
                        if (minion != null) {
                            extra.put(Attributes.TARGET_MINION, minion.id().toString());
                        }
                        if (providerId != null) {
                            extra.put(Attributes.PROVIDER, providerId.toString());
                        }
                        extra.put(Attributes.EVENT_FOLLOWUP_QUEUE, EventCardHelpers.joinUuidQueue(rest));
                        StandardGameActions.openFollowUpPrompt(
                                game, NIGHTMARES_DISCARD_CARD, player.id(), player.id(), null, extra);
                        return;
                    }
                    if (minion != null && minion.isInReadyRegion()) {
                        minion.set(Attributes.LOCKED, true);
                        String minionName = minion.optionalCard().map(Card::name).orElse("Minion");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "locked " + minionName);
                    }
                    game.reconcile();
                    advanceNightmaresQueue(game, player, providerId, rest,
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                })
                .build();
    }

    private static GameActionDefinition nightmaresDiscardCard() {
        return GameActionDefinitionBuilder.create(NIGHTMARES_DISCARD_CARD)
                .name("Nightmares upon Nightmares: Choose Card to Discard")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to discard (replaced at master phase)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView p = av.game().view().player(av.controllerId());
                            return p == null ? List.of() : p.hand().stream().map(View::id).toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    View card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    UUID providerId = av.optionalId(Attributes.PROVIDER).orElse(null);
                    List<UUID> rest = EventCardHelpers.parseUuidQueue(
                            av.optionalString(Attributes.EVENT_FOLLOWUP_QUEUE).orElse(""));
                    if (player == null) {
                        return;
                    }
                    if (card != null && card.isInRegion(Region.HAND)) {
                        StandardGameActions.discardCardFromHandWithoutDraw(game, player.id(), card.id());
                        player.addDelayedReplacement(Phase.MASTER,
                                net.vekn.vtes.effects.DrawContext.cardPlayReplacement(
                                        card.id(), card.optionalCardId().orElse(null), null));
                        String cardName = card.optionalCard().map(Card::name).orElse("card");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "discarded " + cardName + " (not replaced until master phase)");
                    }
                    game.reconcile();
                    advanceNightmaresQueue(game, player, providerId, rest,
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                })
                .build();
    }

    private static GameActionDefinition waitingGameAnarchDecision() {
        return GameActionDefinitionBuilder.create(WAITING_GAME_ANARCH_DECISION)
                .name("Waiting Game: Burn 1 Blood or Become Camarilla")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether this Anarch burns 1 blood or becomes Camarilla")
                        .options(av -> {
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(av.game()::hasView).map(av.game()::getView).orElse(null);
                            String name = vamp != null
                                    ? vamp.optionalCard().map(Card::name).orElse("Anarch")
                                    : "Anarch";
                            if (vamp != null && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                return List.of(
                                        new ArgumentPromptSpec.OptionItem(OPT_BURN_BLOOD, name + " burns 1 blood"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_BECOME_CAMARILLA, name + " becomes Camarilla"));
                            }
                            return List.of(new ArgumentPromptSpec.OptionItem(
                                    OPT_BECOME_CAMARILLA, name + " becomes Camarilla"));
                        })
                        .build())
                .evaluate((game, av) -> {
                    View vamp = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    UUID providerId = av.optionalId(Attributes.PROVIDER).orElse(null);
                    List<UUID> rest = EventCardHelpers.parseUuidQueue(
                            av.optionalString(Attributes.EVENT_FOLLOWUP_QUEUE).orElse(""));
                    if (vamp != null && vamp.isInReadyRegion()) {
                        String name = vamp.optionalCard().map(Card::name).orElse("Anarch");
                        String opt = av.optionalString(Attributes.OPTION).orElse(OPT_BECOME_CAMARILLA);
                        if (OPT_BURN_BLOOD.equals(opt) && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            StandardGameActions.payBlood(vamp, 1);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    name + " burned 1 blood");
                        } else {
                            vamp.set(Attributes.SECT, Sect.CAMARILLA.name());
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    name + " became Camarilla");
                        }
                    }
                    game.reconcile();
                    advanceWaitingGameQueue(game, providerId, rest);
                })
                .build();
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    private static boolean isMasterLibraryCard(CardView card) {
        return card != null && card.optionalCard()
                .map(c -> CardTypes.MASTER.equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static boolean isReadyControlledVampire(Game game, View v, UUID controllerId) {
        return v != null
                && v.isInReadyRegion()
                && !v.isAnyContested()
                && controllerId.equals(v.optionalControllerId().orElse(null))
                && isVampire().test(game, v);
    }

    private static boolean isOwnVampireWithBlood(Game game, View v, UUID controllerId) {
        return v != null
                && (v.isInReadyRegion() || v.isInTorpor())
                && !v.isAnyContested()
                && controllerId.equals(v.optionalControllerId().orElse(null))
                && isVampire().test(game, v)
                && v.optionalInteger(Attributes.BLOOD, 0) >= 1;
    }

    private static boolean isOtherMethuselahInPlayVampire(Game game, View v, UUID controllerId) {
        return v != null
                && (v.isInReadyRegion() || v.isInTorpor())
                && !v.isAnyContested()
                && !controllerId.equals(v.optionalControllerId().orElse(null))
                && isVampire().test(game, v);
    }

    private static boolean isControlledLocation(View v, UUID controllerId) {
        return v != null
                && v.isActiveInPlay()
                && controllerId.equals(v.optionalControllerId().orElse(null))
                && v.optionalCard().map(Card::isLocation).orElse(false);
    }

    private static int countControlledTorporVampires(Game game, UUID controllerId) {
        return (int) game.views()
                .filter(v -> v.isInTorpor()
                        && !v.isAnyContested()
                        && controllerId.equals(v.optionalControllerId().orElse(null))
                        && isVampire().test(game, v))
                .count();
    }

    private static List<UUID> nightmaresAffectedMinions(Game game, UUID controllerId) {
        int gehennaCount = StandardGameActions.gehennaEventsInPlayCount(game);
        List<UUID> result = new ArrayList<>();
        for (View v : game.views().toList()) {
            if (!v.isInReadyRegion() || v.isAnyContested()
                    || !controllerId.equals(v.optionalControllerId().orElse(null))
                    || !isMinion().test(game, v)) {
                continue;
            }
            if (EventCardHelpers.isMortalAlly(game, v)) {
                continue;
            }
            if (isVampire().test(game, v)
                    && v.integerValue(Attributes.CAPACITY, 0).value() > gehennaCount) {
                continue;
            }
            result.add(v.id());
        }
        return result;
    }

    private static void advanceNightmaresQueue(
            Game game, PlayerView player, UUID providerId, List<UUID> queue, UUID logId) {
        List<UUID> live = new ArrayList<>();
        for (UUID id : queue) {
            if (game.hasView(id) && game.getView(id).isInReadyRegion()) {
                live.add(id);
            }
        }
        if (live.isEmpty()) {
            return;
        }
        if (player.hand().isEmpty()) {
            int locked = 0;
            for (UUID id : live) {
                View m = game.getView(id);
                m.set(Attributes.LOCKED, true);
                locked++;
            }
            game.reconcile();
            if (logId != null && locked > 0) {
                game.view().appendActionLogDetail(logId, "locked " + locked + " minion(s) (no cards in hand)");
            }
            return;
        }
        UUID head = live.getFirst();
        List<UUID> tail = live.subList(1, live.size());
        Map<String, String> extra = new LinkedHashMap<>();
        extra.put(Attributes.TARGET_MINION, head.toString());
        if (providerId != null) {
            extra.put(Attributes.PROVIDER, providerId.toString());
        }
        extra.put(Attributes.EVENT_FOLLOWUP_QUEUE, EventCardHelpers.joinUuidQueue(tail));
        StandardGameActions.openFollowUpPrompt(
                game, NIGHTMARES_MINION_DECISION, player.id(), player.id(), null, extra);
    }

    private static List<UUID> recalledEligibleVampires(Game game, UUID controllerId) {
        Map<Clan, List<UUID>> byClan = new EnumMap<>(Clan.class);
        for (View v : game.views().toList()) {
            if ((!v.isInReadyRegion() && !v.isInTorpor()) || v.isAnyContested()
                    || !controllerId.equals(v.optionalControllerId().orElse(null))
                    || !isVampire().test(game, v)) {
                continue;
            }
            CardRequirements.evaluatedClan(v).ifPresent(clan ->
                    byClan.computeIfAbsent(clan, ignored -> new ArrayList<>()).add(v.id()));
        }
        List<UUID> eligible = new ArrayList<>();
        for (List<UUID> ids : byClan.values()) {
            if (ids.size() >= 3) {
                eligible.addAll(ids);
            }
        }
        return eligible;
    }

    private static boolean hasWaitingGameTargets(Game game) {
        return game.views().anyMatch(v -> v.isInReadyRegion() && !v.isAnyContested()
                && (isAlly().test(game, v)
                || (isVampire().test(game, v) && hasSect(Sect.ANARCH).test(game, v))));
    }

    private static void advanceWaitingGameQueue(Game game, UUID providerId, List<UUID> queue) {
        while (!queue.isEmpty()) {
            UUID head = queue.getFirst();
            List<UUID> tail = queue.subList(1, queue.size());
            if (!game.hasView(head)) {
                queue = tail;
                continue;
            }
            View vamp = game.getView(head);
            if (!vamp.isInReadyRegion() || !hasSect(Sect.ANARCH).test(game, vamp)) {
                queue = tail;
                continue;
            }
            UUID ctrlId = vamp.optionalControllerId().orElse(null);
            if (ctrlId == null) {
                queue = tail;
                continue;
            }
            if (vamp.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                vamp.set(Attributes.SECT, Sect.CAMARILLA.name());
                queue = tail;
                continue;
            }
            Map<String, String> extra = new LinkedHashMap<>();
            extra.put(Attributes.TARGET_MINION, head.toString());
            if (providerId != null) {
                extra.put(Attributes.PROVIDER, providerId.toString());
            }
            extra.put(Attributes.EVENT_FOLLOWUP_QUEUE, EventCardHelpers.joinUuidQueue(tail));
            StandardGameActions.openFollowUpPrompt(
                    game, WAITING_GAME_ANARCH_DECISION, ctrlId, ctrlId, null, extra);
            return;
        }
    }
}
