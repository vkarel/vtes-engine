package net.vekn.vtes.effects;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Centralized router for vampire special-text engine hooks (action modifiers, block restrictions,
 * combat passives, referendum modifiers, turn-phase hooks, and post-event triggers).
 * <p>
 * Core engine classes ({@link ActionView}, {@link CombatView}, {@link ReferendumView},
 * {@link net.vekn.vtes.events.GameEventHandler}, {@link PlayerView}, {@link CardRequirements},
 * {@link StandardMinionLifecycleActions}, and {@link net.vekn.vtes.triggers.StandardTriggers})
 * delegate to this router once so future vampire waves can add passive rules here without
 * modifying core engine files.
 */
public final class VampireSpecialRules {

    private VampireSpecialRules() {
    }

    // =========================================================================
    // Action Hooks (ActionView)
    // =========================================================================

    /**
     * Validates whether {@code actingMinion} is forbidden by a vampire special rule from
     * announcing {@code actionView}.
     *
     * @param game           current game instance
     * @param actionView     newly constructed action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return optional human-readable rejection reason if announcement is illegal
     */
    public static Optional<String> validateActionAnnouncement(
            Game game, ActionView actionView, View actingMinion, UUID actingPlayerId) {
        if (game == null || actionView == null || actingMinion == null || actingMinion.isContested()) {
            return Optional.empty();
        }
        String cardId = actingMinion.optionalString(Attributes.CARD_ID).orElse(null);
        // Toy (201385): cannot act
        if ("201385".equals(cardId)) {
            return Optional.of("Toy cannot perform actions");
        }
        // Pedrag Hasek (201107): cannot commit diablerie
        if ("201107".equals(cardId)
                && StandardGameActions.DIABLERIE.equals(actionView.definition().id())) {
            return Optional.of("Pedrag Hasek cannot commit diablerie");
        }
        // Boss Callihan (200212): cannot rescue other vampires from torpor
        if ("200212".equals(cardId)
                && StandardGameActions.RESCUE.equals(actionView.definition().id())) {
            return Optional.of("Boss Callihan cannot rescue other vampires from torpor");
        }
        // Johann Matheson (200712): Ecstasy (100610), The Jones (101023), XTC-Laced Blood (102198) cannot target him
        if (actionView.targetMinion()
                .filter(t -> !t.isContested()
                        && "200712".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                .isPresent()
                && actionView.optionalCardId()
                        .map(JOHANN_FORBIDDEN_CARDS::contains)
                        .orElse(false)) {
            return Optional.of("This card cannot target Johann Matheson");
        }
        // The Guardian (201641): cannot perform directed actions unless controller controls a ready unique older Nosferatu
        if ("201641".equals(cardId) && actionView.isDirected()) {
            int guardCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
            boolean hasOlderUniqueNos = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && !v.id().equals(actingMinion.id())
                            && actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasClan("Nosferatu").test(game, v)
                            && v.optionalCard().map(Card::isUnique).orElse(false)
                            && v.integerValue(Attributes.CAPACITY, 0).value() > guardCap);
            if (!hasOlderUniqueNos) {
                return Optional.of(
                        "The Guardian cannot perform directed actions without a ready unique older Nosferatu");
            }
        }
        // Valkyrie (201423): cannot perform directed actions unless Brunhilde (200223/200224) is ready
        if ("201423".equals(cardId) && actionView.isDirected()) {
            boolean brunhildeReady = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && ("200223".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    || "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
            if (!brunhildeReady) {
                return Optional.of("Valkyrie cannot perform directed actions unless Brunhilde is ready");
            }
        }
        // Ambrosio Luis Monçada (200070): actions directed at him cost 1 additional pool
        if (actionView.isDirected()
                && actionView.targetMinion()
                        .filter(t -> t.isInPlay() && !t.isContested()
                                && "200070".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            PlayerView actingCtrl = actingMinion.controllerId() != null
                    ? game.view().player(actingMinion.controllerId())
                    : null;
            if (actingCtrl == null || actingCtrl.pool() < 1) {
                return Optional.of("Actions directed at Ambrosio Luis Monçada cost 1 additional pool");
            }
        }
        // Kyoko Shinsegawa (200798): cannot hunt as normal
        if ("200798".equals(cardId) && StandardGameActions.HUNT.equals(actionView.definition().id())) {
            return Optional.of("Kyoko Shinsegawa cannot hunt as normal");
        }
        // Étienne Fauberge (200439): actions directed at Étienne cost 1 additional blood (allies cannot pay blood)
        if (actionView.isDirected()
                && actionView.targetMinion()
                        .filter(t -> t.isInPlay() && !t.isContested()
                                && "200439".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            if (!CardRequirements.isVampire().test(game, actingMinion)
                    || actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1) {
                return Optional.of("Actions directed at Étienne Fauberge cost 1 additional blood");
            }
        }
        // Marlena (200939): can perform only 1 recruit ally action each turn
        if ("200939".equals(cardId) && isRecruitAllyAction(game, actionView)) {
            if (actingMinion.optionalBoolean(VampireWave10GFactories.MARLENA_RECRUIT_USED, false)) {
                return Optional.of("Marlena can perform only 1 recruit ally action each turn");
            }
            actingMinion.set(VampireWave10GFactories.MARLENA_RECRUIT_USED, true);
        }
        // Angelo (200094): cannot have or use retainers
        if ("200094".equals(cardId) && isEmployRetainerAction(game, actionView)) {
            return Optional.of("Angelo cannot have or use retainers");
        }
        return Optional.empty();
    }

    private static boolean isEmployRetainerAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.EMPLOY) {
            return true;
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Tests whether {@code minion} counts as a member of any Blood Brother circle for Sanguinus
     * {@code [san]} cards ({@code Angelo} {@code 200094}).
     *
     * @param minion minion view, may be null
     * @return {@code true} if {@code minion} is a wildcard Blood Brother circle member
     */
    public static boolean isWildcardBloodBrotherCircle(View minion) {
        return minion != null
                && !minion.isContested()
                && minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200094".equals(minion.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Tests whether {@code actingMinion} skips locking when announcing {@code action} (e.g.,
     * {@code Marlena} performing a recruit ally action).
     *
     * @param game         current game instance
     * @param action       announced action view
     * @param actingMinion acting minion view
     * @return {@code true} if {@code actingMinion} does not lock
     */
    public static boolean shouldSkipActorLock(Game game, ActionView action, View actingMinion) {
        if (game == null || action == null || actingMinion == null || actingMinion.isContested()) {
            return false;
        }
        // Marlena (200939): does not lock when performing a recruit ally action
        return "200939".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && isRecruitAllyAction(game, action);
    }

    private static boolean isRecruitAllyAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.RECRUIT) {
            return true;
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(Card::isAlly)
                .orElse(false);
    }

    /**
     * Evaluates whether a vampire special rule causes {@code actionView} to fail immediately upon
     * announcement (e.g., {@code Evan Klein}'s coin flip).
     *
     * @param game           current game instance
     * @param actionView     newly announced action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return {@code true} if the action fails immediately on announcement
     */
    public static boolean failsOnAnnouncement(
            Game game, ActionView actionView, View actingMinion, UUID actingPlayerId) {
        if (game == null || actionView == null || !actionView.isDirected()) {
            return false;
        }
        // Evan Klein (201627): flip a coin when a directed action targets Evan; tails -> action fails
        Optional<View> evanTarget = actionView.targetMinion()
                .filter(t -> !t.isContested())
                .filter(t -> "201627".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(t -> !actingPlayerId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null)));
        if (evanTarget.isPresent()) {
            String forced = evanTarget.get().optionalString(Attributes.EVAN_KLEIN_FORCED_FLIP).orElse(null);
            return forced != null
                    ? "TAILS".equalsIgnoreCase(forced)
                    : ThreadLocalRandom.current().nextBoolean();
        }
        return false;
    }

    private static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

    private static final Set<String> ARNULF_FORBIDDEN_DISCIPLINES = Set.of(
            Disciplines.DEMENTATION,
            Disciplines.DOMINATE,
            Disciplines.NECROMANCY,
            Disciplines.PRESENCE);

    /**
     * Computes passive bleed deltas granted or imposed by in-play vampire special abilities for
     * {@code actingMinion} bleeding {@code targetPlayer}.
     *
     * @param game         current game instance
     * @param action       ongoing bleed action view
     * @param actingMinion acting minion view, may be null
     * @param targetPlayer bled Methuselah view, may be null
     * @return signed cumulative vampire bleed delta
     */
    public static int actionBleedDelta(
            Game game, ActionView action, View actingMinion, PlayerView targetPlayer) {
        if (game == null || action == null || actingMinion == null || targetPlayer == null) {
            return 0;
        }
        int delta = 0;
        String actorCardId = actingMinion.isContested()
                ? null
                : actingMinion.optionalString(Attributes.CARD_ID).orElse(null);
        UUID targetPid = targetPlayer.id();
        // Osvaldo (201767): +1 bleed against a Methuselah controlling a Toreador or Ventrue
        if ("201767".equals(actorCardId) && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && targetPid.equals(v.controllerId())
                && CardRequirements.isVampire().test(game, v)
                && (CardRequirements.hasClan("Toreador").test(game, v)
                        || CardRequirements.hasClan("Ventrue").test(game, v)))) {
            delta += 1;
        }
        // Fairuza (200454): -1 bleed against a Methuselah controlling a ready minion
        if ("200454".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isMinion().test(game, v))) {
            delta -= 1;
        }
        // Ganesh (200492): +1 bleed against a Methuselah controlling a ready Giovanni
        if ("200492".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Giovanni").test(game, v))) {
            delta += 1;
        }
        // Zubeida (201510): +1 bleed against a Methuselah controlling no ready vampires with capacity > 6
        if ("201510".equals(actorCardId) && game.views().noneMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() > 6)) {
            delta += 1;
        }
        // Bethany Ray (200194): Toreador and Toreador antitribu get +1 bleed against her controller
        if (CardRequirements.hasClan("Toreador").test(game, actingMinion)
                || CardRequirements.hasClan("Toreador antitribu").test(game, actingMinion)) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200194".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Freddy Gage (200482): Titled vampires get +1 bleed against his controller
        if (CardRequirements.isVampire().test(game, actingMinion)
                && CardRequirements.isTitled().test(game, actingMinion)) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200482".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Mary Anne Blaire (200946): while ready, Inner Circle members get -2 bleed
        if (CardRequirements.isVampire().test(game, actingMinion)
                && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.INNER_CIRCLE
                && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && "200946".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta -= 2;
        }
        // Hafsa, The Watcher (200559): Banu Haqim get +1 bleed against her controller
        if (CardRequirements.hasClan("Banu Haqim").test(game, actingMinion)) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200559".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Annabelle Triabell (200103): +1 bleed for all Toreador vampires for remainder of the turn
        if (CardRequirements.isVampire().test(game, actingMinion)
                && CardRequirements.hasClan("Toreador").test(game, actingMinion)) {
            delta += game.view().optionalInteger(VampireWave10AFactories.ANNABELLE_TOREADOR_BLEED_TURN, 0);
        }
        // J. Oswald "Ozzy" Hyde-White (200651): roll 5-6 gives -1 bleed until next unlock
        if ("200651".equals(actorCardId)) {
            int roll = actingMinion.optionalInteger(VampireWave10CFactories.OZZY_DIE_RESULT, 0);
            if (roll == 5 || roll == 6) {
                delta -= 1;
            }
        }
        // Maldavis (200903): -1 bleed when bleeding a Methuselah who controls a ready primogen
        if ("200903".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN)) {
            delta -= 1;
        }
        // Marcus Vitel (200915 ready prince) & Marcus Vitel ADV (200916 MERGED ready Sabbat):
        // controlled Sabbat vampires get +1 bleed vs a Methuselah controlling a ready Camarilla vampire
        if (CardRequirements.isVampire().test(game, actingMinion)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, actingMinion)
                && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))) {
            UUID actorCtrl = actingMinion.controllerId();
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> {
                        String cid = v.optionalString(Attributes.CARD_ID).orElse(null);
                        if ("200915".equals(cid)) {
                            return !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                    && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE;
                        }
                        if ("200916".equals(cid)) {
                            return v.optionalBoolean(Attributes.MERGED, false)
                                    && CardRequirements.hasSect(Sect.SABBAT).test(game, v);
                        }
                        return false;
                    })
                    .count();
        }
        // Martin Franckel (200943): -1 bleed when bleeding a Methuselah controlling neither ready Tremere nor ready Tremere antitribu
        if ("200943".equals(actorCardId) && game.views().noneMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && (CardRequirements.hasClan("Tremere").test(game, v)
                                || CardRequirements.hasClan("Tremere antitribu").test(game, v)))) {
            delta -= 1;
        }
        // Sir Ralph Hamilton (201291): Ministries get +1 bleed when bleeding Ralph's controller
        if (CardRequirements.hasClan("Ministry").test(game, actingMinion)) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "201291".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Brunhilde (200223): +1 bleed when bleeding a Methuselah who controls a ready Ventrue
        if ("200223".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Ventrue").test(game, v))) {
            delta += 1;
        }
        // Lille Haake (200835): +1 bleed when bleeding a Methuselah who controls a ready Sabbat vampire
        if ("200835".equals(actorCardId) && controlsReadySabbatVampire(game, targetPid)) {
            delta += 1;
        }
        // Virstania, The Great Mother (201454): non-slave Gargoyle bleed action gets +1 bleed
        if (VampireWave10GFactories.VIRSTANIA_GARGOYLE_BLEED.equals(action.actionDefinitionId())) {
            delta += 1;
        }
        return delta;
    }

    /**
     * Computes passive stealth deltas granted by in-play vampire special abilities for
     * {@code actingMinion} performing {@code action}.
     *
     * @param game         current game instance
     * @param action       ongoing action view
     * @param actingMinion acting minion view, may be null
     * @return cumulative vampire stealth delta
     */
    public static int actionStealthDelta(Game game, ActionView action, View actingMinion) {
        if (game == null || action == null || actingMinion == null) {
            return 0;
        }
        int delta = 0;
        // Annabelle Triabell (201693): while locked (even in torpor), other Toreador you control get +1 stealth
        if (CardRequirements.hasClan("Toreador").test(game, actingMinion)
                && game.views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.id().equals(actingMinion.id())
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && actingMinion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "201693".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Carmen (200246): non-Camarilla vampires you control get +1 stealth on equip actions
        if (action.actionKind() == ActionKind.EQUIP
                && CardRequirements.isVampire().test(game, actingMinion)
                && !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actingMinion)
                && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && actingMinion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "200246".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Dark Selina (200321): +1 stealth during political actions
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.POLITICAL
                && "200321".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Kalila (200744): +1 stealth during actions directed at a location
        if (!actingMinion.isContested()
                && "200744".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && action.isDirected()
                && action.targetCard().flatMap(View::optionalCard).map(Card::isLocation).orElse(false)) {
            delta += 1;
        }
        // Dr. Morrow, The Skindoctor (200381): an ally with any graft counters gets -1 stealth
        if (CardRequirements.isAlly().test(game, actingMinion)
                && actingMinion.optionalInteger(VampireWave9BFactories.GRAFT_COUNTERS, 0) > 0) {
            delta -= 1;
        }
        // Karen Suadela (200753) & Antonino (200115): +1 stealth on undirected actions
        if (!actingMinion.isContested()
                && !action.isDirected()
                && ("200753".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                        || "200115".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Allonzo Montoya (200057): +1 stealth on actions that require Serpentis [ser]
        if (!actingMinion.isContested()
                && "200057".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
            delta += 1;
        }
        // Ambrogino Giovanni (ADV) (200069) [MERGED]: +1 stealth
        if (!actingMinion.isContested()
                && "200069".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && actingMinion.optionalBoolean(Attributes.MERGED, false)) {
            delta += 1;
        }
        // Andrea Giovanni (200082): +1 stealth during actions requiring Necromancy [nec]
        if (!actingMinion.isContested()
                && "200082".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && actionRequiresDiscipline(game, action, Disciplines.NECROMANCY)) {
            delta += 1;
        }
        // Antonio Veradas (200118): +1 stealth during actions to equip with a weapon
        if (!actingMinion.isContested()
                && "200118".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && action.actionKind() == ActionKind.EQUIP
                && action.sourceCard().flatMap(View::optionalCard)
                        .or(() -> action.optionalCardId().map(game.cards()::byId))
                        .flatMap(Card::weaponDefinition)
                        .isPresent()) {
            delta += 1;
        }
        // Barth (200171): vampires of capacity <= 3 controlled by prey or predator get -1 stealth while Barth is ready & unlocked
        if (CardRequirements.isVampire().test(game, actingMinion)
                && actingMinion.integerValue(Attributes.CAPACITY, 0).value() <= 3) {
            UUID actorCtrl = actingMinion.optionalId(Attributes.CONTROLLER).orElse(null);
            if (actorCtrl != null) {
                delta -= (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                        .filter(v -> "200171".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .filter(v -> {
                            UUID barthCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (barthCtrl == null || barthCtrl.equals(actorCtrl)) {
                                return false;
                            }
                            PlayerView bp = game.view().player(barthCtrl);
                            if (bp == null || bp.isOusted()) {
                                return false;
                            }
                            boolean isPrey = bp.prey() != null && actorCtrl.equals(bp.prey().id());
                            boolean isPred = bp.predator() != null && actorCtrl.equals(bp.predator().id());
                            return isPrey || isPred;
                        })
                        .count();
            }
        }
        // Kestrelle Hayes (200775): +1 stealth on actions directed at a Methuselah controlling no ready Sabbat vampire
        if (!actingMinion.isContested()
                && action.isDirected()
                && "200775".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetPid = resolveDirectedTargetPlayerId(action);
            if (targetPid != null && !controlsReadySabbatVampire(game, targetPid)) {
                delta += 1;
            }
        }
        // Obaluaye (201070) & Portia (201131): +1 stealth when hunting
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.HUNT
                && ("201070".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                        || "201131".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Volo (201459): -1 stealth when hunting
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.HUNT
                && "201459".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta -= 1;
        }
        // J. Oswald "Ozzy" Hyde-White (200651): roll 1-2 gives +1 stealth until next unlock
        if (!actingMinion.isContested()
                && "200651".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            int roll = actingMinion.optionalInteger(VampireWave10CFactories.OZZY_DIE_RESULT, 0);
            if (roll == 1 || roll == 2) {
                delta += 1;
            }
        }
        // Katarina Kornfeld (200762): +1 stealth if controller controls another ready prince
        if (!actingMinion.isContested()
                && "200762".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID ctrlId = actingMinion.controllerId();
            boolean hasOtherReadyPrince = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && !v.id().equals(actingMinion.id())
                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE);
            if (hasOtherReadyPrince) {
                delta += 1;
            }
        }
        // Sébastien Goulet (ADV) (201258): +1 stealth on recruit and employ actions
        if (!actingMinion.isContested()
                && "201258".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && isRecruitOrEmployAction(game, action)) {
            delta += 1;
        }
        // Weirich Waldburg (201465): while ready, primogen you control get +1 stealth
        if (CardRequirements.isVampire().test(game, actingMinion)
                && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN) {
            UUID actorCtrl = actingMinion.controllerId();
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "201465".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Yazid Tamari (ADV) (201486): +1 stealth during directed actions
        if (!actingMinion.isContested()
                && action.isDirected()
                && "201486".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Kisha Bhimji (200785): -1 stealth on non-hunt actions
        if (!actingMinion.isContested()
                && action.actionKind() != ActionKind.HUNT
                && "200785".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta -= 1;
        }
        // Genina, The Red Poet (200504): +1 stealth on diablerie actions and on undirected actions
        if (!actingMinion.isContested()
                && "200504".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && (action.actionKind() == ActionKind.DIABLERIE || !action.isDirected())) {
            delta += 1;
        }
        return delta;
    }

    private static UUID resolveDirectedTargetPlayerId(ActionView action) {
        return action.targetPlayerId()
                .or(() -> action.targetMinion().flatMap(t -> t.optionalId(Attributes.CONTROLLER)))
                .or(() -> action.targetCard().flatMap(t -> t.optionalId(Attributes.CONTROLLER)))
                .orElse(null);
    }

    static boolean actionRequiresDiscipline(Game game, ActionView action, String disciplineKey) {
        String used = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (!used.isBlank()) {
            for (String token : used.split(",")) {
                if (disciplineKey.equalsIgnoreCase(token.trim())) {
                    return true;
                }
            }
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(c -> c.get(disciplineKey) != null && !c.get(disciplineKey).isBlank())
                .orElse(false);
    }

    private static boolean isRecruitOrEmployAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.RECRUIT || action.actionKind() == ActionKind.EMPLOY) {
            return true;
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static boolean controlsReadySabbatVampire(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isVampire().test(game, v)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, v));
    }

    /**
     * Computes intercept deltas caused by the acting vampire's special rules against {@code blocker}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return intercept delta from the acting vampire
     */
    public static int actorInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        if (game == null || actor == null || blocker == null || actor.isContested()) {
            return 0;
        }
        String actorCardId = actor.optionalString(Attributes.CARD_ID).orElse(null);
        // Rutor (201213): Tzimisce get -1 intercept attempting to block Rutor
        if ("201213".equals(actorCardId) && "Tzimisce".equals(blocker.get(Card.CLAN))) {
            return -1;
        }
        // Miranda Sanova (200993): other Brujah get -1 intercept attempting to block Miranda
        if ("200993".equals(actorCardId)
                && !actor.id().equals(blocker.id())
                && CardRequirements.hasClan("Brujah").test(game, blocker)) {
            return -1;
        }
        // Nik (201059): Brujah get +1 intercept attempting to block Nik
        if ("201059".equals(actorCardId) && CardRequirements.hasClan("Brujah").test(game, blocker)) {
            return 1;
        }
        // Aimery Methuin (200027): younger Camarilla vampires get -1 intercept against Aimery
        if ("200027".equals(actorCardId)
                && CardRequirements.isVampire().test(game, blocker)
                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, blocker)
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()) {
            return -1;
        }
        // Gavrylo (200497): allies and younger vampires get -1 intercept against Gavrylo
        if ("200497".equals(actorCardId)
                && (CardRequirements.isAlly().test(game, blocker)
                        || (CardRequirements.isVampire().test(game, blocker)
                                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value()))) {
            return -1;
        }
        // Ruxandra (201214): Ventrue get -1 intercept against Ruxandra
        if ("201214".equals(actorCardId) && CardRequirements.hasClan("Ventrue").test(game, blocker)) {
            return -1;
        }
        // Paolo Sardenzo (201092): Giovanni get +1 intercept against Paolo
        if ("201092".equals(actorCardId) && CardRequirements.hasClan("Giovanni").test(game, blocker)) {
            return 1;
        }
        return 0;
    }

    /**
     * Computes intercept deltas caused by the blocking vampire's special rules against {@code actor}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return intercept delta from the blocking vampire
     */
    public static int blockerInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        if (game == null || action == null || blocker == null || blocker.isContested()) {
            return 0;
        }
        String blockerCardId = blocker.optionalString(Attributes.CARD_ID).orElse(null);
        int extra = 0;
        // MacAlister Marshall (200894): other Tremere get +1 intercept during actions directed at MacAlister
        if (action.isDirected()
                && CardRequirements.hasClan("Tremere").test(game, blocker)
                && action.targetMinion()
                        .filter(t -> !t.isContested() && !t.id().equals(blocker.id()))
                        .filter(t -> "200894".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            extra += 1;
        }
        if (blockerCardId == null) {
            return extra;
        }
        return extra + switch (blockerCardId) {
            case "201545" -> action.isDirected() ? 1 : 0;
            case "201656", "200741", "200639" -> action.definition().actionKind() == ActionKind.POLITICAL ? 1 : 0;
            case "200758" -> blocker.optionalBoolean(Attributes.MERGED, false) ? 1 : 0;
            case "201538" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.isTitled().test(game, actor)) ? -1 : 0;
            case "201710" -> {
                if (actor != null && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasClan("Lasombra").test(game, actor)) {
                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                    int blockerCap = blocker.integerValue(Attributes.CAPACITY, 0).value();
                    if (actorCap < blockerCap) {
                        yield 1;
                    }
                    if (actorCap > blockerCap) {
                        yield -1;
                    }
                }
                yield 0;
            }
            case "201795" -> {
                if (!action.isDirected()) {
                    yield 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean directedAtControlledCard = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .isPresent()
                        || action.targetCard()
                                .filter(t -> ctrlId.equals(t.controllerId()))
                                .isPresent();
                yield directedAtControlledCard ? 1 : 0;
            }
            // Selma the Repugnant (201262): +1 intercept attempting to block a Nosferatu vampire
            case "201262" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasClan("Nosferatu").test(game, actor)) ? 1 : 0;
            // Tura Vaughn (201394): +1 intercept attempting to block other Brujah
            case "201394" -> (actor != null && !actor.id().equals(blocker.id())
                    && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasClan("Brujah").test(game, actor)) ? 1 : 0;
            // Adri, The Seeker (200015): +1 intercept against Ministries
            case "200015" -> (actor != null && CardRequirements.hasClan("Ministry").test(game, actor)) ? 1 : 0;
            // Harlan Graves (200570): -1 intercept during non-bleed actions
            case "200570" -> action.definition().actionKind() != ActionKind.BLEED ? -1 : 0;
            // Hillanvale (200598): -1 intercept against non-Independent, non-Anarch vampires
            case "200598" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && !CardRequirements.hasSect(Sect.INDEPENDENT).test(game, actor)
                    && !CardRequirements.hasSect(Sect.ANARCH).test(game, actor)) ? -1 : 0;
            // Righteous Endeavor (201191): +1 intercept against infernal minions
            case "201191" -> (actor != null && CardRequirements.isInfernal().test(game, actor)) ? 1 : 0;
            // Boss Callihan (ADV) (200213): -1 intercept against Sabbat vampires
            case "200213" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) ? -1 : 0;
            // Christopher Houghton (200274): +2 intercept attempting to block the minion chosen during unlock
            case "200274" -> (actor != null
                    && blocker.optionalId(VampireWave10AFactories.CHRISTOPHER_MARKED_MINION)
                            .map(actor.id()::equals)
                            .orElse(false)) ? 2 : 0;
            // Delizbieta of the Dark Eyes (200332): +1 intercept during actions directed at a Ravnos you control
            case "200332" -> {
                if (!action.isDirected()) {
                    yield 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean directedAtControlledRavnos = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .filter(t -> CardRequirements.hasClan("Ravnos").test(game, t))
                        .isPresent();
                yield directedAtControlledRavnos ? 1 : 0;
            }
            // Teresita, The Godmother (201354): +1 intercept against Camarilla vampires
            case "201354" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor)) ? 1 : 0;
            default -> 0;
        };
    }

    /**
     * Tests whether a vampire special rule forbids {@code candidateBlocker} from blocking
     * {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view, may be null
     * @return {@code true} if blocking is forbidden
     */
    public static boolean isBlockingForbidden(
            Game game, ActionView action, View actor, View candidateBlocker) {
        if (game == null || candidateBlocker == null) {
            return false;
        }
        // Rexton "Savage" Abernathy (201770): allies and vampires with capacity 3 or less cannot block Rexton
        if (actor != null && !actor.isContested()
                && "201770".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            if (CardRequirements.isAlly().test(game, candidateBlocker)
                    || (CardRequirements.isVampire().test(game, candidateBlocker)
                            && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() <= 3)) {
                return true;
            }
        }
        // Elizabeth Dimitros (200414): Hesha Ruhadze (200594 / 201591) cannot block Elizabeth
        if (actor != null && !actor.isContested()
                && "200414".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            String blockerId = candidateBlocker.optionalString(Attributes.CARD_ID).orElse(null);
            if ("200594".equals(blockerId) || "201591".equals(blockerId)) {
                return true;
            }
        }
        // Ellison Humboldt (200417): Princes cannot block Ellison
        if (actor != null && !actor.isContested()
                && "200417".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, candidateBlocker)
                && !candidateBlocker.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && candidateBlocker.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE) {
            return true;
        }
        // Aisling Sturbridge (200031): younger Tremere cannot block Aisling
        if (actor != null && !actor.isContested()
                && "200031".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, candidateBlocker)
                && CardRequirements.hasClan("Tremere").test(game, candidateBlocker)
                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()) {
            return true;
        }
        // Navar McClaren (201039), Marie-Pierre (200928) & Sajid al Misbah (201223): cannot block older vampires
        // Toy (201385) & Ambrosio Luis Monçada (200070): cannot block
        if (!candidateBlocker.isContested()) {
            String candCardId = candidateBlocker.optionalString(Attributes.CARD_ID).orElse(null);
            if ("201385".equals(candCardId) || "200070".equals(candCardId)) {
                return true;
            }
            // Allonzo Montoya (200057): cannot block undirected actions
            if ("200057".equals(candCardId) && action != null && !action.isDirected()) {
                return true;
            }
            // Karsh (ADV) (200758): cannot block infernal vampires
            if ("200758".equals(candCardId)
                    && actor != null
                    && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.isInfernal().test(game, actor)) {
                return true;
            }
            // Yseult (201492): cannot block vampires with capacity 5 or more
            if ("201492".equals(candCardId)
                    && actor != null
                    && CardRequirements.isVampire().test(game, actor)
                    && actor.integerValue(Attributes.CAPACITY, 0).value() >= 5) {
                return true;
            }
            if (("201039".equals(candCardId) || "200928".equals(candCardId) || "201223".equals(candCardId))
                    && actor != null && CardRequirements.isVampire().test(game, actor)
                    && actor.integerValue(Attributes.CAPACITY, 0).value()
                            > candidateBlocker.integerValue(Attributes.CAPACITY, 0).value()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes additional blood required from {@code blocker} to attempt to block {@code action}
     * due to vampire special rules (e.g., {@code Hafsa, The Watcher} and {@code Janet Langer}).
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking minion view, may be null
     * @return non-negative extra blood cost to attempt to block
     */
    public static int vampireBlockAttemptBloodCost(
            Game game, ActionView action, View actor, View blocker) {
        if (game == null || blocker == null || !CardRequirements.isVampire().test(game, blocker)) {
            return 0;
        }
        int extra = 0;
        // Hafsa, The Watcher (200559): Camarilla vampires must burn 1 blood to attempt to block Hafsa
        if (actor != null && !actor.isContested()
                && "200559".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, blocker)) {
            extra += 1;
        }
        // Janet Langer (200672): must burn 1 blood to attempt to block
        if (!blocker.isContested()
                && "200672".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))) {
            extra += 1;
        }
        // Angela Preston (200091): must burn 1 blood to attempt to block an older vampire
        if (!blocker.isContested()
                && "200091".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))
                && actor != null
                && CardRequirements.isVampire().test(game, actor)
                && actor.integerValue(Attributes.CAPACITY, 0).value()
                        > blocker.integerValue(Attributes.CAPACITY, 0).value()) {
            extra += 1;
        }
        // Dr. Julius Sutphen (200378): younger vampires must burn 1 blood to attempt to block Julius
        if (actor != null && !actor.isContested()
                && "200378".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()) {
            extra += 1;
        }
        return extra;
    }

    /**
     * Fires vampire triggers immediately when {@code blocker} declares a block attempt on
     * {@code action}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param blocker blocking minion view
     */
    public static void onBlockAttempted(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null || blocker.isContested()) {
            return;
        }
        // Arnulf Jormungandrsson (200140): acting minion cannot play action modifiers requiring dem/dom/nec/pre
        if ("200140".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))) {
            action.set(VampireWave9FFactories.ARNULF_BLOCKED_ACTION, true);
        }
    }

    /**
     * Fires vampire triggers when a block attempt by {@code blockerId} fails before action
     * resolution.
     *
     * @param game      current game instance
     * @param action    ongoing action view
     * @param blockerId UUID of the minion whose block attempt failed, may be null
     */
    public static void onBlockFailed(Game game, ActionView action, UUID blockerId) {
        if (game == null || action == null || blockerId == null || !game.hasView(blockerId)) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || actor.isContested()) {
            return;
        }
        // Ogwon (201072): any ally or younger vampire who attempts to block Ogwon and fails burns 1 blood or life
        if ("201072".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            View blocker = game.getView(blockerId);
            boolean isAlly = CardRequirements.isAlly().test(game, blocker);
            boolean isYoungerVamp = CardRequirements.isVampire().test(game, blocker)
                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                            < actor.integerValue(Attributes.CAPACITY, 0).value();
            if (isAlly || isYoungerVamp) {
                if (CardRequirements.isVampire().test(game, blocker)) {
                    if (blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(blocker, 1);
                    }
                } else {
                    int life = blocker.optionalInteger(Attributes.LIFE, 0) - 1;
                    if (life <= 0) {
                        blocker.burn(Region.ASH_HEAP);
                    } else {
                        blocker.set(Attributes.LIFE, life);
                    }
                }
            }
        }
        // Gracis Nostinus (200532): if a younger vampire attempts to block Gracis and fails, lock at end of action
        if ("200532".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            View blocker = game.getView(blockerId);
            if (CardRequirements.isVampire().test(game, blocker)
                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                            < actor.integerValue(Attributes.CAPACITY, 0).value()) {
                String existing = action.optionalString(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS).orElse("");
                String token = blockerId.toString();
                if (!existing.contains(token)) {
                    action.set(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS,
                            existing.isEmpty() ? token : existing + "," + token);
                }
            }
        }
    }

    private static void lockGracisFailedBlockers(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        String raw = action.optionalString(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        action.set(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS, (String) null);
        for (String idStr : raw.split(",")) {
            if (idStr.isBlank()) {
                continue;
            }
            UUID id = UUID.fromString(idStr.trim());
            if (game.hasView(id)) {
                View v = game.getView(id);
                if (v.isInPlay()) {
                    v.set(Attributes.LOCKED, true);
                }
            }
        }
    }

    /**
     * Fires vampire triggers when {@code blocker} successfully blocks {@code action}, immediately
     * before block resolution / combat begins.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view, may be null
     */
    public static void onBlockSucceeded(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || actor.isContested()) {
            return;
        }
        // Iris Bennett (200641): if an older vampire blocks Iris, their controller can look at your hand
        if ("200641".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, blocker)
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        > actor.integerValue(Attributes.CAPACITY, 0).value()) {
            UUID blockerCtrl = blocker.optionalId(Attributes.CONTROLLER).orElse(null);
            if (blockerCtrl != null) {
                action.set(VampireWave9FFactories.IRIS_HAND_REVEALED_TO, blockerCtrl);
                PlayerView actorCtrl = game.view().player(actor.controllerId());
                String handSummary = actorCtrl == null || actorCtrl.hand().isEmpty()
                        ? "(empty hand)"
                        : String.join(", ", actorCtrl.hand().stream()
                                .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                .toList());
                game.view().recordActionStatusLog(
                        blockerCtrl,
                        blocker.id(),
                        "iris_hand_reveal",
                        "Iris Bennett: looked at acting Methuselah's hand",
                        handSummary);
            }
        }
        // Gengis (ADV) (200503): if blocked by a titled vampire, does not unlock as normal during next unlock phase
        if ("200503".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, blocker)
                && CardRequirements.isTitled().test(game, blocker)) {
            actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
        }
        // Jason, The World's Voice (200679): if blocked by a vampire, that blocker burns 1 blood after resulting combat
        if ("200679".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, blocker)) {
            actor.set(VampireWave10CFactories.JASON_BLOCKER_TO_BURN, blocker.id());
        }
        // Lucas Halton (200868): once/turn eligible to burn 1 blood to unlock before combat if locked by block
        if (blocker != null && !blocker.isContested()
                && "200868".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))
                && blocker.optionalBoolean(Attributes.LOCKED, false)
                && !blocker.isUsedThisTurn("200868:block_stay_unlocked")) {
            blocker.set(VampireWave10GFactories.LUCAS_BLOCK_UNLOCK_READY, true);
        }
        lockGracisFailedBlockers(game, action);
    }

    // =========================================================================
    // Combat Hooks (CombatView)
    // =========================================================================

    /**
     * Returns any temporary hand-size bonus granted to {@code combatant}'s controller while
     * {@code combatant} is in combat.
     *
     * @param game      current game instance
     * @param combatant acting or defending combatant view
     * @return hand-size bonus during combat ({@code >= 0})
     */
    public static int combatHandSizeBonus(Game game, View combatant) {
        if (game == null || combatant == null || combatant.isContested()) {
            return 0;
        }
        // Dancin' Dana (200314 ADV) [MERGED] & Henri Lavenant (200589): +1 hand size while in combat
        String cardId = combatant.optionalString(Attributes.CARD_ID).orElse(null);
        if ("200589".equals(cardId)
                || (combatant.optionalBoolean(Attributes.MERGED, false) && "200314".equals(cardId))) {
            return 1;
        }
        return 0;
    }

    /**
     * Tests whether {@code striker} has an innate conditional first-strike ability against
     * {@code opposing}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking minion view, may be null
     * @param opposing opposing minion view, may be null
     * @return {@code true} if innate first strike applies
     */
    public static boolean hasInnateFirstStrike(Game game, CombatView combat, View striker, View opposing) {
        if (game == null || striker == null || opposing == null || striker.isContested()) {
            return false;
        }
        // Wise Frog (201472): strikes with first strike in combat with a younger vampire
        if ("201472".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            return CardRequirements.isVampire().test(game, opposing)
                    && opposing.integerValue(Attributes.CAPACITY, 0).value()
                            < striker.integerValue(Attributes.CAPACITY, 0).value();
        }
        return false;
    }

    /**
     * Returns extra hand-strike damage granted by {@code strikerId}'s vampire special text
     * (e.g., {@code Harry Reese}'s {@code +1} damage against non-mortal allies).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @return hand-strike damage delta
     */
    public static int handStrikeDamageBonus(Game game, CombatView combat, UUID strikerId) {
        if (game == null || combat == null || strikerId == null || !game.hasView(strikerId)) {
            return 0;
        }
        View striker = game.getView(strikerId);
        if (striker.isContested()) {
            return 0;
        }
        // Harry Reese (200574): damage-dealing strikes against non-mortal allies are at +1 damage
        if ("200574".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))
                && isOpposingNonMortalAlly(game, combat, strikerId)) {
            return 1;
        }
        // Adonai (200014): +1 strength when in combat with a Tremere
        if ("200014".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID oppId = combat.opposingMinionId(strikerId);
            if (oppId != null && game.hasView(oppId)
                    && CardRequirements.hasClan("Tremere").test(game, game.getView(oppId))) {
                return 1;
            }
        }
        return 0;
    }

    private static boolean isOpposingNonMortalAlly(Game game, CombatView combat, UUID strikerId) {
        if (combat == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(strikerId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        if (!CardRequirements.isAlly().test(game, opp)) {
            return false;
        }
        String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return subtype == null || !subtype.toLowerCase(Locale.ROOT).contains("mortal");
    }

    /**
     * Returns extra weapon-strike damage granted by {@code striker}'s vampire special text when
     * striking with {@code weapon}.
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return signed damage delta to apply to positive weapon damage packets
     */
    public static int weaponStrikeDamageBonus(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        if (game == null || striker == null || weapon == null || striker.isContested()) {
            return 0;
        }
        String strikerId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        int bonus = 0;
        // Nuriel (201069): +1 damage with melee weapons
        if ("201069".equals(strikerId) && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE) {
            bonus += 1;
        }
        // Jaroslav Pascek (200678): +2 damage with melee weapons
        if ("200678".equals(strikerId) && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE) {
            bonus += 2;
        }
        // Casino Reeds (200252): +1 damage with ranged strikes (even at close range)
        if ("200252".equals(strikerId)
                && weapon.strike().allowedRanges().contains(CombatRange.LONG)) {
            bonus += 1;
        }
        // Joaquin Murietta (200708): at long range, strikes with guns (ranged weapons) are at +1 damage
        if ("200708".equals(strikerId)
                && combat != null
                && combat.range() == CombatRange.LONG
                && weapon.weaponType() == WeaponDefinition.WeaponType.RANGED) {
            bonus += 1;
        }
        // Harry Reese (200574): +1 damage on damage-dealing strikes against non-mortal allies
        if ("200574".equals(strikerId) && isOpposingNonMortalAlly(game, combat, striker.id())) {
            bonus += 1;
        }
        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage
        if ("200958".equals(strikerId) && combat != null && combat.range() == CombatRange.LONG) {
            bonus -= 1;
        }
        return bonus;
    }

    /**
     * Returns extra strike damage granted by {@code striker}'s vampire special text when resolving
     * a non-weapon effect {@link StrikeDefinition} that inflicts positive damage (e.g.,
     * {@code Casino Reeds}'s {@code +1} damage with ranged strikes).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param striker   striking minion view
     * @param strikeDef resolved strike definition
     * @return signed damage delta to apply to positive strike damage packets
     */
    public static int effectStrikeDamageBonus(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        if (game == null || striker == null || strikeDef == null || striker.isContested()) {
            return 0;
        }
        String strikerId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        int bonus = 0;
        // Casino Reeds (200252): +1 damage with ranged strikes (even at close range)
        if ("200252".equals(strikerId)
                && strikeDef.allowedRanges().contains(CombatRange.LONG)) {
            bonus += 1;
        }
        // Harry Reese (200574): +1 damage on damage-dealing strikes against non-mortal allies
        if ("200574".equals(strikerId) && isOpposingNonMortalAlly(game, combat, striker.id())) {
            bonus += 1;
        }
        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage
        if ("200958".equals(strikerId) && combat != null && combat.range() == CombatRange.LONG) {
            bonus -= 1;
        }
        return bonus;
    }

    /**
     * Returns the number of aggravated damage points inflicted on {@code target} in {@code combat}
     * that are converted to normal damage by {@code target}'s vampire special text (recording
     * per-combat usage state on {@code combat}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param target   damaged minion view
     * @param aggTotal incoming aggravated damage total
     * @return points converted from aggravated to normal ({@code 0..aggTotal})
     */
    public static int aggravatedConvertedToNormal(Game game, CombatView combat, View target, int aggTotal) {
        if (game == null || combat == null || target == null || aggTotal <= 0 || target.isContested()) {
            return 0;
        }
        // Merrill Molitor (200979): once each combat, treat 1 aggravated damage inflicted on him as normal damage
        if ("200979".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !combat.optionalBoolean(Attributes.MERRILL_AGG_TREATED_NORMAL, false)) {
            combat.set(Attributes.MERRILL_AGG_TREATED_NORMAL, true);
            return 1;
        }
        // Jalan-Aajav (200667) & Karsh (200757): once/round burned 1 blood to treat aggravated damage as normal
        if (combat.id().toString().equals(target.optionalString(VampireWave10GFactories.AGG_NORMAL_COMBAT).orElse(null))
                && target.optionalInteger(VampireWave10GFactories.AGG_NORMAL_ROUND, 0) == combat.round()) {
            return aggTotal;
        }
        return 0;
    }

    /**
     * Tests whether {@code minionId}'s hand strikes deal aggravated damage due to vampire special
     * text (e.g., {@code Étienne Fauberge} in combat with a Baali or Ministry).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minionId striking minion UUID
     * @return {@code true} if hand strikes are aggravated
     */
    public static boolean isHandStrikeAggravated(Game game, CombatView combat, UUID minionId) {
        if (game == null || combat == null || minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View striker = game.getView(minionId);
        if (striker.isContested() || !"200439".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(minionId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        return CardRequirements.hasClan("Baali").test(game, opp)
                || CardRequirements.hasClan("Ministry").test(game, opp);
    }

    /**
     * Returns additional blood stolen by {@code striker} when resolving a blood-stealing strike
     * backed by {@code source} / {@code strikeId} ({@code Ardan Lane} {@code 200128}: {@code +1}
     * blood on {@code [tha]} blood-steal strikes).
     *
     * @param game     current game instance
     * @param striker  striking minion view
     * @param source   backing strike source view, may be null
     * @param strikeId strike definition identifier, may be null
     * @return non-negative extra blood stolen
     */
    public static int stealBloodStrikeBonus(Game game, View striker, View source, String strikeId) {
        if (game == null || striker == null || striker.isContested()) {
            return 0;
        }
        // Ardan Lane (200128): steals +1 additional blood with a strike requiring Blood Sorcery [tha]
        if ("200128".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            Card card = null;
            if (source != null) {
                card = source.optionalCard()
                        .or(() -> source.optionalString(Attributes.CARD_ID).map(id -> safeCardById(game, id)))
                        .or(() -> source.optionalId(Attributes.SOURCE_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .flatMap(View::optionalCard))
                        .orElse(null);
            }
            if (card == null && strikeId != null && !strikeId.isBlank()) {
                int colon = strikeId.indexOf(':');
                String prefix = colon > 0 ? strikeId.substring(0, colon) : strikeId;
                card = safeCardById(game, prefix);
            }
            if (card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                    && !card.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return 1;
            }
        }
        return 0;
    }

    private static Card safeCardById(Game game, String id) {
        if (game == null || id == null || id.isBlank()) {
            return null;
        }
        try {
            return game.cards().byId(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Tests whether {@code target} is immune to {@code packet} due to vampire special text
     * ({@code Helena (ADV)} {@code 200587} {@code [MERGED]} immune to damage from demons).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage is ignored completely
     */
    public static boolean isImmuneToDamage(Game game, CombatView combat, DamagePacket packet, View target) {
        if (game == null || packet == null || target == null || target.isContested()) {
            return false;
        }
        // Helena (ADV) (200587) [MERGED]: immune to damage from demons
        if ("200587".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && target.optionalBoolean(Attributes.MERGED, false)) {
            UUID sourceId = packet.sourceEntityId();
            if (sourceId != null && game.hasView(sourceId)) {
                View source = game.getView(sourceId);
                return source.optionalCard().map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    if (sub != null && sub.toLowerCase(Locale.ROOT).contains("demon")) {
                        return true;
                    }
                    String name = c.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("demon");
                }).orElse(false);
            }
        }
        return false;
    }

    /**
     * Tests whether a normal damage packet inflicted on {@code target} is upgraded to aggravated
     * by vampire special text (e.g., {@code Selena} taking damage from a werewolf).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage should be upgraded to aggravated
     */
    public static boolean shouldUpgradeDamageToAggravated(
            Game game, CombatView combat, DamagePacket packet, View target) {
        if (game == null || packet == null || target == null || target.isContested()) {
            return false;
        }
        // Selena (201261): damage inflicted on Selena by a werewolf is aggravated
        if (!"201261".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        UUID sourceId = packet.sourceEntityId();
        if (sourceId == null || !game.hasView(sourceId)) {
            return false;
        }
        View source = game.getView(sourceId);
        return source.optionalCard().map(c -> {
            String sub = c.get(Card.SUBTYPE);
            if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
                return true;
            }
            String name = c.name();
            return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
        }).orElse(false);
    }

    // =========================================================================
    // Referendum Hooks (ReferendumView)
    // =========================================================================

    /**
     * Tests whether {@code minion} is forbidden from casting votes or ballots in {@code referendum}
     * by a vampire special rule.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots
     */
    public static boolean isMinionForbiddenFromVoting(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null) {
            return false;
        }
        // Legba (200828): Ministries controlled by other Methuselahs cannot cast votes or ballots in referendums called by Legba
        Optional<View> callerMinion = referendum.callingMinionId().filter(game::hasView).map(game::getView);
        return callerMinion.isPresent()
                && !callerMinion.get().isContested()
                && "200828".equals(callerMinion.get().optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.hasClan("Ministry").test(game, minion)
                && !referendum.callingPlayerId().equals(minion.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    /**
     * Computes bonus votes granted to {@code minion} in {@code referendum} by vampire special rules.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @return bonus vote count
     */
    public static int minionReferendumVoteBonus(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null || minion.isContested()) {
            return 0;
        }
        int bonus = 0;
        String cardId = minion.optionalString(Attributes.CARD_ID).orElse(null);
        boolean isCaller = referendum.callingMinionId().map(minion.id()::equals).orElse(false);
        // Imanna (200630): +1 vote in referendums she calls
        if ("200630".equals(cardId) && isCaller) {
            bonus += 1;
        }
        // Eze, The Demon Prince (200448): +1 additional vote
        if ("200448".equals(cardId)) {
            bonus += 1;
        }
        // Carter (201793): +1 vote per other ready controlled Primogen in referendums he calls
        if ("201793".equals(cardId) && isCaller) {
            UUID ctrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId != null) {
                bonus += (int) game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.id().equals(minion.id()))
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN)
                        .count();
            }
        }
        // Anastasz di Zagreb (200078): -1 vote from Justicar title if any other Justicar is ready
        if ("200078".equals(cardId)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR) {
            boolean otherJusticarReady = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && !v.id().equals(minion.id())
                            && CardRequirements.isVampire().test(game, v)
                            && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR);
            if (otherJusticarReady) {
                bonus -= 1;
            }
        }
        // Maldavis (ADV) (200904): Primogen get +1 vote in referendums called by Maldavis
        if (!minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                && referendum.callingMinionId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(caller -> !caller.isContested()
                                && "200904".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            bonus += 1;
        }
        // Karsh (ADV) (200758): +3 votes in blood hunt referendums; [MERGED] Imperator (3 votes)
        if ("200758".equals(cardId)) {
            if (referendum.isBloodHunt()) {
                bonus += 3;
            }
            if (minion.optionalBoolean(Attributes.MERGED, false)) {
                bonus += 3;
            }
        }
        // Mithras (201001): +2 votes
        if ("201001".equals(cardId)) {
            bonus += 2;
        }
        return bonus;
    }

    /**
     * Fires vampire reactions when any Methuselah burns The Edge for a vote during a referendum.
     *
     * @param game            current game instance
     * @param referendum      active referendum view
     * @param burningPlayerId Methuselah who burned The Edge
     */
    public static void onEdgeBurnedForVote(Game game, ReferendumView referendum, UUID burningPlayerId) {
        if (game == null) {
            return;
        }
        // Melissa Barton (200973): gains 1 blood whenever any Methuselah burns The Edge for a vote (even in torpor)
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "200973".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(melissa -> StandardGameActions.gainBloodCapped(melissa, 1));
    }

    /**
     * Returns the ready, uncontested entity UUID of {@code Astrid Thomas} ({@code 200148}) if she
     * is in play and eligible to align Tremere votes at referendum tally.
     *
     * @param game current game instance
     * @return optional UUID of Astrid Thomas
     */
    public static Optional<UUID> findActiveAstridThomas(Game game) {
        if (game == null) {
            return Optional.empty();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200148".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .findFirst();
    }

    /**
     * Computes Methuselah-level bonus votes granted to {@code playerId} in {@code referendum} by
     * vampire special rules (e.g., {@code Ilyana Ravidovich}'s {@code +2} votes for her controller
     * in any Blood Hunt referendum called on her).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param playerId   Methuselah UUID
     * @return bonus vote count
     */
    public static int playerReferendumVoteBonus(Game game, ReferendumView referendum, UUID playerId) {
        if (game == null || referendum == null || playerId == null) {
            return 0;
        }
        boolean isBloodHunt = referendum.isBloodHunt()
                || StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(referendum.definition().id());
        // Ilyana Ravidovich (200629): controller gets +2 votes in any referendum to call a blood hunt on Ilyana
        if (isBloodHunt
                && referendum.targetMinion()
                        .filter(t -> !t.isContested())
                        .filter(t -> "200629".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .filter(t -> playerId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .isPresent()) {
            return 2;
        }
        return 0;
    }

    /**
     * Computes bonus votes in favor added to {@code referendum} by vampire special text (e.g.,
     * {@code Styles Margs}'s {@code +2} votes in favor on a Blood Hunt called on him).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @return non-negative extra votes in favor
     */
    public static int referendumExtraVotesFor(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return 0;
        }
        boolean isBloodHunt = referendum.isBloodHunt()
                || StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(referendum.definition().id());
        if (isBloodHunt
                && referendum.targetMinion()
                        .filter(t -> !t.isContested())
                        .filter(t -> "201321".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            return 2;
        }
        return 0;
    }

    /**
     * Captures ready uncontested {@code Donald Cargill} ({@code 200365}) entities whose controller's
     * predator called {@code referendum}, prior to referendum effects resolving (so Donald still
     * burns 1 blood even if the predator is ousted by the referendum).
     *
     * @param game       current game instance
     * @param referendum resolving referendum view
     * @return list of matching Donald Cargill entity UUIDs
     */
    public static List<UUID> findDonaldsForPredatorReferendum(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return List.of();
        }
        UUID callerId = referendum.callingPlayerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200365".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> {
                    UUID ctrlId = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (ctrlId == null) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(ctrlId);
                    return ctrl != null && !ctrl.isOusted()
                            && ctrl.predator() != null
                            && callerId.equals(ctrl.predator().id());
                })
                .map(View::id)
                .toList();
    }

    /**
     * Fires vampire triggers after a referendum is tallied and its effects have resolved
     * ({@code Carlak} blood gain per Methuselah casting 0 FOR and &gt;= 1 AGAINST, and
     * {@code Donald Cargill} burning 1 blood when a predator's referendum passes).
     *
     * @param game       current game instance
     * @param referendum resolved referendum view
     * @param outcome    resolved referendum outcome
     * @param wasTallied {@code true} if votes were tallied (not auto-passed or forced-failed)
     * @param donaldIds  pre-captured Donald Cargill UUIDs from {@link #findDonaldsForPredatorReferendum}
     */
    public static void onReferendumResolved(
            Game game,
            ReferendumView referendum,
            ReferendumOutcome outcome,
            boolean wasTallied,
            List<UUID> donaldIds) {
        if (game == null || referendum == null) {
            return;
        }
        // Carlak (200244): gains 1 blood for each Methuselah casting 0 votes FOR and >= 1 vote AGAINST
        if (wasTallied && game.view().players() != null) {
            int opposingVoters = 0;
            for (PlayerView pv : game.view().players()) {
                int votesFor = referendum.votesCastByPlayer(pv.id(), VoteSide.FOR);
                int votesAgainst = referendum.votesCastByPlayer(pv.id(), VoteSide.AGAINST);
                if (votesFor == 0 && votesAgainst >= 1) {
                    opposingVoters++;
                }
            }
            if (opposingVoters > 0) {
                int gain = opposingVoters;
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> "200244".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(carlak -> StandardGameActions.gainBloodCapped(carlak, gain));
            }
        }
        // Donald Cargill (200365): burns 1 blood after a referendum called by your predator passes
        if (outcome == ReferendumOutcome.PASSED && donaldIds != null) {
            for (UUID donaldId : donaldIds) {
                if (!game.hasView(donaldId)) {
                    continue;
                }
                View donald = game.getView(donaldId);
                if (donald.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !donald.isContested()
                        && donald.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(donald, 1);
                }
            }
        }
        // Xaviar (ADV) (201478) & Antonio Delgado (200117): passed political action unlock flags
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinionId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .ifPresent(caller -> {
                        String cid = caller.optionalString(Attributes.CARD_ID).orElse(null);
                        if ("201478".equals(cid)) {
                            caller.set(VampireWave10EFactories.XAVIAR_UNLOCK_READY, true);
                        } else if ("200117".equals(cid)) {
                            caller.set(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, true);
                        }
                    });
        }
        // Alvaro, The Scion of Angelica (200063): after political action resolves, if abstained (even in torpor), may gain 2 blood
        game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "200063".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> referendum.votesCastByMinion(v.id()) == 0
                        && referendum.ballotsCastByMinion(v.id()) == 0)
                .toList()
                .forEach(alvaro -> alvaro.set(VampireWave11AFactories.ALVARO_ABSTAIN_READY, true));
        // Hartmut Stover (200575): any vampire casting votes or ballots against a referendum called by Hartmut burns 1 blood
        if (wasTallied) {
            boolean calledByHartmut = referendum.callingMinionId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> !v.isContested()
                            && "200575".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            if (calledByHartmut) {
                referendum.castVotes().stream()
                        .filter(cv -> cv.side() == VoteSide.AGAINST && cv.sourceId() != null)
                        .map(ReferendumView.CastVote::sourceId)
                        .distinct()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> v.isInPlay() && CardRequirements.isVampire().test(game, v))
                        .forEach(voter -> {
                            if (voter.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(voter, 1);
                            }
                        });
            }
        }
    }

    /**
     * Fires vampire reactions when an Investment master card enters play ({@code Alan Sovereign}
     * {@code 200040}: add 1 additional counter from the blood bank).
     *
     * @param game       current game instance
     * @param playedCard newly played Investment card view
     */
    public static void onInvestmentPlayed(Game game, View playedCard) {
        if (game == null || playedCard == null || !playedCard.isInPlay()) {
            return;
        }
        UUID ctrlId = playedCard.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return;
        }
        int alanCount = (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200040".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        if (alanCount > 0) {
            playedCard.set(Attributes.BLOOD, playedCard.optionalInteger(Attributes.BLOOD, 0) + alanCount);
        }
    }

    /**
     * Fires vampire reactions immediately after a {@link GameActionView} finishes evaluating
     * ({@code Jesse Menks} {@code 200698}, {@code Marcel de Breau} {@code 200909}, and
     * {@code Ira Rivers} {@code 200639}).
     *
     * @param game           current game instance
     * @param actionView     evaluated game action view
     * @param controllerView acting controller view
     */
    public static void onGameActionEvaluated(Game game, GameActionView actionView, View controllerView) {
        if (game == null || actionView == null) {
            return;
        }
        // Rachel Brandywine (201148): track cards discarded during controller's discard phase
        if (StandardGameActions.DISCARD_CARD.equals(actionView.definition().id())
                && game.view().phase() == Phase.DISCARD
                && controllerView != null) {
            UUID discardedId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
            UUID playerId = controllerView.id();
            if (discardedId != null && playerId.equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201148".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .forEach(rachel -> VampireWave10IFactories.appendCardId(
                                rachel, VampireWave10IFactories.RACHEL_DISCARDED_CARDS, discardedId));
            }
        }
        Card playedCard = actionView.provider().flatMap(View::optionalCard).orElse(null);
        if (playedCard == null) {
            return;
        }
        UUID playedCardEntityId = actionView.provider().map(View::id).orElse(null);
        // Henry Taylor (200590) & Nedal, The Careless (201040): track combat cards played by subject
        if (actionView.definition().type() == GameActionType.COMBAT && playedCardEntityId != null) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(s -> !s.isContested())
                    .ifPresent(sub -> {
                        String subCardId = sub.optionalString(Attributes.CARD_ID).orElse(null);
                        if ("200590".equals(subCardId)) {
                            VampireWave10IFactories.appendCardId(
                                    sub, VampireWave10IFactories.HENRY_COMBAT_CARDS, playedCardEntityId);
                        } else if ("201040".equals(subCardId) && controllerView instanceof PlayerView ctrl) {
                            ctrl.set(VampireWave10IFactories.NEDAL_DELAYED_DRAWS,
                                    ctrl.optionalInteger(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, 0) + 1);
                        }
                    });
        }
        // Marthe Dizier (200942): record cards she plays during combat
        if (game.view().currentCombat().isPresent() && playedCardEntityId != null) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(s -> !s.isContested())
                    .filter(s -> "200942".equals(s.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(marthe -> VampireWave10IFactories.appendCardId(
                            marthe, VampireWave10IFactories.MARTHE_COMBAT_CARDS, playedCardEntityId));
        }
        // Yseult (201492): flag when Yseult plays a card requiring Melpominee [mel]
        if (playedCard.get(Disciplines.MELPOMINEE) != null && !playedCard.get(Disciplines.MELPOMINEE).isBlank()) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(s -> !s.isContested())
                    .filter(s -> "201492".equals(s.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(yseult -> yseult.set(VampireWave10IFactories.YSEULT_MEL_PLAYED, true));
        }
        // Jesse Menks (200698): if controller plays a Gehenna card and Jesse is ready, Jesse unlocks
        if (playedCard.isGehenna() && controllerView != null) {
            UUID playerId = controllerView.id();
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200698".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(jesse -> jesse.set(Attributes.LOCKED, false));
        }
        // Marcel de Breau (200909): after a Gehenna event is played, controller with The Edge can gain 1 pool
        if (playedCard.isGehenna() && actionView.definition().type() == GameActionType.EVENT) {
            UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
            if (edgeHolder != null) {
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> edgeHolder.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "200909".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .forEach(marcel -> marcel.set(VampireWave10HFactories.MARCEL_POOL_READY, true));
            }
        }
        // Ira Rivers (200639): when Ira plays a card requiring Auspex [aus], controller may draw 1 extra card & discard down
        if (playedCard.get(Disciplines.AUSPEX) != null && !playedCard.get(Disciplines.AUSPEX).isBlank()) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(s -> !s.isContested())
                    .filter(s -> "200639".equals(s.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(ira -> ira.set(VampireWave10HFactories.IRA_EXTRA_DRAW_READY, true));
        }
    }

    // =========================================================================
    // Event & State-Check Hooks (GameEventHandler)
    // =========================================================================

    /**
     * Enforces vampire state-based invariants during {@code handleCheckGameState}.
     *
     * @param game current game instance
     */
    public static void onCheckGameState(Game game) {
        if (game == null) {
            return;
        }
        // Grotesque (200541): remove from game if controller no longer controls its bound location
        List<View> grotesques = game.views()
                .filter(View::isInPlay)
                .filter(v -> "200541".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View g : grotesques) {
            UUID locId = g.optionalId(Attributes.GROTESQUE_LOCATION).orElse(null);
            if (locId == null) {
                continue;
            }
            UUID ctrlId = g.optionalId(Attributes.CONTROLLER).orElse(null);
            boolean stillControlled = game.hasView(locId)
                    && game.getView(locId).isInPlay()
                    && ctrlId != null
                    && ctrlId.equals(game.getView(locId).optionalId(Attributes.CONTROLLER).orElse(null));
            if (!stillControlled) {
                g.burn(Region.REMOVED);
            }
        }
        // Al-Muntathir, God's Witness (200038): burn if controller controls 4 or more True Brujah
        List<View> alMuntathirs = game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "200038".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View al : alMuntathirs) {
            UUID ctrlId = al.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId == null) {
                continue;
            }
            long trueBrujahCount = game.views()
                    .filter(View::isInPlay)
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> CardRequirements.isVampire().test(game, v))
                    .filter(v -> CardRequirements.hasClan("True Brujah").test(game, v))
                    .count();
            if (trueBrujahCount >= 4) {
                al.burn(Region.ASH_HEAP);
            }
        }
        // Obaluaye (201070): burn if controller controls 4 or more Salubri
        List<View> obaluayes = game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "201070".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View ob : obaluayes) {
            UUID ctrlId = ob.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId == null) {
                continue;
            }
            long salubriCount = game.views()
                    .filter(View::isInPlay)
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> CardRequirements.isVampire().test(game, v))
                    .filter(v -> CardRequirements.hasClan("Salubri").test(game, v))
                    .count();
            if (salubriCount >= 4) {
                ob.burn(Region.ASH_HEAP);
            }
        }
        // Smallpox Griet (201299): burn all pox counters when Smallpox leaves the ready region
        boolean smallpoxReady = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && "201299".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!smallpoxReady) {
            game.views()
                    .filter(v -> v.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) > 0)
                    .toList()
                    .forEach(v -> v.set(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, (String) null));
        }
        // Dr. Solomon Grey (200383): burn 1 pool as Solomon enters play (before contest)
        List<View> solomons = game.views()
                .filter(View::isInPlay)
                .filter(v -> "200383".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(VampireWave9BFactories.SOLOMON_ENTER_PLAY_PAID, false))
                .toList();
        for (View sol : solomons) {
            sol.set(VampireWave9BFactories.SOLOMON_ENTER_PLAY_PAID, true);
            UUID ctrlId = sol.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId != null) {
                PlayerView ctrl = game.view().player(ctrlId);
                if (ctrl != null) {
                    StandardGameActions.payPool(game, ctrl, 1);
                }
            }
        }
        // Joseph DiGiaccomo (200722): unlock Joseph after any Methuselah puts a master location in play
        List<View> newMasterLocations = game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.optionalBoolean(VampireWave9BFactories.LOCATION_ENTERED_TRACKED, false))
                .filter(v -> v.optionalCard()
                        .map(c -> c.isLocation() && "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .toList();
        if (!newMasterLocations.isEmpty()) {
            for (View loc : newMasterLocations) {
                loc.set(VampireWave9BFactories.LOCATION_ENTERED_TRACKED, true);
            }
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200722".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(joseph -> joseph.set(Attributes.LOCKED, false));
        }
        // Paolo Sardenzo (201092): as a wraith enters play, Paolo gains 1 blood
        List<View> newWraiths = game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.optionalBoolean(VampireWave9DFactories.WRAITH_ENTERED_TRACKED, false))
                .filter(v -> {
                    String sub = v.optionalString(Card.SUBTYPE)
                            .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                            .orElse("");
                    return "Wraith".equalsIgnoreCase(sub);
                })
                .toList();
        if (!newWraiths.isEmpty()) {
            for (View wraith : newWraiths) {
                wraith.set(VampireWave9DFactories.WRAITH_ENTERED_TRACKED, true);
            }
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "201092".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(paolo -> StandardGameActions.gainBloodCapped(paolo, newWraiths.size()));
        }
        // Lynn Thompson (200893): cannot have a haven (any haven attached to her is burned)
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "200893".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(lynn -> {
                    for (View att : List.copyOf(lynn.attachedViews())) {
                        if (att.isInPlay() && att.optionalCard()
                                .map(c -> "Haven".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                .orElse(false)) {
                            lynn.detachView(att);
                            att.burn(Region.ASH_HEAP);
                        }
                    }
                });
        // Johann Matheson (200712): Ecstasy, The Jones, and XTC-Laced Blood cannot attach/target him
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "200712".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(johann -> {
                    for (View att : List.copyOf(johann.attachedViews())) {
                        if (att.isInPlay() && att.optionalString(Attributes.CARD_ID)
                                .map(JOHANN_FORBIDDEN_CARDS::contains)
                                .orElse(false)) {
                            johann.detachView(att);
                            att.burn(Region.ASH_HEAP);
                        }
                    }
                });
        // Seterpenre (201269): mark enter-play master discipline search once before contest
        game.views()
                .filter(View::isInPlay)
                .filter(v -> "201269".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(VampireWave9EFactories.SETERPENRE_ENTER_SEEN, false))
                .toList()
                .forEach(seter -> {
                    seter.set(VampireWave9EFactories.SETERPENRE_ENTER_SEEN, true);
                    seter.set(VampireWave9EFactories.SETERPENRE_ENTER_PENDING, true);
                });
        // Verbruch (201436): mark enter-play Tremere crypt search once before contest
        game.views()
                .filter(View::isInPlay)
                .filter(v -> "201436".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(VampireWave9EFactories.VERBRUCH_ENTER_SEEN, false))
                .toList()
                .forEach(verbruch -> {
                    verbruch.set(VampireWave9EFactories.VERBRUCH_ENTER_SEEN, true);
                    verbruch.set(VampireWave9EFactories.VERBRUCH_ENTER_PENDING, true);
                });
        // Hagar Stone (200560): release delayed card replacement once Hagar locks or leaves ready
        game.views()
                .filter(v -> "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalBoolean(VampireWave9FFactories.HAGAR_DELAYED_DRAW, false))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || v.isContested()
                        || v.optionalBoolean(Attributes.LOCKED, false))
                .toList()
                .forEach(hagar -> {
                    hagar.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, (String) null);
                    hagar.optionalId(Attributes.CONTROLLER)
                            .ifPresent(ctrlId -> GameEventHandler.enqueueDrawToHandSize(game, ctrlId));
                });
    }

    /**
     * Tests whether card replacement for {@code playerId} is currently delayed by an unlocked
     * {@code Hagar Stone} ({@code 200560}) during their turn, marking Hagar so replacement occurs
     * when he locks or the turn ends.
     *
     * @param game     current game instance
     * @param playerId Methuselah attempting to replace cards
     * @return {@code true} if replacement should be skipped until Hagar locks or turn ends
     */
    public static boolean shouldDelayCardReplacement(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return false;
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (!playerId.equals(activePlayerId) || game.view().phase() == Phase.DISCARD) {
            return false;
        }
        List<View> unlockedHagars = game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        if (unlockedHagars.isEmpty()) {
            return false;
        }
        unlockedHagars.forEach(h -> h.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, true));
        return true;
    }

    /**
     * Releases any delayed card replacements for {@code endingPlayerId} after their turn ends
     * ({@code Hagar Stone}).
     *
     * @param game           current game instance
     * @param endingPlayerId Methuselah whose turn just ended, may be null
     */
    public static void onEndOfTurn(Game game, UUID endingPlayerId) {
        if (game == null || endingPlayerId == null) {
            return;
        }
        List<View> pendingHagars = game.views()
                .filter(v -> "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> endingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(VampireWave9FFactories.HAGAR_DELAYED_DRAW, false))
                .toList();
        if (!pendingHagars.isEmpty()) {
            pendingHagars.forEach(h -> h.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, (String) null));
            GameEventHandler.enqueueDrawToHandSize(game, endingPlayerId);
        }
    }

    /**
     * Tests whether {@code card} is treated as a trifle by a ready uncontested vampire in play
     * ({@code Reiner Stoschka}: master discipline cards can be played as trifles).
     *
     * @param game     current game instance
     * @param playerId Methuselah playing the card
     * @param card     master card definition
     * @return {@code true} if treated as a trifle
     */
    public static boolean isCardTreatedAsTrifle(Game game, UUID playerId, Card card) {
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
     * Computes the effective replacement draw cap for {@code player}, accounting for
     * {@code Nedal, The Careless} ({@code 201040}) delaying combat-card replacement until
     * controller's next unlock phase.
     *
     * @param game   current game instance
     * @param player Methuselah drawing to hand size
     * @return effective hand-size target for automatic card replacement
     */
    public static int effectiveReplacementHandSize(Game game, PlayerView player) {
        if (player == null) {
            return 0;
        }
        int base = player.effectiveHandSize();
        int delayed = player.optionalInteger(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, 0);
        return Math.max(0, base - Math.max(0, delayed));
    }

    /**
     * Fires vampire hooks immediately after {@code player} draws or replaces a card:
     * {@code Slag} ({@code 201298}) referendum reveal, {@code Blackhorse Tanner} ({@code 200204})
     * once-per-turn bottom-and-redraw tracking, and {@code Yseult} ({@code 201492}) Melpominee
     * replacement extra-draw trigger.
     *
     * @param game   current game instance
     * @param player Methuselah who just drew a replacement card
     * @param drawn  the newly drawn replacement card view
     */
    public static void onCardReplaced(Game game, PlayerView player, CardView drawn) {
        if (game == null || player == null || drawn == null) {
            return;
        }
        UUID playerId = player.id();
        // Blackhorse Tanner (200204): remember just-drawn card for optional once/turn bottom & redraw
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200204".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.isUsedThisTurn("200204:bottom_redraw"))
                .forEach(bh -> bh.set(VampireWave10IFactories.BLACKHORSE_LAST_DRAWN, drawn.id()));
        // Yseult (201492): after replacing a [mel] card Yseult played, unlock optional +1 draw
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "201492".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalBoolean(VampireWave10IFactories.YSEULT_MEL_PLAYED, false))
                .forEach(yseult -> {
                    yseult.set(VampireWave10IFactories.YSEULT_MEL_PLAYED, (String) null);
                    yseult.set(VampireWave10IFactories.YSEULT_EXTRA_DRAW_READY, true);
                });
        if (game.view().currentReferendum().isEmpty()) {
            return;
        }
        String drawnName = drawn.optionalCard().map(Card::name).orElse(drawn.id().toString());
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "201298".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(slag -> {
                    slag.set(VampireWave9FFactories.SLAG_LAST_REVEALED_CARD, drawn.id());
                    slag.set(VampireWave9FFactories.SLAG_LAST_REVEALED_NAME, drawnName);
                    slag.optionalId(Attributes.CONTROLLER).ifPresent(slagCtrl ->
                            game.view().recordActionStatusLog(
                                    slagCtrl,
                                    slag.id(),
                                    "slag_reveal_replacement",
                                    "Slag: referendum replacement revealed",
                                    drawnName));
                });
    }

    /**
     * Fires vampire hooks immediately before {@code permanent} is burned and its in-play attributes
     * are reset ({@code Monty Coven} gaining Bishop/Priscus eligibility after burning a titled
     * vampire).
     *
     * @param game         current game instance
     * @param permanent    permanent being burned
     * @param targetRegion destination region ({@link Region#ASH_HEAP} or {@link Region#REMOVED})
     */
    public static void onPermanentBurning(Game game, View permanent, Region targetRegion) {
        if (game == null || permanent == null
                || (targetRegion != Region.ASH_HEAP && targetRegion != Region.REMOVED)
                || !CardRequirements.isVampire().test(game, permanent)) {
            return;
        }
        // Angela Decker (200090): after Angela is burned in combat, controller burns 2 pool
        UUID victimCtrl = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        if ("200090".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && !permanent.isContested()
                && victimCtrl != null
                && game.view().currentCombat().isPresent()) {
            PlayerView ctrl = game.view().player(victimCtrl);
            if (ctrl != null && !ctrl.isOusted()) {
                StandardGameActions.payPool(game, ctrl, Math.min(2, ctrl.pool()));
            }
        }
        // Mina Grotius (200992): whenever a vampire controlled by your predator or prey is burned, Mina gains 3 blood
        if (victimCtrl != null) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> !v.id().equals(permanent.id()))
                    .filter(v -> "200992".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> {
                        UUID minaCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                        if (minaCtrl == null || minaCtrl.equals(victimCtrl)) {
                            return false;
                        }
                        PlayerView mp = game.view().player(minaCtrl);
                        if (mp == null || mp.isOusted()) {
                            return false;
                        }
                        boolean isPrey = mp.prey() != null && victimCtrl.equals(mp.prey().id());
                        boolean isPred = mp.predator() != null && victimCtrl.equals(mp.predator().id());
                        return isPrey || isPred;
                    })
                    .toList()
                    .forEach(mina -> StandardGameActions.gainBloodCapped(mina, 3));
        }
        if (permanent.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            return;
        }
        Title title = permanent.enumValue(Attributes.TITLE, Title.class, null).value();
        if (title == null) {
            return;
        }
        UUID burnerId = game.view().currentCombat()
                .filter(c -> c.isCombatant(permanent.id()))
                .map(c -> c.opposingMinionId(permanent.id()))
                .or(() -> game.view().currentReferendum().isEmpty()
                        ? game.view().currentAction().map(ActionView::actingMinionId)
                        : Optional.empty())
                .orElse(null);
        if (burnerId == null || !game.hasView(burnerId) || burnerId.equals(permanent.id())) {
            return;
        }
        View burner = game.getView(burnerId);
        // Monty Coven (201008): after Monty burns a titled vampire, he can become a Bishop (or Priscus if >= 3 votes)
        if (burner.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !burner.isContested()
                && "201008".equals(burner.optionalString(Attributes.CARD_ID).orElse(null))) {
            burner.set(VampireWave9FFactories.MONTY_PENDING_TITLE_VOTES, title.votes());
        }
    }

    /**
     * Tests whether {@code blocker} skips locking when successfully blocking {@code action}.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view
     * @return {@code true} if {@code blocker} does not lock
     */
    public static boolean shouldSkipBlockerLock(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null || blocker.isContested()) {
            return false;
        }
        String blockerId = blocker.optionalString(Attributes.CARD_ID).orElse(null);
        // Lucas Halton (200868): burned 1 blood instead of locking for successful block
        if ("200868".equals(blockerId)
                && blocker.optionalBoolean(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, false)) {
            blocker.set(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, (String) null);
            return true;
        }
        // Justine, Elder of Dallas (200739): does not lock when successfully blocking a vampire of capacity < 4
        return "200739".equals(blockerId)
                && action.actingMinion()
                        .filter(actor -> CardRequirements.isVampire().test(game, actor))
                        .map(actor -> actor.integerValue(Attributes.CAPACITY, 0).value() < 4)
                        .orElse(false);
    }

    /**
     * Applies vampire triggers and costs when {@code action} resolves with
     * {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param game   current game instance
     * @param action resolved action view
     */
    public static void onActionSucceeded(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.actingMinion().ifPresent(actor -> {
            String actorCardId = actor.optionalString(Attributes.CARD_ID).orElse(null);
            // Daria (201639): directed actions cost her +1 blood
            if (!actor.isContested() && "201639".equals(actorCardId) && action.isDirected()
                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(actor, 1);
            }
            // Étienne Fauberge (200439): actions directed at Étienne cost 1 additional blood
            if (action.isDirected()
                    && action.targetMinion()
                            .filter(t -> t.isInPlay() && !t.isContested()
                                    && "200439".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                            .isPresent()
                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(actor, 1);
            }
            // Ambrosio Luis Monçada (200070): actions directed at Monçada cost 1 additional pool
            if (action.isDirected()
                    && action.targetMinion()
                            .filter(t -> t.isInPlay() && !t.isContested()
                                    && "200070".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                            .isPresent()) {
                PlayerView actingCtrl = actor.controllerId() != null
                        ? game.view().player(actor.controllerId())
                        : null;
                if (actingCtrl != null && actingCtrl.pool() >= 1) {
                    StandardGameActions.payPool(game, actingCtrl, 1);
                }
            }
            // Keegan (201659): once each turn, unlock after successful action requiring a Gangrel
            if (!actor.isContested() && "201659".equals(actorCardId)) {
                boolean requiresGangrel = action.optionalCardId()
                        .map(game.cards()::byId)
                        .map(c -> "Gangrel".equalsIgnoreCase(c.get(Card.CLAN)))
                        .orElse(false);
                if (requiresGangrel) {
                    actor.set(Attributes.KEEGAN_UNLOCK_READY, true);
                }
            }
            // Richard de Worde (201649), The Guardian (201641), Alex Wilkins (200048), Hecate (200580) on successful bleed
            if (action.actionKind() == ActionKind.BLEED) {
                action.targetPlayerId().ifPresent(targetPid -> {
                    if (!actor.isContested() && "201649".equals(actorCardId)) {
                        actor.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, targetPid);
                    }
                    if (!actor.isContested() && "200048".equals(actorCardId)) {
                        actor.set(VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER, targetPid);
                    }
                    if (!actor.isContested() && "200580".equals(actorCardId)) {
                        actor.set(VampireWave9BFactories.HECATE_BLEED_TARGET, targetPid);
                    }
                    // Doctor Streck (200351): after successfully bleeding, target Methuselah discards 1 card at random
                    if (!actor.isContested() && "200351".equals(actorCardId)) {
                        PlayerView targetPlayer = game.view().player(targetPid);
                        if (targetPlayer != null && !targetPlayer.hand().isEmpty()) {
                            List<CardView> targetHand = targetPlayer.hand();
                            CardView victim = targetHand.get(ThreadLocalRandom.current().nextInt(targetHand.size()));
                            victim.moveTo(Region.ASH_HEAP);
                            targetPlayer.reconcile();
                        }
                    }
                    // Lubomira Hradok (200865): skip next unlock if bled Methuselah controls a ready titled vampire
                    if (!actor.isContested() && "200865".equals(actorCardId)) {
                        boolean targetHasReadyTitled = game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isVampire().test(game, v)
                                        && CardRequirements.isTitled().test(game, v));
                        if (targetHasReadyTitled) {
                            actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                        }
                    }
                    // Keller Thiel (200768): if ready and unlocked, bleeding minion burns 1 blood or life
                    boolean kellerActive = game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && "200768".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (kellerActive) {
                        if (CardRequirements.isVampire().test(game, actor)) {
                            if (actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(actor, 1);
                            }
                        } else {
                            int life = actor.optionalInteger(Attributes.LIFE, 0) - 1;
                            if (life <= 0) {
                                actor.burn(Region.ASH_HEAP);
                            } else {
                                actor.set(Attributes.LIFE, life);
                            }
                        }
                    }
                    game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.isContested())
                            .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> "201641".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .forEach(g -> g.set(Attributes.GUARDIAN_RETALIATE_TARGET, actor.id()));
                });
            }
            // Aline Gadeke (201576): burn 1 blood to unlock after another controlled Anarch succeeds
            if (CardRequirements.hasSect(Sect.ANARCH).test(game, actor)) {
                UUID ctrlId = actor.controllerId();
                game.views()
                        .filter(View::isInPlay)
                        .filter(v -> !v.isContested())
                        .filter(v -> !v.id().equals(actor.id()))
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201576".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .forEach(aline -> aline.set(Attributes.ALINE_UNLOCK_READY, true));
            }
            // Shemti (201282): while ready and unlocked, minions take 1 environmental damage after
            // performing a successful action directed at you (or a card you control)
            if (action.isDirected()) {
                UUID targetPid = resolveDirectedTargetPlayerId(action);
                if (targetPid != null && !targetPid.equals(actor.controllerId())) {
                    boolean shemtiActive = game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && "201282".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (shemtiActive) {
                        VampireWave9DFactories.applyOneDamageToMinion(game, actor);
                    }
                }
            }
            // Synner-G (201332): can unlock after successfully equipping with an electronic equipment
            if (!actor.isContested()
                    && "201332".equals(actorCardId)
                    && action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .map(VampireSpecialRules::isElectronicEquipmentCard)
                            .orElse(false)) {
                actor.set(VampireWave9DFactories.SYNNER_G_UNLOCK_READY, true);
            }
            // Eze, The Demon Prince (200448): once each turn (mandatory), unlocks after a successful non-hunt action
            if (!actor.isContested()
                    && "200448".equals(actorCardId)
                    && action.actionKind() != ActionKind.HUNT
                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !actor.optionalBoolean(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, false)) {
                actor.set(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, true);
                actor.set(Attributes.LOCKED, false);
            }
            // Szechenyi Jolán, Mother of Horrors (201333): after successful recruit/employ, can unlock during discard phase
            if (!actor.isContested()
                    && "201333".equals(actorCardId)
                    && isRecruitOrEmployAction(game, action)) {
                actor.set(VampireWave10EFactories.JOLAN_UNLOCK_READY, true);
            }
            // Cock Robin (200284): once per turn, unlocks at end of a successful action requiring Animalism [ani]
            if (!actor.isContested()
                    && "200284".equals(actorCardId)
                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !actor.optionalBoolean(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, false)
                    && actionRequiresDiscipline(game, action, Disciplines.ANIMALISM)) {
                actor.set(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, true);
                actor.set(Attributes.LOCKED, false);
            }
            lockGracisFailedBlockers(game, action);
            // Lord Ephraim Wainwright (200854): move stashed ash-heap copy to hand if action succeeds
            action.optionalId(VampireWave9FFactories.EPHRAIM_STASHED_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                    .ifPresent(stashed -> {
                        PlayerView ctrl = game.view().player(actor.controllerId());
                        if (ctrl != null) {
                            stashed.set(Attributes.INDEX, ctrl.hand().size());
                            stashed.moveTo(Region.HAND);
                            ctrl.reconcile();
                        }
                    });
        });
    }

    private static final Set<String> ELECTRONIC_EQUIP_IDS = Set.of(
            "100287", "101007", "101073", "101398");

    private static boolean isElectronicEquipmentCard(Card card) {
        if (card == null) {
            return false;
        }
        if (ELECTRONIC_EQUIP_IDS.contains(card.id())) {
            return true;
        }
        String lower = card.name() != null ? card.name().toLowerCase(Locale.ROOT) : "";
        return lower.contains("ir goggles")
                || lower.contains("laptop")
                || lower.contains("phased motion")
                || lower.contains("camera phone")
                || lower.contains("cell phone")
                || lower.contains("electronic")
                || lower.contains("computer")
                || lower.contains("radar");
    }

    /**
     * Applies vampire triggers when a referendum is cancelled or fails.
     *
     * @param game       current game instance
     * @param referendum resolved/cancelled referendum view
     */
    public static void onReferendumFailedOrCancelled(Game game, ReferendumView referendum) {
        if (game == null || referendum == null || referendum.actionId().isEmpty()) {
            return;
        }
        // Cedrick Calhoun (201626): goes to torpor if referendum of a political action he called fails/is cancelled
        referendum.callingMinionId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "201626".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(cedrick -> game.queue().push(Events.changeMinionRegion(
                        cedrick.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)));
    }

    /**
     * Applies post-combat vampire triggers after a combat closes.
     *
     * @param game                   current game instance
     * @param actingMinionId         acting combatant UUID
     * @param defendingMinionId      defending combatant UUID
     * @param marielPostCombatDamage whether {@code Mariel, Lady Thunder} ended this combat
     * @param amaranthResolved       whether {@code Amaranth} resolved during this combat
     */
    public static void onCombatEnded(
            Game game,
            UUID actingMinionId,
            UUID defendingMinionId,
            boolean marielPostCombatDamage,
            boolean amaranthResolved) {
        if (game == null) {
            return;
        }
        if (marielPostCombatDamage) {
            applyMarielPostCombatDamage(game, actingMinionId, defendingMinionId);
        }
        markMariePierreFollowupIfApplicable(game, actingMinionId, defendingMinionId);
        markGoldPanDanUnlockIfApplicable(game, actingMinionId, defendingMinionId);
        applyAmeliaPostCombatBurnIfApplicable(game, actingMinionId, defendingMinionId);
        applyJasonBlockerBurnIfApplicable(game, actingMinionId, defendingMinionId);
        if (!amaranthResolved) {
            markLorenzoStealIfApplicable(game, actingMinionId, defendingMinionId);
        }
        promoteMartheCombatCards(game, actingMinionId);
        promoteMartheCombatCards(game, defendingMinionId);
        markAkramRematchIfApplicable(game, actingMinionId, defendingMinionId);
    }

    private static void markAkramRematchIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        if (m1.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && m2.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            if (!m1.isContested() && "200033".equals(m1.optionalString(Attributes.CARD_ID).orElse(null))) {
                m1.set(VampireWave11AFactories.AKRAM_REMATCH_TARGET, m2.id());
            }
            if (!m2.isContested() && "200033".equals(m2.optionalString(Attributes.CARD_ID).orElse(null))) {
                m2.set(VampireWave11AFactories.AKRAM_REMATCH_TARGET, m1.id());
            }
        }
    }

    private static void promoteMartheCombatCards(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return;
        }
        View m = game.getView(minionId);
        if ("200942".equals(m.optionalString(Attributes.CARD_ID).orElse(null))) {
            String played = m.optionalString(VampireWave10IFactories.MARTHE_COMBAT_CARDS).orElse("");
            m.set(VampireWave10IFactories.MARTHE_COMBAT_CARDS, (String) null);
            if (!played.isBlank()) {
                m.set(VampireWave10IFactories.MARTHE_RECOVERABLE_CARDS, played);
            }
        }
    }

    /**
     * Tests whether an animal retainer's abilities are currently suppressed by {@code Midget}
     * ({@code 200985}) acting or being in combat.
     *
     * @param game     current game instance
     * @param retainer candidate permanent view
     * @return {@code true} if {@code retainer} is an animal retainer suppressed by Midget
     */
    public static boolean isAnimalRetainerSuppressed(Game game, View retainer) {
        if (game == null || retainer == null || retainer.isContested()) {
            return false;
        }
        Card card = retainer.optionalCard().orElse(null);
        if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("animal")) {
            return false;
        }
        boolean midgetActing = game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .filter(a -> !a.isContested()
                        && "200985".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                .isPresent();
        if (midgetActing) {
            return true;
        }
        return game.view().currentCombat()
                .map(c -> isReadyMidget(game, c.actingMinionId()) || isReadyMidget(game, c.defendingMinionId()))
                .orElse(false);
    }

    private static boolean isReadyMidget(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View v = game.getView(minionId);
        return !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200985".equals(v.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Tracks consecutive-round hand damage inflicted by {@code Smallpox Griet} ({@code 201299}),
     * placing a pox counter on {@code target} whenever Smallpox inflicts hand damage in
     * consecutive rounds of a combat.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @param target    damaged opposing minion view
     */
    public static void onCombatHandDamageInflicted(
            Game game, CombatView combat, UUID strikerId, View target) {
        if (game == null || combat == null || strikerId == null || target == null || !game.hasView(strikerId)) {
            return;
        }
        View striker = game.getView(strikerId);
        if (striker.isContested()
                || !"201299".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        int round = combat.round();
        int lastRound = combat.optionalInteger(VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, -1);
        if (lastRound == round - 1) {
            target.set(VampireWave10IFactories.SMALLPOX_POX_COUNTERS,
                    target.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) + 1);
        }
        combat.set(VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, round);
    }

    private static void applyJasonBlockerBurnIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        applyJasonBlockerBurnForPair(game, m1, m2);
        applyJasonBlockerBurnForPair(game, m2, m1);
    }

    private static void applyJasonBlockerBurnForPair(Game game, View jasonCand, View opposing) {
        UUID recordedBlocker = jasonCand.optionalId(VampireWave10CFactories.JASON_BLOCKER_TO_BURN).orElse(null);
        if (recordedBlocker != null && recordedBlocker.equals(opposing.id())) {
            jasonCand.set(VampireWave10CFactories.JASON_BLOCKER_TO_BURN, (UUID) null);
            if (opposing.isInPlay()
                    && CardRequirements.isVampire().test(game, opposing)
                    && opposing.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(opposing, 1);
            }
        }
    }

    private static void applyAmeliaPostCombatBurnIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        applyAmeliaBurnForPair(game, m1, m2);
        applyAmeliaBurnForPair(game, m2, m1);
    }

    private static void applyAmeliaBurnForPair(Game game, View ameliaCand, View opposing) {
        if (!ameliaCand.isInPlay()
                || ameliaCand.isContested()
                || !"200072".equals(ameliaCand.optionalString(Attributes.CARD_ID).orElse(null))
                || !opposing.isInPlay()) {
            return;
        }
        if (CardRequirements.isVampire().test(game, opposing)) {
            if (opposing.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(opposing, 1);
            }
        } else {
            int life = opposing.optionalInteger(Attributes.LIFE, 0) - 1;
            if (life <= 0) {
                opposing.burn(Region.ASH_HEAP);
            } else {
                opposing.set(Attributes.LIFE, life);
            }
        }
    }

    /**
     * Applies {@code Arianne, The Conqueror}'s ({@code 200133}) 1 post-combat damage after combat
     * fully ends (only when combat did not continue and no queued combat launched).
     *
     * @param game     current game instance
     * @param targetId opposing minion UUID, may be null
     */
    public static void applyAriannePostCombatDamage(Game game, UUID targetId) {
        if (game == null || targetId == null || !game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (target.isInPlay()) {
            VampireWave9DFactories.applyOneDamageToMinion(game, target);
        }
    }

    private static void markLorenzoStealIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markLorenzoForPair(m1, m2);
        markLorenzoForPair(m2, m1);
    }

    private static void markLorenzoForPair(View lorenzoCand, View opposing) {
        Region oppRegion = opposing.optionalEnum(Attributes.REGION, Region.class, null);
        if (!lorenzoCand.isContested()
                && lorenzoCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200858".equals(lorenzoCand.optionalString(Attributes.CARD_ID).orElse(null))
                && oppRegion != Region.READY
                && oppRegion != Region.REMOVED) {
            lorenzoCand.set(VampireWave9FFactories.LORENZO_STEAL_TARGET, opposing.id());
        }
    }

    private static void markGoldPanDanUnlockIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markGoldPanDanForPair(m1, m2);
        markGoldPanDanForPair(m2, m1);
    }

    private static void markGoldPanDanForPair(View danCand, View opposing) {
        if (!danCand.isContested()
                && danCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200527".equals(danCand.optionalString(Attributes.CARD_ID).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            danCand.set(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, true);
        }
    }

    private static void applyMarielPostCombatDamage(Game game, UUID actingId, UUID defendingId) {
        for (UUID cid : List.of(actingId, defendingId)) {
            if (cid == null || !game.hasView(cid)) {
                continue;
            }
            View combatant = game.getView(cid);
            if (!combatant.isInPlay()) {
                continue;
            }
            for (View att : List.copyOf(combatant.attachedViews())) {
                if (att.isInPlay() && att.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false)) {
                    int life = att.optionalInteger(Attributes.LIFE, 0) - 1;
                    if (life <= 0) {
                        att.burn(Region.ASH_HEAP);
                    } else {
                        att.set(Attributes.LIFE, life);
                    }
                }
            }
            if (CardRequirements.isVampire().test(game, combatant)) {
                int blood = combatant.optionalInteger(Attributes.BLOOD, 0);
                if (blood >= 1) {
                    combatant.set(Attributes.BLOOD, blood - 1);
                } else if (combatant.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                    game.queue().push(Events.changeMinionRegion(
                            combatant.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                }
            } else {
                int life = combatant.optionalInteger(Attributes.LIFE, 0) - 1;
                if (life <= 0) {
                    combatant.burn(Region.ASH_HEAP);
                } else {
                    combatant.set(Attributes.LIFE, life);
                }
            }
        }
    }

    private static void markMariePierreFollowupIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markMariePierreForPair(game, m1, m2);
        markMariePierreForPair(game, m2, m1);
    }

    private static void markMariePierreForPair(Game game, View samediCand, View opposing) {
        if (opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !CardRequirements.hasClan("Samedi").test(game, samediCand)) {
            return;
        }
        UUID ctrlId = samediCand.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return;
        }
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(samediCand.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200928".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(mp -> mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, opposing.id()));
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
    public static int passiveHandSizeBonus(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        // Mikael Birkholm (200988), Chavi Oraczko (200270), Unmada (201410), Hagar Stone (200560) & Erlik (200434): +1 hand size while ready
        int bonus = (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    String cardId = v.optionalString(Attributes.CARD_ID).orElse(null);
                    return "200988".equals(cardId)
                            || "200270".equals(cardId)
                            || "201410".equals(cardId)
                            || "200560".equals(cardId)
                            || "200434".equals(cardId);
                })
                .count();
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
    public static boolean isDisciplineUsageForbidden(Game game, View subject, String disciplineKey) {
        if (subject == null || disciplineKey == null || subject.isContested()) {
            return false;
        }
        String id = subject.optionalString(Attributes.CARD_ID).orElse(null);
        // True Brujah Celerity restriction: Al-Muntathir (200038), Lydia (200891), Mikael Birkholm (200988), Shalmath (201274)
        if (Disciplines.CELERITY.equals(disciplineKey)
                && ("200038".equals(id) || "200891".equals(id) || "200988".equals(id) || "201274".equals(id))) {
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
    public static void onHuntBloodGained(Game game, ActionView action, View actor, int amount) {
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
    public static boolean hasFreeGoAnarch(Game game, View actor) {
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

    /**
     * Computes vampire-specific rescue blood-cost modifiers when {@code actor} rescues
     * {@code target} from torpor.
     *
     * @param game   current game instance
     * @param actor  rescuing vampire view, may be null
     * @param target rescued vampire view, may be null
     * @return signed rescue blood-cost delta
     */
    public static int rescueCostDelta(Game game, View actor, View target) {
        if (actor == null || target == null || actor.isContested()) {
            return 0;
        }
        // Adelino Da Silva (201635): rescuing an older vampire from torpor costs -2 blood
        if ("201635".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        > actor.integerValue(Attributes.CAPACITY, 0).value()) {
            return -2;
        }
        // Zhara (201505): leave torpor action costs Zhara 1 less blood
        if ("201505".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && actor.id().equals(target.id())) {
            return -1;
        }
        // Ankla Hotep (200100): rescuing Ankla from torpor costs 2 fewer blood
        if (!target.isContested()
                && "200100".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            return -2;
        }
        return 0;
    }

    /**
     * Fires vampire hooks when {@code diablerist} finishes diablerizing {@code victim}.
     *
     * @param game           current game instance
     * @param diablerist     diablerist vampire view
     * @param victim         victim vampire view
     * @param victimCapacity evaluated capacity of {@code victim}
     */
    public static void onDiablerieCompleted(Game game, View diablerist, View victim, int victimCapacity) {
        if (diablerist == null || diablerist.isContested()) {
            return;
        }
        // Smudge the Ignored (201301): after diablerizing an older vampire for the first time, +1 strength
        if ("201301".equals(diablerist.optionalString(Attributes.CARD_ID).orElse(null))
                && victimCapacity > diablerist.integerValue(Attributes.CAPACITY, 0).value()) {
            diablerist.set(Attributes.SMUDGE_DIABLERIE_BONUS, true);
        }
        // Sandra White (201232): if Sandra diablerizes an older vampire, that vampire's controller burns 1 pool
        if (game != null
                && victim != null
                && "201232".equals(diablerist.optionalString(Attributes.CARD_ID).orElse(null))
                && victimCapacity > diablerist.integerValue(Attributes.CAPACITY, 0).value()) {
            victim.optionalId(Attributes.CONTROLLER)
                    .or(() -> victim.optionalId(Attributes.OWNER))
                    .map(game.view()::player)
                    .ifPresent(victimCtrl -> StandardGameActions.payPool(game, victimCtrl, 1));
        }
        // Tyler (201397): when Tyler diablerizes a vampire, she unlocks and gains 1 blood from the blood bank
        if ("201397".equals(diablerist.optionalString(Attributes.CARD_ID).orElse(null))) {
            diablerist.set(Attributes.LOCKED, false);
            StandardGameActions.gainBloodCapped(diablerist, 1);
        }
    }

    /**
     * Tests whether diablerizing {@code victim} prevents a Blood Hunt from being called.
     *
     * @param game       current game instance
     * @param diablerist diablerist vampire view
     * @param victim     victim vampire view
     * @return {@code true} if no Blood Hunt may be called
     */
    public static boolean forbidsBloodHuntOnVictim(Game game, View diablerist, View victim) {
        // Harlan Graves (200570): if Harlan is diablerized, no blood hunt can be called
        return victim != null && !victim.isContested()
                && "200570".equals(victim.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Tests whether a passed Blood Hunt referendum sends {@code diablerist} to torpor instead of
     * burning them ({@code Genina, The Red Poet} {@code 200504}).
     *
     * @param game       current game instance
     * @param diablerist diablerist targeted by the passed Blood Hunt
     * @return {@code true} if {@code diablerist} goes to torpor instead of being burned
     */
    public static boolean bloodHuntSendsToTorporInsteadOfBurn(Game game, View diablerist) {
        return diablerist != null && !diablerist.isContested()
                && "200504".equals(diablerist.optionalString(Attributes.CARD_ID).orElse(null));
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
    public static void onUnlockPhaseBeforeUnlock(Game game, PlayerView activePlayer) {
        if (game == null || activePlayer == null) {
            return;
        }
        // Dr. Jest (200375): track whether he was unlocked at the start of controller's turn
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.isInPlay()
                        && "200375".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(v -> {
                    if (!v.isContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.optionalBoolean(Attributes.LOCKED, false)) {
                        v.set(Attributes.DR_JEST_ELIGIBLE, true);
                    } else {
                        v.set(Attributes.DR_JEST_ELIGIBLE, (String) null);
                    }
                });
        // Christopher Houghton (200274): clear previous unlock's marked minion at start of next unlock
        activePlayer.controlledPermanents().stream()
                .filter(v -> "200274".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(v -> v.set(VampireWave10AFactories.CHRISTOPHER_MARKED_MINION, (UUID) null));
        // Danielle Diron (200316): during unlock phase, if ready and has 0 blood, move 2 blood from blood bank
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200316".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) == 0)
                .forEach(danielle -> StandardGameActions.gainBloodCapped(danielle, 2));
        // J. Oswald "Ozzy" Hyde-White (200651): roll d6 at unlock (1-2: +1 stealth; 5-6: -1 bleed, +1 strength)
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200651".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(ozzy -> {
                    int forced = ozzy.optionalInteger(VampireWave10CFactories.OZZY_FORCED_ROLL, 0);
                    int roll = (forced >= 1 && forced <= 6)
                            ? forced
                            : (1 + ThreadLocalRandom.current().nextInt(6));
                    ozzy.set(VampireWave10CFactories.OZZY_DIE_RESULT, roll);
                });
        // Jeremy Talbot (200695): even pool -> +1 blood; odd pool -> burn 1 blood
        int activePool = activePlayer.pool();
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200695".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(jeremy -> {
                    if (activePool % 2 == 0) {
                        StandardGameActions.gainBloodCapped(jeremy, 1);
                    } else if (jeremy.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(jeremy, 1);
                    }
                });
        // Lucina (200872): if controller holds The Edge during unlock phase, Lucina gains 1 blood
        if (activePlayer.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
            activePlayer.controlledPermanents().stream()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200872".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(lucina -> StandardGameActions.gainBloodCapped(lucina, 1));
        }
        // Rosa Martínez (201204): during unlock phase, if another ready controlled vampire is a Regent, Rosa gains 1 blood
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "201204".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(rosa -> {
                    boolean hasOtherReadyRegent = activePlayer.controlledPermanents().stream()
                            .anyMatch(other -> !other.id().equals(rosa.id())
                                    && other.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !other.isContested()
                                    && CardRequirements.isVampire().test(game, other)
                                    && !other.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                    && other.enumValue(Attributes.TITLE, Title.class, null).value() == Title.REGENT);
                    if (hasOtherReadyRegent) {
                        StandardGameActions.gainBloodCapped(rosa, 1);
                    }
                });
        // Nedal, The Careless (201040): replace delayed combat cards at start of controller's unlock phase
        if (activePlayer.optionalInteger(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, 0) > 0) {
            activePlayer.set(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, (String) null);
            GameEventHandler.enqueueDrawToHandSize(game, activePlayer.id());
        }
        // Smallpox Griet (201299): minions with any pox counters take 1 damage during their controller's unlock phase
        activePlayer.controlledPermanents().stream()
                .filter(View::isInPlay)
                .filter(v -> v.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) > 0)
                .toList()
                .forEach(infected -> {
                    if (CardRequirements.isVampire().test(game, infected)) {
                        int blood = infected.optionalInteger(Attributes.BLOOD, 0);
                        if (blood >= 1) {
                            StandardGameActions.payBlood(infected, 1);
                        } else if (infected.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                            infected.moveTo(Region.TORPOR);
                        }
                    } else if (CardRequirements.isAlly().test(game, infected)) {
                        int life = infected.optionalInteger(Attributes.LIFE, 0);
                        if (life <= 1) {
                            infected.set(Attributes.LIFE, 0);
                            infected.burn(Region.ASH_HEAP);
                        } else {
                            infected.set(Attributes.LIFE, life - 1);
                        }
                    }
                });
    }

    /**
     * Computes extra discard-phase actions granted to {@code activePlayer} by ready uncontested
     * vampires.
     *
     * @param game         current game instance
     * @param activePlayer active Methuselah view
     * @return extra discard-phase action count
     */
    public static int extraDiscardPhaseActions(Game game, PlayerView activePlayer) {
        if (game == null || activePlayer == null) {
            return 0;
        }
        // Ulugh Beg, The Watcher (201404) & Unmada (201410): ready during discard phase -> +1 discard phase action
        return (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> activePlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    String cardId = v.optionalString(Attributes.CARD_ID).orElse(null);
                    return "201404".equals(cardId) || "201410".equals(cardId);
                })
                .count();
    }

    /**
     * Clears end-of-turn temporary vampire state flags and restores temporary EOT hand-size bonuses.
     *
     * @param game current game instance
     */
    public static void onDiscardPhaseEndCleanup(Game game) {
        if (game == null) {
            return;
        }
        if (game.view().optionalInteger(VampireWave10AFactories.ANNABELLE_TOREADOR_BLEED_TURN, 0) != 0) {
            game.view().set(VampireWave10AFactories.ANNABELLE_TOREADOR_BLEED_TURN, (String) null);
        }
        if (game.view().players() != null) {
            for (PlayerView pv : game.view().players()) {
                int tempHs = pv.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0);
                if (tempHs > 0) {
                    pv.set(Attributes.TEMP_HAND_SIZE_EOT, (String) null);
                    pv.set(Attributes.HAND_SIZE, Math.max(1, pv.optionalInteger(Attributes.HAND_SIZE, 7) - tempHs));
                }
                if (pv.optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                    pv.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, (String) null);
                }
                if (pv.optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false)) {
                    pv.set(Attributes.REGINA_LOCATION_DISCOUNT, (String) null);
                }
            }
        }
        game.views()
                .filter(v -> v.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)
                        || v.optionalBoolean(Attributes.ALINE_UNLOCK_READY, false)
                        || v.optionalBoolean(Attributes.KEEGAN_UNLOCK_READY, false)
                        || v.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).isPresent()
                        || v.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).isPresent()
                        || v.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).isPresent()
                        || v.optionalBoolean(VampireWave9AFactories.AISATA_RETURN_PENDING, false)
                        || v.optionalInteger(VampireWave9AFactories.ANDRE_LEROUX_BLEED_BONUS, 0) != 0
                        || v.optionalId(VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER).isPresent()
                        || v.optionalBoolean(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, false)
                        || v.optionalId(VampireWave9BFactories.HECATE_BLEED_TARGET).isPresent()
                        || v.optionalBoolean(VampireWave9DFactories.SYNNER_G_UNLOCK_READY, false)
                        || v.optionalString(VampireWave9EFactories.ANKOU_HUNTED_TARGETS).isPresent()
                        || v.optionalId(VampireWave9FFactories.LORENZO_STEAL_TARGET).isPresent()
                        || v.optionalBoolean(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, false)
                        || v.optionalBoolean(VampireWave10EFactories.JOLAN_UNLOCK_READY, false)
                        || v.optionalBoolean(VampireWave10EFactories.XAVIAR_UNLOCK_READY, false)
                        || v.optionalBoolean(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, false)
                        || v.optionalBoolean(VampireWave10GFactories.MARLENA_RECRUIT_USED, false)
                        || v.optionalBoolean(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, false)
                        || v.optionalBoolean(VampireWave10GFactories.LUCAS_BLOCK_UNLOCK_READY, false)
                        || v.optionalBoolean(VampireWave10HFactories.IRA_EXTRA_DRAW_READY, false)
                        || v.optionalBoolean(VampireWave10HFactories.MARCEL_POOL_READY, false)
                        || v.optionalId(VampireWave10IFactories.BLACKHORSE_LAST_DRAWN).isPresent()
                        || v.optionalString(VampireWave10IFactories.RACHEL_DISCARDED_CARDS).isPresent()
                        || v.optionalBoolean(VampireWave10IFactories.YSEULT_MEL_PLAYED, false)
                        || v.optionalBoolean(VampireWave10IFactories.YSEULT_EXTRA_DRAW_READY, false)
                        || v.optionalId(VampireWave11AFactories.AKRAM_REMATCH_TARGET).isPresent()
                        || v.optionalBoolean(VampireWave11AFactories.ALVARO_ABSTAIN_READY, false)
                        || v.optionalBoolean(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, false))
                .toList()
                .forEach(v -> {
                    v.set(Attributes.BOLESLAW_STRENGTH_BONUS, (String) null);
                    v.set(Attributes.ALINE_UNLOCK_READY, (String) null);
                    v.set(Attributes.KEEGAN_UNLOCK_READY, (String) null);
                    v.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    v.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    v.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (UUID) null);
                    v.set(VampireWave9AFactories.AISATA_RETURN_PENDING, (String) null);
                    v.set(VampireWave9AFactories.ANDRE_LEROUX_BLEED_BONUS, (String) null);
                    v.set(VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER, (UUID) null);
                    v.set(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                    v.set(VampireWave9BFactories.HECATE_BLEED_TARGET, (UUID) null);
                    v.set(VampireWave9DFactories.SYNNER_G_UNLOCK_READY, (String) null);
                    v.set(VampireWave9EFactories.ANKOU_HUNTED_TARGETS, (String) null);
                    v.set(VampireWave9FFactories.LORENZO_STEAL_TARGET, (UUID) null);
                    v.set(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, (String) null);
                    v.set(VampireWave10EFactories.JOLAN_UNLOCK_READY, (String) null);
                    v.set(VampireWave10EFactories.XAVIAR_UNLOCK_READY, (String) null);
                    v.set(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, (String) null);
                    v.set(VampireWave10GFactories.MARLENA_RECRUIT_USED, (String) null);
                    v.set(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, (String) null);
                    v.set(VampireWave10GFactories.LUCAS_BLOCK_UNLOCK_READY, (String) null);
                    v.set(VampireWave10HFactories.IRA_EXTRA_DRAW_READY, (String) null);
                    v.set(VampireWave10HFactories.MARCEL_POOL_READY, (String) null);
                    v.set(VampireWave10IFactories.BLACKHORSE_LAST_DRAWN, (UUID) null);
                    v.set(VampireWave10IFactories.RACHEL_DISCARDED_CARDS, (String) null);
                    v.set(VampireWave10IFactories.YSEULT_MEL_PLAYED, (String) null);
                    v.set(VampireWave10IFactories.YSEULT_EXTRA_DRAW_READY, (String) null);
                    v.set(VampireWave11AFactories.AKRAM_REMATCH_TARGET, (UUID) null);
                    v.set(VampireWave11AFactories.ALVARO_ABSTAIN_READY, (String) null);
                    v.set(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, (String) null);
                });
    }
}
