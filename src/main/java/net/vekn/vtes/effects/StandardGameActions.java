package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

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

    private StandardGameActions() {
    }

    private static boolean isCryptSubject(View subject) {
        if (subject == null) {
            return false;
        }
        return subject.optionalCard()
                .map(Card::isCrypt)
                .orElse(subject.type() == EntityType.UNCONTROLLED || subject.type() == EntityType.MINION);
    }

    private static boolean isVampireSubject(View subject) {
        if (subject == null) {
            return false;
        }
        return subject.optionalCard()
                .map(Card::isVampire)
                .orElse(subject.type() == EntityType.MINION);
    }

    private static boolean isReadyUnlockedMinionInMinionPhase(Game game, View subject) {
        if (game == null || game.view().phase() != Phase.MINION) {
            return false;
        }
        return subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && !subject.optionalBoolean(Attributes.LOCKED, false);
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
                .assignable((game, subject) -> subject != null && subject.type() == EntityType.PLAYER)
                .usable((game, subject) -> subject != null && subject.type() == EntityType.PLAYER)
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
                .assignable((game, subject) -> isCryptSubject(subject))
                .usable((game, subject) -> {
                    if (game == null || game.view().phase() != Phase.INFLUENCE) {
                        return false;
                    }
                    if (subject == null || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                        return false;
                    }
                    PlayerView player = subject.controller().as(PlayerView.class);
                    return player.transfers() >= 1 && player.pool() >= 1;
                })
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
                .assignable((game, subject) -> isCryptSubject(subject))
                .usable((game, subject) -> {
                    if (game == null || game.view().phase() != Phase.INFLUENCE) {
                        return false;
                    }
                    if (subject == null || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                        return false;
                    }
                    PlayerView player = subject.controller().as(PlayerView.class);
                    int currentBlood = subject.optionalInteger(Attributes.BLOOD, 0);
                    return player.transfers() >= 2 && currentBlood >= 1;
                })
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
                .assignable((game, subject) -> isCryptSubject(subject))
                .usable((game, subject) -> {
                    if (game == null || game.view().phase() != Phase.INFLUENCE) {
                        return false;
                    }
                    if (subject == null || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                        return false;
                    }
                    int blood = subject.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = subject.optionalInteger(Attributes.CAPACITY, 0);
                    return capacity > 0 && blood >= capacity;
                })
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
                .assignable((game, subject) -> isCryptSubject(subject))
                .usable(StandardGameActions::isReadyUnlockedMinionInMinionPhase)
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
                .assignable((game, subject) -> isVampireSubject(subject))
                .usable(StandardGameActions::isReadyUnlockedMinionInMinionPhase)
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
                .assignable((game, subject) -> isVampireSubject(subject))
                .usable(StandardGameActions::isReadyUnlockedMinionInMinionPhase)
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
                .assignable((game, subject) -> isVampireSubject(subject))
                .usable(StandardGameActions::isReadyUnlockedMinionInMinionPhase)
                .build();
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return new GameActionDefinitionsRepository(List.of(
                drawCard(),
                influenceTo(),
                influenceFrom(),
                influenceOut(),
                bleed(),
                hunt(),
                rescue(),
                diablerie()));
    }
}
