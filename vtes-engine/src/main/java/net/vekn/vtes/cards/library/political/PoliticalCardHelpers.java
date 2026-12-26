package net.vekn.vtes.cards.library.political;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionTokens;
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
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Political library cards.
 */
public final class PoliticalCardHelpers {

    private PoliticalCardHelpers() {
    }

    static final String INQUISITOR_TRAIT = "inquisitor";

    static final Set<String> LUCITA_CARD_IDS = Set.of("200874", "200875");

    static final String PLAYED_ONCE_PREFIX = "playedOnce:";


    static final String SABBAT_INQUISITOR_ID = "101666";

    static List<PlayerView> activePlayers(Game game) {
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .toList();
    }

    static EntityChoiceArgument anyActivePlayersArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                .entityTypes(EntityType.PLAYER)
                .selections(1, 10)
                .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                .build();
    }

    static boolean hasPersonaNonGrata(View minion) {
        return minion != null && minion.booleanValue(Attributes.PERSONA_NON_GRATA_ACTIVE, false).value();
    }

    static BiPredicate<Game, View> notPersonaNonGrata() {
        return (game, v) -> !hasPersonaNonGrata(v);
    }

    static void attachCityTitleCard(Game game, View recipient, View card) {
        if (hasPersonaNonGrata(recipient)) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
            return;
        }
        card.moveTo(Region.IN_PLAY);
        recipient.attachView(card);
        game.reconcile();
        game.checkTitleContest(recipient);
    }

    static GameActionDefinitionBuilder burnCardReferendumAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter,
            Sect... requiredSects) {
        ActionDefinition.Builder actionDef = ActionDefinition.builder()
                .actionKind(ActionKind.POLITICAL)
                .directed(false)
                .referendumDefinitionId(actionId + ":ref");
        if (requiredSects != null && requiredSects.length > 0) {
            actionDef.requiredSects(requiredSects);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(actionDef)
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null);
    }

    static ReferendumDefinition burnCardReferendumDef(String refId, boolean countersAsCallerVotes) {
        ReferendumDefinition.Builder b = ReferendumDefinition.builder(refId)
                .resolvePassed((game, ref) -> ref.action()
                        .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        if (countersAsCallerVotes) {
            b.onStart((game, ref) -> ref.action()
                    .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                    .filter(game::hasView).map(game::getView)
                    .ifPresent(card -> {
                        int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                        if (counters > 0) {
                            ref.addInitialVotesFor(counters);
                        }
                    }));
        }
        return b.build();
    }

    static int capacityOf(View v) {
        return v.integerValue(Attributes.CAPACITY, 0).value();
    }

    static CardBuilder clanAcceptanceToCamarilla(String id, String name, String clan) {
        Clan requiredClan = parseClanOrThrow(clan);
        String chooseSectId = id + ":choose_sect";
        GameActionDefinition chooseSectPrompt = GameActionDefinitionBuilder.create(chooseSectId)
                .name(name + ": Choose Whether to Become Camarilla")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether this " + clan + " becomes Camarilla")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.YES, "Become Camarilla"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.NO, "Keep current sect")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.NO);
                    if (OptionTokens.YES.equalsIgnoreCase(choice)) {
                        av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(v -> {
                                    v.set(Attributes.SECT, Sect.CAMARILLA);
                                    game.reconcile();
                                });
                    }
                    openNextClanAcceptancePrompt(game, chooseSectId);
                })
                .build();

        return CardBuilder.create(id)
                .name(name)
                .type(CardTypes.POLITICAL_ACTION)
                .providedGameAction(chooseSectPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    List<UUID> targets = game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                                    && vampireOfClan(requiredClan).test(game, v)
                                                    && !hasSect(Sect.CAMARILLA).test(game, v))
                                            .sorted(Comparator.comparing(v -> v.id().toString()))
                                            .map(View::id)
                                            .toList();
                                    enqueueClanAcceptanceTargets(game, targets, chooseSectId);
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":on_enter_play")
                        .name(name + ": Optional Camarilla Conversion on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> Optional.ofNullable(ctx.subjectId())
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && vampireOfClan(requiredClan).test(game, v)
                                                && !hasSect(Sect.CAMARILLA).test(game, v))
                                        .ifPresent(v -> enqueueClanAcceptanceTargets(
                                                game, List.of(v.id()), chooseSectId))))
                        .build());
    }

    private static void enqueueClanAcceptanceTargets(Game game, List<UUID> targets, String promptId) {
        if (targets.isEmpty()) {
            return;
        }
        List<UUID> queue = new ArrayList<>(parseUuidCsv(
                game.view().optionalString(Attributes.CLAN_ACCEPTANCE_QUEUE).orElse("")));
        for (UUID tid : targets) {
            if (!queue.contains(tid)) {
                queue.add(tid);
            }
        }
        game.view().set(Attributes.CLAN_ACCEPTANCE_QUEUE, encodeUuidCsv(queue));
        if (game.view().currentGameAction().isEmpty()) {
            openNextClanAcceptancePrompt(game, promptId);
        }
    }

    private static void openNextClanAcceptancePrompt(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(parseUuidCsv(
                game.view().optionalString(Attributes.CLAN_ACCEPTANCE_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID nextId = queue.removeFirst();
            game.view().set(Attributes.CLAN_ACCEPTANCE_QUEUE, queue.isEmpty() ? null : encodeUuidCsv(queue));
            if (!game.hasView(nextId)) {
                continue;
            }
            View vamp = game.getView(nextId);
            if (!vamp.isInPlay() || vamp.isAnyContested() || hasSect(Sect.CAMARILLA).test(game, vamp)) {
                continue;
            }
            UUID ctrlId = vamp.controllerId();
            if (ctrlId == null || !game.hasView(ctrlId) || game.view().player(ctrlId).isOusted()) {
                continue;
            }
            StandardGameActions.openFollowUpPrompt(
                    game,
                    promptId,
                    ctrlId,
                    ctrlId,
                    null,
                    Map.of(Attributes.TARGET_MINION, vamp.id().toString()));
            return;
        }
        game.view().set(Attributes.CLAN_ACCEPTANCE_QUEUE, (String) null);
    }

    static String encodeUuidCsv(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (UUID id : ids) {
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    /**
     * Builds a {@code <Clan> Justicar} title referendum card.
     *
     * <p>During the referendum, each ready vampire of {@code clan} gains {@code +1} vote. On a
     * passed referendum, the card attaches to the chosen ready Camarilla vampire of {@code clan}
     * to grant {@link Title#JUSTICAR} and checks for both card and title contesting.
     *
     * @param id   KRCG card identifier, must not be null
     * @param clan Camarilla clan name (e.g. {@code "Brujah"}, {@code "Banu Haqim"}), must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clanJusticar(String id, String clan) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(clan, "Clan is null");
        return CardBuilder.create(id)
                .name(clan + " Justicar")
                .type(CardTypes.POLITICAL_ACTION)
                .unique()
                .attributeEffect(Attributes.TITLE, Title.JUSTICAR)
                .gameAction(PoliticalReferendumActions.clanJusticarAction(clan));
    }

    /**
     * Builds a plain {@code Crusade: <City>} title referendum card granting
     * {@link Title#ARCHBISHOP} of {@code city} to the acting Sabbat vampire.
     *
     * @param id   KRCG card identifier, must not be null
     * @param city city name (e.g. {@code "Atlanta"}), must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crusade(String id, String city) {
        return crusadeBase(id, city, null, false);
    }

    static CardBuilder crusadeBase(
            String id,
            String city,
            String unlockClan,
            boolean redirectToSabbatLucita) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(city, "City is null");
        ReferendumDefinition.Builder refBuilder = ReferendumDefinition.builder()
                .resolvePassed((game, ref) -> {
                    View acting = ref.callingMinion().orElse(null);
                    View card = resolveSourceCard(game, ref);
                    if (acting == null || card == null) {
                        return;
                    }
                    View recipient = redirectToSabbatLucita
                            ? findSabbatLucitaInPlay(game).orElse(acting)
                            : acting;
                    attachCityTitleCard(game, recipient, card);
                    if (unlockClan != null && hasClan(parseClanOrThrow(unlockClan)).test(game, acting)) {
                        acting.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                    }
                });
        return CardBuilder.create(id)
                .name("Crusade: " + city)
                .type(CardTypes.POLITICAL_ACTION)
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.ARCHBISHOP)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(refBuilder)
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), notPersonaNonGrata()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds a {@code Crusade: <City>} title referendum card that also unlocks the acting Sabbat
     * vampire during the controller's next discard phase if the vampire belongs to
     * {@code unlockClan}.
     *
     * @param id         KRCG card identifier, must not be null
     * @param city       city name (e.g. {@code "Amsterdam"}), must not be null
     * @param unlockClan Sabbat clan that unlocks during the next discard phase, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crusadeWithClanUnlock(String id, String city, String unlockClan) {
        Objects.requireNonNull(unlockClan, "Unlock clan is null");
        return crusadeBase(id, city, unlockClan, false);
    }

    static void dealDamage(Game game, View minion, int amount) {
        if (amount <= 0 || minion == null || !minion.isInPlay() || minion.isAnyContested()) {
            return;
        }
        if (minion.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()) {
            return;
        }
        if (isAlly().test(game, minion)) {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - amount;
            if (life <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, minion);
            } else {
                minion.set(Attributes.LIFE, life);
            }
        } else {
            int blood = minion.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                if (blood > 0) {
                    StandardGameActions.payBlood(minion, blood);
                }
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
            }
        }
        game.reconcile();
    }

    static Optional<View> findSabbatLucitaInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                .filter(v -> {
                    String cardId = v.optionalString(Attributes.CARD_ID).orElse(null);
                    String mergedId = v.optionalString(Attributes.MERGED_CARD_ID).orElse(null);
                    return (cardId != null && LUCITA_CARD_IDS.contains(cardId))
                            || (mergedId != null && LUCITA_CARD_IDS.contains(mergedId))
                            || v.optionalCard().map(Card::name).filter("Lucita"::equals).isPresent();
                })
                .findFirst();
    }

    static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    static BiPredicate<Game, View> hasMatchingView(BiPredicate<Game, View> filter) {
        return (game, s) -> game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested() && filter.test(game, v));
    }

    static BiPredicate<Game, View> isInquisitor() {
        return (game, v) -> v != null && (v.booleanValue(INQUISITOR_TRAIT, false).value()
                || v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, att)
                && SABBAT_INQUISITOR_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

    static List<UUID> matchingViews(Game game, BiPredicate<Game, View> filter) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested() && filter.test(game, v))
                .sorted(Comparator.comparing(v -> v.id().toString()))
                .map(View::id)
                .toList();
    }

    static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                result.add(UUID.fromString(part.trim()));
            }
        }
        return result;
    }

    static List<UUID> parseUuidCsv_Wave22(String raw) {
        return parseUuidCsv(raw);
    }

    /**
     * Builds a plain {@code Praxis Seizure: <City>} title referendum card granting
     * {@link Title#PRINCE} of {@code city} to the acting Camarilla vampire.
     *
     * @param id   KRCG card identifier, must not be null
     * @param city city name (e.g. {@code "Amsterdam"}), must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder praxisSeizure(String id, String city) {
        return praxisSeizureBase(id, city, null, null);
    }

    static CardBuilder praxisSeizureBase(
            String id,
            String city,
            String bonusVoteClan,
            BiConsumer<Game, View> onPassedRider) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(city, "City is null");
        ReferendumDefinition.Builder refBuilder = ReferendumDefinition.builder()
                .resolvePassed((game, ref) -> {
                    View acting = ref.callingMinion().orElse(null);
                    View card = resolveSourceCard(game, ref);
                    if (acting != null && card != null) {
                        attachCityTitleCard(game, acting, card);
                        if (onPassedRider != null) {
                            onPassedRider.accept(game, acting);
                        }
                    }
                });
        if (bonusVoteClan != null) {
            refBuilder.bonusVoteClan(bonusVoteClan);
        }
        return CardBuilder.create(id)
                .name("Praxis Seizure: " + city)
                .type(CardTypes.POLITICAL_ACTION)
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.PRINCE)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(refBuilder)
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), notPersonaNonGrata()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds a {@code Praxis Seizure: <City>} title referendum card that also grants {@code +1}
     * capacity while attached to a vampire of {@code bonusClan}.
     *
     * @param id        KRCG card identifier, must not be null
     * @param city      city name (e.g. {@code "Athens"}), must not be null
     * @param bonusClan clan receiving {@code +1} capacity as Prince, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder praxisSeizureWithClanCapacity(String id, String city, String bonusClan) {
        Objects.requireNonNull(bonusClan, "Bonus clan is null");
        Clan requiredClan = parseClanOrThrow(bonusClan);
        return praxisSeizureBase(id, city, null, null)
                .attributeEffect(
                        Attributes.CAPACITY,
                        1,
                        host -> host != null && hasClan(requiredClan).test(host.game(), host));
    }

    /**
     * Builds a {@code Praxis Seizure: <City>} title referendum card where every ready vampire of
     * {@code clan} gains {@code +1} vote during the referendum, and if the acting vampire is not
     * of {@code clan}, all ready in-play uncontested vampires of {@code clan} are locked on pass
     * (used by {@code Praxis Seizure: Istanbul} and {@code Praxis Seizure: Venice}).
     *
     * @param id   KRCG card identifier, must not be null
     * @param city city name (e.g. {@code "Istanbul"}, {@code "Venice"}), must not be null
     * @param clan affected clan name (e.g. {@code "Banu Haqim"}, {@code "Giovanni"}), must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder praxisSeizureWithClanLockAndVotes(String id, String city, String clan) {
        Objects.requireNonNull(clan, "Clan is null");
        Clan requiredClan = parseClanOrThrow(clan);
        return praxisSeizureBase(id, city, clan, (game, acting) -> {
            if (!hasClan(requiredClan).test(game, acting)) {
                game.views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> isVampire().test(game, v) && hasClan(requiredClan).test(game, v))
                        .forEach(v -> v.set(Attributes.LOCKED, true));
            }
        });
    }

    private static Clan parseClanOrThrow(String clan) {
        return Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
    }

    static GameActionDefinitionBuilder.ProviderPredicate providerAttachedToMinion() {
        return (game, provider, subject) -> provider != null && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null
                && Objects.equals(provider.attachedToId().orElse(null), subject.id());
    }

    static void putReferendumCardInPlayOnHost(Game game, ReferendumView ref, View host) {
        ref.action().flatMap(ActionView::sourceCard)
                .filter(card -> !"100265".equals(card.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(card -> {
            card.set(Attributes.CONTROLLER, host.controllerId());
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            card.syncProvidedGameActions();
            game.checkContest(card);
            game.reconcile();
        });
    }

    static void putReferendumCardInPlayOnPlayer(Game game, ReferendumView ref, PlayerView targetPlayer) {
        ref.action().flatMap(ActionView::sourceCard)
                .filter(card -> !"100265".equals(card.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(card -> {
            card.set(Attributes.CONTROLLER, ref.callingPlayerId());
            card.moveTo(Region.IN_PLAY);
            targetPlayer.attachView(card);
            card.syncProvidedGameActions();
            game.checkContest(card);
            game.reconcile();
        });
    }

    static View resolveSourceCard(Game game, ReferendumView ref) {
        return ref.action()
                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD))
                .map(game::getView)
                .filter(card -> !"100265".equals(card.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
    }

    static CardBuilder simplePolitical(
            String id,
            String name,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            BiConsumer<Game, ReferendumView> resolvePassed) {
        return CardBuilder.create(id)
                .name(name)
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder().resolvePassed(resolvePassed))
                        .assignable(assignable)
                        .usable(usable));
    }

    static void stripTitle(Game game, View vampire) {
        vampire.set(Attributes.TITLE, "");
        vampire.set(Attributes.CITY, (String) null);
        vampire.set(Attributes.CONTESTED_TITLE, (String) null);
        vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.attributeEffects().stream()
                        .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        game.checkTitleContest(vampire);
        game.reconcile();
    }

    static int parsePoolCost(View view) {
        if (view == null) {
            return 0;
        }
        String raw = view.optionalCard().map(c -> c.get(Card.POOL_COST)).orElse(null);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static GameActionDefinition repayOrBurnPromptDef(String promptId, String cardName, String permanentLabel) {
        return GameActionDefinitionBuilder.create(promptId)
                .name(cardName + ": Repay Pool Cost to Keep or Burn " + permanentLabel)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to repay this " + permanentLabel.toLowerCase(Locale.ROOT)
                                + "'s pool cost to keep it, or let it burn")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.KEEP, "Repay pool cost to keep"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.BURN, "Burn " + permanentLabel.toLowerCase(Locale.ROOT))))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.BURN);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(View::isInPlay)
                            .ifPresent(perm -> {
                                PlayerView ctrl = game.view().player(av.controllerId());
                                int cost = parsePoolCost(perm);
                                if (OptionTokens.KEEP.equalsIgnoreCase(choice) && ctrl.pool() >= cost) {
                                    if (cost > 0) {
                                        StandardGameActions.payPool(game, ctrl, cost);
                                    }
                                } else {
                                    StandardGameActions.burnPermanentToAshHeap(game, perm);
                                }
                                game.reconcile();
                            });
                    openNextRepayOrBurnPrompt(game, promptId);
                })
                .build();
    }

    static void enqueueRepayOrBurnTargets(Game game, List<View> permanents, String promptId) {
        if (permanents == null || permanents.isEmpty()) {
            return;
        }
        List<UUID> promptable = new ArrayList<>();
        for (View perm : permanents) {
            if (perm == null || !perm.isInPlay()) {
                continue;
            }
            UUID ctrlId = perm.controllerId();
            if (ctrlId == null || !game.hasView(ctrlId) || game.view().player(ctrlId).isOusted()) {
                StandardGameActions.burnPermanentToAshHeap(game, perm);
                continue;
            }
            PlayerView ctrl = game.view().player(ctrlId);
            int cost = parsePoolCost(perm);
            if (ctrl.pool() < cost) {
                StandardGameActions.burnPermanentToAshHeap(game, perm);
            } else {
                promptable.add(perm.id());
            }
        }
        if (promptable.isEmpty()) {
            game.reconcile();
            return;
        }
        List<UUID> queue = new ArrayList<>(parseUuidCsv(
                game.view().optionalString(Attributes.REPAY_KEEP_QUEUE).orElse("")));
        for (UUID id : promptable) {
            if (!queue.contains(id)) {
                queue.add(id);
            }
        }
        game.view().set(Attributes.REPAY_KEEP_QUEUE, encodeUuidCsv(queue));
        if (game.view().currentGameAction().isEmpty()) {
            openNextRepayOrBurnPrompt(game, promptId);
        }
    }

    private static void openNextRepayOrBurnPrompt(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(parseUuidCsv(
                game.view().optionalString(Attributes.REPAY_KEEP_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID nextId = queue.removeFirst();
            game.view().set(Attributes.REPAY_KEEP_QUEUE, queue.isEmpty() ? null : encodeUuidCsv(queue));
            if (!game.hasView(nextId)) {
                continue;
            }
            View perm = game.getView(nextId);
            if (!perm.isInPlay()) {
                continue;
            }
            UUID ctrlId = perm.controllerId();
            if (ctrlId == null || !game.hasView(ctrlId) || game.view().player(ctrlId).isOusted()) {
                StandardGameActions.burnPermanentToAshHeap(game, perm);
                continue;
            }
            PlayerView ctrl = game.view().player(ctrlId);
            int cost = parsePoolCost(perm);
            if (ctrl.pool() < cost) {
                StandardGameActions.burnPermanentToAshHeap(game, perm);
                continue;
            }
            StandardGameActions.openFollowUpPrompt(
                    game,
                    promptId,
                    ctrlId,
                    ctrlId,
                    null,
                    Map.of(Attributes.TARGET_CARD, perm.id().toString()));
            return;
        }
        game.view().set(Attributes.REPAY_KEEP_QUEUE, (String) null);
    }
}
