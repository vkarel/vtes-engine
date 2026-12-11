package net.vekn.vtes.cards.library.political;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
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
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasAnySect;
import static net.vekn.vtes.cards.CardRequirements.hasAtLeastActivePlayers;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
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
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Political library card registrations (37 cards, alphabetical).
 */
public final class PoliticalCardsRtoZ {

    private PoliticalCardsRtoZ() {
    }

    /**
     * Registers part 1 of PoliticalCardsRtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, rabbleRazing("101535"));

        add(cards, CardBuilder.create("102303")
                        .name("Raising the Portcullis")
                        .type("Political Action")
                        .clan("Lasombra")
                        .actionModifier(LibraryActionModifiers.raisingThePortcullisBleed())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed((game, ref) -> {
                                            View card = ref.sourceCard()
                                                    .or(() -> ref.optionalId(Attributes.ACTION)
                                                            .filter(game::hasView)
                                                            .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                            .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                                    .orElse(null);
                                            PlayerView caller = ref.callingPlayer().orElse(null);
                                            if (card != null && caller != null) {
                                                card.set(Attributes.CONTROLLER, caller.id());
                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                caller.attachView(card);
                                                caller.reconcile();
                                            }
                                        }))
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> game != null && subject != null
                                                && game.views().noneMatch(v -> v.isInPlay()
                                                        && subject.controllerId().equals(v.controllerId())
                                                        && "102303".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102303:burn")
                                .name("Call Referendum to Burn Raising the Portcullis")
                                .political(ReferendumDefinition.builder("102303:burn")
                                        .resolvePassed((game, ref) -> ref.sourceCard()
                                                .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                        .filter(game::hasView)
                                                        .map(game::getView))
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())
                                .usable(providerInPlay())));

        add(cards, ravnosAcceptance("101551"));

        add(cards, CardBuilder.create("101567")
                        .name("Reckless Agitation")
                        .type("Political Action")
                        .sect(Sect.INDEPENDENT, Sect.ANARCH)
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.otherPlayersPoolAllocationArgument(
                                                Attributes.ALLOCATIONS, 2, 6))
                                        .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                                .assignable(allOf(
                                        isVampire(),
                                        hasAnySect(Sect.INDEPENDENT, Sect.ANARCH),
                                        hasMinCapacity(5)))
                                .usable(allOf(readyWithBlood(2), hasAtLeastActivePlayers(3)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, regainingTheUpperHand("101583"));

        add(cards, reinforcements("101590"));

        add(cards, reinsOfPower("101591"));

        add(cards, reversalOfFortunes("101629"));

        add(cards, revocationOfTyre("101630"));

        add(cards, CardBuilder.create("101631")
                        .name("Revolutionary Council")
                        .type("Political Action")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.revolutionaryCouncilAnarchsArgument())
                                        .term(StandardGameActions.revolutionaryCouncilAllocationsArgument())
                                        .resolvePassed(StandardGameActions::resolveRevolutionaryCouncil))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(isReadyAndUnlocked())));

        add(cards, rumorsOfGehenna("101663"));

        add(cards, sabbatInquisitor("101666"));

        add(cards, sabbatPriest("101667"));

        add(cards, sabbatThreat("101668"));

        add(cards, sacrifice("101671"));

        add(cards, scourge("101695"));

        add(cards, screwTheMasquerade("101699"));

        add(cards, theSecretMustBeKept("101709"));

        add(cards, seraph("101723"));

        add(cards, snipeHunt("101815"));

        add(cards, sweeper("101915"));

        add(cards, templar("101952"));

        add(cards, tithings("101986"));

        add(cards, PoliticalCardHelpers.clanJusticar("101990", "Toreador"));

        add(cards, traditionUpheld("102004"));

        add(cards, transferOfPower("102010"));

        add(cards, treatyOfTyreEnforced("102019"));

        add(cards, PoliticalCardHelpers.clanJusticar("102021", "Tremere"));

        add(cards, tribunalJudgment("102022"));

        add(cards, trumpedUpCharges("102042"));

        add(cards, velesHunt("102099"));

        add(cards, PoliticalCardHelpers.clanJusticar("102111", "Ventrue"));

        add(cards, CardBuilder.create("102348")
                        .name("War of Ages")
                        .type("Political Action")
                        .unique()
                        .predatorOustPoolBonus(3, true)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed((game, ref) -> {
                                            View card = ref.sourceCard()
                                                    .or(() -> ref.optionalId(Attributes.ACTION)
                                                            .filter(game::hasView)
                                                            .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                            .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                                    .orElse(null);
                                            PlayerView caller = ref.callingPlayer().orElse(null);
                                            if (card != null && caller != null) {
                                                card.set(Attributes.CONTROLLER, caller.id());
                                                card.set(Attributes.LOCKED, false);
                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                caller.attachView(card);
                                                game.checkContest(card);
                                                caller.reconcile();
                                            }
                                        }))
                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102348:prey_burn_pool")
                                .name("War of Ages: Prey Burns 1 Pool")
                                .use()
                                .mandatory((game, subject) -> true)
                                .assignable(isPlayer())
                                .usable(allOf(inPhase(Phase.UNLOCK), isActivePlayer()))
                                .usable((game, provider, subject) -> provider != null
                                        && subject instanceof PlayerView prey
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.isUsedThisTurn("102348:unlock")
                                        && prey.id().equals(game.view().player(provider.controllerId()).preyId()))
                                .evaluate((game, av) -> av.provider().ifPresent(war -> {
                                    war.markUsedThisTurn("102348:unlock");
                                    if (av.subject().orElse(null) instanceof PlayerView prey && !prey.isOusted()) {
                                        StandardGameActions.payPool(game, prey, 1);
                                        game.queue().push(net.vekn.vtes.events.Events.checkGameState());
                                    }
                                })))
                        .providedGameAction(GameActionDefinitionBuilder.create("102348:burn")
                                .name("War of Ages: Call Referendum to Burn")
                                .political(ReferendumDefinition.builder("102348:burn")
                                        .onStart((game, ref) -> ref.callingPlayer()
                                                .ifPresent(p -> StandardGameActions.payPool(game, p, 1)))
                                        .resolvePassed((game, ref) -> ref.sourceCard()
                                                .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                        .filter(game::hasView)
                                                        .map(game::getView))
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(readyWithPool(1))
                                .usable(providerInPlay())));

        add(cards, warrant("102148"));

        add(cards, watchtowerGreatestFall("102157"));
    }

    /**
     * Registers part 2 of PoliticalCardsRtoZ (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, wrathOfTheInnerCircle("102195"));

        add(cards, yearOfFortune("102200"));
    }

private static final String THREAT_COUNTER_ATTR = "sabbatThreatCounters";

private static List<UUID> eligibleVelesHuntTargets(Game game, View actor) {
        PlayerView prey = game.view().player(actor.controllerId()).prey();
        if (prey == null) {
            return List.of();
        }
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> prey.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && (isAlly().test(game, v)
                                || (isVampire().test(game, v)
                                        && !isTitled().test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value() < cap)))
                .map(View::id)
                .toList();
    }

private static List<UUID> eligibleYearOfFortunePlayers(Game game, String cardId) {
        Set<UUID> alreadyChosen = new HashSet<>();
        game.views()
                .filter(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(c -> alreadyChosen.addAll(PoliticalCardHelpers.parseUuidCsv_Wave22(c.optionalString(Attributes.TARGET_PLAYERS).orElse(""))));
        return PoliticalCardHelpers.activePlayers(game).stream()
                .filter(p -> !alreadyChosen.contains(p.id()))
                .map(View::id).toList();
    }

/**
     * Builds {@code Rabble Razing} ({@code 101535}): all vampires with capacity below 4 burn 1
     * blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rabbleRazing(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Rabble Razing", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .forEach(v -> StandardGameActions.payBlood(v, 1)));
    }

/**
     * Builds {@code Ravnos Acceptance} ({@code 101551}): put in play; Ravnos become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ravnosAcceptance(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Ravnos Acceptance", "Ravnos");
    }

/**
     * Builds {@code Regaining the Upper Hand} ({@code 101583}): choose a Methuselah -> gains The
     * Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder regainingTheUpperHand(String id) {
        return CardBuilder.create(id)
                .name("Regaining the Upper Hand")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_PLAYER)
                                        .ifPresent(pid -> game.view().setEdgeHolder(pid))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Reinforcements} ({@code 101590}): requires titled vampire; choose 1+
     * Methuselahs -> each shuffles up to 3 library cards from ash heap into library; removes this
     * card from the game whether passed or failed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reinforcements(String id) {
        return CardBuilder.create(id)
                .name("Reinforcements")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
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
                                .resolveFailed(PoliticalCardsRtoZ::removeReferendumCardFromGame))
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
    private static CardBuilder reinsOfPower(String id) {
        return CardBuilder.create(id)
                .name("Reins of Power")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(PoliticalCardHelpers.PLAYED_ONCE_PREFIX + id, true))
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                                    PoliticalCardHelpers.gainPool(p, 6);
                                    PlayerView pred = p.predator();
                                    int predCap = pred == null ? 0 : game.views()
                                            .filter(v -> pred.id().equals(v.controllerId())
                                                    && isReady().test(game, v) && isVampire().test(game, v))
                                            .mapToInt(PoliticalCardHelpers::capacityOf)
                                            .max().orElse(0);
                                    if (predCap > 0) {
                                        StandardGameActions.payPool(game, p, predCap);
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().optionalBoolean(PoliticalCardHelpers.PLAYED_ONCE_PREFIX + id, false))));
    }

private static void removeReferendumCardFromGame(Game game, ReferendumView ref) {
        ref.action().flatMap(ActionView::sourceCard).ifPresent(card -> {
            card.moveTo(Region.REMOVED);
            game.reconcile();
        });
    }

/**
     * Builds {@code Reversal of Fortunes} ({@code 101629}): reverses direction of play while
     * keeping prey to the left.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reversalOfFortunes(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Reversal of Fortunes", isVampire(), isReadyAndUnlocked(),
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
    private static CardBuilder revocationOfTyre(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Revocation of Tyre", "Banu Haqim");
    }

/**
     * Builds {@code Rumors of Gehenna} ({@code 101663}): choose 1+ Methuselahs; put in play (each
     * chosen Methuselah gets 2 master phase actions during their master phase); any vampire may
     * call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rumorsOfGehenna(String id) {
        return CardBuilder.create(id)
                .name("Rumors of Gehenna")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    String chosen = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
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
                            if (PoliticalCardHelpers.parseUuidCsv_Wave22(card.optionalString(Attributes.TARGET_PLAYERS).orElse(""))
                                    .contains(activeId)) {
                                PlayerView active = game.view().player(activeId);
                                if (active.masterActions() < 2) {
                                    active.set(Attributes.MASTER_ACTIONS, active.masterActions() + 1);
                                }
                            }
                        })
                        .build())
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Rumors of Gehenna", isVampire()));
    }

/**
     * Builds {@code Sabbat Inquisitor} ({@code 101666}): requires ready Archbishop, Cardinal, or
     * Regent; choose a non-Inquisitor Sabbat vampire -> attach (+1 bleed, Inquisitor, D action to
     * peek/burn Thaumaturgy vampire on top of any crypt); Sabbat vampire may call +1 stealth
     * referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sabbatInquisitor(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.SABBAT), not(PoliticalCardHelpers.isInquisitor()));
        return CardBuilder.create(id)
                .name("Sabbat Inquisitor")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 1, "Sabbat Inquisitor (+1 bleed)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.set(PoliticalCardHelpers.INQUISITOR_TRAIT, true);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v);
                                        })))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))))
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
                        .usable(PoliticalCardHelpers.providerAttachedToMinion())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream().map(View::id).toList())
                                .build()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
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
    private static CardBuilder sabbatPriest(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Sabbat Priest")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> v.set(Attributes.OPTION, "blockBurnBlood:1"))))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

/**
     * Builds {@code Sabbat Threat} ({@code 101668}): requires Prince or Justicar; choose 1+
     * Methuselahs -> each gets a threat counter (max 2; burns 1 pool per threat counter during
     * unlock phase; burn Edge to remove all threat counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sabbatThreat(String id) {
        return CardBuilder.create(id)
                .name("Sabbat Threat")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            int next = Math.min(2, p.optionalInteger(THREAT_COUNTER_ATTR, 0) + 1);
                                            p.set(THREAT_COUNTER_ATTR, next);
                                        }
                                    }
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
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
     * Builds {@code Sacrifice} ({@code 101671}): requires Sabbat vampire capacity > 7; choose a
     * vampire capacity < 7 of the same clan as acting vampire -> burn that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sacrifice(String id) {
        return CardBuilder.create(id)
                .name("Sacrifice")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .flatMap(View::optionalCard)
                                                .map(c -> c.get(Card.CLAN))
                                                .map(clan -> av.game().views()
                                                        .filter(v -> isVampire().test(av.game(), v)
                                                                && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                                && hasClan(clan).test(av.game(), v)
                                                                && v.integerValue(Attributes.CAPACITY, 0).value() < 7)
                                                        .map(View::id)
                                                        .toList())
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(8)))
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> actor.optionalCard()
                                .map(c -> c.get(Card.CLAN))
                                .map(clan -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && anyOf(isReady(), isInTorpor()).test(game, v)
                                        && hasClan(clan).test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value() < 7))
                                .orElse(false))));
    }

/**
     * Builds {@code Scourge} ({@code 101695}): requires titled vampire; choose a same-sect vampire
     * -> attach and unlock acting vampire; bearer can enter combat with cap <= 4 vampire or ally
     * as +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scourge(String id) {
        return CardBuilder.create(id)
                .name("Scourge")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> {
                                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, null).value();
                                                    return av.game().views()
                                                            .filter(v -> isReady().test(av.game(), v)
                                                                    && isVampire().test(av.game(), v)
                                                                    && sect != null
                                                                    && hasSect(sect).test(av.game(), v))
                                                            .map(View::id)
                                                            .toList();
                                                })
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    ref.callingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                    ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target));
                                }))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Scourge: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> av.game().views()
                                        .filter(v -> !v.id().equals(actor.id())
                                                && isReady().test(av.game(), v)
                                                && (isAlly().test(av.game(), v)
                                                        || (isVampire().test(av.game(), v)
                                                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 4)))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                        && isReady().test(game, v)
                                        && (isAlly().test(game, v)
                                                || (isVampire().test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value() <= 4)))));
    }

/**
     * Builds {@code Screw the Masquerade!} ({@code 101699}): choose a Methuselah -> each
     * Methuselah burns 1 pool and the chosen Methuselah burns 1 additional pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder screwTheMasquerade(String id) {
        return CardBuilder.create(id)
                .name("Screw the Masquerade!")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> {
                                    UUID chosenId = ref.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                                        StandardGameActions.payPool(game, p, p.id().equals(chosenId) ? 2 : 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Seraph} ({@code 101723}): requires Black Hand vampire; non-Sabbat cannot vote;
     * choose a non-Seraph Black Hand vampire with capacity > 5 -> attach, gains 2 blood, becomes
     * Seraph.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder seraph(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(), isBlackHand(),
                not(isSeraph()), hasMinCapacity(6));
        return CardBuilder.create(id)
                .name("Seraph")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.restrictVoterSects(Sect.SABBAT))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.set(Card.SERAPH, true);
                                            StandardGameActions.gainBloodCapped(v, 2);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v);
                                        })))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

/**
     * Builds {@code Snipe Hunt} ({@code 101815}): put in play and lock all vampires with capacity
     * less than 4 (they do not unlock during next unlock phase); burns during controller's next
     * master phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder snipeHunt(String id) {
        return CardBuilder.create(id)
                .name("Snipe Hunt")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    game.views()
                                            .filter(v -> isReady().test(game, v)
                                                    && isVampire().test(game, v) && PoliticalCardHelpers.capacityOf(v) < 4)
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
    private static CardBuilder sweeper(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireOfSect(Sect.ANARCH));
        return CardBuilder.create(id)
                .name("Sweeper")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))))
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
                            for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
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
     * Builds {@code Templar} ({@code 101952}): requires ready titled Sabbat vampire; choose a
     * Sabbat vampire -> attach; bearer can enter combat with a ready vampire controlled by another
     * Methuselah as +1 stealth directed action; any Sabbat vampire can call a +1 stealth
     * referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder templar(String id) {
        String burnRefId = id + ":burn_ref:ref";
        return CardBuilder.create(id)
                .name("Templar")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .referendumDefinition(ReferendumDefinition.builder(burnRefId)
                        .resolvePassed((game, ref) -> ref.action()
                                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> a.optionalId(Attributes.PROVIDER)))
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isReady().test(av.game(), v)
                                                        && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Templar: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> av.game().views()
                                        .filter(v -> !actor.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !subject.controllerId().equals(v.controllerId())
                                        && isReady().test(game, v) && isVampire().test(game, v))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_ref")
                        .name("Call Referendum to Burn Templar")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .referendumDefinitionId(burnRefId))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()));
    }

/**
     * Builds {@code The Secret Must Be Kept} ({@code 101709}): requires Laibon; choose 1 ally or
     * retainer (up to 2 if Magaji) -> burn chosen and each affected controller burns 1 pool (max 1
     * pool per Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSecretMustBeKept(String id) {
        BiPredicate<Game, View> allyOrRetainer = (game, v) -> v.isInPlay()
                && !v.isContested()
                && (isAlly().test(game, v)
                        || v.optionalCard().map(c -> c.get(Card.TYPE) != null
                                && c.get(Card.TYPE).contains("Retainer")).orElse(false));
        return CardBuilder.create(id)
                .name("The Secret Must Be Kept")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.IN_PLAY)
                                        .selections(1, 2)
                                        .maxSelections(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(a -> vampireWithTitle(Title.MAGAJI).test(av.game(), a) ? 2 : 1)
                                                .orElse(1))
                                        .candidates(av -> av.game().views()
                                                .filter(v -> allyOrRetainer.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Set<UUID> affectedControllers = new LinkedHashSet<>();
                                    for (UUID tid : PoliticalCardHelpers.parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        if (!game.hasView(tid)) {
                                            continue;
                                        }
                                        View target = game.getView(tid);
                                        affectedControllers.add(target.controllerId());
                                        if (isAlly().test(game, target)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    tid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        } else {
                                            StandardGameActions.burnPermanentToAshHeap(game, target);
                                        }
                                    }
                                    for (UUID cid : affectedControllers) {
                                        StandardGameActions.payPool(game, game.view().player(cid), 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> allyOrRetainer.test(game, v)))));
    }

/**
     * Builds {@code Tithings} ({@code 101986}): requires ready Sabbat vampire with capacity > 6;
     * steal 1 pool from each Methuselah who does not control a vampire with capacity > 6.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tithings(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Tithings",
                allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(7)),
                isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                        if (p.id().equals(caller.id())) {
                            continue;
                        }
                        boolean hasBig = game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                && isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && hasMinCapacity(7).test(game, v));
                        if (!hasBig && p.pool() > 0) {
                            StandardGameActions.payPool(game, p, 1);
                            PoliticalCardHelpers.gainPool(caller, 1);
                        }
                    }
                });
    }

/**
     * Builds {@code Tradition Upheld} ({@code 102004}): requires Prince, Justicar, or Inner
     * Circle; choose a ready Caitiff -> burn that Caitiff.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder traditionUpheld(String id) {
        BiPredicate<Game, View> readyCaitiff = allOf(isReady(), vampireOfClan("Caitiff"));
        return CardBuilder.create(id)
                .name("Tradition Upheld")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> readyCaitiff.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> readyCaitiff.test(game, v)))));
    }

/**
     * Builds {@code Transfer of Power} ({@code 102010}): steal 1 pool from each Methuselah who has
     * more pool than you do.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder transferOfPower(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Transfer of Power", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    int callerPool = caller.pool();
                    List<PlayerView> richer = PoliticalCardHelpers.activePlayers(game).stream()
                            .filter(p -> !p.id().equals(caller.id()) && p.pool() > callerPool)
                            .toList();
                    for (PlayerView p : richer) {
                        StandardGameActions.payPool(game, p, 1);
                        PoliticalCardHelpers.gainPool(caller, 1);
                    }
                });
    }

/**
     * Builds {@code Treaty of Tyre Enforced} ({@code 102019}): each Methuselah burns X+1 pool,
     * where X is the number of Banu Haqim they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder treatyOfTyreEnforced(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Treaty of Tyre Enforced", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    int bhCount = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && hasClan("Banu Haqim").test(game, v))
                            .count();
                    StandardGameActions.payPool(game, p, bhCount + 1);
                }));
    }

/**
     * Builds {@code Tribunal Judgment} ({@code 102022}): requires Sabbat vampire; choose a vampire
     * who cast votes in the most recent referendum -> deals damage equal to votes cast.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tribunalJudgment(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("Tribunal Judgment")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            int votes = Math.max(1, v.optionalInteger(Attributes.CAST_VOTES,
                                                    ref.totalVotesForMinion(v)));
                                            PoliticalCardHelpers.dealDamage(game, v, votes);
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

/**
     * Builds {@code Trumped-Up Charges} ({@code 102042}): requires titled non-Red List vampire;
     * choose a ready non-Red List minion (its controller gets +2 votes per Red List minion in play)
     * -> attach and mark minion Red List; titled vampire may call +1 stealth referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trumpedUpCharges(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isMinion(), not(isRedList()));
        return CardBuilder.create(id)
                .name("Trumped-Up Charges")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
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
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> {
                                            target.set(Card.RED_LIST, true);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target);
                                        })))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Trumped-Up Charges",
                        allOf(isVampire(), isTitled())));
    }

/**
     * Builds {@code Veles' Hunt} ({@code 102099}): Gangrel, cost 3 pool; choose an ally or younger
     * non-titled vampire controlled by your prey -> burn; if failed or cancelled, no more Veles'
     * Hunt can be played this game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder velesHunt(String id) {
        String blockedFlag = "veles_hunt_locked_" + id;
        return CardBuilder.create(id)
                .name("Veles' Hunt")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .clan("Gangrel")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> eligibleVelesHuntTargets(av.game(), actor))
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT))))
                                .resolveFailed((game, ref) -> game.view().set(blockedFlag, true)))
                        .assignable(vampireOfClan("Gangrel"))
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(3),
                                (game, actor) -> !game.view().optionalBoolean(blockedFlag, false)
                                        && !eligibleVelesHuntTargets(game, actor).isEmpty())));
    }

/**
     * Builds {@code Warrant} ({@code 102148}): choose a younger ready vampire -> attach; any ready
     * vampire may enter combat with attached vampire as a directed action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder warrant(String id) {
        return CardBuilder.create(id)
                .name("Warrant")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> {
                                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                                    return av.game().views()
                                                            .filter(v -> isReady().test(av.game(), v)
                                                                    && isVampire().test(av.game(), v)
                                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                                            .map(View::id)
                                                            .toList();
                                                })
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> {
                            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            return game.views().anyMatch(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Warrant: Enter Combat (1 Blood)")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .filter(game::hasView).map(game::getView)
                                            .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                            .ifPresent(hostId -> {
                                                action.set(Attributes.TARGET_MINION, hostId);
                                                StandardGameActions.resolveEnterCombatAction(game, action);
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .filter(hid -> !hid.equals(subject.id()))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .map(h -> isReady().test(game, h))
                                        .orElse(false)));
    }

/**
     * Builds {@code Watchtower: Greatest Fall} ({@code 102157}): cost 1 pool, requires Seraph,
     * Watchtower; each ready Seraph gets +2 votes in this referendum; put in play (burns other
     * watchtowers); lock (outside combat) to add 1 blood to a Sabbat vampire in your ready or
     * uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder watchtowerGreatestFall(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Greatest Fall")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .watchtower()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.views()
                                        .filter(v -> isReady().test(game, v)
                                                && isVampire().test(game, v)
                                                && isSeraph().test(game, v))
                                        .forEach(s -> ref.addMinionBonusVotes(s.id(), 2)))
                                .resolvePassed((game, ref) -> {
                                    UUID playedId = ref.action().flatMap(ActionView::sourceCardId).orElse(null);
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.id().equals(playedId)
                                                    && v.optionalCard().map(Card::isWatchtower).orElse(false))
                                            .toList()
                                            .forEach(old -> StandardGameActions.burnPermanentToAshHeap(game, old));
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Watchtower: Greatest Fall — Add 1 Blood to Sabbat Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), not(hasActiveCombat())))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                        && vampireOfSect(Sect.SABBAT).test(game, v)
                                        && anyOf(isReady(), inRegion(Region.UNCONTROLLED)).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v)
                                                && anyOf(isReady(), inRegion(Region.UNCONTROLLED)).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(wt -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(sab -> {
                                    wt.set(Attributes.LOCKED, true);
                                    if (isReady().test(game, sab)) {
                                        StandardGameActions.gainBloodCapped(sab, 1);
                                    } else {
                                        sab.set(Attributes.BLOOD, sab.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))));
    }

/**
     * Builds {@code Wrath of the Inner Circle} ({@code 102195}): requires Inner Circle member;
     * choose a ready Justicar -> attach, removes title, -1 capacity (min 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wrathOfTheInnerCircle(String id) {
        BiPredicate<Game, View> readyJusticar = allOf(isReady(), vampireWithTitle(Title.JUSTICAR));
        return CardBuilder.create(id)
                .name("Wrath of the Inner Circle")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .attributeEffect(Attributes.CAPACITY, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> readyJusticar.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(justicar -> {
                                            PoliticalCardHelpers.stripTitle(game, justicar);
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, justicar);
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> readyJusticar.test(game, v)))));
    }

/**
     * Builds {@code Year of Fortune} ({@code 102200}): choose 1+ Methuselahs not chosen for any
     * other Year of Fortune in play -> put in play (+1 hand size to each chosen Methuselah); any
     * vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder yearOfFortune(String id) {
        return CardBuilder.create(id)
                .name("Year of Fortune")
                .type(PoliticalCardHelpers.POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> eligibleYearOfFortunePlayers(av.game(), id))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    String raw = ref.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    ref.action().flatMap(ActionView::sourceCard)
                                            .ifPresent(c -> c.set(Attributes.TARGET_PLAYERS, raw));
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(raw)) {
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
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(card.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            p.set(Attributes.HAND_SIZE, Math.max(1, p.handSize() - 1));
                                        }
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }))
                        .build())
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Year of Fortune", isVampire()));
    }
}
