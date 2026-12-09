package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isScarce;
import static net.vekn.vtes.cards.CardRequirements.isSlave;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Reusable card-builder factories for Wave 17 Master cards (52 cards across
 * {@code StandardCardsMastersPart1/2/3}): locations, contracts, counter-engine masters,
 * crypt searchers, blood/pool movers, and global aura masters.
 */
public final class MasterWave17Factories {

    private static final String MASTER_TYPE = "Master";
    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_GARGOYLE = "Gargoyle";
    private static final String CLAN_DAUGHTER = "Daughter of Cacophony";
    private static final String CLAN_SAMEDI = "Samedi";
    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_TOREADOR_ANTITRIBU = "Toreador antitribu";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";
    private static final String CLAN_HARBINGER = "Harbinger of Skulls";
    private static final String CLAN_CAITIFF = "Caitiff";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_BAALI = "Baali";
    private static final String CLAN_MALKAVIAN = "Malkavian";
    private static final String CLAN_VENTRUE = "Ventrue";

    private static final List<String> ALL_VAMPIRE_DISCIPLINES = List.of(
            Disciplines.ABOMBWE, Disciplines.ANIMALISM, Disciplines.AUSPEX,
            Disciplines.BLOOD_SORCERY, Disciplines.CELERITY, Disciplines.CHIMERSTRY,
            Disciplines.DAIMOINON, Disciplines.DEMENTATION, Disciplines.DOMINATE,
            Disciplines.FORTITUDE, Disciplines.MELPOMINEE, Disciplines.MYTHERCERIA,
            Disciplines.NECROMANCY, Disciplines.OBEAH, Disciplines.OBFUSCATE,
            Disciplines.OBLIVION, Disciplines.OBTENEBRATION, Disciplines.POTENCE,
            Disciplines.PRESENCE, Disciplines.PROTEAN, Disciplines.QUIETUS,
            Disciplines.SANGUINUS, Disciplines.SERPENTIS, Disciplines.SPIRITUS,
            Disciplines.TEMPORIS, Disciplines.THANATOSIS, Disciplines.VALEREN,
            Disciplines.VICISSITUDE, Disciplines.VISCERATIKA);

    private MasterWave17Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsMastersPart1.java (18 cards)
    // =========================================================================

    /**
     * Builds {@code Al's Army Apparatus} ({@code 100035}): Brujah unique location; during your
     * minion phase, lock to search your library for a weapon, move it to your hand, shuffle,
     * and discard 1 card afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alsArmyApparatus(String id) {
        return CardBuilder.create(id)
                .name("Al's Army Apparatus")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search_weapon")
                        .name("Al's Army Apparatus: Search Library for Weapon")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && !libraryMatching(game, subject.id(), MasterWave17Factories::isWeaponCard).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> libraryMatching(av.game(), av.controllerId(), MasterWave17Factories::isWeaponCard))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardView(game, cid))
                                    .ifPresent(weapon -> {
                                        weapon.moveTo(Region.HAND);
                                        ctrl.reconcile();
                                    });
                            ctrl.shuffle(ctrl.library());
                            discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD_2).orElse(null));
                        })));
    }

    /**
     * Builds {@code Alvusia} ({@code 100041}): Tremere unique master; enters play with 1 counter
     * per Tremere and Gargoyle you control; during an action burn 1 counter to give a slave
     * Gargoyle you control +1 bleed or +1 strength; gains 1 counter when a Tremere or Gargoyle
     * enters play during your influence phase; burns if it has 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alvusia(String id) {
        return CardBuilder.create(id)
                .name("Alvusia")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_TREMERE)
                .attributeEffect(actionScopedStrengthEffect(id, "Alvusia"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(CLAN_TREMERE))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int count = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && v.isInPlay() && !v.isContested()
                                            && isVampire().test(game, v)
                                            && (hasClan(CLAN_TREMERE).test(game, v)
                                                    || hasClan(CLAN_GARGOYLE).test(game, v)))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (count <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, count);
                                }
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_counter")
                        .onPhaseEnd(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            UUID ctrlId = src.controllerId();
                            int current = (int) game.views()
                                    .filter(v -> ctrlId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isVampire().test(game, v)
                                            && (hasClan(CLAN_TREMERE).test(game, v)
                                                    || hasClan(CLAN_GARGOYLE).test(game, v)))
                                    .count();
                            int prev = src.optionalInteger(Attributes.INDEX, current);
                            if (current > prev) {
                                src.set(Attributes.BLOOD, src.optionalInteger(Attributes.BLOOD, 0) + (current - prev));
                            }
                            src.set(Attributes.INDEX, current);
                        }))
                .providedGameAction(counterBuffAction(
                        id + ":buff",
                        "Alvusia: Burn Counter for +1 Bleed or +1 Strength",
                        (game, v) -> isReady().test(game, v)
                                && vampireOfClan(CLAN_GARGOYLE).test(game, v)
                                && isSlave().test(game, v)));
    }

    /**
     * Builds {@code Antediluvian Awakening} ({@code 100073}): unique master; during each
     * Methuselah's unlock phase, that Methuselah burns 1 pool unless they burn a vampire they
     * control with capacity 4 or more to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder antediluvianAwakening(String id) {
        return CardBuilder.create(id)
                .name("Antediluvian Awakening")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Antediluvian Awakening: Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject instanceof PlayerView active
                                && !active.isOusted())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            PlayerView active = game.view().player(av.controllerId());
                            if (!active.isOusted()) {
                                burnPool(game, active, 1);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":sacrifice")
                        .name("Antediluvian Awakening: Burn Capacity 4+ Vampire to Burn This Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && v.isInPlay() && !v.isContested()
                                        && isVampire().test(game, v)
                                        && hasMinCapacity(4).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && v.isInPlay() && !v.isContested()
                                                && isVampire().test(av.game(), v)
                                                && hasMinCapacity(4).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(vid -> findView(game, vid))
                                .ifPresent(vamp -> {
                                    game.queue().push(Events.changeMinionRegion(
                                            vamp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }))));
    }

    /**
     * Builds {@code Bastille Opera House} ({@code 100140}): unique location; lock during polling
     * step of a political action to get +1 vote per ready Daughter of Cacophony you control, or
     * if you control none, lock and burn this location for +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bastilleOperaHouse(String id) {
        return CardBuilder.create(id)
                .name("Bastille Opera House")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Bastille Opera House: Cast Direct Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject))
                        .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                        new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            int daughters = (int) game.views()
                                    .filter(v -> ctrlId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && vampireOfClan(CLAN_DAUGHTER).test(game, v))
                                    .count();
                            VoteSide side = VoteSide.valueOf(av.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                            loc.set(Attributes.LOCKED, true);
                            int votes = daughters > 0 ? daughters : 1;
                            game.view().currentReferendum().ifPresent(ref ->
                                    ref.castDirectVotes(ctrlId, loc.id(), side, votes));
                            if (daughters <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                        })));
    }

    /**
     * Builds {@code Blessings of the Loa} ({@code 100186}): Samedi unique master (burn option);
     * Samedi you control with capacity 4 or more get +1 bleed against your prey for each vampire
     * in torpor your prey controls.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingsOfTheLoa(String id) {
        return CardBuilder.create(id)
                .name("Blessings of the Loa")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_SAMEDI)
                .burnOption()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        if (game == null) {
                            return false;
                        }
                        View actor = action.actingMinion().orElse(null);
                        if (actor == null || !Objects.equals(provider.controllerId(), actor.controllerId())) {
                            return false;
                        }
                        if (!vampireOfClan(CLAN_SAMEDI).test(game, actor) || !hasMinCapacity(4).test(game, actor)) {
                            return false;
                        }
                        PlayerView prey = preyOf(game, provider.controllerId()).orElse(null);
                        return prey != null && Objects.equals(prey.id(), action.targetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        Game game = provider.game();
                        PlayerView prey = preyOf(game, provider.controllerId()).orElse(null);
                        if (prey == null) {
                            return current;
                        }
                        int torporCount = (int) game.views()
                                .filter(v -> prey.id().equals(v.controllerId())
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && isVampire().test(game, v))
                                .count();
                        if (torporCount <= 0) {
                            return current;
                        }
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + torporCount), "+" + torporCount + " bleed from Blessings of the Loa");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(putInPlayMasterAction(0, controlsReadyClan(CLAN_SAMEDI)));
    }

    /**
     * Builds {@code Blood Puppy} ({@code 100207}): unique master, 2 pool; enters play with 3 blood
     * from the blood bank; during your unlock phase move 1 blood to pool, add 1 blood from bank,
     * or burn to move all blood to pool; any minion can burn it as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodPuppy(String id) {
        return CardBuilder.create(id)
                .name("Blood Puppy")
                .type(MASTER_TYPE)
                .unique()
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 3);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_use")
                        .name("Blood Puppy: Unlock Phase Blood Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("TO_POOL", "Move 1 blood to your pool"),
                                        new ArgumentPromptSpec.OptionItem("FROM_BANK", "Add 1 blood from blood bank"),
                                        new ArgumentPromptSpec.OptionItem("BURN_ALL", "Burn Blood Puppy for all blood as pool")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            String opt = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            int blood = card.optionalInteger(Attributes.BLOOD, 0);
                            card.set(Attributes.LOCKED, true);
                            if ("FROM_BANK".equals(opt)) {
                                card.set(Attributes.BLOOD, blood + 1);
                            } else if ("BURN_ALL".equals(opt)) {
                                gainPool(ctrl, blood);
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else if (blood > 0) {
                                gainPool(ctrl, 1);
                                card.set(Attributes.BLOOD, blood - 1);
                            }
                        })))
                .providedGameAction(burnPermanentDirectedAction(id + ":burn", "Burn Blood Puppy", isMinion(), 0, null));
    }

    /**
     * Builds {@code Cairo Int'l Airport} ({@code 100277}): unique location, 2 pool; any minion you
     * control may burn 1 blood on an uncontrolled minion in your prey's uncontrolled region as a
     * directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cairoIntlAirport(String id) {
        return CardBuilder.create(id)
                .name("Cairo Int'l Airport")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_uncontrolled_blood")
                        .name("Cairo Int'l Airport: Burn 1 Blood on Prey's Uncontrolled Minion")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(unc -> {
                                            int cur = unc.optionalInteger(Attributes.BLOOD, 0);
                                            if (cur > 0) {
                                                unc.set(Attributes.BLOOD, cur - 1);
                                            }
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && !preyUncontrolledWithBlood(game, subject.controllerId()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> preyUncontrolledWithBlood(av.game(), av.controllerId()))
                                .build()));
    }

    /**
     * Builds {@code Camarilla Conclave} ({@code 102269}): unique master requiring a ready Justicar
     * or Inner Circle member; enters play with 4 counters; during a political action by a
     * Camarilla vampire you control or its polling step, burn 1 counter to give the acting vampire
     * +1 stealth or give each non-Camarilla vampire -1 vote; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camarillaConclave(String id) {
        BiPredicate<Game, View> req = controlsMinionMatching(
                allOf(isReady(), isVampire(), hasAnyTitle(Title.JUSTICAR, Title.INNER_CIRCLE)));
        return CardBuilder.create(id)
                .name("Camarilla Conclave")
                .type(MASTER_TYPE)
                .unique()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        ReferendumView ref = game.view().currentReferendum().orElse(null);
                        if (ref == null) {
                            return false;
                        }
                        String activeRefId = provider.optionalString(Attributes.OPTION).orElse("");
                        int penalty = provider.optionalInteger(Attributes.AMOUNT, 0);
                        return penalty > 0
                                && ref.id().toString().equals(activeRefId)
                                && isVampire().test(game, host)
                                && !hasSect(Sect.CAMARILLA).test(game, host);
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        int penalty = provider.optionalInteger(Attributes.AMOUNT, 0);
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - penalty), "-" + penalty + " vote from Camarilla Conclave");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(req)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 4);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Camarilla Conclave: Burn Counter (+1 Stealth or -1 Non-Camarilla Votes)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())
                                    || provider.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || action.actionKind() != ActionKind.POLITICAL) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null
                                    || !player.id().equals(actor.controllerId())
                                    || !vampireOfSect(Sect.CAMARILLA).test(game, actor)) {
                                return false;
                            }
                            boolean stealthNeeded = action.state() == ActionState.BLOCK_ATTEMPT
                                    && action.blockingMinionId().isPresent()
                                    && action.intercept() >= action.stealth();
                            boolean referendumOpen = game.view().currentReferendum().isPresent();
                            return stealthNeeded || referendumOpen;
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()
                                            && action.intercept() >= action.stealth()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("STEALTH", "+1 stealth"));
                                    }
                                    if (av.game().view().currentReferendum().isPresent()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("MINUS_VOTE", "-1 vote"));
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int counters = card.optionalInteger(Attributes.BLOOD, 0);
                            if (counters <= 0) {
                                return;
                            }
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            if ("MINUS_VOTE".equals(mode)) {
                                game.view().currentReferendum().ifPresent(ref -> {
                                    String refIdStr = ref.id().toString();
                                    int prev = refIdStr.equals(card.optionalString(Attributes.OPTION).orElse(""))
                                            ? card.optionalInteger(Attributes.AMOUNT, 0)
                                            : 0;
                                    card.set(Attributes.OPTION, refIdStr);
                                    card.set(Attributes.AMOUNT, prev + 1);
                                });
                            } else {
                                game.view().currentAction().ifPresent(action ->
                                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                            }
                            if (counters - 1 <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, counters - 1);
                            }
                        })));
    }

    /**
     * Builds {@code Carthage Remembered} ({@code 100302}): Brujah master, 1 pool; Brujah princes
     * and Brujah justicars get +1 stealth on bleed actions; any minion may burn this card as a
     * directed action (Ventrue and Malkavians get -1 stealth on that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carthageRemembered(String id) {
        return CardBuilder.create(id)
                .name("Carthage Remembered")
                .type(MASTER_TYPE)
                .clan(CLAN_BRUJAH)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        View actor = action.actingMinion().orElse(null);
                        return game != null && actor != null
                                && vampireOfClan(CLAN_BRUJAH).test(game, actor)
                                && hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 stealth from Carthage Remembered");
                    }
                })
                .gameAction(putInPlayMasterAction(1, controlsReadyClan(CLAN_BRUJAH)))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Carthage Remembered",
                        isMinion(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> hasClan(CLAN_VENTRUE).test(game, m)
                                        || hasClan(CLAN_MALKAVIAN).test(game, m))
                                .isPresent() ? -1 : 0));
    }

    /**
     * Builds {@code Census Taker} ({@code 100314}): unique master, 1 pool; put on a ready Black
     * Hand vampire; during an action, lock attached vampire to give another Sabbat vampire +1 bleed
     * or +2 votes, or give another Black Hand vampire +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder censusTaker(String id) {
        BiPredicate<Game, View> validHost = allOf(isReady(), isVampire(), isBlackHand());
        return CardBuilder.create(id)
                .name("Census Taker")
                .type(MASTER_TYPE)
                .unique()
                .poolCost(1)
                .actionEffectDefinition(ActionEffectDefinition.modifier(id + ":votes_eff")
                        .build())
                .gameAction(attachToAnyMinionAction(1, validHost, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Census Taker: Lock to Grant +1 Bleed, +2 Votes, or +1 Intercept")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null), subject.id()))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    items.add(new ArgumentPromptSpec.OptionItem("BLEED", "+1 bleed"));
                                    items.add(new ArgumentPromptSpec.OptionItem("VOTES", "+1 vote"));
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()
                                            && action.stealth() > action.intercept()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("INTERCEPT", "+1 intercept"));
                                    }
                                    return items;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID actorId = av.subjectId().orElse(null);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && !v.id().equals(actorId)
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && (hasSect(Sect.SABBAT).test(av.game(), v)
                                                            || isBlackHand().test(av.game(), v)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(bearer -> {
                            bearer.set(Attributes.LOCKED, true);
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            if ("BLEED".equals(mode)) {
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            } else if ("INTERCEPT".equals(mode)) {
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            } else if ("VOTES".equals(mode)) {
                                av.optionalId(Attributes.TARGET_MINION).ifPresent(targetId ->
                                        attachVoteBonusEffect(game, action, av.controllerId(), id, id + ":votes_eff", targetId, 2));
                            }
                        })));
    }

    /**
     * Builds {@code Communal Haven: Cathedral} ({@code 100385}): location, 1 pool; lock during your
     * master phase to transfer equipment and/or move blood between any two ready Sabbat vampires
     * you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder communalHavenCathedral(String id) {
        return transferBetweenReadyVampiresLocation(
                id,
                "Communal Haven: Cathedral",
                false,
                1,
                vampireOfSect(Sect.SABBAT),
                true,
                false);
    }

    /**
     * Builds {@code Conductor} ({@code 100402}): Daughter of Cacophony unique master, 1 pool; put
     * on a Daughter of Cacophony; while this Daughter of Cacophony is unlocked or acting, each
     * unlocked or acting Daughter of Cacophony gets +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conductor(String id) {
        return CardBuilder.create(id)
                .name("Conductor")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_DAUGHTER)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        View attachedHost = provider.optionalId(Attributes.ATTACHED_TO)
                                .flatMap(hid -> findView(game, hid))
                                .orElse(null);
                        if (attachedHost == null || !isUnlockedOrActing(game, attachedHost)) {
                            return false;
                        }
                        return isReady().test(game, host)
                                && vampireOfClan(CLAN_DAUGHTER).test(game, host)
                                && isUnlockedOrActing(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Conductor");
                    }
                })
                .gameAction(attachToAnyMinionAction(
                        1,
                        allOf(isVampire(), hasClan(CLAN_DAUGHTER), anyOf(isReady(), isInTorpor())),
                        controlsReadyClan(CLAN_DAUGHTER)));
    }

    /**
     * Builds {@code Contract} ({@code 100420}): master contract; choose a Banu Haqim and put this
     * card on a ready minion; the chosen Banu Haqim can enter combat with the attached minion as a
     * +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder contract(String id) {
        return chosenVampireContract(
                id,
                "Contract",
                null,
                false,
                false,
                allOf(isVampire(), hasClan(CLAN_BANU_HAQIM)),
                isReady(),
                false);
    }

    /**
     * Builds {@code Coroner's Contact} ({@code 100424}): master, 1 pool; search your crypt for a
     * Samedi, place it in your uncontrolled region with 1 blood from the blood bank, and shuffle.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coronersContact(String id) {
        return searchCryptToUncontrolledMaster(
                id,
                "Coroner's Contact",
                1,
                c -> c.isVampire() && CLAN_SAMEDI.equalsIgnoreCase(c.get(Card.CLAN)),
                1);
    }

    /**
     * Builds {@code Dirty Contract} ({@code 100546}): Samedi contract (burn option); choose any
     * Samedi and put on any minion except a Nosferatu or Giovanni; the chosen Samedi can enter
     * combat with the attached minion as a +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dirtyContract(String id) {
        return chosenVampireContract(
                id,
                "Dirty Contract",
                CLAN_SAMEDI,
                false,
                true,
                allOf(isVampire(), hasClan(CLAN_SAMEDI)),
                allOf(isMinion(), anyOf(isReady(), isInTorpor()),
                        not(hasClan("Nosferatu")), not(hasClan(CLAN_GIOVANNI))),
                false);
    }

    /**
     * Builds {@code Dis Pater} ({@code 100548}): Giovanni unique master; once each action, when a
     * Giovanni you control is bleeding your prey, remove 7 cards in your ash heap from the game to
     * give that action +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder disPater(String id) {
        return CardBuilder.create(id)
                .name("Dis Pater")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_GIOVANNI)
                .gameAction(putInPlayMasterAction(0, controlsReadyClan(CLAN_GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Dis Pater: Remove 7 Ash Heap Cards for +1 Bleed")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction(), isBleedAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            if (player.ashHeap().size() < 7) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(""))) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            PlayerView prey = preyOf(game, player.id()).orElse(null);
                            return actor != null
                                    && player.id().equals(actor.controllerId())
                                    && vampireOfClan(CLAN_GIOVANNI).test(game, actor)
                                    && prey != null
                                    && Objects.equals(prey.id(), action.targetPlayerId().orElse(null));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            if (!removeAshHeapCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7)) {
                                return;
                            }
                            card.set(Attributes.OPTION, action.id().toString());
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        })));
    }

    /**
     * Builds {@code Drop Point Network} ({@code 100590}): master, 1 pool, requires a ready Black
     * Hand vampire; remove 7 cards in your ash heap from the game to search your library for a
     * minion card, move it to your hand, shuffle, and discard 1 card afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dropPointNetwork(String id) {
        return CardBuilder.create(id)
                .name("Drop Point Network")
                .type(MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand())),
                                (game, subject) -> subject instanceof PlayerView p && p.ashHeap().size() >= 7))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> libraryMatching(av.game(), av.controllerId(),
                                        MasterWave17Factories::isMinionLibraryCard))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (removeAshHeapCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7)) {
                                UUID fetchedId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findCardView(game, cid))
                                        .ifPresent(found -> {
                                            found.moveTo(Region.HAND);
                                            ctrl.reconcile();
                                        });
                                ctrl.shuffle(ctrl.library());
                                UUID otherHandId = ctrl.hand().stream()
                                        .map(View::id)
                                        .filter(hid -> !hid.equals(fetchedId))
                                        .findFirst()
                                        .orElse(null);
                                discardOneChosenOrFirst(game, ctrl, otherHandId);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Foundation Exhibit} ({@code 100779}): Toreador antitribu unique location; each
     * non-titled Toreador antitribu you control gets +1 vote; any vampire can burn this card as a
     * directed action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder foundationExhibit(String id) {
        return CardBuilder.create(id)
                .name("Foundation Exhibit")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TOREADOR_ANTITRIBU)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return Objects.equals(provider.controllerId(), host.controllerId())
                                && isReady().test(game, host)
                                && vampireOfClan(CLAN_TOREADOR_ANTITRIBU).test(game, host)
                                && !isTitled().test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Foundation Exhibit");
                    }
                })
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_TOREADOR_ANTITRIBU)))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Foundation Exhibit", isVampire(), 1, null));
    }

    // =========================================================================
    // Part 2: StandardCardsMastersPart2.java (17 cards)
    // =========================================================================

    /**
     * Builds {@code Gird Minions} ({@code 100831}): master; move any number of blood counters from
     * your pool to one or more vampires you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder girdMinions(String id) {
        return CardBuilder.create(id)
                .name("Gird Minions")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                controlsMinionMatching(allOf(isVampire(), anyOf(isReady(), isInTorpor())))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledVampiresInPlay(av.game(), av.controllerId()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.game().view().player(av.controllerId()).pool()))
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int amount = Math.min(ctrl.pool(), Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                            if (amount > 0) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(vid -> findView(game, vid))
                                        .ifPresent(vamp -> {
                                            burnPool(game, ctrl, amount);
                                            StandardGameActions.gainBloodCapped(vamp, amount);
                                        });
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Great Symposium} ({@code 100853}): Kiasyd master, once per game; search your
     * crypt for a Kiasyd (shuffle afterward), move it to your uncontrolled region, then distribute
     * 3 blood from the blood bank among one or more Kiasyd in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder greatSymposium(String id) {
        return CardBuilder.create(id)
                .name("Great Symposium")
                .type(MASTER_TYPE)
                .clan(CLAN_KIASYD)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_KIASYD),
                                (game, subject) -> !wasPlayedOncePerGame(game, id)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> cryptMatching(av.game(), av.controllerId(),
                                        c -> c.isVampire() && CLAN_KIASYD.equalsIgnoreCase(c.get(Card.CLAN))))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 1)
                                .candidates(av -> uncontrolledMatching(av.game(), av.controllerId(),
                                        v -> vampireOfClan(CLAN_KIASYD).test(av.game(), v)))
                                .build())
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            CardView moved = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardView(game, cid))
                                    .orElse(null);
                            if (moved != null) {
                                moved.moveTo(Region.UNCONTROLLED);
                                ctrl.reconcile();
                            }
                            ctrl.shuffle(ctrl.crypt());
                            View bloodTarget = av.optionalId(Attributes.TARGET_CARD_2)
                                    .flatMap(cid -> findView(game, cid))
                                    .orElse(moved);
                            if (bloodTarget == null) {
                                List<UUID> kiasyds = uncontrolledMatching(game, ctrl.id(),
                                        v -> vampireOfClan(CLAN_KIASYD).test(game, v));
                                if (!kiasyds.isEmpty()) {
                                    bloodTarget = findView(game, kiasyds.getFirst()).orElse(null);
                                }
                            }
                            if (bloodTarget != null) {
                                bloodTarget.set(Attributes.BLOOD, bloodTarget.optionalInteger(Attributes.BLOOD, 0) + 3);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Hand Contract} ({@code 100880}): contract, trifle; put on any ready minion and
     * choose a Black Hand vampire; that Black Hand vampire may enter combat with the attached
     * minion as a +1 stealth directed action unless controlled by the same Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder handContract(String id) {
        return chosenVampireContract(
                id,
                "Hand Contract",
                null,
                true,
                false,
                allOf(isVampire(), isBlackHand()),
                isReady(),
                true);
    }

    /**
     * Builds {@code Haqim's Law: Judgment} ({@code 100884}): Banu Haqim contract, trifle; lock a
     * ready Independent or Anarch Banu Haqim you control to put this card on a younger vampire;
     * any Independent or Anarch Banu Haqim can enter combat with the attached vampire as a +1
     * stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haqimsLawJudgment(String id) {
        BiPredicate<Game, View> indOrAnarchBanu = allOf(
                isVampire(),
                hasClan(CLAN_BANU_HAQIM),
                anyOf(hasSect(Sect.INDEPENDENT), hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Haqim's Law: Judgment")
                .type(MASTER_TYPE)
                .subtype("Contract")
                .trifle()
                .clan(CLAN_BANU_HAQIM)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsMinionMatching(allOf(isReadyAndUnlocked(), indOrAnarchBanu)),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !youngerVampireTargetsFor(game, p.id(), indOrAnarchBanu).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && indOrAnarchBanu.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    int lockerCap = av.optionalId(Attributes.TARGET_MINION_2)
                                            .flatMap(lid -> findView(av.game(), lid))
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                            .orElse(Integer.MAX_VALUE);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && isVampire().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < lockerCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(lid -> findView(game, lid))
                                    .ifPresent(locker -> locker.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host));
                        }))
                .providedGameAction(contractEnterCombatAction(
                        id + ":enter_combat",
                        "Haqim's Law: Judgment — Enter Combat",
                        indOrAnarchBanu,
                        false,
                        false));
    }

    /**
     * Builds {@code Heartblood of the Clan} ({@code 100906}): Banu Haqim unique location, 1 pool;
     * any Banu Haqim can add 1 blood to this card as an action; during your influence phase, move
     * any amount of blood from this card to a Banu Haqim in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heartbloodOfTheClan(String id) {
        return CardBuilder.create(id)
                .name("Heartblood of the Clan")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BANU_HAQIM)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Heartblood of the Clan: Add 1 Blood")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View loc = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(lid -> findView(game, lid))
                                            .orElse(null);
                                    if (actor != null && loc != null && actor.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(actor, 1);
                                        loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))
                        .assignable(vampireOfClan(CLAN_BANU_HAQIM))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_to_uncontrolled")
                        .name("Heartblood of the Clan: Move Blood to Uncontrolled Banu Haqim")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && !uncontrolledMatching(game, player.id(),
                                        v -> vampireOfClan(CLAN_BANU_HAQIM).test(game, v)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledMatching(av.game(), av.controllerId(),
                                        v -> vampireOfClan(CLAN_BANU_HAQIM).test(av.game(), v)))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.provider()
                                        .map(p -> p.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(1)))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int avail = loc.optionalInteger(Attributes.BLOOD, 0);
                            int move = Math.min(avail, Math.max(1, av.optionalInteger(Attributes.AMOUNT, avail)));
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(unc -> {
                                        loc.set(Attributes.BLOOD, avail - move);
                                        unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + move);
                                    });
                        })));
    }

    /**
     * Builds {@code Heidelberg Castle, Germany} ({@code 100908}): unique location, 2 pool; lock
     * outside an action to move blood, equipment, and/or retainers between any two ready vampires
     * you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heidelbergCastleGermany(String id) {
        return transferBetweenReadyVampiresLocation(
                id,
                "Heidelberg Castle, Germany",
                true,
                2,
                isVampire(),
                false,
                true);
    }

    /**
     * Builds {@code High Museum of Art, Atlanta} ({@code 100926}): unique location; gain 4 pool
     * when put in play or when you gain control of it; any vampire can steal this location as a
     * directed action; burn 4 pool when you lose control of it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highMuseumOfArtAtlanta(String id) {
        return CardBuilder.create(id)
                .name("High Museum of Art, Atlanta")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (!loc.isContested()) {
                                    gainPool(ctrl, 4);
                                }
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src != null && src.controllerId() != null) {
                                PlayerView ctrl = game.view().player(src.controllerId());
                                burnPool(game, ctrl, 4);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal High Museum of Art, Atlanta")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID newCtrlId = action.actingPlayerId();
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(lid -> findView(game, lid))
                                            .ifPresent(loc -> {
                                                UUID oldCtrlId = loc.controllerId();
                                                if (oldCtrlId != null && !oldCtrlId.equals(newCtrlId)) {
                                                    burnPool(game, game.view().player(oldCtrlId), 4);
                                                    PlayerView newCtrl = game.view().player(newCtrlId);
                                                    loc.set(Attributes.CONTROLLER, newCtrlId);
                                                    loc.set(Attributes.ATTACHED_TO, newCtrlId);
                                                    game.reconcile();
                                                    gainPool(newCtrl, 4);
                                                }
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

    /**
     * Builds {@code In Memory of the Two Lands} ({@code 100967}): unique master; enters play with
     * 1 counter per Ministry and mummy you control; during an action burn 1 counter to give a
     * mummy you control +1 bleed or +1 strength; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inMemoryOfTheTwoLands(String id) {
        return CardBuilder.create(id)
                .name("In Memory of the Two Lands")
                .type(MASTER_TYPE)
                .unique()
                .attributeEffect(actionScopedStrengthEffect(id, "In Memory of the Two Lands"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int count = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && v.isInPlay() && !v.isContested()
                                            && (vampireOfClan(CLAN_MINISTRY).test(game, v) || isMummy(v)))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (count <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, count);
                                }
                            });
                        }))
                .providedGameAction(counterBuffAction(
                        id + ":buff",
                        "In Memory of the Two Lands: Burn Counter for Mummy +1 Bleed or +1 Strength",
                        (game, v) -> isReady().test(game, v) && isMummy(v)));
    }

    /**
     * Builds {@code Infernal Pact} ({@code 100979}): Tremere antitribu unique master, 1 pool; put
     * on a Tremere antitribu you control and choose a Discipline; that vampire can play cards
     * requiring that Discipline as though they have it at superior.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infernalPact(String id) {
        return CardBuilder.create(id)
                .name("Infernal Pact")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_TREMERE_ANTITRIBU)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean appliesTo(String attribute, View provider, View host) {
                        return provider != null
                                && attribute != null
                                && attribute.equals(provider.optionalString(Attributes.OPTION).orElse(null))
                                && test(provider, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        String desc = "Superior discipline from Infernal Pact";
                        return current != null
                                ? current.alter(DisciplineLevel.SUPERIOR.name(), desc)
                                : Value.of(DisciplineLevel.SUPERIOR.name(), desc);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), controlsReadyClan(CLAN_TREMERE_ANTITRIBU)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && v.isInPlay() && !v.isContested()
                                                && vampireOfClan(CLAN_TREMERE_ANTITRIBU).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(optionItems(ALL_VAMPIRE_DISCIPLINES))
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View host = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, host);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Instability} ({@code 100993}): master, once per turn; only usable if your prey
     * controls the Edge or the Edge is uncontrolled; your prey may take the Edge if uncontrolled;
     * you gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder instability(String id) {
        return CardBuilder.create(id)
                .name("Instability")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            if (wasPlayedThisTurn(game, id)) {
                                return false;
                            }
                            Optional<UUID> holder = game.view().edgeHolderId();
                            Optional<PlayerView> prey = preyOf(game, ctrl.id());
                            return prey.isPresent()
                                    && (holder.isEmpty() || holder.get().equals(prey.get().id()));
                        })
                        .evaluate((game, av) -> {
                            markPlayedThisTurn(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (game.view().edgeHolderId().isEmpty()) {
                                preyOf(game, ctrl.id()).ifPresent(prey -> game.view().setEdgeHolder(prey.id()));
                            }
                            gainPool(ctrl, 2);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Insurance Scam} ({@code 100997}): master; put in play; during your turn, lock
     * this card and burn X locations you control to gain X pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder insuranceScam(String id) {
        return CardBuilder.create(id)
                .name("Insurance Scam")
                .type(MASTER_TYPE)
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_locations")
                        .name("Insurance Scam: Lock & Burn Locations for Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && !controlledLocations(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 20)
                                .candidates(av -> controlledLocations(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> targets = parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""));
                            int burned = 0;
                            for (UUID tid : targets) {
                                View loc = findView(game, tid).orElse(null);
                                if (loc != null && loc.isInPlay()
                                        && ctrl.id().equals(loc.controllerId())
                                        && loc.optionalCard().map(Card::isLocation).orElse(false)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                                    burned++;
                                }
                            }
                            if (burned > 0) {
                                card.set(Attributes.LOCKED, true);
                                gainPool(ctrl, burned);
                            }
                        })));
    }

    /**
     * Builds {@code Kaymakli Nightmares} ({@code 101036}): master, once per game; all Methuselahs
     * return uncontrolled crypt cards to their crypts (blood on them moves to pool, cards on them
     * are burned), shuffle their crypts, and move the same number of cards back to uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kaymakliNightmares(String id) {
        return CardBuilder.create(id)
                .name("Kaymakli Nightmares")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !wasPlayedOncePerGame(game, id))
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            for (PlayerView player : game.view().players()) {
                                if (player.isOusted()) {
                                    continue;
                                }
                                List<CardView> uncontrolled = game.views()
                                        .filter(CardView.class::isInstance)
                                        .map(CardView.class::cast)
                                        .filter(c -> player.id().equals(c.controllerId())
                                                && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                        .toList();
                                int count = uncontrolled.size();
                                if (count == 0) {
                                    continue;
                                }
                                int refunded = 0;
                                for (CardView unc : uncontrolled) {
                                    refunded += unc.optionalInteger(Attributes.BLOOD, 0);
                                    unc.set(Attributes.BLOOD, 0);
                                    for (View att : List.copyOf(unc.attachedViews())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, att);
                                    }
                                    unc.moveTo(Region.CRYPT);
                                }
                                if (refunded > 0) {
                                    gainPool(player, refunded);
                                }
                                player.reconcile();
                                player.shuffle(player.crypt());
                                List<CardView> crypt = player.crypt();
                                int toMove = Math.min(count, crypt.size());
                                for (int i = 0; i < toMove; i++) {
                                    crypt.get(i).moveTo(Region.UNCONTROLLED);
                                }
                                player.reconcile();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Lazarene Inquisitor} ({@code 101076}): Harbinger of Skulls unique master (burn
     * option); put on a ready Harbinger of Skulls you control; attached vampire can burn up to 2
     * blood from a ready vampire as a +1 stealth directed action; any Sabbat vampire can burn this
     * card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lazareneInquisitor(String id) {
        BiPredicate<Game, View> validHost = allOf(isReady(), vampireOfClan(CLAN_HARBINGER));
        return CardBuilder.create(id)
                .name("Lazarene Inquisitor")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_HARBINGER)
                .burnOption()
                .gameAction(attachToControlledMinionAction(0, validHost))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inquire")
                        .name("Lazarene Inquisitor: Burn up to 2 Blood from Ready Vampire")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> {
                                            int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                            int burn = Math.min(cur, Math.min(2, Math.max(1, action.optionalInteger(Attributes.AMOUNT, 2))));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(target, burn);
                                            }
                                        })))
                        .assignable(vampireOfClan(CLAN_HARBINGER))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null), subject.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> 2)
                                .unit("blood")
                                .build()))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Lazarene Inquisitor", vampireOfSect(Sect.SABBAT), 0, null));
    }

    /**
     * Builds {@code Palla Grande} ({@code 101346}): Toreador antitribu unique master; enters play
     * with 3 counters; Toreador antitribu get +1 bleed; during your discard phase, burn 1 counter
     * from this card (burn this card if it has no counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pallaGrande(String id) {
        return CardBuilder.create(id)
                .name("Palla Grande")
                .type(MASTER_TYPE)
                .unique()
                .clan(CLAN_TOREADOR_ANTITRIBU)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        View actor = action.actingMinion().orElse(null);
                        return game != null && actor != null
                                && vampireOfClan(CLAN_TOREADOR_ANTITRIBU).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 bleed from Palla Grande");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(CLAN_TOREADOR_ANTITRIBU))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 3);
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_tick")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            int rem = src.optionalInteger(Attributes.BLOOD, 0) - 1;
                            if (rem <= 0) {
                                src.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            } else {
                                src.set(Attributes.BLOOD, rem);
                            }
                        }));
    }

    /**
     * Builds {@code Paris Opera House} ({@code 101352}): Daughter of Cacophony unique location,
     * 2 pool (burn option); lock to give a Daughter of Cacophony you control +1 stealth, or lock
     * this card and a ready unlocked Daughter of Cacophony you control to give any minion +1
     * stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder parisOperaHouse(String id) {
        return CardBuilder.create(id)
                .name("Paris Opera House")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_DAUGHTER)
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(CLAN_DAUGHTER)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_daughter")
                        .name("Paris Opera House: Lock for +1 Stealth (Daughter of Cacophony)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (!unlockedControlledByPlayer(provider, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()
                                    || action.intercept() < action.stealth()) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            return actor != null
                                    && subject.id().equals(actor.controllerId())
                                    && vampireOfClan(CLAN_DAUGHTER).test(game, actor);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action ->
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_any")
                        .name("Paris Opera House: Lock Location & Daughter for +1 Stealth (Any Minion)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .filter(a -> a.intercept() >= a.stealth())
                                        .isPresent()
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReadyAndUnlocked().test(game, v)
                                        && vampireOfClan(CLAN_DAUGHTER).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan(CLAN_DAUGHTER).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(daughter -> {
                                    loc.set(Attributes.LOCKED, true);
                                    daughter.set(Attributes.LOCKED, true);
                                    game.view().currentAction().ifPresent(action ->
                                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                                }))));
    }

    /**
     * Builds {@code Path of Evil Revelations} ({@code 101361}): unique master; during your master
     * phase burn 1 pool to unlock all infernal minions you control; minions can burn this card as
     * a directed action that inflicts 1 unpreventable environmental damage on acting vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathOfEvilRevelations(String id) {
        return CardBuilder.create(id)
                .name("Path of Evil Revelations")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_infernal")
                        .name("Path of Evil Revelations: Burn 1 Pool to Unlock All Infernal Minions")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && isInfernal().test(game, v)))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            burnPool(game, ctrl, 1);
                            game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isInfernal().test(game, v))
                                    .forEach(v -> v.set(Attributes.LOCKED, false));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Path of Evil Revelations")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion()
                                            .filter(m -> isVampire().test(game, m))
                                            .ifPresent(vamp -> applyUnpreventableDamage(game, vamp, 1));
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()));
    }

    /**
     * Builds {@code Powerbase: Barranquilla} ({@code 101431}): unique location, 1 pool; enters play
     * with X blood equal to the capacity of a ready Sabbat vampire you control; during your unlock
     * phase move 1 blood to pool (burn at 0); any vampire may burn as a directed action (titled
     * vampires get +1 stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerbaseBarranquilla(String id) {
        return CardBuilder.create(id)
                .name("Powerbase: Barranquilla")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), controlsMinionMatching(allOf(isReady(), vampireOfSect(Sect.SABBAT)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int cap = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                    .orElse(0);
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (cap <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                                } else {
                                    loc.set(Attributes.BLOOD, cap);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain")
                        .name("Powerbase: Barranquilla — Move 1 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int rem = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            gainPool(game.view().player(av.controllerId()), 1);
                            if (rem - 1 <= 0) {
                                loc.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            } else {
                                loc.set(Attributes.BLOOD, rem - 1);
                            }
                        })))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Powerbase: Barranquilla",
                        isVampire(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> isTitled().test(game, m))
                                .isPresent() ? 1 : 0));
    }

    // =========================================================================
    // Part 3: StandardCardsMastersPart3.java (17 cards)
    // =========================================================================

    /**
     * Builds {@code Academia de Campeões, São Paulo} ({@code 102368}): Brujah unique location;
     * during your discard phase, lock to move up to 2 combat cards requiring Potence from your
     * ash heap to the bottom of your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder academiaDeCampeoesSaoPaulo(String id) {
        Predicate<Card> potCombat = c -> hasCardType(c, "Combat") && requiresDiscipline(c, Disciplines.POTENCE);
        return CardBuilder.create(id)
                .name("Academia de Campe\u00f5es, S\u00e3o Paulo")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recycle")
                        .name("Academia de Campe\u00f5es: Move up to 2 [pot] Combat Cards to Bottom of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && !ashHeapMatching(game, subject.id(), potCombat).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(1, 2)
                                .candidates(av -> ashHeapMatching(av.game(), av.controllerId(), potCombat))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> chosen = parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""));
                            int moved = 0;
                            for (UUID cid : chosen) {
                                if (moved >= 2) {
                                    break;
                                }
                                CardView card = findCardView(game, cid).orElse(null);
                                if (card != null
                                        && card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && card.optionalCard().filter(potCombat).isPresent()) {
                                    moveToBottomOfLibrary(ctrl, card);
                                    moved++;
                                }
                            }
                            if (moved > 0) {
                                loc.set(Attributes.LOCKED, true);
                            }
                        })));
    }

    /**
     * Builds {@code Convento da Penha, Vila Velha} ({@code 102375}): unique location, 1 pool;
     * during a political action, any Methuselah can lock this location to give an acting vampire
     * they control +1 stealth (other Methuselahs give the controller 1 pool).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conventoDaPenhaVilaVelha(String id) {
        return CardBuilder.create(id)
                .name("Convento da Penha, Vila Velha")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Convento da Penha: Lock for +1 Stealth on Political Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.POLITICAL
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()
                                    || action.intercept() < action.stealth()) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null || !player.id().equals(actor.controllerId())
                                    || !isVampire().test(game, actor)) {
                                return false;
                            }
                            return player.id().equals(provider.controllerId()) || player.pool() >= 1;
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView user = game.view().player(av.controllerId());
                            UUID locCtrlId = loc.controllerId();
                            if (locCtrlId != null && !locCtrlId.equals(user.id())) {
                                burnPool(game, user, 1);
                                gainPool(game.view().player(locCtrlId), 1);
                            }
                            loc.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action ->
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                        })));
    }

    /**
     * Builds {@code Double Spiral Corporation} ({@code 102378}): unique location; lock to discard
     * a card; during your influence phase, lock to get +1 transfer; vampires can steal this
     * location as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder doubleSpiralCorporation(String id) {
        return CardBuilder.create(id)
                .name("Double Spiral Corporation")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Double Spiral Corporation: Lock to Discard a Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.hand().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD).orElse(null));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Double Spiral Corporation: Lock for +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Double Spiral Corporation", isVampire(), null));
    }

    /**
     * Builds {@code Palavra Sagrada, Rio de Janeiro} ({@code 102387}): Caitiff unique location,
     * 1 pool; during an action, lock a ready Caitiff you control to give another vampire you
     * control +1 stealth or +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder palavraSagradaRioDeJaneiro(String id) {
        return CardBuilder.create(id)
                .name("Palavra Sagrada, Rio de Janeiro")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_CAITIFF)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_CAITIFF)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Palavra Sagrada: Lock Ready Caitiff for +1 Stealth or +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()) {
                                return false;
                            }
                            boolean canStealth = action.intercept() >= action.stealth();
                            boolean canIntercept = action.stealth() > action.intercept();
                            return (canStealth || canIntercept)
                                    && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                            && isReadyAndUnlocked().test(game, v)
                                            && vampireOfClan(CLAN_CAITIFF).test(game, v));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan(CLAN_CAITIFF).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()) {
                                        if (action.intercept() >= action.stealth()) {
                                            items.add(new ArgumentPromptSpec.OptionItem("STEALTH", "+1 stealth"));
                                        }
                                        if (action.stealth() > action.intercept()) {
                                            items.add(new ArgumentPromptSpec.OptionItem("INTERCEPT", "+1 intercept"));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(caitiff -> {
                                    caitiff.set(Attributes.LOCKED, true);
                                    String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                                    game.view().currentAction().ifPresent(action -> {
                                        if ("INTERCEPT".equals(mode)) {
                                            action.set(Attributes.INTERCEPT,
                                                    action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                        } else {
                                            action.set(Attributes.STEALTH,
                                                    action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                        }
                                    });
                                })));
    }

    /**
     * Builds {@code Porto de Santos} ({@code 102366}): master, once per game per Methuselah; gain
     * 1 pool; each Methuselah looks at up to 3 cards from the top of their crypt, moves 1 to their
     * uncontrolled region, and puts the others on the bottom of their crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder portoDeSantos(String id) {
        return CardBuilder.create(id)
                .name("Porto de Santos")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView p
                                && !wasPlayedOncePerGameByPlayer(p, id))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            markPlayedOncePerGameByPlayer(ctrl, id);
                            gainPool(ctrl, 1);
                            UUID ctrlChoice = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            for (PlayerView player : game.view().players()) {
                                if (player.isOusted()) {
                                    continue;
                                }
                                List<CardView> top3 = player.crypt().stream().limit(3).toList();
                                if (top3.isEmpty()) {
                                    continue;
                                }
                                CardView chosen = player.id().equals(ctrl.id()) && ctrlChoice != null
                                        ? top3.stream().filter(c -> c.id().equals(ctrlChoice)).findFirst().orElse(top3.getFirst())
                                        : top3.getFirst();
                                chosen.moveTo(Region.UNCONTROLLED);
                                for (CardView other : top3) {
                                    if (!other.id().equals(chosen.id())) {
                                        moveToBottomOfCrypt(player, other);
                                    }
                                }
                                player.reconcile();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Sermon of Caine} ({@code 101726}): master; move any amount of blood from one
     * of your ready vampires to one or more of your other ready vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sermonOfCaine(String id) {
        return CardBuilder.create(id)
                .name("Sermon of Caine")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView player)) {
                                return false;
                            }
                            List<View> readyVamps = game.views()
                                    .filter(v -> player.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isVampire().test(game, v))
                                    .toList();
                            return readyVamps.size() >= 2
                                    && readyVamps.stream().anyMatch(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && !v.id().equals(srcId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 1)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(v -> Math.max(1, v.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            View src = av.optionalId(Attributes.TARGET_MINION).flatMap(i -> findView(game, i)).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).flatMap(i -> findView(game, i)).orElse(null);
                            if (src != null && dst != null && !src.id().equals(dst.id())) {
                                int avail = src.optionalInteger(Attributes.BLOOD, 0);
                                int move = Math.min(avail, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                                if (move > 0) {
                                    StandardGameActions.payBlood(src, move);
                                    StandardGameActions.gainBloodCapped(dst, move);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Shakar: the Hunt} ({@code 101749}): unique contract, trifle, requires a ready
     * Black Hand vampire; put on a ready minion; any Black Hand vampire can enter combat with the
     * attached minion as a +1 stealth directed action; burn this card if the minion leaves ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shakarTheHunt(String id) {
        return CardBuilder.create(id)
                .name("Shakar: the Hunt")
                .type(MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(attachToAnyMinionAction(
                        0,
                        allOf(isMinion(), isReady()),
                        controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand()))))
                .trigger(TriggerDefinitionBuilder.create(id + ":host_leaves_ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            UUID hostId = src.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            if (hostId != null && hostId.equals(context.subjectId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        }))
                .providedGameAction(contractEnterCombatAction(
                        id + ":enter_combat",
                        "Shakar: the Hunt — Enter Combat",
                        allOf(isVampire(), isBlackHand()),
                        false,
                        false));
    }

    /**
     * Builds {@code Slave Auction} ({@code 101802}): unique master, 1 pool; enters play with X
     * blood equal to the number of Methuselahs in the game; use a master phase action to move 1
     * blood from this card to your pool; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder slaveAuction(String id) {
        return CardBuilder.create(id)
                .name("Slave Auction")
                .type(MASTER_TYPE)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(1))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int playersInGame = (int) game.view().players().stream()
                                    .filter(p -> !p.isOusted())
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (playersInGame <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, playersInGame);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":take_blood")
                        .name("Slave Auction: Move 1 Blood to Pool (Master Phase Action)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && player.masterActions() > 0
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int rem = card.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0 || ctrl.masterActions() <= 0) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            gainPool(ctrl, 1);
                            if (rem - 1 <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, rem - 1);
                            }
                        })));
    }

    /**
     * Builds {@code Specialization} ({@code 101842}): unique master; during your unlock phase, lock
     * and discard two copies of the same card from your hand to gain 1 pool (draw afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder specialization(String id) {
        return CardBuilder.create(id)
                .name("Specialization")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_pair")
                        .name("Specialization: Lock & Discard Pair for +1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p
                                && !duplicateHandCardIds(p).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> duplicateHandCardIds(av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            CardView first = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardView(game, cid))
                                    .orElse(null);
                            if (first == null) {
                                return;
                            }
                            String targetCardId = first.optionalString(Attributes.CARD_ID).orElse("");
                            CardView second = ctrl.hand().stream()
                                    .filter(c -> !c.id().equals(first.id())
                                            && targetCardId.equals(c.optionalString(Attributes.CARD_ID).orElse("")))
                                    .findFirst()
                                    .orElse(null);
                            if (second == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ctrl.discardCard(first);
                            ctrl.discardCard(second);
                            gainPool(ctrl, 1);
                            int draws = Math.min(2, ctrl.library().size());
                            if (draws > 0) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                            }
                        })));
    }

    /**
     * Builds {@code Spirit Summoning Chamber} ({@code 101849}): Tremere antitribu unique location,
     * 2 pool; lock this card and burn 1 blood from a ready Tremere antitribu you control to search
     * your library for a minion card requiring Blood Sorcery, put it in hand, discard down, and
     * shuffle afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritSummoningChamber(String id) {
        Predicate<Card> thaMinionCard = c -> isMinionLibraryCard(c) && requiresDiscipline(c, Disciplines.BLOOD_SORCERY);
        return CardBuilder.create(id)
                .name("Spirit Summoning Chamber")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TREMERE_ANTITRIBU)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(CLAN_TREMERE_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search")
                        .name("Spirit Summoning Chamber: Search Library for [tha] Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan(CLAN_TREMERE_ANTITRIBU).test(game, v)
                                        && canPayBlood(1).test(game, v))
                                && !libraryMatching(game, subject.id(), thaMinionCard).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan(CLAN_TREMERE_ANTITRIBU).test(av.game(), v)
                                                && canPayBlood(1).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> libraryMatching(av.game(), av.controllerId(), thaMinionCard))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(vamp -> {
                                    PlayerView ctrl = game.view().player(av.controllerId());
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payBlood(vamp, 1);
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findCardView(game, cid))
                                            .ifPresent(found -> {
                                                found.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                            });
                                    discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD_2).orElse(null));
                                    ctrl.shuffle(ctrl.library());
                                }))));
    }

    /**
     * Builds {@code St. Patrick's Cathedral, New York} ({@code 102390}): Lasombra unique location,
     * 1 pool; during your unlock phase, lock to look at and reorder the top 3 cards of your
     * library, optionally moving them to the bottom of your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stPatricksCathedralNewYork(String id) {
        return CardBuilder.create(id)
                .name("St. Patrick's Cathedral, New York")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_LASOMBRA)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_LASOMBRA)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":scry")
                        .name("St. Patrick's Cathedral: Look at & Reorder Top 3 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("KEEP_TOP", "Keep on top of library"),
                                        new ArgumentPromptSpec.OptionItem("MOVE_BOTTOM", "Move chosen cards to bottom of library")))
                                .selections(0, 1)
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(3).toList();
                            List<CardView> ordered = reorderSubset(top, parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            boolean toBottom = "MOVE_BOTTOM".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse("KEEP_TOP"));
                            if (toBottom) {
                                for (CardView c : ordered) {
                                    moveToBottomOfLibrary(ctrl, c);
                                }
                            } else {
                                applyTopLibraryOrder(ctrl, ordered);
                            }
                        })));
    }

    /**
     * Builds {@code Steam Tunnels} ({@code 101868}): Nosferatu antitribu unique location; lock
     * during your master phase to look at the top 3 cards of your prey's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder steamTunnels(String id) {
        return CardBuilder.create(id)
                .name("Steam Tunnels")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU_ANTITRIBU)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_NOSFERATU_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Steam Tunnels: Look at Top 3 Cards of Prey's Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && preyOf(game, subject.id()).map(p -> !p.library().isEmpty()).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            preyOf(game, av.controllerId()).ifPresent(prey -> {
                                String peeked = prey.library().stream()
                                        .limit(3)
                                        .map(c -> c.id().toString())
                                        .reduce((a, b) -> a + "," + b)
                                        .orElse("");
                                loc.set(Attributes.OPTION, peeked);
                            });
                        })));
    }

    /**
     * Builds {@code Tend the Flock} ({@code 101956}): Baali master; choose a ready unlocked
     * infernal Baali you control to add 3 blood to a younger infernal vampire in your uncontrolled
     * region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tendTheFlock(String id) {
        BiPredicate<Game, View> infernalBaali = allOf(isReadyAndUnlocked(), vampireOfClan(CLAN_BAALI), isInfernal());
        return CardBuilder.create(id)
                .name("Tend the Flock")
                .type(MASTER_TYPE)
                .clan(CLAN_BAALI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsMinionMatching(infernalBaali),
                                (game, subject) -> subject instanceof PlayerView p
                                        && !uncontrolledMatching(game, p.id(),
                                                v -> isVampire().test(game, v) && isInfernal().test(game, v)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && infernalBaali.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    int actorCap = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(av.game(), tid))
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                            .orElse(Integer.MAX_VALUE);
                                    return uncontrolledMatching(av.game(), av.controllerId(),
                                            v -> isVampire().test(av.game(), v)
                                                    && isInfernal().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(unc -> unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + 3));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code The Malkavian Seven Miseries} ({@code 101157}): Malkavian master, 1 pool; any
     * minion attempting a political action gets -1 stealth; any non-Tremere minion can burn this
     * card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMalkavianSevenMiseries(String id) {
        return CardBuilder.create(id)
                .name("The Malkavian Seven Miseries")
                .type(MASTER_TYPE)
                .clan(CLAN_MALKAVIAN)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        return host instanceof ActionView action
                                && action.actionKind() == ActionKind.POLITICAL;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 stealth from The Malkavian Seven Miseries");
                    }
                })
                .gameAction(putInPlayMasterAction(1, controlsReadyClan(CLAN_MALKAVIAN)))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn The Malkavian Seven Miseries",
                        allOf(isMinion(), not(hasClan(CLAN_TREMERE))),
                        0,
                        null));
    }

    /**
     * Builds {@code The Marrakesh Codex} ({@code 101172}): unique master; lock to look at and
     * reorder the top 4 cards of your library; any vampire may steal this card for their
     * controller as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMarrakeshCodex(String id) {
        return CardBuilder.create(id)
                .name("The Marrakesh Codex")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reorder")
                        .name("The Marrakesh Codex: Look at & Reorder Top 4 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 4)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(4)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            card.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(4).toList();
                            List<CardView> ordered = reorderSubset(top, parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            applyTopLibraryOrder(ctrl, ordered);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Marrakesh Codex", isVampire(), null));
    }

    /**
     * Builds {@code The Stranger Among Us} ({@code 101881}): master, 1 pool; search your crypt for
     * a scarce vampire and place it face-down in your uncontrolled region (shuffle afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theStrangerAmongUs(String id) {
        return searchCryptToUncontrolledMaster(
                id,
                "The Stranger Among Us",
                1,
                c -> c.isVampire() && c.isScarce(),
                0);
    }

    /**
     * Builds {@code Ventrue Directorate Assembly} ({@code 102108}): Ventrue master, 2 pool; each
     * ready Ventrue gets +1 vote during political actions; any minion can burn this card as a
     * directed action (Brujah get +1 stealth on that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ventrueDirectorateAssembly(String id) {
        return CardBuilder.create(id)
                .name("Ventrue Directorate Assembly")
                .type(MASTER_TYPE)
                .clan(CLAN_VENTRUE)
                .poolCost(2)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return isReady().test(game, host) && vampireOfClan(CLAN_VENTRUE).test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Ventrue Directorate Assembly");
                    }
                })
                .gameAction(putInPlayMasterAction(2, controlsReadyClan(CLAN_VENTRUE)))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Ventrue Directorate Assembly",
                        isMinion(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> hasClan(CLAN_BRUJAH).test(game, m))
                                .isPresent() ? 1 : 0));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder putInPlayMasterAction(
            int poolCost, BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayPool(poolCost));
        }
        if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b.evaluate((game, av) -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
        });
    }

    private static GameActionDefinitionBuilder attachToAnyMinionAction(
            int poolCost, BiPredicate<Game, View> targetPred, BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayPool(poolCost));
        }
        if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b.usable((game, subject) -> game.views()
                        .anyMatch(v -> v.isInPlay() && !v.isContested() && targetPred.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
    }

    private static GameActionDefinitionBuilder attachToControlledMinionAction(
            int poolCost, BiPredicate<Game, View> targetPred) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayPool(poolCost));
        }
        return b.usable(controlsMinionMatching(targetPred))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && v.isInPlay() && !v.isContested()
                                        && targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
    }

    private static CardBuilder chosenVampireContract(
            String id,
            String name,
            String clanReq,
            boolean trifle,
            boolean burnOption,
            BiPredicate<Game, View> chosenFilter,
            BiPredicate<Game, View> hostFilter,
            boolean forbidSameController) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .subtype("Contract");
        if (trifle) {
            cb.trifle();
        }
        if (clanReq != null) {
            cb.clan(clanReq);
        }
        if (burnOption) {
            cb.burnOption();
        }
        GameActionDefinitionBuilder play = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (clanReq != null) {
            play.usable(controlsReadyClan(clanReq));
        }
        play.usable((game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && chosenFilter.test(game, v))
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && hostFilter.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && hostFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && chosenFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    View host = av.optionalId(Attributes.TARGET_MINION).flatMap(tid -> findView(game, tid)).orElse(null);
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                    if (host != null) {
                        StandardGameActions.putPlayedMasterInPlay(game, av, host);
                        if (chosenId != null) {
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, chosenId.toString()));
                        }
                    }
                });
        return cb.gameAction(play)
                .providedGameAction(contractEnterCombatAction(
                        id + ":enter_combat",
                        name + ": Enter Combat",
                        chosenFilter,
                        true,
                        forbidSameController));
    }

    private static GameActionDefinitionBuilder contractEnterCombatAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            boolean requireChosenMatch,
            boolean forbidSameController) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .enterCombat()
                        .baseStealth(1)
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested() || subject == null) {
                        return false;
                    }
                    if (requireChosenMatch) {
                        String chosen = provider.optionalString(Attributes.OPTION).orElse("");
                        if (!subject.id().toString().equals(chosen)) {
                            return false;
                        }
                    }
                    View host = provider.optionalId(Attributes.ATTACHED_TO).flatMap(h -> findView(game, h)).orElse(null);
                    if (host == null || !isReady().test(game, host) || host.id().equals(subject.id())) {
                        return false;
                    }
                    return !forbidSameController || !Objects.equals(host.controllerId(), subject.controllerId());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .flatMap(p -> p.optionalId(Attributes.ATTACHED_TO))
                                .filter(hid -> findView(av.game(), hid)
                                        .filter(h -> isReady().test(av.game(), h))
                                        .isPresent())
                                .map(List::of)
                                .orElse(List.of()))
                        .build());
    }

    private static CardBuilder searchCryptToUncontrolledMaster(
            String id,
            String name,
            int poolCost,
            Predicate<Card> cryptFilter,
            int initialBlood) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE);
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder play = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            play.usable(canPayPool(poolCost));
        }
        return cb.gameAction(play
                .usable((game, subject) -> subject instanceof PlayerView p
                        && !cryptMatching(game, p.id(), cryptFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> cryptMatching(av.game(), av.controllerId(), cryptFilter))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findCardView(game, cid))
                            .ifPresent(vamp -> {
                                vamp.moveTo(Region.UNCONTROLLED);
                                if (initialBlood > 0) {
                                    vamp.set(Attributes.BLOOD, vamp.optionalInteger(Attributes.BLOOD, 0) + initialBlood);
                                }
                                ctrl.reconcile();
                            });
                    ctrl.shuffle(ctrl.crypt());
                    StandardGameActions.discardPlayedMasterCard(game, av);
                }));
    }

    private static CardBuilder transferBetweenReadyVampiresLocation(
            String id,
            String name,
            boolean unique,
            int poolCost,
            BiPredicate<Game, View> vampFilter,
            boolean masterPhaseOnly,
            boolean allowRetainers) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .location();
        if (unique) {
            cb.unique();
        }
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder use = GameActionDefinitionBuilder.create(id + ":transfer")
                .name(name + ": Move Blood or Attached Card Between Ready Vampires")
                .use()
                .assignable(isPlayer());
        if (masterPhaseOnly) {
            use.usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()));
        } else {
            use.usable(allOf(isPlayer(), not(hasActiveAction())));
        }
        return cb.gameAction(StandardGameActions.locationPlay(poolCost, null))
                .providedGameAction(use
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && game.views().filter(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampFilter.test(game, v)).count() >= 2)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && vampFilter.test(av.game(), v)
                                                    && !v.id().equals(srcId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 0)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(src -> src.attachedViews().stream()
                                                .filter(att -> att.optionalCard()
                                                        .map(c -> hasCardType(c, "Equipment")
                                                                || (allowRetainers && hasCardType(c, "Retainer")))
                                                        .orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            View src = av.optionalId(Attributes.TARGET_MINION).flatMap(i -> findView(game, i)).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).flatMap(i -> findView(game, i)).orElse(null);
                            if (src == null || dst == null || src.id().equals(dst.id())) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            int bloodMove = Math.min(src.optionalInteger(Attributes.BLOOD, 0),
                                    Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
                            if (bloodMove > 0) {
                                StandardGameActions.payBlood(src, bloodMove);
                                StandardGameActions.gainBloodCapped(dst, bloodMove);
                            }
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(att -> {
                                        att.set(Attributes.ATTACHED_TO, dst.id());
                                        game.reconcile();
                                    });
                        })));
    }

    private static GameActionDefinitionBuilder counterBuffAction(
            String actionId, String actionName, BiPredicate<Game, View> targetFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), hasActiveAction()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && subject instanceof PlayerView player
                        && player.id().equals(provider.controllerId())
                        && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                        && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                && targetFilter.test(game, v)))
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BLEED", "+1 bleed"),
                                new ArgumentPromptSpec.OptionItem("STRENGTH", "+1 strength")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && targetFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                    int rem = card.optionalInteger(Attributes.BLOOD, 0);
                    ActionView action = game.view().currentAction().orElse(null);
                    if (rem <= 0 || action == null) {
                        return;
                    }
                    String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                    if ("STRENGTH".equals(mode)) {
                        av.optionalId(Attributes.TARGET_MINION).ifPresent(targetId -> {
                            String key = action.id() + ":" + targetId;
                            int prev = key.equals(card.optionalString(Attributes.OPTION).orElse(""))
                                    ? card.optionalInteger(Attributes.AMOUNT, 0)
                                    : 0;
                            card.set(Attributes.OPTION, key);
                            card.set(Attributes.AMOUNT, prev + 1);
                        });
                    } else {
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                    if (rem - 1 <= 0) {
                        card.set(Attributes.BLOOD, 0);
                        StandardGameActions.burnPermanentToAshHeap(game, card);
                    } else {
                        card.set(Attributes.BLOOD, rem - 1);
                    }
                }));
    }

    private static AttributeEffect actionScopedStrengthEffect(String cardId, String cardName) {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean test(View provider, View host) {
                if (provider == null || host == null || provider.game() == null) {
                    return false;
                }
                if (!cardId.equals(provider.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return false;
                }
                ActionView action = provider.game().view().currentAction().orElse(null);
                if (action == null) {
                    return false;
                }
                String key = action.id() + ":" + host.id();
                return key.equals(provider.optionalString(Attributes.OPTION).orElse(""))
                        && provider.optionalInteger(Attributes.AMOUNT, 0) > 0;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                int bonus = provider.optionalInteger(Attributes.AMOUNT, 0);
                int base = Conversions.toInteger(current.value());
                return current.alter(String.valueOf(base + bonus), "+" + bonus + " strength from " + cardName);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }
        };
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            int bloodCost,
            java.util.function.ToIntBiFunction<Game, ActionView> dynamicStealth) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> {
                    if (bloodCost > 0) {
                        action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, bloodCost));
                    }
                    action.optionalId(Attributes.SOURCE_CARD)
                            .or(() -> action.optionalId(Attributes.PROVIDER))
                            .flatMap(cid -> findView(game, cid))
                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                });
        if (dynamicStealth != null) {
            ad.baseStealth(dynamicStealth);
        }
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()));
        if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        }
        return b.usable((game, provider, subject) -> provider != null
                && provider.isInPlay() && !provider.isContested() && subject != null);
    }

    private static void attachVoteBonusEffect(
            Game game, ActionView action, UUID controllerId, String cardId, String effectDefId, UUID targetMinionId, int votes) {
        ActionEffectView.Builder eb = ActionEffectView.builder(game)
                .actionEffectDefinitionId(effectDefId)
                .actionId(action.id())
                .effectKind(GameActionType.MODIFIER)
                .effectPlayerId(controllerId)
                .subjectId(targetMinionId)
                .attribute(Attributes.TARGET_MINION, targetMinionId.toString())
                .attribute(Attributes.VOTES, String.valueOf(votes));
        if (cardId != null) {
            eb.cardId(cardId);
        }
        eb.build();
        game.reconcile();
    }

    private static List<ArgumentPromptSpec.OptionItem> optionItems(String... values) {
        return optionItems(List.of(values));
    }

    private static List<ArgumentPromptSpec.OptionItem> optionItems(List<String> values) {
        return values.stream()
                .map(v -> new ArgumentPromptSpec.OptionItem(v, v))
                .toList();
    }

    private static Optional<PlayerView> preyOf(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(game.view().player(playerId).prey());
    }

    private static boolean isWeaponCard(Card c) {
        return c != null && c.weaponDefinition().isPresent();
    }

    private static boolean unlockedControlledByPlayer(View provider, View subject) {
        return provider != null
                && provider.isInPlay()
                && !provider.isContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static boolean isUnlockedOrActing(Game game, View minion) {
        if (!minion.optionalBoolean(Attributes.LOCKED, false)) {
            return true;
        }
        return game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> a.id().equals(minion.id()))
                .orElse(false);
    }

    private static boolean isMummy(View v) {
        return v.optionalCard()
                .map(c -> "Mummy".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static boolean hasCardType(Card c, String expectedType) {
        if (c == null || expectedType == null) {
            return false;
        }
        String type = c.get(Card.TYPE);
        return type != null && type.toLowerCase().contains(expectedType.toLowerCase());
    }

    private static boolean isMinionLibraryCard(Card c) {
        if (c == null || c.isVampire() || c.isImbued()) {
            return false;
        }
        String type = c.get(Card.TYPE);
        return type != null && !"Master".equalsIgnoreCase(type) && !"Event".equalsIgnoreCase(type);
    }

    private static boolean requiresDiscipline(Card c, String disciplineName) {
        if (c == null || disciplineName == null) {
            return false;
        }
        String val = c.get(disciplineName);
        return val != null && !val.isBlank();
    }

    private static List<UUID> libraryMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).library().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<UUID> ashHeapMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<UUID> cryptMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).crypt().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<UUID> uncontrolledMatching(Game game, UUID playerId, Predicate<View> pred) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && pred.test(v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledVampiresInPlay(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledLocations(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> preyUncontrolledWithBlood(Game game, UUID playerId) {
        PlayerView prey = preyOf(game, playerId).orElse(null);
        if (prey == null) {
            return List.of();
        }
        return uncontrolledMatching(game, prey.id(), v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
    }

    private static List<UUID> youngerVampireTargetsFor(
            Game game, UUID playerId, BiPredicate<Game, View> lockerFilter) {
        int maxCap = game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && lockerFilter.test(game, v))
                .mapToInt(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                .max()
                .orElse(0);
        if (maxCap <= 0) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < maxCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> handIds(Game game, UUID playerId) {
        return game.view().player(playerId).hand().stream().map(View::id).toList();
    }

    private static List<UUID> ashHeapIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream().map(View::id).toList();
    }

    private static List<UUID> duplicateHandCardIds(PlayerView player) {
        Map<String, Long> counts = new java.util.HashMap<>();
        for (CardView c : player.hand()) {
            String cid = c.optionalString(Attributes.CARD_ID).orElse("");
            if (!cid.isBlank()) {
                counts.merge(cid, 1L, Long::sum);
            }
        }
        return player.hand().stream()
                .filter(c -> counts.getOrDefault(c.optionalString(Attributes.CARD_ID).orElse(""), 0L) >= 2)
                .map(View::id)
                .toList();
    }

    private static boolean removeAshHeapCards(Game game, PlayerView ctrl, String csvIds, int required) {
        List<CardView> toRemove = new ArrayList<>();
        for (UUID uid : parseUuidList(csvIds)) {
            findCardView(game, uid)
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrl.id().equals(c.ownerId()))
                    .ifPresent(toRemove::add);
        }
        if (toRemove.size() < required) {
            for (CardView c : ctrl.ashHeap()) {
                if (toRemove.size() >= required) {
                    break;
                }
                if (toRemove.stream().noneMatch(r -> r.id().equals(c.id()))) {
                    toRemove.add(c);
                }
            }
        }
        if (toRemove.size() < required) {
            return false;
        }
        for (int i = 0; i < required; i++) {
            toRemove.get(i).moveTo(Region.REMOVED);
        }
        ctrl.reconcile();
        return true;
    }

    private static void discardOneChosenOrFirst(Game game, PlayerView ctrl, UUID chosenId) {
        CardView target = chosenId != null
                ? findCardView(game, chosenId)
                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                        .orElse(null)
                : null;
        if (target == null && !ctrl.hand().isEmpty()) {
            target = ctrl.hand().getFirst();
        }
        if (target != null) {
            ctrl.discardCard(target);
        }
    }

    private static void moveToBottomOfLibrary(PlayerView ctrl, CardView card) {
        int maxIdx = ctrl.library().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .max()
                .orElse(-1);
        card.moveTo(Region.LIBRARY);
        card.set(Attributes.INDEX, maxIdx + 1);
        ctrl.reconcile();
    }

    private static void moveToBottomOfCrypt(PlayerView ctrl, CardView card) {
        int maxIdx = ctrl.crypt().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .max()
                .orElse(-1);
        card.moveTo(Region.CRYPT);
        card.set(Attributes.INDEX, maxIdx + 1);
        ctrl.reconcile();
    }

    private static List<CardView> reorderSubset(List<CardView> original, List<UUID> requestedOrder) {
        List<CardView> result = new ArrayList<>();
        for (UUID uid : requestedOrder) {
            original.stream().filter(c -> c.id().equals(uid)).findFirst().ifPresent(c -> {
                if (result.stream().noneMatch(r -> r.id().equals(c.id()))) {
                    result.add(c);
                }
            });
        }
        for (CardView c : original) {
            if (result.stream().noneMatch(r -> r.id().equals(c.id()))) {
                result.add(c);
            }
        }
        return result;
    }

    private static void applyTopLibraryOrder(PlayerView ctrl, List<CardView> orderedTop) {
        List<Integer> topIndices = orderedTop.stream()
                .map(c -> c.optionalInteger(Attributes.INDEX, 0))
                .sorted(Comparator.naturalOrder())
                .toList();
        for (int i = 0; i < orderedTop.size() && i < topIndices.size(); i++) {
            orderedTop.get(i).set(Attributes.INDEX, topIndices.get(i));
        }
        ctrl.reconcile();
    }

    private static void applyUnpreventableDamage(Game game, View vampire, int amount) {
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(vampire, amount);
        } else {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

    private static boolean wasPlayedOncePerGame(Game game, String cardId) {
        String encoded = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        return containsToken(encoded, "m:" + cardId);
    }

    private static void markPlayedOncePerGame(Game game, String cardId) {
        String token = "m:" + cardId;
        String encoded = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!containsToken(encoded, token)) {
            game.view().set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

    private static boolean wasPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        return containsToken(encoded, "m:" + cardId);
    }

    private static void markPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String token = "m:" + cardId;
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!containsToken(encoded, token)) {
            player.set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

    private static boolean wasPlayedThisTurn(Game game, String cardId) {
        return game.view().isUsedThisTurn("m:" + cardId);
    }

    private static void markPlayedThisTurn(Game game, String cardId) {
        game.view().markUsedThisTurn("m:" + cardId);
    }

    private static boolean containsToken(String csv, String token) {
        if (csv == null || csv.isBlank()) {
            return false;
        }
        for (String part : csv.split(",")) {
            if (token.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isBlank()) {
                try {
                    out.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // ignore invalid token
                }
            }
        }
        return out;
    }

    private static Optional<View> findView(Game game, UUID id) {
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    private static Optional<CardView> findCardView(Game game, UUID id) {
        return findView(game, id).filter(CardView.class::isInstance).map(CardView.class::cast);
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static void burnPool(Game game, PlayerView player, int amount) {
        if (player != null && amount > 0) {
            int next = Math.max(0, player.pool() - amount);
            player.set(Attributes.POOL, next);
            if (next == 0) {
                game.queue().push(Events.playerOusted(player.id()));
            }
        }
    }
}
