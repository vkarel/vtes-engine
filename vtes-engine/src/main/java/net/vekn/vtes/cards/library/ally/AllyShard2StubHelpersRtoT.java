package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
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
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.atCombatRange;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMaxCapacity;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notAnyContested;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Ally Shard 2 registrations for cards {@code 101537} ({@code Rafastio Ghoul}) through
 * {@code 102065} ({@code Underbridge Stray}), covering all 27 cards in Slices 1 and 2 of the
 * R–U alphabetical range.
 */
public final class AllyShard2StubHelpersRtoT {

    private static final String CLAN_AKUNANSE = "Akunanse";
    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_BRUJAH_ANTITRIBU = "Brujah antitribu";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_GARGOYLE = "Gargoyle";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_HECATA = "Hecata";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";

    private static final String SUBTYPE_ANIMAL = "Animal";
    private static final String SUBTYPE_CHANGELING = "Changeling";
    private static final String SUBTYPE_DEMON = "Demon";
    private static final String SUBTYPE_GARGOYLE_CREATURE = "Gargoyle creature";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_GOVERNMENT = "Government";
    private static final String SUBTYPE_MAGE = "Mage";
    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_MUMMY = "Mummy";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";
    private static final String SUBTYPE_WRAITH = "Wraith";
    private static final String SUBTYPE_ZOMBIE = "Zombie";

    private static final String CARD_BOMB = "100233";
    private static final String CARD_VIAL_OF_ZAPATHASURA = "102391";
    private static final String COMBAT_CARD_TYPE = "Combat";

    private static final String REPO_MAN_PENDING_VEHICLE = "repoManPendingVehicle";
    private static final String ROTTING_ENTER_TRIGGERED = "rottingBehemothEnterTriggered";
    private static final String SAMUEL_STEAL_CHOICE = "samuelHaightStealChoice";
    private static final String SATYR_ENTER_TRIGGERED = "satyrEnterTriggered";

    private static final String OPTION_STEALTH = "STEALTH";
    private static final String OPTION_INTERCEPT = "INTERCEPT";
    private static final String OPTION_BLEED = "BLEED";

    private AllyShard2StubHelpersRtoT() {
    }

    /**
     * Registers all 27 Ally cards from {@code Rafastio Ghoul} ({@code 101537}) through
     * {@code Underbridge Stray} ({@code 102065}) into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card ID, must not be null
     */
    public static void registerRtoT(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, rafastioGhoul("101537"));
        add(cards, reanimatedCorpse("101563"));
        add(cards, remnantOfTheEndlessStorm("101600"));
        add(cards, renegadeGarou("101602"));
        add(cards, repoMan("101605"));
        add(cards, rockCat("101645"));
        add(cards, romGypsy("101650"));
        add(cards, ronZertnert("102389"));
        add(cards, rottingBehemoth("102304"));
        add(cards, saatetTa("101665"));
        add(cards, samuelHaight("101675"));
        add(cards, scapelliMechanic("101687"));
        add(cards, screamer("102292"));
        add(cards, shadowCourtSatyr("101737"));
        add(cards, shamblingHordes("101751"));
        add(cards, theSlashers("101799"));
        add(cards, spectralServitor("102296"));
        add(cards, succubus("101892"));
        add(cards, survivalist("101910"));
        add(cards, talaqTheImmortal("101930"));
        add(cards, taraTheHollowOne("101937"));
        add(cards, terrorists("101961"));
        add(cards, thadiusZho("101963"));
        add(cards, tunnelRunner("102047"));
        add(cards, tutuTheDoublyEvilOne("102048"));
        add(cards, tyeCooper("102053"));
        add(cards, underbridgeStray("102065"));
    }

    /**
     * Builds {@code Rafastio Ghoul} ({@code 101537}): Ghoul, 3 pool, 2L/1S/1B; can play cards
     * requiring basic Blood Sorcery {@code [tha]} as a 3-capacity vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rafastioGhoul(String id) {
        return AllyCardHelpers.allyBase(id, "Rafastio Ghoul", SUBTYPE_GHOUL, 2, 1, 1,
                        false, null, 0, 3, isMinion(), readyWithPool(3))
                .playDisciplineCardsAsVampire("tha", 3);
    }

    /**
     * Builds {@code Reanimated Corpse} ({@code 101563}): Zombie, {@code [thn]}, X blood, 2L/2S/2B;
     * enters play with X pathos counters ({@code [THN]}: X + 2; non-recruit enter-play gets 0 and
     * is immediately removed from the game per {@code [LSJ 20071015]} {@code [ANK 20170309-2]});
     * mandatory unlock-phase burn 1 pathos counter (remove from game at 0); can play combat cards
     * requiring basic Fortitude {@code [for]} as a vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reanimatedCorpse(String id) {
        String unlockBurnId = id + ":unlock_burn_pathos";
        return CardBuilder.create(id)
                .name("Reanimated Corpse")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_ZOMBIE)
                .life(2)
                .strength(2)
                .bleed(2)
                .disciplines("thn")
                .bloodCost("X")
                .playCombatDisciplineCardsAsVampire("for", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> Math.max(
                                        0, action.optionalInteger(Attributes.AMOUNT, 0)))
                                .resolveAction((game, action) -> {
                                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                                    action.sourceCard().ifPresent(
                                            corpse -> corpse.set(Attributes.REANIMATED_CORPSE_PATHOS, x));
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, x, 0, false,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                }))
                        .argument(StandardGameActions.variableBloodCostArgument(Attributes.AMOUNT, 0))
                        .assignable(vampireWith("thn"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> Math.max(
                                        0, action.optionalInteger(Attributes.AMOUNT, 0)))
                                .resolveAction((game, action) -> {
                                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                                    action.sourceCard().ifPresent(
                                            corpse -> corpse.set(Attributes.REANIMATED_CORPSE_PATHOS, x + 2));
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, x, 0, false,
                                            null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                }))
                        .argument(StandardGameActions.variableBloodCostArgument(Attributes.AMOUNT, 0))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play")
                        .name("Reanimated Corpse: Initialize Pathos on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(corpse -> isActiveUncontestedAlly(game, corpse))
                                .ifPresent(corpse -> {
                                    if (corpse.optionalEntityString(Attributes.REANIMATED_CORPSE_PATHOS).isEmpty()) {
                                        corpse.set(Attributes.REANIMATED_CORPSE_PATHOS, 0);
                                    }
                                    if (corpse.optionalInteger(Attributes.REANIMATED_CORPSE_PATHOS, 0) <= 0) {
                                        corpse.moveTo(Region.REMOVED);
                                        game.reconcile();
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Reanimated Corpse: Clear Pathos on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(corpse -> corpse.set(Attributes.REANIMATED_CORPSE_PATHOS, (String) null))))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockBurnId)
                        .name("Reanimated Corpse: Burn 1 Pathos Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockBurnId)
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(corpse -> {
                            if (corpse.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || corpse.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, corpse)
                                    || corpse.isUsedThisTurn(unlockBurnId)) {
                                return;
                            }
                            corpse.markUsedThisTurn(unlockBurnId);
                            int remaining = Math.max(
                                    0, corpse.optionalInteger(Attributes.REANIMATED_CORPSE_PATHOS, 0) - 1);
                            corpse.set(Attributes.REANIMATED_CORPSE_PATHOS, remaining);
                            if (remaining <= 0) {
                                corpse.moveTo(Region.REMOVED);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Remnant of the Endless Storm} ({@code 101600}): Unique werewolf, Magaji,
     * 6 pool, 5L/1S/0B; +1 strength per life; D enter combat with any minion; incoming damage cap
     * {@code <= 2} per effect (wired in {@code CombatStateSupport}); mandatory unlock-phase heal
     * +1 life when at 4 or fewer life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder remnantOfTheEndlessStorm(String id) {
        return AllyCardHelpers.allyBase(id, "Remnant of the Endless Storm", SUBTYPE_WEREWOLF, 5, 1, 0,
                        true, null, 0, 6, vampireWithTitle(Title.MAGAJI), readyWithPool(6))
                .attributeEffect(strengthPerLifeEffect("Remnant of the Endless Storm"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .providedGameAction(StandardCardFollowUpActions.allyUnlockPhaseHealAction(
                        id, "Remnant of the Endless Storm", 4, 1));
    }

    /**
     * Builds {@code Renegade Garou} ({@code 101602}): Gangrel, werewolf, 5 pool, 3L/2S/0B;
     * mandatory limited additional strike each round (wired in {@code CombatView}); 1 optional
     * maneuver each combat; +1 stealth D action to enter combat with another Methuselah's minion;
     * mandatory unlock-phase heal +1 life when at 2 or fewer life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder renegadeGarou(String id) {
        return AllyCardHelpers.allyBase(id, "Renegade Garou", SUBTYPE_WEREWOLF, 3, 2, 0,
                        false, CLAN_GANGREL, 0, 5, vampireOfClan(Clan.GANGREL), readyWithPool(5))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 1, false))
                .providedGameAction(StandardCardFollowUpActions.allyUnlockPhaseHealAction(
                        id, "Renegade Garou", 2, 1));
    }

    /**
     * Builds {@code Repo Man} ({@code 101605}): Unique ghoul, 1 blood, 1L/0S/0B; unlocks recruiting
     * vampire at end of turn; +2 stealth undirected action retrieving the first vehicle from the
     * top of controller's library and mandatorily equipping it on an eligible ready controlled
     * minion (or burning it without cost if none qualify), shuffling afterward
     * ({@code [RTR 19941109]} {@code [RTR 20010711]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder repoMan(String id) {
        String findVehicleId = id + ":find_vehicle";
        String chooseRecipientId = id + ":choose_recipient";
        return CardBuilder.create(id)
                .name("Repo Man")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(1)
                .strength(0)
                .bleed(0)
                .unique()
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 1, 0, false, null, null, null, null);
                                    View actor = action.actingMinion();
                                    if (actor != null) {
                                        actor.set(Attributes.REPO_MAN_EOT_UNLOCK, true);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(findVehicleId)
                        .name("Repo Man: Retrieve First Vehicle from Library (+2 Stealth)")
                        .action(ActionDefinition.builder(findVehicleId)
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) ->
                                        resolveRepoManFindVehicle(game, action, chooseRecipientId)))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(chooseRecipientId)
                        .name("Repo Man: Choose Recipient for Vehicle")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion you control to equip with the retrieved vehicle")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 1)
                                .candidates(av -> {
                                    PlayerView ctrl = av.controller() instanceof PlayerView p ? p : null;
                                    View repoManView = av.subject().orElse(null);
                                    if (ctrl == null || repoManView == null) {
                                        return List.of();
                                    }
                                    CardView vehicle = repoManView.optionalId(REPO_MAN_PENDING_VEHICLE)
                                            .filter(av.game()::hasView)
                                            .map(vid -> av.game().getView(vid, CardView.class))
                                            .orElse(null);
                                    return vehicle == null
                                            ? List.of()
                                            : eligibleRepoManRecipients(av.game(), ctrl, vehicle);
                                })
                                .build())
                        .evaluate(AllyShard2StubHelpersRtoT::resolveRepoManChooseRecipient));
    }

    private static void resolveRepoManFindVehicle(Game game, ActionView action, String chooseRecipientId) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        PlayerView player = action.actingPlayer();
        View repoMan = action.actingMinion();
        if (player == null || !isActiveUncontestedAlly(game, repoMan)) {
            return;
        }
        CardView foundVehicle = null;
        for (CardView cv : player.library()) {
            if (cv.optionalCard().map(Card::isVehicle).orElse(false)) {
                foundVehicle = cv;
                break;
            }
        }
        if (foundVehicle == null) {
            shufflePlayerLibrary(player);
            game.reconcile();
            return;
        }
        List<UUID> recipients = eligibleRepoManRecipients(game, player, foundVehicle);
        if (recipients.isEmpty()) {
            foundVehicle.moveTo(Region.ASH_HEAP);
            shufflePlayerLibrary(player);
            game.reconcile();
            return;
        }
        repoMan.set(REPO_MAN_PENDING_VEHICLE, foundVehicle.id());
        StandardGameActions.openFollowUpPrompt(game, chooseRecipientId, player.id(), repoMan.id(), action.id());
    }

    private static void resolveRepoManChooseRecipient(Game game, GameActionView av) {
        PlayerView player = game.view().player(av.controllerId());
        View repoMan = av.subject().orElse(null);
        CardView vehicle = repoMan == null ? null : repoMan.optionalId(REPO_MAN_PENDING_VEHICLE)
                .filter(game::hasView)
                .map(vid -> game.getView(vid, CardView.class))
                .orElse(null);
        if (repoMan != null) {
            repoMan.set(REPO_MAN_PENDING_VEHICLE, (UUID) null);
        }
        if (player != null && vehicle != null && vehicle.region() == Region.LIBRARY) {
            View recipient = av.optionalId(Attributes.TARGET_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(m -> isEligibleRepoManRecipient(game, player, vehicle, m))
                    .orElse(null);
            if (recipient != null) {
                Card card = vehicle.card();
                CardCostCalculator.EffectiveCost eff = computeEquipEffectiveCost(game, card, vehicle, recipient, player);
                if (eff.bloodCost() > 0) {
                    StandardGameActions.payBlood(recipient, eff.bloodCost());
                }
                if (eff.poolCost() > 0) {
                    StandardGameActions.payPool(game, player, eff.poolCost());
                    GameEventHandler.enqueueCheckGameState(game);
                }
                if (eff.convictionCost() > 0) {
                    StandardGameActions.payConviction(recipient, eff.convictionCost());
                }
                vehicle.moveTo(Region.IN_PLAY);
                recipient.attachView(vehicle);
                StandardCardFollowUpActions.applyPreContestEquipEffects(game, player, vehicle);
                game.checkContest(vehicle);
                game.view().appendActionLogDetail(
                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                        "equipped " + card.name() + " from library");
            } else {
                vehicle.moveTo(Region.ASH_HEAP);
            }
            shufflePlayerLibrary(player);
        }
        game.reconcile();
        completeParentFollowUp(game, av);
    }

    private static List<UUID> eligibleRepoManRecipients(Game game, PlayerView player, CardView vehicle) {
        return game.views()
                .filter(v -> isEligibleRepoManRecipient(game, player, vehicle, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleRepoManRecipient(Game game, PlayerView player, CardView vehicle, View minion) {
        if (game == null || player == null || vehicle == null || minion == null
                || !minion.isInPlay()
                || minion.isAnyContested()
                || minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !player.id().equals(minion.controllerId())
                || !isMinion().test(game, minion)
                || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, vehicle, minion)) {
            return false;
        }
        Card card = vehicle.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        List<GameActionDefinition> equipDefs = equipActionDefinitions(game, card);
        boolean meetsRequirements = equipDefs.isEmpty()
                || equipDefs.stream().anyMatch(def -> def.isAssignable(game, minion));
        if (!meetsRequirements) {
            return false;
        }
        CardCostCalculator.EffectiveCost eff = computeEquipEffectiveCost(game, card, vehicle, minion, player);
        boolean canPayBlood = eff.bloodCost() <= 0
                || minion.optionalInteger(Attributes.BLOOD, 0) >= eff.bloodCost();
        boolean canPayPool = eff.poolCost() <= 0 || player.pool() >= eff.poolCost();
        boolean canPayConviction = eff.convictionCost() <= 0
                || minion.optionalInteger(Attributes.CONVICTION, 0) >= eff.convictionCost();
        return canPayBlood && canPayPool && canPayConviction;
    }

    /**
     * Builds {@code Rock Cat} ({@code 101645}): Gargoyle, Gargoyle creature, 4 pool, 4L/3S/0B;
     * D enter combat with any ready minion; opposing vampires with capacity 3 or less cannot strike
     * in round 1 ({@code [LSJ 20001126]}); 1 optional press each combat; can play cards requiring
     * basic Potence {@code [pot]} as a 3-capacity vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rockCat(String id) {
        return AllyCardHelpers.allyBase(id, "Rock Cat", SUBTYPE_GARGOYLE_CREATURE, 4, 3, 0,
                        false, CLAN_GARGOYLE, 0, 4, vampireOfClan(Clan.GARGOYLE), readyWithPool(4))
                .playDisciplineCardsAsVampire("pot", 3)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (combat == null || combat.round() != 1
                                    || candidate == null || candidate.kind() == StrikeKind.NONE) {
                                return Optional.empty();
                            }
                            UUID rockCatId = eff.subjectId().orElse(null);
                            if (rockCatId == null || rockCatId.equals(striker.id()) || !game.hasView(rockCatId)) {
                                return Optional.empty();
                            }
                            View rockCat = game.getView(rockCatId);
                            if (!isActiveUncontestedAlly(game, rockCat)) {
                                return Optional.empty();
                            }
                            if (isVampire().test(game, striker) && hasMaxCapacity(3).test(game, striker)) {
                                return Optional.of(
                                        "Opposing vampires with capacity 3 or less cannot strike Rock Cat in round 1");
                            }
                            return Optional.empty();
                        }))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true));
    }

    /**
     * Builds {@code Rom Gypsy} ({@code 101650}): Ravnos, banned, mortal, 3 pool, 2L/0S/0B;
     * 1R strike; 1 optional maneuver each combat; lock to give a Ravnos you control +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder romGypsy(String id) {
        return AllyCardHelpers.allyBase(id, "Rom Gypsy", SUBTYPE_MORTAL, 2, 0, 0, false, CLAN_RAVNOS, 0, 3,
                        vampireOfClan(Clan.RAVNOS), readyWithPool(3))
                .banned()
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Rom Gypsy: Lock for Ravnos +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Rom Gypsy"))
                        .inPlayProvidedAbility()
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(vampireOfClan(Clan.RAVNOS), isActingMinion()))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Ron Zertnert, S.A.D. Agent} ({@code 102389}): Unique mortal, Government,
     * 2 pool, 2L/1S/1B; 1R strike; prevent 1 damage each combat; lock during press step while
     * another controlled minion is in combat to inflict 1 unpreventable damage on the opposing
     * minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ronZertnert(String id) {
        String pressDamageId = id + ":press_damage";
        return AllyCardHelpers.allyBase(id, "Ron Zertnert, S.A.D. Agent", SUBTYPE_MORTAL, 2, 1, 1,
                        true, null, 0, 2, isMinion(), readyWithPool(2))
                .subtype(SUBTYPE_GOVERNMENT)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(StrikeDefinition.builder(id + ":strike", StrikeKind.SPECIAL)
                                .allowedRanges(AllyCardHelpers.BOTH_RANGES)
                                .fixedDamage(1)
                                .damageType(DamageType.NORMAL)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                            .sourceKind(DamageSourceKind.MINION)
                                            .sourceEntityId(striker.id())
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                })
                                .build())
                        .preventionSpec(DamagePreventionSpec.builder(id + ":prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(pressDamageId)
                        .name("Ron Zertnert: Lock During Press Step for 1 Unpreventable Damage")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inCombatStep(CombatStep.PRESS),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && player.id().equals(provider.controllerId())
                                && !ronZertnertTargetCandidates(game, provider, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose which opposing combatant takes 1 unpreventable damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> ronZertnertTargetCandidates(
                                        av.game(), av.provider().orElse(null), av.controllerId()))
                                .build()
                                .when(av -> ronZertnertTargetCandidates(
                                        av.game(), av.provider().orElse(null), av.controllerId()).size() > 1))
                        .evaluate((game, av) -> av.provider().ifPresent(ron -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveUncontestedAlly(game, ron)
                                    || ron.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || ron.optionalBoolean(Attributes.LOCKED, false)
                                    || !ctrlId.equals(ron.controllerId())) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.PRESS) {
                                return;
                            }
                            List<UUID> targets = ronZertnertTargetCandidates(game, ron, ctrlId);
                            if (targets.isEmpty()) {
                                return;
                            }
                            UUID chosen = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(targets::contains)
                                    .orElse(targets.getFirst());
                            ron.set(Attributes.LOCKED, true);
                            combat.applyPressStepUnpreventableDamage(chosen, 1);
                            game.reconcile();
                        })));
    }

    private static List<UUID> ronZertnertTargetCandidates(Game game, View ron, UUID controllerId) {
        if (game == null || ron == null || controllerId == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.isCombatant(ron.id())) {
            return List.of();
        }
        View acting = combat.actingMinion();
        View defending = combat.defendingMinion();
        if (acting == null || defending == null) {
            return List.of();
        }
        boolean controlsActing = controllerId.equals(acting.controllerId());
        boolean controlsDefending = controllerId.equals(defending.controllerId());
        if (controlsActing && controlsDefending) {
            return List.of(acting.id(), defending.id());
        }
        if (controlsActing) {
            return List.of(defending.id());
        }
        if (controlsDefending) {
            return List.of(acting.id());
        }
        return List.of();
    }

    /**
     * Builds {@code Rotting Behemoth} ({@code 102304}): Hecata, zombie, {@code [obl]}, 3 blood,
     * 6L/3S/0B; cannot gain life; enter-play ash-heap minion RFG sacrifice ({@code [ANK 20170309-2]});
     * D enter combat with any minion costing 1 life; {@code [OBL]} round-1 press step burn 1 life
     * for 1 press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rottingBehemoth(String id) {
        return CardBuilder.create(id)
                .name("Rotting Behemoth")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_ZOMBIE)
                .life(6)
                .strength(3)
                .bleed(0)
                .cannotGainLife()
                .clan(CLAN_HECATA)
                .disciplines("obl")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 3, 0, false,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                }))
                        .assignable(allOf(vampireWith("obl"), hasClan(Clan.HECATA)))
                        .usable(readyWithBlood(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 3, 0, false,
                                            null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                }))
                        .assignable(allOf(vampireWithSuperior("obl"), hasClan(Clan.HECATA)))
                        .usable(readyWithBlood(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 1, 0, true))
                .gameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Rotting Behemoth: Burn 1 Life for 1 Press")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                isCombatant(),
                                inCombatStep(CombatStep.PRESS),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> {
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    return combat != null
                                            && combat.round() == 1
                                            && subject.optionalInteger(Attributes.LIFE, 0) >= 1;
                                }))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.id().equals(subject.id())
                                && isActiveUncontestedAlly(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                        provider.effectLevel().orElse("")))
                        .evaluate((game, av) -> av.subject().ifPresent(behemoth -> {
                            int life = behemoth.optionalInteger(Attributes.LIFE, 0);
                            if (life <= 0) {
                                return;
                            }
                            if (life > 1) {
                                behemoth.set(Attributes.LIFE, life - 1);
                            } else {
                                behemoth.set(Attributes.LIFE, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, behemoth);
                            }
                        })))
                .trigger(rottingOrHordesEnterPlayTrigger(id, "Rotting Behemoth"))
                .trigger(clearFlagOnLeavePlayTrigger(id, "Rotting Behemoth", ROTTING_ENTER_TRIGGERED));
    }

    /**
     * Builds {@code Saatet-ta} ({@code 101665}): Ministry, unique mummy, 2 pool, 2L/2S/1B;
     * during an action, lock to give a Ministry you control +1 stealth, +1 intercept, or +1 bleed;
     * if burned, shuffle into owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder saatetTa(String id) {
        String grantId = id + ":grant_bonus";
        return AllyCardHelpers.allyBase(id, "Saatet-ta", SUBTYPE_MUMMY, 2, 2, 1,
                        true, CLAN_MINISTRY, 0, 2, vampireOfClan(Clan.MINISTRY), readyWithPool(2))
                .providedGameAction(GameActionDefinitionBuilder.create(grantId)
                        .name("Saatet-ta: Lock for Ministry +1 Stealth, +1 Intercept, or +1 Bleed")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && player.id().equals(provider.controllerId())
                                && !saatetTaBonusOptions(game, player).isEmpty())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to grant +1 stealth, +1 intercept, or +1 bleed")
                                .options(av -> av.controller() instanceof PlayerView player
                                        ? saatetTaBonusOptions(av.game(), player)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(saatet -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || !isActiveUncontestedAlly(game, saatet)
                                    || saatet.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || saatet.optionalBoolean(Attributes.LOCKED, false)
                                    || !player.id().equals(saatet.controllerId())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            String chosen = av.optionalString(Attributes.OPTION).orElse("");
                            boolean valid = saatetTaBonusOptions(game, player).stream()
                                    .anyMatch(item -> item.value().equals(chosen));
                            if (!valid) {
                                return;
                            }
                            saatet.set(Attributes.LOCKED, true);
                            switch (chosen) {
                                case OPTION_STEALTH -> action.set(
                                        Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                case OPTION_INTERCEPT -> action.set(
                                        Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                case OPTION_BLEED -> action.set(
                                        Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                default -> {
                                    return;
                                }
                            }
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            game.reconcile();
                        })))
                .trigger(shuffleIntoOwnerLibraryOnBurnTrigger(id, "Saatet-ta"));
    }

    private static List<ArgumentPromptSpec.OptionItem> saatetTaBonusOptions(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return List.of();
        }
        List<ArgumentPromptSpec.OptionItem> options = new ArrayList<>();
        View actor = action.actingMinion();
        boolean actorControlledMinistry = isControlledMinistry(game, player.id(), actor);
        if (action.state() == ActionState.BLOCK_ATTEMPT && action.blockingMinionId().isPresent()) {
            if (actorControlledMinistry && action.intercept() >= action.stealth()) {
                options.add(new ArgumentPromptSpec.OptionItem(OPTION_STEALTH, "+1 Stealth"));
            }
            View blocker = action.blockingMinion().orElse(null);
            if (isControlledMinistry(game, player.id(), blocker) && action.stealth() > action.intercept()) {
                options.add(new ArgumentPromptSpec.OptionItem(OPTION_INTERCEPT, "+1 Intercept"));
            }
        }
        if (action.actionKind() == ActionKind.BLEED
                && actorControlledMinistry
                && isPreResolutionBleedState(action.state())) {
            options.add(new ArgumentPromptSpec.OptionItem(OPTION_BLEED, "+1 Bleed"));
        }
        return options;
    }

    private static boolean isControlledMinistry(Game game, UUID playerId, View minion) {
        return minion != null
                && minion.isInPlay()
                && !minion.isAnyContested()
                && playerId.equals(minion.controllerId())
                && hasClan(Clan.MINISTRY).test(game, minion);
    }

    private static boolean isPreResolutionBleedState(ActionState state) {
        return state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

    /**
     * Builds {@code Samuel Haight} ({@code 101675}): Unique werewolf, 5 pool, 4L/3S/0B;
     * once each action burn 1 life for +1 bleed; close-range strike to steal equipment
     * ({@code [RTR 19980928]}); play cards requiring basic {@code [cel]} or {@code [tha]} as a
     * vampire (single-discipline limit {@code [LSJ 20011217]}); +1 stealth political referendum
     * available to any ready vampire to make Samuel Red List; mandatory unlock-phase heal +1 life
     * when at 3 or fewer life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder samuelHaight(String id) {
        String bleedBoostId = id + ":bleed_boost";
        String stealStrikeId = id + ":steal_equip";
        String chooseStealId = id + ":choose_steal_equip";
        String redListActionId = id + ":red_list_referendum";
        String redListRefId = id + ":red_list_ref";

        StrikeDefinition stealStrike = StrikeDefinition.builder(stealStrikeId, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID chosenId = striker.optionalId(SAMUEL_STEAL_CHOICE).orElse(null);
                    striker.set(SAMUEL_STEAL_CHOICE, (String) null);
                    if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    List<View> eligible = eligibleSamuelStealableEquipment(game, striker, opp);
                    Optional<View> itemOpt = chosenId != null
                            ? eligible.stream().filter(e -> chosenId.equals(e.id())).findFirst()
                                    .or(() -> eligible.stream().findFirst())
                            : eligible.stream().findFirst();
                    itemOpt.ifPresent(eq -> {
                        LibraryCardSupport.transferEquipmentOrRetainer(game, eq, striker, false);
                        eq.set(Attributes.STOLEN_EQUIPMENT_ROUND, combat.id() + ":" + combat.round());
                        game.reconcile();
                    });
                })
                .build();

        return AllyCardHelpers.allyBase(id, "Samuel Haight", SUBTYPE_WEREWOLF, 4, 3, 0,
                        true, null, 0, 5, isMinion(), readyWithPool(5))
                .playSingleDisciplineCardsAsVampire("cel,tha", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(stealStrike)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            String defId = candidate == null ? null : candidate.strikeDefinitionId();
                            boolean isStealCandidate = stealStrikeId.equals(defId)
                                    || (id + ":combat").equals(defId)
                                    || (id + ":choose_steal_eff").equals(defId);
                            if (combat == null || striker == null || !isStealCandidate
                                    || !eff.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.empty();
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)
                                    || eligibleSamuelStealableEquipment(game, striker, game.getView(oppId)).isEmpty()) {
                                return Optional.of(
                                        "Samuel Haight cannot steal equipment when opposing minion has no stealable equipment");
                            }
                            return Optional.empty();
                        }))
                .gameAction(GameActionDefinitionBuilder.create(bleedBoostId)
                        .name("Samuel Haight: Burn 1 Life for +1 Bleed")
                        .use()
                        .inPlayProvidedAbility()
                        .assignable(isAlly())
                        .usable(allOf(
                                isAlly(),
                                isActingMinion(),
                                hasActiveAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED),
                                (game, subject) -> subject.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentAction()
                                                .filter(a -> a.actionKind() == ActionKind.BLEED
                                                        && !a.isUsedInAction(bleedBoostId))
                                                .isPresent()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(samuel -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || !isActiveUncontestedAlly(game, samuel)
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.isUsedInAction(bleedBoostId)) {
                                return;
                            }
                            int life = samuel.optionalInteger(Attributes.LIFE, 0);
                            if (life < 1) {
                                return;
                            }
                            action.markUsedInAction(bleedBoostId);
                            int rem = life - 1;
                            samuel.set(Attributes.LIFE, rem);
                            if (rem <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, samuel);
                                action.failFromEffect();
                            } else {
                                action.set(
                                        Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            }
                            game.reconcile();
                        })))
                .gameAction(GameActionDefinitionBuilder.create(chooseStealId)
                        .name("Samuel Haight: Choose Equipment to Steal (Close Range Strike)")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":choose_steal_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(stealStrike))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment on the opposing minion to steal")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(samuel -> {
                                    CombatView combat = av.game().view().currentCombat().orElse(null);
                                    if (combat == null || !combat.isCombatant(samuel.id())) {
                                        return List.<UUID>of();
                                    }
                                    UUID oppId = combat.opposingMinionId(samuel.id());
                                    if (oppId == null || !av.game().hasView(oppId)) {
                                        return List.<UUID>of();
                                    }
                                    return eligibleSamuelStealableEquipment(av.game(), samuel, av.game().getView(oppId))
                                            .stream()
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                isReady(),
                                isCombatant(),
                                hasCombatImpulse(),
                                inCombatStep(CombatStep.CHOOSE_STRIKES),
                                atCombatRange(CombatRange.CLOSE),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> {
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || !combat.isCombatant(subject.id())) {
                                        return false;
                                    }
                                    UUID oppId = combat.opposingMinionId(subject.id());
                                    return oppId != null && game.hasView(oppId)
                                            && !eligibleSamuelStealableEquipment(game, subject, game.getView(oppId))
                                                    .isEmpty();
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(samuel ->
                                av.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(eqId -> samuel.set(SAMUEL_STEAL_CHOICE, eqId)))))
                .providedGameAction(GameActionDefinitionBuilder.create(redListActionId)
                        .name("Call Referendum to Make Samuel Haight Red List (+1 Stealth Political)")
                        .action(ActionDefinition.builder(redListActionId)
                                .political()
                                .baseStealth(1)
                                .directed(false))
                        .political(ReferendumDefinition.builder(redListRefId)
                                .resolvePassed((game, ref) -> {
                                    game.views()
                                            .filter(v -> v.isInPlay()
                                                    && !v.isAnyContested()
                                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .toList()
                                            .forEach(samuel -> {
                                                samuel.set(Card.RED_LIST, "true");
                                                samuel.syncProvidedGameActions();
                                            });
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                notAnyContested()))
                        .usable((game, provider, subject) -> isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !isRedList().test(game, provider)))
                .providedGameAction(StandardCardFollowUpActions.allyUnlockPhaseHealAction(
                        id, "Samuel Haight", 3, 1));
    }

    private static List<View> eligibleSamuelStealableEquipment(Game game, View samuel, View opp) {
        if (game == null || samuel == null || opp == null) {
            return List.of();
        }
        return opp.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && att.optionalCard()
                                .map(c -> LibraryCardSupport.hasCardType(c, LibraryCardSupport.EQUIPMENT_TYPE)
                                        && !c.isLocation()
                                        && !CARD_VIAL_OF_ZAPATHASURA.equals(c.id()))
                                .orElse(false)
                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, att, samuel))
                .toList();
    }

    /**
     * Builds {@code Scapelli, The Family "Mechanic"} ({@code 101687}): Giovanni, unique mortal,
     * 3 pool, 3L/0S/1B; 2R strike; once each combat press to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scapelliMechanic(String id) {
        return AllyCardHelpers.allyBase(id, "Scapelli, The Family \"Mechanic\"", SUBTYPE_MORTAL, 3, 0, 1,
                        true, CLAN_GIOVANNI, 0, 3, vampireOfClan(Clan.GIOVANNI), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, PressDirection.CONTINUE));
    }

    /**
     * Builds {@code Screamer} ({@code 102292}): Hecata, wraith, 1 pool, 1L/1S/1B; burn to give a
     * minion controlled by your predator or prey -1 stealth; burn as an action directed at another
     * ally you control is announced to have it fail ({@code [ANK 20190425]} {@code [LSJ 20081105]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder screamer(String id) {
        return AllyCardHelpers.allyBase(id, "Screamer", SUBTYPE_WRAITH, 1, 1, 1,
                        false, CLAN_HECATA, 0, 1, vampireOfClan(Clan.HECATA), readyWithPool(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":minus_stealth")
                        .name("Screamer: Burn for -1 Stealth")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT)))
                        .usable((game, provider, subject) -> {
                            if (!isActiveUncontestedAlly(game, provider)
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !(subject instanceof PlayerView ctrl)
                                    || !ctrl.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return false;
                            }
                            UUID actingPlayerId = action.actingPlayerId();
                            return ctrl.optionalId(Attributes.PREDATOR).map(actingPlayerId::equals).orElse(false)
                                    || ctrl.optionalId(Attributes.PREY).map(actingPlayerId::equals).orElse(false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(screamer -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !isActiveUncontestedAlly(game, screamer)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, screamer);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - 1);
                            action.resetBlockAttemptPasses();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Screamer: Burn to Fail Action Directed at Your Ally")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))
                        .usable((game, provider, subject) -> {
                            if (!isActiveUncontestedAlly(game, provider)
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return targetsAnotherControlledAlly(game, action, provider, subject.id());
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(screamer -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !isActiveUncontestedAlly(game, screamer)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, screamer);
                            action.failFromEffect();
                            game.reconcile();
                        })));
    }

    private static boolean targetsAnotherControlledAlly(Game game, ActionView action, View screamer, UUID ctrlId) {
        if (action == null || !action.isDirected() || screamer == null || ctrlId == null) {
            return false;
        }
        if (action.targetMinion().filter(t -> isOtherControlledAlly(game, t, screamer, ctrlId)).isPresent()) {
            return true;
        }
        return action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(t -> isOtherControlledAlly(game, t, screamer, ctrlId))
                .isPresent();
    }

    private static boolean isOtherControlledAlly(Game game, View target, View screamer, UUID ctrlId) {
        return target != null
                && !target.id().equals(screamer.id())
                && target.isInPlay()
                && isAlly().test(game, target)
                && ctrlId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    /**
     * Builds {@code Shadow Court Satyr} ({@code 101737}): Gangrel antitribu, changeling, 3 pool,
     * 3L/1S/1B; on entering play, optionally store a combat card from hand on him (not in play per
     * {@code [ANK 20190629]}); once each combat he may play that card as if from hand as a vampire
     * (wired in {@code GameActionView}, {@code CardRequirements}, and
     * {@code StandardCardFollowUpActions}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowCourtSatyr(String id) {
        String storeCombatId = id + ":store_combat";
        return CardBuilder.create(id)
                .name("Shadow Court Satyr")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_CHANGELING)
                .life(3)
                .strength(1)
                .bleed(1)
                .clan(CLAN_GANGREL_ANTITRIBU)
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 0, 3, false, null, null, null, null);
                                }))
                        .assignable(vampireOfClan(Clan.GANGREL_ANTITRIBU))
                        .usable(readyWithPool(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(storeCombatId)
                        .name("Shadow Court Satyr: Store Combat Card from Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a combat card from your hand to put on Shadow Court Satyr")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> satyrHandCombatCardIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate(AllyShard2StubHelpersRtoT::resolveSatyrStoreCombat))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play")
                        .name("Shadow Court Satyr: Store Combat Card on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(satyr -> isActiveUncontestedAlly(game, satyr)
                                        && !satyr.optionalBoolean(SATYR_ENTER_TRIGGERED, false))
                                .ifPresent(satyr -> {
                                    satyr.set(SATYR_ENTER_TRIGGERED, true);
                                    UUID ctrlId = satyr.controllerId();
                                    if (ctrlId != null && !satyrHandCombatCardIds(game, ctrlId).isEmpty()) {
                                        UUID parentActionId = game.view().currentAction().map(View::id).orElse(null);
                                        StandardGameActions.openFollowUpPrompt(
                                                game, storeCombatId, ctrlId, satyr.id(), parentActionId);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Shadow Court Satyr: Clear Stored Combat Card Flags on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(satyr -> {
                            satyr.set(SATYR_ENTER_TRIGGERED, (String) null);
                            for (View att : List.copyOf(satyr.attachedViews())) {
                                if (att.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false)) {
                                    att.set(Attributes.SATYR_STORED_COMBAT_CARD, (String) null);
                                    att.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                }
                            }
                        })));
    }

    private static List<UUID> satyrHandCombatCardIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(cv -> cv.optionalCard()
                        .map(c -> LibraryCardSupport.hasCardType(c, COMBAT_CARD_TYPE))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static void resolveSatyrStoreCombat(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View satyr = av.subject().filter(v -> isActiveUncontestedAlly(game, v)).orElse(null);
        if (ctrl != null && satyr != null) {
            av.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(card -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl.id().equals(card.optionalId(Attributes.OWNER)
                                    .or(() -> card.optionalId(Attributes.CONTROLLER)).orElse(null))
                            && card.optionalCard()
                                    .map(c -> LibraryCardSupport.hasCardType(c, COMBAT_CARD_TYPE))
                                    .orElse(false))
                    .ifPresent(card -> {
                        card.moveTo(Region.REMOVED);
                        card.set(Attributes.CONTROLLER, ctrl.id());
                        card.set(Attributes.SATYR_STORED_COMBAT_CARD, true);
                        card.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                        satyr.attachView(card);
                        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        ctrl.reconcile();
                        satyr.reconcile();
                        game.reconcile();
                    });
        }
        completeParentFollowUp(game, av);
    }

    /**
     * Builds {@code Shambling Hordes} ({@code 101751}): Zombie, {@code [nec]}, 3 blood, 3L/0S/0B
     * ({@code [NEC]} 4 life); enter-play ash-heap minion RFG sacrifice ({@code [LSJ 20030701-2]}
     * {@code [ANK 20170309-2]}); +1 strength per life (simultaneous snapshot wired in
     * {@code CombatStateSupport}); D enter combat with any minion; cannot gain life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shamblingHordes(String id) {
        return CardBuilder.create(id)
                .name("Shambling Hordes")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_ZOMBIE)
                .life(3)
                .strength(0)
                .bleed(0)
                .cannotGainLife()
                .disciplines("nec")
                .bloodCost(3)
                .attributeEffect(strengthPerLifeEffect("Shambling Hordes"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 3, 0, false,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                }))
                        .assignable(vampireWith("nec"))
                        .usable(readyWithBlood(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 3, 0, false,
                                            4, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                }))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(readyWithBlood(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .trigger(rottingOrHordesEnterPlayTrigger(id, "Shambling Hordes"))
                .trigger(clearFlagOnLeavePlayTrigger(id, "Shambling Hordes", ROTTING_ENTER_TRIGGERED));
    }

    /**
     * Builds {@code The Slashers} ({@code 101799}): Brujah, unique mortal, 1 pool, 3L/0S/0B;
     * 1R strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSlashers(String id) {
        return AllyCardHelpers.allyBase(id, "The Slashers", SUBTYPE_MORTAL, 3, 0, 0,
                        true, CLAN_BRUJAH, 0, 1, vampireOfClan(Clan.BRUJAH), readyWithPool(1))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, false, null));
    }

    /**
     * Builds {@code Spectral Servitor} ({@code 102296}): Wraith, {@code [obl]}, 1 blood, 1L/1S/1B;
     * can act the turn recruited; unlocks recruiting vampire if first recruit ally action this turn;
     * plays non-action {@code [obl]} cards as a vampire; burns during unlock phase ({@code [OBL]}:
     * may burn 1 pool instead).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spectralServitor(String id) {
        return CardBuilder.create(id)
                .name("Spectral Servitor")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .life(1)
                .strength(1)
                .bleed(1)
                .disciplines("obl")
                .bloodCost(1)
                .playNonActionDisciplineCardsAsVampire("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    boolean firstRecruit = actor != null && !actor.isUsedThisTurn("recruit_ally");
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 1, 0, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                    if (firstRecruit && actor != null
                                            && actor.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.READY) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireWith("obl"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    boolean firstRecruit = actor != null && !actor.isUsedThisTurn("recruit_ally");
                                    StandardCardFollowUpActions.resolveRecruitAllyAction(
                                            game, action, 1, 0, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    if (firstRecruit && actor != null
                                            && actor.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.READY) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":keep")
                        .name("Spectral Servitor [OBL]: Burn 1 Pool to Keep")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                canPayPool(1),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && !provider.isUsedThisTurn()
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                            PlayerView ctrl = av.controller().as(PlayerView.class);
                            if (ctrl == null
                                    || ctrl.pool() < 1
                                    || !isActiveUncontestedAlly(game, servitor)
                                    || servitor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || servitor.isUsedThisTurn()) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            servitor.markUsedThisTurn();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Spectral Servitor: Burn")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !provider.isUsedThisTurn()
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                            if (!isActiveUncontestedAlly(game, servitor)
                                    || servitor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || servitor.isUsedThisTurn()) {
                                return;
                            }
                            servitor.markUsedThisTurn();
                            StandardGameActions.burnPermanentToAshHeap(game, servitor);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Succubus} ({@code 101892}): Tremere antitribu, demon, 4 pool, 3L/1S/0B;
     * aggravated hand strikes; +1 stealth D action to steal 1 blood or life; once each turn burn 1
     * life for +1 bleed (failing ongoing action if last life is burned).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder succubus(String id) {
        return AllyCardHelpers.allyBase(id, "Succubus", SUBTYPE_DEMON, 3, 1, 0,
                        false, CLAN_TREMERE_ANTITRIBU, 0, 4,
                        vampireOfClan(Clan.TREMERE_ANTITRIBU), readyWithPool(4))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(
                        id + ":steal", "Succubus: Steal 1 Blood/Life (+1 Stealth)", false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Succubus: Burn 1 Life for +1 Bleed")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Succubus")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    ally.markUsedThisTurn(id + ":bleed");
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                        game.view().currentAction().ifPresent(ActionView::failFromEffect);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isActingMinion(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && !s.isUsedThisTurn(id + ":bleed")
                                        && game.view().currentAction()
                                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Survivalist} ({@code 101910}): Brujah antitribu, mortal, 2 pool, 1L/0S/0B;
     * 2R strike; lock to give a Brujah antitribu you control 1 maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder survivalist(String id) {
        return AllyCardHelpers.allyBase(id, "Survivalist", SUBTYPE_MORTAL, 1, 0, 0,
                        false, CLAN_BRUJAH_ANTITRIBU, 0, 2,
                        vampireOfClan(Clan.BRUJAH_ANTITRIBU), readyWithPool(2))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":grant_maneuver")
                        .name("Survivalist: Lock for Brujah antitribu 1 Maneuver")
                        .combat(CombatEffectDefinition.builder(id + ":man_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(allOf(vampireOfClan(Clan.BRUJAH_ANTITRIBU), isCombatant()))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Talaq, The Immortal} ({@code 101930}): Unique mage, 3 pool, 3L/0S/0B;
     * 1R strike; 1 optional maneuver each combat; play cards requiring basic {@code [qui]} or
     * {@code [tha]} as a 3-capacity vampire (single-discipline limit {@code [LSJ 20011217]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder talaqTheImmortal(String id) {
        return AllyCardHelpers.allyBase(id, "Talaq, The Immortal", SUBTYPE_MAGE, 3, 0, 0,
                        true, null, 0, 3, isMinion(), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .playSingleDisciplineCardsAsVampire("qui,tha", 3);
    }

    /**
     * Builds {@code Tara, The Hollow One} ({@code 101937}): Ravnos, unique mage, 3 pool, 2L/0S/0B;
     * 1R strike; D action to burn an equipment on a ready Ravnos, who gains blood equal to the
     * equipment's printed cost (minimum 1 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder taraTheHollowOne(String id) {
        String burnEquipId = id + ":burn_equip";
        return AllyCardHelpers.allyBase(id, "Tara, The Hollow One", SUBTYPE_MAGE, 2, 0, 0,
                        true, CLAN_RAVNOS, 0, 3, vampireOfClan(Clan.RAVNOS), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, false, null))
                .gameAction(GameActionDefinitionBuilder.create(burnEquipId)
                        .name("Tara, The Hollow One: Burn Equipment on Ravnos (D)")
                        .action(ActionDefinition.builder(burnEquipId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View tara = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, tara)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(eq -> isTaraEquipmentTarget(game, eq))
                                            .ifPresent(eq -> {
                                                View host = eq.attachedToId()
                                                        .filter(game::hasView)
                                                        .map(game::getView)
                                                        .orElse(null);
                                                if (host == null) {
                                                    return;
                                                }
                                                Card eqCard = eq.optionalCard().orElse(null);
                                                int printedPool = CardCostCalculator.parsePrintedCost(
                                                        eqCard, Card.POOL_COST);
                                                int printedBlood = CardCostCalculator.parsePrintedCost(
                                                        eqCard, Card.BLOOD_COST);
                                                int gain = Math.max(1, printedPool + printedBlood);
                                                StandardGameActions.burnPermanentToAshHeap(game, eq);
                                                StandardGameActions.gainBloodCapped(host, gain);
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment on a ready Ravnos to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isTaraEquipmentTarget(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> isTaraEquipmentTarget(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isTaraEquipmentTarget(Game game, View eq) {
        if (game == null || eq == null || !eq.isInPlay() || eq.isAnyContested()) {
            return false;
        }
        boolean isRealEquipment = eq.optionalCard()
                .map(c -> LibraryCardSupport.hasCardType(c, LibraryCardSupport.EQUIPMENT_TYPE) && !c.isLocation())
                .orElse(false);
        if (!isRealEquipment) {
            return false;
        }
        return eq.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> !host.isAnyContested()
                        && isVampire().test(game, host)
                        && isReady().test(game, host)
                        && hasClan(Clan.RAVNOS).test(game, host))
                .isPresent();
    }

    /**
     * Builds {@code Terrorists} ({@code 101961}): Banu Haqim, banned, mortal, 2 pool, 1L/2S/1B;
     * +1 stealth equip action ({@code [TOM 19960130]}) searching controller's library for a
     * {@code Bomb} ({@code 100233}), paying cost and enforcing requirements ({@code [ANK 20180817]}),
     * and shuffling afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder terrorists(String id) {
        String equipBombId = id + ":equip_bomb";
        String chooseBombId = id + ":choose_bomb";
        return AllyCardHelpers.allyBase(id, "Terrorists", SUBTYPE_MORTAL, 1, 2, 1,
                        false, CLAN_BANU_HAQIM, 0, 2, vampireOfClan(Clan.BANU_HAQIM), readyWithPool(2))
                .banned()
                .gameAction(GameActionDefinitionBuilder.create(equipBombId)
                        .name("Terrorists: Search Library for Bomb (+1 Stealth)")
                        .action(ActionDefinition.builder(equipBombId)
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) ->
                                        resolveTerroristsEquipBomb(game, action, chooseBombId)))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(chooseBombId)
                        .name("Terrorists: Choose Bomb from Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Bomb from your library to equip on Terrorists")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleLibraryBombs(av.game(), actor))
                                        .orElse(List.of()))
                                .build())
                        .evaluate(AllyShard2StubHelpersRtoT::resolveTerroristsChooseBomb));
    }

    private static void resolveTerroristsEquipBomb(Game game, ActionView action, String chooseBombId) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        PlayerView player = action.actingPlayer();
        View actor = action.actingMinion();
        if (player == null || !isActiveUncontestedAlly(game, actor)) {
            return;
        }
        if (eligibleLibraryBombs(game, actor).isEmpty()) {
            shufflePlayerLibrary(player);
            game.reconcile();
            return;
        }
        StandardGameActions.openFollowUpPrompt(game, chooseBombId, player.id(), actor.id(), action.id());
    }

    private static void resolveTerroristsChooseBomb(Game game, GameActionView av) {
        PlayerView player = game.view().player(av.controllerId());
        View actor = av.subject().filter(v -> isActiveUncontestedAlly(game, v)).orElse(null);
        if (player != null && actor != null) {
            av.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(id -> game.getView(id, CardView.class))
                    .filter(bomb -> isEligibleLibraryBomb(game, actor, player, bomb))
                    .ifPresent(bomb -> {
                        Card bombCard = bomb.card();
                        CardCostCalculator.EffectiveCost eff = computeEquipEffectiveCost(
                                game, bombCard, bomb, actor, player);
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
                            GameEventHandler.enqueueCheckGameState(game);
                        }
                        bomb.moveTo(Region.IN_PLAY);
                        actor.attachView(bomb);
                        StandardCardFollowUpActions.applyPreContestEquipEffects(game, player, bomb);
                        game.checkContest(bomb);
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "equipped " + bombCard.name() + " from library");
                    });
            shufflePlayerLibrary(player);
        }
        game.reconcile();
        completeParentFollowUp(game, av);
    }

    private static List<UUID> eligibleLibraryBombs(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        PlayerView player = game.view().player(actor.controllerId());
        if (player == null) {
            return List.of();
        }
        return player.library().stream()
                .filter(cv -> isEligibleLibraryBomb(game, actor, player, cv))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleLibraryBomb(Game game, View actor, PlayerView player, CardView cv) {
        if (cv == null || cv.region() != Region.LIBRARY || !player.id().equals(cv.ownerId())) {
            return false;
        }
        Card card = cv.optionalCard().orElse(null);
        if (card == null || !CARD_BOMB.equals(card.id())
                || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, cv, actor)) {
            return false;
        }
        List<GameActionDefinition> equipDefs = equipActionDefinitions(game, card);
        boolean meetsReqs = equipDefs.isEmpty() || equipDefs.stream().anyMatch(def -> def.isAssignable(game, actor));
        if (!meetsReqs) {
            return false;
        }
        CardCostCalculator.EffectiveCost eff = computeEquipEffectiveCost(game, card, cv, actor, player);
        if (eff.poolCost() > 0 && player.pool() < eff.poolCost()) {
            return false;
        }
        return eff.bloodCost() <= 0 || canPayBlood(eff.bloodCost()).test(game, actor);
    }

    /**
     * Builds {@code Thadius Zho} ({@code 101963}): Tremere, unique mage, 3 pool, 2L/0S/2B;
     * 2R strike; 1 optional maneuver each combat; +1 stealth D action to burn 1 blood from a ready
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thadiusZho(String id) {
        String burnBloodId = id + ":burn_blood";
        BiPredicate<Game, View> readyVampireTarget = (game, v) -> v != null
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v);

        return AllyCardHelpers.allyBase(id, "Thadius Zho", SUBTYPE_MAGE, 2, 0, 2,
                        true, CLAN_TREMERE, 0, 3, vampireOfClan(Clan.TREMERE), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, true, null))
                .gameAction(GameActionDefinitionBuilder.create(burnBloodId)
                        .name("Thadius Zho: Burn 1 Blood from Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(burnBloodId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View thadius = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, thadius)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(target -> readyVampireTarget.test(game, target))
                                            .ifPresent(target -> {
                                                StandardGameActions.payBlood(target, 1);
                                                String targetName = target.optionalCard()
                                                        .map(Card::name)
                                                        .orElse("vampire");
                                                game.view().appendCurrentActionLogDetail(
                                                        "burned 1 blood from " + targetName);
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to burn 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyVampireTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> readyVampireTarget.test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Tunnel Runner} ({@code 102047}): Akunanse, werewolf, 4 pool, 3L/1S/1B;
     * plays cards requiring basic {@code [ani]} as a vampire; repeatable burn 1 life for +1 stealth;
     * optional post-action bleed hand peek; vampire stealing life takes 1 environmental damage per
     * point stolen (wired in {@code CombatStateSupport}); mandatory unlock-phase heal +1 life when
     * at 2 or fewer life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tunnelRunner(String id) {
        String stealthId = id + ":stealth";
        String peekHandId = id + ":peek_hand";
        return AllyCardHelpers.allyBase(id, "Tunnel Runner", SUBTYPE_WEREWOLF, 3, 1, 1,
                        false, CLAN_AKUNANSE, 0, 4, vampireOfClan(Clan.AKUNANSE), readyWithPool(4))
                .playDisciplineCardsAsVampire("ani", 0)
                .gameAction(GameActionDefinitionBuilder.create(stealthId)
                        .name("Tunnel Runner: Burn 1 Life for +1 Stealth")
                        .use()
                        .inPlayProvidedAbility()
                        .assignable(isAlly())
                        .usable(allOf(
                                isAlly(),
                                isActingMinion(),
                                hasActiveAction(),
                                hasImpulse(),
                                canGainStealth(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject.optionalInteger(Attributes.LIFE, 0) >= 1))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(runner -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !isActiveUncontestedAlly(game, runner)) {
                                return;
                            }
                            int life = runner.optionalInteger(Attributes.LIFE, 0);
                            if (life < 1) {
                                return;
                            }
                            int rem = life - 1;
                            runner.set(Attributes.LIFE, rem);
                            if (rem <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, runner);
                                action.failFromEffect();
                            } else {
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            }
                            game.reconcile();
                        })))
                .gameAction(GameActionDefinitionBuilder.create(peekHandId)
                        .name("Tunnel Runner: Look at Target Methuselah's Hand")
                        .use()
                        .postActionUse()
                        .assignable(isAlly())
                        .usable(allOf(
                                isAlly(),
                                inWindow(GameWindow.POST_ACTION),
                                inActionState(ActionState.POST_ACTION),
                                hasImpulse(),
                                noActiveGameAction(),
                                (game, runner) -> isTunnelRunnerPeekUsable(game, runner, peekHandId)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(runner -> {
                            if (!isTunnelRunnerPeekUsable(game, runner, peekHandId)) {
                                return;
                            }
                            ActionView action = game.view().mandatoryCurrentAction();
                            UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
                            PlayerView targetPlayer = targetPid != null && game.hasView(targetPid)
                                    ? game.view().player(targetPid)
                                    : null;
                            if (targetPlayer == null || targetPlayer.hand().isEmpty()) {
                                return;
                            }
                            UUID viewerId = runner.controllerId();
                            action.markUsedInAction(peekHandId);
                            for (CardView card : targetPlayer.hand()) {
                                card.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                            }
                            runner.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                            runner.set(Attributes.PRIVATE_PEEK_HAND_TARGET, targetPid);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            game.reconcile();
                        })))
                .providedGameAction(StandardCardFollowUpActions.allyUnlockPhaseHealAction(
                        id, "Tunnel Runner", 2, 1));
    }

    private static boolean isTunnelRunnerPeekUsable(Game game, View runner, String peekHandId) {
        if (game == null || !isActiveUncontestedAlly(game, runner)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || !runner.id().equals(action.actingMinionId())
                || action.actionKind() != ActionKind.BLEED
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) <= 0
                || action.isUsedInAction(peekHandId)) {
            return false;
        }
        UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
        if (targetPid == null || !game.hasView(targetPid)) {
            return false;
        }
        PlayerView targetPlayer = game.view().player(targetPid);
        return targetPlayer != null && !targetPlayer.hand().isEmpty();
    }

    /**
     * Builds {@code Tutu the Doubly Evil One} ({@code 102048}): Ministry, unique mummy, 4 pool,
     * 3L/2S/1B; once each combat strike: dodge; minion-phase self unlock; D action to steal an
     * equipment from a vampire in torpor; if burned, shuffle into owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tutuTheDoublyEvilOne(String id) {
        String unlockId = id + ":unlock";
        String stealId = id + ":steal_torpor_equip";
        return AllyCardHelpers.allyBase(id, "Tutu the Doubly Evil One", SUBTYPE_MUMMY, 3, 2, 1,
                        true, CLAN_MINISTRY, 0, 4, vampireOfClan(Clan.MINISTRY), readyWithPool(4))
                .combatEffect(CombatEffectDefinition.builder(id + ":dodge")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(AllyCardHelpers.BOTH_RANGES)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(unlockId)
                        .name("Tutu the Doubly Evil One: Unlock")
                        .use()
                        .assignable(isAlly())
                        .usable(allOf(
                                isAlly(),
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
                                isReady(),
                                isLocked(),
                                noActiveGameAction(),
                                (game, subject) -> game.view().currentAction().isEmpty()
                                        && game.view().currentCombat().isEmpty()
                                        && game.view().currentReferendum().isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject()
                                .filter(tutu -> isActiveUncontestedAlly(game, tutu)
                                        && tutu.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && isLocked().test(game, tutu))
                                .ifPresent(tutu -> {
                                    tutu.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                })))
                .gameAction(GameActionDefinitionBuilder.create(stealId)
                        .name("Tutu the Doubly Evil One: Steal Equipment from Vampire in Torpor (D)")
                        .action(ActionDefinition.builder(stealId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View tutu = action.actingMinion();
                                    if (!isActiveUncontestedAlly(game, tutu)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(eq -> isTutuTorporEquipTarget(game, tutu, eq))
                                            .ifPresent(eq -> {
                                                LibraryCardSupport.transferEquipmentOrRetainer(game, eq, tutu, false);
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment on a vampire in torpor to steal")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(tutu -> av.game().views()
                                                .filter(v -> isTutuTorporEquipTarget(av.game(), tutu, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views()
                                        .anyMatch(v -> isTutuTorporEquipTarget(game, subject, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(shuffleIntoOwnerLibraryOnBurnTrigger(id, "Tutu the Doubly Evil One"));
    }

    private static boolean isTutuTorporEquipTarget(Game game, View tutu, View eq) {
        if (game == null || tutu == null || eq == null || !eq.isInPlay() || eq.isAnyContested()) {
            return false;
        }
        boolean stealableType = eq.optionalCard()
                .map(c -> LibraryCardSupport.hasCardType(c, LibraryCardSupport.EQUIPMENT_TYPE)
                        && !c.isLocation()
                        && !CARD_VIAL_OF_ZAPATHASURA.equals(c.id()))
                .orElse(false);
        if (!stealableType || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, tutu)) {
            return false;
        }
        return eq.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> !host.isAnyContested()
                        && isVampire().test(game, host)
                        && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .isPresent();
    }

    /**
     * Builds {@code Tye Cooper} ({@code 102053}): Giovanni, unique wraith, 3 pool, 1L/0S/1B;
     * immune to non-aggravated damage ({@code [LSJ 20010627]} {@code [LSJ 20090304-1]}); D action
     * to burn a non-ready minion ({@link Region#TORPOR} or {@link Region#INCAPACITATED}) with an
     * optional follow-up prompt moving a library card from controller's ash heap to hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tyeCooper(String id) {
        String burnNonReadyId = id + ":burn_non_ready";
        String retrieveAshId = id + ":retrieve_ash";
        return AllyCardHelpers.allyBase(id, "Tye Cooper", SUBTYPE_WRAITH, 1, 0, 1,
                        true, CLAN_GIOVANNI, 0, 3, vampireOfClan(Clan.GIOVANNI), readyWithPool(3))
                .immuneToNonAggravated()
                .combatEffect(CombatEffectDefinition.builder(id + ":immune_non_agg")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .immuneToNonAggravatedDamage(true))
                .gameAction(GameActionDefinitionBuilder.create(burnNonReadyId)
                        .name("Tye Cooper: Burn Non-Ready Minion (D)")
                        .action(ActionDefinition.builder(burnNonReadyId)
                                .directed(true)
                                .resolveAction((game, action) ->
                                        resolveTyeBurnNonReady(game, action, retrieveAshId)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-ready minion in play to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR, Region.INCAPACITATED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isNonReadyInPlayMinion(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> isNonReadyInPlayMinion(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(retrieveAshId)
                        .name("Tye Cooper: Move Library Card from Ash Heap to Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card from your ash heap to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate(AllyShard2StubHelpersRtoT::resolveTyeRetrieveAsh));
    }

    private static boolean isNonReadyInPlayMinion(Game game, View v) {
        if (game == null || v == null || !v.isInPlay() || v.isAnyContested() || !isMinion().test(game, v)) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return region == Region.TORPOR || region == Region.INCAPACITATED;
    }

    private static void resolveTyeBurnNonReady(Game game, ActionView action, String retrieveAshId) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View tye = action.actingMinion();
        if (!isActiveUncontestedAlly(game, tye)) {
            return;
        }
        View target = action.targetMinion()
                .filter(v -> isNonReadyInPlayMinion(game, v))
                .orElse(null);
        if (target == null) {
            return;
        }
        StandardGameActions.burnPermanentToAshHeap(game, target);
        PlayerView ctrl = action.actingPlayer();
        ctrl.reconcile();
        if (!ashHeapLibraryCardIds(game, ctrl.id()).isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, retrieveAshId, ctrl.id(), tye.id(), action.id());
        } else {
            game.reconcile();
        }
    }

    private static void resolveTyeRetrieveAsh(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        if (ctrl != null) {
            av.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(id -> game.getView(id, CardView.class))
                    .filter(card -> card.region() == Region.ASH_HEAP
                            && ctrl.id().equals(card.ownerId())
                            && card.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                    .ifPresent(card -> {
                        int nextIdx = ctrl.hand().size();
                        card.moveTo(Region.HAND);
                        card.set(Attributes.INDEX, nextIdx);
                        ctrl.reconcile();
                    });
        }
        game.reconcile();
        completeParentFollowUp(game, av);
    }

    private static List<UUID> ashHeapLibraryCardIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(cv -> cv.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds {@code Underbridge Stray} ({@code 102065}): Animal, {@code [ani]}, 1 blood, 1L/0S/0B
     * ({@code [ANI]} 2L/1S/0B); burn 1 life during press step to grant a controlled combatant 1
     * press; burn during a directed action targeting controller (or a card they control) while not
     * blocking to unlock another ready controlled minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder underbridgeStray(String id) {
        String pressEffectId = id + ":press_effect";
        return CardBuilder.create(id)
                .name("Underbridge Stray")
                .type(AllyCardHelpers.ALLY_TYPE)
                .life(1)
                .strength(0)
                .bleed(0)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(pressEffectId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder(id + ":press_grant")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(vampireWith("ani"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false, 2,
                                1, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Underbridge Stray: Burn 1 Life for 1 Press")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inCombatStep(CombatStep.PRESS),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && isActiveUncontestedAlly(game, provider)
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && provider.optionalInteger(Attributes.LIFE, 0) >= 1
                                && player.id().equals(provider.controllerId())
                                && !eligibleUnderbridgeStrayPressCombatants(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose which controlled combatant gains 1 press")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleUnderbridgeStrayPressCombatants(
                                        av.game(), av.controllerId()))
                                .build()
                                .when(av -> eligibleUnderbridgeStrayPressCombatants(
                                        av.game(), av.controllerId()).size() > 1))
                        .evaluate((game, av) -> av.provider().ifPresent(stray -> {
                            UUID playerId = av.subject().map(View::id).orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (playerId == null || combat == null
                                    || combat.step() != CombatStep.PRESS
                                    || !isActiveUncontestedAlly(game, stray)
                                    || stray.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !playerId.equals(stray.controllerId())) {
                                return;
                            }
                            int life = stray.optionalInteger(Attributes.LIFE, 0);
                            if (life < 1) {
                                return;
                            }
                            List<UUID> eligible = eligibleUnderbridgeStrayPressCombatants(game, playerId);
                            if (eligible.isEmpty()) {
                                return;
                            }
                            UUID combatantId = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(eligible::contains)
                                    .orElse(eligible.getFirst());
                            int newLife = life - 1;
                            stray.set(Attributes.LIFE, newLife);
                            if (newLife <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, stray);
                            }
                            CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(pressEffectId)
                                    .duration(CombatEffectDuration.ROUND)
                                    .usesRemaining(1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(combatantId)
                                    .sourceCardId(stray.id())
                                    .cardId(id)
                                    .build();
                            combat.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Underbridge Stray: Burn to Unlock Controlled Minion")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.ACTION_BLOCKED)))
                        .usable((game, provider, subject) -> {
                            if (!isActiveUncontestedAlly(game, provider)
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || !action.isDirected()
                                    || !action.effectiveTargetPlayerId().map(player.id()::equals).orElse(false)
                                    || provider.id().equals(action.blockingMinionId().orElse(null))
                                    || provider.id().equals(
                                            action.optionalId(Attributes.COTERIE_PARTNER_MINION).orElse(null))) {
                                return false;
                            }
                            return !eligibleUnderbridgeStrayUnlockTargets(game, provider, player.id()).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready locked minion you control to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleUnderbridgeStrayUnlockTargets(
                                        av.game(), av.provider().orElse(null), av.subject().map(View::id).orElse(null)))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(stray -> {
                            UUID ctrlId = av.subject().map(View::id).orElse(null);
                            if (ctrlId == null
                                    || !isActiveUncontestedAlly(game, stray)
                                    || stray.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !ctrlId.equals(stray.controllerId())) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(t -> isUnderbridgeStrayUnlockTarget(game, stray, ctrlId, t))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, stray);
                            target.set(Attributes.LOCKED, false);
                            game.reconcile();
                        })));
    }

    private static List<UUID> eligibleUnderbridgeStrayPressCombatants(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        UUID lastPress = combat.lastPressMinionId().orElse(null);
        for (View combatant : List.of(combat.actingMinion(), combat.defendingMinion())) {
            if (combatant != null
                    && playerId.equals(combatant.controllerId())
                    && !combat.isCannotPressThisRound(combatant.id())
                    && !combatant.id().equals(lastPress)) {
                result.add(combatant.id());
            }
        }
        return result;
    }

    private static List<UUID> eligibleUnderbridgeStrayUnlockTargets(Game game, View stray, UUID ctrlId) {
        if (game == null || stray == null || ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isUnderbridgeStrayUnlockTarget(game, stray, ctrlId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isUnderbridgeStrayUnlockTarget(Game game, View stray, UUID ctrlId, View candidate) {
        return candidate != null
                && !candidate.id().equals(stray.id())
                && candidate.isInPlay()
                && !candidate.isAnyContested()
                && candidate.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && candidate.optionalBoolean(Attributes.LOCKED, false)
                && ctrlId.equals(candidate.controllerId())
                && isMinion().test(game, candidate);
    }

    private static AttributeEffect strengthPerLifeEffect(String cardName) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || !isActiveUncontestedAlly(host.game(), host)) {
                    return current;
                }
                int life = Math.max(0, host.optionalInteger(Attributes.LIFE, 0));
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + life), cardName + " (+" + life + " strength)");
            }
        };
    }

    private static TriggerDefinitionBuilder rottingOrHordesEnterPlayTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create(id + ":enter_play")
                .name(cardName + ": Remove Ash Heap Minion or Burn")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(ally -> ally.isInPlay() && !ally.isAnyContested())
                        .ifPresent(ally -> {
                            UUID ctrlId = ally.controllerId();
                            if (ctrlId != null) {
                                UUID parentActionId = game.view().currentAction().map(View::id).orElse(null);
                                StandardCardFollowUpActions.triggerRottingBehemothEnterPlay(
                                        game, ally, ctrlId, parentActionId);
                            }
                        }));
    }

    private static TriggerDefinitionBuilder clearFlagOnLeavePlayTrigger(String id, String cardName, String flag) {
        return TriggerDefinitionBuilder.create(id + ":leave_play")
                .name(cardName + ": Clear Enter-Play Flag on Leave Play")
                .onCardLeavePlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(ally -> ally.set(flag, (String) null)));
    }

    private static TriggerDefinitionBuilder shuffleIntoOwnerLibraryOnBurnTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create()
                .id(id + ":shuffle_on_burn")
                .name(cardName + ": Shuffle Into Library When Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                        return;
                    }
                    trigger.source(game).ifPresent(ally -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, ally));
                });
    }

    private static List<GameActionDefinition> equipActionDefinitions(Game game, Card card) {
        return card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION
                        && game.actionDefinitions().findById(def.id())
                                .map(ad -> ad.actionKind() == ActionKind.EQUIP)
                                .orElse(false))
                .toList();
    }

    private static CardCostCalculator.EffectiveCost computeEquipEffectiveCost(
            Game game, Card card, CardView cardView, View actor, PlayerView player) {
        int printedBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int printedConviction = CardCostCalculator.parsePrintedCost(card, Card.CONVICTION_COST);
        List<GameActionDefinition> equipDefs = equipActionDefinitions(game, card);
        return CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                game,
                card,
                cardView,
                GameActionType.ACTION,
                actor,
                player,
                null,
                printedBlood,
                printedPool,
                0,
                0,
                printedConviction,
                0,
                equipDefs.isEmpty() ? null : equipDefs.getFirst()));
    }

    private static void shufflePlayerLibrary(PlayerView player) {
        player.reconcile();
        player.shuffle(player.library());
        player.reconcile();
    }

    private static void completeParentFollowUp(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .ifPresent(parent -> {
                    parent.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().push(Events.resolveAction(parent.id()));
                });
    }

    private static boolean isActiveUncontestedAlly(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }
}
