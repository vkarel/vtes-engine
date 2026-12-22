package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasNoBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Ally Shard 1 card registrations covering alphabetical range A–C (24 cards:
 * {@code 102217} <em>47th Street Royals</em> through {@code 100475} <em>Cry Wolf</em>).
 */
public final class AllyShard1StubHelpersAtoC {

    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_MUMMY = "Mummy";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";
    private static final String SUBTYPE_WRAITH = "Wraith";
    private static final String SUBTYPE_DEMON = "Demon";
    private static final String SUBTYPE_ZOMBIE = "Zombie";
    private static final String SUBTYPE_DHAMPIR = "Dhampir";

    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_BRUJAH_ANTITRIBU = "Brujah antitribu";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_GURUHI = "Guruhi";
    private static final String CLAN_HECATA = "Hecata";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TZIMISCE = "Tzimisce";

    private static final String CARD_AARON_FLETCHER = "102367";
    private static final String CARD_BONE_SHAMBLER = "102293";

    private static final String AARON_ENTER_PROMPTED = "aaronEnterPlayPrompted";
    private static final String BIMA_ENTER_PROMPTED = "bimaEnterPlayPrompted";
    private static final String CORRUPT_ENTER_PROMPTED = "corruptEnterPlayPrompted";

    private static final ActionState[] PRE_RESOLUTION_ACTION_STATES = {
            ActionState.DECLARED,
            ActionState.AS_THE_ACTION_IS_ANNOUNCED,
            ActionState.MODIFY_ACTION,
            ActionState.SELECT_BLOCKERS,
            ActionState.BLOCK_ATTEMPT,
            ActionState.BLOCKS_DECLINED
    };

    private AllyShard1StubHelpersAtoC() {
    }

    /**
     * Registers all 24 Ally Shard 1 cards in range A–C ({@code 102217} through {@code 100475}).
     *
     * @param cards destination map keyed by KRCG card ID
     */
    public static void registerAll(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards map is null");
        add(cards, fortySeventhStreetRoyals("102217"));
        add(cards, aaronFletcher("102367"));
        add(cards, abyssalHunter("100014"));
        add(cards, aggressiveCorpse("102286"));
        add(cards, akhenatenTheSunPharaoh("100033"));
        add(cards, aliaGodsMessenger("100039"));
        add(cards, amamTheDevourer("100042"));
        add(cards, ambrosiusTheFerryman("100044"));
        add(cards, ananasiVampirephile("100051"));
        add(cards, arcaneAppraiser("100080"));
        add(cards, arcanumInvestigator("100083"));
        add(cards, armsDealer("100090"));
        add(cards, asanbonsamGhoul("100103"));
        add(cards, bima("100160"));
        add(cards, blackSpiralBuddy("100170"));
        add(cards, boneShambler("102293"));
        add(cards, brigitteGebauer("100254"));
        add(cards, theBruisers("100259"));
        add(cards, caiaphasSmith("100276"));
        add(cards, carltonVanWyk("100298"));
        add(cards, cityStarTaxi("102234"));
        add(cards, corruptConstruction("100429"));
        add(cards, courier("100434"));
        add(cards, cryWolf("100475"));
    }

    // -------------------------------------------------------------------------
    // 1. 102217 — 47th Street Royals
    // -------------------------------------------------------------------------

    private static CardBuilder fortySeventhStreetRoyals(String id) {
        return AllyCardHelpers.allyBase(id, "47th Street Royals", SUBTYPE_MORTAL, 2, 1, 0, true,
                        CLAN_BRUJAH, 0, 0, vampireOfClan(Clan.BRUJAH), isReadyAndUnlocked())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_bleed")
                        .name("47th Street Royals: Burn to Reduce Bleed by 3")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -3,
                                        "-3 bleed from 47th Street Royals"))
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isBleedAction(),
                                isDirectedAtController()))
                        .usable((game, provider, subject) -> isActiveAllyControlledBy(game, provider, subject))
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(ally -> isActiveInPlayAlly(game, ally))
                                .ifPresent(ally -> StandardGameActions.burnPermanentToAshHeap(game, ally))));
    }

    // -------------------------------------------------------------------------
    // 2. 102367 — Aaron Fletcher, Silent Investor
    // -------------------------------------------------------------------------

    private static CardBuilder aaronFletcher(String id) {
        String storePromptId = id + ":store_equipment";
        GameActionDefinition storePrompt = GameActionDefinitionBuilder.create(storePromptId)
                .name("Aaron Fletcher: Store up to 3 Equipment Cards Face Down")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                        .description("Choose up to 3 equipment cards from your hand and/or ash heap to put on Aaron Fletcher")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .selections(0, 3)
                        .candidates(av -> aaronStorableEquipmentIds(av.game(), av.controllerId()))
                        .build())
                .evaluate(AllyShard1StubHelpersAtoC::resolveAaronStoreEquipment)
                .build();

        return CardBuilder.create(id)
                .name("Aaron Fletcher, Silent Investor")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .life(1)
                .strength(1)
                .bleed(1)
                .unique()
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 0, 2, false, null, null, null, null);
                                    action.sourceCard().ifPresent(aaron -> triggerAaronEnterPlay(
                                            game, aaron, action.actingPlayerId(), action.id(), storePromptId));
                                }))
                        .assignable(isMinion())
                        .usable(readyWithPool(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(storePrompt)
                .providedGameAction(aaronEquipStoredAction(id + ":equip", false))
                .gameAction(aaronEquipStoredAction(id + ":self_equip", true))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play")
                        .name("Aaron Fletcher: Store Equipment on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(aaron -> isActiveInPlayAlly(game, aaron))
                                .ifPresent(aaron -> triggerAaronEnterPlay(
                                        game, aaron, aaron.controllerId(), null, storePromptId))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Aaron Fletcher: Clear Stored Equipment Flags on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(aaron -> {
                            aaron.set(AARON_ENTER_PROMPTED, (String) null);
                            for (View att : List.copyOf(aaron.attachedViews())) {
                                if (att.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)) {
                                    att.set(Attributes.AARON_STORED_EQUIPMENT, (String) null);
                                    att.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                }
                            }
                        })));
    }

    private static void triggerAaronEnterPlay(
            Game game, View aaron, UUID ctrlId, UUID parentActionId, String storePromptId) {
        if (aaron == null || ctrlId == null || !isActiveInPlayAlly(game, aaron)
                || aaron.optionalBoolean(AARON_ENTER_PROMPTED, false)) {
            return;
        }
        aaron.set(AARON_ENTER_PROMPTED, true);
        if (!aaronStorableEquipmentIds(game, ctrlId).isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, storePromptId, ctrlId, aaron.id(), parentActionId);
        }
    }

    private static List<UUID> aaronStorableEquipmentIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        ctrl.hand().stream().filter(AllyShard1StubHelpersAtoC::isEquipmentView).map(View::id).forEach(ids::add);
        ctrl.ashHeap().stream().filter(AllyShard1StubHelpersAtoC::isEquipmentView).map(View::id).forEach(ids::add);
        return ids;
    }

    private static void resolveAaronStoreEquipment(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View aaron = av.subject().filter(v -> isActiveInPlayAlly(game, v)).orElse(null);
        if (ctrl != null && aaron != null) {
            int stored = 0;
            for (UUID cid : parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                if (stored >= 3 || !game.hasView(cid)) {
                    continue;
                }
                View card = game.getView(cid);
                Region reg = card.optionalEnum(Attributes.REGION, Region.class, null);
                boolean fromCtrlHandOrAsh = (reg == Region.HAND || reg == Region.ASH_HEAP)
                        && ctrl.id().equals(card.optionalId(Attributes.OWNER)
                                .or(() -> card.optionalId(Attributes.CONTROLLER)).orElse(null));
                if (fromCtrlHandOrAsh && isEquipmentView(card)) {
                    card.moveTo(Region.REMOVED);
                    card.set(Attributes.CONTROLLER, ctrl.id());
                    card.set(Attributes.AARON_STORED_EQUIPMENT, true);
                    card.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                    aaron.attachView(card);
                    stored++;
                }
            }
            ctrl.reconcile();
            aaron.reconcile();
            game.reconcile();
        }
        completeParentFollowUp(game, av);
    }

    private static GameActionDefinitionBuilder aaronEquipStoredAction(String actionId, boolean selfOnly) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name("Aaron Fletcher: Equip Stored Equipment (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed(false)
                        .variableBloodCost((game, action) -> aaronStoredEquipEffectiveCost(game, action).bloodCost())
                        .variablePoolCost((game, action) -> aaronStoredEquipEffectiveCost(game, action).poolCost())
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor == null || !isReady().test(game, actor) || actor.isAnyContested()
                                    || Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
                                return;
                            }
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(eq -> eq.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)
                                            && eq.attachedToId().filter(game::hasView).map(game::getView)
                                            .filter(a -> isActiveInPlayAlly(game, a)
                                                    && CARD_AARON_FLETCHER.equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                                    && actor.controllerId().equals(a.controllerId()))
                                            .isPresent())
                                    .ifPresent(eq -> {
                                        eq.attachedToId().filter(game::hasView).map(game::getView)
                                                .ifPresent(aaron -> aaron.detachView(eq));
                                        eq.set(Attributes.AARON_STORED_EQUIPMENT, (String) null);
                                        eq.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                        eq.set(Attributes.CONTROLLER, actor.controllerId());
                                        eq.moveTo(Region.IN_PLAY);
                                        actor.attachView(eq);
                                        game.checkContest(eq);
                                        eq.syncProvidedGameActions();
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment card stored on Aaron Fletcher to equip")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.REMOVED)
                        .candidates(av -> {
                            View aaron = av.provider().orElse(null);
                            View actor = av.subject().orElse(null);
                            return aaronEligibleStoredEquipment(av.game(), aaron, actor);
                        })
                        .build())
                .assignable(selfOnly ? isAlly() : isMinion())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
        if (selfOnly) {
            return builder
                    .usable(StandardGameActions.inPlaySelfProviderUsable())
                    .usable((game, provider, subject) -> !aaronEligibleStoredEquipment(game, provider, subject).isEmpty());
        }
        return builder.usable((game, provider, subject) -> AllyCardHelpers.providerSameControllerAsSubject()
                .test(game, provider, subject)
                && !aaronEligibleStoredEquipment(game, provider, subject).isEmpty());
    }

    private static List<UUID> aaronEligibleStoredEquipment(Game game, View aaron, View actor) {
        if (game == null || aaron == null || actor == null || !isActiveInPlayAlly(game, aaron)
                || Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> eligible = new ArrayList<>();
        for (View att : aaron.attachedViews()) {
            if (!att.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)
                    || att.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                continue;
            }
            Card staticCard = att.optionalCard().orElse(null);
            if (staticCard == null || !isEquipmentView(att)) {
                continue;
            }
            CardCostCalculator.EffectiveCost cost = equipEffectiveCost(game, staticCard, att, actor, ctrl);
            if (actor.optionalInteger(Attributes.BLOOD, 0) < cost.bloodCost()
                    || ctrl.pool() < cost.poolCost()) {
                continue;
            }
            boolean assignable = staticCard.gameActions(game)
                    .filter(def -> def.type() == GameActionType.ACTION)
                    .anyMatch(def -> def.isAssignable(game, actor));
            if (assignable) {
                eligible.add(att.id());
            }
        }
        return eligible;
    }

    private static CardCostCalculator.EffectiveCost aaronStoredEquipEffectiveCost(Game game, ActionView action) {
        View actor = action.actingMinion();
        PlayerView ctrl = action.actingPlayer();
        View cardView = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        Card staticCard = cardView != null ? cardView.optionalCard().orElse(null) : null;
        if (staticCard == null || actor == null || ctrl == null) {
            return new CardCostCalculator.EffectiveCost(0, 0, 0);
        }
        return equipEffectiveCost(game, staticCard, cardView, actor, ctrl);
    }

    private static CardCostCalculator.EffectiveCost equipEffectiveCost(
            Game game, Card staticCard, View cardView, View actor, PlayerView ctrl) {
        int printedBlood = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
        return CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                game, staticCard, cardView, GameActionType.ACTION, actor, ctrl, null,
                printedBlood, printedPool, 0, 0));
    }

    // -------------------------------------------------------------------------
    // 3. 100014 — Abyssal Hunter
    // -------------------------------------------------------------------------

    private static CardBuilder abyssalHunter(String id) {
        String unlockPromptId = id + ":unlock_damage_choice";
        GameActionDefinition unlockDamagePrompt = GameActionDefinitionBuilder.create(unlockPromptId)
                .name("Abyssal Hunter: Choose Ready Vampire to Take 1 Damage")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to take 1 damage from Abyssal Hunter")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> readyControlledVampireIds(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> isReady().test(game, v)
                                && !v.isAnyContested()
                                && isVampire().test(game, v)
                                && av.controllerId().equals(v.controllerId()))
                        .ifPresent(v -> inflictNonAggravatedDamage(game, v, 1)))
                .build();

        return AllyCardHelpers.allyBase(id, "Abyssal Hunter", SUBTYPE_DEMON, 4, 3, 0, false,
                        CLAN_LASOMBRA, 0, 2, vampireOfClan(Clan.LASOMBRA), readyWithPool(2))
                .providedGameAction(unlockDamagePrompt)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inflict_damage")
                        .name("Abyssal Hunter: Inflict 1 Damage on Any Minion")
                        .action(ActionDefinition.builder(id + ":inflict_damage")
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> isReady().test(game, target)
                                                && !target.isAnyContested()
                                                && isMinion().test(game, target))
                                        .ifPresent(target -> inflictNonAggravatedDamage(game, target, 1))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to inflict 1 damage on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isReady().test(game, v)
                                        && !v.isAnyContested()
                                        && isMinion().test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_damage")
                        .name("Abyssal Hunter: Inflict 1 Damage on Ready Controlled Vampire")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlayAlly(game, ally))
                                .ifPresent(ally -> {
                                    UUID ctrlId = ally.controllerId();
                                    List<UUID> vamps = readyControlledVampireIds(game, ctrlId);
                                    if (vamps.size() == 1) {
                                        inflictNonAggravatedDamage(game, game.getView(vamps.getFirst()), 1);
                                    } else if (vamps.size() > 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, unlockPromptId, ctrlId, ally.id(), null);
                                    }
                                })));
    }

    // -------------------------------------------------------------------------
    // 4. 102286 — Aggressive Corpse
    // -------------------------------------------------------------------------

    private static CardBuilder aggressiveCorpse(String id) {
        return AllyCardHelpers.allyBase(id, "Aggressive Corpse", SUBTYPE_ZOMBIE, 3, 2, 0, false,
                        CLAN_HECATA, 2, 0, vampireOfClan(Clan.HECATA), readyWithBlood(2))
                .cannotGainLife()
                .untargetableByDirectedActionDisciplines("dom", "pre")
                .combatEffect(CombatEffectDefinition.builder(id + ":undodgeable")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .undodgeableStrikes(true))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0));
    }

    // -------------------------------------------------------------------------
    // 5. 100033 — Akhenaten, The Sun Pharaoh
    // -------------------------------------------------------------------------

    private static CardBuilder akhenatenTheSunPharaoh(String id) {
        return AllyCardHelpers.allyBase(id, "Akhenaten, The Sun Pharaoh", SUBTYPE_MUMMY, 3, 3, 1, true,
                        null, 0, 4, isMinion(), readyWithPool(4))
                .playDisciplineCardsAsVampire("nec", 3)
                .aggravatedDamageAgainstClan(CLAN_MINISTRY)
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_ministry")
                        .name("Akhenaten: Burn Self to Burn Prey's Ministry")
                        .action(ActionDefinition.builder(id + ":burn_ministry")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    if (ally == null || !isActiveInPlayAlly(game, ally)) {
                                        return;
                                    }
                                    UUID preyId = activePreyId(game, action.actingPlayerId());
                                    if (preyId == null) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(t -> isPreyReadyMinistry(game, preyId, t))
                                            .ifPresent(target -> {
                                                StandardGameActions.burnPermanentToAshHeap(game, ally);
                                                game.queue().push(Events.changeMinionRegion(
                                                        target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Ministry vampire controlled by your prey to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = activePreyId(av.game(), s.controllerId());
                                    if (preyId == null) {
                                        return List.<UUID>of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isPreyReadyMinistry(av.game(), preyId, v))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = activePreyId(game, s.controllerId());
                                    return preyId != null && game.views()
                                            .anyMatch(v -> isPreyReadyMinistry(game, preyId, v));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(mummyShuffleOnBurnTrigger(id, "Akhenaten, The Sun Pharaoh"));
    }

    private static boolean isPreyReadyMinistry(Game game, UUID preyId, View target) {
        return target != null
                && isReady().test(game, target)
                && !target.isAnyContested()
                && isVampire().test(game, target)
                && hasClan(Clan.MINISTRY).test(game, target)
                && preyId.equals(target.controllerId());
    }

    // -------------------------------------------------------------------------
    // 6. 100039 — Alia, God's Messenger
    // -------------------------------------------------------------------------

    private static CardBuilder aliaGodsMessenger(String id) {
        return CardBuilder.create(id)
                .name("Alia, God's Messenger")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_DHAMPIR)
                .life(2)
                .strength(1)
                .bleed(0)
                .unique()
                .playDisciplineCardsAsVampire("aus,obe", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> countGehennaEventsInPlay(game) >= 2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":rescue")
                        .name("Alia, God's Messenger: Move Controlled Torpor Vampire to Ready (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":rescue")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(v -> inRegion(Region.TORPOR).test(game, v)
                                                && !v.isAnyContested()
                                                && isVampire().test(game, v)
                                                && action.actingPlayerId().equals(v.controllerId()))
                                        .ifPresent(v -> {
                                            v.moveTo(Region.READY);
                                            game.view().player(v.controllerId()).reconcile();
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in your torpor region to move to your ready region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(s -> controlledTorporVampireIds(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !controlledTorporVampireIds(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static int countGehennaEventsInPlay(Game game) {
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v)
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    private static List<UUID> controlledTorporVampireIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> inRegion(Region.TORPOR).test(game, v)
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && ctrlId.equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // 7. 100042 — Amam the Devourer
    // -------------------------------------------------------------------------

    private static CardBuilder amamTheDevourer(String id) {
        return AllyCardHelpers.allyBase(id, "Amam the Devourer", SUBTYPE_MUMMY, 3, 2, 0, true,
                        CLAN_MINISTRY, 0, 2, vampireOfClan(Clan.MINISTRY), readyWithPool(2))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_torpor")
                        .name("Amam the Devourer: Burn Vampire in Torpor (+1 Life)")
                        .action(ActionDefinition.builder(id + ":burn_torpor")
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> inRegion(Region.TORPOR).test(game, t)
                                                && !t.isAnyContested()
                                                && isVampire().test(game, t))
                                        .ifPresent(target -> {
                                            game.queue().push(Events.changeMinionRegion(
                                                    target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            View amam = action.actingMinion();
                                            if (amam != null && isActiveInPlayAlly(game, amam)) {
                                                amam.set(Attributes.LIFE,
                                                        amam.optionalInteger(Attributes.LIFE, 0) + 1);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in torpor to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inRegion(Region.TORPOR).test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> inRegion(Region.TORPOR).test(game, v)
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_burn_life")
                        .name("Amam the Devourer: Gain 1 Life When Opposing Minion Is Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(amam -> isActiveInPlayAlly(game, amam))
                                .ifPresent(amam -> {
                                    if ((context.wasMinion() || context.wasVampire())
                                            && context.combatOpponentId().filter(amam.id()::equals).isPresent()) {
                                        amam.set(Attributes.LIFE,
                                                amam.optionalInteger(Attributes.LIFE, 0) + 1);
                                    }
                                })))
                .trigger(mummyShuffleOnBurnTrigger(id, "Amam the Devourer"));
    }

    // -------------------------------------------------------------------------
    // 8. 100044 — Ambrosius, The Ferryman
    // -------------------------------------------------------------------------

    private static CardBuilder ambrosiusTheFerryman(String id) {
        return AllyCardHelpers.allyBase(id, "Ambrosius, The Ferryman", SUBTYPE_WRAITH, 2, 1, 0, true,
                        CLAN_GIOVANNI, 0, 3, vampireOfClan(Clan.GIOVANNI), readyWithPool(3))
                .immuneToNonAggravated()
                .combatEffect(CombatEffectDefinition.builder(id + ":immune_non_agg")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .immuneToNonAggravatedDamage(true))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reanimate_retainer")
                        .name("Ambrosius: Move Retainer from Ash Heap with 3 Pathos Counters")
                        .action(ActionDefinition.builder(id + ":reanimate_retainer")
                                .directed(false)
                                .resolveAction(AllyShard1StubHelpersAtoC::resolveAmbrosiusReanimateRetainer))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a retainer card from your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(s -> ashHeapRetainerIds(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to receive the retainer")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> readyControlledRetainerHostVampireIds(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !ashHeapRetainerIds(game, s.controllerId()).isEmpty()
                                        && !readyControlledRetainerHostVampireIds(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":pathos_decay")
                        .name("Ambrosius: Burn 1 Pathos Counter During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            UUID ctrlId = context.subjectId();
                            if (ctrlId == null) {
                                return;
                            }
                            boolean changed = false;
                            for (View v : game.views().toList()) {
                                if (!v.isInPlay()
                                        || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                    continue;
                                }
                                int pathos = v.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0);
                                if (pathos <= 0 || v.isUsedThisTurn("100044:pathos_decay")) {
                                    continue;
                                }
                                v.markUsedThisTurn("100044:pathos_decay");
                                int remaining = pathos - 1;
                                if (remaining <= 0) {
                                    v.set(Attributes.AMBROSIUS_PATHOS_COUNTERS, (String) null);
                                    v.attachedToId().filter(game::hasView).map(game::getView)
                                            .ifPresent(host -> host.detachView(v));
                                    v.moveTo(Region.REMOVED);
                                } else {
                                    v.set(Attributes.AMBROSIUS_PATHOS_COUNTERS, remaining);
                                }
                                changed = true;
                            }
                            if (changed) {
                                game.reconcile();
                            }
                        }));
    }

    private static void resolveAmbrosiusReanimateRetainer(Game game, ActionView action) {
        PlayerView ctrl = action.actingPlayer();
        View retainer = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && ctrl.id().equals(c.optionalId(Attributes.OWNER)
                                .or(() -> c.optionalId(Attributes.CONTROLLER)).orElse(null))
                        && isRetainerView(c))
                .orElse(null);
        View host = action.targetMinion()
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && ctrl.id().equals(v.controllerId())
                        && !Boolean.parseBoolean(v.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS)))
                .orElse(null);
        if (retainer == null || host == null) {
            return;
        }
        Card staticCard = retainer.optionalCard().orElse(null);
        int life = parseCardInt(staticCard, Card.LIFE, 1);
        if (life > 0) {
            retainer.set(Attributes.LIFE, life);
            retainer.set(Attributes.STARTING_LIFE, life);
        }
        // [RBK employ-retainer]: discipline retainers put in play without playing come in at inferior level.
        if (staticCard != null && Disciplines.ALL.stream().anyMatch(d -> staticCard.get(d) != null)) {
            retainer.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
        }
        retainer.set(Attributes.CONTROLLER, ctrl.id());
        retainer.set(Attributes.AMBROSIUS_PATHOS_COUNTERS, 3);
        retainer.moveTo(Region.IN_PLAY);
        host.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        ctrl.reconcile();
        game.reconcile();
    }

    private static List<UUID> ashHeapRetainerIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(AllyShard1StubHelpersAtoC::isRetainerView)
                .map(View::id)
                .toList();
    }

    private static List<UUID> readyControlledRetainerHostVampireIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && ctrlId.equals(v.controllerId())
                        && !Boolean.parseBoolean(v.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS)))
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // 9. 100051 — Ananasi Vampirephile
    // -------------------------------------------------------------------------

    private static CardBuilder ananasiVampirephile(String id) {
        String pressKey = id + ":press";
        return CardBuilder.create(id)
                .name("Ananasi Vampirephile")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_WEREWOLF)
                .life(4)
                .strength(2)
                .bleed(1)
                .clan(CLAN_GURUHI)
                .poolCost(4)
                .playDisciplineCardsAsVampire("ani", 0)
                .attributeEffect(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN, "true")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 0, 4, false, null, null, null, null);
                                    action.sourceCard().ifPresent(
                                            a -> a.set(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN, true));
                                }))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(readyWithPool(4))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play_once_per_turn")
                        .name("Ananasi Vampirephile: Set Once-Per-Turn Play-As-Vampire Marker")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(a -> a.set(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN, true))))
                .gameAction(StandardGameActions.allyGainLifeAction(1, 1))
                .gameAction(GameActionDefinitionBuilder.create(id + ":press_set_range")
                        .name("Ananasi Vampirephile: Burn 1 Life for Press and Set Next Round Range")
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose the range for the next round of combat")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(CombatRange.CLOSE.name(), "Close range"),
                                        new ArgumentPromptSpec.OptionItem(CombatRange.LONG.name(), "Long range")))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                isCombatant(),
                                inCombatStep(CombatStep.PRESS),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentCombat()
                                                .map(c -> !c.hasCombatUsedAction(s.id() + ":" + pressKey))
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(ananasi -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.hasCombatUsedAction(ananasi.id() + ":" + pressKey)) {
                                return;
                            }
                            combat.markCombatUsedAction(ananasi.id() + ":" + pressKey);
                            // [PIB 20120214]: Only set range if no earlier effect already locked it.
                            if (combat.optionalString(Attributes.NEXT_ROUND_RANGE_LOCK).isEmpty()) {
                                CombatRange chosen = CombatRange.LONG.name().equalsIgnoreCase(
                                        av.optionalString(Attributes.OPTION).orElse(""))
                                        ? CombatRange.LONG
                                        : CombatRange.CLOSE;
                                combat.setNextRoundRangeLock(chosen, true);
                            }
                            int rem = Math.max(0, ananasi.optionalInteger(Attributes.LIFE, 0) - 1);
                            ananasi.set(Attributes.LIFE, rem);
                            if (rem <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, ananasi);
                            }
                        })));
    }

    // -------------------------------------------------------------------------
    // 10. 100080 — Arcane Appraiser
    // -------------------------------------------------------------------------

    private static CardBuilder arcaneAppraiser(String id) {
        return AllyCardHelpers.allyBase(id, "Arcane Appraiser", SUBTYPE_GHOUL, 1, 0, 1, true,
                        CLAN_TOREADOR, 0, 0, vampireOfClan(Clan.TOREADOR), isReadyAndUnlocked())
                .gameAction(GameActionDefinitionBuilder.create(id + ":move_equip")
                        .name("Arcane Appraiser: Move Equipment from Torpor Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":move_equip")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(AllyShard1StubHelpersAtoC::resolveArcaneAppraiserMove))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment card on a vampire in torpor to move")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> equipmentOnTorporVampireIds(av.game()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready minion you control to receive the equipment")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> readyControlledEquipRecipientIds(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !equipmentOnTorporVampireIds(game).isEmpty()
                                        && !readyControlledEquipRecipientIds(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_duplicate_unique_equip")
                        .name("Arcane Appraiser: Burn Duplicate Unique Equipment Entering Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlayAlly(game, ally))
                                .ifPresent(ally -> {
                                    UUID enteringId = context.subjectId();
                                    if (enteringId == null || !game.hasView(enteringId)) {
                                        return;
                                    }
                                    View entering = game.getView(enteringId);
                                    if (isDuplicateUniqueEquipmentForController(game, ally.controllerId(), entering)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, entering);
                                    }
                                })));
    }

    private static void resolveArcaneAppraiserMove(Game game, ActionView action) {
        UUID ctrlId = action.actingPlayerId();
        View equip = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> isEquipmentOnTorporVampire(game, v))
                .orElse(null);
        View recipient = action.optionalId(Attributes.TARGET_MINION_2)
                .filter(game::hasView)
                .map(game::getView)
                .filter(m -> isReady().test(game, m)
                        && !m.isAnyContested()
                        && isMinion().test(game, m)
                        && ctrlId.equals(m.controllerId())
                        && !Boolean.parseBoolean(m.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS)))
                .orElse(null);
        if (equip == null || recipient == null) {
            return;
        }
        if (hasAnotherUniqueEquipmentCopy(game, ctrlId, equip)) {
            StandardGameActions.burnPermanentToAshHeap(game, equip);
            return;
        }
        equip.attachedToId().filter(game::hasView).map(game::getView)
                .ifPresent(oldHost -> {
                    oldHost.detachView(equip);
                    oldHost.reconcile();
                });
        equip.set(Attributes.CONTROLLER, ctrlId);
        recipient.attachView(equip);
        game.checkContest(equip);
        equip.syncProvidedGameActions();
        recipient.reconcile();
        game.reconcile();
    }

    private static boolean isEquipmentOnTorporVampire(Game game, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested() || !isEquipmentView(v)) {
            return false;
        }
        return v.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> inRegion(Region.TORPOR).test(game, host)
                        && !host.isAnyContested()
                        && isVampire().test(game, host))
                .isPresent();
    }

    private static List<UUID> equipmentOnTorporVampireIds(Game game) {
        return game.views()
                .filter(v -> isEquipmentOnTorporVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> readyControlledEquipRecipientIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && ctrlId.equals(v.controllerId())
                        && !Boolean.parseBoolean(v.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS)))
                .map(View::id)
                .toList();
    }

    private static boolean isDuplicateUniqueEquipmentForController(Game game, UUID ctrlId, View entering) {
        return entering != null
                && entering.isInPlay()
                && isEquipmentView(entering)
                && ctrlId != null
                && ctrlId.equals(entering.optionalId(Attributes.CONTROLLER).orElse(null))
                && hasAnotherUniqueEquipmentCopy(game, ctrlId, entering);
    }

    private static boolean hasAnotherUniqueEquipmentCopy(Game game, UUID ctrlId, View equip) {
        Card staticCard = equip.optionalCard().orElse(null);
        if (staticCard == null || !staticCard.isUnique()) {
            return false;
        }
        String cardId = staticCard.id();
        return game.views().anyMatch(v -> !v.id().equals(equip.id())
                && v.isInPlay()
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    // -------------------------------------------------------------------------
    // 11. 100083 — Arcanum Investigator
    // -------------------------------------------------------------------------

    private static CardBuilder arcanumInvestigator(String id) {
        return AllyCardHelpers.allyBase(id, "Arcanum Investigator", SUBTYPE_MORTAL, 2, 1, 0, false,
                        null, 0, 2, isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_equip")
                        .name("Arcanum Investigator: Burn Predator/Prey Equipment")
                        .action(ActionDefinition.builder(id + ":burn_equip")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(eq -> isPredOrPreyMinionEquipment(game, action.actingPlayerId(), eq))
                                        .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment card on a minion controlled by your predator or prey to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isPredOrPreyMinionEquipment(av.game(), s.controllerId(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views()
                                        .anyMatch(v -> isPredOrPreyMinionEquipment(game, s.controllerId(), v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isPredOrPreyMinionEquipment(Game game, UUID ctrlId, View equip) {
        if (equip == null || !equip.isInPlay() || equip.isAnyContested() || !isEquipmentView(equip)) {
            return false;
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return false;
        }
        UUID predId = ctrl.predator() != null && !ctrl.predator().isOusted() ? ctrl.predator().id() : null;
        UUID preyId = ctrl.prey() != null && !ctrl.prey().isOusted() ? ctrl.prey().id() : null;
        return equip.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && isMinion().test(game, host))
                .map(View::controllerId)
                .map(hostCtrl -> (predId != null && predId.equals(hostCtrl))
                        || (preyId != null && preyId.equals(hostCtrl)))
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // 12. 100090 — Arms Dealer
    // -------------------------------------------------------------------------

    private static CardBuilder armsDealer(String id) {
        String searchPromptId = id + ":choose_weapon";
        String discardPromptId = id + ":discard";

        GameActionDefinition discardPrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("Arms Dealer: Discard 1 Card")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> handCardIds(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null) {
                        av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                        && ctrl.id().equals(c.ownerId()))
                                .ifPresent(c -> {
                                    c.moveTo(Region.ASH_HEAP);
                                    ctrl.reconcile();
                                    game.view().fireTriggers(TriggerContext.cardDiscarded(c.id(), ctrl.id()));
                                });
                        game.reconcile();
                    }
                    completeParentFollowUp(game, av);
                })
                .build();

        GameActionDefinition searchPrompt = GameActionDefinitionBuilder.create(searchPromptId)
                .name("Arms Dealer: Search Library for Weapon")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a weapon card from your library to move to your hand (or skip to fail to find)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(av -> libraryWeaponIds(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null) {
                        av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(w -> w.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                        && ctrl.id().equals(w.ownerId())
                                        && isWeaponView(w))
                                .ifPresent(w -> {
                                    w.set(Attributes.INDEX, ctrl.hand().size());
                                    w.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                });
                        ctrl.shuffle(ctrl.library());
                        game.reconcile();
                        if (!ctrl.hand().isEmpty()) {
                            UUID parentActionId = av.optionalId(Attributes.ACTION).orElse(null);
                            StandardGameActions.openFollowUpPrompt(
                                    game, discardPromptId, ctrl.id(), ctrl.id(), parentActionId);
                            return;
                        }
                    }
                    completeParentFollowUp(game, av);
                })
                .build();

        return AllyCardHelpers.allyBase(id, "Arms Dealer", SUBTYPE_MORTAL, 1, 1, 0, false,
                        CLAN_BRUJAH, 0, 0, vampireOfClan(Clan.BRUJAH), isReadyAndUnlocked())
                .providedGameAction(searchPrompt)
                .providedGameAction(discardPrompt)
                .gameAction(GameActionDefinitionBuilder.create(id + ":find_weapon")
                        .name("Arms Dealer: Search Library for Weapon (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":find_weapon")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!ctrl.library().isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, searchPromptId, ctrl.id(), ctrl.id(), action.id());
                                    } else if (!ctrl.hand().isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, discardPromptId, ctrl.id(), ctrl.id(), action.id());
                                    }
                                }))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !game.view().player(s.controllerId()).library().isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static List<UUID> libraryWeaponIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(AllyShard1StubHelpersAtoC::isWeaponView)
                .map(View::id)
                .toList();
    }

    private static boolean isWeaponView(View v) {
        return v.optionalCard()
                .map(c -> c.hasSubtype("Weapon") || c.weaponDefinition().isPresent())
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // 13. 100103 — Asanbonsam Ghoul
    // -------------------------------------------------------------------------

    private static CardBuilder asanbonsamGhoul(String id) {
        AttributeEffect directedIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public boolean test(View host) {
                return host != null
                        && !host.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(host.game(), host)
                        && host.game().view().currentAction()
                                .map(ActionView::isDirected)
                                .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 intercept from Asanbonsam Ghoul");
            }
        };
        return AllyCardHelpers.allyBase(id, "Asanbonsam Ghoul", SUBTYPE_GHOUL, 3, 2, 0, false,
                        CLAN_TZIMISCE, 2, 0, vampireOfClan(Clan.TZIMISCE), readyWithBlood(2))
                .attributeEffect(directedIntercept)
                .combatEffect(CombatEffectDefinition.builder(id + ":set_close")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                            boolean blockedDirected = combat.round() == 1
                                    && combat.isDefendingMinion(subId)
                                    && game.view().currentAction()
                                            .map(a -> a.isDirected()
                                                    && a.blockingMinion()
                                                            .map(b -> subId.equals(b.id()))
                                                            .orElse(false))
                                            .orElse(false);
                            if (blockedDirected) {
                                combat.setRangeBeforeDetermine(subId, CombatRange.CLOSE, null);
                            }
                        })));
    }

    // -------------------------------------------------------------------------
    // 14. 100160 — Bima
    // -------------------------------------------------------------------------

    private static CardBuilder bima(String id) {
        String attachPromptId = id + ":attach_discipline";
        GameActionDefinition attachDiscPrompt = GameActionDefinitionBuilder.create(attachPromptId)
                .name("Bima: Put Master Discipline Card on Bima (or Burn Bima)")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Master: Discipline card from your hand to put on Bima (or skip to burn Bima)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> handDisciplineMasterIds(av.game(), av.controllerId()))
                        .build())
                .evaluate(AllyShard1StubHelpersAtoC::resolveBimaAttachDiscipline)
                .build();

        return CardBuilder.create(id)
                .name("Bima")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(2)
                .strength(2)
                .bleed(1)
                .clan(CLAN_MINISTRY)
                .bloodCost(1)
                .attributeEffect(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, "true")
                .providedGameAction(attachDiscPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 1, 0, false, null, null, null, null);
                                    action.sourceCard().ifPresent(bima -> {
                                        bima.set(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, true);
                                        triggerBimaEnterPlay(
                                                game, bima, action.actingPlayerId(), action.id(), attachPromptId);
                                    });
                                }))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play")
                        .name("Bima: Attach Master Discipline or Burn on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(bima -> isActiveInPlayAlly(game, bima))
                                .ifPresent(bima -> {
                                    bima.set(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, true);
                                    triggerBimaEnterPlay(game, bima, bima.controllerId(), null, attachPromptId);
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Bima: Clear Enter-Play Flag on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(bima -> bima.set(BIMA_ENTER_PROMPTED, (String) null))));
    }

    private static void triggerBimaEnterPlay(
            Game game, View bima, UUID ctrlId, UUID parentActionId, String attachPromptId) {
        if (bima == null || ctrlId == null || !bima.isInPlay()
                || bima.optionalBoolean(BIMA_ENTER_PROMPTED, false)) {
            return;
        }
        bima.set(BIMA_ENTER_PROMPTED, true);
        if (handDisciplineMasterIds(game, ctrlId).isEmpty()) {
            StandardGameActions.burnPermanentToAshHeap(game, bima);
            return;
        }
        StandardGameActions.openFollowUpPrompt(game, attachPromptId, ctrlId, bima.id(), parentActionId);
    }

    private static void resolveBimaAttachDiscipline(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View bima = av.subject().filter(View::isInPlay).orElse(null);
        if (bima != null) {
            View discCard = av.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl != null && ctrl.id().equals(c.ownerId())
                            && StandardGameActions.isDisciplineCard(c))
                    .orElse(null);
            if (discCard != null) {
                bima.set(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, true);
                discCard.moveTo(Region.IN_PLAY);
                bima.attachView(discCard);
                game.checkContest(discCard);
                ctrl.reconcile();
                game.reconcile();
                // [LSJ 20071001-1]: Trigger enter-play for cards like Agent of Power.
                game.view().fireTriggers(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, discCard.id()));
            } else {
                StandardGameActions.burnPermanentToAshHeap(game, bima);
            }
        }
        completeParentFollowUp(game, av);
    }

    private static List<UUID> handDisciplineMasterIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(StandardGameActions::isDisciplineCard)
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // 15. 100170 — Black Spiral Buddy
    // -------------------------------------------------------------------------

    private static CardBuilder blackSpiralBuddy(String id) {
        // Mandatory limited additional strike per [PIB 20121028] is wired directly in CombatView.
        return AllyCardHelpers.allyBase(id, "Black Spiral Buddy", SUBTYPE_WEREWOLF, 3, 1, 0, false,
                        CLAN_GANGREL_ANTITRIBU, 0, 4, vampireOfClan(Clan.GANGREL_ANTITRIBU), readyWithPool(4))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    // -------------------------------------------------------------------------
    // 16. 102293 — Bone Shambler
    // -------------------------------------------------------------------------

    private static CardBuilder boneShambler(String id) {
        return CardBuilder.create(id)
                .name("Bone Shambler")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_ZOMBIE)
                .life(1)
                .strength(1)
                .bleed(1)
                .clan(CLAN_HECATA)
                .disciplines("obl")
                .bloodCost(1)
                .cannotHaveEquipmentOrRetainers()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                        .assignable(allOf(vampireWith("obl"), hasClan(Clan.HECATA)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("obl"), hasClan(Clan.HECATA)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":lock_shambler")
                        .name("Bone Shambler: Lock Another Bone Shambler for +1 Bleed")
                        .use()
                        .assignable(isAlly())
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                hasImpulse(),
                                inActionState(PRE_RESOLUTION_ACTION_STATES)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .usable((game, provider, subject) -> !otherUnlockedBoneShamblers(game, provider).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another unlocked Bone Shambler you control to lock for +1 bleed")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .map(p -> otherUnlockedBoneShamblers(av.game(), p))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> isActiveInPlayAlly(game, p))
                                .ifPresent(provider -> actionView.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(other -> isOtherUnlockedBoneShambler(game, provider, other))
                                        .ifPresent(other -> {
                                            other.set(Attributes.LOCKED, true);
                                            incrementCurrentActionBleed(game, 1);
                                        }))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_hecata_blood")
                        .name("Bone Shambler [OBL]: Burn Hecata Blood for +1 Bleed")
                        .use()
                        .assignable(isAlly())
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                hasImpulse(),
                                inActionState(PRE_RESOLUTION_ACTION_STATES)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .usable((game, provider, subject) -> Attributes.EFFECT_LEVEL_SUPERIOR
                                .equals(provider.get(Attributes.EFFECT_LEVEL))
                                && !readyControlledHecataWithBlood(game, provider).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Hecata vampire you control to burn 1 blood for +1 bleed")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .map(p -> readyControlledHecataWithBlood(av.game(), p))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> isActiveInPlayAlly(game, p)
                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(p.get(Attributes.EFFECT_LEVEL)))
                                .ifPresent(provider -> actionView.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(h -> isReadyControlledHecataWithBlood(game, provider, h))
                                        .ifPresent(hecata -> {
                                            StandardGameActions.payBlood(hecata, 1);
                                            incrementCurrentActionBleed(game, 1);
                                        }))));
    }

    private static boolean isOtherUnlockedBoneShambler(Game game, View provider, View other) {
        return other != null
                && !other.id().equals(provider.id())
                && isReady().test(game, other)
                && !other.isAnyContested()
                && !other.optionalBoolean(Attributes.LOCKED, false)
                && provider.controllerId().equals(other.controllerId())
                && CARD_BONE_SHAMBLER.equals(other.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static List<UUID> otherUnlockedBoneShamblers(Game game, View provider) {
        if (game == null || provider == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isOtherUnlockedBoneShambler(game, provider, v))
                .map(View::id)
                .toList();
    }

    private static boolean isReadyControlledHecataWithBlood(Game game, View provider, View vamp) {
        return vamp != null
                && isReady().test(game, vamp)
                && !vamp.isAnyContested()
                && provider.controllerId().equals(vamp.controllerId())
                && isVampire().test(game, vamp)
                && hasClan(Clan.HECATA).test(game, vamp)
                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1;
    }

    private static List<UUID> readyControlledHecataWithBlood(Game game, View provider) {
        if (game == null || provider == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReadyControlledHecataWithBlood(game, provider, v))
                .map(View::id)
                .toList();
    }

    private static void incrementCurrentActionBleed(Game game, int delta) {
        game.view().currentAction().ifPresent(action -> action.set(
                Attributes.BLEED_AMOUNT,
                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + delta));
    }

    // -------------------------------------------------------------------------
    // 17. 100254 — Brigitte Gebauer
    // -------------------------------------------------------------------------

    private static CardBuilder brigitteGebauer(String id) {
        return AllyCardHelpers.allyBase(id, "Brigitte Gebauer", SUBTYPE_WRAITH, 3, 1, 2, true,
                        CLAN_GIOVANNI, 0, 3, vampireOfClan(Clan.GIOVANNI), readyWithPool(3))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Brigitte Gebauer: Lock for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Brigitte Gebauer"))
                        .assignable(isMinion())
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                                hasNoBlockingMinion()))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .usable((game, provider, subject) -> game.view().currentAction()
                                .map(a -> a.optionalId(Attributes.BRIGITTE_BLEED_ALLY).isEmpty())
                                .orElse(false))
                        .evaluate((game, av) -> av.provider()
                                .filter(b -> isActiveInPlayAlly(game, b)
                                        && !b.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(brigitte -> {
                                    brigitte.set(Attributes.LOCKED, true);
                                    game.view().currentAction()
                                            .ifPresent(a -> a.set(Attributes.BRIGITTE_BLEED_ALLY, brigitte.id()));
                                })));
    }

    // -------------------------------------------------------------------------
    // 18. 100259 — The Bruisers
    // -------------------------------------------------------------------------

    private static CardBuilder theBruisers(String id) {
        return AllyCardHelpers.allyBase(id, "The Bruisers", SUBTYPE_MORTAL, 2, 2, 0, true,
                        CLAN_BRUJAH_ANTITRIBU, 0, 3, vampireOfClan(Clan.BRUJAH_ANTITRIBU), readyWithPool(3))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("The Bruisers: Burn Prey Location")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(loc -> isPreyLocation(game, action.actingPlayerId(), loc))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location controlled by your prey to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isPreyLocation(av.game(), s.controllerId(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views()
                                        .anyMatch(v -> isPreyLocation(game, s.controllerId(), v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isPreyLocation(Game game, UUID ctrlId, View loc) {
        UUID preyId = activePreyId(game, ctrlId);
        return preyId != null
                && loc != null
                && loc.isInPlay()
                && !loc.isAnyContested()
                && isLocationView(loc)
                && preyId.equals(loc.controllerId());
    }

    // -------------------------------------------------------------------------
    // 19. 100276 — Caiaphas Smith
    // -------------------------------------------------------------------------

    private static CardBuilder caiaphasSmith(String id) {
        // Post-combat burn of any blocking vampire is wired in CombatStateSupport.
        return AllyCardHelpers.allyBase(id, "Caiaphas Smith", SUBTYPE_MORTAL, 2, 1, 0, true,
                        null, 0, 1, isMinion(), readyWithPool(1))
                .cannotBleed()
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .trigger(TriggerDefinitionBuilder.create(id + ":predator_control")
                        .name("Caiaphas Smith: Predator Takes Control If Unlocked at Start of Turn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .priority(TriggerPriority.BEFORE_STANDARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(c -> isActiveInPlayAlly(game, c)
                                        && !c.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(caiaphas -> {
                                    PlayerView ctrl = game.view().player(caiaphas.controllerId());
                                    if (ctrl == null) {
                                        return;
                                    }
                                    PlayerView pred = ctrl.predator();
                                    if (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())) {
                                        StandardGameActions.transferPermanentControl(game, caiaphas, pred);
                                        game.reconcile();
                                    }
                                })));
    }

    // -------------------------------------------------------------------------
    // 20. 100298 — Carlton Van Wyk
    // -------------------------------------------------------------------------

    private static CardBuilder carltonVanWyk(String id) {
        return AllyCardHelpers.allyBase(id, "Carlton Van Wyk", SUBTYPE_MORTAL, 2, 0, 0, true,
                        null, 0, 2, isMinion(), readyWithPool(2))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, false, null))
                .combatEffect(CombatEffectDefinition.builder(id + ":dodge_combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .build()))
                .actionModifier(interceptVsVampiresModifier(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_diablerist")
                        .name("Carlton Van Wyk: Burn Self to Burn Diablerist")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveAllyControlledBy(game, provider, player)
                                && !eligibleRecentDiablerists(game, player).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire who committed diablerie since your last turn to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.controller() instanceof PlayerView player
                                        ? eligibleRecentDiablerists(av.game(), player)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(carlton -> isActiveInPlayAlly(game, carlton))
                                .ifPresent(carlton -> {
                                    if (!(av.controller() instanceof PlayerView player)) {
                                        return;
                                    }
                                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (targetId == null
                                            || !eligibleRecentDiablerists(game, player).contains(targetId)) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, carlton);
                                    game.queue().push(Events.changeMinionRegion(
                                            targetId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                })));
    }

    private static List<UUID> eligibleRecentDiablerists(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        return parseUuidList(player.optionalString(Attributes.RECENT_DIABLERIE_VAMPIRES).orElse("")).stream()
                .distinct()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v))
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // 21. 102234 — City Star Taxi
    // -------------------------------------------------------------------------

    private static CardBuilder cityStarTaxi(String id) {
        return AllyCardHelpers.allyBase(id, "City Star Taxi", SUBTYPE_MORTAL, 2, 0, 0, false,
                        CLAN_RAVNOS, 0, 3, vampireOfClan(Clan.RAVNOS), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("City Star Taxi: Lock for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from City Star Taxi"))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(isActingMinion())
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(taxi -> isActiveInPlayAlly(game, taxi))
                                .ifPresent(taxi -> taxi.set(Attributes.LOCKED, true))));
    }

    // -------------------------------------------------------------------------
    // 22. 100429 — Corrupt Construction
    // -------------------------------------------------------------------------

    private static CardBuilder corruptConstruction(String id) {
        String rfgPromptId = id + ":rfg_for_life";
        GameActionDefinition rfgPrompt = GameActionDefinitionBuilder.create(rfgPromptId)
                .name("Corrupt Construction: Remove Ally, Retainer, or Vampire Cards for Life")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                        .description("Choose ally, retainer, or vampire cards from your ash heap or hand to remove for +1 life each")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP, Region.HAND)
                        .selections(0, 99)
                        .candidates(av -> corruptRemovableCardIds(av.game(), av.controllerId()))
                        .build())
                .evaluate(AllyShard1StubHelpersAtoC::resolveCorruptConstructionRfg)
                .build();

        AttributeEffect strengthPerLife = new AttributeEffect() {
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
                int life = host != null ? Math.max(0, host.optionalInteger(Attributes.LIFE, 0)) : 0;
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + life), "Corrupt Construction (+" + life + " strength)");
            }
        };

        return CardBuilder.create(id)
                .name("Corrupt Construction")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(1)
                .strength(0)
                .bleed(0)
                .disciplines("vic")
                .poolCost(1)
                .attributeEffect(strengthPerLife)
                .providedGameAction(rfgPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveCorruptRecruit(
                                        game, action, null, Attributes.EFFECT_LEVEL_INFERIOR, rfgPromptId)))
                        .assignable(vampireWith("vic"))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveCorruptRecruit(
                                        game, action, 2, Attributes.EFFECT_LEVEL_SUPERIOR, rfgPromptId)))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play")
                        .name("Corrupt Construction: Remove Cards for Life on Enter Play")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlayAlly(game, ally))
                                .ifPresent(ally -> triggerCorruptEnterPlay(
                                        game, ally, ally.controllerId(), null, rfgPromptId))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Corrupt Construction: Clear Enter-Play Flag on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(ally -> ally.set(CORRUPT_ENTER_PROMPTED, (String) null))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_decay")
                        .name("Corrupt Construction: Unlock Phase Burn 1 Life")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlayAlly(game, ally))
                                .ifPresent(ally -> {
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })));
    }

    private static void resolveCorruptRecruit(
            Game game, ActionView action, Integer lifeOverride, String effectLevel, String rfgPromptId) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        StandardGameActions.resolveRecruitAllyAction(
                game, action, 0, 1, false, lifeOverride, null, null, effectLevel);
        action.sourceCard().ifPresent(ally -> triggerCorruptEnterPlay(
                game, ally, action.actingPlayerId(), action.id(), rfgPromptId));
    }

    private static void triggerCorruptEnterPlay(
            Game game, View ally, UUID ctrlId, UUID parentActionId, String rfgPromptId) {
        if (ally == null || ctrlId == null || !ally.isInPlay()
                || ally.optionalBoolean(CORRUPT_ENTER_PROMPTED, false)) {
            return;
        }
        ally.set(CORRUPT_ENTER_PROMPTED, true);
        if (!corruptRemovableCardIds(game, ctrlId).isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, rfgPromptId, ctrlId, ally.id(), parentActionId);
        }
    }

    private static void resolveCorruptConstructionRfg(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View ally = av.subject().filter(View::isInPlay).orElse(null);
        if (ctrl != null && ally != null) {
            int removed = 0;
            for (UUID cid : parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                if (!game.hasView(cid)) {
                    continue;
                }
                View card = game.getView(cid);
                Region reg = card.optionalEnum(Attributes.REGION, Region.class, null);
                boolean owned = (reg == Region.ASH_HEAP || reg == Region.HAND)
                        && ctrl.id().equals(card.optionalId(Attributes.OWNER)
                                .or(() -> card.optionalId(Attributes.CONTROLLER)).orElse(null));
                if (owned && isAllyRetainerOrVampireCard(card)) {
                    card.moveTo(Region.REMOVED);
                    removed++;
                }
            }
            if (removed > 0) {
                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + removed);
            }
            if (ally.optionalInteger(Attributes.LIFE, 0) <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, ally);
            }
            ctrl.reconcile();
            game.reconcile();
        }
        completeParentFollowUp(game, av);
    }

    private static List<UUID> corruptRemovableCardIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        ctrl.ashHeap().stream().filter(AllyShard1StubHelpersAtoC::isAllyRetainerOrVampireCard)
                .map(View::id).forEach(ids::add);
        ctrl.hand().stream().filter(AllyShard1StubHelpersAtoC::isAllyRetainerOrVampireCard)
                .map(View::id).forEach(ids::add);
        return ids;
    }

    private static boolean isAllyRetainerOrVampireCard(View v) {
        return v.optionalCard()
                .map(c -> c.isAlly() || c.isVampire() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // 23. 100434 — Courier
    // -------------------------------------------------------------------------

    private static CardBuilder courier(String id) {
        String discardPromptId = id + ":discard_choice";
        GameActionDefinition discardChoicePrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("Courier: Lock to Discard Top Card of Bled Methuselah's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Courier to discard the top card of the library")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("DISCARD", "Lock Courier and discard top card"),
                                new ArgumentPromptSpec.OptionItem("KEEP", "Keep top card on library")))
                        .build())
                .evaluate((game, av) -> {
                    View topCard = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    View courier = av.subject().filter(v -> isActiveInPlayAlly(game, v)).orElse(null);
                    if (topCard != null) {
                        topCard.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                    }
                    if ("DISCARD".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))
                            && courier != null
                            && !courier.optionalBoolean(Attributes.LOCKED, false)
                            && topCard != null
                            && topCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY) {
                        courier.set(Attributes.LOCKED, true);
                        UUID victimId = topCard.ownerId();
                        topCard.moveTo(Region.ASH_HEAP);
                        if (victimId != null && game.hasView(victimId)) {
                            game.view().player(victimId).reconcile();
                        }
                        game.reconcile();
                    }
                })
                .build();

        return AllyCardHelpers.allyBase(id, "Courier", SUBTYPE_MORTAL, 1, 0, 1, false,
                        CLAN_NOSFERATU_ANTITRIBU, 2, 0, vampireOfClan(Clan.NOSFERATU_ANTITRIBU), readyWithBlood(2))
                .actionModifier(interceptVsVampiresModifier(-1))
                .providedGameAction(discardChoicePrompt)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_discard")
                        .name("Courier: Look at Top Card of Bled Methuselah's Library")
                        .use()
                        .postActionUse()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.POST_ACTION),
                                noActiveGameAction(),
                                inActionState(ActionState.POST_ACTION),
                                hasImpulse(),
                                AllyShard1StubHelpersAtoC::isCourierPostBleedEligible))
                        .usable((game, provider, subject) -> isActiveAllyControlledBy(game, provider, subject)
                                && game.view().currentAction()
                                        .map(a -> !a.isUsedInAction(id + ":" + provider.id()))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            View courier = av.provider().filter(v -> isActiveInPlayAlly(game, v)).orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (courier == null || action == null) {
                                return;
                            }
                            PlayerView victim = bledTargetPlayer(game, action).orElse(null);
                            if (victim == null || victim.isOusted() || victim.library().isEmpty()) {
                                return;
                            }
                            action.markUsedInAction(id + ":" + courier.id());
                            CardView topCard = victim.library().getFirst();
                            topCard.set(Attributes.PRIVATE_PEEK_VIEWER, av.controllerId());
                            // [LSJ 20001102]: Need not be unlocked to peek; only offer lock-to-discard if unlocked.
                            if (!courier.optionalBoolean(Attributes.LOCKED, false)) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, discardPromptId, av.controllerId(), courier.id(), null,
                                        Map.of(Attributes.TARGET_CARD, topCard.id().toString()));
                            }
                        }));
    }

    private static boolean isCourierPostBleedEligible(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.BLEED
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                || !player.id().equals(action.actingPlayerId())) {
            return false;
        }
        return bledTargetPlayer(game, action)
                .filter(victim -> !victim.isOusted() && !victim.library().isEmpty())
                .isPresent();
    }

    private static Optional<PlayerView> bledTargetPlayer(Game game, ActionView action) {
        return action.targetPlayer()
                .or(() -> action.effectiveTargetPlayerId()
                        .filter(game::hasView)
                        .map(game.view()::player));
    }

    // -------------------------------------------------------------------------
    // 24. 100475 — Cry Wolf
    // -------------------------------------------------------------------------

    private static CardBuilder cryWolf(String id) {
        String enterCombatId = id + ":enter_combat";
        // Recruit-blocked torpor (GameEventHandler), mandatory enter-combat enforcement
        // (ActionModifier checking "100475:enter_combat"), and skip normal unlock (StandardTriggers)
        // are wired centrally in the engine.
        return CardBuilder.create(id)
                .name("Cry Wolf")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_WEREWOLF)
                .sect(Sect.ANARCH)
                .life(3)
                .strength(2)
                .bleed(0)
                .unique()
                .attributeEffect(Attributes.CRY_WOLF_MUST_ENTER_COMBAT, "true")
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 0, DamageType.NORMAL, false, PressDirection.EITHER))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(enterCombatId)
                        .name("Cry Wolf: Enter Combat")
                        .action(ActionDefinition.builder(enterCombatId)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by another Methuselah to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> otherMethuselahReadyMinions(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> !otherMethuselahReadyMinions(game, s).isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_if_locked")
                        .name("Cry Wolf: Burn If Locked During Unlock Phase")
                        .onPhaseEnd(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> isActiveInPlayAlly(game, ally)
                                        && ally.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(ally -> StandardGameActions.burnPermanentToAshHeap(game, ally))));
    }

    private static List<UUID> otherMethuselahReadyMinions(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && isReady().test(game, v)
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Shared Internal Helpers
    // -------------------------------------------------------------------------

    private static boolean isActiveInPlayAlly(Game game, View view) {
        return view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isActiveAllyControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayAlly(game, provider)
                && subject != null
                && subject.id().equals(provider.controllerId());
    }

    private static ActionModifier interceptVsVampiresModifier(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source != null && blocker != null
                        && source.id().equals(blocker.id())
                        && isActiveInPlayAlly(game, source)
                        && actor != null
                        && isVampire().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

    private static TriggerDefinitionBuilder mummyShuffleOnBurnTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create(id + ":shuffle_on_burn")
                .name(cardName + ": Shuffle Into Owner's Library When Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                        return;
                    }
                    trigger.source(game).ifPresent(mummy -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, mummy));
                });
    }

    private static void inflictNonAggravatedDamage(Game game, View target, int amount) {
        if (target == null || amount <= 0 || isImmuneToNonAggravatedDamage(target)) {
            return;
        }
        if (isAlly().test(game, target)) {
            int rem = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
        } else if (isImbued().test(game, target)) {
            int rem = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else if (isVampire().test(game, target)) {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

    private static boolean isImmuneToNonAggravatedDamage(View target) {
        return target.optionalBoolean(Attributes.IMMUNE_TO_NON_AGGRAVATED, false)
                || target.optionalCard()
                        .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                        .orElse(false);
    }

    private static List<UUID> readyControlledVampireIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && ctrlId.equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static List<UUID> handCardIds(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        return ctrl != null ? ctrl.hand().stream().map(View::id).toList() : List.of();
    }

    private static UUID activePreyId(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null || !game.hasView(ctrlId)) {
            return null;
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return null;
        }
        PlayerView prey = ctrl.prey();
        return prey != null && !prey.isOusted() ? prey.id() : null;
    }

    private static boolean isEquipmentView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Equipment"))
                .orElse(false);
    }

    private static boolean isRetainerView(View v) {
        return v.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static boolean isLocationView(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                .orElse(false);
    }

    private static int parseCardInt(Card card, String attr, int fallback) {
        if (card == null) {
            return fallback;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static List<UUID> parseUuidList(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        Set<UUID> seen = new LinkedHashSet<>();
        for (String token : csv.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    seen.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed entries
                }
            }
        }
        return new ArrayList<>(seen);
    }

    private static void completeParentFollowUp(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .ifPresent(action -> {
                    action.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().pushFirst(Events.resolveAction(action.id()));
                });
    }
}
