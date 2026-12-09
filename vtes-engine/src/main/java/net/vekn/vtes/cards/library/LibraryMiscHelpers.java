package net.vekn.vtes.cards.library;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Shared miscellaneous helper methods and constants used by library card registrations
 * in {@code net.vekn.vtes.cards.library}.
 */
final class LibraryMiscHelpers {

    static final Set<String> GRAPPLE_OR_AIM_CARD_IDS = Set.of(
            "102373", "100850", "100959", "101209", "101771",
            "101938", "101939", "101940", "101941", "101942");

    private static final Set<String> REACT_WITH_CONVICTION_DISCIPLINES = Set.of(
            Disciplines.CHIMERSTRY,
            Disciplines.DEMENTATION,
            Disciplines.DOMINATE,
            Disciplines.PRESENCE,
            Disciplines.SERPENTIS);

    private LibraryMiscHelpers() {
    }

    static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }

    static int printedLife(View ally) {
        if (ally == null) {
            return 0;
        }
        return ally.optionalCard().map(c -> {
            String raw = c.get(Card.LIFE);
            if (raw == null || raw.isBlank()) {
                return 0;
            }
            try {
                return Integer.parseInt(raw.trim());
            } catch (NumberFormatException e) {
                return 0;
            }
        }).orElse(0);
    }

    static CardBuilder feeStakeCard(String id, String city) {
        return CardBuilder.create(id)
                .name("Fee Stake: " + city)
                .type("Action")
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.BARON)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveAttachFeeStakeAction))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(StandardGameActions.feeStakeBurnPoliticalAction(id, city));
    }

    static GameActionDefinitionBuilder convictionAttachAction(String id, String name) {
        return GameActionDefinitionBuilder.create(id)
                .name(name)
                .use()
                .assignable(isImbued())
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        isReady()))
                .evaluate((game, av) -> {
                    View host = av.subject().orElse(null);
                    View card = av.provider().orElse(null);
                    if (host == null || card == null) {
                        return;
                    }
                    card.moveTo(Region.IN_PLAY);
                    host.attachView(card);
                    game.reconcile();
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            card.optionalCard().map(Card::name).orElse("Conviction")
                                    + " placed on " + host.optionalCard().map(Card::name).orElse("Imbued"));
                });
    }

    static boolean isReactWithConvictionCancelTarget(Game game, View imbued) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        Card parentCard = parent.provider()
                .flatMap(View::optionalCard)
                .or(() -> parent.subject().flatMap(View::optionalCard))
                .or(() -> parent.definition().cardId().map(game.cards()::byId))
                .orElse(null);
        boolean targetsImbued = parent.optionalId(Attributes.TARGET_MINION).map(imbued.id()::equals).orElse(false)
                || parent.optionalId(Attributes.TARGET).map(imbued.id()::equals).orElse(false);
        if (targetsImbued && parentCard != null && hasMindControlDiscipline(parentCard)
                && (parent.actionType() == GameActionType.ACTION || parent.actionType() == GameActionType.REFERENDUM)) {
            return true;
        }
        if (parent.actionType() == GameActionType.COMBAT && parentCard != null && hasMindControlDiscipline(parentCard)) {
            boolean fromOpponent = game.view().currentCombat()
                    .filter(c -> c.isCombatant(imbued.id()))
                    .map(c -> c.opposingMinionId(imbued.id()))
                    .map(oppId -> parent.subject().map(s -> oppId.equals(s.id())).orElse(false))
                    .orElse(false);
            if (fromOpponent) {
                return true;
            }
        }
        return targetsImbued && parentCard != null
                && parent.definition().name() != null
                && parent.definition().name().toLowerCase(Locale.ROOT).contains("steal");
    }

    static boolean hasMindControlDiscipline(Card card) {
        for (String disc : REACT_WITH_CONVICTION_DISCIPLINES) {
            if (card.get(disc) != null) {
                return true;
            }
        }
        return false;
    }
}
