package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 22 Political Action cards (all 56 remaining cards in
 * {@code StandardCardsPoliticalActions}): titles, sect acceptances, table-wide referendums,
 * minion attachments, pool/blood allocations, seating changes, and permanent political cards.
 */
public final class PoliticalWave22Factories {

    private static final String POLITICAL_ACTION_TYPE = "Political Action";
    private static final String INQUISITOR_TRAIT = "inquisitor";
    private static final String TARGET_COUNTER_ATTR = "deployTheHandCounter";
    private static final String THREAT_COUNTER_ATTR = "sabbatThreatCounters";
    private static final String PLAYED_ONCE_PREFIX = "playedOnce:";
    private static final String SABBAT_INQUISITOR_ID = "101666";

    private PoliticalWave22Factories() {
    }

    // =========================================================================
    // Group A: A–E (14 cards)
    // =========================================================================

    /**
     * Builds {@code Alastor} ({@code 100038}): requires Justicar or Inner Circle; choose a ready
     * Camarilla vampire -> attach (max 1), equip first equipment from library if available at half
     * cost rounded down; host gets +1 stealth D enter-combat action and cannot commit diablerie.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alastor(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                isReady(), vampireOfSect(Sect.CAMARILLA), notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Alastor")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> {
                                            putReferendumCardInPlayOnHost(game, ref, target);
                                            target.set(Attributes.OPTION, "alastor:noDiablerie");
                                            PlayerView caller = game.view().player(ref.callingPlayerId());
                                            caller.library().stream()
                                                    .filter(c -> c.optionalCard()
                                                            .map(cd -> cd.get(Card.TYPE) != null
                                                                    && cd.get(Card.TYPE).contains("Equipment"))
                                                            .orElse(false))
                                                    .findFirst()
                                                    .ifPresent(eq -> {
                                                        int poolCost = parseCost(eq.optionalCard()
                                                                .map(cd -> cd.get(Card.POOL_COST)).orElse(null)) / 2;
                                                        int bloodCost = parseCost(eq.optionalCard()
                                                                .map(cd -> cd.get(Card.BLOOD_COST)).orElse(null)) / 2;
                                                        if (poolCost > 0 && caller.pool() >= poolCost) {
                                                            StandardGameActions.payPool(game, caller, poolCost);
                                                        }
                                                        if (bloodCost > 0
                                                                && target.optionalInteger(Attributes.BLOOD, 0) >= bloodCost) {
                                                            StandardGameActions.payBlood(target, bloodCost);
                                                        }
                                                        eq.set(Attributes.CONTROLLER, target.controllerId());
                                                        eq.moveTo(Region.IN_PLAY);
                                                        target.attachView(eq);
                                                        eq.syncProvidedGameActions();
                                                        game.reconcile();
                                                    });
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Alastor: Enter Combat with Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .baseStealth(1))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerAttachedToMinion())
                        .argument(readyVampireTargetArg()));
    }

    /**
     * Builds {@code Anathema} ({@code 100060}): requires Prince or Justicar; choose a ready
     * vampire -> attach; if attached vampire reaches 0 blood in combat, burn it and opposing
     * controller gains pool equal to its capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anathema(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("Anathema")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_burn")
                        .onMinionEnterTorpor()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            if (card == null || !card.isInPlay() || card.attachedToId().isEmpty()
                                    || game.view().currentCombat().isEmpty()
                                    || !card.attachedToId().get().equals(ctx.subjectId())) {
                                return;
                            }
                            card.attachedToId()
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(host -> {
                                        int cap = capacityOf(host);
                                        game.view().currentCombat().ifPresent(combat -> {
                                            UUID oppId = host.id().equals(combat.actingMinionId())
                                                    ? combat.defendingMinionId()
                                                    : combat.actingMinionId();
                                            if (oppId != null && game.hasView(oppId)) {
                                                PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                                                gainPool(oppCtrl, cap);
                                            }
                                        });
                                        host.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        })
                        .build());
    }

    /**
     * Builds {@code Ancient Influence} ({@code 100064}): max 1 per game; each Methuselah gains
     * pool equal to a ready vampire they control's capacity, then burns 5 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ancientInfluence(String id) {
        return CardBuilder.create(id)
                .name("Ancient Influence")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(PLAYED_ONCE_PREFIX + id, true))
                                .resolvePassed((game, ref) -> activePlayers(game).forEach(p -> {
                                    int bestCap = game.views()
                                            .filter(v -> p.id().equals(v.controllerId())
                                                    && isReady().test(game, v) && isVampire().test(game, v))
                                            .mapToInt(PoliticalWave22Factories::capacityOf)
                                            .max().orElse(0);
                                    gainPool(p, bestCap);
                                    StandardGameActions.payPool(game, p, 5);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().optionalBoolean(PLAYED_ONCE_PREFIX + id, false))));
    }

    /**
     * Builds {@code Auto-da-fé} ({@code 100116}): requires Cardinal, Regent, or Inquisitor; choose
     * a vampire with capacity < 8 -> controller burns {@code 8 - capacity} pool or burns vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder autoDaFe(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(), (g, v) -> capacityOf(v) < 8);
        return CardBuilder.create(id)
                .name("Auto-da-fé")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            int cost = Math.max(0, 8 - capacityOf(v));
                                            PlayerView ctrl = game.view().player(v.controllerId());
                                            if (ctrl.pool() >= cost) {
                                                StandardGameActions.payPool(game, ctrl, cost);
                                            } else {
                                                v.burn(Region.ASH_HEAP);
                                                game.reconcile();
                                            }
                                        })))
                        .assignable(anyOf(vampireWithTitle(Title.CARDINAL, Title.REGENT),
                                allOf(isVampire(), isInquisitor())))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Beyond Reproach} ({@code 100158}): requires Prince; put in play (Primogen
     * cannot attempt political actions and get -1 vote); any vampire may call +1 stealth referendum
     * to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder beyondReproach(String id) {
        return CardBuilder.create(id)
                .name("Beyond Reproach")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(vampireWithTitle(Title.PRINCE))
                        .usable(isReadyAndUnlocked()))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Beyond Reproach", isVampire()));
    }

    /**
     * Builds {@code Blood Siege} ({@code 100210}): requires Archbishop, Priscus, Cardinal, or
     * Regent; choose a ready Sabbat vampire and a ready Prince -> Prince loses title, card attaches
     * to Sabbat vampire as Archbishop of that city.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodSiege(String id) {
        BiPredicate<Game, View> sabbatFilter = allOf(isReady(), vampireOfSect(Sect.SABBAT));
        BiPredicate<Game, View> princeFilter = allOf(isReady(), vampireWithTitle(Title.PRINCE));
        return CardBuilder.create(id)
                .name("Blood Siege")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(Attributes.TITLE, Title.ARCHBISHOP)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), sabbatFilter))
                                        .build())
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), princeFilter))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    View sabbat = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    View prince = ref.optionalId(Attributes.TARGET_MINION_2)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (sabbat == null || prince == null) {
                                        return;
                                    }
                                    String city = Optional.ofNullable(prince.value(Attributes.CITY, null).value())
                                            .filter(s -> !s.isBlank())
                                            .or(() -> prince.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                            .or(() -> prince.optionalCard().map(c -> c.get(Card.CITY))
                                                    .filter(s -> !s.isBlank()))
                                            .orElse(null);
                                    stripTitle(game, prince);
                                    putReferendumCardInPlayOnHost(game, ref, sabbat);
                                    if (city != null && !city.isBlank()) {
                                        ref.action().flatMap(ActionView::sourceCard)
                                                .ifPresent(c -> c.set(Attributes.CITY, city));
                                        sabbat.set(Attributes.CITY, city);
                                    }
                                    game.checkTitleContest(sabbat);
                                    game.reconcile();
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                hasMatchingView(sabbatFilter), hasMatchingView(princeFilter))));
    }

    /**
     * Builds {@code Brinksmanship} ({@code 100255}): cost 1 pool; put in play (Methuselah with
     * empty library and less than full hand at unlock must withdraw or be ousted).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brinksmanship(String id) {
        return CardBuilder.create(id)
                .name("Brinksmanship")
                .type(POLITICAL_ACTION_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(1))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_check")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            if (card == null || !card.isInPlay() || card.isContested()) {
                                return;
                            }
                            UUID activeId = game.view().activePlayerId();
                            if (activeId == null) {
                                return;
                            }
                            PlayerView active = game.view().player(activeId);
                            if (active.library().isEmpty() && active.hand().size() < active.effectiveHandSize()) {
                                active.set(Attributes.OPTION, "brinksmanship:mustWithdraw");
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Camarilla Exemplary} ({@code 100284}): requires Camarilla vampire; choose a
     * Camarilla vampire -> for remainder of game, any vampire attempting to block it burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camarillaExemplary(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.CAMARILLA));
        return CardBuilder.create(id)
                .name("Camarilla Exemplary")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> v.set(Attributes.OPTION, "blockBurnBlood:1"))))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Camarilla Threat} ({@code 100285}): put in play (discard phase action costs +1
     * pool); any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camarillaThreat(String id) {
        return permanentPoliticalWithBurnRef(id, "Camarilla Threat", isVampire(), isVampire());
    }

    /**
     * Builds {@code Cunctator Motion} ({@code 100481}): banned ante political action; rearranges
     * ante cards among surviving Methuselahs when playing for ante.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cunctatorMotion(String id) {
        return CardBuilder.create(id)
                .name("Cunctator Motion")
                .type(POLITICAL_ACTION_TYPE)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> game.view().set(Attributes.OPTION, "anteRearranged")))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Deploy the Hand} ({@code 100525}): requires ready Archbishop, Cardinal, or
     * Regent; choose 1+ Methuselahs without a target counter -> each gets a target counter (unlock
     * trigger deals 2 unpreventable damage to a ready minion; burn Edge to remove counter).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deployTheHand(String id) {
        return CardBuilder.create(id)
                .name("Deploy the Hand")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> activePlayers(av.game()).stream()
                                                .filter(p -> !p.optionalBoolean(TARGET_COUNTER_ATTR, false))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            p.set(TARGET_COUNTER_ATTR, true);
                                        }
                                    }
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> activePlayers(game).stream()
                                        .anyMatch(p -> !p.optionalBoolean(TARGET_COUNTER_ATTR, false)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_damage")
                        .name("Deploy the Hand: Choose Ready Minion to Take 2 Unpreventable Damage")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_damage")
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && active.optionalBoolean(TARGET_COUNTER_ATTR, false)
                                && game.views().anyMatch(v -> active.id().equals(v.controllerId())
                                        && isReady().test(game, v) && isMinion().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v) && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":unlock_damage");
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(m -> dealDamage(game, m, 2));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Deploy the Hand: Burn Edge to Remove Target Counter")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && subject instanceof PlayerView p
                                && p.optionalBoolean(TARGET_COUNTER_ATTR, false)
                                && game.view().hasEdge(p.id()))
                        .evaluate((game, av) -> {
                            PlayerView p = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            p.set(TARGET_COUNTER_ATTR, (String) null);
                        }));
    }

    /**
     * Builds {@code Dogs of War} ({@code 100569}): Brujah antitribu; put in play; Brujah antitribu
     * can enter combat with a minion as a D action; burn to cancel a blood hunt on a Brujah
     * antitribu; any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dogsOfWar(String id) {
        return CardBuilder.create(id)
                .name("Dogs of War")
                .type(POLITICAL_ACTION_TYPE)
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Dogs of War: Enter Combat with Minion")
                        .action(ActionDefinition.builder()
                                .enterCombat())
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isContested())
                        .argument(readyMinionTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_blood_hunt")
                        .name("Dogs of War: Burn to Cancel Blood Hunt on Brujah antitribu")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentReferendum()
                                        .filter(r -> StandardGameActions.BLOOD_HUNT_REFERENDUM
                                                .equals(r.definition().id()))
                                        .flatMap(ReferendumView::targetMinion)
                                        .map(m -> hasClan("Brujah antitribu").test(game, m))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentReferendum().ifPresent(ReferendumView::failFromEffect);
                        }))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Dogs of War", isVampire()));
    }

    /**
     * Builds {@code Dramatic Upheaval} ({@code 100583}): banned; choose another Methuselah ->
     * switch places with that Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dramaticUpheaval(String id) {
        return CardBuilder.create(id)
                .name("Dramatic Upheaval")
                .type(POLITICAL_ACTION_TYPE)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(otherId ->
                                        swapPlayerSeats(game, ref.callingPlayerId(), otherId))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> activePlayers(game).size() >= 2)));
    }

    /**
     * Builds {@code Eat the Rich} ({@code 100605}): requires Anarch; titled vampires get -1 vote;
     * choose 1+ Methuselahs -> each burns 1 pool (+3 more if they control a ready titled vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eatTheRich(String id) {
        return CardBuilder.create(id)
                .name("Eat the Rich")
                .type(POLITICAL_ACTION_TYPE)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> penalizeTitledVotes(game, ref))
                                .term(anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p == null || p.isOusted()) {
                                            continue;
                                        }
                                        boolean hasTitled = game.views().anyMatch(v -> pid.equals(v.controllerId())
                                                && isReady().test(game, v) && isVampire().test(game, v)
                                                && isTitled().test(game, v));
                                        StandardGameActions.payPool(game, p, hasTitled ? 4 : 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked()));
    }

    // =========================================================================
    // Group B: F–K (14 cards)
    // =========================================================================

    /**
     * Builds {@code First Tradition: The Masquerade} ({@code 100737}): requires Prince or Justicar;
     * put in play with 6 remaining pool-burn counters; each Methuselah burns 2 pool during their
     * unlock phase; burns when controller has burned 6 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder firstTraditionTheMasquerade(String id) {
        return CardBuilder.create(id)
                .name("First Tradition: The Masquerade")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PlayerView caller = game.view().player(ref.callingPlayerId());
                                    putReferendumCardInPlayOnPlayer(game, ref, caller);
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.COUNTERS, 6));
                                }))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            UUID activeId = game.view().activePlayerId();
                            if (card == null || !card.isInPlay() || card.isContested() || activeId == null) {
                                return;
                            }
                            PlayerView active = game.view().player(activeId);
                            StandardGameActions.payPool(game, active, 2);
                            if (activeId.equals(card.controllerId())) {
                                int rem = card.optionalInteger(Attributes.COUNTERS, 6) - 2;
                                if (rem <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.COUNTERS, rem);
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Free States Rant} ({@code 100790}): requires Independent or Anarch vampire;
     * titled vampires get -1 vote; allocate {@code ceil(capacity / 2)} points (max 3 per vampire)
     * among ready vampires -> each burns blood equal to allocated points.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder freeStatesRant(String id) {
        return CardBuilder.create(id)
                .name("Free States Rant")
                .type(POLITICAL_ACTION_TYPE)
                .sect(Sect.INDEPENDENT, Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> penalizeTitledVotes(game, ref))
                                .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                        .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                        .candidates(av -> matchingViews(av.game(), allOf(isReady(), isVampire())))
                                        .exactTotal(av -> {
                                            int cap = av.game().view().currentAction()
                                                    .flatMap(ActionView::actingMinion)
                                                    .map(PoliticalWave22Factories::capacityOf)
                                                    .orElse(2);
                                            return Math.max(1, (cap + 1) / 2);
                                        })
                                        .minTargets(1)
                                        .minPerTarget(1)
                                        .maxPerTarget(3)
                                        .unit("blood")
                                        .build())
                                .resolvePassed((game, ref) -> ref.allocationsRaw().ifPresent(raw -> {
                                    Map<UUID, Integer> allocs = PoliticalReferendumActions.parseAllocations(raw);
                                    allocs.forEach((vid, amt) -> {
                                        if (game.hasView(vid)) {
                                            View v = game.getView(vid);
                                            int burn = Math.min(amt, v.optionalInteger(Attributes.BLOOD, 0));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(v, burn);
                                            }
                                        }
                                    });
                                })))
                        .assignable(anyOf(vampireOfSect(Sect.INDEPENDENT), vampireOfSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Giovanni Acceptance} ({@code 100829}): put in play; Giovanni become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giovanniAcceptance(String id) {
        return clanAcceptanceToCamarilla(id, "Giovanni Acceptance", "Giovanni");
    }

    /**
     * Builds {@code Hiding in the Open} ({@code 100922}): requires Laibon (max 1); attach to
     * acting Laibon (+1 bleed; cards requiring a non-Laibon title cannot be played on/against it).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hidingInTheOpen(String id) {
        return CardBuilder.create(id)
                .name("Hiding in the Open")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 1, "Hiding in the Open (+1 bleed)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> ref.callingMinion()
                                        .ifPresent(actor -> putReferendumCardInPlayOnHost(game, ref, actor))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Hierophant} ({@code 100923}): Ministry; choose any Ministry -> attach (+1 vote;
     * vampire blocking this vampire burns 1 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hierophant(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfClan("Ministry"));
        return CardBuilder.create(id)
                .name("Hierophant")
                .type(POLITICAL_ACTION_TYPE)
                .clan("Ministry")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 1, "Hierophant (+1 vote)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            putReferendumCardInPlayOnHost(game, ref, v);
                                            v.set(Attributes.OPTION, "blockBurnBlood:1");
                                        })))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code High Stakes} ({@code 100928}): Ventrue, banned ante political action; each
     * Methuselah antes top card of library (moves to removed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highStakes(String id) {
        return CardBuilder.create(id)
                .name("High Stakes")
                .type(POLITICAL_ACTION_TYPE)
                .clan("Ventrue")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> activePlayers(game).forEach(p -> {
                                    List<CardView> lib = p.library();
                                    if (!lib.isEmpty()) {
                                        lib.get(0).moveTo(Region.REMOVED);
                                        game.reconcile();
                                    }
                                })))
                        .assignable(vampireOfClan("Ventrue"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Imperator} ({@code 100960}): unique Camarilla title (3 votes); choose a
     * Camarilla vampire with capacity 8 or more -> attach (+3 votes, +3 blood hunt votes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder imperator(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.CAMARILLA), hasMinCapacity(8));
        return CardBuilder.create(id)
                .name("Imperator")
                .type(POLITICAL_ACTION_TYPE)
                .unique()
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 3, "Imperator (+3 votes)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Information Exchange} ({@code 102383}): Nosferatu; allocate 3 pool burn among
     * 1+ Methuselahs and choose one of them to discard 1 card from their hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder informationExchange(String id) {
        return CardBuilder.create(id)
                .name("Information Exchange")
                .type(POLITICAL_ACTION_TYPE)
                .clan("Nosferatu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 3))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    ref.allocationsRaw().ifPresent(raw -> {
                                        Map<UUID, Integer> allocs = PoliticalReferendumActions.parseAllocations(raw);
                                        allocs.forEach((pid, amt) -> {
                                            PlayerView p = game.view().player(pid);
                                            if (p != null && !p.isOusted()) {
                                                StandardGameActions.payPool(game, p, amt);
                                            }
                                        });
                                    });
                                    ref.targetPlayer().ifPresent(chosen -> {
                                        List<CardView> hand = chosen.hand();
                                        if (!hand.isEmpty()) {
                                            hand.get(0).moveTo(Region.ASH_HEAP);
                                            game.reconcile();
                                        }
                                    });
                                }))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Investiture} ({@code 101003}): requires Cardinal or Regent; each ready Cardinal
     * gets +1 vote; Camarilla vampires cannot vote; choose a Sabbat vampire -> attach granting
     * {@link Title#PRISCUS}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder investiture(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Investiture")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(Attributes.TITLE, Title.PRISCUS)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> {
                                    ref.prohibitVoterSect(Sect.CAMARILLA);
                                    game.views()
                                            .filter(v -> isReady().test(game, v)
                                                    && vampireWithTitle(Title.CARDINAL).test(game, v))
                                            .forEach(c -> ref.addMinionBonusVotes(c.id(), 1));
                                })
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireWithTitle(Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Invitation Accepted} ({@code 101004}): put in play; Ministry become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder invitationAccepted(String id) {
        return clanAcceptanceToCamarilla(id, "Invitation Accepted", "Ministry");
    }

    /**
     * Builds {@code Jericho Founding} ({@code 101022}): requires non-Camarilla vampire; burn all
     * in-play locations.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jerichoFounding(String id) {
        return simplePolitical(id, "Jericho Founding",
                allOf(isVampire(), not(hasSect(Sect.CAMARILLA))),
                isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> v.isInPlay()
                                && v.optionalCard().map(Card::isLocation).orElse(false))
                        .toList()
                        .forEach(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc)));
    }

    /**
     * Builds {@code Kindred Restructure} ({@code 101052}): banned; requires Prince or Justicar;
     * choose another Methuselah to swap seats with in the new seating order.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kindredRestructure(String id) {
        return CardBuilder.create(id)
                .name("Kindred Restructure")
                .type(POLITICAL_ACTION_TYPE)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(otherId ->
                                        swapPlayerSeats(game, ref.callingPlayerId(), otherId))))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> activePlayers(game).size() >= 2)));
    }

    /**
     * Builds {@code Kindred Segregation} ({@code 101053}): burn all in-play allies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kindredSegregation(String id) {
        return simplePolitical(id, "Kindred Segregation", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> v.isInPlay() && isAlly().test(game, v))
                        .toList()
                        .forEach(ally -> {
                            ally.burn(Region.ASH_HEAP);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Kuta} ({@code 101069}): requires Laibon; choose a younger vampire with capacity
     * 6 or less -> attach (directed actions cost +1 blood; cannot block older vampires); any
     * vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kuta(String id) {
        return CardBuilder.create(id)
                .name("Kuta")
                .type(POLITICAL_ACTION_TYPE)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.payingMinion() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasKuta = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(att -> att.isInPlay() && !att.isContested()
                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!hasKuta) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean isDirected = ctx.game().view().currentAction()
                            .map(ActionView::isDirected).orElse(false);
                    return isDirected ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            int actorCap = av.game().view().currentAction()
                                                    .flatMap(ActionView::actingMinion)
                                                    .map(PoliticalWave22Factories::capacityOf)
                                                    .orElse(0);
                                            return av.game().views()
                                                    .filter(v -> anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && capacityOf(v) <= 6 && capacityOf(v) < actorCap)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> {
                            int cap = capacityOf(s);
                            return game.views().anyMatch(v -> anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v) && capacityOf(v) <= 6 && capacityOf(v) < cap);
                        })))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Kuta", isVampire()));
    }

    // =========================================================================
    // Group C: L–R (16 cards)
    // =========================================================================

    /**
     * Builds {@code Legacy of Pander} ({@code 101087}): requires Sabbat vampire; put in play (each
     * non-titled Pander gets 1 vote); Sabbat vampires may call a +1 stealth referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legacyOfPander(String id) {
        return permanentPoliticalWithBurnRef(
                id, "Legacy of Pander", vampireOfSect(Sect.SABBAT), vampireOfSect(Sect.SABBAT));
    }

    /**
     * Builds {@code Lextalionis} ({@code 101099}): choose a Methuselah -> lock all their minions
     * and they do not unlock during their next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lextalionis(String id) {
        return CardBuilder.create(id)
                .name("Lextalionis")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(pid -> game.views()
                                        .filter(v -> pid.equals(v.controllerId())
                                                && isReady().test(game, v) && isMinion().test(game, v))
                                        .toList()
                                        .forEach(m -> {
                                            m.set(Attributes.LOCKED, true);
                                            m.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                        }))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Masquerade Enforcement} ({@code 101184}): requires Prince or Justicar; put in
     * play (moving a vampire uncontrolled -> ready costs +1 pool); Camarilla vampire may call +1
     * stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masqueradeEnforcement(String id) {
        return permanentPoliticalWithBurnRef(id, "Masquerade Enforcement",
                vampireWithTitle(Title.PRINCE, Title.JUSTICAR), vampireOfSect(Sect.CAMARILLA));
    }

    /**
     * Builds {@code Might of the Camarilla} ({@code 101208}): requires Justicar or Inner Circle;
     * each Methuselah burns a vampire in their uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mightOfTheCamarilla(String id) {
        return simplePolitical(id, "Might of the Camarilla",
                vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE),
                isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> p.uncontrolled().stream()
                        .filter(v -> isVampire().test(game, v))
                        .findFirst()
                        .ifPresent(u -> {
                            u.burn(Region.ASH_HEAP);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code National Guard Support} ({@code 101266}): requires titled vampire; max 1 in
     * play; put in play (-1 stealth on directed actions); gains 1 counter during controller's
     * unlock phase; any vampire may call +1 stealth referendum to burn (each counter adds +1 vote
     * in favor of burning).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nationalGuardSupport(String id) {
        return CardBuilder.create(id)
                .name("National Guard Support")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().noneMatch(v -> v.isInPlay()
                                        && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_counter")
                        .name("National Guard Support: Add 1 Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_counter")
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":unlock_counter");
                            card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", true))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn National Guard Support", isVampire()));
    }

    /**
     * Builds {@code Overseer} ({@code 101339}): requires Laibon with capacity > 4; Title
     * ({@link Title#MAGAJI}, 2 votes); each ready Guruhi gets +1 vote; attach to acting Laibon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder overseer(String id) {
        return CardBuilder.create(id)
                .name("Overseer")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(Attributes.TITLE, Title.MAGAJI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .bonusVoteClan("Guruhi")
                                .resolvePassed((game, ref) -> ref.callingMinion()
                                        .ifPresent(actor -> putReferendumCardInPlayOnHost(game, ref, actor))))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasMinCapacity(5)))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Peace Treaty} ({@code 101380}): burn all in-play weapon equipment cards.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder peaceTreaty(String id) {
        return simplePolitical(id, "Peace Treaty", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> v.isInPlay() && v.optionalCard()
                                .map(c -> c.weaponDefinition().isPresent())
                                .orElse(false))
                        .toList()
                        .forEach(w -> StandardGameActions.burnPermanentToAshHeap(game, w)));
    }

    /**
     * Builds {@code Persona Non Grata} ({@code 101393}): requires titled vampire; choose a
     * non-titled or Anarch vampire (max 1) -> attach (cannot gain non-Anarch title, -1 stealth on
     * directed actions).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder personaNonGrata(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(),
                anyOf(not(isTitled()), vampireOfSect(Sect.ANARCH)),
                notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Persona Non Grata")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            putReferendumCardInPlayOnHost(game, ref, v);
                                            v.set(Attributes.OPTION, "personaNonGrata");
                                        })))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Political Flux} ({@code 101414}): choose a number from 1 to 12 -> sets next
     * predator oust pool reward to that number.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalFlux(String id) {
        return CardBuilder.create(id)
                .name("Political Flux")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(1).max(12).unit("pool").build())
                                .resolvePassed((game, ref) -> {
                                    int reward = ref.optionalInteger(Attributes.AMOUNT, 6);
                                    game.view().set(Attributes.OPTION, "politicalFlux:" + reward);
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Praxis Solomon} ({@code 101473}): usable only if at least one card is
     * contested; choose a contested card to yield (burns chosen copy and clears contest).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder praxisSolomon(String id) {
        return CardBuilder.create(id)
                .name("Praxis Solomon")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .regions(Region.IN_PLAY, Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay() && v.isContested())
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(contested -> {
                                            String cardId = contested.optionalString(Attributes.CARD_ID).orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, contested);
                                            if (cardId != null) {
                                                List<View> others = game.views()
                                                        .filter(v -> v.isInPlay()
                                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                        .toList();
                                                if (others.size() == 1) {
                                                    others.get(0).set(Attributes.CONTESTED, false);
                                                }
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> v.isInPlay() && v.isContested()))));
    }

    /**
     * Builds {@code Public Vilification} ({@code 101514}): requires titled Sabbat vampire; choose
     * a ready younger vampire controlled by another Methuselah and a recipient vampire -> moves up
     * to 3 blood from target to recipient.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder publicVilification(String id) {
        return CardBuilder.create(id)
                .name("Public Vilification")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            View actor = av.game().view().currentAction()
                                                    .flatMap(ActionView::actingMinion).orElse(null);
                                            int cap = actor != null ? capacityOf(actor) : 0;
                                            return av.game().views()
                                                    .filter(v -> isReady().test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && !av.controllerId().equals(v.controllerId())
                                                            && capacityOf(v) < cap)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(),
                                                allOf(anyOf(isReady(), isInTorpor()), isVampire())))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    View victim = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    View recipient = ref.optionalId(Attributes.TARGET_MINION_2)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (victim != null && recipient != null) {
                                        int move = Math.min(3, victim.optionalInteger(Attributes.BLOOD, 0));
                                        if (move > 0) {
                                            StandardGameActions.payBlood(victim, move);
                                            StandardGameActions.gainBloodCapped(recipient, move);
                                        }
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> {
                            int cap = capacityOf(s);
                            return game.views().anyMatch(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && !s.controllerId().equals(v.controllerId())
                                    && capacityOf(v) < cap);
                        })));
    }

    /**
     * Builds {@code Ravnos Acceptance} ({@code 101551}): put in play; Ravnos become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ravnosAcceptance(String id) {
        return clanAcceptanceToCamarilla(id, "Ravnos Acceptance", "Ravnos");
    }

    /**
     * Builds {@code Reinforcements} ({@code 101590}): requires titled vampire; choose 1+
     * Methuselahs -> each shuffles up to 3 library cards from ash heap into library; removes this
     * card from the game whether passed or failed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reinforcements(String id) {
        return CardBuilder.create(id)
                .name("Reinforcements")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p == null || p.isOusted()) {
                                            continue;
                                        }
                                        p.ashHeap().stream()
                                                .filter(c -> c.optionalCard().map(cd -> !cd.isCrypt()).orElse(false))
                                                .limit(3)
                                                .toList()
                                                .forEach(c -> c.moveTo(Region.LIBRARY));
                                    }
                                    removeReferendumCardFromGame(game, ref);
                                })
                                .resolveFailed(PoliticalWave22Factories::removeReferendumCardFromGame))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Reins of Power} ({@code 101591}): max 1 per game; each Methuselah gains 6
     * pool, then burns pool equal to capacity of their predator's highest-capacity ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reinsOfPower(String id) {
        return CardBuilder.create(id)
                .name("Reins of Power")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(PLAYED_ONCE_PREFIX + id, true))
                                .resolvePassed((game, ref) -> activePlayers(game).forEach(p -> {
                                    gainPool(p, 6);
                                    PlayerView pred = p.predator();
                                    int predCap = pred == null ? 0 : game.views()
                                            .filter(v -> pred.id().equals(v.controllerId())
                                                    && isReady().test(game, v) && isVampire().test(game, v))
                                            .mapToInt(PoliticalWave22Factories::capacityOf)
                                            .max().orElse(0);
                                    if (predCap > 0) {
                                        StandardGameActions.payPool(game, p, predCap);
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().optionalBoolean(PLAYED_ONCE_PREFIX + id, false))));
    }

    /**
     * Builds {@code Reversal of Fortunes} ({@code 101629}): reverses direction of play while
     * keeping prey to the left.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reversalOfFortunes(String id) {
        return simplePolitical(id, "Reversal of Fortunes", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    boolean reversed = game.view().optionalBoolean("playDirectionReversed", false);
                    game.view().set("playDirectionReversed", !reversed);
                });
    }

    /**
     * Builds {@code Revocation of Tyre} ({@code 101630}): put in play; Banu Haqim become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revocationOfTyre(String id) {
        return clanAcceptanceToCamarilla(id, "Revocation of Tyre", "Banu Haqim");
    }

    /**
     * Builds {@code Rumors of Gehenna} ({@code 101663}): choose 1+ Methuselahs; put in play (each
     * chosen Methuselah gets 2 master phase actions during their master phase); any vampire may
     * call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rumorsOfGehenna(String id) {
        return CardBuilder.create(id)
                .name("Rumors of Gehenna")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    String chosen = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.TARGET_PLAYERS, chosen));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_actions")
                        .onPhaseBegin(Phase.MASTER)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            UUID activeId = game.view().activePlayerId();
                            if (card == null || !card.isInPlay() || card.isContested() || activeId == null) {
                                return;
                            }
                            if (parseUuidCsv(card.optionalString(Attributes.TARGET_PLAYERS).orElse(""))
                                    .contains(activeId)) {
                                PlayerView active = game.view().player(activeId);
                                if (active.masterActions() < 2) {
                                    active.set(Attributes.MASTER_ACTIONS, active.masterActions() + 1);
                                }
                            }
                        })
                        .build())
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Rumors of Gehenna", isVampire()));
    }

    // =========================================================================
    // Group D: S–Y (12 cards)
    // =========================================================================

    /**
     * Builds {@code Sabbat Inquisitor} ({@code 101666}): requires ready Archbishop, Cardinal, or
     * Regent; choose a non-Inquisitor Sabbat vampire -> attach (+1 bleed, Inquisitor, D action to
     * peek/burn Thaumaturgy vampire on top of any crypt); Sabbat vampire may call +1 stealth
     * referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sabbatInquisitor(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.SABBAT), not(isInquisitor()));
        return CardBuilder.create(id)
                .name("Sabbat Inquisitor")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 1, "Sabbat Inquisitor (+1 bleed)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.set(INQUISITOR_TRAIT, true);
                                            putReferendumCardInPlayOnHost(game, ref, v);
                                        })))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inspect_crypt")
                        .name("Sabbat Inquisitor: Inspect Top of Crypt")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(game.view()::player)
                                        .ifPresent(targetPlayer -> {
                                            List<CardView> crypt = targetPlayer.crypt();
                                            if (!crypt.isEmpty()) {
                                                CardView top = crypt.get(0);
                                                boolean hasTha = top.optionalCard()
                                                        .map(c -> c.get(Disciplines.BLOOD_SORCERY) != null)
                                                        .orElse(false);
                                                if (hasTha) {
                                                    top.burn(Region.ASH_HEAP);
                                                    game.reconcile();
                                                }
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerAttachedToMinion())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                                .build()))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Sabbat Inquisitor",
                        vampireOfSect(Sect.SABBAT)));
    }

    /**
     * Builds {@code Sabbat Priest} ({@code 101667}): requires ready Sabbat vampire; choose a ready
     * Sabbat vampire -> any vampire attempting to block it burns 1 blood for remainder of game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sabbatPriest(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Sabbat Priest")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> v.set(Attributes.OPTION, "blockBurnBlood:1"))))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Sabbat Threat} ({@code 101668}): requires Prince or Justicar; choose 1+
     * Methuselahs -> each gets a threat counter (max 2; burns 1 pool per threat counter during
     * unlock phase; burn Edge to remove all threat counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sabbatThreat(String id) {
        return CardBuilder.create(id)
                .name("Sabbat Threat")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            int next = Math.min(2, p.optionalInteger(THREAT_COUNTER_ATTR, 0) + 1);
                                            p.set(THREAT_COUNTER_ATTR, next);
                                        }
                                    }
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Sabbat Threat: Burn Pool for Threat Counters")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && active.optionalInteger(THREAT_COUNTER_ATTR, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":unlock_burn");
                            PlayerView active = game.view().player(av.controllerId());
                            int counters = active.optionalInteger(THREAT_COUNTER_ATTR, 0);
                            if (counters > 0) {
                                StandardGameActions.payPool(game, active, counters);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Sabbat Threat: Burn Edge to Clear Threat Counters")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && subject instanceof PlayerView p
                                && p.optionalInteger(THREAT_COUNTER_ATTR, 0) > 0
                                && game.view().hasEdge(p.id()))
                        .evaluate((game, av) -> {
                            PlayerView p = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            p.set(THREAT_COUNTER_ATTR, (String) null);
                        }));
    }

    /**
     * Builds {@code Seraph} ({@code 101723}): requires Black Hand vampire; non-Sabbat cannot vote;
     * choose a non-Seraph Black Hand vampire with capacity > 5 -> attach, gains 2 blood, becomes
     * Seraph.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder seraph(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(), isBlackHand(),
                not(isSeraph()), hasMinCapacity(6));
        return CardBuilder.create(id)
                .name("Seraph")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.restrictVoterSects(Sect.SABBAT))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.set(Card.SERAPH, true);
                                            StandardGameActions.gainBloodCapped(v, 2);
                                            putReferendumCardInPlayOnHost(game, ref, v);
                                        })))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Snipe Hunt} ({@code 101815}): put in play and lock all vampires with capacity
     * less than 4 (they do not unlock during next unlock phase); burns during controller's next
     * master phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder snipeHunt(String id) {
        return CardBuilder.create(id)
                .name("Snipe Hunt")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    game.views()
                                            .filter(v -> isReady().test(game, v)
                                                    && isVampire().test(game, v) && capacityOf(v) < 4)
                                            .toList()
                                            .forEach(v -> {
                                                v.set(Attributes.LOCKED, true);
                                                v.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_master")
                        .onPhaseBegin(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                        .build());
    }

    /**
     * Builds {@code Sweeper} ({@code 101915}): requires Baron; choose a ready Anarch vampire ->
     * attach; during controller's unlock phase while host is ready, controller may inspect top card
     * of each Methuselah's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sweeper(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.ANARCH));
        return CardBuilder.create(id)
                .name("Sweeper")
                .type(POLITICAL_ACTION_TYPE)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_libraries")
                        .name("Sweeper: Look at Top Card of Each Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().phase() == Phase.UNLOCK
                                && subject.id().equals(game.view().activePlayerId())
                                && provider.attachedToId()
                                        .filter(game::hasView).map(game::getView)
                                        .map(h -> isReady().test(game, h)).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            StringBuilder sb = new StringBuilder();
                            for (PlayerView p : activePlayers(game)) {
                                if (!p.library().isEmpty()) {
                                    if (!sb.isEmpty()) {
                                        sb.append(',');
                                    }
                                    sb.append(p.library().get(0).id());
                                }
                            }
                            card.set(Attributes.OPTION, "peeked:" + sb);
                        })));
    }

    /**
     * Builds {@code The Eldest Command Undeath} ({@code 100623}): cost X blood; requires Laibon;
     * choose a vampire controlled by your prey with capacity < X -> burn that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEldestCommandUndeath(String id) {
        return CardBuilder.create(id)
                .name("The Eldest Command Undeath")
                .type(POLITICAL_ACTION_TYPE)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            int x = av.game().view().currentAction()
                                                    .map(a -> a.optionalInteger(Attributes.AMOUNT, 0))
                                                    .orElse(0);
                                            PlayerView prey = av.game().view().player(av.controllerId()).prey();
                                            if (prey == null) {
                                                return List.of();
                                            }
                                            return av.game().views()
                                                    .filter(v -> prey.id().equals(v.controllerId())
                                                            && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && capacityOf(v) < x)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.burn(Region.ASH_HEAP);
                                            game.reconcile();
                                        })))
                        .variableBloodCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                        .argument(StandardGameActions.variableBloodCostArgument(Attributes.AMOUNT, 2))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2), (game, s) -> {
                            PlayerView prey = game.view().player(s.controllerId()).prey();
                            if (prey == null) {
                                return false;
                            }
                            int blood = s.optionalInteger(Attributes.BLOOD, 0);
                            return game.views().anyMatch(v -> prey.id().equals(v.controllerId())
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v) && capacityOf(v) < blood);
                        })));
    }

    /**
     * Builds {@code The Meddling of Semsith} ({@code 101192}): choose another Methuselah; put in
     * play (-1 hand size to controller; chosen Methuselah does not replace cards during minion
     * phases); any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMeddlingOfSemsith(String id) {
        return CardBuilder.create(id)
                .name("The Meddling of Semsith")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.HAND_SIZE, -1, "The Meddling of Semsith (-1 hand size)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    UUID chosenId = ref.targetPlayerId().orElse(null);
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    if (chosenId != null) {
                                        ref.action().flatMap(ActionView::sourceCard)
                                                .ifPresent(c -> c.set(Attributes.TARGET_PLAYER, chosenId));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> activePlayers(game).size() >= 2)))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn The Meddling of Semsith", isVampire()));
    }

    /**
     * Builds {@code Tribunal Judgment} ({@code 102022}): requires Sabbat vampire; choose a vampire
     * who cast votes in the most recent referendum -> deals damage equal to votes cast.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tribunalJudgment(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("Tribunal Judgment")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            int votes = Math.max(1, v.optionalInteger(Attributes.CAST_VOTES,
                                                    ref.totalVotesForMinion(v)));
                                            dealDamage(game, v, votes);
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Trumped-Up Charges} ({@code 102042}): requires titled non-Red List vampire;
     * choose a ready non-Red List minion (its controller gets +2 votes per Red List minion in play)
     * -> attach and mark minion Red List; titled vampire may call +1 stealth referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trumpedUpCharges(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isMinion(), not(isRedList()));
        return CardBuilder.create(id)
                .name("Trumped-Up Charges")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> {
                                    int redListCount = (int) game.views()
                                            .filter(v -> v.isInPlay() && isMinion().test(game, v)
                                                    && isRedList().test(game, v))
                                            .count();
                                    if (redListCount > 0) {
                                        ref.optionalId(Attributes.TARGET_MINION)
                                                .filter(game::hasView).map(game::getView)
                                                .ifPresent(t -> ref.addPlayerBonusVotes(
                                                        t.controllerId(), redListCount * 2));
                                    }
                                })
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> {
                                            target.set(Card.RED_LIST, true);
                                            putReferendumCardInPlayOnHost(game, ref, target);
                                        })))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), hasMatchingView(targetFilter))))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Trumped-Up Charges",
                        allOf(isVampire(), isTitled())));
    }

    /**
     * Builds {@code Year of Fortune} ({@code 102200}): choose 1+ Methuselahs not chosen for any
     * other Year of Fortune in play -> put in play (+1 hand size to each chosen Methuselah); any
     * vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder yearOfFortune(String id) {
        return CardBuilder.create(id)
                .name("Year of Fortune")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> eligibleYearOfFortunePlayers(av.game(), id))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    String raw = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.TARGET_PLAYERS, raw));
                                    for (UUID pid : parseUuidCsv(raw)) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            p.set(Attributes.HAND_SIZE, p.handSize() + 1);
                                        }
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !eligibleYearOfFortunePlayers(game, id).isEmpty())))
                .referendumDefinition(ReferendumDefinition.builder(id + ":burn_ref:ref")
                        .resolvePassed((game, ref) -> ref.action()
                                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> a.optionalId(Attributes.PROVIDER)))
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(card -> {
                                    for (UUID pid : parseUuidCsv(card.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            p.set(Attributes.HAND_SIZE, Math.max(1, p.handSize() - 1));
                                        }
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }))
                        .build())
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Year of Fortune", isVampire()));
    }

    // =========================================================================
    // Shared Private Helpers
    // =========================================================================

    private static CardBuilder simplePolitical(
            String id,
            String name,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            BiConsumer<Game, ReferendumView> resolvePassed) {
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder().resolvePassed(resolvePassed))
                        .assignable(assignable)
                        .usable(usable));
    }

    private static CardBuilder permanentPoliticalWithBurnRef(
            String id,
            String name,
            BiPredicate<Game, View> callerAssignable,
            BiPredicate<Game, View> burnRefCaller) {
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(callerAssignable)
                        .usable(isReadyAndUnlocked()))
                .referendumDefinition(burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn " + name, burnRefCaller));
    }

    private static CardBuilder clanAcceptanceToCamarilla(String id, String name, String clan) {
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    game.views()
                                            .filter(v -> anyOf(isReady(), isInTorpor()).test(game, v)
                                                    && vampireOfClan(clan).test(game, v))
                                            .toList()
                                            .forEach(v -> v.set(Attributes.SECT, Sect.CAMARILLA));
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    private static ReferendumDefinition burnCardReferendumDef(String refId, boolean countersAsCallerVotes) {
        ReferendumDefinition.Builder b = ReferendumDefinition.builder(refId)
                .resolvePassed((game, ref) -> ref.action()
                        .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        if (countersAsCallerVotes) {
            b.onStart((game, ref) -> ref.action()
                    .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                    .filter(game::hasView).map(game::getView)
                    .ifPresent(card -> {
                        int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                        if (counters > 0) {
                            ref.addPlayerBonusVotes(ref.callingPlayerId(), counters);
                        }
                    }));
        }
        return b.build();
    }

    private static GameActionDefinitionBuilder burnCardReferendumAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.POLITICAL)
                        .baseStealth(1)
                        .directed(false)
                        .referendumDefinitionId(actionId + ":ref"))
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    private static void penalizeTitledVotes(Game game, ReferendumView ref) {
        game.views()
                .filter(v -> isReady().test(game, v) && isVampire().test(game, v)
                        && isTitled().test(game, v)
                        && !vampireWithTitle(Title.PRISCUS).test(game, v))
                .forEach(v -> ref.addMinionBonusVotes(v.id(), -1));
    }

    private static void swapPlayerSeats(Game game, UUID firstId, UUID secondId) {
        if (firstId == null || secondId == null || firstId.equals(secondId)) {
            return;
        }
        List<PlayerView> order = seatOrder(game);
        int idxA = -1;
        int idxB = -1;
        for (int i = 0; i < order.size(); i++) {
            if (firstId.equals(order.get(i).id())) {
                idxA = i;
            } else if (secondId.equals(order.get(i).id())) {
                idxB = i;
            }
        }
        if (idxA < 0 || idxB < 0) {
            return;
        }
        List<PlayerView> swapped = new ArrayList<>(order);
        PlayerView tmp = swapped.get(idxA);
        swapped.set(idxA, swapped.get(idxB));
        swapped.set(idxB, tmp);
        int n = swapped.size();
        for (int i = 0; i < n; i++) {
            PlayerView p = swapped.get(i);
            PlayerView prey = swapped.get((i + 1) % n);
            PlayerView pred = swapped.get((i - 1 + n) % n);
            p.set(Attributes.PREY, prey.id());
            p.set(Attributes.PREDATOR, pred.id());
        }
        game.reconcile();
    }

    private static List<PlayerView> seatOrder(Game game) {
        List<PlayerView> active = activePlayers(game);
        if (active.isEmpty()) {
            return List.of();
        }
        List<PlayerView> ordered = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        PlayerView cur = active.get(0);
        while (cur != null && seen.add(cur.id())) {
            ordered.add(cur);
            cur = cur.prey();
        }
        for (PlayerView p : active) {
            if (seen.add(p.id())) {
                ordered.add(p);
            }
        }
        return ordered;
    }

    private static List<UUID> eligibleYearOfFortunePlayers(Game game, String cardId) {
        Set<UUID> alreadyChosen = new HashSet<>();
        game.views()
                .filter(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(c -> alreadyChosen.addAll(parseUuidCsv(c.optionalString(Attributes.TARGET_PLAYERS).orElse(""))));
        return activePlayers(game).stream()
                .filter(p -> !alreadyChosen.contains(p.id()))
                .map(View::id).toList();
    }

    private static void dealDamage(Game game, View minion, int amount) {
        if (amount <= 0 || minion == null) {
            return;
        }
        if (isAlly().test(game, minion)) {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - amount;
            if (life <= 0) {
                minion.burn(Region.ASH_HEAP);
            } else {
                minion.set(Attributes.LIFE, life);
            }
        } else {
            int blood = minion.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                if (blood > 0) {
                    StandardGameActions.payBlood(minion, blood);
                }
                minion.set(Attributes.LOCKED, true);
                minion.moveTo(Region.TORPOR);
            }
        }
        game.reconcile();
    }

    private static void removeReferendumCardFromGame(Game game, ReferendumView ref) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.moveTo(Region.REMOVED);
            game.reconcile();
        });
    }

    private static void stripTitle(Game game, View vampire) {
        vampire.set(Attributes.TITLE, "");
        vampire.set(Attributes.CONTESTED_TITLE, (String) null);
        vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.attributeEffects().stream()
                                .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        game.reconcile();
    }

    private static void putReferendumCardInPlayOnHost(Game game, ReferendumView ref, View host) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.set(Attributes.CONTROLLER, host.controllerId());
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            card.syncProvidedGameActions();
            game.checkContest(card);
            game.reconcile();
        });
    }

    private static void putReferendumCardInPlayOnPlayer(Game game, ReferendumView ref, PlayerView targetPlayer) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.set(Attributes.CONTROLLER, ref.callingPlayerId());
            card.moveTo(Region.IN_PLAY);
            targetPlayer.attachView(card);
            card.syncProvidedGameActions();
            game.checkContest(card);
            game.reconcile();
        });
    }

    private static BiPredicate<Game, View> isInquisitor() {
        return (game, v) -> v != null && (v.optionalBoolean(INQUISITOR_TRAIT, false)
                || v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && SABBAT_INQUISITOR_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

    private static BiPredicate<Game, View> notHasAttachedCard(String cardId) {
        return (game, v) -> v != null && v.attachedViews().stream()
                .noneMatch(att -> att.isInPlay()
                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static GameActionDefinitionBuilder.ProviderPredicate providerAttachedToMinion() {
        return (game, provider, subject) -> provider != null && provider.isInPlay()
                && !provider.isContested()
                && subject != null
                && Objects.equals(provider.attachedToId().orElse(null), subject.id());
    }

    private static EntityChoiceArgument anyActivePlayersArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                .entityTypes(EntityType.PLAYER)
                .selections(1, 10)
                .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> isReady().test(av.game(), v) && isVampire().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument readyMinionTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> isReady().test(av.game(), v) && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static List<UUID> matchingViews(Game game, BiPredicate<Game, View> filter) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested() && filter.test(game, v))
                .sorted(Comparator.comparing(v -> v.id().toString()))
                .map(View::id)
                .toList();
    }

    private static BiPredicate<Game, View> hasMatchingView(BiPredicate<Game, View> filter) {
        return (game, s) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && filter.test(game, v));
    }

    private static List<PlayerView> activePlayers(Game game) {
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .toList();
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static int capacityOf(View v) {
        return v.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static int parseCost(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                result.add(UUID.fromString(part.trim()));
            }
        }
        return result;
    }
}
