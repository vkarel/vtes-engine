package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Ally library card definitions for Shard 1 alphabetical slice C through G
 * ({@code 102372} Cãoera through {@code 100867} Guardian Ghoul — 24 cards).
 */
public final class AllyShard1StubHelpersCtoG {

    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_WRAITH = "Wraith";
    private static final String SUBTYPE_ZOMBIE = "Zombie";
    private static final String SUBTYPE_CHANGELING = "Changeling";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";
    private static final String SUBTYPE_ANIMAL = "Animal";

    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_HARBINGER_OF_SKULLS = "Harbinger of Skulls";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MALKAVIAN_ANTITRIBU = "Malkavian antitribu";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_PANDER = "Pander";
    private static final String CLAN_TOREADOR_ANTITRIBU = "Toreador antitribu";
    private static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String PATH_DEATH_AND_SOUL = "Death and the Soul";

    private static final String CARD_ECCENTRIC_BILLIONAIRE = "100607";
    private static final String CARD_EMERALD_LEGIONNAIRE = "100634";
    private static final String CARD_GRAVEBOUND_DRONE = "102326";
    private static final String CARD_GUARDIAN_GHOUL = "100867";
    private static final String ATTR_BILLIONAIRE_USED = "eccentricBillionaireUsed";
    private static final String ATTR_EMP_STRIKE_RESOLVED = "empStrikeResolved";
    private static final String OPT_BURN = "burn";
    private static final String OPT_DECLINE = "decline";

    private static final Set<CombatRange> CLOSE_ONLY = EnumSet.of(CombatRange.CLOSE);
    private static final Set<CombatRange> BOTH_RANGES = EnumSet.of(CombatRange.CLOSE, CombatRange.LONG);

    private AllyShard1StubHelpersCtoG() {
    }

    /**
     * Registers all 24 Ally library cards from {@code 102372} Cãoera through
     * {@code 100867} Guardian Ghoul into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card ID
     */
    public static void registerAll(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, caoera("102372"));
        add(cards, darkWebProcurer("102235"));
        add(cards, dauntainBlackMagician("100500"));
        add(cards, devikiPrasanta("100536"));
        add(cards, doubleDeuce("102220"));
        add(cards, draevenSoftfoot("100579"));
        add(cards, eccentricBillionaire(CARD_ECCENTRIC_BILLIONAIRE));
        add(cards, ectuOperative("102237"));
        add(cards, emeraldLegionnaire(CARD_EMERALD_LEGIONNAIRE));
        add(cards, escapedMentalPatient("100661"));
        add(cards, fatherAnthony("102380"));
        add(cards, felixFixHessian("100719"));
        add(cards, fiorellaEmptyOne("102322"));
        add(cards, freakishConglomeration("102324"));
        add(cards, gargoyleSlave("100808"));
        add(cards, ghouledStreetThug("100821"));
        add(cards, ghoulsOfPlazaMoreria("100822"));
        add(cards, giannaDiCanneto("100823"));
        add(cards, giuliaGiovanniAbruzzina("100832"));
        add(cards, gothBand("100844"));
        add(cards, graveboundDrone(CARD_GRAVEBOUND_DRONE));
        add(cards, gregoryWinter("100855"));
        add(cards, greyThorne("100858"));
        add(cards, guardianGhoul(CARD_GUARDIAN_GHOUL));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }

    /**
     * Builds {@code Cãoera} ({@code 102372}): Nosferatu, unique animal, 2 pool, 2L/2S/0B;
     * +1 stealth D action to steal 1 blood or life from another Methuselah's minion; +1 bleed
     * for each life above 2; 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder caoera(String id) {
        AttributeEffect lifeBleed = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int extra = host != null ? Math.max(0, host.optionalInteger(Attributes.LIFE, 0) - 2) : 0;
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + extra), "Cãoera (+" + extra + " bleed)");
            }
        };
        return AllyCardHelpers.allyBase(id, "Cãoera", SUBTYPE_ANIMAL, 2, 2, 0, true, CLAN_NOSFERATU, 0, 2,
                        vampireOfClan(Clan.NOSFERATU), readyWithPool(2))
                .attributeEffect(lifeBleed)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(
                        id + ":steal", "Cãoera: Steal 1 Blood/Life (+1 Stealth)", true));
    }

    /**
     * Builds {@code Dark Web Procurer} ({@code 102235}): Banu Haqim, non-unique mortal, 2 pool,
     * 1L/1S/1B; +1 stealth equip action searching library (shuffle afterward) for a non-unique
     * equipment costing 1 or fewer pool (requirements and cost apply as normal,
     * {@code [TOM 19960130]} {@code [ANK 20180817]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder darkWebProcurer(String id) {
        String chooseEquipId = id + ":choose_equipment";
        return AllyCardHelpers.allyBase(id, "Dark Web Procurer", SUBTYPE_MORTAL, 1, 1, 1, false,
                        CLAN_BANU_HAQIM, 0, 2, vampireOfClan(Clan.BANU_HAQIM), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":equip_from_library")
                        .name("Dark Web Procurer: Search Library and Equip (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":equip_from_library")
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveDarkWebEquipAction(game, action, chooseEquipId)))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !eligibleDarkWebLibraryEquipment(game, s).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(chooseEquipId)
                        .name("Dark Web Procurer: Choose Equipment from Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-unique equipment card costing 1 or fewer pool from your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleDarkWebLibraryEquipment(av.game(), actor))
                                        .orElse(List.of()))
                                .build())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveDarkWebChooseEquipment));
    }

    private static void resolveDarkWebEquipAction(Game game, ActionView action, String chooseEquipId) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View actor = action.actingMinion();
        PlayerView player = action.actingPlayer();
        if (actor == null || !isActiveInPlay(game, actor)) {
            return;
        }
        List<UUID> eligible = eligibleDarkWebLibraryEquipment(game, actor);
        if (eligible.isEmpty()) {
            player.shuffle(player.library());
            player.reconcile();
            return;
        }
        StandardGameActions.openFollowUpPrompt(game, chooseEquipId, player.id(), actor.id(), action.id());
    }

    private static void resolveDarkWebChooseEquipment(Game game, GameActionView av) {
        PlayerView player = game.view().player(av.controllerId());
        View actor = av.subject().filter(v -> isActiveInPlay(game, v)).orElse(null);
        av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(eq -> actor != null && isEligibleDarkWebEquipment(game, actor, player, eq))
                .ifPresent(eq -> {
                    Card eqCard = eq.optionalCard().orElse(null);
                    if (eqCard != null) {
                        int printedBlood = CardCostCalculator.parsePrintedCost(eqCard, Card.BLOOD_COST);
                        int printedPool = CardCostCalculator.parsePrintedCost(eqCard, Card.POOL_COST);
                        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                                new CostModifier.CostContext(
                                        game, eqCard, eq, GameActionType.ACTION, actor, player, null,
                                        printedBlood, printedPool, 0, 0));
                        if (eff.bloodCost() > 0 && !canPayBlood(eff.bloodCost()).test(game, actor)) {
                            return;
                        }
                        if (eff.poolCost() > 0 && player.pool() < eff.poolCost()) {
                            return;
                        }
                        if (eff.bloodCost() > 0) {
                            StandardGameActions.payBlood(actor, eff.bloodCost());
                        }
                        if (eff.poolCost() > 0) {
                            StandardGameActions.payPool(game, player, eff.poolCost());
                        }
                    }
                    eq.moveTo(Region.IN_PLAY);
                    actor.attachView(eq);
                    StandardCardFollowUpActions.applyPreContestEquipEffects(game, player, eq);
                    game.checkContest(eq);
                    String eqName = eq.optionalCard().map(Card::name).orElse("equipment");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "equipped " + eqName + " from library");
                });
        player.reconcile();
        player.shuffle(player.library());
        game.reconcile();
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .ifPresent(parent -> {
                    parent.set(Attributes.FOLLOWUP_DONE, true);
                    parent.set("actionBodyResolved", true);
                    game.queue().push(Events.resolveAction(parent.id()));
                });
    }

    private static List<UUID> eligibleDarkWebLibraryEquipment(Game game, View actor) {
        if (game == null || actor == null || !isActiveInPlay(game, actor)) {
            return List.of();
        }
        PlayerView player = game.view().player(actor.controllerId());
        return player.library().stream()
                .filter(eq -> isEligibleDarkWebEquipment(game, actor, player, eq))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleDarkWebEquipment(Game game, View actor, PlayerView player, View eqView) {
        if (eqView == null || eqView.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY) {
            return false;
        }
        if (!player.id().equals(eqView.ownerId())) {
            return false;
        }
        Card eqCard = eqView.optionalCard().orElse(null);
        if (eqCard == null || !isEquipmentCard(eqCard) || eqCard.isUnique()) {
            return false;
        }
        String rawPool = eqCard.get(Card.POOL_COST);
        if (rawPool != null && "X".equalsIgnoreCase(rawPool.trim())) {
            return false;
        }
        int printedPool = CardCostCalculator.parsePrintedCost(eqCard, Card.POOL_COST);
        if (printedPool > 1) {
            return false;
        }
        if (actor.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || actor.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return false;
        }
        boolean isVehicle = Boolean.parseBoolean(eqCard.get(Card.VEHICLE));
        if (isVehicle && actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && att.optionalCard().map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE))).orElse(false))) {
            return false;
        }
        if (actor.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                && isRangedWeaponCard(eqCard)) {
            return false;
        }
        int printedBlood = CardCostCalculator.parsePrintedCost(eqCard, Card.BLOOD_COST);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        game, eqCard, eqView, GameActionType.ACTION, actor, player, null,
                        printedBlood, printedPool, 0, 0));
        if (eff.bloodCost() > 0 && !canPayBlood(eff.bloodCost()).test(game, actor)) {
            return false;
        }
        if (eff.poolCost() > 0 && player.pool() < eff.poolCost()) {
            return false;
        }
        List<GameActionDefinition> actions = eqCard.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .toList();
        return actions.isEmpty() || actions.stream().anyMatch(def -> def.isAssignable(game, actor));
    }

    /**
     * Builds {@code Dauntain Black Magician} ({@code 100500}): Malkavian antitribu, changeling,
     * 3 pool, 4L/3S/0B; D action to move a master discipline card from any vampire to a vampire
     * you control; D action to burn himself and a Tremere antitribu controlled by your predator
     * ({@code [LSJ 20100909]}: non-cross-restrictive).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dauntainBlackMagician(String id) {
        return AllyCardHelpers.allyBase(id, "Dauntain Black Magician", SUBTYPE_CHANGELING, 4, 3, 0, false,
                        CLAN_MALKAVIAN_ANTITRIBU, 0, 3,
                        vampireOfClan(Clan.MALKAVIAN_ANTITRIBU), readyWithPool(3))
                .gameAction(GameActionDefinitionBuilder.create(id + ":move_discipline")
                        .name("Dauntain Black Magician: Move Master Discipline Card")
                        .action(ActionDefinition.builder(id + ":move_discipline")
                                .directed(true)
                                .resolveAction(AllyShard1StubHelpersCtoG::resolveDauntainMoveDiscipline))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a master Discipline card on a vampire to move")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> eligibleDauntainDisciplineCards(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose a vampire you control to receive the master Discipline card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID ctrlId = av.controllerId();
                                    View disc = av.optionalId(Attributes.TARGET_CARD)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .orElse(null);
                                    return eligibleDauntainDestinationVampires(av.game(), ctrlId, disc);
                                })
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !eligibleDauntainDisciplineCards(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_tremere")
                        .name("Dauntain Black Magician: Burn Self and Predator's Tremere antitribu")
                        .action(ActionDefinition.builder(id + ":burn_tremere")
                                .directed(true)
                                .resolveAction(AllyShard1StubHelpersCtoG::resolveDauntainBurnTremere))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tremere antitribu controlled by your predator to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(s -> eligiblePredatorTremereAntitribu(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !eligiblePredatorTremereAntitribu(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static List<UUID> eligibleDauntainDisciplineCards(Game game, UUID actorCtrlId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isMasterDisciplineCard(v)
                        && isAttachedToVampire(game, v)
                        && !eligibleDauntainDestinationVampires(game, actorCtrlId, v).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleDauntainDestinationVampires(Game game, UUID actorCtrlId, View discCard) {
        if (discCard == null || !discCard.isInPlay() || discCard.isAnyContested()) {
            return List.of();
        }
        UUID currentHostId = discCard.attachedToId().orElse(null);
        return game.views()
                .filter(v -> actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && !v.id().equals(currentHostId)
                        && isVampire().test(game, v)
                        && isReadyOrTorpor(v)
                        && canVampireReceiveDisciplineCard(game, v, discCard))
                .map(View::id)
                .toList();
    }

    private static void resolveDauntainMoveDiscipline(Game game, ActionView action) {
        View actor = action.actingMinion();
        if (actor == null || !isActiveInPlay(game, actor)) {
            return;
        }
        UUID actorCtrlId = action.actingPlayerId();
        View disc = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        View dest = action.optionalId(Attributes.TARGET_CARD_2)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (disc == null || dest == null || !disc.isInPlay() || disc.isAnyContested()
                || !isMasterDisciplineCard(disc) || !isAttachedToVampire(game, disc)) {
            return;
        }
        UUID oldHostId = disc.attachedToId().orElse(null);
        if (!actorCtrlId.equals(dest.optionalId(Attributes.CONTROLLER).orElse(null))
                || dest.isAnyContested()
                || dest.id().equals(oldHostId)
                || !isVampire().test(game, dest)
                || !isReadyOrTorpor(dest)
                || !canVampireReceiveDisciplineCard(game, dest, disc)) {
            return;
        }
        if (oldHostId != null && game.hasView(oldHostId)) {
            game.getView(oldHostId).detachView(disc);
        }
        disc.set(Attributes.CONTROLLER, actorCtrlId);
        dest.attachView(disc);
        game.checkContest(disc);
        game.reconcile();
    }

    private static List<UUID> eligiblePredatorTremereAntitribu(Game game, UUID actorCtrlId) {
        PlayerView pred = game.view().player(actorCtrlId).predator();
        if (pred == null || pred.isOusted()) {
            return List.of();
        }
        UUID predId = pred.id();
        return game.views()
                .filter(v -> predId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && isReadyOrTorpor(v)
                        && hasClan(Clan.TREMERE_ANTITRIBU).test(game, v))
                .map(View::id)
                .toList();
    }

    private static void resolveDauntainBurnTremere(Game game, ActionView action) {
        View actor = action.actingMinion();
        if (actor == null || !isActiveInPlay(game, actor)) {
            return;
        }
        PlayerView pred = action.actingPlayer().predator();
        if (pred == null || pred.isOusted()) {
            return;
        }
        View target = action.targetMinion().orElse(null);
        if (target == null || target.isAnyContested()
                || !pred.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isVampire().test(game, target)
                || !isReadyOrTorpor(target)
                || !hasClan(Clan.TREMERE_ANTITRIBU).test(game, target)) {
            return;
        }
        StandardGameActions.burnPermanentToAshHeap(game, actor);
        StandardGameActions.burnPermanentToAshHeap(game, target);
        game.reconcile();
    }

    /**
     * Builds {@code Deviki Prasanta} ({@code 100536}): Banu Haqim, unique ghoul, 0 cost, 2L/1S/0B;
     * if ready during your master phase, lock her to search your library (shuffle afterward) and/or
     * ash heap for a master Discipline card and put it on a ready Banu Haqim you control
     * ({@code [ANK 20200320]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder devikiPrasanta(String id) {
        return AllyCardHelpers.allyBase(id, "Deviki Prasanta", SUBTYPE_GHOUL, 2, 1, 0, true,
                        CLAN_BANU_HAQIM, 0, 0, vampireOfClan(Clan.BANU_HAQIM), isReadyAndUnlocked())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":put_discipline")
                        .name("Deviki Prasanta: Lock to Put Master Discipline on Ready Banu Haqim")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && !eligibleDevikiBanuHaqimTargets(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Banu Haqim you control to receive a master Discipline card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleDevikiBanuHaqimTargets(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a master Discipline card from your library or ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY, Region.ASH_HEAP)
                                .candidates(av -> {
                                    View banu = av.optionalId(Attributes.TARGET_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .orElse(null);
                                    return eligibleDevikiDisciplineCards(av.game(), av.controllerId(), banu);
                                })
                                .build())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveDevikiPutDiscipline));
    }

    private static List<UUID> eligibleDevikiBanuHaqimTargets(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && vampireOfClan(Clan.BANU_HAQIM).test(game, v)
                        && !eligibleDevikiDisciplineCards(game, playerId, v).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleDevikiDisciplineCards(Game game, UUID playerId, View banu) {
        if (banu == null || banu.isAnyContested() || !isReady().test(game, banu)) {
            return List.of();
        }
        PlayerView player = game.view().player(playerId);
        List<UUID> ids = new ArrayList<>();
        player.library().stream()
                .filter(c -> isMasterDisciplineCard(c) && canVampireReceiveDisciplineCard(game, banu, c))
                .map(View::id)
                .forEach(ids::add);
        player.ashHeap().stream()
                .filter(c -> isMasterDisciplineCard(c) && canVampireReceiveDisciplineCard(game, banu, c))
                .map(View::id)
                .forEach(ids::add);
        return ids;
    }

    private static void resolveDevikiPutDiscipline(Game game, GameActionView av) {
        PlayerView player = game.view().player(av.controllerId());
        View deviki = av.provider().orElse(null);
        if (!isReadyUnlockedOwnedBy(game, deviki, player)) {
            return;
        }
        View banu = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        View disc = av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (banu == null || disc == null
                || !player.id().equals(banu.optionalId(Attributes.CONTROLLER).orElse(null))
                || banu.isAnyContested()
                || !isReady().test(game, banu)
                || !vampireOfClan(Clan.BANU_HAQIM).test(game, banu)) {
            return;
        }
        Region sourceRegion = disc.optionalEnum(Attributes.REGION, Region.class, null);
        if ((sourceRegion != Region.LIBRARY && sourceRegion != Region.ASH_HEAP)
                || !player.id().equals(disc.ownerId())
                || !isMasterDisciplineCard(disc)
                || !canVampireReceiveDisciplineCard(game, banu, disc)) {
            return;
        }
        deviki.set(Attributes.LOCKED, true);
        disc.moveTo(Region.IN_PLAY);
        banu.attachView(disc);
        game.checkContest(disc);
        player.reconcile();
        if (sourceRegion == Region.LIBRARY) {
            player.shuffle(player.library());
        }
        game.reconcile();
    }

    /**
     * Builds {@code Double Deuce} ({@code 102220}): Gangrel, unique werewolf, 2 pool, 3L/1S/1B,
     * +1 stealth; unlock phase heal 1 life if 2 or fewer life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder doubleDeuce(String id) {
        return AllyCardHelpers.allyBase(id, "Double Deuce", SUBTYPE_WEREWOLF, 3, 1, 1, true, CLAN_GANGREL, 0, 2,
                        vampireOfClan(Clan.GANGREL), readyWithPool(2))
                .stealth(1)
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    /**
     * Builds {@code Draeven Softfoot} ({@code 100579}): Kiasyd, unique changeling, 0 cost,
     * burn option, 1L/1S/0B; lock to prevent 1 combat damage inflicted on any Kiasyd
     * ({@code [ANK 20180517]}); Chimerstry play & targeting ban wired centrally in
     * {@code CardRequirements} and {@code GameActionDefinitionBuilder}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder draevenSoftfoot(String id) {
        return AllyCardHelpers.allyBase(id, "Draeven Softfoot", SUBTYPE_CHANGELING, 1, 1, 0, true,
                        CLAN_KIASYD, 0, 0, vampireOfClan(Clan.KIASYD), isReadyAndUnlocked())
                .burnOption()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_kiasyd_damage")
                        .name("Draeven Softfoot: Lock to Prevent 1 Combat Damage on a Kiasyd")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat()))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && !preventableKiasydDamagePackets(game).isEmpty())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a damage packet inflicted on a Kiasyd to prevent 1 damage")
                                .options(av -> preventableKiasydDamagePackets(av.game()).stream()
                                        .map(pkt -> new ArgumentPromptSpec.OptionItem(
                                                String.valueOf(pkt.packetId()),
                                                pkt.damageType().name() + " damage (" + pkt.remaining()
                                                        + " remaining, packet #" + pkt.packetId() + ")"))
                                        .toList())
                                .build())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveDraevenPreventDamage));
    }

    private static List<DamagePacket> preventableKiasydDamagePackets(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return List.of();
        }
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && !p.onlyEquipmentOrStrikePreventable()
                        && p.allowsPreventionByDisciplines(Set.of())
                        && game.hasView(p.targetMinionId())
                        && isVampire().and(hasClan(Clan.KIASYD)).test(game, game.getView(p.targetMinionId())))
                .toList();
    }

    private static void resolveDraevenPreventDamage(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View draeven = av.provider().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (!isReadyUnlockedOwnedBy(game, draeven, ctrl)
                || combat == null
                || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return;
        }
        int chosenPacketId;
        try {
            chosenPacketId = Integer.parseInt(av.mandatoryString(Attributes.OPTION).trim());
        } catch (NumberFormatException ignored) {
            return;
        }
        preventableKiasydDamagePackets(game).stream()
                .filter(p -> p.packetId() == chosenPacketId)
                .findFirst()
                .ifPresent(pkt -> {
                    draeven.set(Attributes.LOCKED, true);
                    combat.applyExternalPrevention(pkt.packetId(), 1);
                    game.reconcile();
                });
    }

    /**
     * Builds {@code Eccentric Billionaire} ({@code 100607}): Toreador antitribu, mortal, 3 pool,
     * 1L/0S/2B; lock to reduce the pool cost of an equipment or location you or any of your
     * minions play by 1 (max 1 Billionaire per card; works for non-action plays like Concealed
     * Weapon, allows playing otherwise-unaffordable cards, and unlocks if canceled as played per
     * {@code [LSJ 20090705]} {@code [ANK 20170605]} {@code [ANK 20180517]}
     * {@code [ANK 20230620]} {@code [ANK 20230824]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eccentricBillionaire(String id) {
        return AllyCardHelpers.allyBase(id, "Eccentric Billionaire", SUBTYPE_MORTAL, 1, 0, 2, false,
                        CLAN_TOREADOR_ANTITRIBU, 0, 3,
                        vampireOfClan(Clan.TOREADOR_ANTITRIBU), readyWithPool(3))
                .alternateCostSource(eccentricBillionaireAlternateCostSource())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_pool")
                        .name("Eccentric Billionaire: Lock to Reduce Equipment/Location Pool Cost by 1")
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && activeBillionairePayCost(game, subject.id()).isPresent())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveEccentricBillionairePayPool));
    }

    private static CostModifier.AlternateCostSource eccentricBillionaireAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || !isEquipmentOrLocationCard(context.card())
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                    return 0;
                }
                UUID playerId = context.payingPlayer().id();
                boolean hasUnlocked = context.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(context.game(), v)
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && playerId.equals(v.controllerId())
                                && CARD_ECCENTRIC_BILLIONAIRE.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                // Max 1 Eccentric Billionaire may reduce a given card's cost.
                return hasUnlocked ? 1 : 0;
            }
        };
    }

    private static Optional<GameActionView> activeBillionairePayCost(Game game, UUID playerId) {
        return CardCostCalculator.findActivePayCostView(game)
                .filter(pay -> playerId.equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                .filter(pay -> !pay.optionalBoolean(ATTR_BILLIONAIRE_USED, false))
                .filter(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(src -> !src.isInPlay())
                        .flatMap(View::optionalCard)
                        .map(AllyShard1StubHelpersCtoG::isEquipmentOrLocationCard)
                        .orElse(false));
    }

    private static void resolveEccentricBillionairePayPool(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View billionaire = av.provider().orElse(null);
        if (!isReadyUnlockedOwnedBy(game, billionaire, ctrl)) {
            return;
        }
        activeBillionairePayCost(game, ctrl.id()).ifPresent(pay -> {
            billionaire.set(Attributes.LOCKED, true);
            pay.set(ATTR_BILLIONAIRE_USED, true);
            // [ANK 20230620]: Record on target GameActionView so cancel-as-played unlocks Billionaire.
            pay.optionalId(Attributes.COST_TARGET_GAME_ACTION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(targetGa -> targetGa.set(Attributes.PRELOCKED_COST_LOCATION_ID, billionaire.id()));
            CardCostCalculator.reduceRemainingCost(game, 0, 1);
        });
    }

    /**
     * Builds {@code ECTU Operative} ({@code 102237}): 2 pool, non-unique mortal + Operation Antigen,
     * 3L/1S/0B; 1R strike; 1 optional maneuver each combat; D action to burn a vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ectuOperative(String id) {
        return AllyCardHelpers.allyBase(id, "ECTU Operative", SUBTYPE_MORTAL, 3, 1, 0, false, null, 0, 2,
                        isMinion(), readyWithPool(2))
                .subtype("Operation Antigen")
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(burnTorporVampireAction(id + ":burn_torpor", "ECTU Operative: Burn Vampire in Torpor", 0));
    }

    /**
     * Builds {@code Emerald Legionnaire} ({@code 100634}): Harbinger of Skulls, non-unique wraith,
     * 1 pool, 2L/2S/1B; during your unlock phase, if ready and you control fewer copies of Emerald
     * Legionnaire than ready unique Harbinger of Skulls, remove 7 cards in your ash heap from the
     * game to move an Emerald Legionnaire from your ash heap to the ready region with 2 life
     * ({@code [ANK 20180511-1]} {@code [ANK 20180509]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder emeraldLegionnaire(String id) {
        String resurrectId = id + ":resurrect";
        return AllyCardHelpers.allyBase(id, "Emerald Legionnaire", SUBTYPE_WRAITH, 2, 2, 1, false,
                        CLAN_HARBINGER_OF_SKULLS, 0, 1,
                        vampireOfClan(Clan.HARBINGER_OF_SKULLS), readyWithPool(1))
                .providedGameAction(GameActionDefinitionBuilder.create(resurrectId)
                        .name("Emerald Legionnaire: Remove 7 Ash Heap Cards to Return a Copy to Ready")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> canUseEmeraldLegionnaireResurrect(
                                game, provider, subject, resurrectId))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an Emerald Legionnaire in your ash heap to move to the ready region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> ashHeapEmeraldLegionnaireIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose 7 other cards in your ash heap to remove from the game")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(7, 7)
                                .candidates(av -> {
                                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    return av.game().view().player(av.controllerId()).ashHeap().stream()
                                            .filter(c -> !c.id().equals(chosenId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> resolveEmeraldLegionnaireResurrect(game, av, resurrectId)));
    }

    private static boolean canUseEmeraldLegionnaireResurrect(
            Game game, View provider, View subject, String resurrectId) {
        // [ANK 20180511-1]: Must be ready in play; cannot be used from ash heap.
        if (provider == null || subject == null
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, provider)
                || !provider.controllerId().equals(subject.id())
                || provider.isUsedThisTurn(resurrectId)) {
            return false;
        }
        UUID playerId = subject.id();
        if (countControlledEmeraldLegionnaires(game, playerId) >= countReadyUniqueHarbingers(game, playerId)) {
            return false;
        }
        PlayerView player = game.view().player(playerId);
        return player.ashHeap().size() >= 8 && !ashHeapEmeraldLegionnaireIds(game, playerId).isEmpty();
    }

    private static long countControlledEmeraldLegionnaires(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CARD_EMERALD_LEGIONNAIRE.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static long countReadyUniqueHarbingers(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && vampireOfClan(Clan.HARBINGER_OF_SKULLS).test(game, v)
                        && v.optionalCard().map(Card::isUnique).orElse(false))
                .count();
    }

    private static List<UUID> ashHeapEmeraldLegionnaireIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> CARD_EMERALD_LEGIONNAIRE.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

    private static void resolveEmeraldLegionnaireResurrect(Game game, GameActionView av, String resurrectId) {
        PlayerView player = game.view().player(av.controllerId());
        View provider = av.provider().orElse(null);
        if (!canUseEmeraldLegionnaireResurrect(game, provider, player, resurrectId)) {
            return;
        }
        View target = av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && player.id().equals(c.ownerId())
                        && CARD_EMERALD_LEGIONNAIRE.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
        if (target == null) {
            return;
        }
        List<View> toRemove = parseDistinctAshHeapCards(
                game, player.id(), av.optionalString(Attributes.TARGET_CARD_2).orElse(""), target.id());
        if (toRemove.size() != 7) {
            return;
        }
        provider.markUsedThisTurn(resurrectId);
        for (View card : toRemove) {
            card.moveTo(Region.REMOVED);
        }
        Card staticCard = target.optionalCard().orElse(null);
        int life = 2 + StandardCardFollowUpActions.carmineGiovanniWraithStartingLifeBonus(game, staticCard);
        target.set(Attributes.LIFE, life);
        target.set(Attributes.STARTING_LIFE, life);
        target.set(Attributes.STRENGTH, 2);
        target.set(Attributes.BLEED_AMOUNT, 1);
        target.set(Attributes.LOCKED, false);
        // [ANK 20180509]: New copy can act this turn and immediately use its own ability.
        target.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        target.moveTo(Region.READY);
        game.checkContest(target);
        target.syncProvidedGameActions();
        player.reconcile();
        game.reconcile();
    }

    /**
     * Builds {@code Escaped Mental Patient} ({@code 100661}): Malkavian antitribu, mortal, 2 pool,
     * 1L/1S/0B; strike: hand strike at +1 damage, aggravated (burns at end of combat if resolved,
     * uses {@link StrikeKind#HAND_STRIKE} so hand-strike bonuses apply per {@code [ANK 20190717-2]}
     * {@code [LSJ 20001127-2]}); D action to enter combat with any minion (including own).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder escapedMentalPatient(String id) {
        return AllyCardHelpers.allyBase(id, "Escaped Mental Patient", SUBTYPE_MORTAL, 1, 1, 0, false,
                        CLAN_MALKAVIAN_ANTITRIBU, 0, 2,
                        vampireOfClan(Clan.MALKAVIAN_ANTITRIBU), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":agg_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(StrikeDefinition.builder(id + ":agg_strike", StrikeKind.HAND_STRIKE)
                                .allowedRanges(CLOSE_ONLY)
                                .bonusDamage(1)
                                .damageType(DamageType.AGGRAVATED)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (source != null) {
                                        source.set(ATTR_EMP_STRIKE_RESOLVED, true);
                                    }
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                            + combat.handStrikeDamageBonus(striker.id()) + 1);
                                    if (dmg > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .damageType(DamageType.AGGRAVATED)
                                                .initialAmount(dmg)
                                                .fromHandStrike(true)
                                                .build());
                                    }
                                })
                                .build())
                        .onCombatEnd((game, combat, eff) -> {
                            if (eff.optionalBoolean(ATTR_EMP_STRIKE_RESOLVED, false)) {
                                eff.subjectId().ifPresent(subId -> combat.recordPendingRegionChange(
                                        new PendingRegionChange(subId, Region.ASH_HEAP,
                                                RegionChangeCause.CARD_EFFECT)));
                            }
                        }))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true));
    }

    /**
     * Builds {@code Father Anthony} ({@code 102380}): Unique mortal, 1 pool, 2L/1S/0B; opposing
     * vampires pay +1 blood for cards requiring Disciplines (wired in {@code CardCostCalculator});
     * once each combat, can strike: dodge or strike: stun the opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fatherAnthony(String id) {
        String sharedUsageKey = id + ":once_per_combat_strike";
        return AllyCardHelpers.allyBase(id, "Father Anthony", SUBTYPE_MORTAL, 2, 1, 0, true, null, 0, 1,
                        isMinion(), readyWithPool(1))
                .gameAction(GameActionDefinitionBuilder.create(id + ":dodge")
                        .name("Father Anthony: Strike: Dodge (Once Each Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":dodge_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge_strike", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build()))
                        .assignable(isAlly())
                        .usable(allOf(
                                isReady(),
                                notAnyContested(),
                                isCombatant(),
                                hasCombatImpulse(),
                                inCombatStep(CombatStep.CHOOSE_STRIKES),
                                notInInterruptWindow(),
                                (game, s) -> !s.isUsedInCombat(sharedUsageKey)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(fa -> fa.markUsedInCombat(sharedUsageKey))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":stun")
                        .name("Father Anthony: Strike: Stun Opposing Minion (Once Each Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":stun_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":stun_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            if (oppId != null && game.hasView(oppId)) {
                                                View opp = game.getView(oppId);
                                                if (opp.isInPlay()) {
                                                    opp.set(Attributes.LOCKED, true);
                                                    opp.set(Attributes.STUN_COUNTERS,
                                                            opp.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                                                }
                                            }
                                        })
                                        .build()))
                        .assignable(isAlly())
                        .usable(allOf(
                                isReady(),
                                notAnyContested(),
                                isCombatant(),
                                hasCombatImpulse(),
                                inCombatStep(CombatStep.CHOOSE_STRIKES),
                                notInInterruptWindow(),
                                (game, s) -> !s.isUsedInCombat(sharedUsageKey)
                                        && game.view().currentCombat()
                                                .map(c -> c.range() == CombatRange.CLOSE)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(fa -> fa.markUsedInCombat(sharedUsageKey))));
    }

    /**
     * Builds {@code Felix "Fix" Hessian} ({@code 100719}): Giovanni, unique wraith, 2 pool,
     * 2L/1S/1B; +1 stealth D action costing 1 pool to burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder felixFixHessian(String id) {
        return AllyCardHelpers.allyBase(id, "Felix \"Fix\" Hessian", SUBTYPE_WRAITH, 2, 1, 1, true,
                        CLAN_GIOVANNI, 0, 2, vampireOfClan(Clan.GIOVANNI), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Felix \"Fix\" Hessian: Burn Location (+1 Stealth, 1 Pool)")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .baseStealth(1)
                                .directed(true)
                                .burnsLocation()
                                .variablePoolCost((game, action) -> 1)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor == null || !isActiveInPlay(game, actor)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(loc -> loc.isInPlay()
                                                    && !loc.isAnyContested()
                                                    && isLocationView(loc))
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location in play to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested() && isLocationView(v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), readyWithPool(1),
                                (game, s) -> game.views().anyMatch(
                                        v -> v.isInPlay() && !v.isAnyContested() && isLocationView(v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Fiorella, Empty One} ({@code 102322}): Path of Death and the Soul, unique
     * wraith, 1 pool, 1L/1S/1B; lock to give another wraith or zombie ally you control +1 stealth
     * or +1 intercept ({@code [ANK 20180517]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fiorellaEmptyOne(String id) {
        BiPredicate<Game, View> isWraithOrZombieAlly = (game, subject) -> subject != null
                && !subject.isAnyContested()
                && subject.optionalCard()
                        .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                        .orElse(false);
        GameActionDefinitionBuilder.ProviderPredicate fiorellaProvider = (game, provider, subject) -> provider != null
                && subject != null
                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && !provider.id().equals(subject.id())
                && provider.controllerId().equals(subject.controllerId());
        return AllyCardHelpers.allyBase(id, "Fiorella, Empty One", SUBTYPE_WRAITH, 1, 1, 1, true, null, 0, 1,
                        allOf(isVampire(), hasPath(PATH_DEATH_AND_SOUL)), readyWithPool(1))
                .path(PATH_DEATH_AND_SOUL)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Fiorella, Empty One: Lock for +1 Stealth")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                canGainStealth(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                isWraithOrZombieAlly))
                        .usable(fiorellaProvider)
                        .evaluate((game, av) -> av.provider().ifPresent(fiorella -> {
                            View subject = av.subject().orElse(null);
                            if (!fiorellaProvider.test(game, fiorella, subject)) {
                                return;
                            }
                            fiorella.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action -> {
                                action.set(Attributes.STEALTH,
                                        action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "+1 stealth from Fiorella, Empty One");
                            });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Fiorella, Empty One: Lock for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Fiorella, Empty One"))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), isBlockingMinion(), isWraithOrZombieAlly))
                        .usable(fiorellaProvider)
                        .evaluate((game, av) -> av.provider().ifPresent(fiorella -> {
                            View subject = av.subject().orElse(null);
                            if (fiorellaProvider.test(game, fiorella, subject)) {
                                fiorella.set(Attributes.LOCKED, true);
                            }
                        })));
    }

    /**
     * Builds {@code Freakish Conglomeration} ({@code 102324}): Path of Death and the Soul,
     * {@code [obl]} or {@code [tha]}, zombie, 2 blood, 3L/3S/1B (4L at superior); unlock phase
     * burns 1 life; D action to enter combat with a minion ({@code [LSJ 20011204-3]} separate
     * discipline modes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder freakishConglomeration(String id) {
        String unlockBurnId = id + ":unlock_burn_life";
        return CardBuilder.create(id)
                .name("Freakish Conglomeration")
                .type(AllyCardHelpers.ALLY_TYPE)
                .path(PATH_DEATH_AND_SOUL)
                .subtype(SUBTYPE_ZOMBIE)
                .life(3)
                .strength(3)
                .bleed(1)
                .disciplines("obl tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_obl")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(allOf(vampireWith("obl"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_tha")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(allOf(vampireWith("tha"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_OBL")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false, 4,
                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("obl"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_THA")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false, 4,
                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("tha"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockBurnId)
                        .name("Freakish Conglomeration: Burn 1 Life During Unlock Phase")
                        .use()
                        .mandatory((game, subject) -> true)
                        .assignable(isPlayer())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockBurnId)
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> {
                            if (!isActiveInPlay(game, ally) || ally.isUsedThisTurn(unlockBurnId)) {
                                return;
                            }
                            ally.markUsedThisTurn(unlockBurnId);
                            burnAllyLife(game, ally, 1);
                        })));
    }

    /**
     * Builds {@code Gargoyle Slave} ({@code 100808}): Tremere antitribu, 3 pool, 3L/2S/0B (no
     * Gargoyle/slave subtype per {@code [LSJ 20011210-4]}); cannot use ranged weapons (blocks
     * strikes, maneuvers, presses, equipping, and hybrids); prevent 1 damage each combat; if below
     * 3 life, +1 stealth action to gain 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gargoyleSlave(String id) {
        return AllyCardHelpers.allyBase(id, "Gargoyle Slave", null, 3, 2, 0, false,
                        CLAN_TREMERE_ANTITRIBU, 0, 3,
                        vampireOfClan(Clan.TREMERE_ANTITRIBU), readyWithPool(3))
                .attributeEffect(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, "true")
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (!eff.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.empty();
                            }
                            UUID wId = candidate.weaponCardId();
                            if (wId != null && game.hasView(wId)
                                    && game.getView(wId).optionalCard()
                                            .map(AllyShard1StubHelpersCtoG::isRangedWeaponCard)
                                            .orElse(false)) {
                                return Optional.of("Gargoyle Slave cannot use ranged weapons");
                            }
                            return Optional.empty();
                        })
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":heal")
                        .name("Gargoyle Slave: Gain 1 Life (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":heal")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    if (ally == null || !isActiveInPlay(game, ally)) {
                                        return;
                                    }
                                    int life = ally.optionalInteger(Attributes.LIFE, 0);
                                    if (life < 3) {
                                        ally.set(Attributes.LIFE, life + 1);
                                    }
                                }))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) < 3))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Ghouled Street Thug} ({@code 100821}): Pander, ghoul, 2 pool, 2L/1S/0B;
     * 1R strike; can play cards requiring basic Potence {@code [pot]} as a 2-capacity vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ghouledStreetThug(String id) {
        return AllyCardHelpers.allyBase(id, "Ghouled Street Thug", SUBTYPE_GHOUL, 2, 1, 0, false,
                        CLAN_PANDER, 0, 2, vampireOfClan(Clan.PANDER), readyWithPool(2))
                .playDisciplineCardsAsVampire("pot", 2)
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, false, null));
    }

    /**
     * Builds {@code The Ghouls of Plaza Morería} ({@code 100822}): Banu Haqim, unique ghoul,
     * 2 pool, 2L/1S/0B; 1R strike; 1 optional maneuver each combat; +1 stealth D action to burn
     * 1 blood from a ready vampire and add 1 container counter; any ready Banu Haqim can burn X
     * container counters to gain X blood as a +1 stealth action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ghoulsOfPlazaMoreria(String id) {
        return AllyCardHelpers.allyBase(id, "The Ghouls of Plaza Morer\u00eda", SUBTYPE_GHOUL, 2, 1, 0, true,
                        CLAN_BANU_HAQIM, 0, 2, vampireOfClan(Clan.BANU_HAQIM), readyWithPool(2))
                .usesCounters()
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(GameActionDefinitionBuilder.create(id + ":fill_container")
                        .name("The Ghouls of Plaza Morería: Burn 1 Blood for Container Counter (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":fill_container")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    if (ally == null || !isActiveInPlay(game, ally)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> isReady().test(game, v)
                                                    && !v.isAnyContested()
                                                    && isVampire().test(game, v)
                                                    && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .ifPresent(vamp -> {
                                                StandardGameActions.payBlood(vamp, 1);
                                                ally.set(Attributes.COUNTERS,
                                                        ally.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to burn 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isReady().test(game, v)
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":drain_container")
                        .name("The Ghouls of Plaza Morería: Burn X Container Counters for X Blood (+1 Stealth)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":drain_container")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(CLAN_BANU_HAQIM)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View ghouls = action.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (actor == null || !isReady().test(game, actor) || actor.isAnyContested()
                                            || !vampireOfClan(Clan.BANU_HAQIM).test(game, actor)
                                            || ghouls == null || !isActiveInPlay(game, ghouls)) {
                                        return;
                                    }
                                    int available = ghouls.optionalInteger(Attributes.COUNTERS, 0);
                                    int amount = Math.min(available, Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)));
                                    if (amount <= 0) {
                                        return;
                                    }
                                    ghouls.set(Attributes.COUNTERS, available - amount);
                                    StandardGameActions.gainBloodCapped(actor, amount);
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose the number of container counters to burn")
                                .min(av -> 1)
                                .max(av -> av.provider()
                                        .map(p -> Math.max(1, p.optionalInteger(Attributes.COUNTERS, 1)))
                                        .orElse(1))
                                .unit("container counters")
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && isActiveInPlay(game, provider)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1));
    }

    /**
     * Builds {@code Gianna di Canneto} ({@code 100823}): Giovanni, unique wraith, 1 pool, 2L/1S/1B;
     * if another minion you control is in combat, lock and burn herself to burn an equipment on
     * the opposing minion ({@code [PIB 20141026]}), or lock during normal strike resolution to
     * inflict 1 unpreventable damage on the opposing minion ({@code [ANK 20211130]}
     * {@code [ANK 20180517]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giannaDiCanneto(String id) {
        return AllyCardHelpers.allyBase(id, "Gianna di Canneto", SUBTYPE_WRAITH, 2, 1, 1, true,
                        CLAN_GIOVANNI, 0, 1, vampireOfClan(Clan.GIOVANNI), readyWithPool(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_equipment")
                        .name("Gianna di Canneto: Lock & Burn Self to Burn Opposing Equipment")
                        .use()
                        .allowOutOfTurn()
                        .preStrikeResolutionUse()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat(),
                                hasCombatImpulse()))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && !giannaOpposingEquipmentIds(game, provider, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment card on the opposing minion to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.provider()
                                        .map(g -> giannaOpposingEquipmentIds(av.game(), g, av.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveGiannaBurnEquipment))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":strike_damage")
                        .name("Gianna di Canneto: Lock for 1 Unpreventable Damage at Normal Strike Resolution")
                        .preStrikeResolutionUse()
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":strike_damage_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> {
                                    View gianna = eff.sourceCardId()
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (gianna == null
                                            || gianna.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || gianna.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, gianna)
                                            || gianna.optionalBoolean(Attributes.LOCKED, false)) {
                                        return;
                                    }
                                    gianna.set(Attributes.LOCKED, true);
                                })
                                .onStrikeResolve((game, combat, eff) -> {
                                    UUID friendlyId = eff.subjectId().orElse(null);
                                    UUID giannaId = eff.sourceCardId().orElse(null);
                                    if (friendlyId == null || giannaId == null || friendlyId.equals(giannaId)
                                            || !combat.isCombatant(friendlyId)) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(friendlyId);
                                    if (oppId != null && combat.isCombatantReadyAndStaying(oppId)) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(oppId)
                                                .sourceKind(DamageSourceKind.CARD)
                                                .sourceEntityId(giannaId)
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(1)
                                                .unpreventable(true)
                                                .build());
                                    }
                                })
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat(),
                                hasCombatImpulse()))
                        .usable((game, provider, subject) -> canActivateGiannaStrikeDamage(game, provider, subject)));
    }

    private static List<UUID> giannaOpposingEquipmentIds(Game game, View gianna, UUID ctrlId) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || gianna == null) {
            return List.of();
        }
        UUID friendlyId = otherControlledCombatantId(combat, ctrlId, gianna.id());
        if (friendlyId == null) {
            return List.of();
        }
        UUID oppId = combat.opposingMinionId(friendlyId);
        if (oppId == null || !game.hasView(oppId)) {
            return List.of();
        }
        return game.getView(oppId).attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && att.optionalCard().map(AllyShard1StubHelpersCtoG::isEquipmentCard).orElse(false))
                .map(View::id)
                .toList();
    }

    private static void resolveGiannaBurnEquipment(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View gianna = av.provider().orElse(null);
        if (!isReadyUnlockedOwnedBy(game, gianna, ctrl)) {
            return;
        }
        UUID eqId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (eqId == null || !giannaOpposingEquipmentIds(game, gianna, ctrl.id()).contains(eqId)) {
            return;
        }
        gianna.set(Attributes.LOCKED, true);
        StandardGameActions.burnPermanentToAshHeap(game, gianna);
        if (game.hasView(eqId)) {
            StandardGameActions.burnPermanentToAshHeap(game, game.getView(eqId));
        }
        game.reconcile();
    }

    private static boolean canActivateGiannaStrikeDamage(Game game, View provider, View subject) {
        if (provider == null || subject == null
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, provider)
                || provider.optionalBoolean(Attributes.LOCKED, false)
                || provider.id().equals(subject.id())
                || !provider.controllerId().equals(subject.controllerId())) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.RESOLVE_STRIKES
                || !combat.isCombatant(subject.id())
                || combat.actingDeclaredStrike().isEmpty()
                || combat.defendingDeclaredStrike().isEmpty()) {
            return false;
        }
        // [ANK 20211130]: Cannot use if Strike: combat ends was declared.
        return combat.actingDeclaredStrike().get().kind() != StrikeKind.COMBAT_ENDS
                && combat.defendingDeclaredStrike().get().kind() != StrikeKind.COMBAT_ENDS;
    }

    /**
     * Builds {@code Giulia Giovanni Abruzzina} ({@code 100832}): Giovanni, unique wraith, 1 blood,
     * 1L/0S/0B; if a Giovanni you control is in combat, lock before range is determined to set
     * the range for the round to close ({@code [ANK 20180517]} {@code [RTR 19970630]}
     * {@code [ANK 20180720]} {@code [PIB 20120214]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giuliaGiovanniAbruzzina(String id) {
        return AllyCardHelpers.allyBase(id, "Giulia Giovanni Abruzzina", SUBTYPE_WRAITH, 1, 0, 0, true,
                        CLAN_GIOVANNI, 1, 0, vampireOfClan(Clan.GIOVANNI), readyWithBlood(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_close_range")
                        .name("Giulia Giovanni Abruzzina: Lock to Set Range to Close")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat(),
                                hasCombatImpulse(),
                                inCombatStep(CombatStep.BEFORE_RANGE)))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && controlledGiovanniInCombatForGiulia(game, subject.id()).isPresent())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View giulia = av.provider().orElse(null);
                            if (!isReadyUnlockedOwnedBy(game, giulia, ctrl)) {
                                return;
                            }
                            controlledGiovanniInCombatForGiulia(game, ctrl.id()).ifPresent(giovanniId -> {
                                CombatView combat = game.view().mandatoryCurrentCombat();
                                giulia.set(Attributes.LOCKED, true);
                                combat.setRangeBeforeDetermine(giovanniId, CombatRange.CLOSE, null);
                                game.reconcile();
                            });
                        }));
    }

    private static Optional<UUID> controlledGiovanniInCombatForGiulia(Game game, UUID ctrlId) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.BEFORE_RANGE || combat.isRangeSetThisRound()) {
            return Optional.empty();
        }
        UUID combatantId = combat.combatantForPlayer(ctrlId);
        if (combatantId == null || !game.hasView(combatantId)) {
            return Optional.empty();
        }
        View combatant = game.getView(combatantId);
        if (!combatant.isInPlay() || combatant.isAnyContested()
                || !vampireOfClan(Clan.GIOVANNI).test(game, combatant)) {
            return Optional.empty();
        }
        return Optional.of(combatantId);
    }

    /**
     * Builds {@code Goth Band} ({@code 100844}): Toreador antitribu, unique mortal, 2 pool,
     * 2L/1S/0B; +1 stealth D action to move 1 counter from any master card controlled by another
     * Methuselah to a master card you control that uses counters, transforming its type
     * ({@code [RTR 19970306]} {@code [RTR 19980707]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gothBand(String id) {
        return AllyCardHelpers.allyBase(id, "Goth Band", SUBTYPE_MORTAL, 2, 1, 0, true,
                        CLAN_TOREADOR_ANTITRIBU, 0, 2,
                        vampireOfClan(Clan.TOREADOR_ANTITRIBU), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":move_counter")
                        .name("Goth Band: Move 1 Counter Between Master Cards (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":move_counter")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(AllyShard1StubHelpersCtoG::resolveGothBandMoveCounter))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a master card controlled by another Methuselah to move 1 counter from")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> eligibleGothBandSourceMasters(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose a master card you control that uses counters to receive the counter")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> eligibleGothBandDestinationMasters(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !eligibleGothBandSourceMasters(game, s.controllerId()).isEmpty()
                                        && !eligibleGothBandDestinationMasters(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static List<UUID> eligibleGothBandSourceMasters(Game game, UUID actorCtrlId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isMasterCard(v)
                        && !actorCtrlId.equals(v.controllerId()))
                .filter(v -> {
                    String attr = resolveMasterCounterAttribute(v);
                    return attr != null && v.optionalInteger(attr, 0) >= 1;
                })
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleGothBandDestinationMasters(Game game, UUID actorCtrlId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isMasterCard(v)
                        && actorCtrlId.equals(v.controllerId())
                        && resolveMasterCounterAttribute(v) != null)
                .map(View::id)
                .toList();
    }

    private static void resolveGothBandMoveCounter(Game game, ActionView action) {
        View actor = action.actingMinion();
        if (actor == null || !isActiveInPlay(game, actor)) {
            return;
        }
        UUID actorCtrlId = action.actingPlayerId();
        View src = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        View dst = action.optionalId(Attributes.TARGET_CARD_2)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (src == null || dst == null
                || !src.isInPlay() || src.isAnyContested() || !isMasterCard(src)
                || actorCtrlId.equals(src.controllerId())
                || !dst.isInPlay() || dst.isAnyContested() || !isMasterCard(dst)
                || !actorCtrlId.equals(dst.controllerId())) {
            return;
        }
        String srcAttr = resolveMasterCounterAttribute(src);
        String dstAttr = resolveMasterCounterAttribute(dst);
        if (srcAttr == null || dstAttr == null) {
            return;
        }
        int srcCount = src.optionalInteger(srcAttr, 0);
        if (srcCount < 1) {
            return;
        }
        int remaining = srcCount - 1;
        src.set(srcAttr, remaining);
        dst.set(dstAttr, dst.optionalInteger(dstAttr, 0) + 1);
        if (remaining <= 0
                && Attributes.BLOOD.equals(srcAttr)
                && Boolean.parseBoolean(src.get(Attributes.BURNS_AT_ZERO_BLOOD))) {
            StandardGameActions.burnPermanentToAshHeap(game, src);
        }
        game.reconcile();
    }

    private static String resolveMasterCounterAttribute(View master) {
        if (master == null) {
            return null;
        }
        String declared = master.optionalCard()
                .map(c -> c.get(Attributes.CARD_COUNTER_ATTRIBUTE))
                .filter(s -> s != null && !s.isBlank())
                .orElse(null);
        if (declared != null) {
            return declared;
        }
        for (String attr : List.of(
                Attributes.COUNTERS, Attributes.BLOOD, Attributes.POOL,
                Attributes.POISON_COUNTERS, Attributes.NIGHTMARE_COUNTERS)) {
            if (master.optionalInteger(attr, 0) > 0) {
                return attr;
            }
        }
        return null;
    }

    /**
     * Builds {@code Gravebound Drone} ({@code 102326}): Path of Death and the Soul, {@code [obl]},
     * zombie, 2 blood, 2L/1S/1B; cannot have or use equipment; burn 1 life to prevent 1 damage to
     * another copy in combat; {@code [OBL]} during a bleed action, burn 1 life from another copy
     * for +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder graveboundDrone(String id) {
        GameActionDefinitionBuilder.ProviderPredicate donorPredicate = (game, provider, subject) -> provider != null
                && subject != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.id().equals(subject.id())
                && provider.controllerId().equals(subject.controllerId())
                && provider.optionalInteger(Attributes.LIFE, 0) >= 1;
        return CardBuilder.create(id)
                .name("Gravebound Drone")
                .type(AllyCardHelpers.ALLY_TYPE)
                .path(PATH_DEATH_AND_SOUL)
                .subtype(SUBTYPE_ZOMBIE)
                .life(2)
                .strength(1)
                .bleed(1)
                .disciplines("obl")
                .bloodCost(2)
                .cannotHaveOrUseEquipment()
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_obl")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(allOf(vampireWith("obl"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":recruit_OBL")
                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("obl"), hasPath(PATH_DEATH_AND_SOUL)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent")
                        .name("Gravebound Drone: Burn 1 Life to Prevent 1 Damage to Another Copy")
                        .combat(CombatEffectDefinition.builder(id + ":prevent_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable((game, subject) -> game != null && subject != null
                                && !subject.isAnyContested()
                                && CARD_GRAVEBOUND_DRONE.equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                && c.isCombatant(subject.id())
                                                && hasPreventableDamageForMinion(c, subject.id()))
                                        .isPresent())
                        .usable(donorPredicate)
                        .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                            View subject = av.subject().orElse(null);
                            if (donorPredicate.test(game, donor, subject)) {
                                burnAllyLife(game, donor, 1);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Gravebound Drone: Burn 1 Life from Another Copy for +1 Bleed")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(
                                        ActionState.DECLARED,
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED),
                                (game, subject) -> subject != null
                                        && !subject.isAnyContested()
                                        && CARD_GRAVEBOUND_DRONE.equals(
                                                subject.optionalString(Attributes.CARD_ID).orElse(null))
                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                                subject.effectLevel().orElse(""))))
                        .usable(donorPredicate)
                        .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                            View subject = av.subject().orElse(null);
                            if (!donorPredicate.test(game, donor, subject)) {
                                return;
                            }
                            game.view().currentAction()
                                    .filter(a -> a.actingMinionId().equals(subject.id()))
                                    .ifPresent(action -> {
                                        burnAllyLife(game, donor, 1);
                                        action.set(Attributes.BLEED_AMOUNT,
                                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                        game.view().appendActionLogDetail(
                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                "+1 bleed from Gravebound Drone");
                                    });
                        })));
    }

    /**
     * Builds {@code Gregory Winter} ({@code 100855}): Unique ghoul, 2 pool, 4L/1S/1B; +1 stealth D
     * action to steal 1 blood (becoming life) from another Methuselah's vampire (usable even on
     * 0-blood vampire per {@code [RTR 20010711]}); D action to burn a vampire in torpor for +2 life
     * ({@code [LSJ 20100909]}); unlock phase burns 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gregoryWinter(String id) {
        return AllyCardHelpers.allyBase(id, "Gregory Winter", SUBTYPE_GHOUL, 4, 1, 1, true, null, 0, 2,
                        isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("Gregory Winter: Steal 1 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":steal_blood")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    if (ally == null || !isActiveInPlay(game, ally)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(target -> isVampire().test(game, target)
                                                    && !target.isAnyContested()
                                                    && isReadyOrTorpor(target)
                                                    && !ally.controllerId().equals(target.controllerId()))
                                            .ifPresent(target -> {
                                                int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                                if (cur > 0) {
                                                    target.set(Attributes.BLOOD, cur - 1);
                                                    ally.set(Attributes.LIFE,
                                                            ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by another Methuselah to steal 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && !s.controllerId().equals(v.controllerId())
                                                && isReadyOrTorpor(v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && !v.isAnyContested()
                                        && !s.controllerId().equals(v.controllerId())
                                        && isReadyOrTorpor(v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(burnTorporVampireAction(
                        id + ":burn_torpor", "Gregory Winter: Burn Vampire in Torpor (+2 Life)", 2))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":decay")
                        .name("Gregory Winter: Unlock Phase Burn 1 Life")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlay(game, ally))
                                .ifPresent(ally -> burnAllyLife(game, ally, 1))));
    }

    /**
     * Builds {@code Grey Thorne} ({@code 100858}): Requires an Anarch, unique ghoul, 2 blood,
     * 2L/1S/1B; plays cards requiring basic Celerity {@code [cel]} or Potence {@code [pot]} as an
     * Anarch vampire ({@code [ANK 20180731-1]} {@code [ANK 20230417]}); during your unlock phase,
     * if Grey has only 1 life, any ready Anarch may burn 1 blood to add 1 life to him.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder greyThorne(String id) {
        String unlockHealId = id + ":unlock_heal";
        return CardBuilder.create(id)
                .name("Grey Thorne")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .sect(Sect.ANARCH)
                .life(2)
                .strength(1)
                .bleed(1)
                .unique()
                .bloodCost(2)
                .playDisciplineCardsAsVampire("cel,pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 2, 0, false, null, null, null, null);
                                    action.sourceCard().ifPresent(
                                            gt -> gt.set(Attributes.PLAY_AS_VAMPIRE_SECT, Sect.ANARCH.name()));
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":init_pav_sect")
                        .name("Grey Thorne: Initialize Play-As-Anarch Sect")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(gt -> gt.set(Attributes.PLAY_AS_VAMPIRE_SECT, Sect.ANARCH.name()))))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockHealId)
                        .name("Grey Thorne: Ready Anarch Burns 1 Blood to Add 1 Life")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> canUseGreyThorneUnlockHeal(
                                game, provider, subject, unlockHealId))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Anarch you control to burn 1 blood to add 1 life to Grey Thorne")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyAnarchsWithBlood(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveGreyThorneUnlockHeal(game, av, unlockHealId)));
    }

    private static boolean canUseGreyThorneUnlockHeal(
            Game game, View provider, View subject, String unlockHealId) {
        if (provider == null || subject == null
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, provider)
                || provider.optionalInteger(Attributes.LIFE, 0) != 1
                || provider.isUsedThisTurn(unlockHealId)) {
            return false;
        }
        // Only during Grey Thorne's controller's unlock phase.
        if (!provider.controllerId().equals(game.view().activePlayerId())) {
            return false;
        }
        return !readyAnarchsWithBlood(game, subject.id()).isEmpty();
    }

    private static List<UUID> readyAnarchsWithBlood(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && vampireOfSect(Sect.ANARCH).test(game, v)
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    private static void resolveGreyThorneUnlockHeal(Game game, GameActionView av, String unlockHealId) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View grey = av.provider().orElse(null);
        if (!canUseGreyThorneUnlockHeal(game, grey, ctrl, unlockHealId)) {
            return;
        }
        View anarch = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && vampireOfSect(Sect.ANARCH).test(game, v)
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .orElse(null);
        if (anarch == null) {
            return;
        }
        StandardGameActions.payBlood(anarch, 1);
        grey.set(Attributes.LIFE, grey.optionalInteger(Attributes.LIFE, 0) + 1);
        grey.markUsedThisTurn(unlockHealId);
        game.reconcile();
    }

    /**
     * Builds {@code Guardian Ghoul} ({@code 100867}): Tzimisce, ghoul, 1 pool, 1L/1S/0B;
     * if a location you control would be burned, you can burn Guardian Ghoul instead (invoked via
     * {@code ActionModifierReactionHelpers.burnPermanentToAshHeap} opening
     * {@code 100867:prevent_location_burn}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder guardianGhoul(String id) {
        return AllyCardHelpers.allyBase(id, "Guardian Ghoul", SUBTYPE_GHOUL, 1, 1, 0, false,
                        CLAN_TZIMISCE, 0, 1, vampireOfClan(Clan.TZIMISCE), readyWithPool(1))
                .gameAction(GameActionDefinitionBuilder.create(id + ":prevent_location_burn")
                        .name("Guardian Ghoul: Burn to Prevent Location Burn")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn Guardian Ghoul to prevent burning this location")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_BURN, "Burn Guardian Ghoul to prevent burning this location"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_DECLINE, "Decline (burn the location)")))
                                .build())
                        .evaluate(AllyShard1StubHelpersCtoG::resolveGuardianGhoulPreventBurn));
    }

    private static void resolveGuardianGhoulPreventBurn(Game game, GameActionView av) {
        View location = av.subject().orElse(null);
        View guardian = av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        String choice = av.optionalString(Attributes.OPTION).orElse(OPT_DECLINE).trim();
        if (OPT_BURN.equalsIgnoreCase(choice)
                && guardian != null
                && guardian.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !guardian.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, guardian)) {
            StandardGameActions.burnPermanentToAshHeap(game, guardian);
            game.reconcile();
            return;
        }
        if (location != null && location.isInPlay()) {
            location.set(Attributes.GUARDIAN_GHOUL_DECLINED, true);
            try {
                StandardGameActions.burnPermanentToAshHeap(game, location);
            } finally {
                location.set(Attributes.GUARDIAN_GHOUL_DECLINED, (String) null);
            }
            game.reconcile();
        }
    }

    private static GameActionDefinitionBuilder burnTorporVampireAction(String actionId, String name, int gainLife) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ally = action.actingMinion();
                            if (ally == null || !isActiveInPlay(game, ally)) {
                                return;
                            }
                            action.targetMinion()
                                    .filter(target -> isVampire().test(game, target)
                                            && !target.isAnyContested()
                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                    .ifPresent(target -> {
                                        StandardGameActions.burnPermanentToAshHeap(game, target);
                                        if (gainLife > 0 && ally.isInPlay()) {
                                            ally.set(Attributes.LIFE,
                                                    ally.optionalInteger(Attributes.LIFE, 0) + gainLife);
                                        }
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire in torpor to burn")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> isVampire().test(av.game(), v)
                                        && !v.isAnyContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                && !v.isAnyContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

    private static void burnAllyLife(Game game, View ally, int amount) {
        int remaining = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - amount);
        ally.set(Attributes.LIFE, remaining);
        if (remaining <= 0) {
            StandardGameActions.burnPermanentToAshHeap(game, ally);
        }
    }

    private static boolean isActiveInPlay(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, v);
    }

    private static boolean isReadyUnlockedOwnedBy(Game game, View provider, View subject) {
        return provider != null
                && subject != null
                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && provider.controllerId().equals(subject.id());
    }

    private static boolean isReadyOrTorpor(View v) {
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR;
    }

    private static boolean isEquipmentCard(Card c) {
        if (c == null) {
            return false;
        }
        String type = c.get(Card.TYPE);
        return type != null && type.contains("Equipment");
    }

    private static boolean isEquipmentOrLocationCard(Card c) {
        return c != null && (isEquipmentCard(c) || c.isLocation());
    }

    private static boolean isLocationView(View v) {
        return v.optionalCard().map(Card::isLocation).orElse(false);
    }

    private static boolean isMasterCard(View v) {
        return v.optionalCard()
                .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> c.isDisciplineMaster() || StandardGameActions.isDisciplineCard(v))
                .orElse(false);
    }

    private static boolean isAttachedToVampire(Game game, View card) {
        return card.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .map(host -> host.isInPlay() && !host.isAnyContested() && isVampire().test(game, host))
                .orElse(false);
    }

    private static boolean canVampireReceiveDisciplineCard(Game game, View vampire, View discCard) {
        Card card = discCard.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        Optional<String> granted = card.disciplineGranted()
                .or(() -> discCard.optionalString(Attributes.OPTION));
        if (granted.isPresent()) {
            return canReceiveDisciplineMaster(granted.get()).test(game, vampire);
        }
        for (String disc : Disciplines.ALL) {
            boolean grantsDisc = card.attributeEffects().stream().anyMatch(e -> disc.equals(e.attribute()));
            if (grantsDisc && !canReceiveDisciplineMaster(disc).test(game, vampire)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isRangedWeaponCard(Card c) {
        return c.weaponDefinition()
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED
                        || w.strike().allowedRanges().contains(CombatRange.LONG))
                .orElse(false);
    }

    private static boolean hasPreventableDamageForMinion(CombatView combat, UUID minionId) {
        return combat.pendingDamagePackets().stream()
                .anyMatch(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && !p.onlyEquipmentOrStrikePreventable()
                        && p.allowsPreventionByDisciplines(Set.of())
                        && minionId.equals(p.targetMinionId()));
    }

    private static UUID otherControlledCombatantId(CombatView combat, UUID ctrlId, UUID selfId) {
        UUID combatantId = combat.combatantForPlayer(ctrlId);
        if (combatantId == null || combatantId.equals(selfId)) {
            return null;
        }
        return combatantId;
    }

    private static List<View> parseDistinctAshHeapCards(Game game, UUID ownerId, String csv, UUID excludedId) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        Set<UUID> seen = new LinkedHashSet<>();
        List<View> cards = new ArrayList<>();
        for (String token : csv.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            UUID uid;
            try {
                uid = UUID.fromString(trimmed);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            if (uid.equals(excludedId) || !seen.add(uid) || !game.hasView(uid)) {
                continue;
            }
            View card = game.getView(uid);
            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                    && ownerId.equals(card.ownerId())) {
                cards.add(card);
            }
        }
        return cards;
    }
}
