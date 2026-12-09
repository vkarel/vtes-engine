package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable card-builder factories for families of structurally identical Political Action cards
 * (such as {@code <Clan> Justicar}, {@code Praxis Seizure: <City>}, and {@code Crusade: <City>}).
 */
public final class PoliticalCardFactories {

    private static final String POLITICAL_ACTION_TYPE = "Political Action";
    private static final Set<String> LUCITA_CARD_IDS = Set.of("200874", "200875");

    private PoliticalCardFactories() {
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

    /**
     * Builds {@code Crusade: Aragon}: grants {@link Title#ARCHBISHOP} of Aragon to the acting
     * Sabbat vampire, or to {@code Lucita} instead if she is in play and Sabbat.
     *
     * @param id KRCG card identifier ({@code "100452"}), must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crusadeAragon(String id) {
        return crusadeBase(id, "Aragon", null, true);
    }

    private static CardBuilder praxisSeizureBase(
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

    private static CardBuilder crusadeBase(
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

    private static View resolveSourceCard(Game game, ReferendumView ref) {
        return ref.action()
                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD))
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
    }

    private static void attachCityTitleCard(Game game, View recipient, View card) {
        card.moveTo(Region.IN_PLAY);
        recipient.attachView(card);
        game.reconcile();
        game.checkTitleContest(recipient);
    }

    private static Optional<View> findSabbatLucitaInPlay(Game game) {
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
}
