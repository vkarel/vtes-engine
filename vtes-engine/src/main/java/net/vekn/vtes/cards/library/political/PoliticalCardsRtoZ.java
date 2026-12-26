package net.vekn.vtes.cards.library.political;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Political library card registrations (37 cards, alphabetical).
 */
public final class PoliticalCardsRtoZ {

    private PoliticalCardsRtoZ() {
    }

    /**
     * Registers part 1 of PoliticalCardsRtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, rabbleRazing("101535"));

        add(cards, CardBuilder.create("102303")
                .name("Raising the Portcullis")
                .type("Political Action")
                .clan("Lasombra")
                .actionModifier(LibraryActionModifiers.raisingThePortcullisBleed())
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    View card = ref.sourceCard()
                                            .or(() -> ref.optionalId(Attributes.ACTION)
                                                    .filter(game::hasView)
                                                    .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                    .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                            .orElse(null);
                                    PlayerView caller = ref.callingPlayer();
                                    if (card != null) {
                                        card.set(Attributes.CONTROLLER, caller.id());
                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                        caller.attachView(card);
                                        card.syncProvidedGameActions();
                                        caller.reconcile();
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().noneMatch(v -> v.isInPlay()
                                        && subject.controllerId().equals(v.controllerId())
                                        && "102303".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102303:burn")
                        .name("Call Referendum to Burn Raising the Portcullis")
                        .political(ReferendumDefinition.builder("102303:burn")
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                .filter(game::hasView)
                                                .map(game::getView))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay())));

        add(cards, ravnosAcceptance("101551"));

        add(cards, CardBuilder.create("101567")
                .name("Reckless Agitation")
                .type("Political Action")
                .sect(Sect.INDEPENDENT, Sect.ANARCH)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.otherPlayersPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 2, 6))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySect(Sect.INDEPENDENT, Sect.ANARCH),
                                hasMinCapacity(5)))
                        .usable(allOf(readyWithBlood(2), hasAtLeastActivePlayers(3)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, regainingTheUpperHand("101583"));

        add(cards, reinforcements("101590"));

        add(cards, reinsOfPower("101591"));

        add(cards, reversalOfFortunes("101629"));

        add(cards, revocationOfTyre("101630"));

        add(cards, CardBuilder.create("101631")
                .name("Revolutionary Council")
                .type("Political Action")
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.revolutionaryCouncilAnarchsArgument())
                                .term(StandardGameActions.revolutionaryCouncilAllocationsArgument())
                                .resolvePassed(StandardGameActions::resolveRevolutionaryCouncil))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(isReadyAndUnlocked())));

        add(cards, rumorsOfGehenna("101663"));

        add(cards, sabbatInquisitor("101666"));

        add(cards, sabbatPriest("101667"));

        add(cards, sabbatThreat("101668"));

        add(cards, sacrifice("101671"));

        add(cards, scourge("101695"));

        add(cards, screwTheMasquerade("101699"));

        add(cards, theSecretMustBeKept("101709"));

        add(cards, seraph("101723"));

        add(cards, snipeHunt("101815"));

        add(cards, sweeper("101915"));

        add(cards, templar("101952"));

        add(cards, tithings("101986"));

        add(cards, PoliticalCardHelpers.clanJusticar("101990", "Toreador"));

        add(cards, traditionUpheld("102004"));

        add(cards, transferOfPower("102010"));

        add(cards, treatyOfTyreEnforced("102019"));

        add(cards, PoliticalCardHelpers.clanJusticar("102021", "Tremere"));

        add(cards, tribunalJudgment("102022"));

        add(cards, trumpedUpCharges("102042"));

        add(cards, velesHunt("102099"));

        add(cards, PoliticalCardHelpers.clanJusticar("102111", "Ventrue"));

        add(cards, CardBuilder.create("102348")
                .name("War of Ages")
                .type("Political Action")
                .unique()
                .predatorOustPoolBonus(3, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    View card = ref.sourceCard()
                                            .or(() -> ref.optionalId(Attributes.ACTION)
                                                    .filter(game::hasView)
                                                    .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                    .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                            .orElse(null);
                                    PlayerView caller = ref.callingPlayer();
                                    if (card != null) {
                                        card.set(Attributes.CONTROLLER, caller.id());
                                        card.set(Attributes.LOCKED, false);
                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                        caller.attachView(card);
                                        card.syncProvidedGameActions();
                                        game.checkContest(card);
                                        caller.reconcile();
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102348:prey_burn_pool")
                        .name("War of Ages: Prey Burns 1 Pool")
                        .use()
                        .mandatory((game, subject) -> true)
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView prey
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("102348:unlock")
                                && prey.id().equals(game.view().player(provider.controllerId()).preyId()))
                        .evaluate((game, av) -> av.provider().ifPresent(war -> {
                            war.markUsedThisTurn("102348:unlock");
                            if (av.subject().orElse(null) instanceof PlayerView prey && !prey.isOusted()) {
                                StandardGameActions.payPool(game, prey, 1);
                                game.queue().push(net.vekn.vtes.events.Events.checkGameState());
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create("102348:burn")
                        .name("War of Ages: Call Referendum to Burn")
                        .political(ReferendumDefinition.builder("102348:burn")
                                .onStart((game, ref) -> StandardGameActions.payPool(game, ref.callingPlayer(), 1))
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                .filter(game::hasView)
                                                .map(game::getView))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(readyWithPool(1))
                        .usable(providerInPlay())));

        add(cards, warrant("102148"));

        add(cards, watchtowerGreatestFall("102157"));
    }

    /**
     * Registers part 2 of PoliticalCardsRtoZ (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, wrathOfTheInnerCircle("102195"));

        add(cards, yearOfFortune("102200"));
    }

    private static AttributeEffect booleanTrueAttributeEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }

    private static List<UUID> eligibleVelesHuntTargets(Game game, View actor) {
        PlayerView prey = game.view().player(actor.controllerId()).prey();
        if (prey == null) {
            return List.of();
        }
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> prey.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && (isAlly().test(game, v)
                        || (isVampire().test(game, v)
                        && !isTitled().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < cap)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleYearOfFortunePlayers(Game game, String cardId) {
        Set<UUID> alreadyChosen = new HashSet<>();
        game.views()
                .filter(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(c -> alreadyChosen.addAll(PoliticalCardHelpers.parseUuidCsv_Wave22(c.optionalString(Attributes.TARGET_PLAYERS).orElse(""))));
        return PoliticalCardHelpers.activePlayers(game).stream()
                .filter(p -> !alreadyChosen.contains(p.id()))
                .map(View::id).toList();
    }

    /**
     * Builds {@code Rabble Razing} ({@code 101535}): all vampires with capacity below 4 burn 1
     * blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rabbleRazing(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Rabble Razing", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .forEach(v -> StandardGameActions.payBlood(v, 1)));
    }

    /**
     * Builds {@code Ravnos Acceptance} ({@code 101551}): put in play; Ravnos become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ravnosAcceptance(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Ravnos Acceptance", "Ravnos");
    }

    /**
     * Builds {@code Regaining the Upper Hand} ({@code 101583}): choose a Methuselah -> gains The
     * Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder regainingTheUpperHand(String id) {
        return CardBuilder.create(id)
                .name("Regaining the Upper Hand")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_PLAYER)
                                        .ifPresent(pid -> game.view().setEdgeHolder(pid))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Reinforcements} ({@code 101590}): requires titled vampire; choose 1+
     * Methuselahs -> each shuffles up to 3 library cards from ash heap into library; removes this
     * card from the game whether passed or failed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reinforcements(String id) {
        String chooseCardsId = id + ":choose_cards";
        GameActionDefinition chooseCardsPrompt = GameActionDefinitionBuilder.create(chooseCardsId)
                .name("Reinforcements: Choose Up to 3 Library Cards from Ash Heap")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 3 library cards in your ash heap to shuffle into your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 3)
                        .maxSelections(av -> Math.min(3, (int) av.game().view().player(av.controllerId())
                                .ashHeap().stream()
                                .filter(c -> c.optionalCard().map(cd -> !cd.isCrypt()).orElse(false))
                                .count()))
                        .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                .filter(c -> c.optionalCard().map(cd -> !cd.isCrypt()).orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView p = game.view().player(av.controllerId());
                    if (p != null && !p.isOusted()) {
                        List<UUID> chosenIds = PoliticalCardHelpers.parseUuidCsv(
                                av.optionalString(Attributes.TARGET_CARD).orElse(""));
                        Set<UUID> moved = new HashSet<>();
                        for (UUID cid : chosenIds) {
                            if (moved.size() >= 3 || !moved.add(cid) || !game.hasView(cid)) {
                                continue;
                            }
                            View c = game.getView(cid);
                            if (c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    && p.id().equals(c.ownerId())
                                    && c.optionalCard().map(cd -> !cd.isCrypt()).orElse(false)) {
                                c.moveTo(Region.LIBRARY);
                            }
                        }
                        if (!moved.isEmpty()) {
                            p.reconcile();
                            p.shuffle(p.library());
                        }
                    }
                    openNextReinforcementsPrompt(game, chooseCardsId);
                })
                .build();

        return CardBuilder.create(id)
                .name("Reinforcements")
                .type(CardTypes.POLITICAL_ACTION)
                .providedGameAction(chooseCardsPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    List<UUID> chosen = PoliticalCardHelpers.parseUuidCsv(
                                            ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""));
                                    removeReferendumCardFromGame(game, ref);
                                    if (!chosen.isEmpty()) {
                                        game.view().set(Attributes.REINFORCEMENTS_QUEUE,
                                                PoliticalCardHelpers.encodeUuidCsv(chosen));
                                        openNextReinforcementsPrompt(game, chooseCardsId);
                                    }
                                })
                                .resolveFailed(PoliticalCardsRtoZ::removeReferendumCardFromGame)
                                .resolveCancelled(PoliticalCardsRtoZ::removeReferendumCardFromGame))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static void openNextReinforcementsPrompt(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(PoliticalCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.REINFORCEMENTS_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID pid = queue.removeFirst();
            game.view().set(Attributes.REINFORCEMENTS_QUEUE,
                    queue.isEmpty() ? null : PoliticalCardHelpers.encodeUuidCsv(queue));
            if (!game.hasView(pid)) {
                continue;
            }
            PlayerView p = game.view().player(pid);
            if (p.isOusted()) {
                continue;
            }
            boolean hasLibInAsh = p.ashHeap().stream()
                    .anyMatch(c -> c.optionalCard().map(cd -> !cd.isCrypt()).orElse(false));
            if (!hasLibInAsh) {
                continue;
            }
            StandardGameActions.openFollowUpPrompt(game, promptId, pid, pid, null, Map.of());
            return;
        }
        game.view().set(Attributes.REINFORCEMENTS_QUEUE, (String) null);
    }

    /**
     * Builds {@code Reins of Power} ({@code 101591}): max 1 played or called per game; each
     * Methuselah may optionally choose a ready vampire they control; each Methuselah gains 6 pool,
     * then burns pool equal to the capacity of their predator's chosen vampire ({@code [ANK 20180813]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reinsOfPower(String id) {
        String chooseVampId = id + ":choose_vampire";
        GameActionDefinition chooseVampPrompt = GameActionDefinitionBuilder.create(chooseVampId)
                .name("Reins of Power: Choose a Ready Vampire You Control (Optional)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose up to 1 ready vampire you control for Reins of Power")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && isReady().test(av.game(), v)
                                        && isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    int chosenCap = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> av.controllerId().equals(v.controllerId())
                                    && isReady().test(game, v)
                                    && isVampire().test(game, v))
                            .map(PoliticalCardHelpers::capacityOf)
                            .orElse(0);
                    String prev = game.view().optionalString(Attributes.REINS_OF_POWER_CHOICES).orElse("");
                    String entry = av.controllerId() + ":" + chosenCap;
                    game.view().set(Attributes.REINS_OF_POWER_CHOICES,
                            prev.isBlank() ? entry : prev + "," + entry);
                    advanceReinsOfPowerPrompts(game, chooseVampId);
                })
                .build();

        return CardBuilder.create(id)
                .name("Reins of Power")
                .type(CardTypes.POLITICAL_ACTION)
                .oncePerGame()
                .providedGameAction(chooseVampPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> {
                                    game.view().set(PoliticalCardHelpers.PLAYED_ONCE_PREFIX + id, true);
                                    recordOncePerGamePlayed(game, id);
                                })
                                .resolvePassed((game, ref) -> {
                                    List<UUID> order = clockwiseActivePlayerIds(game, ref.callingPlayerId());
                                    game.view().set(Attributes.REINS_OF_POWER_CHOICES, (String) null);
                                    game.view().set(Attributes.REINS_OF_POWER_QUEUE,
                                            PoliticalCardHelpers.encodeUuidCsv(order));
                                    advanceReinsOfPowerPrompts(game, chooseVampId);
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !wasOncePerGamePlayed(game, id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static void advanceReinsOfPowerPrompts(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(PoliticalCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.REINS_OF_POWER_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID pid = queue.removeFirst();
            game.view().set(Attributes.REINS_OF_POWER_QUEUE,
                    queue.isEmpty() ? null : PoliticalCardHelpers.encodeUuidCsv(queue));
            if (!game.hasView(pid)) {
                continue;
            }
            PlayerView p = game.view().player(pid);
            if (p.isOusted()) {
                continue;
            }
            boolean hasReadyVamp = game.views().anyMatch(v -> pid.equals(v.controllerId())
                    && isReady().test(game, v)
                    && isVampire().test(game, v));
            if (!hasReadyVamp) {
                continue;
            }
            StandardGameActions.openFollowUpPrompt(game, promptId, pid, pid, null, Map.of());
            return;
        }
        game.view().set(Attributes.REINS_OF_POWER_QUEUE, (String) null);
        Map<UUID, Integer> chosenCaps = parseUuidIntMap(
                game.view().optionalString(Attributes.REINS_OF_POWER_CHOICES).orElse(""));
        game.view().set(Attributes.REINS_OF_POWER_CHOICES, (String) null);
        for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
            PoliticalCardHelpers.gainPool(p, 6);
            PlayerView pred = p.predator();
            int predCap = pred == null ? 0 : chosenCaps.getOrDefault(pred.id(), 0);
            if (predCap > 0) {
                StandardGameActions.payPool(game, p, predCap);
            }
        }
        game.reconcile();
    }

    private static List<UUID> clockwiseActivePlayerIds(Game game, UUID startPlayerId) {
        List<UUID> order = new ArrayList<>();
        if (startPlayerId != null && game.hasView(startPlayerId)) {
            PlayerView cursor = game.view().player(startPlayerId);
            while (cursor != null && !order.contains(cursor.id())) {
                if (!cursor.isOusted()) {
                    order.add(cursor.id());
                }
                cursor = cursor.prey();
            }
        }
        for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
            if (!order.contains(p.id())) {
                order.add(p.id());
            }
        }
        return order;
    }

    private static boolean wasOncePerGamePlayed(Game game, String cardId) {
        if (game.view().optionalBoolean(PoliticalCardHelpers.PLAYED_ONCE_PREFIX + cardId, false)) {
            return true;
        }
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return java.util.Arrays.asList(raw.split(",")).contains(cardId);
    }

    private static void recordOncePerGamePlayed(Game game, String cardId) {
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!java.util.Arrays.asList(existing.split(",")).contains(cardId)) {
            game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
    }

    private static Map<UUID, Integer> parseUuidIntMap(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            int colon = trimmed.indexOf(':');
            if (colon <= 0 || colon >= trimmed.length() - 1) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed.substring(0, colon).trim());
                int val = Integer.parseInt(trimmed.substring(colon + 1).trim());
                result.put(id, val);
            } catch (IllegalArgumentException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    private static void removeReferendumCardFromGame(Game game, ReferendumView ref) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.moveTo(Region.REMOVED);
            game.reconcile();
        });
    }

    /**
     * Builds {@code Reversal of Fortunes} ({@code 101629}): reverses direction of play while
     * keeping prey to the left.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reversalOfFortunes(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Reversal of Fortunes", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    boolean reversed = game.view().optionalBoolean(Attributes.PLAY_DIRECTION_REVERSED, false);
                    game.view().set(Attributes.PLAY_DIRECTION_REVERSED, !reversed);
                });
    }

    /**
     * Builds {@code Revocation of Tyre} ({@code 101630}): put in play; Banu Haqim become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revocationOfTyre(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Revocation of Tyre", "Banu Haqim");
    }

    /**
     * Builds {@code Rumors of Gehenna} ({@code 101663}): choose 1+ Methuselahs; put in play (each
     * chosen Methuselah gets 2 master phase actions during their master phase); any vampire may
     * call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rumorsOfGehenna(String id) {
        return CardBuilder.create(id)
                .name("Rumors of Gehenna")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    String chosen = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.TARGET_PLAYERS, chosen));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_actions")
                        .onPhaseBegin(Phase.MASTER)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            UUID activeId = game.view().activePlayerId();
                            if (card == null
                                    || !card.isInPlay()
                                    || card.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, card)
                                    || activeId == null) {
                                return;
                            }
                            if (PoliticalCardHelpers.parseUuidCsv(card.optionalString(Attributes.TARGET_PLAYERS).orElse(""))
                                    .contains(activeId)) {
                                PlayerView active = game.view().player(activeId);
                                active.set(Attributes.MASTER_ACTIONS, active.masterActions() + 1);
                            }
                        })
                        .build())
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Rumors of Gehenna", isVampire()));
    }

    /**
     * Builds {@code Sabbat Inquisitor} ({@code 101666}): requires ready Archbishop, Cardinal, or
     * Regent; choose a non-Inquisitor Sabbat vampire -> attach (+1 bleed, Inquisitor, D action to
     * peek/burn Thaumaturgy vampire on top of any crypt); Sabbat vampire may call +1 stealth
     * referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sabbatInquisitor(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.SABBAT), not(PoliticalCardHelpers.isInquisitor()));
        return CardBuilder.create(id)
                .name("Sabbat Inquisitor")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 1, "Sabbat Inquisitor (+1 bleed)"))
                .attributeEffect(booleanTrueAttributeEffect(PoliticalCardHelpers.INQUISITOR_TRAIT, "Sabbat Inquisitor"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inspect_crypt")
                        .name("Sabbat Inquisitor: Inspect Top of Crypt")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(game.view()::player)
                                        .ifPresent(targetPlayer -> {
                                            List<CardView> crypt = targetPlayer.crypt();
                                            if (!crypt.isEmpty()) {
                                                CardView top = crypt.get(0);
                                                boolean hasTha = top.optionalCard()
                                                        .map(c -> c.get(Disciplines.BLOOD_SORCERY) != null
                                                                || c.get("tha") != null)
                                                        .orElse(false);
                                                if (hasTha) {
                                                    top.burn(Region.ASH_HEAP);
                                                    game.reconcile();
                                                } else {
                                                    top.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
                                                }
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(PoliticalCardHelpers.providerAttachedToMinion())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream().map(View::id).toList())
                                .build()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Sabbat Inquisitor",
                        vampireOfSect(Sect.SABBAT), Sect.SABBAT));
    }

    /**
     * Builds {@code Sabbat Priest} ({@code 101667}): requires ready Sabbat vampire; choose a ready
     * Sabbat vampire -> any vampire attempting to block it burns 1 blood for remainder of game
     * (cumulative per {@code [LSJ 19980225]}, unconditional per {@code [LSJ 19970707]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sabbatPriest(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Sabbat Priest")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> v.set(
                                                Attributes.BLOCK_ATTEMPT_BURN_BLOOD,
                                                v.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0) + 1))))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Sabbat Threat} ({@code 101668}): requires Prince or Justicar; choose 1+
     * Methuselahs -> each gets a threat counter (max 2; burns 1 pool per threat counter during
     * unlock phase via player-level {@link PoliticalReferendumActions#SABBAT_THREAT_UNLOCK_BURN};
     * burn Edge via {@link PoliticalReferendumActions#SABBAT_THREAT_BURN_EDGE} to remove all threat
     * counters per {@code [TOM 19951214-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sabbatThreat(String id) {
        return CardBuilder.create(id)
                .name("Sabbat Threat")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv(
                                            ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            int next = Math.min(2, p.optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0) + 1);
                                            p.set(Attributes.SABBAT_THREAT_COUNTERS, next);
                                        }
                                    }
                                }))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Sacrifice} ({@code 101671}): requires Sabbat vampire capacity > 7; choose a
     * vampire capacity < 7 of the same clan as acting vampire -> burn that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sacrifice(String id) {
        return CardBuilder.create(id)
                .name("Sacrifice")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .flatMap(CardRequirements::evaluatedClan)
                                                .map(clan -> av.game().views()
                                                        .filter(v -> isVampire().test(av.game(), v)
                                                                && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                                && hasClan(clan).test(av.game(), v)
                                                                && v.integerValue(Attributes.CAPACITY, 0).value() < 7)
                                                        .map(View::id)
                                                        .toList())
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(8)))
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> evaluatedClan(actor)
                                .map(clan -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && anyOf(isReady(), isInTorpor()).test(game, v)
                                        && hasClan(clan).test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value() < 7))
                                .orElse(false))));
    }

    /**
     * Builds {@code Scourge} ({@code 101695}): requires titled vampire; choose a same-sect vampire
     * -> attach and unlock acting vampire; bearer can enter combat with cap <= 4 vampire or ally
     * as +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scourge(String id) {
        return CardBuilder.create(id)
                .name("Scourge")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .map(actor -> {
                                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, null).value();
                                                    return av.game().views()
                                                            .filter(v -> anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                                    && isVampire().test(av.game(), v)
                                                                    && sect != null
                                                                    && hasSect(sect).test(av.game(), v))
                                                            .map(View::id)
                                                            .toList();
                                                })
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    ref.callingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                    ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target));
                                }))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Scourge: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> av.game().views()
                                        .filter(v -> !Objects.equals(actor.controllerId(), v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && (isAlly().test(av.game(), v)
                                                || (isVampire().test(av.game(), v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 4)))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !Objects.equals(subject.controllerId(), v.controllerId())
                                && isReady().test(game, v)
                                && (isAlly().test(game, v)
                                || (isVampire().test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 4)))));
    }

    /**
     * Builds {@code Screw the Masquerade!} ({@code 101699}): choose a Methuselah -> each
     * Methuselah burns 1 pool and the chosen Methuselah burns 1 additional pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder screwTheMasquerade(String id) {
        return CardBuilder.create(id)
                .name("Screw the Masquerade!")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> {
                                    UUID chosenId = ref.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                                        StandardGameActions.payPool(game, p, p.id().equals(chosenId) ? 2 : 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Seraph} ({@code 101723}): requires Black Hand vampire; non-Sabbat cannot vote;
     * choose a non-Seraph Black Hand vampire with capacity > 5 -> attach, gains 2 blood, becomes
     * Seraph.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder seraph(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(), isBlackHand(),
                not(isSeraph()), hasMinCapacity(6));
        return CardBuilder.create(id)
                .name("Seraph")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(booleanTrueAttributeEffect(Card.SERAPH, "Seraph"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.restrictVoterSects(Sect.SABBAT))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            StandardGameActions.gainBloodCapped(v, 2);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v);
                                        })))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Snipe Hunt} ({@code 101815}): put in play and lock all vampires with capacity
     * less than 4; while in play, vampires with capacity less than 4 do not unlock as normal during
     * the unlock phase; burns during controller's next master phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder snipeHunt(String id) {
        return CardBuilder.create(id)
                .name("Snipe Hunt")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.SKIP_NORMAL_UNLOCK;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || host.game() == null) {
                            return false;
                        }
                        Game g = host.game();
                        return provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(g, provider)
                                && isVampire().test(g, host)
                                && PoliticalCardHelpers.capacityOf(host) < 4;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current != null
                                ? current.alter(Boolean.TRUE.toString(), "Snipe Hunt (does not unlock as normal)")
                                : Value.of(Boolean.TRUE.toString(), "Snipe Hunt (does not unlock as normal)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    game.views()
                                            .filter(v -> isReady().test(game, v)
                                                    && isVampire().test(game, v) && PoliticalCardHelpers.capacityOf(v) < 4)
                                            .toList()
                                            .forEach(v -> v.set(Attributes.LOCKED, true));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_master")
                        .onPhaseBegin(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                        .build());
    }

    /**
     * Builds {@code Sweeper} ({@code 101915}): requires Baron; choose a ready Anarch vampire ->
     * attach; during controller's unlock phase while host is ready, controller may inspect top card
     * of each Methuselah's library (once per unlock phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sweeper(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.ANARCH));
        return CardBuilder.create(id)
                .name("Sweeper")
                .type(CardTypes.POLITICAL_ACTION)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_libraries")
                        .name("Sweeper: Look at Top Card of Each Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":peek_libraries")
                                && provider.attachedToId()
                                .filter(game::hasView).map(game::getView)
                                .filter(h -> isReady().test(game, h) && Objects.equals(h.controllerId(), subject.id()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":peek_libraries");
                            UUID viewerId = av.controllerId();
                            StringBuilder sb = new StringBuilder();
                            for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                                if (!p.library().isEmpty()) {
                                    CardView top = p.library().get(0);
                                    top.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                                    if (!sb.isEmpty()) {
                                        sb.append(',');
                                    }
                                    sb.append(top.id());
                                }
                            }
                            card.set(Attributes.OPTION, "peeked:" + sb);
                        })));
    }

    /**
     * Builds {@code Templar} ({@code 101952}): requires ready titled Sabbat vampire; choose a
     * Sabbat vampire -> attach; bearer can enter combat with a ready vampire controlled by another
     * Methuselah as +1 stealth directed action; any Sabbat vampire can call a +1 stealth
     * referendum to burn ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder templar(String id) {
        String burnRefId = id + ":burn_ref:ref";
        return CardBuilder.create(id)
                .name("Templar")
                .type(CardTypes.POLITICAL_ACTION)
                .referendumDefinition(ReferendumDefinition.builder(burnRefId)
                        .resolvePassed((game, ref) -> ref.action()
                                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> a.optionalId(Attributes.PROVIDER)))
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                        && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Templar: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> av.game().views()
                                        .filter(v -> !actor.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !subject.controllerId().equals(v.controllerId())
                                && isReady().test(game, v) && isVampire().test(game, v))))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Templar",
                        vampireOfSect(Sect.SABBAT), Sect.SABBAT));
    }

    /**
     * Builds {@code The Secret Must Be Kept} ({@code 101709}): requires Laibon; choose 1 ally or
     * retainer (up to 2 if Magaji) -> burn chosen and each affected controller burns 1 pool (max 1
     * pool per Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSecretMustBeKept(String id) {
        BiPredicate<Game, View> allyOrRetainer = (game, v) -> v.isInPlay()
                && !v.isAnyContested()
                && (isAlly().test(game, v)
                || v.optionalCard().map(c -> c.get(Card.TYPE) != null
                && c.get(Card.TYPE).contains("Retainer")).orElse(false));
        return CardBuilder.create(id)
                .name("The Secret Must Be Kept")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.IN_PLAY)
                                        .selections(1, 2)
                                        .maxSelections(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .map(a -> vampireWithTitle(Title.MAGAJI).test(av.game(), a) ? 2 : 1)
                                                .orElse(1))
                                        .candidates(av -> av.game().views()
                                                .filter(v -> allyOrRetainer.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Set<UUID> affectedControllers = new LinkedHashSet<>();
                                    for (UUID tid : PoliticalCardHelpers.parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        if (!game.hasView(tid)) {
                                            continue;
                                        }
                                        View target = game.getView(tid);
                                        affectedControllers.add(target.controllerId());
                                        if (isAlly().test(game, target)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    tid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        } else {
                                            StandardGameActions.burnPermanentToAshHeap(game, target);
                                        }
                                    }
                                    for (UUID cid : affectedControllers) {
                                        StandardGameActions.payPool(game, game.view().player(cid), 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> allyOrRetainer.test(game, v)))));
    }

    /**
     * Builds {@code Tithings} ({@code 101986}): requires ready Sabbat vampire with capacity > 6;
     * steal 1 pool from each Methuselah who does not control a vampire with capacity > 6.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tithings(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Tithings",
                allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(7)),
                isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                        if (p.id().equals(caller.id())) {
                            continue;
                        }
                        boolean hasBig = game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                && isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && hasMinCapacity(7).test(game, v));
                        if (!hasBig && p.pool() > 0) {
                            StandardGameActions.payPool(game, p, 1);
                            PoliticalCardHelpers.gainPool(caller, 1);
                        }
                    }
                });
    }

    /**
     * Builds {@code Tradition Upheld} ({@code 102004}): requires Prince, Justicar, or Inner
     * Circle; choose a ready Caitiff -> burn that Caitiff.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder traditionUpheld(String id) {
        BiPredicate<Game, View> readyCaitiff = allOf(isReady(), vampireOfClan(Clan.CAITIFF));
        return CardBuilder.create(id)
                .name("Tradition Upheld")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> readyCaitiff.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> readyCaitiff.test(game, v)))));
    }

    /**
     * Builds {@code Transfer of Power} ({@code 102010}): steal 1 pool from each Methuselah who has
     * more pool than you do.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder transferOfPower(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Transfer of Power", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    int callerPool = caller.pool();
                    List<PlayerView> richer = PoliticalCardHelpers.activePlayers(game).stream()
                            .filter(p -> !p.id().equals(caller.id()) && p.pool() > callerPool)
                            .toList();
                    for (PlayerView p : richer) {
                        StandardGameActions.payPool(game, p, 1);
                        PoliticalCardHelpers.gainPool(caller, 1);
                    }
                });
    }

    /**
     * Builds {@code Treaty of Tyre Enforced} ({@code 102019}): each Methuselah burns X+1 pool,
     * where X is the number of Banu Haqim they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder treatyOfTyreEnforced(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Treaty of Tyre Enforced", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    int bhCount = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && hasClan(Clan.BANU_HAQIM).test(game, v))
                            .count();
                    StandardGameActions.payPool(game, p, bhCount + 1);
                }));
    }

    /**
     * Builds {@code Tribunal Judgment} ({@code 102022}): requires Sabbat vampire; choose a vampire
     * who cast votes in the most recent referendum -> deals damage equal to votes cast.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tribunalJudgment(String id) {
        return CardBuilder.create(id)
                .name("Tribunal Judgment")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> eligibleTribunalJudgmentTargets(
                                                av.game(), av.controllerId()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            int votes = lastReferendumVotesFor(game, v.id());
                                            if (votes > 0) {
                                                PoliticalCardHelpers.dealDamage(game, v, votes);
                                            }
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> !eligibleTribunalJudgmentTargets(game, actor.controllerId()).isEmpty())));
    }

    private static List<UUID> eligibleTribunalJudgmentTargets(Game game, UUID actingPlayerId) {
        if (game == null || actingPlayerId == null || !game.hasView(actingPlayerId)) {
            return List.of();
        }
        int lastRefTurn = game.view().optionalInteger(Attributes.LAST_REFERENDUM_TURN, -1);
        int lastOwnTurn = game.view().player(actingPlayerId).optionalInteger(Attributes.LAST_TURN_NUMBER, 0);
        // [LSJ 20020429]: "since your last turn" means strictly after the end of your last turn
        if (lastRefTurn <= 0 || lastRefTurn <= lastOwnTurn) {
            return List.of();
        }
        Map<UUID, Integer> lastVotes = parseUuidIntMap(
                game.view().optionalString(Attributes.LAST_REFERENDUM_VOTES).orElse(""));
        List<UUID> result = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : lastVotes.entrySet()) {
            if (entry.getValue() <= 0 || !game.hasView(entry.getKey())) {
                continue;
            }
            View v = game.getView(entry.getKey());
            if (v.isInPlay() && !v.isAnyContested()
                    && isVampire().test(game, v)
                    && anyOf(isReady(), isInTorpor()).test(game, v)) {
                result.add(v.id());
            }
        }
        return result;
    }

    private static int lastReferendumVotesFor(Game game, UUID vampireId) {
        if (game == null || vampireId == null) {
            return 0;
        }
        return parseUuidIntMap(game.view().optionalString(Attributes.LAST_REFERENDUM_VOTES).orElse(""))
                .getOrDefault(vampireId, 0);
    }

    /**
     * Builds {@code Trumped-Up Charges} ({@code 102042}): requires titled non-Red List vampire;
     * choose a ready non-Red List minion (its controller gets +2 votes per Red List minion in play)
     * -> attach and mark minion Red List; titled vampire may call +1 stealth referendum to burn;
     * burns if the minion is no longer Red List.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trumpedUpCharges(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isMinion(), not(isRedList()));
        return CardBuilder.create(id)
                .name("Trumped-Up Charges")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(booleanTrueAttributeEffect(Card.RED_LIST, "Trumped-Up Charges (Red List)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> {
                                    int redListCount = (int) game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                    && isMinion().test(game, v)
                                                    && isRedList().test(game, v))
                                            .count();
                                    if (redListCount > 0) {
                                        ref.optionalId(Attributes.TARGET_MINION)
                                                .filter(game::hasView).map(game::getView)
                                                .ifPresent(t -> ref.addPlayerBonusVotes(
                                                        t.controllerId(), redListCount * 2));
                                    }
                                })
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(
                                                game, ref, target))))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_if_not_red_list")
                        .name("Trumped-Up Charges: Burn If Host Loses Red List")
                        .onStateCheck()
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(card -> card.isInPlay() && !card.isAnyContested())
                                .ifPresent(card -> card.attachedTo()
                                        .filter(host -> !isRedList().test(game, host))
                                        .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .build())
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Trumped-Up Charges",
                        allOf(isVampire(), isTitled())));
    }

    /**
     * Builds {@code Veles' Hunt} ({@code 102099}): Gangrel, cost 3 pool, Blood Hunt referendum;
     * choose an ally or younger non-titled vampire controlled by your prey -> burn; if failed or
     * canceled, no more Veles' Hunt can be played this game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder velesHunt(String id) {
        return CardBuilder.create(id)
                .name("Veles' Hunt")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Gangrel")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.setBloodHunt(true))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .map(actor -> eligibleVelesHuntTargets(av.game(), actor))
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT))))
                                .resolveFailed((game, ref) -> game.view().set(Attributes.VELES_HUNT_LOCKED, true))
                                .resolveCancelled((game, ref) -> game.view().set(Attributes.VELES_HUNT_LOCKED, true)))
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(3),
                                (game, actor) -> !game.view().optionalBoolean(Attributes.VELES_HUNT_LOCKED, false)
                                        && !eligibleVelesHuntTargets(game, actor).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Warrant} ({@code 102148}): choose a younger ready vampire -> attach; any ready
     * vampire may enter combat with attached vampire as a directed action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder warrant(String id) {
        return CardBuilder.create(id)
                .name("Warrant")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .map(actor -> {
                                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                                    return av.game().views()
                                                            .filter(v -> isReady().test(av.game(), v)
                                                                    && isVampire().test(av.game(), v)
                                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                                            .map(View::id)
                                                            .toList();
                                                })
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> {
                            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            return game.views().anyMatch(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap);
                        }))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Warrant: Enter Combat (1 Blood)")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payBlood(action.actingMinion(), 1);
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .filter(game::hasView).map(game::getView)
                                            .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                            .ifPresent(hostId -> {
                                                action.set(Attributes.TARGET_MINION, hostId);
                                                StandardGameActions.resolveEnterCombatAction(game, action);
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                .filter(hid -> !hid.equals(subject.id()))
                                .filter(game::hasView)
                                .map(game::getView)
                                .map(h -> isReady().test(game, h))
                                .orElse(false)));
    }

    /**
     * Builds {@code Watchtower: Greatest Fall} ({@code 102157}): cost 1 pool, requires Seraph,
     * Watchtower; each ready Seraph gets +2 votes in this referendum; put in play (burns other
     * watchtowers, and burns itself if another watchtower enters play); lock (outside combat) to
     * add 1 blood to a Sabbat vampire in your ready or uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder watchtowerGreatestFall(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Greatest Fall")
                .type(CardTypes.POLITICAL_ACTION)
                .watchtower()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.views()
                                        .filter(v -> isReady().test(game, v)
                                                && isVampire().test(game, v)
                                                && isSeraph().test(game, v))
                                        .forEach(s -> ref.addMinionBonusVotes(s.id(), 2)))
                                .resolvePassed((game, ref) -> {
                                    UUID playedId = ref.action().flatMap(ActionView::sourceCardId).orElse(null);
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.id().equals(playedId)
                                                    && v.optionalCard().map(Card::isWatchtower).orElse(false))
                                            .toList()
                                            .forEach(old -> StandardGameActions.burnPermanentToAshHeap(game, old));
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_other_watchtower")
                        .name("Watchtower: Greatest Fall: Burn When Another Watchtower Enters Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(wt -> wt.isInPlay() && !wt.isAnyContested())
                                .ifPresent(wt -> Optional.ofNullable(ctx.subjectId())
                                        .filter(eid -> !eid.equals(wt.id()))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> v.optionalCard().map(Card::isWatchtower).orElse(false))
                                        .ifPresent(other -> StandardGameActions.burnPermanentToAshHeap(game, wt))))
                        .build())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Watchtower: Greatest Fall — Add 1 Blood to Sabbat Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                not(hasActiveCombat()),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentWindow() != GameWindow.PAY_COST))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                && vampireOfSect(Sect.SABBAT).test(game, v)
                                && anyOf(isReady(), inRegion(Region.UNCONTROLLED)).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v)
                                                && anyOf(isReady(), inRegion(Region.UNCONTROLLED)).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(wt -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(sab -> {
                                    wt.set(Attributes.LOCKED, true);
                                    if (isReady().test(game, sab)) {
                                        StandardGameActions.gainBloodCapped(sab, 1);
                                    } else {
                                        sab.set(Attributes.BLOOD, sab.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))));
    }

    /**
     * Builds {@code Wrath of the Inner Circle} ({@code 102195}): requires Inner Circle member;
     * choose a ready Justicar -> attach, removes title, -1 capacity (min 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wrathOfTheInnerCircle(String id) {
        BiPredicate<Game, View> readyJusticar = allOf(isReady(), vampireWithTitle(Title.JUSTICAR));
        return CardBuilder.create(id)
                .name("Wrath of the Inner Circle")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CAPACITY;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(Math.max(1, base - 1)),
                                "Wrath of the Inner Circle (-1 capacity, min 1)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> readyJusticar.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(justicar -> {
                                            PoliticalCardHelpers.stripTitle(game, justicar);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, justicar);
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> readyJusticar.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Year of Fortune} ({@code 102200}): choose 1+ Methuselahs not chosen for any
     * other Year of Fortune in play -> put in play (+1 hand size via global {@link AttributeEffect}
     * so bonus disappears whenever this card leaves play per {@code [PIB 20121028]}); any vampire
     * may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder yearOfFortune(String id) {
        return CardBuilder.create(id)
                .name("Year of Fortune")
                .type(CardTypes.POLITICAL_ACTION)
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
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof PlayerView p) || p.isOusted() || provider.game() == null) {
                            return false;
                        }
                        return provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(provider.game(), provider)
                                && PoliticalCardHelpers.parseUuidCsv(
                                        provider.optionalString(Attributes.TARGET_PLAYERS).orElse(""))
                                .contains(p.id());
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 hand size from Year of Fortune");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> eligibleYearOfFortunePlayers(av.game(), id))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    String raw = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.TARGET_PLAYERS, raw));
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !eligibleYearOfFortunePlayers(game, id).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Year of Fortune", isVampire()));
    }
}
