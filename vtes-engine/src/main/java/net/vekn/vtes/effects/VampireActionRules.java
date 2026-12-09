package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Action, stealth, intercept, and blocking special-text rules delegated from {@link VampireSpecialRules}.
 */
final class VampireActionRules {

    private VampireActionRules() {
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
    static Optional<String> validateActionAnnouncement(
            Game game, ActionView actionView, View actingMinion, UUID actingPlayerId) {
        if (game == null || actionView == null || actingMinion == null || actingMinion.isContested()) {
            return Optional.empty();
        }
        String cardId = actingMinion.optionalString(Attributes.CARD_ID).orElse(null);
        // Toy (201385): cannot act
        if ("201385".equals(cardId)) {
            return Optional.of("Toy cannot perform actions");
        }
        // Pedrag Hasek (201107), Ferox (200464) & Ferox (ADV) (200465): cannot commit diablerie
        if (("201107".equals(cardId) || "200464".equals(cardId) || "200465".equals(cardId))
                && StandardGameActions.DIABLERIE.equals(actionView.definition().id())) {
            return Optional.of("This vampire cannot commit diablerie");
        }
        // Gillian Krader (200519): cannot perform political actions
        if ("200519".equals(cardId) && actionView.actionKind() == ActionKind.POLITICAL) {
            return Optional.of("Gillian Krader cannot perform political actions");
        }
        // Pariah (201094): cannot take undirected actions other than hunting
        if ("201094".equals(cardId)
                && !actionView.isDirected()
                && !StandardGameActions.HUNT.equals(actionView.definition().id())) {
            return Optional.of("Pariah cannot take undirected actions other than hunting");
        }
        // Marciana Giovanni, Investigator (200913): bleed actions cost Marciana 1 additional blood
        if ("200913".equals(cardId)
                && actionView.actionKind() == ActionKind.BLEED
                && actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return Optional.of("Bleed actions cost Marciana Giovanni 1 additional blood");
        }
        // Tori Longwood (201383): record that she performed an action this turn
        if ("201383".equals(cardId)) {
            actingMinion.set(VampireWave12EFactories.TORI_ACTED_THIS_TURN, true);
        }
        // Black Annis (200200): non-hunt actions other than her innate enter-combat cost 1 additional blood
        if ("200200".equals(cardId)
                && !StandardGameActions.HUNT.equals(actionView.definition().id())
                && !"200200:enter_combat".equals(actionView.definition().id())
                && actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return Optional.of("Non-hunt actions cost Black Annis 1 additional blood");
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
                        .map(VampireLifecycleRules.JOHANN_FORBIDDEN_CARDS::contains)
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
        // Beast, The Leatherface of Detroit (200179): cannot play action cards; cannot have or use equipment or retainers
        if ("200179".equals(cardId)) {
            if (isEmployRetainerAction(game, actionView)
                    || actionView.actionKind() == ActionKind.EQUIP
                    || actionView.sourceCard().flatMap(View::optionalCard)
                            .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                            .orElse(false)) {
                return Optional.of("Beast cannot have or use equipment or retainers");
            }
            if (actionView.sourceCard().flatMap(View::optionalCard)
                    .map(c -> "Action".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false)) {
                return Optional.of("Beast cannot play action cards");
            }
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
    static boolean isWildcardBloodBrotherCircle(View minion) {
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
    static boolean shouldSkipActorLock(Game game, ActionView action, View actingMinion) {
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
    static boolean failsOnAnnouncement(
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
    static int actionBleedDelta(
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
        // Al-Ashrad, Amr of Alamut (ADV) (200036) [MERGED]: Banu Haqim Inner Circle: +1 bleed
        if ("200036".equals(actorCardId) && actingMinion.optionalBoolean(Attributes.MERGED, false)) {
            delta += 1;
        }
        // Luther (200889): +1 bleed when bleeding a Methuselah who controls a ready Pander
        if ("200889".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Pander").test(game, v))) {
            delta += 1;
        }
        // Matthias (200963): while ready, Baali and Ministries get -1 bleed against his controller
        if (CardRequirements.hasClan("Baali").test(game, actingMinion)
                || CardRequirements.hasClan("Ministry").test(game, actingMinion)) {
            delta -= (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200963".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Peter Blaine (201114): +1 bleed vs controller of ready Ventrue
        if ("201114".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Ventrue")) {
            delta += 1;
        }
        // Queen Anne (201139): +1 additional bleed vs controller of ready Tremere
        if ("201139".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Tremere")) {
            delta += 1;
        }
        // Ranjan Rishi (201162): +1 bleed vs controller of ready Brujah
        if ("201162".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Brujah")) {
            delta += 1;
        }
        // Rebekka, Chantry Elder of Munich (201171): +1 bleed vs controller of ready Malkavian
        if ("201171".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Malkavian")) {
            delta += 1;
        }
        // Sigrid Bekker (201286): +1 bleed vs controller of ready Nosferatu
        if ("201286".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Nosferatu")) {
            delta += 1;
        }
        // Stravinsky (201319): +1 additional bleed vs controller of a younger ready Tzimisce
        if ("201319".equals(actorCardId)) {
            int stravCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
            boolean hasYoungerTzimisce = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasClan("Tzimisce").test(game, v)
                            && v.integerValue(Attributes.CAPACITY, 0).value() < stravCap);
            if (hasYoungerTzimisce) {
                delta += 1;
            }
        }
        // Ublo-Satha (201400): Brujah get +1 bleed when bleeding Ublo-Satha's controller
        if (CardRequirements.hasClan("Brujah").test(game, actingMinion)) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "201400".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Vasilis, The Traitor of Don Cruez (201428): while ready, all Giovanni get +1 bleed vs controller of ready Brujah
        if (CardRequirements.hasClan("Giovanni").test(game, actingMinion)
                && controlsReadyClanVampire(game, targetPid, "Brujah")) {
            delta += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "201428".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        // Yong-Sun, Harmonist (ADV) (201489): +X bleed where X = number of vampires in target Methuselah's ash heap
        if ("201489".equals(actorCardId)) {
            delta += (int) targetPlayer.ashHeap().stream()
                    .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                    .count();
        }
        // Alexis Sorokin (200050): +1 bleed vs controller of a ready Toreador
        if ("200050".equals(actorCardId) && controlsReadyClanVampire(game, targetPid, "Toreador")) {
            delta += 1;
        }
        // Amenophobis (200073): +1 bleed against the Methuselah who has the Edge
        if ("200073".equals(actorCardId)
                && game.view().optionalId(Attributes.EDGE_HOLDER).map(targetPid::equals).orElse(false)) {
            delta += 1;
        }
        // Arriette Sylla (200141): -1 bleed if she has no Orun attached
        if ("200141".equals(actorCardId)) {
            boolean hasOrun = actingMinion.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && VampireWave13AFactories.CARD_ORUN.equals(
                                    att.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!hasOrun) {
                delta -= 1;
            }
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
        // Céleste, The Voice of a Secret (200258): +1 bleed against Methuselahs who control a ready Toreador
        if ("200258".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Toreador").test(game, v))) {
            delta += 1;
        }
        // Constanza Vinti (200289): +2 bleed when bleeding a Methuselah who controls a ready Ventrue
        if ("200289".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Ventrue").test(game, v))) {
            delta += 2;
        }
        // Cornelius Ottavio (200291): +1 additional bleed when bleeding a Methuselah who controls a ready non-Camarilla vampire
        if ("200291".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA)) {
            delta += 1;
        }
        // Molly MacDonald (201704): +1 bleed if your prey controls a non-Camarilla vampire
        if ("201704".equals(actorCardId) && actingMinion.controllerId() != null) {
            PlayerView ctrl = game.view().player(actingMinion.controllerId());
            UUID preyId = ctrl != null ? ctrl.preyId() : null;
            if (preyId != null && game.views().anyMatch(v ->
                    (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && !v.isContested()
                            && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA)) {
                delta += 1;
            }
        }
        // Stephen Bateson (201315): +1 bleed against a Methuselah who controls a ready Tremere
        if ("201315".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Tremere").test(game, v))) {
            delta += 1;
        }
        // Elisabetta Romano (200412): +1 bleed when bleeding a Methuselah who controls a ready Ministry
        if ("200412".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Ministry").test(game, v))) {
            delta += 1;
        }
        // Gillespi Giovanni (200518): +1 bleed against a Methuselah who controls a ready Camarilla vampire
        if ("200518".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))) {
            delta += 1;
        }
        // Jorge De La Muerte, The Agent (200718): +1 bleed when bleeding a Methuselah controlling a ready Sabbat vampire
        if ("200718".equals(actorCardId) && controlsReadySabbatVampire(game, targetPid)) {
            delta += 1;
        }
        // Kalinda (200745): innate +1 bleed, +1 stealth directed bleed action
        if (VampireWave11EFactories.KALINDA_BLEED_ACTION.equals(action.actionDefinitionId())) {
            delta += 1;
        }
        // Kemintiri (200769): +1 bleed when bleeding a Methuselah who controls a Ventrue
        if ("200769".equals(actorCardId) && controlsInPlayVentrue(game, targetPid)) {
            delta += 1;
        }
        // Count Germaine (ADV) (200293): +2 bleed against a Methuselah controlling a titled non-Independent, non-Anarch vampire
        if ("200293".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.isTitled().test(game, v)
                        && !CardRequirements.hasSect(Sect.INDEPENDENT).test(game, v)
                        && !CardRequirements.hasSect(Sect.ANARCH).test(game, v))) {
            delta += 2;
        }
        // Cybele (200305): innate +2 bleed action costing 1 blood
        if (VampireWave13BFactories.CYBELE_BLEED_ACTION.equals(action.actionDefinitionId())) {
            delta += 2;
        }
        // Gentha Shale (200505): +1 bleed when bleeding a Methuselah who controls a ready Ministry
        if ("200505".equals(actorCardId) && game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Ministry").test(game, v))) {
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
    static int actionStealthDelta(Game game, ActionView action, View actingMinion) {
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
        // Dark Selina (200321) & Natasha Volfchek (201038): +1 stealth during political actions
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.POLITICAL
                && ("200321".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                        || "201038".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Ondine "Boudicca" Sinclair (201083): while controller has The Edge, +1 stealth when bleeding
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "201083".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && actingMinion.controllerId() != null
                && actingMinion.controllerId().equals(game.view().edgeHolderId().orElse(null))) {
            delta += 1;
        }
        // Phaedyme (201118): +1 stealth when bleeding a Methuselah who controls a ready Camarilla vampire
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "201118".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
            if (bleedTargetId != null && game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))) {
                delta += 1;
            }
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
        // Volo (201459) & Zöe (201509): -1 stealth when hunting
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.HUNT
                && ("201459".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                        || "201509".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta -= 1;
        }
        // Muaziz, Archon of Ulugh Beg (201017) & Rebekka, Chantry Elder of Munich (201171): +1 stealth on each action
        if (!actingMinion.isContested()
                && ("201017".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                        || "201171".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null)))) {
            delta += 1;
        }
        // Royce (201208): -1 stealth when bleeding
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "201208".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta -= 1;
        }
        // Sela (ADV) (201260): +1 stealth during actions directed at a Methuselah controlling a ready bishop
        if (!actingMinion.isContested()
                && action.isDirected()
                && "201260".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetPid = resolveDirectedTargetPlayerId(action);
            if (targetPid != null && game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasTitle(Title.BISHOP).test(game, v))) {
                delta += 1;
            }
        }
        // Sarah Brando (201237): -1 stealth during actions directed at a Methuselah controlling a ready bishop or archbishop
        if (!actingMinion.isContested()
                && action.isDirected()
                && "201237".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetPid = resolveDirectedTargetPlayerId(action);
            if (targetPid != null && game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasAnyTitle(Title.BISHOP, Title.ARCHBISHOP).test(game, v))) {
                delta -= 1;
            }
        }
        // Le Dinh Tho (200824): -1 stealth when hunting
        if (!actingMinion.isContested()
                && "200824".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && StandardGameActions.HUNT.equals(action.actionDefinitionId())) {
            delta -= 1;
        }
        // Abiku (200008): +1 stealth when hunting
        if (!actingMinion.isContested()
                && "200008".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && StandardGameActions.HUNT.equals(action.actionDefinitionId())) {
            delta += 1;
        }
        // Adhiambo (200013): +1 stealth during actions to equip a weapon from hand or enter combat with a minion
        if (!actingMinion.isContested()
                && "200013".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            boolean isWeaponEquip = action.sourceCard()
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .isPresent();
            boolean isEnterCombat = action.actionKind() == ActionKind.ENTER_COMBAT
                    || (action.actionDefinitionId() != null && action.actionDefinitionId().endsWith(":enter_combat"));
            if (isWeaponEquip || isEnterCombat) {
                delta += 1;
            }
        }
        // Aren, Priest of Eshu (200130): +1 stealth on political actions
        if (!actingMinion.isContested()
                && "200130".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && action.actionKind() == ActionKind.POLITICAL) {
            delta += 1;
        }
        // Suhailah (201322): +1 stealth on each action if prey controls a ready prince or justicar
        if (!actingMinion.isContested()
                && "201322".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            PlayerView ctrl = actingMinion.optionalId(Attributes.CONTROLLER)
                    .map(game.view()::player)
                    .orElse(null);
            PlayerView prey = ctrl != null ? ctrl.prey() : null;
            if (prey != null && !prey.isOusted() && game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v))) {
                delta += 1;
            }
        }
        // Vasantasena (201427): +1 stealth bleeding a Methuselah controlling no ready titled vampire
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "201427".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetPid = resolveDirectedTargetPlayerId(action);
            if (targetPid != null && game.views().noneMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.isTitled().test(game, v))) {
                delta += 1;
            }
        }
        // Dylan (ADV) (200395): +1 stealth when bleeding
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "200395".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Lithrac (200843): +1 stealth when taking an action to enter combat with another minion
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.ENTER_COMBAT
                && "200843".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Nettie Hale (201051): +1 stealth when employing retainers and recruiting allies
        if (!actingMinion.isContested()
                && (action.actionKind() == ActionKind.EMPLOY || action.actionKind() == ActionKind.RECRUIT)
                && "201051".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Fidus, The Shrunken Beast (200467): +1 stealth on undirected actions
        if (!actingMinion.isContested()
                && !action.isDirected()
                && "200467".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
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
        // Jessica (ADV) (200700): +1 stealth on political actions
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.POLITICAL
                && "200700".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Joaquina Amaya (200709): +1 stealth during equip actions
        if (!actingMinion.isContested()
                && "200709".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && (action.actionKind() == ActionKind.EQUIP
                        || action.sourceCard().flatMap(View::optionalCard)
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false))) {
            delta += 1;
        }
        // Kemintiri (200769): +1 stealth when bleeding a Methuselah who controls a Ventrue
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.BLEED
                && "200769".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetPid = action.effectiveTargetPlayerId()
                    .or(() -> Optional.ofNullable(actingMinion.controllerId())
                            .map(game.view()::player)
                            .map(PlayerView::prey)
                            .map(PlayerView::id))
                    .orElse(null);
            if (targetPid != null && controlsInPlayVentrue(game, targetPid)) {
                delta += 1;
            }
        }
        // Khalil Ravana (200778): +1 stealth during diablerie actions
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.DIABLERIE
                && "200778".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Khay'tall, Snake of Eden (200780): +1 stealth during political actions
        if (!actingMinion.isContested()
                && action.actionKind() == ActionKind.POLITICAL
                && "200780".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        // Eurayle Gelasia Mylonas (200443): +2 stealth when unlocking a minion you control
        if (!actingMinion.isContested()
                && VampireWave13BFactories.EURAYLE_UNLOCK_ACTION.equals(action.actionDefinitionId())
                && action.targetMinion()
                        .map(t -> java.util.Objects.equals(actingMinion.controllerId(), t.controllerId()))
                        .orElse(false)) {
            delta += 2;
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
        return actionCardRequiresDiscipline(game, action, disciplineKey);
    }

    private static boolean actionCardRequiresDiscipline(Game game, ActionView action, String disciplineKey) {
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

    private static boolean controlsReadyClanVampire(Game game, UUID playerId, String clan) {
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan(clan).test(game, v));
    }

    private static boolean controlsReadySabbatVampire(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isVampire().test(game, v)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, v));
    }

    private static boolean controlsInPlayVentrue(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isVampire().test(game, v)
                && CardRequirements.hasClan("Ventrue").test(game, v));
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
    static int actorInterceptDelta(Game game, ActionView action, View actor, View blocker) {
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
        // Leon (200832): Gangrel antitribu get -1 intercept when attempting to block Leon
        if ("200832".equals(actorCardId) && CardRequirements.hasClan("Gangrel antitribu").test(game, blocker)) {
            return -1;
        }
        // Lucita (200874): younger Sabbat vampires get -1 intercept against Lucita
        if ("200874".equals(actorCardId)
                && CardRequirements.isVampire().test(game, blocker)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, blocker)
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()) {
            return -1;
        }
        // Dirk (200347): titled vampires get +1 intercept when attempting to block Dirk
        if ("200347".equals(actorCardId)
                && CardRequirements.isVampire().test(game, blocker)
                && CardRequirements.isTitled().test(game, blocker)) {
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
    static int blockerInterceptDelta(Game game, ActionView action, View actor, View blocker) {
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
            // Céleste (200258) & Christine Boscacci (200273): -1 intercept during bleed actions
            case "200258", "200273" -> action.definition().actionKind() == ActionKind.BLEED ? -1 : 0;
            // Delilah Monroe (200331): -1 intercept against older vampires
            case "200331" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && actor.integerValue(Attributes.CAPACITY, 0).value()
                            > blocker.integerValue(Attributes.CAPACITY, 0).value()) ? -1 : 0;
            // Ferox (ADV) (200465) [MERGED]: +1 intercept when attempting to block directed actions
            case "200465" -> (blocker.optionalBoolean(Attributes.MERGED, false) && action.isDirected()) ? 1 : 0;
            // Hugo (200610): -1 intercept against Lasombra and Tzimisce
            case "200610" -> (actor != null
                    && (CardRequirements.hasClan("Lasombra").test(game, actor)
                            || CardRequirements.hasClan("Tzimisce").test(game, actor))) ? -1 : 0;
            // Enzo Giovanni, Pentex Board of Directors (200425): +1 intercept during political actions not performed by prince, justicar, or Inner Circle
            case "200425" -> {
                if (action.definition().actionKind() != ActionKind.POLITICAL) {
                    yield 0;
                }
                Title actorTitle = (actor != null && !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        ? actor.enumValue(Attributes.TITLE, Title.class, null).value()
                        : null;
                boolean excludedTitle = actorTitle == Title.PRINCE
                        || actorTitle == Title.JUSTICAR
                        || actorTitle == Title.INNER_CIRCLE;
                yield excludedTitle ? 0 : 1;
            }
            // Lisette Vizquel (200842): +1 intercept during diablerie actions
            case "200842" -> action.definition().actionKind() == ActionKind.DIABLERIE ? 1 : 0;
            // Mark (200936): +1 intercept when attempting to block a bleed action
            case "200936" -> action.definition().actionKind() == ActionKind.BLEED ? 1 : 0;
            // Richard Tauber, Ayelea's Puppet (201186): -1 intercept against Lasombra and Tzimisce
            case "201186" -> (actor != null
                    && (CardRequirements.hasClan("Lasombra").test(game, actor)
                            || CardRequirements.hasClan("Tzimisce").test(game, actor))) ? -1 : 0;
            // Samantha (201228): +1 intercept against Lasombra
            case "201228" -> (actor != null && CardRequirements.hasClan("Lasombra").test(game, actor)) ? 1 : 0;
            // Talley, The Hound (201337): +1 intercept during actions directed at another minion you control
            case "201337" -> {
                if (!action.isDirected()) {
                    yield 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean directedAtOtherControlledMinion = action.targetMinion()
                        .filter(t -> !t.id().equals(blocker.id()) && ctrlId.equals(t.controllerId()))
                        .isPresent();
                yield directedAtOtherControlledMinion ? 1 : 0;
            }
            // Vaclav Petalengro (201420): +1 intercept against Gangrel
            case "201420" -> (actor != null && CardRequirements.hasClan("Gangrel").test(game, actor)) ? 1 : 0;
            // Unre, Keeper of Golgotha (201412): +1 intercept for each trap counter on her
            case "201412" -> blocker.optionalInteger(VampireWave12CFactories.UNRE_TRAP_COUNTERS, 0);
            // Matteus, Flesh Sculptor (200960): burned 1 blood for +1 intercept vs archbishop/cardinal/regent political action
            case "200960" -> action.optionalInteger(VampireWave12EFactories.MATTEUS_INTERCEPT_BONUS, 0);
            // Antara (200108): +1 intercept against Sabbat vampires
            case "200108" -> (actor != null && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) ? 1 : 0;
            // Céleste Lamontagne (200259): +1 intercept against Camarilla vampires whose controller controls any Gehenna cards
            case "200259" -> {
                if (actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor)
                        && actor.controllerId() != null) {
                    UUID actorCtrl = actor.controllerId();
                    boolean controlsGehenna = game.views().anyMatch(v -> v.isInPlay()
                            && actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalCard().map(Card::isGehenna).orElse(false));
                    yield controlsGehenna ? 1 : 0;
                }
                yield 0;
            }
            default -> 0;
        } + (action.optionalId(VampireWave12DFactories.MARCIANA_INTERCEPT_RECIPIENT)
                .map(blocker.id()::equals)
                .orElse(false)
                ? action.optionalInteger(VampireWave12DFactories.MARCIANA_INTERCEPT_BONUS, 0)
                : 0);
    }

    /**
     * Clamps {@code totalIntercept} for vampire-specific hard intercept caps
     * ({@code Gaël Pilet} {@code 200491}: can never have more than 1 intercept).
     *
     * @param game           current game instance
     * @param action         ongoing action view
     * @param blocker        blocking minion view, may be null
     * @param totalIntercept computed non-negative intercept before clamping
     * @return effective clamped intercept
     */
    static int clampBlockerIntercept(Game game, ActionView action, View blocker, int totalIntercept) {
        if (blocker == null || blocker.isContested()) {
            return totalIntercept;
        }
        // Gaël Pilet (200491): can never have more than 1 intercept; any additional intercept is lost
        if ("200491".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))) {
            return Math.min(1, totalIntercept);
        }
        return totalIntercept;
    }

    /**
     * Fires vampire reactions when an action is unsuccessful (blocked or failed), such as
     * {@code Donatien} ({@code 200367}) recording Methuselahs who attempted an unsuccessful bleed.
     *
     * @param game   current game instance
     * @param action unsuccessful action view
     */
    static void onActionUnsuccessful(Game game, ActionView action) {
        if (game == null || action == null || action.actionKind() != ActionKind.BLEED) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        if (actingPlayerId == null) {
            return;
        }
        // Donatien (200367): record Methuselah who attempted an unsuccessful bleed since controller's last turn
        game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "200367".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(d -> VampireWave11FFactories.appendUuidToCsv(
                        d, VampireWave11FFactories.DONATIEN_FAILED_BLEEDERS, actingPlayerId));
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
    static boolean isBlockingForbidden(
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
        // Makarios, The Seducer (200899): cannot be blocked by a vampire with a seduction counter
        if (actor != null && !actor.isContested()
                && "200899".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, candidateBlocker)
                && candidateBlocker.optionalInteger(VampireWave12DFactories.MAKARIOS_SEDUCTION_COUNTERS, 0) > 0) {
            return true;
        }
        // Stanislava (201312) & Lord Fianna (200855): allies cannot block them
        if (actor != null && !actor.isContested()
                && ("201312".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                        || "200855".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                && CardRequirements.isAlly().test(game, candidateBlocker)) {
            return true;
        }
        // Antoinette Dubois (200111): Toreador and Toreador antitribu cannot block Antoinette
        if (actor != null && !actor.isContested()
                && "200111".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, candidateBlocker)
                && CardRequirements.hasAnyClan("Toreador", "Toreador antitribu").test(game, candidateBlocker)) {
            return true;
        }
        // Navar McClaren (201039), Marie-Pierre (200928) & Sajid al Misbah (201223): cannot block older vampires
        // Toy (201385) & Ambrosio Luis Monçada (200070): cannot block
        if (!candidateBlocker.isContested()) {
            String candCardId = candidateBlocker.optionalString(Attributes.CARD_ID).orElse(null);
            // Toy (201385), Ambrosio Luis Monçada (200070) & Basir (200175): cannot block
            if ("201385".equals(candCardId) || "200070".equals(candCardId) || "200175".equals(candCardId)) {
                return true;
            }
            // Calebros, The Martyr (200235): cannot block the action to steal his Prince of New York title
            if ("200235".equals(candCardId)
                    && action != null
                    && VampireWave11BFactories.CALEBROS_STEAL_TITLE_ACTION.equals(action.actionDefinitionId())) {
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
            // Volker, The Puppet Prince (201458): cannot attempt to block primogen
            if ("201458".equals(candCardId)
                    && actor != null
                    && CardRequirements.isVampire().test(game, actor)
                    && CardRequirements.hasTitle(Title.PRIMOGEN).test(game, actor)) {
                return true;
            }
            // Caroline Bishops (200250): cannot block non-Camarilla vampires
            if ("200250".equals(candCardId)
                    && actor != null
                    && CardRequirements.isVampire().test(game, actor)
                    && !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor)) {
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
    static int vampireBlockAttemptBloodCost(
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
        // Dr. Julius Sutphen (200378) & Ferox, The Rock Lord (200464): younger vampires must burn 1 blood to attempt to block
        if (actor != null && !actor.isContested()
                && ("200378".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                        || "200464".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()) {
            extra += 1;
        }
        // Giotto Verducci (200520): vampires must burn 1 blood to attempt to block Giotto
        if (actor != null && !actor.isContested()
                && "200520".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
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
    static void onBlockAttempted(Game game, ActionView action, View blocker) {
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
    static void onBlockFailed(Game game, ActionView action, UUID blockerId) {
        if (game == null || action == null || blockerId == null || !game.hasView(blockerId)) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || actor.isContested()) {
            return;
        }
        // Rigby, Crusade Vanguard (201190): if Rigby attempts to block a Sabbat vampire and fails, move 1 blood to predator's bishop not at full capacity
        View failedBlocker = game.getView(blockerId);
        if (!failedBlocker.isContested()
                && "201190".equals(failedBlocker.optionalString(Attributes.CARD_ID).orElse(null))
                && failedBlocker.optionalInteger(Attributes.BLOOD, 0) >= 1
                && CardRequirements.isVampire().test(game, actor)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) {
            PlayerView rigbyCtrl = failedBlocker.optionalId(Attributes.CONTROLLER)
                    .map(game.view()::player)
                    .orElse(null);
            PlayerView pred = rigbyCtrl != null ? rigbyCtrl.predator() : null;
            if (pred != null && !pred.isOusted()) {
                game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> pred.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0)
                                < v.integerValue(Attributes.CAPACITY, 0).value())
                        .findFirst()
                        .ifPresent(bishop -> {
                            StandardGameActions.payBlood(failedBlocker, 1);
                            StandardGameActions.gainBloodCapped(bishop, 1);
                        });
            }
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
    static void onBlockSucceeded(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || actor.isContested()) {
            return;
        }
        // Spleen, Georgio Gutterpunk (201311): if blocked by an older vampire, burns 1 blood before block resolution
        if ("201311".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, blocker)
                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        > actor.integerValue(Attributes.CAPACITY, 0).value()
                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
            StandardGameActions.payBlood(actor, 1);
        }
        // Assad Salhoum (200147): gains 1 blood when he successfully blocks (before combat begins)
        if (!blocker.isContested() && "200147".equals(blocker.optionalString(Attributes.CARD_ID).orElse(null))) {
            StandardGameActions.gainBloodCapped(blocker, 1);
        }
        // Cagliostro, The Grand Copht (200231): record blocking minion for post-combat corruption counter
        if ("200231".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            actor.set(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID, blocker.id());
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
        // Dónal O'Connor (200364): any vampire blocking Dónal burns 1 blood (before combat begins, if any)
        if ("200364".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, blocker)
                && blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
            StandardGameActions.payBlood(blocker, 1);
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

    /**
     * Tests whether {@code blocker} skips locking when successfully blocking {@code action}.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view
     * @return {@code true} if {@code blocker} does not lock
     */
    static boolean shouldSkipBlockerLock(Game game, ActionView action, View blocker) {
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
    static void onActionSucceeded(Game game, ActionView action) {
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
            // Sargon (201240): after Sargon performs a successful action, controller gains the Edge
            if (!actor.isContested() && "201240".equals(actorCardId) && actor.controllerId() != null) {
                game.view().set(Attributes.EDGE_HOLDER, actor.controllerId());
            }
            // Alonso Petrodon (200060): after bleeding successfully, inflict 1 unpreventable damage on each anarch controlled by bleed target
            if (!actor.isContested()
                    && "200060".equals(actorCardId)
                    && action.actionKind() == ActionKind.BLEED) {
                UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                if (bleedTargetId != null) {
                    game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            .filter(v -> !v.isContested())
                            .filter(v -> bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> CardRequirements.isVampire().test(game, v)
                                    && CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                            .toList()
                            .forEach(anarch -> VampireWave9DFactories.applyOneDamageToMinion(game, anarch));
                }
            }
            // Baba Yaga, the Iron Hag (200157): once/turn unlock when she successfully recruits an ally or employs a retainer
            if (!actor.isContested()
                    && "200157".equals(actorCardId)
                    && !actor.isUsedThisTurn("200157:recruit_employ_unlock")
                    && isRecruitOrEmployAction(game, action)) {
                actor.set(VampireWave13EFactories.BABA_YAGA_UNLOCK_READY, true);
            }
            // Vasiliy Vasilevich (201429): optional unlock after successfully bleeding controller's prey
            if (!actor.isContested()
                    && "201429".equals(actorCardId)
                    && action.actionKind() == ActionKind.BLEED
                    && actor.controllerId() != null) {
                PlayerView ctrl = game.view().player(actor.controllerId());
                UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                if (ctrl != null && bleedTargetId != null && bleedTargetId.equals(ctrl.preyId())) {
                    actor.set(VampireWave13FFactories.VASILIY_UNLOCK_READY, true);
                }
            }
            // Saqqaf, Keeper of the Grand Temple of Set (201236): once/turn gain 1 pool after successful action requiring [ser]
            if (!actor.isContested()
                    && "201236".equals(actorCardId)
                    && !actor.optionalBoolean(VampireWave12CFactories.SAQQAF_POOL_USED, false)
                    && actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                PlayerView saqCtrl = actor.optionalId(Attributes.CONTROLLER)
                        .map(game.view()::player)
                        .orElse(null);
                if (saqCtrl != null && !saqCtrl.isOusted()) {
                    saqCtrl.set(Attributes.POOL, saqCtrl.pool() + 1);
                    actor.set(VampireWave12CFactories.SAQQAF_POOL_USED, true);
                }
            }
            // Yusuf, Scribe of Alamut (201495): after successful equip of Banu Haqim equipment, unlock during discard phase
            if (!actor.isContested() && "201495".equals(actorCardId)) {
                Card eqCard = action.sourceCard().flatMap(View::optionalCard)
                        .or(() -> action.optionalCardId().map(game.cards()::byId))
                        .orElse(null);
                if (eqCard != null
                        && "Equipment".equalsIgnoreCase(eqCard.get(Card.TYPE))
                        && "Banu Haqim".equalsIgnoreCase(eqCard.get(Card.CLAN))) {
                    actor.set(VampireWave12CFactories.YUSUF_UNLOCK_READY, true);
                }
            }
            // Marciana Giovanni, Investigator (200913): bleed actions cost Marciana 1 additional blood
            if (!actor.isContested()
                    && "200913".equals(actorCardId)
                    && action.actionKind() == ActionKind.BLEED
                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(actor, 1);
            }
            // Reg Driscoll (201173): after successful equip action, may move the equipment to any ready minion you control
            if (!actor.isContested() && "201173".equals(actorCardId)) {
                View srcView = action.sourceCard().orElse(null);
                Card srcCard = srcView != null ? srcView.optionalCard().orElse(null) : null;
                if (srcView != null && srcCard != null
                        && "Equipment".equalsIgnoreCase(srcCard.get(Card.TYPE))
                        && srcView.isInPlay()
                        && actor.id().equals(srcView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                    actor.set(VampireWave12DFactories.REG_DRISCOLL_EQUIPPED_CARD, srcView.id());
                }
            }
            // Sutekh, The Dark God (201327): gain 1 pool after resolution of any successful action to recruit a mummy ally
            Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                    .orElse(null);
            if (resolvedCard != null && "Ally".equalsIgnoreCase(resolvedCard.get(Card.TYPE))) {
                String sub = resolvedCard.get(Card.SUBTYPE);
                String name = resolvedCard.name();
                boolean isMummy = (sub != null && sub.toLowerCase(java.util.Locale.ROOT).contains("mummy"))
                        || (name != null && name.toLowerCase(java.util.Locale.ROOT).contains("mummy"));
                if (isMummy) {
                    game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.isContested())
                            .filter(v -> "201327".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .toList()
                            .forEach(sutekh -> sutekh.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .filter(p -> !p.isOusted())
                                    .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1)));
                }
            }
            // Amenophobis (200073): draw 1 card (discard down) after resolution of any successful action requiring [ser]
            if (actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> "200073".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(am -> am.set(
                                VampireWave13AFactories.AMENOPHOBIS_SER_DRAW_COUNT,
                                am.optionalInteger(VampireWave13AFactories.AMENOPHOBIS_SER_DRAW_COUNT, 0) + 1));
            }
            // Black Annis (200200): non-hunt actions other than her enter-combat cost 1 additional blood
            if (!actor.isContested()
                    && "200200".equals(actorCardId)
                    && !StandardGameActions.HUNT.equals(action.actionDefinitionId())
                    && !"200200:enter_combat".equals(action.actionDefinitionId())
                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(actor, 1);
            }
            // Ganhuru (200493): if Ubende (201399) is ready, controller gains 1 pool when Ganhuru bleeds prey
            if (!actor.isContested()
                    && "200493".equals(actorCardId)
                    && action.actionKind() == ActionKind.BLEED
                    && actor.controllerId() != null) {
                PlayerView ctrl = game.view().player(actor.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                UUID targetPid = action.effectiveTargetPlayerId().orElse(preyId);
                boolean ubendeReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && "201399".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                if (ctrl != null && !ctrl.isOusted() && preyId != null && preyId.equals(targetPid) && ubendeReady) {
                    ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                }
            }
            // Idalia, Prophet of Guadalajara (200620): after successful equip action, may unlock in next discard phase
            if (!actor.isContested() && "200620".equals(actorCardId)) {
                boolean isEquipAction = action.actionKind() == ActionKind.EQUIP
                        || action.sourceCard().flatMap(View::optionalCard)
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false);
                if (isEquipAction) {
                    actor.set(VampireWave11DFactories.IDALIA_DISCARD_UNLOCK_READY, true);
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
            // Cock Robin (200284): once per turn, unlocks automatically at end of first successful action requiring [ani]
            if (!actor.isContested()
                    && "200284".equals(actorCardId)
                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !actor.optionalBoolean(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, false)
                    && actionCardRequiresDiscipline(game, action, Disciplines.ANIMALISM)) {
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
}
