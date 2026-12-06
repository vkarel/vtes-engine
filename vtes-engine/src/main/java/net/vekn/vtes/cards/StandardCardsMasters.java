package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Master library cards.
 */
final class StandardCardsMasters {

        private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
                        StandardCardsMastersPart1::register,
                        StandardCardsMastersPart2::register,
                        StandardCardsMastersPart3::register);

        private StandardCardsMasters() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                StandardCards.runRegistrars(cards, PARTS);
        }

        static int smilingJackPaidThisTurn(View provider) {
                int paid = 0;
                while (provider.isUsedThisTurn("paid_" + (paid + 1))) {
                        paid++;
                }
                return paid;
        }

        static void lockAndTickDreamsOfTheSphinx(Game game, View card) {
                card.set(Attributes.LOCKED, true);
                int counters = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                if (counters >= 3) {
                        card.set(Attributes.COUNTERS, counters);
                        card.burn(Region.ASH_HEAP);
                } else {
                        card.set(Attributes.COUNTERS, counters);
                }
        }

        static List<UUID> oldestReadyBrujahIds(Game game, UUID controllerId) {
                if (game == null || controllerId == null) {
                        return List.of();
                }
                List<View> readyBrujah = game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(game, v) && hasClan("Brujah").test(game, v))
                                .toList();
                int maxCap = readyBrujah.stream()
                                .mapToInt(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                .max()
                                .orElse(Integer.MIN_VALUE);
                return readyBrujah.stream()
                                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() == maxCap)
                                .map(View::id)
                                .toList();
        }

        static void armBlackThroneForContract(Game game, View contract) {
                if (game == null || contract == null || !contract.isInPlay() || contract.isContested()) {
                        return;
                }
                UUID hunterId = contract.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER).orElse(null);
                if (hunterId == null) {
                        return;
                }
                game.views()
                                .filter(v -> hunterId.equals(v.id()))
                                .filter(v -> isVampire().test(game, v) && hasClan("Banu Haqim").test(game, v))
                                .findFirst()
                                .ifPresent(hunter -> {
                                        UUID hunterCtrlId = hunter.optionalId(Attributes.CONTROLLER).orElse(null);
                                        if (hunterCtrlId == null) {
                                                return;
                                        }
                                        game.views()
                                                        .filter(v -> v.isInPlay()
                                                                        && !v.isContested()
                                                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                                                        && "100172".equals(v.optionalString(
                                                                                        Attributes.CARD_ID)
                                                                                        .orElse(null))
                                                                        && hunterCtrlId.equals(v.optionalId(
                                                                                        Attributes.CONTROLLER)
                                                                                        .orElse(null)))
                                                        .forEach(throne -> throne.set(
                                                                        Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                        true));
                                });
        }

        static boolean isControlledReadyBanuHaqim(Game game, View view, UUID controllerId) {
                return view != null
                                && controllerId != null
                                && view.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !view.isContested()
                                && controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, view)
                                && hasClan("Banu Haqim").test(game, view);
        }

        static boolean referendumChoosesControlledReadyBanuHaqim(
                        Game game, ReferendumView ref, UUID controllerId) {
                if (game == null || ref == null || controllerId == null) {
                        return false;
                }
                for (String argName : ref.argumentNames()) {
                        String raw = ref.argument(argName).orElse("");
                        if (raw.isBlank()) {
                                continue;
                        }
                        for (String token : raw.split(",")) {
                                String cleaned = token.trim();
                                int colon = cleaned.indexOf(':');
                                if (colon > 0) {
                                        cleaned = cleaned.substring(0, colon).trim();
                                }
                                if (cleaned.isEmpty()) {
                                        continue;
                                }
                                try {
                                        UUID candidateId = UUID.fromString(cleaned);
                                        boolean matches = game.views()
                                                        .filter(v -> candidateId.equals(v.id()))
                                                        .anyMatch(v -> isControlledReadyBanuHaqim(
                                                                        game, v, controllerId));
                                        if (matches) {
                                                return true;
                                        }
                                } catch (IllegalArgumentException ignored) {
                                        // Non-UUID term token
                                }
                        }
                }
                return false;
        }

        static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
