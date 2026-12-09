package net.vekn.vtes.effects;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Phase, card-play, replacement, burning, hunt, torpor-rescue, and diablerie special-text rules delegated from {@link VampireSpecialRules}.
 */
final class VampireLifecycleRules {

    static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

    private static final Set<String> ARNULF_FORBIDDEN_DISCIPLINES = Set.of(
            Disciplines.DEMENTATION,
            Disciplines.DOMINATE,
            Disciplines.NECROMANCY,
            Disciplines.PRESENCE);

    private VampireLifecycleRules() {
    }

    // =========================================================================
    // Event & State-Check Hooks (GameEventHandler)
    // =========================================================================

    /**
     * Tests whether {@code card} is treated as a trifle by a ready uncontested vampire in play
     * ({@code Reiner Stoschka}: master discipline cards can be played as trifles).
     *
     * @param game     current game instance
     * @param playerId Methuselah playing the card
     * @param card     master card definition
     * @return {@code true} if treated as a trifle
     */
    static boolean isCardTreatedAsTrifle(Game game, UUID playerId, Card card) {
        if (game == null || card == null) {
            return false;
        }
        // Reiner Stoschka (201177): while ready, master discipline cards can be played as trifles
        if ("Master".equalsIgnoreCase(card.get(Card.TYPE))
                && Boolean.parseBoolean(card.get(Attributes.DISCIPLINE_CARD))) {
            return game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && "201177".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }
        return false;
    }

    /**
     * Computes the effective replacement draw cap for {@code player}, delegating to the unified
     * {@link PlayerView#effectiveHandSize()} (which includes {@code Nedal, The Careless} and
     * {@code Hagar Stone} temporary hand-size reductions).
     *
     * @param game   current game instance
     * @param player Methuselah drawing to hand size
     * @return effective hand-size target for automatic card replacement
     */
    static int effectiveReplacementHandSize(Game game, PlayerView player) {
        if (player == null) {
            return 0;
        }
        return player.effectiveHandSize();
    }

    // =========================================================================
    // Player & Card Requirement Hooks (PlayerView, CardRequirements)
    // =========================================================================

    /**
     * Returns passive hand-size bonuses granted to {@code playerId} by ready uncontested vampires.
     *
     * @param game     current game instance
     * @param playerId Methuselah entity UUID
     * @return passive vampire hand-size bonus
     */
    static int passiveHandSizeBonus(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        int bonus = 0;
        // Beckett (ADV) (200184): while ready, +X hand size where X = number of Gehenna cards in play
        boolean beckettAdvReady = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "200184".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (beckettAdvReady) {
            bonus += (int) game.views()
                    .filter(View::isInPlay)
                    .filter(v -> !v.isContested())
                    .filter(v -> v.optionalCard().map(Card::isGehenna).orElse(false))
                    .count();
        }
        // Aristotle de Laurent (200137): while ready, each Methuselah gets +1 hand size
        bonus += (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200137".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        // Nahir (201030): +1 hand size for each research counter on her (even in torpor)
        bonus += game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "201030".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .mapToInt(v -> v.optionalInteger(VampireWave10FFactories.NAHIR_RESEARCH_COUNTERS, 0))
                .sum();
        // High Priest Angra Mainyu (200597): while ready, controller's prey gets -1 hand size
        PlayerView targetPlayer = game.view().player(playerId);
        PlayerView predator = targetPlayer != null ? targetPlayer.predator() : null;
        if (predator != null && !predator.isOusted() && !predator.id().equals(playerId)) {
            bonus -= (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> predator.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200597".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Jan Pieterzoon (200669): while ready, every Methuselah's hand size is reduced by 1
        bonus -= (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200669".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        // Kanimana Belghazi (200751): while ready, controller's hand size is +X (X = research counters on her)
        bonus += game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200751".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .mapToInt(v -> v.optionalInteger(VampireWave11EFactories.KANIMANA_RESEARCH_COUNTERS, 0))
                .sum();
        // Babalawo Alafin (200158): -1 hand size on each other Methuselah until their next unlock phase
        PlayerView alafinTarget = game.view().player(playerId);
        if (alafinTarget != null) {
            bonus -= alafinTarget.optionalInteger(VampireWave13CFactories.ALAFIN_HAND_PENALTY, 0);
        }
        return bonus;
    }

    /**
     * Tests whether {@code subject} is forbidden by its vampire text from using cards requiring
     * {@code disciplineKey}.
     *
     * @param game          current game instance, may be null
     * @param subject       minion view, may be null
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @return {@code true} if {@code subject} cannot use cards requiring {@code disciplineKey}
     */
    static boolean isDisciplineUsageForbidden(Game game, View subject, String disciplineKey) {
        if (subject == null || disciplineKey == null || subject.isContested()) {
            return false;
        }
        String id = subject.optionalString(Attributes.CARD_ID).orElse(null);
        // True Brujah Celerity restriction: Al-Muntaquim (200037), Al-Muntathir (200038), Krassimir (200793), Lydia (200891), Mikael Birkholm (200988), Nu (201067), Shalmath (201274), Synesios (201331)
        if (Disciplines.CELERITY.equals(disciplineKey)
                && ("200037".equals(id) || "200038".equals(id) || "200793".equals(id) || "200891".equals(id)
                        || "200988".equals(id) || "201067".equals(id) || "201274".equals(id) || "201331".equals(id))) {
            return true;
        }
        // Arnulf Jormungandrsson (200140): acting minion cannot play action modifiers requiring dem/dom/nec/pre
        if (game != null
                && ARNULF_FORBIDDEN_DISCIPLINES.contains(disciplineKey)
                && game.view().currentCombat().isEmpty()) {
            ActionView currentAction = game.view().currentAction().orElse(null);
            if (currentAction != null
                    && currentAction.optionalBoolean(VampireWave9FFactories.ARNULF_BLOCKED_ACTION, false)
                    && subject.id().equals(currentAction.actingMinionId())) {
                return true;
            }
        }
        // Ferox, The Rock Lord (ADV) (200465): opposing combatant cannot play cards requiring [nec] or [tha]
        if (game != null
                && (Disciplines.NECROMANCY.equals(disciplineKey)
                        || Disciplines.BLOOD_SORCERY.equals(disciplineKey))) {
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat != null && combat.isCombatant(subject.id())) {
                UUID oppId = combat.opposingMinionId(subject.id());
                if (oppId != null && game.hasView(oppId)) {
                    View opp = game.getView(oppId);
                    if (!opp.isContested()
                            && "200465".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // =========================================================================
    // Minion Lifecycle Hooks (StandardMinionLifecycleActions)
    // =========================================================================

    /**
     * Fires vampire hooks after {@code actor} gains {@code amount} blood from a hunt.
     *
     * @param game   current game instance
     * @param action hunt action view
     * @param actor  hunting minion view
     * @param amount blood gained from the hunt
     */
    static void onHuntBloodGained(Game game, ActionView action, View actor, int amount) {
        if (actor == null || amount <= 0 || actor.isContested()) {
            return;
        }
        // Azrael (200156): may move 1 of the blood he gained from a hunt to another controlled vampire
        if ("200156".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            actor.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, true);
        }
        // The Ankou (200101): if any vampire successfully hunts while ready and unlocked, can burn it this turn
        if (game != null && CardRequirements.isVampire().test(game, actor)) {
            String hunterId = actor.id().toString();
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                    .filter(v -> "200101".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> !v.id().equals(actor.id()))
                    .forEach(ankou -> {
                        String cur = ankou.optionalString(VampireWave9EFactories.ANKOU_HUNTED_TARGETS).orElse("");
                        if (!cur.contains(hunterId)) {
                            ankou.set(VampireWave9EFactories.ANKOU_HUNTED_TARGETS,
                                    cur.isEmpty() ? hunterId : cur + "," + hunterId);
                        }
                    });
        }
    }

    /**
     * Tests whether {@code actor}'s controller controls a ready uncontested {@code Brunhilde (ADV)}
     * ({@code 200224}), reducing the Go Anarch blood cost to 0.
     *
     * @param game  current game instance
     * @param actor vampire considering or performing Go Anarch
     * @return {@code true} if Go Anarch costs 0 blood for {@code actor}
     */
    static boolean hasFreeGoAnarch(Game game, View actor) {
        if (game == null || actor == null) {
            return false;
        }
        UUID ctrlId = actor.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return false;
        }
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    // =========================================================================
    // Turn-Phase Hooks (StandardTriggers)
    // =========================================================================

    /**
     * Fires vampire checks at the start of {@code activePlayer}'s unlock phase, immediately before
     * locked permanents unlock.
     *
     * @param game         current game instance
     * @param activePlayer active Methuselah view
     */
    static void onUnlockPhaseBeforeUnlock(Game game, PlayerView activePlayer) {
        if (game == null || activePlayer == null) {
            return;
        }
        // Nedal, The Careless (201040): replace delayed combat cards at start of controller's unlock phase
        if (activePlayer.optionalInteger(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, 0) > 0) {
            activePlayer.set(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, (String) null);
            GameEventHandler.enqueueDrawToHandSize(game, activePlayer.id());
        }
    }

    /**
     * Computes additional pool cost imposed on {@code contestedView}'s controller when paying to
     * avoid yielding a contested unique permanent ({@code Democritus} {@code 200335}: while ready,
     * any Methuselah contesting a card with Democritus's controller burns 1 extra pool).
     *
     * @param game          current game instance
     * @param contestedView contested permanent view being paid for
     * @return extra pool cost (non-negative)
     */
    static int extraPermanentContestPoolCost(Game game, View contestedView) {
        if (game == null || contestedView == null) {
            return 0;
        }
        String cardId = contestedView.optionalString(Attributes.CARD_ID).orElse(null);
        UUID payerId = contestedView.optionalId(Attributes.CONTROLLER).orElse(null);
        if (cardId == null || payerId == null) {
            return 0;
        }
        boolean democritusTax = game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200335".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(v -> v.optionalId(Attributes.CONTROLLER).orElse(null))
                .filter(ctrlId -> ctrlId != null && !ctrlId.equals(payerId))
                .anyMatch(demCtrlId -> game.views()
                        .filter(other -> !other.id().equals(contestedView.id()))
                        .filter(other -> demCtrlId.equals(other.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(other -> cardId.equals(other.optionalString(Attributes.CARD_ID).orElse(null)))
                        .anyMatch(other -> other.isInPlay()
                                || other.isAnyContested()
                                || (other.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && other.optionalCard().map(Card::isAlly).orElse(false))));
        return democritusTax ? 1 : 0;
    }

    /**
     * Computes extra discard-phase actions granted to {@code activePlayer} by ready uncontested
     * vampires.
     *
     * @param game         current game instance
     * @param activePlayer active Methuselah view
     * @return extra discard-phase action count
     */
    static int extraDiscardPhaseActions(Game game, PlayerView activePlayer) {
        if (game == null || activePlayer == null) {
            return 0;
        }
        // Ulugh Beg (201404), Unmada (201410), Christopher Houghton (200275), Cagliostro (200231) & Sreelekha (201687): +1 discard phase action
        return (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> activePlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    String cardId = v.optionalString(Attributes.CARD_ID).orElse(null);
                    return "201404".equals(cardId) || "201410".equals(cardId)
                            || "200275".equals(cardId) || "200231".equals(cardId)
                            || "201687".equals(cardId);
                })
                .count();
    }

    /**
     * Checks whether a vampire as-played rule cancels {@code actionView} immediately before the
     * cancel window opens (e.g. {@code Andrew Stuart} {@code 200086} playing a {@code [tha]} card
     * while the top library card also requires {@code [tha]}).
     *
     * @param game       current game instance
     * @param actionView game action about to enter the cancel window
     * @return {@code true} if the action was cancelled immediately
     */
    static boolean checkAsPlayedCancel(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return false;
        }
        View subject = actionView.subject().orElse(null);
        View provider = actionView.provider().orElse(null);
        if (subject == null || provider == null || subject.id().equals(provider.id())
                || subject.isContested()
                || !"200086".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        Card playedCard = provider.optionalCard().orElse(null);
        if (playedCard == null) {
            return false;
        }
        List<String> requiredDiscs = actionView.definition().requiredDisciplines();
        boolean requiresTha = requiredDiscs.stream().anyMatch("tha"::equalsIgnoreCase)
                || (requiredDiscs.isEmpty()
                        && playedCard.get(Disciplines.BLOOD_SORCERY) != null
                        && !playedCard.get(Disciplines.BLOOD_SORCERY).isBlank());
        if (!requiresTha) {
            return false;
        }
        PlayerView ctrl = game.view().player(actionView.controllerId());
        if (ctrl == null || ctrl.library().isEmpty()) {
            return false;
        }
        CardView top = ctrl.library().stream()
                .min(java.util.Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                .orElse(ctrl.library().getFirst());
        Card topCard = top.optionalCard().orElse(null);
        if (topCard == null) {
            return false;
        }
        subject.set(VampireWave13CFactories.ANDREW_LAST_REVEALED_CARD, topCard.id());
        if (topCard.get(Disciplines.BLOOD_SORCERY) != null && !topCard.get(Disciplines.BLOOD_SORCERY).isBlank()) {
            if (subject.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(subject, 1);
            }
            actionView.cancel();
            return true;
        }
        return false;
    }

    /**
     * Clears end-of-turn temporary vampire state flags and restores temporary EOT hand-size bonuses.
     *
     * @param game current game instance
     */
    static void onDiscardPhaseEndCleanup(Game game) {
        if (game == null) {
            return;
        }
        if (game.view().players() != null) {
            for (PlayerView pv : game.view().players()) {
                int tempHs = pv.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0);
                if (tempHs > 0) {
                    pv.set(Attributes.TEMP_HAND_SIZE_EOT, (String) null);
                    pv.set(Attributes.HAND_SIZE, Math.max(1, pv.optionalInteger(Attributes.HAND_SIZE, 7) - tempHs));
                }
            }
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId != null) {
            // Ayelea, The Manipulator (200152): return stolen Tremere antitribu at the end of stealer's next turn
            game.views()
                    .filter(v -> activePlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> v.optionalInteger(VampireWave11FFactories.AYELEA_RETURN_TURNS, 0) > 0)
                    .toList()
                    .forEach(stolen -> {
                        int rem = stolen.optionalInteger(VampireWave11FFactories.AYELEA_RETURN_TURNS, 0) - 1;
                        if (rem <= 0) {
                            stolen.optionalId(VampireWave11FFactories.AYELEA_ORIGINAL_CONTROLLER)
                                    .ifPresent(orig -> stolen.set(Attributes.CONTROLLER, orig));
                            stolen.set(VampireWave11FFactories.AYELEA_ORIGINAL_CONTROLLER, (UUID) null);
                            stolen.set(VampireWave11FFactories.AYELEA_RETURN_TURNS, (String) null);
                        } else {
                            stolen.set(VampireWave11FFactories.AYELEA_RETURN_TURNS, rem);
                        }
                    });
        }
    }
}
