package net.vekn.vtes.cards.library.political;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Shared templates, predicates, and helpers for Political library cards.
 */
public final class PoliticalCardHelpers {

    private PoliticalCardHelpers() {
    }

static final String INQUISITOR_TRAIT = "inquisitor";

static final Set<String> LUCITA_CARD_IDS = Set.of("200874", "200875");

static final String PLAYED_ONCE_PREFIX = "playedOnce:";

static final String POLITICAL_ACTION_TYPE = "Political Action";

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

static void attachCityTitleCard(Game game, View recipient, View card) {
        card.moveTo(Region.IN_PLAY);
        recipient.attachView(card);
        game.reconcile();
        game.checkTitleContest(recipient);
    }

static GameActionDefinitionBuilder burnCardReferendumAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.POLITICAL)
                        .baseStealth(1)
                        .directed(false)
                        .referendumDefinitionId(actionId + ":ref"))
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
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
                            ref.addPlayerBonusVotes(ref.callingPlayerId(), counters);
                        }
                    }));
        }
        return b.build();
    }

static int capacityOf(View v) {
        return v.integerValue(Attributes.CAPACITY, 0).value();
    }

static CardBuilder clanAcceptanceToCamarilla(String id, String name, String clan) {
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    game.views()
                                            .filter(v -> anyOf(isReady(), isInTorpor()).test(game, v)
                                                    && vampireOfClan(clan).test(game, v))
                                            .toList()
                                            .forEach(v -> v.set(Attributes.SECT, Sect.CAMARILLA));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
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
                .type(POLITICAL_ACTION_TYPE)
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
                    if (unlockClan != null && hasClan(unlockClan).test(game, acting)) {
                        acting.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                    }
                });
        return CardBuilder.create(id)
                .name("Crusade: " + city)
                .type(POLITICAL_ACTION_TYPE)
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.ARCHBISHOP)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(refBuilder)
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())));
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
        if (amount <= 0 || minion == null) {
            return;
        }
        if (isAlly().test(game, minion)) {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - amount;
            if (life <= 0) {
                minion.burn(Region.ASH_HEAP);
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
                minion.set(Attributes.LOCKED, true);
                minion.moveTo(Region.TORPOR);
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
        return (game, s) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && filter.test(game, v));
    }

static BiPredicate<Game, View> isInquisitor() {
        return (game, v) -> v != null && (v.optionalBoolean(INQUISITOR_TRAIT, false)
                || v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && SABBAT_INQUISITOR_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

static List<UUID> matchingViews(Game game, BiPredicate<Game, View> filter) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested() && filter.test(game, v))
                .sorted(Comparator.comparing(v -> v.id().toString()))
                .map(View::id)
                .toList();
    }

static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new java.util.ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                result.add(UUID.fromString(part.trim()));
            }
        }
        return result;
    }

static List<UUID> parseUuidCsv_Wave22(String raw) {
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
                .type(POLITICAL_ACTION_TYPE)
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.PRINCE)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(refBuilder)
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())));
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
        return praxisSeizureBase(id, city, null, null)
                .attributeEffect(
                        Attributes.CAPACITY,
                        1,
                        host -> host != null && hasClan(bonusClan).test(host.game(), host));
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
        return praxisSeizureBase(id, city, clan, (game, acting) -> {
            if (!hasClan(clan).test(game, acting)) {
                game.views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> isVampire().test(game, v) && hasClan(clan).test(game, v))
                        .forEach(v -> v.set(Attributes.LOCKED, true));
            }
        });
    }

static GameActionDefinitionBuilder.ProviderPredicate providerAttachedToMinion() {
        return (game, provider, subject) -> provider != null && provider.isInPlay()
                && !provider.isContested()
                && subject != null
                && Objects.equals(provider.attachedToId().orElse(null), subject.id());
    }

static void putReferendumCardInPlayOnHost(Game game, ReferendumView ref, View host) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.set(Attributes.CONTROLLER, host.controllerId());
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            card.syncProvidedGameActions();
            game.checkContest(card);
            game.reconcile();
        });
    }

static void putReferendumCardInPlayOnPlayer(Game game, ReferendumView ref, PlayerView targetPlayer) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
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
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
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
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder().resolvePassed(resolvePassed))
                        .assignable(assignable)
                        .usable(usable));
    }

static void stripTitle(Game game, View vampire) {
        vampire.set(Attributes.TITLE, "");
        vampire.set(Attributes.CONTESTED_TITLE, (String) null);
        vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.attributeEffects().stream()
                                .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        game.reconcile();
    }
}
