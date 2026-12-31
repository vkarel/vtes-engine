package net.vekn.vtes.cards.library;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared miscellaneous helper methods and constants used by library card registrations
 * in {@code net.vekn.vtes.cards.library}.
 */
public final class LibraryMiscHelpers {

    private static final Set<String> REACT_WITH_CONVICTION_DISCIPLINES = Set.of(
            Disciplines.CHIMERSTRY,
            Disciplines.DEMENTATION,
            Disciplines.DOMINATE,
            Disciplines.PRESENCE,
            Disciplines.SERPENTIS);

    private LibraryMiscHelpers() {
    }

    public static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }

    public static int printedLife(View ally) {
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

    public static CardBuilder feeStakeCard(String id, String city) {
        return CardBuilder.create(id)
                .name("Fee Stake: " + city)
                .type("Action")
                .subtype("Title")
                .sect(Sect.ANARCH)
                .city(city)
                .attributeEffect(Attributes.TITLE, Title.BARON)
                .attributeEffect(Attributes.CITY, city)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveAttachFeeStakeAction))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(StandardGameActions.feeStakeBurnPoliticalAction(id, city));
    }

    public static GameActionDefinitionBuilder convictionAttachAction(String id, String name) {
        return GameActionDefinitionBuilder.create(id)
                .name(name)
                .use()
                .assignable(isImbued())
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        isReady(),
                        (game, subject) -> subject != null
                                && StandardGameActions.convictionCount(subject)
                                < StandardGameActions.MAX_IMBUED_CONVICTIONS))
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

    public static boolean isReactWithConvictionCancelTarget(Game game, View imbued) {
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

    public static boolean hasMindControlDiscipline(Card card) {
        for (String disc : REACT_WITH_CONVICTION_DISCIPLINES) {
            if (card.get(disc) != null) {
                return true;
            }
        }
        return false;
    }
}
