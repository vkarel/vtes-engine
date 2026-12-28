package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.arguments.*;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Card-specific follow-up prompts, ally/equipment play resolvers, and targeting helpers
 * extracted from {@link StandardGameActions}.
 */
public final class StandardCardFollowUpActions {

    private StandardCardFollowUpActions() {
    }

    /**
     * Internal game action prompting the acting Methuselah to split the rescue
     * blood cost
     * between the acting vampire and the rescued vampire.
     *
     * @return the {@link GameActionDefinition} for rescue blood split
     */
    public static GameActionDefinition rescuePaySplit() {
        return GameActionDefinitionBuilder.create(RESCUE_PAY_SPLIT)
                .name("Rescue Blood Split")
                .use()
                .usable((game, subject) -> false)
                .argument(NumberRangeArgument.builder(Attributes.RESCUE_ACTOR_BLOOD)
                        .description("Choose blood paid by the acting minion")
                        .min(actionView -> {
                            int cost = actionView.optionalInteger(Attributes.AMOUNT, DEFAULT_RESCUE_BLOOD_COST);
                            int targetBlood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.max(0, cost - targetBlood);
                        })
                        .max(actionView -> {
                            int cost = actionView.optionalInteger(Attributes.AMOUNT, DEFAULT_RESCUE_BLOOD_COST);
                            int actorBlood = actionView.optionalId(Attributes.ACTING_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(cost, actorBlood);
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, promptView) -> promptView.optionalId(Attributes.ACTION)
                        .map(id -> game.getView(id, ActionView.class))
                        .ifPresent(action -> {
                            action.set(Attributes.RESCUE_ACTOR_BLOOD,
                                    promptView.optionalInteger(Attributes.RESCUE_ACTOR_BLOOD, 0));
                            game.queue().pushFirst(Events.resolveAction(action.id()));
                        }))
                .build();
    }

    /**
     * Internal game action prompting the blocking vampire's controller whether to
     * commit
     * diablerie (and trigger a Blood Hunt) after blocking a self-rescue from
     * torpor.
     *
     * @return the {@link GameActionDefinition} for blocked self-rescue diablerie
     * choice
     */
    public static GameActionDefinition selfRescueBlockedDiablerie() {
        return GameActionDefinitionBuilder.create(SELF_RESCUE_BLOCKED_DIABLERIE)
                .name("Diablerie After Blocking Self-Rescue")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.DIABLERIE_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to commit diablerie or decline")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.DIABLERIE, "Commit Diablerie"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.DECLINE, "Decline")))
                        .build())
                .evaluate((game, promptView) -> {
                    ActionView action = game.getView(promptView.mandatoryId(Attributes.ACTION), ActionView.class);
                    action.set(Attributes.POST_BLOCK_DONE, true);
                    String choice = promptView.optionalString(Attributes.DIABLERIE_CHOICE)
                            .orElse(OptionTokens.DECLINE);
                    if (OptionTokens.DIABLERIE.equals(choice)) {
                        View blocker = game.getView(promptView.mandatoryId(Attributes.ACTING_MINION));
                        View victim = game.getView(promptView.mandatoryId(Attributes.TARGET_MINION));
                        completeDiablerie(game, action, blocker, victim);
                    }
                    game.queue().pushFirst(Events.resolveAction(action.id()));
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code War Ghoul} burning a controlled ally or retainer after entering play.
     *
     * @return the {@code War Ghoul} enter-play sacrifice definition
     */
    public static GameActionDefinition warGhoulSacrifice() {
        return GameActionDefinitionBuilder.create(WAR_GHOUL_SACRIFICE)
                .name("War Ghoul: Burn an Ally or Retainer You Control")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an ally or retainer you control to burn")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY, Region.UNCONTROLLED, Region.IN_PLAY)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isControlledAllyOrRetainerInPlay(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    View target = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                    burnAllyOrRetainer(game, target);
                    String targetName = target.optionalCard().map(Card::name).orElse("ally/retainer");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "burned " + targetName);
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Triggers {@code War Ghoul}'s enter-play sacrifice: if the controller has only
     * {@code warGhoul} itself among controlled allies/retainers, burns it immediately;
     * otherwise opens the {@link #WAR_GHOUL_SACRIFICE} follow-up prompt.
     *
     * @param game           the current game instance
     * @param warGhoul       the newly entered War Ghoul card view
     * @param controllerId   controller Methuselah UUID
     * @param parentActionId optional parent ongoing action UUID
     */
    public static void triggerWarGhoulEnterPlaySacrifice(
            Game game,
            View warGhoul,
            UUID controllerId,
            UUID parentActionId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(warGhoul, "warGhoul is null");
        Objects.requireNonNull(controllerId, "controllerId is null");
        if (warGhoul.optionalBoolean("warGhoulSacrificeTriggered", false)) {
            return;
        }
        warGhoul.set("warGhoulSacrificeTriggered", true);
        List<View> candidates = game.views()
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isControlledAllyOrRetainerInPlay(game, v))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }
        if (candidates.size() == 1) {
            View only = candidates.getFirst();
            burnAllyOrRetainer(game, only);
            String name = only.optionalCard().map(Card::name).orElse("War Ghoul");
            game.view().appendCurrentActionLogDetail("burned " + name);
            return;
        }
        openFollowUpPrompt(game, WAR_GHOUL_SACRIFICE, controllerId, controllerId, parentActionId);
    }

    private static boolean isControlledAllyOrRetainerInPlay(Game game, View view) {
        if (view == null || view.isAnyContested()) {
            return false;
        }
        Region r = view.optionalEnum(Attributes.REGION, Region.class, null);
        if (r != Region.READY && r != Region.UNCONTROLLED && r != Region.IN_PLAY) {
            return false;
        }
        return view.optionalCard()
                .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static void burnAllyOrRetainer(Game game, View target) {
        if (target == null) {
            return;
        }
        StandardGameActions.burnPermanentToAshHeap(game, target);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Childe of the Revolution} allowing the acting Methuselah to optionally
     * search their library (shuffling afterward), hand, or ash heap for a Discipline
     * master card and put it on the newly created vampire.
     *
     * @return the {@code Childe of the Revolution} Discipline search definition
     */
    public static GameActionDefinition childeRevolutionDiscipline() {
        return GameActionDefinitionBuilder.create(CHILDE_REVOLUTION_DISCIPLINE)
                .name("Childe of the Revolution: Search Discipline Master Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Discipline master card from your library, hand, or ash heap (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            List<UUID> ids = new ArrayList<>();
                            player.library().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            player.hand().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            player.ashHeap().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            return ids;
                        })
                        .build())
                .evaluate((game, av) -> {
                    Optional<View> newVampOpt = av.subject();
                    boolean searchedLibrary = av.controller() instanceof PlayerView p
                            && p.library().stream().anyMatch(StandardGameActions::isDisciplineCard);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(StandardGameActions::isDisciplineCard)
                            .ifPresent(discCard -> newVampOpt.ifPresent(newVamp -> {
                                discCard.moveTo(Region.IN_PLAY);
                                newVamp.attachView(discCard);
                                game.checkContest(discCard);
                                String discName = discCard.optionalCard().map(Card::name).orElse("Discipline");
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "attached " + discName);
                            }));
                    if (searchedLibrary && av.controller() instanceof PlayerView player) {
                        shuffleLibrary(player);
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Resolves {@code Childe of the Revolution} ({@code 102246}): puts the card in play
     * as a 1-capacity non-unique Anarch vampire of the acting vampire's clan (with 0 blood,
     * so it must hunt this turn) and opens {@link #CHILDE_REVOLUTION_DISCIPLINE} if any
     * Discipline master card exists in library, hand, or ash heap.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveChildeOfTheRevolutionAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = action.actingMinion();
        String actorClan = net.vekn.vtes.cards.CardRequirements.evaluatedClan(actor)
                .map(Clan::displayName)
                .orElseGet(() -> actor.get(Card.CLAN));
        card.set(Attributes.BECAME_VAMPIRE, true);
        card.set(Attributes.CAPACITY, 1);
        card.set(Attributes.BLOOD, 0);
        card.set(Attributes.LOCKED, false);
        card.set(Attributes.MANDATORY_HUNT_THIS_TURN, true);
        card.set(Attributes.SECT, Sect.ANARCH.name());
        if (actorClan != null && !actorClan.isBlank()) {
            card.set(Attributes.CLAN, actorClan);
        }
        card.moveTo(Region.READY);
        PlayerView player = action.actingPlayer();
        player.reconcile();
        game.reconcile();
        game.view().appendCurrentActionLogDetail(
                "entered play as 1-cap Anarch"
                        + (actorClan != null && !actorClan.isBlank() ? " " + actorClan : "")
                        + " vampire");

        boolean hasDisc = player.library().stream().anyMatch(StandardGameActions::isDisciplineCard)
                || player.hand().stream().anyMatch(StandardGameActions::isDisciplineCard)
                || player.ashHeap().stream().anyMatch(StandardGameActions::isDisciplineCard);
        if (hasDisc) {
            openFollowUpPrompt(game, CHILDE_REVOLUTION_DISCIPLINE, player.id(), card.id(), action.id());
        }
    }

    /**
     * Returns UUIDs of ready unlocked Anarch vampires controlled by {@code player} that
     * can recruit or employ at least one ally or retainer currently in {@code player}'s hand
     * via {@code Piper} ({@code 101401}).
     *
     * @param game   the current game instance
     * @param player the Methuselah playing {@code Piper}
     * @return eligible Anarch vampire UUIDs
     */
    public static List<UUID> piperEligibleAnarchs(Game game, PlayerView player) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(player, "player is null");
        UUID ctrlId = player.id();
        return game.views()
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().and(isReadyAndUnlocked()).and(hasSect(Sect.ANARCH)).test(game, v))
                .filter(anarch -> !piperEligibleHandCards(game, player, anarch).isEmpty())
                .map(View::id)
                .toList();
    }

    /**
     * Returns UUIDs of Ally or Retainer cards in {@code player}'s hand whose normal
     * recruitment/employment requirements and printed costs can be met by {@code anarch}
     * via {@code Piper} ({@code 101401}).
     *
     * @param game   the current game instance
     * @param player the Methuselah playing {@code Piper}
     * @param anarch the chosen ready unlocked Anarch vampire, may be {@code null}
     * @return eligible hand card UUIDs
     */
    public static List<UUID> piperEligibleHandCards(Game game, PlayerView player, View anarch) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(player, "player is null");
        if (anarch == null || anarch.isAnyContested()) {
            return List.of();
        }
        boolean forbidRetainer = Boolean.parseBoolean(anarch.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS));
        List<UUID> eligible = new ArrayList<>();
        for (View handCard : player.hand()) {
            Card staticCard = handCard.optionalCard().orElse(null);
            if (staticCard == null) {
                continue;
            }
            boolean isAlly = staticCard.isAlly();
            boolean isRetainer = "Retainer".equalsIgnoreCase(staticCard.get(Card.TYPE));
            if (!isAlly && (!isRetainer || forbidRetainer)) {
                continue;
            }
            int printedBlood = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
            int printedPool = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
            // [LSJ 20090115-1] [ANK 20170309]: Piper is NOT an action; pass GameActionType.MASTER
            // so action-only discounts (Charisma, Erichtho) do not apply while non-action discounts do.
            CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                    new net.vekn.vtes.effects.CostModifier.CostContext(
                            game, staticCard, handCard, GameActionType.MASTER, anarch, player, null,
                            printedBlood, printedPool, 0, 0));
            if (anarch.optionalInteger(Attributes.BLOOD, 0) < eff.bloodCost()
                    || player.pool() < eff.poolCost()) {
                continue;
            }
            boolean assignable = net.vekn.vtes.cards.CardRequirements.evaluateWithoutPlayAsAliases(() ->
                    staticCard.gameActions(game)
                            .filter(def -> def.type() == GameActionType.ACTION)
                            .anyMatch(def -> def.isAssignable(game, anarch)));
            if (assignable) {
                eligible.add(handCard.id());
            }
        }
        return eligible;
    }

    /**
     * Resolves {@code Piper} ({@code 101401}): locks the chosen ready unlocked Anarch and
     * has that Anarch immediately recruit or employ the chosen Ally or Retainer from hand
     * (paying printed costs directly, not as an action, per {@code [LSJ 20090115-1]} and
     * {@code [ANK 20170309]}).
     *
     * @param game       the current game instance
     * @param actionView the committed {@code Piper} master game action view
     */
    public static void resolvePiperMaster(Game game, GameActionView actionView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        PlayerView player = actionView.controller().as(PlayerView.class);
        UUID anarchId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
        UUID cardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (anarchId == null || cardId == null || !game.hasView(anarchId) || !game.hasView(cardId)) {
            return;
        }
        View anarch = game.getView(anarchId);
        View card = game.getView(cardId);
        Card staticCard = card.optionalCard().orElse(null);
        if (staticCard == null
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                || !player.id().equals(anarch.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isVampire().and(isReadyAndUnlocked()).and(hasSect(Sect.ANARCH)).test(game, anarch)) {
            return;
        }
        int printedBlood = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                new net.vekn.vtes.effects.CostModifier.CostContext(
                        game, staticCard, card, GameActionType.MASTER, anarch, player, null,
                        printedBlood, printedPool, 0, 0));
        int bloodToPay = eff.bloodCost();
        int poolToPay = eff.poolCost();
        // Soul of the Earth (101833) [ANK 20210928]: slave Gargoyle may burn attached Soul of the Earth
        // to reduce the cost of a Gargoyle ally or retainer by up to 3 blood/pool (including Piper).
        if ((bloodToPay > 0 || poolToPay > 0)
                && "Gargoyle".equalsIgnoreCase(staticCard.get(Card.CLAN))
                && (staticCard.isAlly() || "Retainer".equalsIgnoreCase(staticCard.get(Card.TYPE)))) {
            View soulOfEarth = anarch.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                            && "101833".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .findFirst()
                    .orElse(null);
            if (soulOfEarth != null
                    && (anarch.optionalInteger(Attributes.BLOOD, 0) < bloodToPay
                    || player.pool() < poolToPay)) {
                int budget = 3;
                int bReduce = Math.min(budget, bloodToPay);
                bloodToPay -= bReduce;
                budget -= bReduce;
                int pReduce = Math.min(budget, poolToPay);
                poolToPay -= pReduce;
                burnPermanentToAshHeap(game, soulOfEarth);
            }
        }
        if (anarch.optionalInteger(Attributes.BLOOD, 0) < bloodToPay
                || player.pool() < poolToPay) {
            return;
        }
        anarch.set(Attributes.LOCKED, true);
        if (bloodToPay > 0) {
            payBlood(anarch, bloodToPay);
        }
        if (poolToPay > 0) {
            payPool(game, player, poolToPay);
        }
        String chosenLevel = actionView.optionalString(Attributes.EFFECT_LEVEL)
                .filter(s -> !s.isBlank())
                .orElseGet(() -> resolvePiperDisciplineLevel(game, staticCard, anarch));
        if (chosenLevel != null) {
            card.set(Attributes.EFFECT_LEVEL, chosenLevel);
        }
        if (staticCard.isAlly()) {
            int life = parseCardStat(staticCard, Card.LIFE, 1);
            int strength = parseCardStat(staticCard, Card.STRENGTH, 0);
            int bleed = parseCardStat(staticCard, Card.BLEED, 0);
            int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
            int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);
            card.set(Attributes.LIFE, life);
            card.set(Attributes.STARTING_LIFE, life);
            card.set(Attributes.STRENGTH, strength);
            card.set(Attributes.BLEED_AMOUNT, bleed);
            card.set(Attributes.RECRUITED_POOL_COST, eff.poolCost());
            card.set(Attributes.RECRUITED_BLOOD_COST, eff.bloodCost());
            if (stealth != 0) {
                card.set(Attributes.STEALTH, stealth);
            }
            if (intercept != 0) {
                card.set(Attributes.INTERCEPT, intercept);
            }
            card.set(Attributes.INDEX, player.uncontrolled().size());
            card.moveTo(Region.READY);
            card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
            game.checkContest(card);
            card.syncProvidedGameActions();
            player.reconcile();
            game.view().appendActionLogDetail(
                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                    "recruited " + staticCard.name() + " (" + life + " life)");
            net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                    game, net.vekn.vtes.triggers.TriggerContext.of(
                            net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
        } else if ("Retainer".equalsIgnoreCase(staticCard.get(Card.TYPE))) {
            int life = parseCardStat(staticCard, Card.LIFE, 1);
            if (life > 0) {
                card.set(Attributes.LIFE, life);
                card.set(Attributes.STARTING_LIFE, life);
            }
            card.moveTo(Region.IN_PLAY);
            anarch.attachView(card);
            game.checkContest(card);
            card.syncProvidedGameActions();
            player.reconcile();
            game.view().appendActionLogDetail(
                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                    "employed " + staticCard.name() + (life > 0 ? " (" + life + " life)" : ""));
        }
    }

    private static String resolvePiperDisciplineLevel(Game game, Card staticCard, View anarch) {
        if (staticCard == null || anarch == null) {
            return null;
        }
        List<GameActionDefinition> actionDefs = staticCard.gameActions(game)
                .filter(d -> d.type() == GameActionType.ACTION && d.isAssignable(game, anarch))
                .toList();
        boolean hasSup = actionDefs.stream()
                .anyMatch(d -> d.requiredDisciplines().stream()
                        .anyMatch(code -> hasSuperiorDiscipline(code).test(game, anarch)));
        if (hasSup) {
            return DisciplineLevel.SUPERIOR.name();
        }
        boolean hasInf = actionDefs.stream().anyMatch(d -> !d.requiredDisciplines().isEmpty());
        return hasInf ? DisciplineLevel.INFERIOR.name() : null;
    }

    /**
     * Tests whether {@code card} is a wraith or zombie ally/retainer (by {@link Card#SUBTYPE}).
     *
     * @param card candidate static card, may be {@code null}
     * @return {@code true} if {@code card} is a wraith or zombie
     */
    public static boolean isWraithOrZombieCard(Card card) {
        return card != null && (card.hasSubtype("Wraith") || card.hasSubtype("Zombie"));
    }

    /**
     * Triggers {@code Rotting Behemoth}'s enter-play effect: if the controller has at
     * least one ally or vampire in their ash heap, opens {@link #ROTTING_BEHEMOTH_REMOVE}
     * (0..1 selection); otherwise burns {@code behemoth} immediately.
     *
     * @param game           the current game instance
     * @param behemoth       the newly entered Rotting Behemoth card view
     * @param controllerId   controller Methuselah UUID
     * @param parentActionId optional parent ongoing action UUID
     */
    public static void triggerRottingBehemothEnterPlay(
            Game game,
            View behemoth,
            UUID controllerId,
            UUID parentActionId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(behemoth, "behemoth is null");
        Objects.requireNonNull(controllerId, "controllerId is null");
        if (behemoth.optionalBoolean("rottingBehemothEnterTriggered", false)) {
            return;
        }
        behemoth.set("rottingBehemothEnterTriggered", true);
        PlayerView player = game.view().player(controllerId);
        boolean hasAshHeapMinion = player.ashHeap().stream()
                .anyMatch(v -> v.optionalCard()
                        .map(c -> c.isAlly() || c.isVampire())
                        .orElse(false));
        String allyName = behemoth.optionalCard().map(Card::name).orElse("ally");
        if (!hasAshHeapMinion) {
            StandardGameActions.burnPermanentToAshHeap(game, behemoth);
            game.view().appendCurrentActionLogDetail("burned " + allyName + " (no ash heap minion)");
            return;
        }
        openFollowUpPrompt(game, ROTTING_BEHEMOTH_REMOVE, controllerId, behemoth.id(), parentActionId);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Rotting Behemoth} / {@code Shambling Hordes}: remove an ally or vampire from
     * controller's ash heap from the game, or burn the ally if none chosen.
     *
     * @return the enter-play ash-heap removal definition
     */
    public static GameActionDefinition rottingBehemothRemove() {
        return GameActionDefinitionBuilder.create(ROTTING_BEHEMOTH_REMOVE)
                .name("Remove Ally or Vampire from Ash Heap (or Burn Ally)")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an ally or vampire from your ash heap to remove from the game (or skip to burn this ally)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.ashHeap().stream()
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isAlly() || c.isVampire())
                                            .orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    Optional<View> removedOpt = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView);
                    if (removedOpt.isPresent()) {
                        View target = removedOpt.get();
                        target.moveTo(Region.REMOVED);
                        String name = target.optionalCard().map(Card::name).orElse("minion");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "removed " + name + " from game");
                    } else {
                        av.subject().ifPresent(behemoth -> {
                            String allyName = behemoth.optionalCard().map(Card::name).orElse("ally");
                            StandardGameActions.burnPermanentToAshHeap(game, behemoth);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + allyName);
                        });
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().push(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Paths in Two Worlds [OBL]} allowing the acting vampire to optionally burn
     * 1 blood to unlock after action resolution.
     *
     * @return the {@code Paths in Two Worlds [OBL]} optional unlock definition
     */
    public static GameActionDefinition pathsInTwoWorldsUnlock() {
        return GameActionDefinitionBuilder.create(PATHS_IN_TWO_WORLDS_UNLOCK)
                .name("Paths in Two Worlds: Burn 1 Blood to Unlock")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood to unlock")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("UNLOCK", "Burn 1 blood to unlock"),
                                new ArgumentPromptSpec.OptionItem("KEEP_LOCKED", "Stay locked")))
                        .build())
                .evaluate((game, av) -> {
                    if ("UNLOCK".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        av.subject()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(vamp -> {
                                    payBlood(vamp, 1);
                                    vamp.set(Attributes.LOCKED, false);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned 1 blood and unlocked");
                                });
                    }
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Split the Veil}
     * moving a wraith or zombie ally from controller's ash heap to ready region with its
     * starting life (inferior mode).
     *
     * @return the {@code Split the Veil} resurrection definition
     */
    public static GameActionDefinition splitTheVeilResurrect() {
        return GameActionDefinitionBuilder.create(SPLIT_THE_VEIL_RESURRECT)
                .name("Split the Veil: Move Wraith or Zombie Ally from Ash Heap to Ready")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Wraith or Zombie ally from your ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.ashHeap().stream()
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isAlly() && isWraithOrZombieCard(c))
                                            .orElse(false))
                                    .filter(v -> !av.game().wouldSelfContest(player.id(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = av.controller().as(PlayerView.class);
                    View ally = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                    Card staticCard = ally.optionalCard().orElse(null);
                    int life = parseCardStat(staticCard, Card.LIFE, 1);
                    int strength = parseCardStat(staticCard, Card.STRENGTH, 0);
                    int bleed = parseCardStat(staticCard, Card.BLEED, 0);
                    int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
                    int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);
                    ally.set(Attributes.LIFE, life);
                    ally.set(Attributes.STRENGTH, strength);
                    ally.set(Attributes.BLEED_AMOUNT, bleed);
                    if (stealth != 0) {
                        ally.set(Attributes.STEALTH, stealth);
                    }
                    if (intercept != 0) {
                        ally.set(Attributes.INTERCEPT, intercept);
                    }
                    if (staticCard != null && Disciplines.ALL.stream().anyMatch(d -> staticCard.get(d) != null)) {
                        ally.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                    }
                    ally.set(Attributes.LOCKED, false);
                    ally.moveTo(Region.READY);
                    game.checkContest(ally);
                    player.reconcile();
                    String allyName = staticCard != null ? staticCard.name() : "ally";
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "moved " + allyName + " to ready (" + life + " life)");
                    net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                            game, net.vekn.vtes.triggers.TriggerContext.of(
                                    net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, ally.id()));
                })
                .build();
    }

    /**
     * Checks after a successful action resolves whether {@code Cappadocian Crypt}
     * ({@code 102298}) can trigger (action required Hecata or Oblivion {@code [obl]}),
     * opening the optional {@link #CAPPADOCIAN_CRYPT_BLOOD} follow-up prompt.
     *
     * @param game    the current game instance
     * @param action  the resolved action view
     * @param outcome the action outcome
     */
    public static void applyPostActionCappadocianCrypt(Game game, ActionView action, ActionOutcome outcome) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (outcome != ActionOutcome.SUCCESSFUL) {
            return;
        }
        boolean requiresHecataOrObl = false;
        List<String> usedDiscs = action.effectDisciplines();
        if (!usedDiscs.isEmpty()) {
            requiresHecataOrObl = usedDiscs.stream()
                    .anyMatch(d -> "obl".equalsIgnoreCase(d) || Disciplines.OBLIVION.equalsIgnoreCase(d));
        }
        Card sourceCard = action.optionalCardId()
                .map(id -> game.cards().byId(id))
                .orElse(null);
        if (!requiresHecataOrObl && sourceCard != null) {
            String clan = sourceCard.get(Card.CLAN);
            if (clan != null && clan.toLowerCase(java.util.Locale.ROOT).contains("hecata")) {
                requiresHecataOrObl = true;
            }
            if (usedDiscs.isEmpty() && sourceCard.get(Disciplines.OBLIVION) != null) {
                requiresHecataOrObl = true;
            }
        }
        if (!requiresHecataOrObl) {
            String defId = action.definition().id();
            try {
                GameActionDefinition gaDef = game.gameActionDefinitions().byId(defId);
                if (gaDef.requiredDisciplines().stream()
                        .anyMatch(d -> "obl".equalsIgnoreCase(d) || Disciplines.OBLIVION.equalsIgnoreCase(d))) {
                    requiresHecataOrObl = true;
                }
            } catch (java.util.NoSuchElementException ignored) {
                // Non-matching action definition ID
            }
        }
        if (!requiresHecataOrObl) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102298".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .ifPresent(crypt -> {
                    UUID ctrlId = crypt.controllerId();
                    boolean hasHecata = game.views().anyMatch(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isAnyContested()
                            && isVampire().test(game, v)
                            && hasClan(Clan.HECATA).test(game, v)
                            && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game, v));
                    if (hasHecata) {
                        openFollowUpPrompt(game, CAPPADOCIAN_CRYPT_BLOOD, ctrlId, crypt.id(), action.id());
                    }
                });
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Cappadocian Crypt} ({@code 102298}) optionally locking the location to add
     * 1 blood to a controlled Hecata vampire.
     *
     * @return the {@code Cappadocian Crypt} post-action blood gain definition
     */
    public static GameActionDefinition cappadocianCryptBlood() {
        return GameActionDefinitionBuilder.create(CAPPADOCIAN_CRYPT_BLOOD)
                .name("Cappadocian Crypt: Lock to Add 1 Blood to a Hecata")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Hecata vampire you control to gain 1 blood (optional)")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> isVampire().test(av.game(), v))
                                    .filter(v -> hasClan(Clan.HECATA).test(av.game(), v))
                                    .filter(v -> CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(target -> av.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                && !target.isAnyContested()
                                && isVampire().test(game, target)
                                && hasClan(Clan.HECATA).test(game, target)
                                && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game, target))
                        .ifPresent(target -> av.subject().ifPresent(crypt -> {
                            if (crypt.isInPlay()
                                    && !crypt.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, crypt)
                                    && !crypt.optionalBoolean(Attributes.LOCKED, false)) {
                                crypt.set(Attributes.LOCKED, true);
                                gainBloodCapped(target, 1);
                                String name = target.optionalCard().map(Card::name).orElse("Hecata");
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        name + " gained 1 blood");
                            }
                        })))
                .build();
    }

    /**
     * Checks whether an unlocked in-play {@code Yawp Court} ({@code 102199}) can trigger
     * before a successful political action's referendum, opening {@link #YAWP_COURT_INTERCEPT}.
     *
     * @param game   the current game instance
     * @param action the successful political action view
     * @return {@code true} if a Yawp Court prompt was opened
     */
    public static boolean openYawpCourtIfApplicable(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actingMinion = action.actingMinion();
        if (!isVampire().test(game, actingMinion)) {
            return false;
        }
        UUID actingMinionId = action.actingMinionId();
        View yawp = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102199".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> {
                    UUID ctrlId = v.controllerId();
                    return game.views().anyMatch(m -> ctrlId.equals(m.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !m.id().equals(actingMinionId)
                            && isVampire().test(game, m)
                            && hasSect(Sect.SABBAT).test(game, m)
                            && isReadyAndUnlocked().test(game, m));
                })
                .findFirst()
                .orElse(null);
        if (yawp == null) {
            return false;
        }
        action.set(Attributes.YAWP_COURT_CHECKED, true);
        openFollowUpPrompt(game, YAWP_COURT_INTERCEPT, yawp.controllerId(), yawp.id(), action.id());
        return true;
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Yawp Court}
     * ({@code 102199}) optionally locking Yawp Court and a ready unlocked Sabbat vampire
     * to enter combat with a political action's acting vampire before the referendum.
     *
     * @return the {@code Yawp Court} pre-referendum combat prompt definition
     */
    public static GameActionDefinition yawpCourtIntercept() {
        return GameActionDefinitionBuilder.create(YAWP_COURT_INTERCEPT)
                .name("Yawp Court: Lock Sabbat Vampire to Enter Combat Before Referendum")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an unlocked Sabbat vampire you control to enter combat (optional)")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            UUID actingMinionId = av.optionalId(Attributes.ACTION)
                                    .filter(av.game()::hasView)
                                    .map(id -> av.game().getView(id, ActionView.class).actingMinionId())
                                    .orElse(null);
                            return av.game().views()
                                    .filter(m -> ctrlId.equals(m.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(m -> !m.id().equals(actingMinionId))
                                    .filter(m -> isVampire().test(av.game(), m))
                                    .filter(m -> hasSect(Sect.SABBAT).test(av.game(), m))
                                    .filter(m -> isReadyAndUnlocked().test(av.game(), m))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    ActionView action = av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .orElse(null);
                    if (action == null) {
                        return;
                    }
                    View sabbat = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    View yawp = av.subject().orElse(null);
                    if (sabbat != null && yawp != null
                            && yawp.isInPlay()
                            && !yawp.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, yawp)
                            && !yawp.optionalBoolean(Attributes.LOCKED, false)
                            && isVampire().test(game, sabbat)
                            && hasSect(Sect.SABBAT).test(game, sabbat)
                            && isReadyAndUnlocked().test(game, sabbat)) {
                        yawp.set(Attributes.LOCKED, true);
                        sabbat.set(Attributes.LOCKED, true);
                        action.set(Attributes.YAWP_COURT_IN_COMBAT, true);
                        CombatView combat = CombatView.createFromAction(game, action, sabbat.id(), false);
                        combat.set(Attributes.YAWP_COURT_DEFENDER, sabbat.id());
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "locked Yawp Court and " + sabbat.optionalCard().map(Card::name).orElse("Sabbat")
                                        + " to enter combat");
                    } else {
                        action.resumeAfterYawpCourt(true);
                    }
                })
                .build();
    }

    /**
     * Checks whether an unlocked in-play {@code Privileged Position} ({@code 102334})
     * controlled by {@code callingPlayerId} can trigger after a referendum called by a
     * vampire they control passes, opening {@link #PRIVILEGED_POSITION_BURN}.
     *
     * @param game            the current game instance
     * @param callingPlayerId the calling Methuselah UUID
     * @param callingMinionId the calling minion UUID, may be null
     */
    public static void openPrivilegedPositionIfApplicable(Game game, UUID callingPlayerId, UUID callingMinionId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(callingPlayerId, "callingPlayerId is null");
        if (callingMinionId == null) {
            return;
        }
        View caller = game.getView(callingMinionId);
        if (!isVampire().test(game, caller)
                || !callingPlayerId.equals(caller.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return;
        }
        PlayerView player = game.view().player(callingPlayerId);
        if (player.isOusted()) {
            return;
        }
        PlayerView prey = player.prey();
        if (prey == null || prey.isOusted()) {
            return;
        }
        View privPos = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102334".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && callingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .findFirst()
                .orElse(null);
        if (privPos != null) {
            openFollowUpPrompt(game, PRIVILEGED_POSITION_BURN, callingPlayerId, privPos.id(), null);
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Privileged Position}
     * ({@code 102334}) optionally locking after a passed referendum called by your vampire to
     * burn 1 pool from your prey.
     *
     * @return the {@code Privileged Position} post-referendum burn prompt definition
     */
    public static GameActionDefinition privilegedPositionBurn() {
        return GameActionDefinitionBuilder.create(PRIVILEGED_POSITION_BURN)
                .name("Privileged Position: Lock to Burn 1 Pool From Prey")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Privileged Position so your prey burns 1 pool")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BURN", "Lock Privileged Position (prey burns 1 pool)"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Do not lock")))
                        .build())
                .evaluate((game, av) -> {
                    if (!"BURN".equals(av.optionalString(Attributes.OPTION).orElse("PASS"))) {
                        return;
                    }
                    View privPos = av.subject().orElse(null);
                    PlayerView player = game.view().player(av.controllerId());
                    if (privPos != null && !player.isOusted()
                            && privPos.isInPlay() && !privPos.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, privPos)
                            && av.controllerId().equals(privPos.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !privPos.optionalBoolean(Attributes.LOCKED, false)) {
                        PlayerView prey = player.prey();
                        if (prey != null && !prey.isOusted()) {
                            privPos.set(Attributes.LOCKED, true);
                            payPool(game, prey, 1);
                            net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "locked Privileged Position; prey burned 1 pool");
                        }
                    }
                })
                .build();
    }

    /**
     * Resolves {@code Waters of Duat} ({@code 102159}), putting the card in play as a 1-capacity
     * non-unique Ministry vampire with 0 blood (must hunt this turn) and offering an optional
     * search of library (shuffled afterward), hand, and/or ash heap for a Discipline master card.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveWatersOfDuat(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View card = action.sourceCard().orElse(null);
        PlayerView player = action.actingPlayer();
        if (card == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, player.id());
        card.set(Attributes.BECAME_VAMPIRE, true);
        card.set(Attributes.NON_CONTESTING, true);
        card.set(Attributes.CAPACITY, 1);
        card.set(Attributes.BLOOD, 0);
        card.set(Attributes.LOCKED, false);
        card.set(Attributes.CLAN, "Ministry");
        card.set(Attributes.MANDATORY_HUNT_THIS_TURN, true);
        card.moveTo(Region.READY);
        card.syncProvidedGameActions();
        game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
        player.reconcile();
        game.reconcile();
        game.view().appendCurrentActionLogDetail("entered play as 1-cap Ministry vampire (must hunt this turn)");

        boolean hasDisciplineChoice = game.views().anyMatch(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                && isDisciplineCard(v));
        if (hasDisciplineChoice) {
            openFollowUpPrompt(game, WATERS_OF_DUAT_DISCIPLINE, player.id(), card.id(), action.id());
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Waters of Duat}
     * ({@code 102159}) optionally attaching a Discipline master card from library, hand, or ash heap.
     *
     * @return the {@code Waters of Duat} discipline search prompt definition
     */
    public static GameActionDefinition watersOfDuatDiscipline() {
        return GameActionDefinitionBuilder.create(WATERS_OF_DUAT_DISCIPLINE)
                .name("Waters of Duat: Attach Discipline Master Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Discipline master card from your library, hand, or ash heap (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> {
                                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                        return r == Region.LIBRARY || r == Region.HAND || r == Region.ASH_HEAP;
                                    })
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    View newVamp = av.subject().orElse(null);
                    PlayerView player = game.view().player(av.controllerId());
                    View discCard = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    boolean hadLibrary = player != null && !player.library().isEmpty();
                    boolean attachedFromLibrary = false;
                    if (newVamp != null && player != null && discCard != null
                            && newVamp.isInPlay() && !newVamp.isAnyContested()
                            && player.id().equals(discCard.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isDisciplineCard(discCard)) {
                        Region srcRegion = discCard.optionalEnum(Attributes.REGION, Region.class, null);
                        if (srcRegion == Region.LIBRARY || srcRegion == Region.HAND || srcRegion == Region.ASH_HEAP) {
                            attachedFromLibrary = srcRegion == Region.LIBRARY;
                            discCard.set(Attributes.CONTROLLER, player.id());
                            discCard.set(Attributes.LOCKED, false);
                            discCard.moveTo(Region.IN_PLAY);
                            newVamp.attachView(discCard);
                            discCard.syncProvidedGameActions();
                            game.checkContest(discCard);
                            game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, discCard.id()));
                            newVamp.reconcile();
                            player.reconcile();
                            game.view().appendCurrentActionLogDetail(
                                    "Attached " + discCard.optionalCard().map(Card::name).orElse("Discipline card")
                                            + " to Waters of Duat");
                        }
                    }
                    if (player != null && (attachedFromLibrary || (discCard == null && hadLibrary))) {
                        shuffleLibrary(player);
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Resolves {@code Cave of Apples} ({@code 100311}) directed corruption action, placing 1
     * corruption counter on the prey's targeted ally or younger vampire and offering an optional
     * steal prompt if the acting player's corruption counters equal or exceed capacity/cost.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveCaveOfApplesAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View target = action.targetMinion().orElse(null);
        PlayerView actingPlayer = action.actingPlayer();
        if (target == null || !target.isInPlay() || target.isAnyContested()) {
            return;
        }
        MinionActionResolvers.addCorruptionCounter(target, actingPlayer.id(), 1);
        int counters = corruptionCounters(target, actingPlayer.id());
        int threshold = isVampire().test(game, target)
                ? target.integerValue(Attributes.CAPACITY, 0).value()
                : allyPrintedCost(target);
        if (counters >= threshold) {
            openFollowUpPrompt(game, CAVE_OF_APPLES_STEAL, actingPlayer.id(), target.id(), action.id());
        }
    }

    private static int allyPrintedCost(View ally) {
        if (ally == null) {
            return 0;
        }
        return ally.optionalCard().map(c -> parseNonNegativeInt(c.get(Card.POOL_COST))
                + parseNonNegativeInt(c.get(Card.BLOOD_COST))
                + parseNonNegativeInt(c.get(Card.CONVICTION_COST))).orElse(0);
    }

    private static int parseNonNegativeInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Cave of Apples}
     * ({@code 100311}) optionally burning corruption counters to steal a minion.
     *
     * @return the {@code Cave of Apples} steal prompt definition
     */
    public static GameActionDefinition caveOfApplesSteal() {
        return GameActionDefinitionBuilder.create(CAVE_OF_APPLES_STEAL)
                .name("Cave of Apples: Burn Corruption Counters to Steal Minion")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn corruption counters to steal this minion")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and steal minion"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Keep corruption counters")))
                        .build())
                .evaluate((game, av) -> {
                    if ("STEAL".equals(av.optionalString(Attributes.OPTION).orElse("PASS"))) {
                        View target = av.subject().orElse(null);
                        PlayerView player = game.view().player(av.controllerId());
                        if (target != null && target.isInPlay() && !player.isOusted()) {
                            int count = corruptionCounters(target, player.id());
                            int threshold = isVampire().test(game, target)
                                    ? target.integerValue(Attributes.CAPACITY, 0).value()
                                    : allyPrintedCost(target);
                            if (count >= threshold && burnCorruptionCounters(target, player.id(), count)) {
                                if (isMinion().test(game, target)) {
                                    net.vekn.vtes.cards.crypt.CryptCardHelpers.transferMinionControl(game, target, player);
                                } else {
                                    transferPermanentControl(game, target, player);
                                }
                            }
                        }
                    }
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(act -> {
                                act.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().push(Events.resolveAction(act.id()));
                            });
                })
                .build();
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing {@code expectedTotal} pool burn
     * points across at least {@code minTargets} non-ousted Methuselahs other than the calling
     * Methuselah (e.g., {@code Reckless Agitation}).
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct other Methuselahs required
     * @param expectedTotal exact total points to allocate
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument otherPlayersPoolAllocationArgument(
            String argumentName, int minTargets, int expectedTotal) {
        return AllocationArgument.builder(argumentName)
                .description("Allocate pool among other Methuselahs")
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> actionView.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !actionView.controllerId().equals(p.id()))
                        .map(PlayerView::id)
                        .toList())
                .exactTotal(actionView -> expectedTotal)
                .minTargets(minTargets)
                .minPerTarget(1)
                .unit("pool")
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Gifts From Hereafter} allowing the playing vampire to burn 1 blood to
     * unlock the acting wraith or zombie ally after action resolution.
     *
     * @return the {@code Gifts From Hereafter} optional unlock definition
     */
    public static GameActionDefinition giftsFromHereafterUnlock() {
        return GameActionDefinitionBuilder.create(GIFTS_FROM_HEREAFTER_UNLOCK)
                .name("Gifts From Hereafter: Burn 1 Blood to Unlock Acting Ally")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood to unlock the acting ally")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("UNLOCK", "Burn 1 blood to unlock acting ally"),
                                new ArgumentPromptSpec.OptionItem("KEEP_LOCKED", "Keep acting ally locked")))
                        .build())
                .evaluate((game, av) -> {
                    if ("UNLOCK".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        View vamp = av.subject().orElse(null);
                        View ally = av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .orElse(null);
                        if (vamp != null && ally != null
                                && vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !vamp.isContested()
                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !ally.isContested()
                                && ally.optionalBoolean(Attributes.LOCKED, false)) {
                            payBlood(vamp, 1);
                            ally.set(Attributes.LOCKED, false);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 1 blood to unlock acting ally");
                        }
                    }
                })
                .build();
    }

    private static int requiredAimCancelDiscards(GameActionView targetGa) {
        if (targetGa == null) {
            return 0;
        }
        String cid = targetGa.definition().cardId().orElse(null);
        if ("101939".equals(cid)) {
            return 1;
        }
        if ("101938".equals(cid) || "101940".equals(cid) || "101941".equals(cid) || "101942".equals(cid)) {
            return 2;
        }
        return 0;
    }

    /**
     * Creates the cancel-window {@link GameActionDefinition} allowing the opposing
     * Methuselah to discard combat card(s) from hand to cancel Aim cards
     * ({@code Target Head} {@code 101939}: 1 combat card; {@code Target Hand} {@code 101938},
     * {@code Target Leg} {@code 101940}, {@code Target Retainer} {@code 101941}, and
     * {@code Target Vitals} {@code 101942}: 2 combat cards) as they are played.
     *
     * @return the unified Aim discard-to-cancel definition
     */
    public static GameActionDefinition targetVitalsCancel() {
        return GameActionDefinitionBuilder.create(TARGET_VITALS_CANCEL)
                .name("Cancel Aim (Discard Combat Card(s))")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            GameActionView currentGa = game.view().currentGameAction().orElse(null);
                            int required = requiredAimCancelDiscards(currentGa);
                            if (required <= 0) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null) {
                                return false;
                            }
                            UUID oppMinionId = currentGa.subjectId().orElse(null);
                            if (oppMinionId == null || !combat.isCombatant(oppMinionId)) {
                                return false;
                            }
                            UUID myMinionId = combat.opposingMinionId(oppMinionId);
                            if (!game.hasView(myMinionId)
                                    || !player.id().equals(game.getView(myMinionId).controllerId())) {
                                return false;
                            }
                            long combatCards = player.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> card.get(Card.TYPE) != null
                                                    && card.get(Card.TYPE).contains("Combat"))
                                            .orElse(false))
                                    .count();
                            return combatCards >= required;
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose combat card(s) from your hand to discard to cancel the Aim")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .minSelections(av -> {
                            int req = requiredAimCancelDiscards(av.parent());
                            return req > 0 ? req : 2;
                        })
                        .maxSelections(av -> {
                            int req = requiredAimCancelDiscards(av.parent());
                            return req > 0 ? req : 2;
                        })
                        .candidates(av -> av.controller() instanceof PlayerView player
                                ? player.hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Combat"))
                                        .orElse(false))
                                .map(View::id)
                                .toList()
                                : List.of())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = av.controller().as(PlayerView.class);
                    String raw = av.mandatoryString(Attributes.TARGET_CARD);
                    for (String token : raw.split(",")) {
                        String trimmed = token.trim();
                        if (!trimmed.isEmpty()) {
                            UUID id = UUID.fromString(trimmed);
                            if (game.hasView(id)) {
                                game.getView(id).moveTo(Region.ASH_HEAP);
                            }
                        }
                    }
                    player.reconcile();
                    // [PIB 20121031]: Any blood cost surcharge (e.g. Terror Frenzy [ANI]) on a
                    // canceled Aim card is still paid through CardCostCalculator.
                    if (av.parent() != null) {
                        av.parent().set(Attributes.COST_STILL_PAID, true);
                    }
                    av.cancelParent();
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Graverobbing [DOM]} optionally burning 2 blood (unreduced by card cost
     * reducers) to move the stolen vampire from torpor to controller's ready region.
     *
     * @return the {@code Graverobbing [DOM]} move-to-ready follow-up definition
     */
    public static GameActionDefinition graverobbingReady() {
        return GameActionDefinitionBuilder.create(GRAVEROBBING_READY)
                .name("Graverobbing: Burn 2 Blood to Move Stolen Vampire to Ready")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 2 blood to move the stolen vampire to ready")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("MOVE_TO_READY", "Burn 2 blood to move to ready"),
                                new ArgumentPromptSpec.OptionItem("KEEP_IN_TORPOR", "Keep in torpor")))
                        .build())
                .evaluate((game, av) -> {
                    if ("MOVE_TO_READY".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        View actor = av.subject().orElse(null);
                        View target = av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .orElse(null);
                        if (actor != null
                                && target != null
                                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                            payBlood(actor, 2);
                            target.moveTo(Region.READY);
                            game.reconcile();
                            String name = target.optionalCard().map(Card::name).orElse("vampire");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 2 blood to move " + name + " to ready");
                        }
                    }
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Internal game action prompting the acting Methuselah to optionally search
     * their
     * library for a Master: Discipline card to put on the diablerist when the
     * victim's
     * capacity is greater than the diablerist's capacity.
     *
     * @return the {@link GameActionDefinition} for diablerie discipline library
     * search
     */
    public static GameActionDefinition diablerieSearchDiscipline() {
        return GameActionDefinitionBuilder.create(DIABLERIE_SEARCH_DISCIPLINE)
                .name("Diablerie: Search Discipline Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Discipline master card from your library (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            View controller = actionView.controller();
                            if (!(controller instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.library().stream()
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, promptView) -> {
                    View actor = game.getView(promptView.mandatoryId(Attributes.ACTING_MINION));
                    promptView.optionalId(Attributes.TARGET_CARD)
                            .map(game::getView)
                            .filter(StandardGameActions::isDisciplineCard)
                            .filter(card -> card.optionalEnum(Attributes.REGION, Region.class,
                                    null) == Region.LIBRARY)
                            .ifPresent(card -> {
                                card.moveTo(Region.IN_PLAY);
                                actor.attachView(card);
                                game.checkContest(card);
                            });
                    shuffleLibrary(promptView.controller().as(PlayerView.class));
                    Optional<UUID> combatIdOpt = promptView.optionalId(Attributes.CURRENT_COMBAT);
                    if (combatIdOpt.isPresent()) {
                        CombatView combat = game.getView(combatIdOpt.get(), CombatView.class);
                        View target = game.getView(promptView.mandatoryId(Attributes.TARGET_MINION));
                        combat.set(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, true);
                        StandardMinionLifecycleActions.completeCombatDiablerie(game, combat, actor, target);
                        return;
                    }
                    ActionView action = game.getView(promptView.mandatoryId(Attributes.ACTION), ActionView.class);
                    action.set(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, true);
                    game.queue().pushFirst(Events.resolveAction(action.id()));
                })
                .build();
    }


    /**
     * Moves the played library card backing a non-permanent Master
     * {@link GameActionView} from
     * {@link Region#AS_IS_PLAYED} to the owner's {@link Region#ASH_HEAP} and
     * reconciles owner/controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, must not be {@code null}
     */
    public static void discardPlayedMasterCard(Game game, GameActionView actionView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        resolvePlayedCard(actionView).ifPresent(card -> {
            UUID ownerId = card.ownerId();
            UUID controllerId = card.controllerId();
            PlayerView ownerPlayer = game.view().player(ownerId);
            PlayerView controllerPlayer = game.view().player(controllerId);
            card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
            card.moveTo(Region.ASH_HEAP);
            if (ownerPlayer != null) {
                ownerPlayer.reconcile();
            }
            if (controllerPlayer != null && !controllerPlayer.id().equals(ownerId)) {
                controllerPlayer.reconcile();
            }
        });
    }

    /**
     * Moves the played library card backing a permanent Master
     * {@link GameActionView} into
     * {@link Region#IN_PLAY}, attaches it to {@code host}, checks unique card
     * contest status, and
     * reconciles the controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     * @param host       the host minion or player view receiving this permanent,
     *                   may be {@code null}
     */
    public static void putPlayedMasterInPlay(Game game, GameActionView actionView, View host) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        if (host == null) {
            return;
        }
        resolvePlayedCard(actionView).ifPresent(card -> {
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            game.checkContest(card);
            game.view().player(card.controllerId()).reconcile();
        });
    }

    /**
     * Resolves a successful Equip Equipment or Employ Retainer minion action by
     * deducting the
     * blood/pool cost on success, setting optional {@code effectLevel} and
     * {@link Attributes#LIFE},
     * moving the card to {@link Region#IN_PLAY}, attaching it to the acting minion,
     * checking
     * unique card contest status, and reconciling affected players.
     *
     * @param game        the game instance, may be {@code null}
     * @param action      the ongoing minion action view, may be {@code null}
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param life        retainer starting life counters ({@code 0} if
     *                    none/equipment)
     * @param effectLevel play-mode effect level marker to persist on the card, or
     *                    {@code null}
     */
    public static void resolveEquipOrEmployAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actingMinion = action.actingMinion();
        boolean isLocationEquip = card.optionalCard().map(Card::isLocation).orElse(false);
        boolean isEquipmentCard = card.optionalCard()
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        boolean isVehicleCard = card.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                .orElse(false);
        boolean alreadyHasVehicle = isVehicleCard && actingMinion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !att.id().equals(card.id())
                        && att.optionalCard().map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE))).orElse(false));
        boolean forbiddenByAnachronism = isEquipmentCard
                && actingMinion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                && card.optionalCard().map(StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow).orElse(false);
        if (!net.vekn.vtes.cards.library.LibraryCardSupport.canReceiveEquipmentOrRetainer(
                game, card, actingMinion)
                || alreadyHasVehicle
                || forbiddenByAnachronism
                || (isEquipmentCard && !isLocationEquip
                && (actingMinion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || "102326".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))))) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
            return;
        }
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        boolean isRetainer = card.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        int effectiveLife = life;
        if (isRetainer && effectiveLife > 0) {
            effectiveLife += ashurUballitZombieStartingLifeBonus(
                    game, action.actingPlayerId(), card.optionalCard().orElse(null));
            effectiveLife += carmineGiovanniWraithStartingLifeBonus(game, card.optionalCard().orElse(null));
        }
        if (effectiveLife > 0) {
            card.set(Attributes.LIFE, effectiveLife);
            card.set(Attributes.STARTING_LIFE, effectiveLife);
        }
        card.moveTo(Region.IN_PLAY);
        actingMinion.attachView(card);
        applyPreContestEquipEffects(game, action.actingPlayer(), card);
        game.checkContest(card);
        String actorName = actingMinion.optionalCard().map(Card::name).orElse("Minion");
        String cardName = card.optionalCard().map(Card::name).orElse("card");
        String verb = isRetainer ? "employed " : "equipped ";
        String lifeSuffix = effectiveLife > 0 ? " (" + effectiveLife + " life)" : "";
        game.view().appendCurrentActionLogDetail(actorName + " " + verb + cardName + lifeSuffix);
        action.actingPlayer().reconcile();
        UUID cardCtrlId = card.controllerId();
        if (!action.actingPlayerId().equals(cardCtrlId)) {
            game.view().player(cardCtrlId).reconcile();
        }
        net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                game, net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
    }

    /**
     * Applies equipment on-equip side effects that must occur before {@link Game#checkContest(View)}
     * runs (for example {@code Shilmulo Tarot} {@code 101767} moving the top 2 library cards onto
     * itself face down and out of play per {@code [ANK 20221028]} / {@code [LSJ 20090506]}).
     *
     * @param game            the active game
     * @param equippingPlayer the Methuselah equipping the card
     * @param equippedCard    the equipment view just placed in play and attached
     */
    public static void applyPreContestEquipEffects(Game game, PlayerView equippingPlayer, View equippedCard) {
        if (game == null || equippingPlayer == null || equippedCard == null) {
            return;
        }
        if ("101767".equals(equippedCard.optionalString(Attributes.CARD_ID).orElse(null))) {
            equippingPlayer.reconcile();
            for (int i = 0; i < 2; i++) {
                List<CardView> lib = equippingPlayer.library();
                if (lib.isEmpty()) {
                    break;
                }
                CardView top = lib.get(0);
                top.moveTo(Region.REMOVED);
                equippedCard.attachView(top);
                equippingPlayer.reconcile();
            }
        }
    }

    /**
     * Returns {@code true} if {@code card} is an Equipment weapon that is a ranged weapon or
     * provides a ranged (long-range) strike (including hybrid weapons such as {@code Kerrie}
     * {@code 101039} per {@code [LSJ 20060825]}), excluding {@code Ivory Bow} ({@code 101014}).
     *
     * @param card candidate card definition, may be null
     * @return {@code true} if forbidden by {@code Anachronism} ({@code 100050})
     */
    public static boolean isRangedWeaponOtherThanIvoryBow(Card card) {
        if (card == null || !"Equipment".equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        if ("101014".equals(card.id())) {
            return false;
        }
        if ("101039".equals(card.id())) {
            // [LSJ 20060825]: Hybrid melee/ranged weapon (Kerrie) counts as a ranged weapon.
            return true;
        }
        return card.weaponDefinition()
                .map(wd -> wd.weaponType() == net.vekn.vtes.effects.combat.WeaponDefinition.WeaponType.RANGED
                        || wd.strike().allowedRanges().contains(net.vekn.vtes.enums.CombatRange.LONG))
                .orElse(false);
    }

    /**
     * Returns a provider usability predicate restricting an in-hand card's action
     * to the
     * {@link Region#HAND} region so recruitment or play-from-hand actions never
     * appear on
     * copies already in play or uncontrolled.
     *
     * @return hand-region provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate handProviderUsable() {
        return (game, provider, subject) -> {
            if (provider == null) {
                return false;
            }
            if (subject != null) {
                String cardType = provider.optionalCard().map(c -> c.get(Card.TYPE)).orElse(null);
                if (subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                        && ("Equipment".equals(cardType) || "Retainer".equals(cardType))) {
                    return false;
                }
                if (subject.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                        && provider.optionalCard()
                        .map(StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                        .orElse(false)) {
                    return false;
                }
                if (subject.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                        && "Equipment".equals(cardType)
                        && !provider.optionalCard().map(Card::isLocation).orElse(false)) {
                    return false;
                }
                if ("Equipment".equals(cardType)
                        && "102326".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return false;
                }
                boolean isAllyOrRetainerCard = cardType != null
                        && (cardType.contains("Ally") || cardType.contains("Retainer"));
                boolean isRecruitOrEmployAction = provider.optionalCard()
                        .map(c -> c.definedGameActions().stream()
                                .anyMatch(ga -> game.actionDefinitions().findById(ga.id())
                                        .map(ad -> ad.actionKind() == ActionKind.RECRUIT
                                                || ad.actionKind() == ActionKind.EMPLOY)
                                        .orElse(false)))
                        .orElse(false);
                if ((isAllyOrRetainerCard || isRecruitOrEmployAction)
                        && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100526".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
                    return false;
                }
            }
            Region region = provider.optionalEnum(Attributes.REGION, Region.class, null);
            if (region == Region.HAND) {
                return true;
            }
            if (provider.optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)
                    && subject != null
                    && provider.attachedToId().map(subject.id()::equals).orElse(false)
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isContested()
                    && "200612".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
                return true;
            }
            if (provider.optionalBoolean(Attributes.ECHO_OF_HARMONIES_HELD, false)
                    && subject != null
                    && provider.attachedToId().map(subject.id()::equals).orElse(false)
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isContested()) {
                return true;
            }
            // Gift of Proteus (100827) [PIB 20150428]: stored [pro] cards in REMOVED can be played
            // as if from hand by the attached ready Gangrel while Gift of Proteus is active.
            if (region == Region.REMOVED
                    && provider.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                    && subject != null
                    && game != null
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isAnyContested()
                    && hasClan(Clan.GANGREL).test(game, subject)
                    && provider.attachedTo()
                    .filter(gift -> gift.isInPlay()
                            && !gift.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, gift)
                            && "100827".equals(gift.optionalString(Attributes.CARD_ID).orElse(null))
                            && gift.attachedToId().map(subject.id()::equals).orElse(false))
                    .isPresent()) {
                return true;
            }
            // Persistent Echo (101392): stored [mel] card in REMOVED can be played as if from hand
            // while Persistent Echo's play-stored ability is evaluating/invoking for a controller vampire.
            if (region == Region.REMOVED
                    && provider.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                    && subject != null
                    && game != null
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isAnyContested()
                    && subject.optionalString(Attributes.PERSISTENT_ECHO_PLAY_LEVEL).isPresent()
                    && provider.attachedTo()
                    .filter(echo -> echo.isInPlay()
                            && !echo.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, echo)
                            && "101392".equals(echo.optionalString(Attributes.CARD_ID).orElse(null))
                            && Objects.equals(echo.controllerId(), subject.controllerId()))
                    .isPresent()) {
                return true;
            }
            // Hay Ride (100899): chosen Blood Brother may play the stored action card from ash heap as next action.
            if (region == Region.ASH_HEAP
                    && subject != null
                    && game != null
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isContested()) {
                PlayerView ctrl = subject.optionalId(Attributes.CONTROLLER)
                        .map(game.view()::player)
                        .orElse(null);
                if (ctrl != null
                        && Optional.of(subject.id()).equals(ctrl.optionalId(Attributes.HAY_RIDE_CHOSEN_BB))
                        && Optional.of(provider.id()).equals(ctrl.optionalId(Attributes.HAY_RIDE_ACTION_CARD))) {
                    return true;
                }
            }
            // Massassi's Honor (101186): chosen Osebo may play stowed cards on Massassi's Honor as if from hand.
            if (provider.optionalBoolean(Attributes.MASSASSI_STOWED_CARD, false)
                    && subject != null
                    && game != null
                    && Optional.of(subject.id()).equals(game.view().optionalId(Attributes.MASSASSI_HONOR_ACTOR))
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isContested()) {
                return true;
            }
            if (net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                    .isPlayableFromLightIntensifyingGoggles(game, provider, subject)
                    || net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                    .isPlayableFromMokoleBlood(game, provider, subject)
                    || net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB
                    .isPlayableFromBlessingOfTheBeast(game, provider, subject)) {
                return true;
            }
            // Aaron Fletcher, Silent Investor (102367): minions you control can equip with face-down
            // equipment cards stored on Aaron as a +1 stealth equip action.
            if (provider.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)
                    && subject != null
                    && game != null
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isAnyContested()
                    && provider.attachedToId().filter(game::hasView).map(game::getView)
                    .filter(aaron -> aaron.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !aaron.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, aaron)
                            && "102367".equals(aaron.optionalString(Attributes.CARD_ID).orElse(null))
                            && subject.controllerId().equals(aaron.controllerId()))
                    .isPresent()) {
                return true;
            }
            // Shadow Court Satyr (101737): once each combat, Satyr can play a combat card stored on
            // itself as if from hand while Satyr is in combat.
            if (provider.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false)
                    && subject != null
                    && game != null
                    && "101737".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !subject.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject)
                    && !subject.isUsedInCombat("101737:use_card")
                    && provider.attachedToId().map(subject.id()::equals).orElse(false)
                    && game.view().currentCombat().map(c -> c.isCombatant(subject.id())).orElse(false)) {
                return true;
            }
            // The Erciyes Fragments (100656): controller may play the face-down library card as if from hand.
            if (provider.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                    && subject != null
                    && game != null) {
                UUID subjectPlayerId = subject instanceof PlayerView
                        ? subject.id()
                        : subject.optionalId(Attributes.CONTROLLER).orElse(null);
                if (subjectPlayerId != null && provider.attachedToId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(frag -> frag.isInPlay()
                                && !frag.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, frag)
                                && "100656".equals(frag.optionalString(Attributes.CARD_ID).orElse(null))
                                && subjectPlayerId.equals(frag.controllerId()))
                        .isPresent()) {
                    return true;
                }
            }
            if (region != Region.REMOVED || subject == null || game == null
                    || !isVampire().test(game, subject)
                    || !hasClan(Clan.TZIMISCE).test(game, subject)) {
                return false;
            }
            return provider.attachedToId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(chamber -> chamber.isInPlay()
                            && !chamber.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, chamber)
                            && CARD_FLESHFORGE_CHAMBER.equals(chamber.optionalString(Attributes.CARD_ID).orElse(null))
                            && chamber.controllerId().equals(subject.controllerId()))
                    .isPresent();
        };
    }

    /**
     * Returns a provider usability predicate restricting an in-play permanent's own
     * ability
     * strictly to that uncontested in-play entity acting for itself.
     *
     * @return uncontested in-play self provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate inPlaySelfProviderUsable() {
        return (game, provider, subject) -> provider != null
                && subject != null
                && provider.id().equals(subject.id())
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider);
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code min..actingMinion.blood}
     * for variable-X blood-cost recruit actions such as {@code Reanimated Corpse}.
     *
     * @param argumentName target attribute name, must not be null
     * @param min          minimum allowed blood expenditure (inclusive)
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument variableBloodCostArgument(String argumentName, int min) {
        return NumberRangeArgument.builder(argumentName)
                .description("Choose amount of blood to spend")
                .min(min)
                .max(actionView -> {
                    Game game = actionView.game();
                    return actionView.optionalId(Attributes.ACTING_MINION)
                            .map(game::getView)
                            .or(actionView::subject)
                            .map(actor -> actor.optionalInteger(Attributes.BLOOD, 0))
                            .orElse(-1);
                })
                .unit("blood")
                .build();
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success.
     *
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param entersReady {@code true} if the ally enters {@link Region#READY}
     *                    immediately,
     *                    {@code false} for the normal {@link Region#UNCONTROLLED}
     *                    region
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady) {
        return recruitAllyActionDefinition(bloodCost, poolCost, entersReady, null, null, null, null);
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success and
     * optionally overriding
     * base life/strength/bleed (for superior discipline play modes).
     *
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} if the ally enters {@link Region#READY}
     *                         immediately,
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional override for starting life, or {@code null}
     *                         to use card life
     * @param strengthOverride optional override for base strength, or {@code null}
     *                         to use card strength
     * @param bleedOverride    optional override for base bleed, or {@code null} to
     *                         use card bleed
     * @param effectLevel      optional play-mode effect level marker to persist, or
     *                         {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        return ActionDefinition.builder()
                .actionKind(ActionKind.RECRUIT)
                .baseStealth(1)
                .directed(false)
                .resolveAction((game, action) -> resolveRecruitAllyAction(
                        game, action, bloodCost, poolCost, entersReady,
                        lifeOverride, strengthOverride, bleedOverride, effectLevel));
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting a variable-{@code X} blood
     * cost Ally card
     * from hand (undirected, {@code +1} stealth).
     *
     * @param entersReady {@code true} if the ally can act on the turn it is recruited
     * @param effectLevel optional play-mode effect level marker to persist, or
     *                    {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitVariableBloodAllyActionDefinition(
            boolean entersReady,
            String effectLevel) {
        return ActionDefinition.builder()
                .actionKind(ActionKind.RECRUIT)
                .baseStealth(1)
                .directed(false)
                .variableBloodCost((game, action) -> Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)))
                .resolveAction((game, action) -> {
                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                    resolveRecruitAllyAction(game, action, x, 0, entersReady, null, null, null, effectLevel);
                });
    }

    /**
     * Resolves a successful Recruit Ally minion action by deducting costs,
     * initializing basic ally
     * attributes ({@link Attributes#LIFE}, {@link Attributes#STRENGTH},
     * {@link Attributes#BLEED_AMOUNT},
     * plus optional passive {@link Attributes#STEALTH}/{@link Attributes#INTERCEPT}
     * and
     * {@code effectLevel}), moving the card to {@link Region#READY} or
     * {@link Region#UNCONTROLLED},
     * checking uniqueness contesting, and reconciling affected players.
     *
     * @param game             the game instance, may be {@code null}
     * @param action           the ongoing minion action view, may be {@code null}
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} to enter {@link Region#READY},
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional starting life override, or {@code null}
     * @param strengthOverride optional base strength override, or {@code null}
     * @param bleedOverride    optional base bleed override, or {@code null}
     * @param effectLevel      optional play-mode effect level marker, or
     *                         {@code null}
     */
    public static void resolveRecruitAllyAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        Card staticCard = card.optionalCard().orElse(null);
        int life = lifeOverride != null ? lifeOverride : parseCardStat(staticCard, Card.LIFE, 1);
        life += ashurUballitZombieStartingLifeBonus(game, action.actingPlayerId(), staticCard);
        life += carmineGiovanniWraithStartingLifeBonus(game, staticCard);
        int strength = strengthOverride != null ? strengthOverride : parseCardStat(staticCard, Card.STRENGTH, 0);
        int bleed = bleedOverride != null ? bleedOverride : parseCardStat(staticCard, Card.BLEED, 0);
        int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
        int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);

        card.set(Attributes.LIFE, life);
        card.set(Attributes.STARTING_LIFE, life);
        card.set(Attributes.STRENGTH, strength);
        card.set(Attributes.BLEED_AMOUNT, bleed);
        card.set(Attributes.RECRUITED_BY_MINION, action.actingMinionId());
        if (Attributes.EFFECT_LEVEL_SUPERIOR.equals(effectLevel)) {
            card.set(Attributes.RECRUITED_WITH_SUPERIOR, true);
        }
        if (poolCost > 0) {
            card.set(Attributes.RECRUITED_POOL_COST, poolCost);
        }
        if (bloodCost > 0) {
            card.set(Attributes.RECRUITED_BLOOD_COST, bloodCost);
        }
        if (stealth != 0) {
            card.set(Attributes.STEALTH, stealth);
        }
        if (intercept != 0) {
            card.set(Attributes.INTERCEPT, intercept);
        }

        // Per VTES 5E rules (RTR 03/03/2018 / [ANK 20180517]): recruited allies enter the READY
        // region immediately so non-action abilities, enter-play triggers, and burn triggers work
        // on the turn recruited; allies without entersReady simply cannot act on that turn.
        card.moveTo(Region.READY);
        if (!entersReady) {
            card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
        }
        // Nocturn (101293): if this is the first ally the acting vampire recruits this turn, unlock it.
        View recruiter = action.actingMinion();
        if (staticCard != null
                && "101293".equals(staticCard.id())
                && recruiter != null
                && recruiter.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !recruiter.isUsedThisTurn("recruit_ally")) {
            recruiter.set(Attributes.LOCKED, false);
        }
        if (recruiter != null) {
            recruiter.markUsedThisTurn("recruit_ally");
        }
        game.checkContest(card);
        String allyName = card.optionalCard().map(Card::name).orElse("Ally");
        game.view().appendCurrentActionLogDetail("recruited " + allyName + " (" + life + " life)");
        action.actingPlayer().reconcile();
        UUID cardCtrlId = card.controllerId();
        if (!action.actingPlayerId().equals(cardCtrlId)) {
            game.view().player(cardCtrlId).reconcile();
        }
        net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                game, net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
    }

    /**
     * Returns the effective starting life of {@code ally}, preferring {@link Attributes#STARTING_LIFE}
     * and falling back to printed {@link Card#LIFE}.
     *
     * @param ally the ally view, may be {@code null}
     * @return starting life (at least 0)
     */
    public static int startingLife(View ally) {
        if (ally == null) {
            return 0;
        }
        int printed = parseCardStat(ally.optionalCard().orElse(null), Card.LIFE, 0);
        return Math.max(0, ally.optionalInteger(Attributes.STARTING_LIFE, printed));
    }

    /**
     * Builds a mandatory unlock-phase {@link GameActionDefinitionBuilder} that heals an ally by
     * {@code healAmount} life during its controller's unlock phase when its current life is
     * at most {@code maxLifeInclusive} (per VTES Rulebook §6.1, active player orders unlock actions).
     *
     * @param cardId           card ID
     * @param cardName         display card name
     * @param maxLifeInclusive maximum current life threshold for healing
     * @param healAmount       life gained
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder allyUnlockPhaseHealAction(
            String cardId, String cardName, int maxLifeInclusive, int healAmount) {
        String actionId = cardId + ":unlock_heal";
        return GameActionDefinitionBuilder.create(actionId)
                .name(cardName + ": Gain " + healAmount + " Life During Unlock Phase")
                .use()
                .mandatory((game, subject) -> true)
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        noActiveGameAction()))
                .usable((game, provider, subject) -> provider != null
                        && subject instanceof PlayerView player
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && player.id().equals(provider.controllerId())
                        && provider.optionalInteger(Attributes.LIFE, 0) <= maxLifeInclusive)
                .evaluate((game, av) -> av.provider().ifPresent(ally -> {
                    if (ally.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || ally.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, ally)
                            || ally.isUsedThisTurn(actionId)) {
                        return;
                    }
                    int cur = ally.optionalInteger(Attributes.LIFE, 0);
                    if (cur <= maxLifeInclusive) {
                        ally.markUsedThisTurn(actionId);
                        ally.set(Attributes.LIFE, cur + healAmount);
                    }
                }));
    }

    /**
     * Computes starting-life bonus for Zombie allies and retainers recruited or employed while
     * {@code Ashur-uballit, Son of the Abyss} ({@code 201741}) is ready and uncontested.
     *
     * @param game         current game instance
     * @param controllerId recruiting/employing Methuselah UUID
     * @param card         card being recruited or employed, may be null
     * @return starting life bonus (1 when Ashur-uballit is ready for a Zombie, otherwise 0)
     */
    public static int ashurUballitZombieStartingLifeBonus(Game game, UUID controllerId, Card card) {
        if (game == null || controllerId == null || card == null || !card.hasSubtype("Zombie")) {
            return 0;
        }
        boolean ashurReady = game.views().anyMatch(v ->
                "201741".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        return ashurReady ? 1 : 0;
    }

    /**
     * Computes starting-life bonus for Wraith allies and retainers entering play while
     * {@code Carmine Giovanni} ({@code 200247}) is in play (including torpor per {@code [LSJ 20011022]})
     * and uncontested.
     *
     * @param game current game instance
     * @param card card entering play, may be null
     * @return starting life bonus (1 when Carmine Giovanni is in play for a Wraith, otherwise 0)
     */
    public static int carmineGiovanniWraithStartingLifeBonus(Game game, Card card) {
        if (game == null || card == null || !card.hasSubtype("Wraith")) {
            return 0;
        }
        boolean carmineInPlay = game.views().anyMatch(v ->
                "200247".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v));
        return carmineInPlay ? 1 : 0;
    }

    static int parseCardStat(Card card, String attr, int fallback) {
        if (card == null) {
            return fallback;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return Integer.parseInt(raw.trim());
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's
     * enter-combat
     * {@code Ⓓ} action, strictly usable only by that uncontested ready Ally in
     * play.
     *
     * @param vampiresOnly      {@code true} if the ally can only enter combat with
     *                          a ready vampire
     * @param extraTargetFilter optional extra requirement on the target minion, or
     *                          {@code null}
     * @param lifeCost          optional life burned by the acting ally when the
     *                          action succeeds
     * @param baseStealth       innate stealth bonus on this enter-combat action
     * @return configured enter-combat game action builder
     */
    public static GameActionDefinitionBuilder allyEnterCombatAction(
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter,
            int lifeCost,
            int baseStealth) {
        return allyEnterCombatAction(vampiresOnly, extraTargetFilter, lifeCost, baseStealth, false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's enter-combat
     * {@code Ⓓ} action, optionally allowing self-controlled minions as targets.
     *
     * @param vampiresOnly      {@code true} if the ally can only enter combat with a ready vampire
     * @param extraTargetFilter optional extra requirement on the target minion, or {@code null}
     * @param lifeCost          optional life burned by the acting ally when the action succeeds
     * @param baseStealth       innate stealth bonus on this enter-combat action
     * @param allowOwnMinions   {@code true} when card text allows targeting any minion/vampire
     *                          (not restricted to "controlled by another Methuselah")
     * @return configured enter-combat game action builder
     */
    public static GameActionDefinitionBuilder allyEnterCombatAction(
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter,
            int lifeCost,
            int baseStealth,
            boolean allowOwnMinions) {
        BiPredicate<Game, View> usability = allOf(
                inPhase(Phase.MINION),
                isActivePlayer(),
                isReadyAndUnlocked(),
                (game, subject) -> subject != null
                        && (lifeCost <= 0 || subject.optionalInteger(Attributes.LIFE, 0) >= lifeCost)
                        && !eligibleAllyCombatTargets(game, subject, vampiresOnly, extraTargetFilter, allowOwnMinions)
                        .isEmpty());
        return GameActionDefinitionBuilder.create()
                .name("Enter Combat")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(baseStealth)
                        .enterCombat()
                        .resolveAction((game, action) -> resolveAllyEnterCombatAction(
                                game, action, lifeCost, allowOwnMinions)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description(vampiresOnly
                                ? (allowOwnMinions
                                ? "Choose a ready vampire to enter combat with"
                                : "Choose a ready vampire controlled by another Methuselah to enter combat with")
                                : (allowOwnMinions
                                ? "Choose a ready minion to enter combat with"
                                : "Choose a ready minion controlled by another Methuselah to enter combat with"))
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> actionView.subject()
                                .map(subj -> eligibleAllyCombatTargets(
                                        actionView.game(), subj, vampiresOnly, extraTargetFilter, allowOwnMinions))
                                .orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(usability)
                .usable(inPlaySelfProviderUsable());
    }

    private static List<UUID> eligibleAllyCombatTargets(
            Game game,
            View actingAlly,
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter,
            boolean allowOwnMinions) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actingAlly, "actingAlly is null");
        UUID controllerId = actingAlly.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(actingAlly.id()))
                .filter(v -> isMinion().test(game, v))
                .filter(v -> isReady().test(game, v) && !v.isAnyContested())
                .filter(v -> allowOwnMinions
                        || controllerId == null
                        || !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> !vampiresOnly || isVampire().test(game, v))
                .filter(v -> extraTargetFilter == null || extraTargetFilter.test(game, v))
                .map(View::id)
                .toList();
    }

    private static void resolveAllyEnterCombatAction(
            Game game, ActionView action, int lifeCost, boolean allowOwnMinions) {
        if (lifeCost > 0) {
            View ally = action.actingMinion();
            int nextLife = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - lifeCost);
            ally.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, ally);
                return;
            }
        }
        if (allowOwnMinions) {
            UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION)
                    .or(() -> action.optionalId(Attributes.TARGET))
                    .orElse(null);
            if (targetMinionId != null && game.hasView(targetMinionId)
                    && !targetMinionId.equals(action.actingMinionId())) {
                View targetMinion = game.getView(targetMinionId);
                if (isMinion().test(game, targetMinion)
                        && targetMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !targetMinion.isAnyContested()) {
                    CombatView.createFromAction(game, action, targetMinionId, false);
                }
            }
            return;
        }
        resolveEnterCombatAction(game, action);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's action to
     * gain
     * {@code amount} life (undirected), strictly usable only by that uncontested
     * ready Ally.
     *
     * @param amount      positive life gained on resolution
     * @param baseStealth innate stealth bonus on the action
     * @return configured gain-life game action builder
     */
    public static GameActionDefinitionBuilder allyGainLifeAction(int amount, int baseStealth) {
        return GameActionDefinitionBuilder.create()
                .name("Gain Life")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(baseStealth)
                        .resolveAction((game, action) -> {
                            View ally = action.actingMinion();
                            if (amount > 0) {
                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + amount);
                            }
                        }))
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable(inPlaySelfProviderUsable());
    }

    /**
     * Creates a {@link TriggerDefinitionBuilder} for an Ally's unlock-phase
     * self-heal trigger,
     * gaining {@code amount} life capped at its printed starting {@link Card#LIFE}
     * when currently
     * below starting life at the start of its controller's {@link Phase#UNLOCK}.
     *
     * @param amount positive maximum life healed per unlock phase
     * @return configured trigger definition builder
     */
    public static TriggerDefinitionBuilder allyUnlockPhaseHealTrigger(int amount) {
        return TriggerDefinitionBuilder.create()
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(ally -> ally.isInPlay()
                                && !ally.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, ally))
                        .ifPresent(ally -> {
                            int maxLife = ally.optionalCard()
                                    .map(card -> parseCardStat(card, Card.LIFE, 0))
                                    .orElse(0);
                            int currentLife = ally.optionalInteger(Attributes.LIFE, 0);
                            if (maxLife > 0 && currentLife < maxLife && amount > 0) {
                                ally.set(Attributes.LIFE, Math.min(maxLife, currentLife + amount));
                            }
                        }));
    }

    private static Optional<View> resolvePlayedCard(GameActionView actionView) {
        return actionView.provider()
                .filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))
                .or(() -> actionView.provider().filter(v -> v.type() == EntityType.CARD))
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD));
    }

    /**
     * Grants {@code amount} pool counters from the blood bank to the
     * {@code action}'s acting player
     * if still active (non-ousted).
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of pool to gain
     */
    public static void gainActingPlayerPool(ActionView action, int amount) {
        Objects.requireNonNull(action, "action is null");
        if (amount <= 0) {
            return;
        }
        PlayerView player = action.actingPlayer();
        if (!player.isOusted()) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    /**
     * Adds {@code amount} blood counters from the blood bank to {@code action}'s
     * {@link Attributes#TARGET_CARD} if it remains in {@link Region#UNCONTROLLED}
     * controlled
     * by the acting player.
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void addBloodToUncontrolledTarget(ActionView action, int amount) {
        Objects.requireNonNull(action, "action is null");
        if (amount <= 0) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        View actor = action.actingMinion();
        int actorCap = actor != null ? actor.integerValue(Attributes.CAPACITY, 0).value() : 0;
        String cid = action.optionalString(Attributes.CARD_ID).orElse(null);
        boolean requireYounger = !"101513".equals(cid) && !"101972".equals(cid);
        boolean requireGangrel = "101972".equals(cid);
        action.targetCard()
                .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(target -> target.optionalId(Attributes.CONTROLLER).map(actingPlayerId::equals).orElse(false))
                .filter(target -> !requireGangrel
                        || CardRequirements.hasClan(Clan.GANGREL).test(action.game(), target))
                .filter(target -> !requireYounger || actorCap <= 0
                        || target.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                .ifPresent(target -> gainBlood(target, amount));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player that also
     * satisfies
     * {@code vampireRequirement}.
     *
     * @param vampireRequirement additional predicate tested against the
     *                           uncontrolled vampire target,
     *                           must not be null
     * @return action-aware uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> uncontrolledVampireTargetValidator(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                UUID controllerId = actionView.controllerId();
                return target.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                        && isVampire().test(actionView.game(), target)
                        && inRegion(Region.UNCONTROLLED).test(actionView.game(), target)
                        && vampireRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player whose evaluated
     * capacity is
     * strictly less than the acting minion's evaluated capacity.
     *
     * @return action-aware younger uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerUncontrolledVampireTargetValidator() {
        BiPredicate<GameActionView, String> uncontrolledVampire = uncontrolledVampireTargetValidator(isVampire());
        return (actionView, valueStr) -> {
            if (!uncontrolledVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire.
     *
     * @return action-aware ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> readyVampireTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && isReady().test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire whose
     * evaluated capacity is strictly less than the acting minion's evaluated
     * capacity.
     *
     * @return action-aware younger ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerReadyVampireTargetValidator() {
        BiPredicate<GameActionView, String> readyVampire = readyVampireTargetValidator();
        return (actionView, valueStr) -> {
            if (!readyVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns a block restriction predicate forbidding the minion identified by
     * {@link Attributes#TARGET_MINION} on the attached effect from blocking the
     * host action.
     *
     * @return block restriction predicate matching {@link Attributes#TARGET_MINION}
     */
    public static BlockRestrictionPredicate forbidTargetMinionBlock() {
        return (game, action, effectView, candidateMinion) -> effectView.optionalId(Attributes.TARGET_MINION)
                .map(candidateMinion.id()::equals)
                .orElse(false);
    }

    /**
     * Returns an attach callback recording the currently declared blocking minion
     * onto
     * {@link Attributes#TARGET_MINION} of the attached effect so block restriction
     * enforcement
     * immediately fails the current block attempt and prevents re-blocking.
     *
     * @return attach callback causing the active block attempt to fail
     */
    public static ActionEffectConsumer failCurrentBlockOnAttach() {
        return (game, action, effectView) -> action.blockingMinionId()
                .ifPresent(blockerId -> effectView.set(Attributes.TARGET_MINION, blockerId));
    }

    /**
     * Returns an action-context condition matching only while the current block
     * attempt equals the
     * attached effect's {@link net.vekn.vtes.views.ActionEffectView#blockAttempt()}
     * and a blocker is active.
     *
     * @return active block-attempt condition predicate
     */
    public static ActionContextCondition currentBlockAttemptActive() {
        return (game, action, effectView) -> action.blockAttempt() == effectView.blockAttempt()
                && action.blockingMinionId().isPresent();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting an uncontrolled vampire
     * controlled by the action controller and satisfying {@code vampireRequirement}.
     *
     * @param argumentName       target attribute name, must not be null
     * @param vampireRequirement additional predicate tested against uncontrolled vampires, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument uncontrolledVampireTargetArgument(
            String argumentName,
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(argumentName, "argumentName is null");
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose an uncontrolled vampire you control")
                .entityTypes(EntityType.CARD)
                .regions(Region.UNCONTROLLED)
                .candidates(actionView -> {
                    UUID controllerId = actionView.controllerId();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                                    && isVampire().test(game, v)
                                    && inRegion(Region.UNCONTROLLED).test(game, v)
                                    && vampireRequirement.test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a younger uncontrolled vampire
     * controlled by the acting player.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument youngerUncontrolledVampireTargetArgument(String argumentName) {
        Objects.requireNonNull(argumentName, "argumentName is null");
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a younger uncontrolled vampire you control")
                .entityTypes(EntityType.CARD)
                .regions(Region.UNCONTROLLED)
                .candidates(actionView -> {
                    Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                            .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                            .or(actionView::subject);
                    if (actorOpt.isEmpty()) {
                        return List.of();
                    }
                    int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
                    UUID controllerId = actionView.controllerId();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                                    && isVampire().test(game, v)
                                    && inRegion(Region.UNCONTROLLED).test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a ready vampire whose evaluated
     * capacity is strictly less than the acting minion's evaluated capacity.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument youngerReadyVampireTargetArgument(String argumentName) {
        Objects.requireNonNull(argumentName, "argumentName is null");
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a younger ready vampire")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                            .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                            .or(actionView::subject);
                    if (actorOpt.isEmpty()) {
                        return List.of();
                    }
                    int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isVampire().test(game, v)
                                    && isReady().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting an active, non-ousted
     * Methuselah eligible to receive a redirected bleed.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_PLAYER}
     */
    public static EntityChoiceArgument bleedRedirectTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .description("Choose a Methuselah to redirect the bleed to")
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    Optional<ActionView> currentAction = game.view().currentAction();
                    UUID ctrlId = actionView.controllerId();
                    return game.view().players().stream()
                            .filter(p -> !p.isOusted() && !ctrlId.equals(p.id()))
                            .filter(p -> currentAction
                                    .map(act -> CardRequirements.isValidBleedRedirectTarget(game, act, p))
                                    .orElse(true))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing an
     * active, non-ousted
     * {@link PlayerView} distinct from the reacting controller, the current acting
     * player, and the
     * current target player.
     *
     * @return action-aware bleed redirection target player validator
     */
    public static BiPredicate<GameActionView, String> bleedRedirectTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID candidateId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                PlayerView candidate = game.getView(candidateId, PlayerView.class);
                if (candidate.isOusted() || candidateId.equals(actionView.controllerId())) {
                    return false;
                }
                Optional<ActionView> currentAction = game.view().currentAction();
                if (currentAction.isPresent()
                        && !CardRequirements.isValidBleedRedirectTarget(game, currentAction.get(), candidate)) {
                    return false;
                }
                return true;
            } catch (IllegalArgumentException | EngineNoSuchElementException | EngineInvalidArgumentException e) {
                return false;
            }
        };
    }

    /**
     * Returns an attach callback for bleed-redirection reactions that optionally
     * locks the reacting
     * minion and changes the bleed action's target player to
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @param lockReactingMinion {@code true} to lock the reacting minion on attach
     * @return attach callback redirecting the bleed target
     */
    public static ActionEffectConsumer redirectBleedOnAttach(boolean lockReactingMinion) {
        return (game, action, effectView) -> {
            if (action.optionalBoolean(Attributes.TWO_WRONGS_CANCEL_REDIRECT, false)) {
                // Two Wrongs (102052) [ANK 20260216]: cancel the next bleed-redirect card as played
                // (costs already paid; suppress redirect and any other effects on that card).
                action.set(Attributes.TWO_WRONGS_CANCEL_REDIRECT, (String) null);
                action.detachView(effectView);
                effectView.moveTo(Region.REMOVED);
                game.view().appendCurrentActionLogDetail("Two Wrongs canceled bleed redirect");
                return;
            }
            if (lockReactingMinion) {
                effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            }
            action.changeTargetPlayer(effectView.mandatoryId(Attributes.TARGET_PLAYER));
        };
    }

    /**
     * Returns an attach callback that locks the reacting minion and redirects the
     * active bleed
     * action to the reacting Methuselah's predator's predator.
     *
     * @return attach callback redirecting the bleed to predator's predator
     */
    public static ActionEffectConsumer redirectBleedToPredatorsPredatorOnAttach() {
        return (game, action, effectView) -> {
            if (action.optionalBoolean(Attributes.TWO_WRONGS_CANCEL_REDIRECT, false)) {
                action.set(Attributes.TWO_WRONGS_CANCEL_REDIRECT, (String) null);
                action.detachView(effectView);
                effectView.moveTo(Region.REMOVED);
                game.view().appendCurrentActionLogDetail("Two Wrongs canceled bleed redirect");
                return;
            }
            effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            UUID reactingPlayerId = effectView.subject()
                    .flatMap(subject -> subject.optionalId(Attributes.CONTROLLER))
                    .or(() -> effectView.optionalId(Attributes.EFFECT_PLAYER))
                    .orElseThrow(() -> TraceContext.of(effectView, "redirectBleedToPredatorsPredatorOnAttach")
                            .noSuchElement("Reacting player is missing")
                            .build());
            PlayerView reactingPlayer = game.getView(reactingPlayerId, PlayerView.class);
            PlayerView predator = game.getView(reactingPlayer.predatorId(), PlayerView.class);
            action.changeTargetPlayer(predator.predatorId());
        };
    }

}
