package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isCrypt;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Factory and registry of standard game actions defined by the VTES rules engine.
 */
public final class StandardGameActions {
    /**
     * Standard game action identifier for drawing a card from the library.
     */
    public static final String DRAW_CARD = "standard_draw_card";

    /**
     * Standard game action identifier for transferring pool to a vampire in the uncontrolled region.
     */
    public static final String INFLUENCE_TO = "standard_influence_to";

    /**
     * Standard game action identifier for transferring blood from a vampire in the uncontrolled region to pool.
     */
    public static final String INFLUENCE_FROM = "standard_influence_from";

    /**
     * Standard game action identifier for moving an uncontrolled vampire to the ready region
     * once its blood counters meet or exceed its capacity.
     */
    public static final String INFLUENCE_OUT = "standard_influence_out";

    /**
     * Standard game action identifier for bleeding a Methuselah with a ready crypt minion.
     */
    public static final String BLEED = "standard_bleed";

    /**
     * Standard game action identifier for hunting to gain 1 blood with a ready vampire.
     */
    public static final String HUNT = "standard_hunt";

    /**
     * Standard game action identifier for rescuing a vampire from torpor.
     */
    public static final String RESCUE = "standard_rescue";

    /**
     * Standard game action identifier for committing diablerie on a vampire in torpor.
     */
    public static final String DIABLERIE = "standard_diablerie";

    private static final BiPredicate<Game, View> READY_MINION_ACTION = allOf(
            inPhase(Phase.MINION),
            isReadyAndUnlocked());

    private StandardGameActions() {
    }

    private static BiPredicate<Game, View> hasTransfers(int minTransfers) {
        return (game, subject) -> subject != null
                && subject.optionalId(Attributes.CONTROLLER).isPresent()
                && subject.controller().as(PlayerView.class).transfers() >= minTransfers;
    }

    /**
     * Creates the definition for the standard draw card game action.
     *
     * @return the {@link GameActionDefinition} for drawing a card
     */
    public static GameActionDefinition drawCard() {
        return GameActionDefinitionBuilder.create(DRAW_CARD)
                .name("Draw Card")
                .use()
                .assignable(isPlayer())
                .usable(isPlayer())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence to action, moving pool from
     * the player to an uncontrolled vampire at the cost of 1 transfer per pool.
     *
     * @return the {@link GameActionDefinition} for influence to
     */
    public static GameActionDefinition influenceTo() {
        return GameActionDefinitionBuilder.create(INFLUENCE_TO)
                .name("Influence To")
                .use()
                .argumentValidator(Attributes.AMOUNT, (actionView, valueStr) -> {
                    Optional<Integer> optAmount = Conversions.optionalInteger(valueStr);
                    if (optAmount.isEmpty() || optAmount.get() <= 0) {
                        return false;
                    }
                    int amount = optAmount.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int transfersCost = amount;
                    return player.transfers() >= transfersCost && player.pool() >= amount;
                })
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        inRegion(Region.UNCONTROLLED),
                        canPayPool(1),
                        hasTransfers(1)))
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> new EntityException(game.id(), actionView.id(), "Subject is missing for influenceTo action"));
                    if (card.region() != Region.UNCONTROLLED) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be in the uncontrolled region: " + card.id());
                    }
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!card.controllerId().equals(player.id())) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be controlled by acting player: " + card.id());
                    }
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount;
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    player.set(Attributes.POOL, player.pool() - amount);
                    card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + amount);
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence from action, moving blood from
     * an uncontrolled vampire to player pool at the cost of 2 transfers per blood.
     *
     * @return the {@link GameActionDefinition} for influence from
     */
    public static GameActionDefinition influenceFrom() {
        return GameActionDefinitionBuilder.create(INFLUENCE_FROM)
                .name("Influence From")
                .use()
                .argumentValidator(Attributes.AMOUNT, (actionView, valueStr) -> {
                    Optional<Integer> optAmount = Conversions.optionalInteger(valueStr);
                    if (optAmount.isEmpty() || optAmount.get() <= 0) {
                        return false;
                    }
                    int amount = optAmount.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int transfersCost = amount * 2;
                    if (player.transfers() < transfersCost) {
                        return false;
                    }
                    View card = actionView.subject().orElse(null);
                    if (card == null) {
                        return false;
                    }
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    return currentBlood >= amount;
                })
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        inRegion(Region.UNCONTROLLED),
                        canPayBlood(1),
                        hasTransfers(2)))
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> new EntityException(game.id(), actionView.id(), "Subject is missing for influenceFrom action"));
                    if (card.region() != Region.UNCONTROLLED) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be in the uncontrolled region: " + card.id());
                    }
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!card.controllerId().equals(player.id())) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be controlled by acting player: " + card.id());
                    }
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount * 2;
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    player.set(Attributes.POOL, player.pool() + amount);
                    card.set(Attributes.BLOOD, currentBlood - amount);
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence out game action, moving an uncontrolled vampire
     * whose blood counters meet or exceed its capacity into the ready region.
     *
     * @return the {@link GameActionDefinition} for influence out
     */
    public static GameActionDefinition influenceOut() {
        return GameActionDefinitionBuilder.create(INFLUENCE_OUT)
                .name("Influence Out")
                .use()
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> {
                            int capacity = subject.optionalInteger(Attributes.CAPACITY, 0);
                            return capacity > 0 && canPayBlood(capacity).test(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> new EntityException(game.id(), actionView.id(), "Subject is missing for influenceOut action"));
                    if (card.region() != Region.UNCONTROLLED) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be in the uncontrolled region: " + card.id());
                    }
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!card.controllerId().equals(player.id())) {
                        throw new EntityException(game.id(), card.id(), "Subject card must be controlled by acting player: " + card.id());
                    }
                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = card.optionalInteger(Attributes.CAPACITY, 0);
                    if (capacity <= 0 || blood < capacity) {
                        throw new EntityException(game.id(), card.id(),
                                "Insufficient blood for influenceOut: blood=" + blood + ", capacity=" + capacity);
                    }
                    card.moveTo(Region.READY);
                    player.reconcile();
                })
                .build();
    }

    /**
     * Creates the definition for the standard bleed action performed by a crypt minion.
     *
     * @return the {@link GameActionDefinition} for bleeding
     */
    public static GameActionDefinition bleed() {
        return GameActionDefinitionBuilder.create(BLEED)
                .name("Bleed")
                .action()
                .assignable(isCrypt())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard hunt action performed by a vampire.
     *
     * @return the {@link GameActionDefinition} for hunting
     */
    public static GameActionDefinition hunt() {
        return GameActionDefinitionBuilder.create(HUNT)
                .name("Hunt")
                .action()
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard rescue action performed by a vampire.
     *
     * @return the {@link GameActionDefinition} for rescuing a vampire from torpor
     */
    public static GameActionDefinition rescue() {
        return GameActionDefinitionBuilder.create(RESCUE)
                .name("Rescue")
                .action()
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard diablerie action performed by a vampire.
     *
     * @return the {@link GameActionDefinition} for committing diablerie
     */
    public static GameActionDefinition diablerie() {
        return GameActionDefinitionBuilder.create(DIABLERIE)
                .name("Diablerie")
                .action()
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions
     * and all game actions defined on standard cards.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return create(StandardCards.create());
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions
     * and all game actions defined by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are included, must not be null
     * @return the initialized game actions repository
     */
    public static GameActionDefinitions create(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<GameActionDefinition> definitions = new ArrayList<>(List.of(
                drawCard(),
                influenceTo(),
                influenceFrom(),
                influenceOut(),
                bleed(),
                hunt(),
                rescue(),
                diablerie()));
        definitions.addAll(cards.gameActionDefinitions());
        return new GameActionDefinitionsRepository(definitions);
    }
}
