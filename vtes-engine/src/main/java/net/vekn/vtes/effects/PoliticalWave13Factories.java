package net.vekn.vtes.effects;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatStep;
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
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 13 Political Action cards (42 cards in
 * {@code StandardCardsPoliticalActions}): global pool/blood referendums, targeted minion/clan/
 * player referendums, and permanent/attached political cards.
 */
public final class PoliticalWave13Factories {

    private static final String POLITICAL_ACTION_TYPE = "Political Action";

    private PoliticalWave13Factories() {
    }

    // =========================================================================
    // Group A: Global Pool, Blood & Burn Referendums (16 cards)
    // =========================================================================

    /**
     * Builds {@code Autarkis Persecution} ({@code 100115}): each Methuselah gains 1 pool for each
     * minion they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder autarkisPersecution(String id) {
        return simplePolitical(id, "Autarkis Persecution", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    int minions = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isMinion().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v))
                            .count();
                    gainPool(p, minions);
                }));
    }

    /**
     * Builds {@code Benefit Performance} ({@code 100151}): Daughter of Cacophony; you gain 1 pool
     * for each ready Daughter of Cacophony you control, and each non-Daughter of Cacophony vampire
     * casting votes or ballots in favor gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder benefitPerformance(String id) {
        return CardBuilder.create(id)
                .name("Benefit Performance")
                .type(POLITICAL_ACTION_TYPE)
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PlayerView caller = game.view().player(ref.callingPlayerId());
                                    int count = (int) game.views()
                                            .filter(v -> caller.id().equals(v.controllerId())
                                                    && isReady().test(game, v)
                                                    && vampireOfClan("Daughter of Cacophony").test(game, v))
                                            .count();
                                    gainPool(caller, count);
                                    for (UUID voterId : ref.minionsWhoVotedFor()) {
                                        if (!game.hasView(voterId)) {
                                            continue;
                                        }
                                        View v = game.getView(voterId);
                                        if (isVampire().test(game, v)
                                                && !hasClan("Daughter of Cacophony").test(game, v)) {
                                            StandardGameActions.gainBloodCapped(v, 1);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Can't Take it with You} ({@code 100289}): each Methuselah gains 1 pool, then
     * burns 1 pool for each equipment, location, or retainer card they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cantTakeItWithYou(String id) {
        return simplePolitical(id, "Can't Take it with You", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    gainPool(p, 1);
                    int count = (int) game.views()
                            .filter(v -> v.isInPlay()
                                    && p.id().equals(v.controllerId())
                                    && v.optionalCard().map(c -> {
                                        String t = c.get(Card.TYPE);
                                        return c.isLocation()
                                                || (t != null && (t.contains("Equipment") || t.contains("Retainer")));
                                    }).orElse(false))
                            .count();
                    if (count > 0) {
                        StandardGameActions.payPool(game, p, count);
                    }
                }));
    }

    /**
     * Builds {@code Corruption's Purge} ({@code 100431}): requires Prince, Justicar, or Inner
     * Circle; each Ministry burns 2 blood, and each Ministry with 0 blood goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder corruptionsPurge(String id) {
        return simplePolitical(id, "Corruption's Purge",
                vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE),
                isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isReady().test(game, v) && vampireOfClan("Ministry").test(game, v))
                        .toList()
                        .forEach(m -> {
                            int b = m.optionalInteger(Attributes.BLOOD, 0);
                            if (b > 0) {
                                StandardGameActions.payBlood(m, Math.min(2, b));
                            }
                            if (m.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                game.queue().push(Events.changeMinionRegion(
                                        m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

    /**
     * Builds {@code Diversity} ({@code 100564}): each Methuselah gains X pool where X is the number
     * of distinct clans among their ready vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder diversity(String id) {
        return simplePolitical(id, "Diversity", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    Set<String> clans = new HashSet<>();
                    game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isReady().test(game, v)
                                    && isVampire().test(game, v))
                            .forEach(v -> v.optionalCard()
                                    .map(c -> c.get(Card.CLAN))
                                    .filter(cl -> cl != null && !cl.isBlank())
                                    .ifPresent(clans::add));
                    gainPool(p, clans.size());
                }));
    }

    /**
     * Builds {@code Exclusion Principle} ({@code 100671}): each Methuselah gains 1 pool for each
     * ready Independent or Anarch vampire they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder exclusionPrinciple(String id) {
        return simplePolitical(id, "Exclusion Principle", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    int count = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && anyOf(hasSect(Sect.INDEPENDENT), hasSect(Sect.ANARCH)).test(game, v))
                            .count();
                    gainPool(p, count);
                }));
    }

    /**
     * Builds {@code Honor the Elders} ({@code 100933}): each ready vampire with capacity 8+ gains
     * 1 blood, and each uncontrolled vampire with capacity 8+ gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder honorTheElders(String id) {
        return simplePolitical(id, "Honor the Elders", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    game.views()
                            .filter(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && hasMinCapacity(8).test(game, v))
                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                    game.views()
                            .filter(v -> inRegion(Region.UNCONTROLLED).test(game, v)
                                    && isVampire().test(game, v)
                                    && hasMinCapacity(8).test(game, v))
                            .forEach(v -> v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1));
                });
    }

    /**
     * Builds {@code Justicar Retribution} ({@code 101031}): requires Camarilla vampire; burns all
     * vampires with current bleed 3 or more.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder justicarRetribution(String id) {
        return simplePolitical(id, "Justicar Retribution", vampireOfSect(Sect.CAMARILLA), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && v.integerValue(Attributes.BLEED_AMOUNT, 1).value() >= 3)
                        .toList()
                        .forEach(v -> game.queue().push(
                                Events.changeMinionRegion(v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT))));
    }

    /**
     * Builds {@code Mark of the Damned} ({@code 101167}): each Methuselah burns X pool where X is
     * the number of vampires in their prey's ash heap.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder markOfTheDamned(String id) {
        return simplePolitical(id, "Mark of the Damned", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    PlayerView prey = p.prey();
                    if (prey == null) {
                        return;
                    }
                    int vamps = (int) prey.ashHeap().stream()
                            .filter(c -> isVampire().test(game, c))
                            .count();
                    if (vamps > 0) {
                        StandardGameActions.payPool(game, p, vamps);
                    }
                }));
    }

    /**
     * Builds {@code Perpetual Care} ({@code 101391}): each Methuselah burns 2 pool for each
     * vampire in torpor they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder perpetualCare(String id) {
        return simplePolitical(id, "Perpetual Care", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    int torp = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && isInTorpor().test(game, v))
                            .count();
                    if (torp > 0) {
                        StandardGameActions.payPool(game, p, torp * 2);
                    }
                }));
    }

    /**
     * Builds {@code Political Stranglehold} ({@code 101417}): max 1/game; each Methuselah gains 3
     * pool for each vampire they control with capacity 8 or more.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalStranglehold(String id) {
        String flag = "played_once_" + id;
        return CardBuilder.create(id)
                .name("Political Stranglehold")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(flag, true))
                                .resolvePassed((game, ref) -> activePlayers(game).forEach(p -> {
                                    int bigVamps = (int) game.views()
                                            .filter(v -> p.id().equals(v.controllerId())
                                                    && isVampire().test(game, v)
                                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                                    && hasMinCapacity(8).test(game, v))
                                            .count();
                                    gainPool(p, bigVamps * 3);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().optionalBoolean(flag, false))));
    }

    /**
     * Builds {@code Rabble Razing} ({@code 101535}): all vampires with capacity below 4 burn 1
     * blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rabbleRazing(String id) {
        return simplePolitical(id, "Rabble Razing", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < 4
                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .forEach(v -> StandardGameActions.payBlood(v, 1)));
    }

    /**
     * Builds {@code The Final Nights} ({@code 100731}): passed -> each vampire burns 1 blood;
     * failed -> acting vampire burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theFinalNights(String id) {
        return CardBuilder.create(id)
                .name("The Final Nights")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> game.views()
                                        .filter(v -> isVampire().test(game, v)
                                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .forEach(v -> StandardGameActions.payBlood(v, 1)))
                                .resolveFailed((game, ref) -> ref.callingMinion()
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .ifPresent(v -> StandardGameActions.payBlood(v, 1))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Tithings} ({@code 101986}): requires ready Sabbat vampire with capacity > 6;
     * steal 1 pool from each Methuselah who does not control a vampire with capacity > 6.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tithings(String id) {
        return simplePolitical(id, "Tithings",
                allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(7)),
                isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    for (PlayerView p : activePlayers(game)) {
                        if (p.id().equals(caller.id())) {
                            continue;
                        }
                        boolean hasBig = game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                && isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && hasMinCapacity(7).test(game, v));
                        if (!hasBig && p.pool() > 0) {
                            StandardGameActions.payPool(game, p, 1);
                            gainPool(caller, 1);
                        }
                    }
                });
    }

    /**
     * Builds {@code Transfer of Power} ({@code 102010}): steal 1 pool from each Methuselah who has
     * more pool than you do.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder transferOfPower(String id) {
        return simplePolitical(id, "Transfer of Power", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    PlayerView caller = game.view().player(ref.callingPlayerId());
                    int callerPool = caller.pool();
                    List<PlayerView> richer = activePlayers(game).stream()
                            .filter(p -> !p.id().equals(caller.id()) && p.pool() > callerPool)
                            .toList();
                    for (PlayerView p : richer) {
                        StandardGameActions.payPool(game, p, 1);
                        gainPool(caller, 1);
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
    public static CardBuilder treatyOfTyreEnforced(String id) {
        return simplePolitical(id, "Treaty of Tyre Enforced", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> activePlayers(game).forEach(p -> {
                    int bhCount = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && hasClan("Banu Haqim").test(game, v))
                            .count();
                    StandardGameActions.payPool(game, p, bhCount + 1);
                }));
    }

    // =========================================================================
    // Group B: Targeted Vampire, Ally, Equipment, Clan & Player Referendums (19 cards)
    // =========================================================================

    /**
     * Builds {@code Code of Milan Suspended} ({@code 100371}): requires Sabbat vampire; Methuselah
     * with The Edge burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder codeOfMilanSuspended(String id) {
        return simplePolitical(id, "Code of Milan Suspended", vampireOfSect(Sect.SABBAT),
                allOf(isReadyAndUnlocked(), (game, s) -> game.view().edgeHolderId().isPresent()),
                (game, ref) -> game.view().edgeHolderId()
                        .filter(game::hasView)
                        .map(pid -> game.view().player(pid))
                        .ifPresent(holder -> StandardGameActions.payPool(game, holder, 1)));
    }

    /**
     * Builds {@code Command of the Harpies} ({@code 100382}): requires Camarilla vampire; choose a
     * ready Prince -> that Prince loses their title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder commandOfTheHarpies(String id) {
        return stripTitleReferendum(
                id, "Command of the Harpies", vampireOfSect(Sect.CAMARILLA), Title.PRINCE);
    }

    /**
     * Builds {@code Confiscation} ({@code 102271}): requires titled vampire; choose an equipment
     * and a vampire -> chosen vampire takes control of chosen equipment.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder confiscation(String id) {
        BiPredicate<Game, View> isInPlayEquipment = (game, v) -> v.isInPlay()
                && !v.isContested()
                && v.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Equipment"))
                        .orElse(false);
        return CardBuilder.create(id)
                .name("Confiscation")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isInPlayEquipment.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isReady().test(av.game(), v)
                                                        && isVampire().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Optional<View> equipOpt = ref.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView).map(game::getView);
                                    Optional<View> vampOpt = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView);
                                    if (equipOpt.isPresent() && vampOpt.isPresent()) {
                                        View equip = equipOpt.get();
                                        View vamp = vampOpt.get();
                                        equip.set(Attributes.CONTROLLER, vamp.controllerId());
                                        vamp.attachView(equip);
                                        equip.syncProvidedGameActions();
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isInPlayEquipment.test(game, v)))));
    }

    /**
     * Builds {@code Consanguineous Condemnation} ({@code 100411}): choose a clan -> lock all
     * vampires of that clan.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder consanguineousCondemnation(String id) {
        return CardBuilder.create(id)
                .name("Consanguineous Condemnation")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                                .resolvePassed((game, ref) -> ref.optionalString(Attributes.CLAN)
                                        .filter(cl -> !cl.isBlank())
                                        .ifPresent(clan -> game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan(clan).test(game, v))
                                                .forEach(v -> v.set(Attributes.LOCKED, true)))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Excommunication} ({@code 100672}): requires Sabbat vampire; choose a ready
     * Archbishop -> that Archbishop loses their title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder excommunication(String id) {
        return stripTitleReferendum(
                id, "Excommunication", vampireOfSect(Sect.SABBAT), Title.ARCHBISHOP);
    }

    /**
     * Builds {@code Fanfare for Elysium} ({@code 100700}): {@code [mel]} choose up to 5 older
     * vampires -> each gains 1 blood; {@code [MEL]} as above and put in play (unique; burn before
     * range is determined to end combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fanfareForElysium(String id) {
        GameActionArgument olderVampsArg = EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 5)
                .candidates(av -> av.game().view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .map(actor -> {
                            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> isReady().test(av.game(), v)
                                            && isVampire().test(av.game(), v)
                                            && v.integerValue(Attributes.CAPACITY, 0).value() > cap)
                                    .map(View::id)
                                    .toList();
                        })
                        .orElse(List.of()))
                .build();
        BiPredicate<Game, View> hasOlderVampire = (game, actor) -> {
            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
            return game.views().anyMatch(v -> isReady().test(game, v)
                    && isVampire().test(game, v)
                    && v.integerValue(Attributes.CAPACITY, 0).value() > cap);
        };
        return CardBuilder.create(id)
                .name("Fanfare for Elysium")
                .type(POLITICAL_ACTION_TYPE)
                .disciplines("mel")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(olderVampsArg)
                                .resolvePassed((game, ref) -> parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                        .stream()
                                        .filter(game::hasView).map(game::getView)
                                        .forEach(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyAndUnlocked(), hasOlderVampire)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(olderVampsArg)
                                .resolvePassed((game, ref) -> {
                                    parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                            .stream()
                                            .filter(game::hasView).map(game::getView)
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                    putReferendumCardInPlayOnPlayer(game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyAndUnlocked(), hasOlderVampire)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Fanfare for Elysium: Burn to End Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveCombat(), inCombatStep(CombatStep.BEFORE_RANGE)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            game.view().currentCombat().ifPresent(c -> c.enterEndOfCombat());
                        }));
    }

    /**
     * Builds {@code Finding the Path} ({@code 100732}): choose at least half of the Methuselahs in
     * the game -> each chosen burns 1 pool and each other gains 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder findingThePath(String id) {
        return CardBuilder.create(id)
                .name("Finding the Path")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> activePlayers(av.game()).stream().map(View::id).toList())
                                        .validator((av, chosen) -> {
                                            int active = activePlayers(av.game()).size();
                                            return chosen.size() >= (active + 1) / 2;
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Set<UUID> chosen = new HashSet<>(
                                            parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse("")));
                                    for (PlayerView p : activePlayers(game)) {
                                        if (chosen.contains(p.id())) {
                                            StandardGameActions.payPool(game, p, 1);
                                        } else {
                                            gainPool(p, 1);
                                        }
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Lily Prelude} ({@code 101109}): cost 1 blood; {@code [mel]} allocate 4 points
     * of pool burn among 1+ Methuselahs; {@code [MEL]} as above and choose a Methuselah to gain 1
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lilyPrelude(String id) {
        return CardBuilder.create(id)
                .name("Lily Prelude")
                .type(POLITICAL_ACTION_TYPE)
                .disciplines("mel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 4))
                                .resolvePassed(PoliticalReferendumActions::resolvePoolBurnAllocations))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 4))
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> {
                                    PoliticalReferendumActions.resolvePoolBurnAllocations(game, ref);
                                    ref.optionalId(Attributes.TARGET_PLAYER)
                                            .filter(game::hasView)
                                            .map(pid -> game.view().player(pid))
                                            .ifPresent(p -> gainPool(p, 1));
                                }))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))));
    }

    /**
     * Builds {@code My Kin Against the World} ({@code 101260}): cost X blood, max 1/turn; choose X
     * younger same-clan (or Laibon) vampires -> unlock acting vampire and chosen vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder myKinAgainstTheWorld(String id) {
        return CardBuilder.create(id)
                .name("My Kin Against the World")
                .type(POLITICAL_ACTION_TYPE)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .selections(1, 10)
                                        .candidates(av -> av.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> eligibleKinTargets(av.game(), actor))
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    List<UUID> targets = parseUuidCsv(
                                            ref.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    ref.callingMinion().ifPresent(actor -> {
                                        int cost = Math.min(targets.size(), actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (cost > 0) {
                                            StandardGameActions.payBlood(actor, cost);
                                        }
                                        actor.set(Attributes.LOCKED, false);
                                    });
                                    targets.stream().filter(game::hasView).map(game::getView)
                                            .forEach(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                (game, actor) -> !eligibleKinTargets(game, actor).isEmpty())));
    }

    /**
     * Builds {@code Patsy} ({@code 101377}): requires Baron & controlling The Edge; choose a
     * titled non-Anarch vampire -> burn The Edge, remove their title, and their controller burns 2
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder patsy(String id) {
        BiPredicate<Game, View> titledNonAnarch = allOf(
                isReady(), isVampire(), isTitled(), not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Patsy")
                .type(POLITICAL_ACTION_TYPE)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> titledNonAnarch.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    if (game.view().hasEdge(ref.callingPlayerId())) {
                                        game.view().clearEdge();
                                    }
                                    ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .ifPresent(vamp -> {
                                                stripTitle(game, vamp);
                                                StandardGameActions.payPool(
                                                        game, game.view().player(vamp.controllerId()), 2);
                                            });
                                }))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.view().hasEdge(s.controllerId())
                                        && game.views().anyMatch(v -> titledNonAnarch.test(game, v)))));
    }

    /**
     * Builds {@code Permanent Vacation} ({@code 101390}): choose a ready ally -> remove from the
     * game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder permanentVacation(String id) {
        return CardBuilder.create(id)
                .name("Permanent Vacation")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isReady().test(av.game(), v) && isAlly().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(ally -> {
                                            ally.moveTo(Region.REMOVED);
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isReady().test(game, v) && isAlly().test(game, v)))));
    }

    /**
     * Builds {@code Protect Thine Own} ({@code 101499}): cost 1 blood; requires Justicar or Inner
     * Circle; choose a non-Camarilla vampire (capacity < 6 unless Inner Circle) -> burn that
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protectThineOwn(String id) {
        return CardBuilder.create(id)
                .name("Protect Thine Own")
                .type(POLITICAL_ACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            boolean isIC = av.game().view().currentAction()
                                                    .flatMap(ActionView::actingMinion)
                                                    .map(a -> vampireWithTitle(Title.INNER_CIRCLE).test(av.game(), a))
                                                    .orElse(false);
                                            return av.game().views()
                                                    .filter(v -> isVampire().test(av.game(), v)
                                                            && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && !hasSect(Sect.CAMARILLA).test(av.game(), v)
                                                            && (isIC || v.integerValue(Attributes.CAPACITY, 0).value() < 6))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), (game, actor) -> {
                            boolean isIC = vampireWithTitle(Title.INNER_CIRCLE).test(game, actor);
                            return game.views().anyMatch(v -> isVampire().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && !hasSect(Sect.CAMARILLA).test(game, v)
                                    && (isIC || v.integerValue(Attributes.CAPACITY, 0).value() < 6));
                        })));
    }

    /**
     * Builds {@code Regaining the Upper Hand} ({@code 101583}): choose a Methuselah -> gains The
     * Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regainingTheUpperHand(String id) {
        return CardBuilder.create(id)
                .name("Regaining the Upper Hand")
                .type(POLITICAL_ACTION_TYPE)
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
     * Builds {@code Sacrifice} ({@code 101671}): requires Sabbat vampire capacity > 7; choose a
     * vampire capacity < 7 of the same clan as acting vampire -> burn that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sacrifice(String id) {
        return CardBuilder.create(id)
                .name("Sacrifice")
                .type(POLITICAL_ACTION_TYPE)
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
     * Builds {@code Screw the Masquerade!} ({@code 101699}): choose a Methuselah -> each
     * Methuselah burns 1 pool and the chosen Methuselah burns 1 additional pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder screwTheMasquerade(String id) {
        return CardBuilder.create(id)
                .name("Screw the Masquerade!")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> {
                                    UUID chosenId = ref.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    for (PlayerView p : activePlayers(game)) {
                                        StandardGameActions.payPool(game, p, p.id().equals(chosenId) ? 2 : 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code The Peace of Khetamon} ({@code 101379}): choose a vampire in torpor -> move
     * that vampire to the uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePeaceOfKhetamon(String id) {
        return CardBuilder.create(id)
                .name("The Peace of Khetamon")
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.torporVampireArgument(Attributes.TARGET_MINION))
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(vamp -> PoliticalReferendumActions.moveVampireToUncontrolled(
                                                game, vamp))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views()
                                        .anyMatch(v -> isVampire().test(game, v) && isInTorpor().test(game, v)))));
    }

    /**
     * Builds {@code The Secret Must Be Kept} ({@code 101709}): requires Laibon; choose 1 ally or
     * retainer (up to 2 if Magaji) -> burn chosen and each affected controller burns 1 pool (max 1
     * pool per Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSecretMustBeKept(String id) {
        BiPredicate<Game, View> allyOrRetainer = (game, v) -> v.isInPlay()
                && !v.isContested()
                && (isAlly().test(game, v)
                        || v.optionalCard().map(c -> c.get(Card.TYPE) != null
                                && c.get(Card.TYPE).contains("Retainer")).orElse(false));
        return CardBuilder.create(id)
                .name("The Secret Must Be Kept")
                .type(POLITICAL_ACTION_TYPE)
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
                                    for (UUID tid : parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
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
     * Builds {@code Tradition Upheld} ({@code 102004}): requires Prince, Justicar, or Inner
     * Circle; choose a ready Caitiff -> burn that Caitiff.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder traditionUpheld(String id) {
        BiPredicate<Game, View> readyCaitiff = allOf(isReady(), vampireOfClan("Caitiff"));
        return CardBuilder.create(id)
                .name("Tradition Upheld")
                .type(POLITICAL_ACTION_TYPE)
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
     * Builds {@code Veles' Hunt} ({@code 102099}): Gangrel, cost 3 pool; choose an ally or younger
     * non-titled vampire controlled by your prey -> burn; if failed or cancelled, no more Veles'
     * Hunt can be played this game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder velesHunt(String id) {
        String blockedFlag = "veles_hunt_locked_" + id;
        return CardBuilder.create(id)
                .name("Veles' Hunt")
                .type(POLITICAL_ACTION_TYPE)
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

    // =========================================================================
    // Group C: Permanent / Attached Political Actions (7 cards)
    // =========================================================================

    /**
     * Builds {@code Firebrand} ({@code 100736}): requires Anarch; attach to acting Anarch (max 1):
     * +1 vote, burn 1 blood in minion phase to unlock a ready younger Anarch, burns if attached
     * Anarch goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder firebrand(String id) {
        return CardBuilder.create(id)
                .name("Firebrand")
                .type(POLITICAL_ACTION_TYPE)
                .sect(Sect.ANARCH)
                .attributeEffect(Attributes.VOTES, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> ref.callingMinion().ifPresent(actor -> {
                                    if (MasterLocationActions.countAttachedCards(actor, id) == 0) {
                                        putReferendumCardInPlayOnHost(game, ref, actor);
                                    }
                                })))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> MasterLocationActions.countAttachedCards(actor, id) == 0)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Firebrand: Burn 1 Blood to Unlock Younger Anarch")
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(inPhase(Phase.MINION), isReady(), canPayBlood(1)))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfSect(Sect.ANARCH).test(game, v)
                                        && v.integerValue(Attributes.CAPACITY, 0).value()
                                                < subject.integerValue(Attributes.CAPACITY, 0).value()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> {
                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actor.id())
                                                    && isReady().test(av.game(), v)
                                                    && v.optionalBoolean(Attributes.LOCKED, false)
                                                    && vampireOfSect(Sect.ANARCH).test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(actor -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(target -> {
                                    StandardGameActions.payBlood(actor, 1);
                                    target.set(Attributes.LOCKED, false);
                                }))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":burn_on_torpor")
                        .name("Firebrand: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Hand Intervention} ({@code 100881}): requires titled Sabbat vampire; choose a
     * Methuselah (max 1) -> attach to Methuselah (-1 hand size); that Methuselah may burn The Edge
     * to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder handIntervention(String id) {
        return CardBuilder.create(id)
                .name("Hand Intervention")
                .type(POLITICAL_ACTION_TYPE)
                .attributeEffect(Attributes.HAND_SIZE, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> activePlayers(av.game()).stream()
                                                .filter(p -> MasterLocationActions.countAttachedCards(p, id) == 0)
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_PLAYER)
                                        .filter(game::hasView)
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(target -> putReferendumCardInPlayOnPlayer(game, ref, target))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> activePlayers(game).stream()
                                        .anyMatch(p -> MasterLocationActions.countAttachedCards(p, id) == 0))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Hand Intervention: Burn the Edge to Burn")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView p
                                && Optional.of(p.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))
                                && game.view().hasEdge(p.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            game.view().clearEdge();
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    /**
     * Builds {@code Scourge} ({@code 101695}): requires titled vampire; choose a same-sect vampire
     * -> attach and unlock acting vampire; bearer can enter combat with cap <= 4 vampire or ally
     * as +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scourge(String id) {
        return CardBuilder.create(id)
                .name("Scourge")
                .type(POLITICAL_ACTION_TYPE)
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
                                            .ifPresent(target -> putReferendumCardInPlayOnHost(game, ref, target));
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
     * Builds {@code Templar} ({@code 101952}): requires ready titled Sabbat vampire; choose a
     * Sabbat vampire -> attach; bearer can enter combat with a ready vampire controlled by another
     * Methuselah as +1 stealth directed action; any Sabbat vampire can call a +1 stealth
     * referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder templar(String id) {
        String burnRefId = id + ":burn_ref:ref";
        return CardBuilder.create(id)
                .name("Templar")
                .type(POLITICAL_ACTION_TYPE)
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
                                        .ifPresent(target -> putReferendumCardInPlayOnHost(game, ref, target))))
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
     * Builds {@code Warrant} ({@code 102148}): choose a younger ready vampire -> attach; any ready
     * vampire may enter combat with attached vampire as a directed action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder warrant(String id) {
        return CardBuilder.create(id)
                .name("Warrant")
                .type(POLITICAL_ACTION_TYPE)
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
                                        .ifPresent(target -> putReferendumCardInPlayOnHost(game, ref, target))))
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
    public static CardBuilder watchtowerGreatestFall(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Greatest Fall")
                .type(POLITICAL_ACTION_TYPE)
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
                                    putReferendumCardInPlayOnPlayer(game, ref, game.view().player(ref.callingPlayerId()));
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
    public static CardBuilder wrathOfTheInnerCircle(String id) {
        BiPredicate<Game, View> readyJusticar = allOf(isReady(), vampireWithTitle(Title.JUSTICAR));
        return CardBuilder.create(id)
                .name("Wrath of the Inner Circle")
                .type(POLITICAL_ACTION_TYPE)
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
                                            stripTitle(game, justicar);
                                            putReferendumCardInPlayOnHost(game, ref, justicar);
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> readyJusticar.test(game, v)))));
    }

    // =========================================================================
    // Shared Private Helpers
    // =========================================================================

    private static CardBuilder simplePolitical(
            String id,
            String name,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            java.util.function.BiConsumer<Game, ReferendumView> resolvePassed) {
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder().resolvePassed(resolvePassed))
                        .assignable(assignable)
                        .usable(usable));
    }

    private static CardBuilder stripTitleReferendum(
            String id,
            String name,
            BiPredicate<Game, View> callerFilter,
            Title targetTitle) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireWithTitle(targetTitle));
        return CardBuilder.create(id)
                .name(name)
                .type(POLITICAL_ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> targetFilter.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> stripTitle(game, v))))
                        .assignable(callerFilter)
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> targetFilter.test(game, v)))));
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

    private static List<UUID> eligibleKinTargets(Game game, View actor) {
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        boolean isLaibon = hasSect(Sect.LAIBON).test(game, actor);
        String clan = actor.optionalCard().map(c -> c.get(Card.CLAN)).orElse(null);
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < cap
                        && ((isLaibon && hasSect(Sect.LAIBON).test(game, v))
                                || (clan != null && hasClan(clan).test(game, v))))
                .map(View::id)
                .toList();
    }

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

    private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new java.util.ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                result.add(UUID.fromString(part.trim()));
            }
        }
        return result;
    }
}
