package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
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

    /**
     * Fires vampire reactions when an Investment master card enters play ({@code Alan Sovereign}
     * {@code 200040}: add 1 additional counter from the blood bank).
     *
     * @param game       current game instance
     * @param playedCard newly played Investment card view
     */
    static void onInvestmentPlayed(Game game, View playedCard) {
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
    static void onGameActionEvaluated(Game game, GameActionView actionView, View controllerView) {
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
        // Jack Dawson (200653): when moved from uncontrolled to ready via influenceOut, arm weapon equip from hand
        if (StandardGameActions.INFLUENCE_OUT.equals(actionView.definition().id())) {
            actionView.subject()
                    .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(s -> !s.isContested())
                    .filter(s -> "200653".equals(s.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(jack -> {
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, true);
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, true);
                    });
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
        // Jack (200652): consume Master location pool discount when controller plays a Master location
        if (controllerView instanceof PlayerView ctrl
                && ctrl.optionalBoolean(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, false)
                && playedCard.isLocation()
                && "Master".equalsIgnoreCase(playedCard.get(Card.TYPE))) {
            ctrl.set(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, (String) null);
        }
        // Synesios (201331): arm 1-pool bonus master action prompt when controller plays an out-of-turn master card
        if (controllerView != null && "Master".equalsIgnoreCase(playedCard.get(Card.TYPE))) {
            boolean outOfTurn = (playedCard.get(Card.SUBTYPE) != null
                    && playedCard.get(Card.SUBTYPE).toLowerCase(java.util.Locale.ROOT).contains("out-of-turn"))
                    || game.view().optionalId(Attributes.ACTIVE_PLAYER)
                            .map(activeId -> !controllerView.id().equals(activeId))
                            .orElse(false);
            if (outOfTurn) {
                UUID pid = controllerView.id();
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> pid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201331".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .forEach(syn -> syn.set(VampireWave12CFactories.SYNESIOS_OOT_READY, true));
            }
            // Sascha Vykos (ADV) (201245): draw 1 card after another Methuselah plays a master card
            UUID playingPlayerId = controllerView.id();
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> !playingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "201245".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(sascha -> sascha.set(
                            VampireWave12DFactories.SASCHA_ADV_DRAW_COUNT,
                            sascha.optionalInteger(VampireWave12DFactories.SASCHA_ADV_DRAW_COUNT, 0) + 1));
        }
        // Antara (200108): burns 1 blood after any Methuselah plays a Gehenna event
        if (playedCard.isGehenna()) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200108".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                    .toList()
                    .forEach(antara -> StandardGameActions.payBlood(antara, 1));
        }
        // Cyscek (200307): if ready after any Methuselah plays a Gehenna event, controller gains Edge and caster burns 1 pool
        if (playedCard.isGehenna() && actionView.definition().type() == GameActionType.EVENT) {
            PlayerView caster = controllerView instanceof PlayerView pv ? pv : null;
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200307".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(cyscek -> {
                        if (cyscek.controllerId() != null) {
                            game.view().set(Attributes.EDGE_HOLDER, cyscek.controllerId());
                        }
                        if (caster != null && !caster.isOusted()) {
                            StandardGameActions.payPool(game, caster, 1);
                        }
                    });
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
    static void onCheckGameState(Game game) {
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
        // Sela (201259): after Sela becomes an archbishop, each ready bishop controlled by prey burns 1 blood
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "201259".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(VampireWave12CFactories.SELA_ARCHBISHOP_FIRED, false))
                .filter(v -> CardRequirements.hasTitle(Title.ARCHBISHOP).test(game, v))
                .toList()
                .forEach(sela -> {
                    sela.set(VampireWave12CFactories.SELA_ARCHBISHOP_FIRED, true);
                    PlayerView ctrl = sela.optionalId(Attributes.CONTROLLER)
                            .map(game.view()::player)
                            .orElse(null);
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey != null && !prey.isOusted()) {
                        game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> CardRequirements.isVampire().test(game, v))
                                .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .toList()
                                .forEach(b -> StandardGameActions.payBlood(b, 1));
                    }
                });
        // Lena Rowe (200830): cannot receive any title
        game.views()
                .filter(View::isInPlay)
                .filter(v -> "200830".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalString(Attributes.TITLE).isPresent())
                .toList()
                .forEach(lena -> {
                    lena.set(Attributes.TITLE, (String) null);
                    lena.set(Attributes.CITY, (String) null);
                });
        // Leandro (200826): enforce lose-all-transfers penalty upon entering influence phase
        if (game.view().phase() == Phase.INFLUENCE) {
            game.view().optionalId(Attributes.ACTIVE_PLAYER)
                    .map(game.view()::player)
                    .filter(p -> p.optionalBoolean(VampireWave12DFactories.LEANDRO_LOSE_TRANSFERS, false))
                    .ifPresent(p -> {
                        if (p.transfers() > 0) {
                            p.set(Attributes.TRANSFERS, 0);
                        }
                        p.set(VampireWave12DFactories.LEANDRO_LOSE_TRANSFERS, (String) null);
                    });
        }
        // Parmenides (201095): on entering play from uncontrolled, predator takes control until owner's next unlock phase
        game.views()
                .filter(v -> "201095".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(parm -> {
                    Region r = parm.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        parm.set(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && parm.optionalBoolean(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, false)) {
                        parm.set(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, (String) null);
                        PlayerView owner = parm.ownerId() != null ? game.view().player(parm.ownerId()) : null;
                        PlayerView pred = owner != null ? owner.predator() : null;
                        if (pred != null && !pred.isOusted() && !pred.id().equals(owner.id())) {
                            parm.set(Attributes.CONTROLLER, pred.id());
                            parm.set(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, true);
                        }
                    }
                });
        // Tori Longwood (201383): after controller's minion phase ends, lock Tori if she did not act this turn
        Phase curPhase = game.view().phase();
        if (curPhase == Phase.INFLUENCE || curPhase == Phase.DISCARD) {
            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
            if (activeId != null) {
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201383".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .filter(v -> !v.optionalBoolean(VampireWave12EFactories.TORI_ACTED_THIS_TURN, false))
                        .filter(v -> !v.optionalBoolean(VampireWave12EFactories.TORI_POST_MINION_CHECKED, false))
                        .toList()
                        .forEach(tori -> {
                            tori.set(Attributes.LOCKED, true);
                            tori.set(VampireWave12EFactories.TORI_POST_MINION_CHECKED, true);
                        });
            }
        }
        // Jack Dawson (200653): track uncontrolled state and arm equip-weapon trigger when entering ready
        game.views()
                .filter(v -> "200653".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(jack -> {
                    Region r = jack.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        jack.set(VampireWave11GFactories.JACK_DAWSON_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && !jack.isContested()
                            && jack.optionalBoolean(VampireWave11GFactories.JACK_DAWSON_WAS_UNCONTROLLED, false)
                            && !jack.optionalBoolean(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, false)) {
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, true);
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, true);
                    }
                });
        // Jimmy Dunn (200705): cannot be contested; if a second Jimmy enters play, burn the older copy instead
        List<View> jimmiesInPlay = game.views()
                .filter(View::isInPlay)
                .filter(v -> "200705".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View jimmy : jimmiesInPlay) {
            if (jimmy.optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0) == 0) {
                int nextSeq = game.view().optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0) + 1;
                game.view().set(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, nextSeq);
                jimmy.set(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, nextSeq);
            }
        }
        if (jimmiesInPlay.size() > 1) {
            int maxSeq = jimmiesInPlay.stream()
                    .mapToInt(v -> v.optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0))
                    .max()
                    .orElse(0);
            for (View jimmy : jimmiesInPlay) {
                if (jimmy.optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0) < maxSeq) {
                    jimmy.burn(Region.ASH_HEAP);
                }
            }
        }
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
        // Julius (200737): if Julius goes into torpor, burn him
        game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .filter(v -> "200737".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(julius -> julius.burn(Region.ASH_HEAP));
        // Damaskenos, Herald of the Sun (200310): Prince of Cairo -> ready Ministry burn 1 blood; Malkavian Justicar -> burn 2 blood
        game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "200310".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                .toList()
                .forEach(dam -> {
                    Title title = dam.enumValue(Attributes.TITLE, Title.class, null).value();
                    String city = dam.optionalString(Attributes.CITY).orElse("");
                    if (title == Title.PRINCE
                            && "Cairo".equalsIgnoreCase(city.trim())
                            && !dam.optionalBoolean(VampireWave11FFactories.DAMASKENOS_PRINCE_CAIRO_FIRED, false)) {
                        dam.set(VampireWave11FFactories.DAMASKENOS_PRINCE_CAIRO_FIRED, true);
                        burnBloodFromReadyMinistry(game, 1);
                    }
                    if (title == Title.JUSTICAR
                            && CardRequirements.hasClan("Malkavian").test(game, dam)
                            && !dam.optionalBoolean(VampireWave11FFactories.DAMASKENOS_JUSTICAR_FIRED, false)) {
                        dam.set(VampireWave11FFactories.DAMASKENOS_JUSTICAR_FIRED, true);
                        burnBloodFromReadyMinistry(game, 2);
                    }
                });
    }

    private static void burnBloodFromReadyMinistry(Game game, int amount) {
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Ministry").test(game, v))
                .toList()
                .forEach(min -> {
                    int burn = Math.min(amount, min.optionalInteger(Attributes.BLOOD, 0));
                    if (burn > 0) {
                        StandardGameActions.payBlood(min, burn);
                    }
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
    static boolean shouldDelayCardReplacement(Game game, UUID playerId) {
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
    static void onEndOfTurn(Game game, UUID endingPlayerId) {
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
     * Computes the effective replacement draw cap for {@code player}, accounting for
     * {@code Nedal, The Careless} ({@code 201040}) delaying combat-card replacement until
     * controller's next unlock phase.
     *
     * @param game   current game instance
     * @param player Methuselah drawing to hand size
     * @return effective hand-size target for automatic card replacement
     */
    static int effectiveReplacementHandSize(Game game, PlayerView player) {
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
    static void onCardReplaced(Game game, PlayerView player, CardView drawn) {
        onCardReplaced(game, player, drawn, DrawContext.handSizeRefill());
    }

    /**
     * Fires vampire hooks immediately after {@code player} draws or replaces a card, carrying
     * the completed {@link DrawContext}: {@code Slag} ({@code 201298}) referendum reveal,
     * {@code Blackhorse Tanner} ({@code 200204}) once-per-turn bottom-and-redraw tracking (on
     * own-library draws), and {@code Yseult} ({@code 201492}) Melpominee replacement extra-draw
     * trigger.
     *
     * @param game    current game instance
     * @param player  Methuselah who just drew a card
     * @param drawn   the newly drawn card view
     * @param context draw context describing why the draw occurred, may be null
     */
    static void onCardReplaced(Game game, PlayerView player, CardView drawn, DrawContext context) {
        if (game == null || player == null || drawn == null) {
            return;
        }
        DrawContext ctx = context != null ? context : DrawContext.handSizeRefill();
        UUID playerId = player.id();
        // Blackhorse Tanner (200204): remember just-drawn own-library card for optional once/turn bottom & redraw
        if (playerId.equals(drawn.ownerId())) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200204".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> !v.isUsedThisTurn("200204:bottom_redraw"))
                    .forEach(bh -> bh.set(VampireWave10IFactories.BLACKHORSE_LAST_DRAWN, drawn.id()));
        }
        if (!ctx.isReplacement()) {
            return;
        }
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
        // Count Vladimir Rustovitch (200296) & Duality (200391): optional +1 draw & discard down after replacing
        if (ctx.cause() == net.vekn.vtes.enums.DrawCause.CARD_PLAY_REPLACEMENT
                && ctx.playingMinionId() != null
                && ctx.sourceCardDefId() != null
                && game.hasView(ctx.playingMinionId())) {
            View playingMinion = game.getView(ctx.playingMinionId());
            if (playingMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !playingMinion.isContested()
                    && playerId.equals(playingMinion.optionalId(Attributes.CONTROLLER).orElse(null))) {
                String minionCardId = playingMinion.optionalString(Attributes.CARD_ID).orElse(null);
                Card replacedDef = game.cards().byId(ctx.sourceCardDefId());
                if ("200296".equals(minionCardId) && replacedDef != null) {
                    String type = replacedDef.get(Card.TYPE);
                    if (type != null && type.contains("Combat")) {
                        playingMinion.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                    }
                } else if ("200391".equals(minionCardId) && replacedDef != null) {
                    String vic = replacedDef.get(Disciplines.VICISSITUDE);
                    if (vic != null && !vic.isBlank()) {
                        playingMinion.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                    }
                }
            }
        }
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
    static void onPermanentBurning(Game game, View permanent, Region targetRegion) {
        if (game == null || permanent == null
                || (targetRegion != Region.ASH_HEAP && targetRegion != Region.REMOVED)
                || !CardRequirements.isVampire().test(game, permanent)) {
            return;
        }
        // Angela Decker (200090): after Angela is burned in combat, controller burns 2 pool
        UUID victimCtrl = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        // Augustus Giovanni (200149): record controlled vampire burned since controller's last turn
        if (targetRegion == Region.ASH_HEAP && victimCtrl != null) {
            PlayerView ctrlPlayer = game.view().player(victimCtrl);
            if (ctrlPlayer != null) {
                VampireWave11FFactories.appendUuidToCsv(
                        ctrlPlayer, VampireWave11FFactories.AUGUSTUS_BURNED_VAMPIRES, permanent.id());
            }
        }
        if ("200090".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && !permanent.isContested()
                && victimCtrl != null
                && game.view().currentCombat().isPresent()) {
            PlayerView ctrl = game.view().player(victimCtrl);
            if (ctrl != null && !ctrl.isOusted()) {
                StandardGameActions.payPool(game, ctrl, Math.min(2, ctrl.pool()));
            }
        }
        // Nakova, Advocate of Golconda (201034): if burned in combat, opposing minion takes 4 unpreventable damage
        if ("201034".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && !permanent.isContested()) {
            game.view().currentCombat()
                    .filter(c -> c.isCombatant(permanent.id()))
                    .map(c -> c.opposingMinionId(permanent.id()))
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .ifPresent(opp -> {
                        if (CardRequirements.isVampire().test(game, opp)) {
                            int blood = opp.optionalInteger(Attributes.BLOOD, 0);
                            if (blood >= 4) {
                                StandardGameActions.payBlood(opp, 4);
                            } else {
                                opp.set(Attributes.BLOOD, 0);
                                if (opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                    opp.moveTo(Region.TORPOR);
                                }
                            }
                        } else {
                            int life = opp.optionalInteger(Attributes.LIFE, 0) - 4;
                            if (life <= 0) {
                                opp.set(Attributes.LIFE, 0);
                                opp.burn(Region.ASH_HEAP);
                            } else {
                                opp.set(Attributes.LIFE, life);
                            }
                        }
                    });
        }
        // Aziz, Dammar of Istanbul (200155): +1 status counter after opposing vampire burned in combat
        // Unre, Keeper of Golgotha (201412): +1 trap counter after opposing minion burned in combat
        game.view().currentCombat()
                .filter(c -> c.isCombatant(permanent.id()))
                .map(c -> c.opposingMinionId(permanent.id()))
                .filter(game::hasView)
                .map(game::getView)
                .filter(opp -> opp.isInPlay() && !opp.isContested())
                .ifPresent(opp -> {
                    String oppCardId = opp.optionalString(Attributes.CARD_ID).orElse(null);
                    if ("200155".equals(oppCardId)) {
                        opp.set(VampireWave11BFactories.AZIZ_STATUS_COUNTERS,
                                opp.optionalInteger(VampireWave11BFactories.AZIZ_STATUS_COUNTERS, 0) + 1);
                    } else if ("201412".equals(oppCardId)) {
                        opp.set(VampireWave12CFactories.UNRE_TRAP_COUNTERS,
                                opp.optionalInteger(VampireWave12CFactories.UNRE_TRAP_COUNTERS, 0) + 1);
                    }
                });
        // Qufur am-Heru (201143): if burned from play, may move from ash heap to uncontrolled in next influence phase
        if ("201143".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))) {
            permanent.set(VampireWave12DFactories.QUFUR_RETURN_ELIGIBLE, true);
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
        UUID burnerId = game.view().currentCombat()
                .filter(c -> c.isCombatant(permanent.id()))
                .map(c -> c.opposingMinionId(permanent.id()))
                .or(() -> game.view().currentReferendum().isEmpty()
                        ? game.view().currentAction().map(ActionView::actingMinionId)
                        : Optional.empty())
                .orElse(null);
        // Husamettin (200614): after burning a vampire with a contract on them, search library for a Master: Discipline card
        if (burnerId != null && game.hasView(burnerId) && !burnerId.equals(permanent.id())) {
            View burnerCand = game.getView(burnerId);
            boolean hasContract = permanent.attachedViews().stream()
                    .anyMatch(VampireWave11GFactories::isContractCard);
            if (hasContract
                    && burnerCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !burnerCand.isContested()
                    && "200614".equals(burnerCand.optionalString(Attributes.CARD_ID).orElse(null))) {
                burnerCand.set(VampireWave11GFactories.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT,
                        burnerCand.optionalInteger(VampireWave11GFactories.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0) + 1);
            }
        }
        if (permanent.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            return;
        }
        Title title = permanent.enumValue(Attributes.TITLE, Title.class, null).value();
        if (title == null) {
            return;
        }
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
                            || "200434".equals(cardId)
                            || "200272".equals(cardId);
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
        // True Brujah Celerity restriction: Al-Muntathir (200038), Krassimir (200793), Lydia (200891), Mikael Birkholm (200988), Nu (201067), Shalmath (201274), Synesios (201331)
        if (Disciplines.CELERITY.equals(disciplineKey)
                && ("200038".equals(id) || "200793".equals(id) || "200891".equals(id) || "200988".equals(id)
                        || "201067".equals(id) || "201274".equals(id) || "201331".equals(id))) {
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

    /**
     * Computes vampire-specific rescue blood-cost modifiers when {@code actor} rescues
     * {@code target} from torpor.
     *
     * @param game   current game instance
     * @param actor  rescuing vampire view, may be null
     * @param target rescued vampire view, may be null
     * @return signed rescue blood-cost delta
     */
    static int rescueCostDelta(Game game, View actor, View target) {
        if (actor == null || target == null || actor.isContested()) {
            return 0;
        }
        int delta = 0;
        String actorCardId = actor.optionalString(Attributes.CARD_ID).orElse(null);
        // Adelino Da Silva (201635): rescuing an older vampire from torpor costs -2 blood
        if ("201635".equals(actorCardId)
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        > actor.integerValue(Attributes.CAPACITY, 0).value()) {
            delta -= 2;
        }
        // Zhara (201505): leave torpor action costs Zhara 1 less blood
        if ("201505".equals(actorCardId)
                && actor.id().equals(target.id())) {
            delta -= 1;
        }
        // Javier Montoya (200680): burns 1 less blood when rescuing a vampire in torpor
        if ("200680".equals(actorCardId)
                && !actor.id().equals(target.id())) {
            delta -= 1;
        }
        // Ankla Hotep (200100): rescuing Ankla from torpor costs 2 fewer blood
        if (!target.isContested()
                && "200100".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta -= 2;
        }
        // Miriam Benyona (200995) & Frondator (200485): rescuing a vampire from torpor costs -1 blood
        if (("200995".equals(actorCardId) || "200485".equals(actorCardId))
                && !actor.id().equals(target.id())) {
            delta -= 1;
        }
        // Mitchell, The Headhunter (201000): rescuing Mitchell from torpor costs +1 blood
        if (!target.isContested()
                && "201000".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            delta += 1;
        }
        return delta;
    }

    /**
     * Fires vampire hooks when {@code diablerist} finishes diablerizing {@code victim}.
     *
     * @param game           current game instance
     * @param diablerist     diablerist vampire view
     * @param victim         victim vampire view
     * @param victimCapacity evaluated capacity of {@code victim}
     */
    static void onDiablerieCompleted(Game game, View diablerist, View victim, int victimCapacity) {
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
    static boolean forbidsBloodHuntOnVictim(Game game, View diablerist, View victim) {
        // Harlan Graves (200570) & March Halcyon (200911): if diablerized, no blood hunt can be called
        if (victim != null && !victim.isContested()) {
            String victimId = victim.optionalString(Attributes.CARD_ID).orElse(null);
            if ("200570".equals(victimId) || "200911".equals(victimId)) {
                return true;
            }
        }
        // Muaziz (201017), Samat Ramal-Ra (201229) & Tariq, The Silent (201344): blood hunts cannot be called on them
        if (diablerist != null && !diablerist.isContested()) {
            String diabId = diablerist.optionalString(Attributes.CARD_ID).orElse(null);
            if ("201017".equals(diabId) || "201229".equals(diabId) || "201344".equals(diabId)) {
                return true;
            }
            // Theo Bell (201362): if controller controls a ready prince or justicar, blood hunts cannot be called on Theo
            if ("201362".equals(diabId) && game != null) {
                UUID ctrlId = diablerist.optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId != null && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether a passed Blood Hunt referendum sends {@code diablerist} to torpor instead of
     * burning them ({@code Genina, The Red Poet} {@code 200504}).
     *
     * @param game       current game instance
     * @param diablerist diablerist targeted by the passed Blood Hunt
     * @return {@code true} if {@code diablerist} goes to torpor instead of being burned
     */
    static boolean bloodHuntSendsToTorporInsteadOfBurn(Game game, View diablerist) {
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
    static void onUnlockPhaseBeforeUnlock(Game game, PlayerView activePlayer) {
        if (game == null || activePlayer == null) {
            return;
        }
        // Fida'i (200466): do not unlock as normal during controller's unlock phase
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && "200466".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(fidai -> fidai.set(Attributes.SKIP_NEXT_UNLOCK, true));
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
        // Bartholomew (200172): if unlocked and ready at start of controller's turn, gain 1 pool
        activePlayer.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> "200172".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(b -> activePlayer.set(Attributes.POOL, activePlayer.pool() + 1));
        // Arika (200135): if predator controls a ready Arika, active player pays 1 pool or burns each location
        PlayerView predator = activePlayer.predator();
        if (predator != null && !predator.isOusted() && !predator.id().equals(activePlayer.id())) {
            boolean predHasArika = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && predator.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "200135".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (predHasArika) {
                activePlayer.controlledPermanents().stream()
                        .filter(View::isInPlay)
                        .filter(v -> !v.isContested())
                        .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                        .toList()
                        .forEach(loc -> {
                            boolean preferBurn = loc.optionalBoolean(VampireWave11BFactories.ARIKA_PREFER_BURN, false);
                            if (preferBurn || activePlayer.pool() < 1) {
                                loc.burn(Region.ASH_HEAP);
                            } else {
                                StandardGameActions.payPool(game, activePlayer, 1);
                            }
                        });
            }
        }
        // Marianna (200925): while Marianna is ready, any other Methuselah controlling a ready Giovanni burns 1 pool during their unlock phase
        boolean activeControlsReadyGiovanni = activePlayer.controlledPermanents().stream()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan("Giovanni").test(game, v));
        if (activeControlsReadyGiovanni) {
            int mariannaCount = (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> !activePlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "200925".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
            if (mariannaCount > 0 && activePlayer.pool() > 0) {
                StandardGameActions.payPool(game, activePlayer, Math.min(mariannaCount, activePlayer.pool()));
            }
        }
        // Leandro (200826): during each other Methuselah's unlock phase while ready, prompt burn 1 pool or lose transfers
        boolean otherControlsLeandro = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && !activePlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "200826".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (otherControlsLeandro) {
            activePlayer.set(VampireWave12DFactories.LEANDRO_CHOICE_PENDING, true);
        }
        // Parmenides (201095): return control to owner on owner's next unlock phase
        game.views()
                .filter(View::isInPlay)
                .filter(v -> "201095".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> activePlayer.id().equals(v.ownerId()))
                .filter(v -> v.optionalBoolean(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, false))
                .toList()
                .forEach(parm -> {
                    parm.set(Attributes.CONTROLLER, activePlayer.id());
                    parm.set(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, (String) null);
                });
        // Wilhelm Waldburg (201468): if Wilhelm's title is contested, contesting cost is +1 blood for other vampires
        boolean wilhelmContestedTitle = game.views().anyMatch(v ->
                v.isInPlay()
                        && !v.isContested()
                        && "201468".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalBoolean(Attributes.CONTESTED_TITLE, false));
        if (wilhelmContestedTitle) {
            activePlayer.controlledPermanents().stream()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .filter(v -> !"201468".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                    .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                            && "Berlin".equalsIgnoreCase(v.optionalString(Attributes.CITY).orElse("").trim()))
                    .toList()
                    .forEach(other -> {
                        if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            StandardGameActions.payBlood(other, 1);
                        } else {
                            other.set(Attributes.TITLE, (String) null);
                            other.set(Attributes.CITY, (String) null);
                            other.set(Attributes.CONTESTED_TITLE, false);
                        }
                    });
        }
        // Egothha (200405): during controller's unlock phase while ready, prey burns top library card; if Master, Egothha gains 1 blood
        PlayerView prey = activePlayer.prey();
        if (prey != null && !prey.isOusted() && !prey.id().equals(activePlayer.id())) {
            activePlayer.controlledPermanents().stream()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200405".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(egothha -> {
                        List<CardView> preyLib = prey.library();
                        if (!preyLib.isEmpty()) {
                            CardView top = preyLib.stream()
                                    .min(java.util.Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                    .orElse(preyLib.getFirst());
                            boolean isMaster = top.optionalCard()
                                    .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false);
                            top.moveTo(Region.ASH_HEAP);
                            prey.reconcile();
                            if (isMaster) {
                                StandardGameActions.gainBloodCapped(egothha, 1);
                            }
                        }
                    });
        }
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
        // Ulugh Beg (201404), Unmada (201410), Christopher Houghton (200275), Cagliostro (200231): +1 discard phase action
        return (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> activePlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    String cardId = v.optionalString(Attributes.CARD_ID).orElse(null);
                    return "201404".equals(cardId) || "201410".equals(cardId)
                            || "200275".equals(cardId) || "200231".equals(cardId);
                })
                .count();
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
                if (pv.optionalBoolean(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, false)) {
                    pv.set(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, (String) null);
                }
                if (pv.optionalBoolean(VampireWave12DFactories.LEANDRO_CHOICE_PENDING, false)) {
                    pv.set(VampireWave12DFactories.LEANDRO_CHOICE_PENDING, (String) null);
                }
            }
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId != null) {
            // Qufur am-Heru (201143): expire ash-heap revival window after owner's turn finishes
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                    .filter(v -> activePlayerId.equals(v.ownerId()))
                    .filter(v -> v.optionalBoolean(VampireWave12DFactories.QUFUR_RETURN_ELIGIBLE, false))
                    .toList()
                    .forEach(q -> q.set(VampireWave12DFactories.QUFUR_RETURN_ELIGIBLE, (String) null));
            PlayerView activePlayer = game.view().player(activePlayerId);
            if (activePlayer != null
                    && activePlayer.optionalString(VampireWave11FFactories.AUGUSTUS_BURNED_VAMPIRES).isPresent()) {
                activePlayer.set(VampireWave11FFactories.AUGUSTUS_BURNED_VAMPIRES, (String) null);
            }
            game.views()
                    .filter(v -> activePlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> v.optionalString(VampireWave11FFactories.DONATIEN_FAILED_BLEEDERS).isPresent())
                    .toList()
                    .forEach(d -> d.set(VampireWave11FFactories.DONATIEN_FAILED_BLEEDERS, (String) null));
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
        game.views()
                .filter(v -> v.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)
                        || v.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).isPresent()
                        || v.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).isPresent()
                        || v.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).isPresent()
                        || v.optionalBoolean(VampireWave9AFactories.AISATA_RETURN_PENDING, false)
                        || v.optionalInteger(VampireWave9AFactories.ANDRE_LEROUX_BLEED_BONUS, 0) != 0
                        || v.optionalId(VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER).isPresent()
                        || v.optionalBoolean(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, false)
                        || v.optionalId(VampireWave9BFactories.HECATE_BLEED_TARGET).isPresent()
                        || v.optionalString(VampireWave9EFactories.ANKOU_HUNTED_TARGETS).isPresent()
                        || v.optionalId(VampireWave9FFactories.LORENZO_STEAL_TARGET).isPresent()
                        || v.optionalBoolean(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, false)
                        || v.optionalBoolean(VampireWave10EFactories.JOLAN_UNLOCK_READY, false)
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
                        || v.optionalBoolean(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, false)
                        || v.optionalBoolean(VampireWave11DFactories.IDALIA_DISCARD_UNLOCK_READY, false)
                        || v.optionalId(VampireWave11FFactories.JALAL_REMATCH_TARGET).isPresent()
                        || v.optionalBoolean(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, false)
                        || v.optionalBoolean(VampireWave11GFactories.KLAUS_CANCELLED_THIS_TURN, false)
                        || v.optionalBoolean(VampireWave12CFactories.SAQQAF_POOL_USED, false)
                        || v.optionalBoolean(VampireWave12CFactories.SYNESIOS_OOT_READY, false)
                        || v.optionalBoolean(VampireWave12CFactories.YUSUF_UNLOCK_READY, false)
                        || v.optionalId(VampireWave12DFactories.REG_DRISCOLL_EQUIPPED_CARD).isPresent()
                        || v.optionalBoolean(VampireWave12DFactories.SASCHA_HAND_SIZE_READY, false)
                        || v.optionalBoolean(VampireWave12DFactories.SASCHA_HAND_SIZE_USED, false)
                        || v.optionalBoolean(VampireWave12EFactories.TORI_ACTED_THIS_TURN, false)
                        || v.optionalBoolean(VampireWave12EFactories.TORI_POST_MINION_CHECKED, false)
                        || v.optionalBoolean(VampireWave12EFactories.VULTURE_UNLOCK_USED, false)
                        || v.optionalId(VampireWave12EFactories.VIOLET_CAP_TARGET).isPresent()
                        || v.optionalId(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID).isPresent())
                .toList()
                .forEach(v -> {
                    v.set(Attributes.BOLESLAW_STRENGTH_BONUS, (String) null);
                    v.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    v.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    v.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (UUID) null);
                    v.set(VampireWave9AFactories.AISATA_RETURN_PENDING, (String) null);
                    v.set(VampireWave9AFactories.ANDRE_LEROUX_BLEED_BONUS, (String) null);
                    v.set(VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER, (UUID) null);
                    v.set(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                    v.set(VampireWave9BFactories.HECATE_BLEED_TARGET, (UUID) null);
                    v.set(VampireWave9EFactories.ANKOU_HUNTED_TARGETS, (String) null);
                    v.set(VampireWave9FFactories.LORENZO_STEAL_TARGET, (UUID) null);
                    v.set(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, (String) null);
                    v.set(VampireWave10EFactories.JOLAN_UNLOCK_READY, (String) null);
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
                    v.set(VampireWave11DFactories.IDALIA_DISCARD_UNLOCK_READY, (String) null);
                    v.set(VampireWave11FFactories.JALAL_REMATCH_TARGET, (UUID) null);
                    v.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, (String) null);
                    v.set(VampireWave11GFactories.KLAUS_CANCELLED_THIS_TURN, (String) null);
                    v.set(VampireWave12CFactories.SAQQAF_POOL_USED, (String) null);
                    v.set(VampireWave12CFactories.SYNESIOS_OOT_READY, (String) null);
                    v.set(VampireWave12CFactories.YUSUF_UNLOCK_READY, (String) null);
                    v.set(VampireWave12DFactories.REG_DRISCOLL_EQUIPPED_CARD, (UUID) null);
                    v.set(VampireWave12DFactories.SASCHA_HAND_SIZE_READY, (String) null);
                    v.set(VampireWave12DFactories.SASCHA_HAND_SIZE_USED, (String) null);
                    v.set(VampireWave12EFactories.TORI_ACTED_THIS_TURN, (String) null);
                    v.set(VampireWave12EFactories.TORI_POST_MINION_CHECKED, (String) null);
                    v.set(VampireWave12EFactories.VULTURE_UNLOCK_USED, (String) null);
                    v.set(VampireWave12EFactories.VIOLET_CAP_TARGET, (UUID) null);
                    v.set(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID, (UUID) null);
                });
    }
}
