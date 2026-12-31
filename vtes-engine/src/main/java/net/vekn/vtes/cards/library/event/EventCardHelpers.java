package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

/**
 * Shared helpers, predicates, and cross-card lifecycle hooks for VTES Event cards.
 */
public final class EventCardHelpers {

    /**
     * Condition key for delayed replacement {@code "Do not replace as long as this card is in play"}.
     */
    public static final String COND_WHILE_IN_PLAY = "WHILE_IN_PLAY";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a vampire commits diablerie"}.
     */
    public static final String COND_DIABLERIE = "DIABLERIE";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a vampire moves from torpor to the ready region"}.
     */
    public static final String COND_TORPOR_TO_READY = "TORPOR_TO_READY";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a Methuselah is ousted"}.
     */
    public static final String COND_OUST = "OUST";
    /**
     * Condition key for delayed replacement {@code "Do not replace until your prey is ousted"}.
     */
    public static final String COND_PREY_OUST = "PREY_OUST";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a titled vampire goes to torpor"}.
     */
    public static final String COND_TITLED_TO_TORPOR = "TITLED_TO_TORPOR";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a vampire successfully hunts"}.
     */
    public static final String COND_HUNT = "HUNT";
    /**
     * Condition key for delayed replacement {@code "Do not replace until a vampire becomes a liaison"}.
     */
    public static final String COND_LIAISON = "LIAISON";

    /**
     * Card IDs of library action cards that put a vampire or ghoul in play or add blood/counters
     * to an uncontrolled vampire (for {@code Blood Cult Awareness Network} {@code 100198}).
     */
    private static final Set<String> BCAN_AFFECTED_ACTION_CARD_IDS = Set.of(
            "100150", // Belonging Grants Protection
            "100259", // Brutal Influence
            "100279", // The Call
            "100315", // Chain of Command
            "100365", // Clotho's Gift
            "100441", // Creation Rites
            "100552", // Disciple of Lazarus
            "100633", // The Embrace
            "100640", // Enchant Kindred
            "100780", // Founders of the Ebony Kingdom
            "100782", // Fourth Tradition: The Accounting
            "100845", // Govern the Unaligned
            "100926", // Hive Mind
            "100948", // Hunting the Beast
            "101045", // Khabar: Loyalty
            "101513", // Public Trust
            "101623", // Reunion Kamut
            "101698", // Scouting Mission
            "101972", // Thing
            "101973", // Third Tradition: Progeny
            "102024", // The Trick of the Danya
            "102067", // Undue Influence
            "102081", // Unwholesome Bond
            "102165", // Web of Knives Recruit
            "102248"  // Feast of the Soul's Secrets
    );

    /**
     * Card IDs of minion cards whose effects can change the target of a bleed action
     * (for {@code Narrow Minds} {@code 101265}).
     */
    private static final Set<String> BLEED_REDIRECT_CARD_IDS = Set.of(
            "100518", // Deflection
            "101949", // Telepathic Misdirection
            "101260", // My Enemy's Enemy
            "101577", // Redirection
            "100426", // Corridor of Mirrors
            "100860", // Guarded Rubrics? no - 101246 Mirror Image / etc.
            "100929", // Hold the Line
            "101219", // Mind Numb? no - check changesBleedTarget() primarily
            "100501", // Dead Hand
            "102199"  // Wrong and Crosswise
    );

    private EventCardHelpers() {
    }

    /**
     * Returns {@code true} if an active in-play {@code The Fourth Cycle} ({@code 100781}) forbids
     * playing Gehenna events.
     *
     * @param game current game instance
     * @return {@code true} when Gehenna events cannot be played
     */
    public static boolean areGehennaEventsBlocked(Game game) {
        if (game == null) {
            return false;
        }
        return game.activeInPlayViewsWithCardId("100781").findAny().isPresent();
    }

    /**
     * Returns a usability predicate requiring at least {@code minCount} Gehenna events already
     * in play (checked when playing an Event card from hand).
     *
     * @param minCount minimum number of other Gehenna events already in play
     * @return usability predicate
     */
    public static BiPredicate<Game, View> requiresGehennaEventsInPlay(int minCount) {
        return (game, subject) -> game != null
                && StandardGameActions.gehennaEventsInPlayCount(game) >= minCount;
    }

    /**
     * Returns {@code true} if at least one ready uncontested imbued is currently in play.
     *
     * @param game current game instance
     * @return {@code true} when any ready imbued is in play
     */
    public static boolean hasReadyImbuedInPlay(Game game) {
        if (game == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInReadyRegion()
                && !v.isAnyContested()
                && CardRequirements.isImbued().test(game, v));
    }

    /**
     * Releases condition-gated delayed replacements matching {@code conditionKey} for every
     * non-ousted Methuselah and enqueues draw-to-hand-size for each affected player.
     *
     * @param game         current game instance
     * @param conditionKey delayed replacement condition key
     */
    public static void releaseConditionalReplacementForAllPlayers(Game game, String conditionKey) {
        if (game == null || game.view() == null || game.view().players() == null
                || conditionKey == null || conditionKey.isBlank()) {
            return;
        }
        for (PlayerView player : game.view().players()) {
            if (!player.isOusted() && player.releaseDelayedConditionReplacements(conditionKey) > 0) {
                if (player.hand().size() < player.effectiveHandSize() && !player.library().isEmpty()) {
                    game.queue().push(Events.drawToHandsize(player.id()));
                }
            }
        }
    }

    /**
     * Releases condition-gated delayed replacements matching {@code conditionKey} for a single
     * Methuselah and enqueues draw-to-hand-size if needed.
     *
     * @param game         current game instance
     * @param playerId     target Methuselah UUID
     * @param conditionKey delayed replacement condition key
     */
    public static void releaseConditionalReplacementForPlayer(Game game, UUID playerId, String conditionKey) {
        if (game == null || playerId == null || conditionKey == null || conditionKey.isBlank()) {
            return;
        }
        PlayerView player = game.view().player(playerId);
        if (player != null && !player.isOusted() && player.releaseDelayedConditionReplacements(conditionKey) > 0) {
            if (player.hand().size() < player.effectiveHandSize() && !player.library().isEmpty()) {
                game.queue().push(Events.drawToHandsize(player.id()));
            }
        }
    }

    /**
     * Invoked after a Gehenna Event resolves into play:
     * <ul>
     *   <li>Clears {@link Attributes#DIABLERIE_GEHENNA_IMMUNE} on all vampires ({@code The Slow Withering},
     *       {@code Blood Weakens}).</li>
     *   <li>Burns 1 counter from each other in-play {@code Wormwood} ({@code 102194}) and
     *       {@code Fueled by Heart's Blood} ({@code 100796}).</li>
     * </ul>
     *
     * @param game      current game instance
     * @param eventCard newly played Gehenna event view
     */
    public static void onGehennaEventPlayed(Game game, View eventCard) {
        if (game == null || eventCard == null) {
            return;
        }
        // Reset diablerist immunity on all vampires
        game.views()
                .filter(v -> v.optionalBoolean(Attributes.DIABLERIE_GEHENNA_IMMUNE, false))
                .forEach(v -> v.set(Attributes.DIABLERIE_GEHENNA_IMMUNE, (String) null));

        // Burn 1 counter from each OTHER in-play Wormwood (102194) and Fueled by Heart's Blood (100796)
        boolean wormwoodDecremented = false;
        for (View v : game.views().toList()) {
            if (!v.isActiveInPlay() || v.id().equals(eventCard.id())) {
                continue;
            }
            String cid = v.optionalString(Attributes.CARD_ID).orElse(null);
            if ("102194".equals(cid) || "100796".equals(cid)) {
                int current = v.optionalInteger(Attributes.COUNTERS, 0);
                if (current > 0) {
                    v.set(Attributes.COUNTERS, current - 1);
                    if ("102194".equals(cid)) {
                        wormwoodDecremented = true;
                    }
                }
            }
        }
        if (wormwoodDecremented) {
            drainExcessBloodForCapacityCeiling(game);
        }
    }

    /**
     * Drains excess blood above evaluated capacity on all in-play vampires (e.g., when
     * {@code Wormwood} enters play or loses a counter).
     *
     * @param game current game instance
     */
    public static void drainExcessBloodForCapacityCeiling(Game game) {
        if (game == null) {
            return;
        }
        for (View v : game.views().toList()) {
            if ((v.isInReadyRegion() || v.isInTorpor())
                    && CardRequirements.isVampire().test(game, v)) {
                int cap = v.integerValue(Attributes.CAPACITY, 0).value();
                int blood = v.optionalInteger(Attributes.BLOOD, 0);
                if (cap > 0 && blood > cap) {
                    v.set(Attributes.BLOOD, cap);
                }
            }
        }
    }

    /**
     * Tests whether {@code context} represents a minion card that changes the target of a bleed
     * action (for {@code Narrow Minds} {@code 101265}).
     *
     * @param context cost evaluation context
     * @return {@code true} if the played minion card changes the target of a bleed action
     */
    public static boolean isBleedRedirectMinionCard(CostModifier.CostContext context) {
        if (context == null || context.card() == null || context.payingMinion() == null) {
            return false;
        }
        GameActionDefinition def = context.gameActionDefinition();
        if (context.game() != null && def != null) {
            ActionEffectDefinition eff = context.game().actionEffectDefinitions()
                    .findById(def.id()).orElse(null);
            if (eff != null && eff.changesBleedTarget()) {
                return true;
            }
        }
        return BLEED_REDIRECT_CARD_IDS.contains(context.card().id());
    }

    /**
     * Tests whether a {@link GameActionDefinition} or {@link ActionDefinition} is affected by
     * {@code Blood Cult Awareness Network} ({@code 100198}): an action to put a vampire or ghoul
     * in play or to add counters to an uncontrolled vampire.
     *
     * @param game      current game instance
     * @param actionDef action definition, may be null
     * @param card      source card being played, may be null
     * @return {@code true} if affected by Blood Cult Awareness Network
     */
    public static boolean isBcanAffectedAction(Game game, ActionDefinition actionDef, Card card) {
        if (actionDef != null && actionDef.affectsUncontrolledVampire()) {
            return true;
        }
        if (card == null) {
            return false;
        }
        if (BCAN_AFFECTED_ACTION_CARD_IDS.contains(card.id())) {
            return true;
        }
        // Ally cards that are ghouls (recruit action puts a ghoul in play)
        return CardTypes.ALLY.equalsIgnoreCase(card.get(Card.TYPE))
                && card.hasSubtype(CardSubtypes.GHOUL);
    }

    /**
     * Tests whether a card play requires at least one Discipline at the superior level
     * (for {@code The Slow Withering} {@code 101807}).
     *
     * @param context cost evaluation context
     * @return {@code true} when at least one superior discipline is required
     */
    public static boolean requiresSuperiorDiscipline(CostModifier.CostContext context) {
        if (context == null || context.card() == null) {
            return false;
        }
        GameActionDefinition def = context.gameActionDefinition();
        if (def != null) {
            for (String disc : def.requiredDisciplines()) {
                if (disc != null && disc.length() == 3 && disc.equals(disc.toUpperCase())) {
                    return true;
                }
            }
            return Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(context.effectLevel())
                    && !def.requiredDisciplines().isEmpty();
        }
        return Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(context.effectLevel());
    }

    /**
     * Builds an {@link ActionModifier} applying {@code Blood Cult Awareness Network}'s {@code -1 stealth}
     * to affected actions whenever a ready imbued is in play.
     *
     * @return action modifier for {@code 100198}
     */
    public static ActionModifier bcanStealthModifier() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, net.vekn.vtes.views.ActionView action, View source, View actor) {
                if (source == null || !source.isActiveInPlay() || action == null || !hasReadyImbuedInPlay(game)) {
                    return 0;
                }
                Card sourceCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
                return isBcanAffectedAction(game, action.definition(), sourceCard) ? -1 : 0;
            }
        };
    }

    /**
     * Counts active in-play Gehenna events controlled by Methuselahs other than {@code playerId}
     * (for {@code Becoming of Ennoia} {@code 100148}).
     *
     * @param game     current game instance
     * @param playerId Methuselah attempting to play the card
     * @return count of active in-play Gehenna events controlled by other Methuselahs
     */
    public static int gehennaEventsControlledByOthersCount(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isActiveInPlay()
                        && !playerId.equals(v.optionalControllerId().orElse(null))
                        && v.optionalCard()
                        .map(c -> c.isGehenna() && CardTypes.EVENT.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .count();
    }

    /**
     * Returns {@code true} if an active in-play {@code Blood Trade} ({@code 100215}) forbids
     * putting Boon cards into play.
     *
     * @param game current game instance
     * @return {@code true} when Boons cannot be put in play
     */
    public static boolean areBoonsInPlayBlocked(Game game) {
        if (game == null) {
            return false;
        }
        return game.activeInPlayViewsWithCardId("100215").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code view} is a mortal ally (or treated as a mortal ally),
     * ignored by {@code Nightmares upon Nightmares} ({@code 101285}) per {@code [LSJ 20040415]}.
     *
     * @param game current game instance
     * @param view minion view to inspect
     * @return {@code true} when {@code view} is a mortal ally
     */
    public static boolean isMortalAlly(Game game, View view) {
        if (game == null || view == null) {
            return false;
        }
        if (view.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return true;
        }
        return CardRequirements.isAlly().test(game, view)
                && view.optionalCard()
                .map(c -> c.hasSubtype(CardSubtypes.MORTAL))
                .orElse(false);
    }

    /**
     * Returns all active in-play Event cards other than {@code excludeId}.
     *
     * @param game      current game instance
     * @param excludeId Event entity UUID to exclude, may be null
     * @return list of other active in-play Event views
     */
    public static List<View> otherEventsInPlay(Game game, UUID excludeId) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isActiveInPlay()
                        && (excludeId == null || !excludeId.equals(v.id()))
                        && v.optionalCard()
                        .map(c -> CardTypes.EVENT.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .toList();
    }

    /**
     * Invoked when a minion action officially starts (after cancel-as-played passes):
     * <ul>
     *   <li>Records {@link Attributes#HUNTED_THIS_TURN} when the acting minion attempts a hunt
     *       action during the minion phase ({@code Thirst} {@code 101974}, {@code [LSJ 20050727]}).</li>
     *   <li>Burns 1 counter from each active in-play {@code Waiting Game} ({@code 102136}) whenever
     *       a non-Anarch vampire takes an action, burning {@code Waiting Game} at 0 counters
     *       ({@code [ANK 20210124]}).</li>
     * </ul>
     *
     * @param game         current game instance
     * @param actingMinion acting minion view
     * @param actionView   newly created action view
     */
    public static void onMinionActionStarted(Game game, View actingMinion, ActionView actionView) {
        if (game == null || actingMinion == null || actionView == null) {
            return;
        }
        if (game.view().phase() == Phase.MINION && actionView.actionKind() == ActionKind.HUNT) {
            actingMinion.set(Attributes.HUNTED_THIS_TURN, true);
        }
        if (CardRequirements.isVampire().test(game, actingMinion)
                && !CardRequirements.hasSect(Sect.ANARCH).test(game, actingMinion)) {
            List<View> waitingGames = game.activeInPlayViewsWithCardId("102136").toList();
            for (View wg : waitingGames) {
                int remaining = wg.optionalInteger(Attributes.COUNTERS, 0) - 1;
                if (remaining <= 0) {
                    wg.set(Attributes.COUNTERS, 0);
                    StandardGameActions.burnPermanentToAshHeap(game, wg);
                    game.view().recordActionStatusLog(
                            wg.controllerId(),
                            wg.id(),
                            "102136:burn_empty",
                            "Waiting Game",
                            "0 counters remaining — Waiting Game burned");
                } else {
                    wg.set(Attributes.COUNTERS, remaining);
                }
            }
        }
    }

    /**
     * Parses a comma-separated UUID queue attribute into a mutable list.
     *
     * @param raw raw CSV attribute string, may be null/blank
     * @return mutable list of valid UUIDs
     */
    public static List<UUID> parseUuidQueue(String raw) {
        List<UUID> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    result.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // skip malformed token
                }
            }
        }
        return result;
    }

    /**
     * Serializes a list of UUIDs to a comma-separated string.
     *
     * @param ids UUID list
     * @return comma-separated UUID string
     */
    public static String joinUuidQueue(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        return String.join(",", ids.stream().map(UUID::toString).toList());
    }

    /**
     * Returns {@code true} if an active in-play {@code Fueled by Heart's Blood} ({@code 100796})
     * forbids calling a Blood Hunt on {@code diablerist} for diablerizing a younger {@code victim}.
     *
     * @param game       current game instance
     * @param diablerist vampire who committed diablerie
     * @param victim     diablerized vampire, may be null
     * @return {@code true} when a Blood Hunt cannot be called
     */
    public static boolean isBloodHuntBlockedByFueledByHeartsBlood(Game game, View diablerist, View victim) {
        if (game == null || diablerist == null || victim == null) {
            return false;
        }
        int diableristCap = diablerist.integerValue(Attributes.CAPACITY, 0).value();
        int victimCap = victim.integerValue(Attributes.CAPACITY, 0).value();
        if (victimCap >= diableristCap) {
            return false;
        }
        return game.activeInPlayViewsWithCardId("100796")
                .anyMatch(card -> diableristCap > card.optionalInteger(Attributes.COUNTERS, 0));
    }

    /**
     * Returns {@code true} if {@code NRA PAC} ({@code 101305}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when NRA PAC is active in play
     */
    public static boolean isNraPacInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("101305").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code NSA Trio} ({@code 101306}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when NSA Trio is active in play
     */
    public static boolean isNsaTrioInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("101306").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code Port Authority} ({@code 101420}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when Port Authority is active in play
     */
    public static boolean isPortAuthorityInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("101420").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code view} is a ready, unlocked, uncontested Werewolf ally
     * controlled by {@code controllerId} (for {@code White Nights Massacre} {@code 102178}).
     *
     * @param game         current game instance
     * @param view         candidate minion view
     * @param controllerId Methuselah UUID
     * @return {@code true} when {@code view} is an eligible Werewolf ally
     */
    public static boolean isReadyUnlockedWerewolfAlly(Game game, View view, UUID controllerId) {
        return game != null && view != null && controllerId != null
                && view.isInReadyRegion()
                && !view.isAnyContested()
                && !view.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(view.optionalControllerId().orElse(null))
                && CardRequirements.isAlly().test(game, view)
                && view.optionalCard()
                .map(c -> c.hasSubtype(CardSubtypes.WEREWOLF))
                .orElse(false);
    }

    /**
     * Applies {@code Dr. Marisa Fletcher, CDC} ({@code 100577}) immediately when a hunting vampire
     * is blocked (per {@code [ANK 20220116]}, before {@code ACTION_BLOCKED} cards/effects): if the
     * acting vampire's capacity is strictly less than the number of counters on an active in-play
     * {@code Dr. Marisa Fletcher, CDC}, burns that vampire and all counters on the card.
     *
     * @param game   current game instance
     * @param action blocked action view
     * @return {@code true} if the acting vampire was burned by Dr. Marisa Fletcher, CDC
     */
    public static boolean applyDrMarisaFletcherIfBlocked(Game game, ActionView action) {
        if (game == null || action == null || action.actionKind() != ActionKind.HUNT) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null || !actor.isInReadyRegion() || !CardRequirements.isVampire().test(game, actor)) {
            return false;
        }
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        for (View marisa : game.activeInPlayViewsWithCardId("100577").toList()) {
            int counters = marisa.optionalInteger(Attributes.COUNTERS, 0);
            if (counters > 0 && cap < counters) {
                marisa.set(Attributes.COUNTERS, 0);
                String vampName = actor.optionalCard().map(Card::name).orElse("Vampire");
                StandardGameActions.burnPermanentToAshHeap(game, actor);
                game.view().recordActionStatusLog(
                        marisa.controllerId(),
                        marisa.id(),
                        "100577:hunt_blocked",
                        "Dr. Marisa Fletcher, CDC",
                        "burned " + vampName + " (cap " + cap + " < " + counters + ") and all counters");
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code Blood Weakens} ({@code 100217}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when Blood Weakens is active in play
     */
    public static boolean isBloodWeakensInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("100217").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code gameAction} played by {@code playingSubject} is delayed
     * until end of action (or hand empty) by {@code Blood Weakens} ({@code 100217},
     * {@code [ANK 20201015]}).
     *
     * @param game           current game instance
     * @param gameAction     played card game action view
     * @param playingSubject acting/playing minion view, may be null
     * @return {@code true} when Blood Weakens delays this card's replacement
     */
    public static boolean isDelayedByBloodWeakens(
            Game game, net.vekn.vtes.views.GameActionView gameAction, View playingSubject) {
        if (game == null || gameAction == null || playingSubject == null || !isBloodWeakensInPlay(game)) {
            return false;
        }
        boolean duringAction = gameAction.actionType() == GameActionType.ACTION
                || game.view().currentAction().isPresent();
        if (!duringAction || cardRequiredDisciplines(game, gameAction).isEmpty()) {
            return false;
        }
        if (!CardRequirements.isMinion().test(game, playingSubject)) {
            return false;
        }
        return !playingSubject.optionalBoolean(Attributes.DIABLERIE_GEHENNA_IMMUNE, false);
    }

    /**
     * Returns {@code true} if {@code Edge Explosion} ({@code 100612}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when Edge Explosion is active in play
     */
    public static boolean isEdgeExplosionInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("100612").findAny().isPresent();
    }

    /**
     * Counts attached in-play Power cards on {@code imbued} whose required virtue/discipline
     * {@code imbued} does not actually possess (for {@code Edge Explosion} {@code 100612}).
     *
     * @param game   current game instance
     * @param imbued imbued minion view
     * @return number of attached in-play unmet-requirement Power cards
     */
    public static int countAttachedUnmetPowers(Game game, View imbued) {
        if (game == null || imbued == null) {
            return 0;
        }
        int count = 0;
        for (View att : imbued.attachedViews()) {
            if (!att.isActiveInPlay()) {
                continue;
            }
            Card c = att.optionalCard().orElse(null);
            if (c == null || !"Power".equalsIgnoreCase(c.get(Card.TYPE))) {
                continue;
            }
            if (!imbuedMeetsPowerVirtues(game, imbued, c)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns {@code true} if {@code imbued} possesses all virtues/disciplines printed on power
     * card {@code card}.
     *
     * @param game   current game instance
     * @param imbued imbued minion view
     * @param card   power card definition
     * @return {@code true} when requirements are met naturally
     */
    public static boolean imbuedMeetsPowerVirtues(Game game, View imbued, Card card) {
        if (game == null || imbued == null || card == null) {
            return true;
        }
        for (String actionId : card.gameActionIds()) {
            net.vekn.vtes.effects.definitions.GameActionDefinition def = game.gameActionDefinitions()
                    .findById(actionId).orElse(null);
            if (def == null) {
                continue;
            }
            for (String disc : def.requiredDisciplines()) {
                if (disc != null && !disc.isBlank()
                        && !CardRequirements.hasDiscipline(disc).test(game, imbued)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Marks an imbued acting minion as eligible to claim 1 conviction from ash heap this turn via
     * {@code Edge Explosion} ({@code 100612}) after performing a successful action.
     *
     * @param game   current game instance
     * @param action resolved successful action view
     */
    public static void markEdgeExplosionConvictionEligible(Game game, ActionView action) {
        if (game == null || action == null || !isEdgeExplosionInPlay(game)) {
            return;
        }
        View actor = action.actingMinion();
        if (actor != null && actor.isInReadyRegion()
                && CardRequirements.isImbued().test(game, actor)
                && !actor.isUsedThisTurn("100612:conviction")) {
            actor.set(Attributes.EDGE_EXPLOSION_CONVICTION_READY, true);
        }
    }

    /**
     * Returns {@code true} if {@code Restricted Vitae} ({@code 101614}) is active in play.
     *
     * @param game current game instance
     * @return {@code true} when Restricted Vitae is active in play
     */
    public static boolean isRestrictedVitaeInPlay(Game game) {
        return game != null && game.activeInPlayViewsWithCardId("101614").findAny().isPresent();
    }

    /**
     * Returns {@code true} if {@code vampire} must hunt this turn (0 blood or mandatory-hunt flag
     * without having attempted an action yet).
     *
     * @param vampire vampire view to check
     * @return {@code true} when the vampire must hunt
     */
    public static boolean mustVampireHunt(View vampire) {
        return vampire != null
                && (vampire.optionalInteger(Attributes.BLOOD, 0) <= 0
                || (!vampire.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                && vampire.optionalBoolean(Attributes.MANDATORY_HUNT_THIS_TURN, false)));
    }

    /**
     * Returns {@code true} if {@code The Rising} ({@code 101640}) prevents {@code player} from
     * gaining pool right now (during their own turn without the Edge and with 0 victory points).
     *
     * @param game   current game instance
     * @param player Methuselah attempting to gain pool
     * @return {@code true} when the pool gain must go to the blood bank instead
     */
    public static boolean isPoolGainBlockedByTheRising(Game game, PlayerView player) {
        if (game == null || game.view() == null || player == null) {
            return false;
        }
        if (game.activeInPlayViewsWithCardId("101640").findAny().isEmpty()) {
            return false;
        }
        UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (!player.id().equals(activeId)) {
            return false;
        }
        return !game.view().hasEdge(player.id()) && player.victoryPoints() < 1;
    }

    /**
     * Applies {@code Veil of Darkness} ({@code 102095}) when a real vampire plays their first card
     * requiring any Discipline this turn (before replacement draw and before cancel window per
     * {@code [LSJ 20100728]} and {@code [LSJ 20050606]}).
     *
     * @param game       current game instance
     * @param gameAction newly initialized card-play game action view
     * @return {@code true} if the revealed top library card was a Master card and the played card
     *         must fizzle with no effect and no cost paid
     */
    public static boolean applyVeilOfDarknessIfApplicable(
            Game game, net.vekn.vtes.views.GameActionView gameAction) {
        if (game == null || gameAction == null
                || game.activeInPlayViewsWithCardId("102095").findAny().isEmpty()) {
            return false;
        }
        if (gameAction.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return false;
        }
        List<String> reqDiscs = cardRequiredDisciplines(game, gameAction);
        if (reqDiscs.isEmpty()) {
            return false;
        }
        View subject = gameAction.subject().orElse(null);
        // [LSJ 20050606]: Does not affect allies playing cards "as a vampire".
        if (subject == null
                || !subject.optionalCard().map(Card::isVampire).orElse(false)
                || subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return false;
        }
        if (subject.isUsedThisTurn("102095:first_disc_card")) {
            return false;
        }
        subject.markUsedThisTurn("102095:first_disc_card");
        UUID ctrlId = subject.optionalControllerId().orElse(gameAction.optionalControllerId().orElse(null));
        PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
        if (ctrl == null || ctrl.library().isEmpty()) {
            return false;
        }
        net.vekn.vtes.views.CardView topLib = ctrl.library().getFirst();
        Card topCard = topLib.optionalCard().orElse(null);
        String topName = topCard != null ? topCard.name() : "top card";
        boolean isMaster = topCard != null && CardTypes.MASTER.equalsIgnoreCase(topCard.get(Card.TYPE));
        if (!isMaster) {
            game.view().recordActionStatusLog(
                    ctrl.id(),
                    subject.id(),
                    "102095:reveal",
                    "Veil of Darkness",
                    "revealed " + topName + " (not a master — card resolves normally)");
            return false;
        }
        boolean requiresObt = reqDiscs.stream().anyMatch(d ->
                d != null && ("obt".equalsIgnoreCase(d) || "obtenebration".equalsIgnoreCase(d)));
        if (requiresObt) {
            int burn = Math.min(2, subject.optionalInteger(Attributes.BLOOD, 0));
            if (burn > 0) {
                StandardGameActions.payBlood(subject, burn);
            }
        }
        game.view().recordActionStatusLog(
                ctrl.id(),
                subject.id(),
                "102095:fizzle",
                "Veil of Darkness",
                "revealed Master " + topName + " — played card has no effect"
                        + (requiresObt ? " and vampire burned 2 blood ([obt])" : ""));
        return true;
    }

    /**
     * Collects the disciplines required by a played library card's game action (checking both
     * {@link GameActionDefinition#requiredDisciplines()} and the library card's printed
     * {@link net.vekn.vtes.cards.Disciplines} attributes).
     *
     * @param game       current game instance
     * @param gameAction played card game action view
     * @return list of required discipline names/codes (empty if disciplineless)
     */
    public static List<String> cardRequiredDisciplines(
            Game game, net.vekn.vtes.views.GameActionView gameAction) {
        if (gameAction == null) {
            return List.of();
        }
        List<String> fromDef = gameAction.definition().requiredDisciplines();
        if (!fromDef.isEmpty()) {
            return fromDef;
        }
        if (game == null) {
            return List.of();
        }
        View cardView = gameAction.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .or(() -> gameAction.provider())
                .orElse(null);
        Card card = cardView != null ? cardView.optionalCard().orElse(null) : null;
        if (card == null || card.isCrypt()) {
            return List.of();
        }
        List<String> found = new ArrayList<>();
        for (String disc : net.vekn.vtes.cards.Disciplines.ALL) {
            if (card.get(disc) != null) {
                found.add(disc);
            }
        }
        return found;
    }

    /**
     * Returns {@code true} if {@code card} is a Conviction card.
     *
     * @param card card definition to check
     * @return {@code true} when card type is Conviction
     */
    public static boolean isConvictionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        return type != null && (CardTypes.CONVICTION.equalsIgnoreCase(type)
                || type.toLowerCase().contains("conviction"));
    }
}
