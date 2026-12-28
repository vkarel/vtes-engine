package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations and remediations for Action Cards Shard 8, Slice 1
 * ({@code 101672} <em>Sacrificial Lamb</em> through {@code 101761} <em>Shattering Crescendo</em>).
 */
public final class ActionShard8StubHelpersSaToSh {

    private static final String SACRIFICIAL_LAMB_EQUIP = "101672:equip";
    private static final String SCARLET_LORE_SEARCH = "101688:search_lib";
    private static final String SCHRECKNET_PEEK = "101690:peek";
    private static final String SCROUNGING_CHOOSE = "101700:choose";
    private static final String SHATTERING_DISCARD = "101759:discard";

    private ActionShard8StubHelpersSaToSh() {
    }

    static void resumeParentAction(Game game, UUID parentActionId) {
        if (game == null || parentActionId == null || !game.hasView(parentActionId)) {
            return;
        }
        ActionView parent = game.getView(parentActionId, ActionView.class);
        parent.set(Attributes.FOLLOWUP_DONE, true);
        parent.set("actionBodyResolved", true);
        game.queue().push(Events.resolveAction(parent.id()));
    }

    // =========================================================================
    // 1. 101672 Sacrificial Lamb
    // =========================================================================

    /**
     * Builds {@code Sacrificial Lamb} ({@code 101672}): 3 blood; {@code [obf]} burn own torpor
     * vampire or {@code [OBF]} {@code (D)} burn another Methuselah's torpor vampire (not diablerie),
     * gain capacity blood, and optionally transfer eligible equipment ({@code [LSJ 19970516]} Soul
     * Gem stays on victim; {@code [LSJ 20100423]} Byzar burn replacement yields no blood/equipment;
     * {@code [ANK 20210124]} fizzles if target left torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sacrificialLamb(String id) {
        BiPredicate<View, View> ownTorporVamp = (actor, v) -> actor != null && v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v)
                && Objects.equals(actor.controllerId(), v.controllerId());
        BiPredicate<View, View> otherTorporVamp = (actor, v) -> actor != null && v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v)
                && !Objects.equals(actor.controllerId(), v.controllerId());
        return CardBuilder.create(id)
                .name("Sacrificial Lamb")
                .type(CardTypes.ACTION)
                .disciplines("obf")
                .bloodCost(3)
                .gameAction(sacrificialLambMode(false, vampireWith("obf"), ownTorporVamp,
                        "Choose a vampire in torpor that you control to burn"))
                .gameAction(sacrificialLambMode(true, vampireWithSuperior("obf"), otherTorporVamp,
                        "Choose a vampire in another Methuselah's torpor region to burn"))
                .providedGameAction(GameActionDefinitionBuilder.create(SACRIFICIAL_LAMB_EQUIP)
                        .name("Sacrificial Lamb: Transfer Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose equipment from the burned vampire to transfer (optional)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(0, Integer.MAX_VALUE)
                                .candidates(av -> {
                                    UUID actorId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                                    UUID victimId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (actorId == null || victimId == null
                                            || !av.game().hasView(actorId) || !av.game().hasView(victimId)) {
                                        return List.of();
                                    }
                                    return transferableEquipmentIds(
                                            av.game(), av.game().getView(actorId), av.game().getView(victimId));
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID actorId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                            UUID victimId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (actorId != null && victimId != null
                                    && game.hasView(actorId) && game.hasView(victimId)) {
                                View actor = game.getView(actorId);
                                View victim = game.getView(victimId);
                                List<UUID> chosenIds = ActionCardHelpers.parseUuidCsv(
                                        av.optionalString(Attributes.TARGET_CARD).orElse(null));
                                List<View> toTransfer = new ArrayList<>();
                                for (UUID eqId : chosenIds) {
                                    if (game.hasView(eqId)) {
                                        View eq = game.getView(eqId);
                                        if (victim.id().equals(eq.attachedToId().orElse(null))
                                                && isTransferableEquipment(game, actor, eq)) {
                                            victim.detachView(eq);
                                            toTransfer.add(eq);
                                        }
                                    }
                                }
                                executeSacrificialLambBurnAndGain(game, actor, victim, toTransfer);
                            }
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder sacrificialLambMode(
            boolean directed,
            BiPredicate<Game, View> assignable,
            BiPredicate<View, View> targetFilter,
            String description) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(directed)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            View victim = action.targetMinion()
                                    .filter(v -> targetFilter.test(actor, v))
                                    .orElse(null);
                            if (victim == null) {
                                return; // [ANK 20210124] fizzle if left torpor
                            }
                            // [LSJ 20100423]: if burn is replaced (e.g. Byzar), no blood gained & no equipment transferred
                            if (victim.interceptBurnReplacement(Region.ASH_HEAP)) {
                                game.reconcile();
                                return;
                            }
                            List<UUID> transferable = transferableEquipmentIds(game, actor, victim);
                            if (!transferable.isEmpty()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, SACRIFICIAL_LAMB_EQUIP, action.actingPlayerId(), action.actingPlayerId(),
                                        action.id(), Map.of(
                                                Attributes.ACTING_MINION, actor.id().toString(),
                                                Attributes.TARGET_MINION, victim.id().toString()));
                                return;
                            }
                            executeSacrificialLambBurnAndGain(game, actor, victim, List.of());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description(description)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> targetFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(3), ActionCardHelpers.existsActorScopedView(targetFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isTransferableEquipment(Game game, View actor, View eq) {
        if (eq == null || !eq.isInPlay() || eq.isAnyContested()
                || !ActionCardHelpers.isNonLocationEquipment(eq)) {
            return false;
        }
        // [LSJ 19970516]: Soul Gem of Etrius (101832) cannot be transferred and resolves on victim burn.
        if (net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                .isDiablerieTransferForbidden(eq)) {
            return false;
        }
        return LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, actor);
    }

    private static List<UUID> transferableEquipmentIds(Game game, View actor, View victim) {
        return victim.attachedViews().stream()
                .filter(eq -> isTransferableEquipment(game, actor, eq))
                .map(View::id)
                .toList();
    }

    private static void executeSacrificialLambBurnAndGain(
            Game game, View actor, View victim, List<View> detachedEquipment) {
        int victimCap = Math.max(0, victim.integerValue(Attributes.CAPACITY, 0).value());
        game.queue().push(Events.changeMinionRegion(victim.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        if (actor.isInPlay() && !actor.isAnyContested()) {
            if (victimCap > 0) {
                StandardGameActions.gainBloodCapped(actor, victimCap);
            }
            for (View eq : detachedEquipment) {
                if (LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, actor)) {
                    LibraryCardSupport.transferEquipmentOrRetainer(game, eq, actor);
                } else {
                    StandardGameActions.burnPermanentToAshHeap(game, eq);
                }
            }
        } else {
            for (View eq : detachedEquipment) {
                StandardGameActions.burnPermanentToAshHeap(game, eq);
            }
        }
        game.view().appendCurrentActionLogDetail(
                "Burned " + victim.optionalCard().map(Card::name).orElse("vampire")
                        + " (+" + victimCap + " blood, not diablerie)");
        game.reconcile();
    }

    // =========================================================================
    // 2. 101680 Sanguine Instruction
    // =========================================================================

    /**
     * Builds {@code Sanguine Instruction} ({@code 101680}): {@code +1} stealth undirected; choose
     * a Discipline the acting vampire has at superior and attach to a ready vampire of the same
     * clan who does not have that Discipline at superior (+1 level in that Discipline and +1 capacity).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sanguineInstruction(String id) {
        return CardBuilder.create(id)
                .name("Sanguine Instruction")
                .type(CardTypes.ACTION)
                .attributeEffect(Attributes.CAPACITY, 1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                        DisciplineLevel base = DisciplineLevel.NONE;
                        if (current != null && current.value() != null && !current.value().isBlank()) {
                            try {
                                base = DisciplineLevel.valueOf(current.value().trim().toUpperCase());
                            } catch (IllegalArgumentException ignored) {
                                base = DisciplineLevel.NONE;
                            }
                        }
                        DisciplineLevel upgraded = base == DisciplineLevel.NONE
                                ? DisciplineLevel.INFERIOR
                                : DisciplineLevel.SUPERIOR;
                        return current != null
                                ? current.alter(upgraded.name(), "Sanguine Instruction")
                                : net.vekn.vtes.views.Value.of(upgraded.name(), "Sanguine Instruction");
                    }

                    @Override
                    public boolean appliesTo(String attribute, View provider, View host) {
                        if (provider == null || attribute == null || !Disciplines.ALL.contains(attribute)) {
                            return false;
                        }
                        Game game = host != null ? host.game() : provider.game();
                        if (!provider.isInPlay() || provider.isAnyContested()
                                || (game != null && CombatModifier.isPermanentSuppressed(game, provider))) {
                            return false;
                        }
                        return attribute.equalsIgnoreCase(provider.optionalString(Attributes.OPTION).orElse(""));
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    String disc = action.optionalString(Attributes.OPTION).orElse("");
                                    if (disc.isBlank()
                                            || effectiveDisciplineLevel(actor, disc) != DisciplineLevel.SUPERIOR) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(t -> isEligibleSanguineTarget(game, actor, t, disc))
                                            .ifPresent(target -> {
                                                ActionCardHelpers.attachActionCardToView(
                                                        game, action, target, c -> c.set(Attributes.OPTION, disc));
                                                game.view().appendCurrentActionLogDetail(
                                                        "Granted +1 " + disc + " and +1 capacity");
                                            });
                                }))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a superior Discipline to teach")
                                .options(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    for (String d : Disciplines.ALL) {
                                        if (effectiveDisciplineLevel(actor, d) == DisciplineLevel.SUPERIOR
                                                && hasEligibleSanguineTarget(av.game(), actor, d)) {
                                            items.add(new ArgumentPromptSpec.OptionItem(d, d));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire of the same clan without superior in that Discipline")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    String disc = av.optionalString(Attributes.OPTION).orElse("");
                                    if (actor == null || disc.isBlank()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isEligibleSanguineTarget(av.game(), actor, v, disc))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            for (String d : Disciplines.ALL) {
                                if (effectiveDisciplineLevel(subject, d) == DisciplineLevel.SUPERIOR
                                        && hasEligibleSanguineTarget(game, subject, d)) {
                                    return true;
                                }
                            }
                            return false;
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean hasEligibleSanguineTarget(Game game, View actor, String disc) {
        return game.views().anyMatch(v -> isEligibleSanguineTarget(game, actor, v, disc));
    }

    private static boolean isEligibleSanguineTarget(Game game, View actor, View target, String disc) {
        if (actor == null || target == null || actor.id().equals(target.id())
                || !target.isInPlay() || target.isAnyContested()
                || !isReady().test(game, target) || !isVampire().test(game, target)) {
            return false;
        }
        Clan actorClan = evaluatedClan(actor).orElse(null);
        if (actorClan == null || !hasClan(actorClan).test(game, target)) {
            return false;
        }
        return effectiveDisciplineLevel(target, disc) != DisciplineLevel.SUPERIOR;
    }

    // =========================================================================
    // 3. 101688 Scarlet Lore (Remediated)
    // =========================================================================

    /**
     * Builds {@code Scarlet Lore} ({@code 101688}): {@code [myt]} resolution-time library search
     * for a minion card (excl. Master/Event), reveal, shuffle, place on top; {@code [MYT]} move to
     * hand; {@code [nec]} move chosen minion card from ash heap to hand (revalidated at resolution).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scarletLore(String id) {
        return CardBuilder.create(id)
                .name("Scarlet Lore")
                .type(CardTypes.ACTION)
                .disciplines("myt nec")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(CardView.class::isInstance)
                                            .map(CardView.class::cast)
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isMinionLibraryCard(v))
                                            .ifPresent(card -> {
                                                ActionCardHelpers.moveCardToTopOfLibrary(ctrl, card);
                                                game.view().appendCurrentActionLogDetail(
                                                        "Moved " + card.optionalCard().map(Card::name).orElse("minion card")
                                                                + " from ash heap to top of library");
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion card from your ash heap to move to the top of your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    return p.ashHeap().stream()
                                            .filter(ActionShard8StubHelpersSaToSh::isMinionLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(2), (game, subject) -> game != null && subject != null
                                && game.view().player(subject.controllerId()).ashHeap().stream()
                                .anyMatch(ActionShard8StubHelpersSaToSh::isMinionLibraryCard)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(scarletLoreLibraryMode(1, vampireWith("myt")))
                .gameAction(scarletLoreLibraryMode(2, vampireWithSuperior("myt")))
                .providedGameAction(GameActionDefinitionBuilder.create(SCARLET_LORE_SEARCH)
                        .name("Scarlet Lore: Search Library for Minion Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion card from your library (or leave empty to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    return p.library().stream()
                                            .filter(ActionShard8StubHelpersSaToSh::isMinionLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            CardView chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(id2 -> game.getView(id2))
                                    .filter(CardView.class::isInstance)
                                    .map(CardView.class::cast)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                            && ctrl.id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isMinionLibraryCard(c))
                                    .orElse(null);
                            ctrl.shuffle(ctrl.library());
                            if (chosen != null) {
                                String name = chosen.optionalCard().map(Card::name).orElse("minion card");
                                game.view().set(Attributes.LAST_REVEALED_CARD, name);
                                ActionCardHelpers.moveCardToTopOfLibrary(ctrl, chosen);
                                game.view().appendCurrentActionLogDetail("Revealed and placed " + name + " on top of library");
                            }
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder scarletLoreLibraryMode(
            int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            if (ctrl.library().isEmpty()) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game, SCARLET_LORE_SEARCH, ctrl.id(), ctrl.id(), action.id());
                        }))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), (game, subject) -> game != null && subject != null
                        && !game.view().player(subject.controllerId()).library().isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isMinionLibraryCard(View v) {
        return v != null && v.optionalCard()
                .map(c -> {
                    if (c.isCrypt()) {
                        return false;
                    }
                    String type = c.get(Card.TYPE);
                    return type != null && !type.isBlank()
                            && !"Master".equalsIgnoreCase(type)
                            && !"Event".equalsIgnoreCase(type);
                })
                .orElse(false);
    }

    // =========================================================================
    // 4. 101690 SchreckNET (Remediated)
    // =========================================================================

    /**
     * Builds {@code SchreckNET} ({@code 101690}): Nosferatu {@code +1} stealth undirected put in
     * play; whenever a referendum passes, controller may lock SchreckNET to privately look at any
     * Methuselah's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder schreckNet(String id) {
        return CardBuilder.create(id)
                .name("SchreckNET")
                .type(CardTypes.ACTION)
                .clan("Nosferatu")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.integerValue(Attributes.CAPACITY, 0).value() >= 6) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":ref_passed")
                        .name("SchreckNET: Referendum Passed Peek")
                        .onReferendumResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(true)
                        .condition((game, trigger) -> trigger.source(game)
                                .map(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src)
                                        && !src.optionalBoolean(Attributes.LOCKED, false))
                                .orElse(false))
                        .effect((game, trigger, context) -> {
                            if (context.referendumOutcome().orElse(null) != ReferendumOutcome.PASSED) {
                                return;
                            }
                            trigger.source(game).ifPresent(src -> {
                                if (!src.isInPlay() || src.isAnyContested()
                                        || CombatModifier.isPermanentSuppressed(game, src)
                                        || src.optionalBoolean(Attributes.LOCKED, false)) {
                                    return;
                                }
                                StandardGameActions.openFollowUpPrompt(
                                        game, SCHRECKNET_PEEK, src.controllerId(), src.id(), null);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SCHRECKNET_PEEK)
                        .name("SchreckNET: Lock to Look at a Methuselah's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose hand to view (or leave empty to decline)")
                                .entityTypes(EntityType.PLAYER)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View src = av.subject().orElse(null);
                            if (src == null || !src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)
                                    || src.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            src.set(Attributes.LOCKED, true);
                            PlayerView peeker = game.view().player(av.controllerId());
                            peeker.set(Attributes.PEEKED_HAND_PLAYER_ID, targetId);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 6. 101700 Scrounging (Remediated)
    // =========================================================================

    /**
     * Builds {@code Scrounging} ({@code 101700}): Nosferatu {@code +1} stealth undirected; at
     * resolution privately look at top 3 cards of library, move 0–2 to hand and rest to ash heap,
     * then discard down to hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scrounging(String id) {
        return CardBuilder.create(id)
                .name("Scrounging")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    List<CardView> top3 = ctrl.library().stream().limit(3).toList();
                                    if (top3.isEmpty()) {
                                        return;
                                    }
                                    String csv = String.join(",", top3.stream().map(v -> v.id().toString()).toList());
                                    for (CardView c : top3) {
                                        c.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SCROUNGING_CHOOSE, ctrl.id(), ctrl.id(), action.id(),
                                            Map.of(Attributes.TARGET_CARD, csv));
                                }))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SCROUNGING_CHOOSE)
                        .name("Scrounging: Choose up to 2 Cards for Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose up to 2 of the top 3 library cards to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 2)
                                .candidates(av -> ActionCardHelpers.parseUuidCsv(
                                        av.optionalString(Attributes.TARGET_CARD).orElse(null)))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> topIds = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(null));
                            Set<UUID> keep = new LinkedHashSet<>(ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD_2).orElse(null)));
                            int kept = 0;
                            for (UUID cid : topIds) {
                                if (!game.hasView(cid)) {
                                    continue;
                                }
                                View cv = game.getView(cid);
                                cv.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                if (cv.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY) {
                                    continue;
                                }
                                if (keep.contains(cid) && kept < 2) {
                                    cv.moveTo(Region.HAND);
                                    kept++;
                                }
                            }
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            game.view().appendCurrentActionLogDetail(
                                    "Scrounging: moved " + kept + " to hand and shuffled library");
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 7. 101713 Seeds of Corruption (BANNED)
    // =========================================================================

    /**
     * Builds {@code Seeds of Corruption} ({@code 101713}, banned): 2 blood, {@code +1} stealth
     * {@code (D)} attach to prey's vampire (action-attempt burn &amp; special-ability suppression
     * enforced in {@code ActionView}/{@code CardRequirements}); any vampire may take a {@code +1}
     * stealth undirected action to add a counter, burning on the 2nd resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder seedsOfCorruption(String id) {
        BiPredicate<View, View> preyVamp = (actor, v) -> {
            if (actor == null || v == null || actor.game() == null) {
                return false;
            }
            PlayerView prey = actor.game().view().player(actor.controllerId()).prey();
            if (prey == null || prey.isOusted()) {
                return false;
            }
            Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (r == Region.READY || r == Region.TORPOR)
                    && !v.isAnyContested()
                    && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && isVampire().test(actor.game(), v);
        };
        return CardBuilder.create(id)
                .name("Seeds of Corruption")
                .type(CardTypes.ACTION)
                .disciplines("tha")
                .bloodCost(2)
                .banned()
                .survivesZeroCounters()
                .gameAction(seedsOfCorruptionMode(false, vampireWith("tha"), preyVamp))
                .gameAction(seedsOfCorruptionMode(true, vampireWithSuperior("tha"), preyVamp))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Seeds of Corruption: Add Counter / Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (!src.isInPlay() || src.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, src)) {
                                        return;
                                    }
                                    int next = src.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                    if (next >= 2) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    } else {
                                        src.set(Attributes.COUNTERS, next);
                                    }
                                    game.reconcile();
                                })))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    private static GameActionDefinitionBuilder seedsOfCorruptionMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<View, View> preyVamp) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> preyVamp.test(actor, t))
                                    .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                            game, action, target, c -> {
                                                c.set(Attributes.EFFECT_LEVEL,
                                                        superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                                : Attributes.EFFECT_LEVEL_INFERIOR);
                                            }));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire controlled by your prey to receive Seeds of Corruption")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> preyVamp.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsActorScopedView(preyVamp)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 8. 101716 Sense Death (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sense Death} ({@code 101716}): {@code [ani]} {@code (D)} enter combat with
     * another Methuselah's younger ready vampire (revalidated at resolution); {@code [val]}
     * {@code (D)} enter combat with another Methuselah's ready minion + optional press;
     * {@code [VAL]} + optional press and optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseDeath(String id) {
        BiPredicate<View, View> otherPlayerYoungerVamp = (actor, v) -> actor != null && v != null
                && !Objects.equals(actor.controllerId(), v.controllerId())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && CardRequirements.effectiveCapacityForCardController(actor.game(), v, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId());
        BiPredicate<View, View> otherPlayerMinion = (actor, v) -> actor != null && v != null
                && !Objects.equals(actor.controllerId(), v.controllerId())
                && isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested();
        return CardBuilder.create(id)
                .name("Sense Death")
                .type(CardTypes.ACTION)
                .disciplines("ani val")
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (action.targetMinion()
                                            .filter(t -> otherPlayerYoungerVamp.test(actor, t))
                                            .isPresent()) {
                                        StandardGameActions.resolveEnterCombatAction(game, action);
                                    }
                                }))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherPlayerYoungerVamp)
                                .withDescription("Choose a younger ready vampire controlled by another Methuselah to enter combat with"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherPlayerYoungerVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherPlayerMinion)
                                .withDescription("Choose a ready minion controlled by another Methuselah to enter combat with"))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherPlayerMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherPlayerMinion)
                                .withDescription("Choose a ready minion controlled by another Methuselah to enter combat with"))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherPlayerMinion)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 9. 101720 Sense Vitality (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sense Vitality} ({@code 101720}): {@code [for]} add 2 blood to ready vampire
     * with &le;1 blood; {@code [val]}/{@code [VAL]} {@code +1} stealth dynamic-directed torpor rescue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseVitality(String id) {
        BiPredicate<Game, View> torporVamp = (g, v) -> v != null
                && !v.isAnyContested()
                && isVampire().test(g, v)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR;
        return CardBuilder.create(id)
                .name("Sense Vitality")
                .type(CardTypes.ACTION)
                .disciplines("for val")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay() && !actor.isAnyContested()) {
                                        StandardGameActions.gainBloodCapped(actor, 2);
                                        game.view().appendCurrentActionLogDetail("Acting vampire gained up to 2 blood");
                                    }
                                }))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 0, vampireWith("val"), torporVamp))
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 1, vampireWithSuperior("val"), torporVamp));
    }

    // =========================================================================
    // 10. 101721 Sensory Deprivation
    // =========================================================================

    /**
     * Builds {@code Sensory Deprivation} ({@code 101721}): 3 blood; {@code [chi]} {@code (D)} burn
     * a retainer or attach to an ally; {@code [CHI]} {@code (D)} attach to a vampire in play
     * (ready or torpor, locked or unlocked per {@code [PIB 20150111]}); host does not unlock as
     * normal ({@code [LSJ 20050114]} infernal unlock allowed); burns when acting vampire leaves ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sensoryDeprivation(String id) {
        BiPredicate<Game, View> allyOrRetainer = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && ((isAlly().test(g, v) && isReady().test(g, v))
                || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE)));
        BiPredicate<Game, View> inPlayVamp = (g, v) -> v != null && !v.isAnyContested()
                && isVampire().test(g, v)
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR);
        return CardBuilder.create(id)
                .name("Sensory Deprivation")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(3)
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> allyOrRetainer.test(game, t))
                                        .ifPresent(target -> {
                                            if (CardTypes.RETAINER.equalsIgnoreCase(target.get(Card.TYPE))) {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            } else if (action.actingMinion().optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                                ActionCardHelpers.attachActionCardToView(game, action, target,
                                                        c -> c.set(Attributes.ACTING_MINION, action.actingMinionId()));
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a retainer to burn or a ready ally to receive Sensory Deprivation")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> allyOrRetainer.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(3), existsViewMatching(allyOrRetainer)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> inPlayVamp.test(game, t))
                                        .ifPresent(target -> {
                                            if (action.actingMinion().optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                                ActionCardHelpers.attachActionCardToView(game, action, target,
                                                        c -> c.set(Attributes.ACTING_MINION, action.actingMinionId()));
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in play to receive Sensory Deprivation")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inPlayVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyWithBlood(3), existsViewMatching(inPlayVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_caster_leave")
                        .name("Sensory Deprivation: Burn When Acting Vampire Leaves Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (src.isInPlay()
                                    && context.subjectId() != null
                                    && context.subjectId().equals(src.optionalId(Attributes.ACTING_MINION).orElse(null))) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        })));
    }

    // =========================================================================
    // 11. 101722 Sensory Overload (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sensory Overload} ({@code 101722}): 1 blood {@code (D)} attach to ready minion
     * (continuous {@code CANNOT_ACT} and {@code CANNOT_BLOCK}); burns at host's discard phase
     * ({@code [chi]}) or controller's unlock phase ({@code [CHI]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sensoryOverload(String id) {
        BiPredicate<Game, View> readyMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReady().test(g, v);
        return CardBuilder.create(id)
                .name("Sensory Overload")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(1)
                .attributeEffect(Attributes.CANNOT_ACT, "true")
                .attributeEffect(Attributes.CANNOT_BLOCK, "true")
                .gameAction(sensoryOverloadMode(false, vampireWith("chi"), readyMinion))
                .gameAction(sensoryOverloadMode(true, vampireWithSuperior("chi"), readyMinion))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (src.isInPlay() && !src.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, src)
                                    && !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            src.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                    && src.attachedTo().map(h -> Objects.equals(
                                            h.controllerId(), game.view().activePlayerId())).orElse(false)) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (src.isInPlay() && !src.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, src)
                                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            src.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                    && Objects.equals(src.controllerId(), game.view().activePlayerId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        })));
    }

    private static GameActionDefinitionBuilder sensoryOverloadMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<Game, View> readyMinion) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyMinion.test(game, t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> {
                                            c.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            c.set(Attributes.EFFECT_LEVEL,
                                                    superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                            : Attributes.EFFECT_LEVEL_INFERIOR);
                                        }))))
                .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion)
                        .withDescription("Choose a ready minion to receive Sensory Overload"))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(readyMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 12. 101731 Set's Curse
    // =========================================================================

    /**
     * Builds {@code Set's Curse} ({@code 101731}): 2 blood {@code +1} stealth {@code (D)};
     * {@code [ser]} burn ready ally or retainer, {@code [SER]} burn in-play vampire cap &le; 2;
     * if target leaves play ({@code [ANK 20190422]} Ilomba / {@code [ANK 20200813]} Kherebutu),
     * enters play as 3-life, 2-strength, 0-bleed animal ally (cost 0 in play {@code [LSJ 20080804]},
     * cannot play action cards or have/use equipment or retainers).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder setsCurse(String id) {
        BiPredicate<Game, View> allyOrRetainer = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && ((isAlly().test(g, v) && isReady().test(g, v))
                || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE)));
        BiPredicate<Game, View> smallVamp = (g, v) -> v != null && !v.isAnyContested()
                && isVampire().test(g, v)
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                && v.integerValue(Attributes.CAPACITY, 0).value() <= 2;
        return CardBuilder.create(id)
                .name("Set's Curse")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .bloodCost(2)
                .attributeEffect(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, "true")
                .attributeEffect(Attributes.CANNOT_PLAY_ACTION_CARDS, "true")
                .gameAction(setsCurseMode(vampireWith("ser"), allyOrRetainer,
                        "Choose a ready ally or retainer to burn for Set's Curse"))
                .gameAction(setsCurseMode(vampireWithSuperior("ser"), smallVamp,
                        "Choose a vampire of capacity 2 or less to burn for Set's Curse"));
    }

    private static GameActionDefinitionBuilder setsCurseMode(
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> targetFilter,
            String description) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(t -> targetFilter.test(game, t))
                                .ifPresent(target -> {
                                    if (isVampire().test(game, target)) {
                                        if (target.interceptBurnReplacement(Region.ASH_HEAP)) {
                                            return;
                                        }
                                        game.queue().push(Events.changeMinionRegion(
                                                target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, target);
                                    }
                                    // [ANK 20190422] / [ANK 20200813]: only enter play if target left play (or queued burn)
                                    boolean stayedInPlay = !isVampire().test(game, target) && target.isInPlay();
                                    if (!stayedInPlay) {
                                        action.sourceCard().ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.set(Attributes.SETS_CURSE_ALLY, true);
                                            card.set(Attributes.LIFE, 3);
                                            card.set(Attributes.STARTING_LIFE, 3);
                                            card.set(Attributes.STRENGTH, 2);
                                            card.set(Attributes.BLEED_AMOUNT, 0);
                                            card.set(Card.SUBTYPE, CardSubtypes.ANIMAL);
                                            card.set(Attributes.LOCKED, false);
                                            card.moveTo(Region.READY);
                                            card.syncProvidedGameActions();
                                            game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                            game.reconcile();
                                        });
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description(description)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR, Region.IN_PLAY)
                        .candidates(av -> av.game().views()
                                .filter(v -> targetFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), existsViewMatching(targetFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 13. 101739 Shadow of Taint
    // =========================================================================

    /**
     * Builds {@code Shadow of Taint} ({@code 101739}): {@code [dom]}/{@code [val]}/{@code [VAL]}
     * {@code (D)} move an opponent-played card attached to a ready ally (or vampire at
     * {@code [val]}/{@code [VAL]}) you control onto another legal minion (not an older vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowOfTaint(String id) {
        return CardBuilder.create(id)
                .name("Shadow of Taint")
                .type(CardTypes.ACTION)
                .disciplines("val dom")
                .gameAction(shadowOfTaintMode(0, false, vampireWith("dom")))
                .gameAction(shadowOfTaintMode(0, true, vampireWith("val")))
                .gameAction(shadowOfTaintMode(1, true, vampireWithSuperior("val")));
    }

    private static GameActionDefinitionBuilder shadowOfTaintMode(
            int stealth, boolean allowVampireHost, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View card = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View dest = action.targetMinion().orElse(null);
                            if (card == null || dest == null) {
                                return;
                            }
                            View oldHost = card.attachedTo().orElse(null);
                            if (!isEligibleShadowOfTaintSource(game, actor, card, allowVampireHost)
                                    || !isEligibleShadowOfTaintDest(game, oldHost, card, dest)) {
                                return;
                            }
                            if (oldHost != null) {
                                oldHost.detachView(card);
                            }
                            String cid = card.optionalString(Attributes.CARD_ID).orElse("");
                            boolean keepsController = Set.of("101954", "101746", "101763", "101722").contains(cid);
                            if (!keepsController) {
                                card.set(Attributes.CONTROLLER, dest.controllerId());
                            }
                            dest.attachView(card);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an opponent-played card attached to your minion to move")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(c -> isEligibleShadowOfTaintSource(av.game(), actor, c, allowVampireHost)
                                            && hasEligibleShadowOfTaintDest(av.game(), c.attachedTo().orElse(null), c))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another minion to receive the moved card")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            View card = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(av.game()::hasView).map(av.game()::getView).orElse(null);
                            if (card == null) {
                                return List.of();
                            }
                            View oldHost = card.attachedTo().orElse(null);
                            return av.game().views()
                                    .filter(dest -> isEligibleShadowOfTaintDest(av.game(), oldHost, card, dest))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), (game, subject) -> game != null && subject != null
                        && game.views().anyMatch(c -> isEligibleShadowOfTaintSource(game, subject, c, allowVampireHost)
                                && hasEligibleShadowOfTaintDest(game, c.attachedTo().orElse(null), c))))
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                        .ifPresent(destCtrl -> av.set(Attributes.TARGET_PLAYER, destCtrl)));
    }

    private static boolean isEligibleShadowOfTaintSource(
            Game game, View actor, View card, boolean allowVampireHost) {
        if (actor == null || card == null || !card.isInPlay() || card.isAnyContested()) {
            return false;
        }
        UUID ownerId = card.optionalId(Attributes.OWNER).orElse(null);
        if (ownerId == null || ownerId.equals(actor.controllerId())) {
            return false;
        }
        View host = card.attachedTo().orElse(null);
        if (host == null || !host.isInPlay() || host.isAnyContested()
                || !Objects.equals(actor.controllerId(), host.controllerId())
                || !isReady().test(game, host)) {
            return false;
        }
        return isAlly().test(game, host) || (allowVampireHost && isVampire().test(game, host));
    }

    private static boolean isEligibleShadowOfTaintDest(Game game, View oldHost, View card, View dest) {
        if (oldHost == null || dest == null || !LibraryCardSupport.canMoveAttachedCardToHost(game, card, dest)) {
            return false;
        }
        if (isAlly().test(game, oldHost)) {
            return isAlly().test(game, dest) && isReady().test(game, dest);
        }
        if (isVampire().test(game, dest)) {
            int hostCap = oldHost.integerValue(Attributes.CAPACITY, 0).value();
            int destCap = dest.integerValue(Attributes.CAPACITY, 0).value();
            return destCap <= hostCap;
        }
        return isReady().test(game, dest);
    }

    private static boolean hasEligibleShadowOfTaintDest(Game game, View oldHost, View card) {
        return oldHost != null && game.views().anyMatch(d -> isEligibleShadowOfTaintDest(game, oldHost, card, d));
    }

    // =========================================================================
    // 14. 101740 Shadow of the Beast (Remediated)
    // =========================================================================

    /**
     * Builds {@code Shadow of the Beast} ({@code 101740}): {@code maxOnePerMinion}, {@code +1}
     * stealth undirected attach; {@code [pro]} 1 optional maneuver each combat; {@code [PRO]}
     * also 1 optional press each combat (split by {@code requiredEffectLevel(SUPERIOR)}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowOfTheBeast(String id) {
        return CardBuilder.create(id)
                .name("Shadow of the Beast")
                .type(CardTypes.ACTION)
                .disciplines("pro")
                .bloodCost(1)
                .maxOnePerMinion()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(shadowOfTheBeastMode(id, false, vampireWith("pro")))
                .gameAction(shadowOfTheBeastMode(id, true, vampireWithSuperior("pro")));
    }

    private static GameActionDefinitionBuilder shadowOfTheBeastMode(
            String id, boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            ActionCardHelpers.attachPlayedActionToActor(game, action);
                            action.sourceCard().ifPresent(c -> c.set(Attributes.EFFECT_LEVEL,
                                    superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                            : Attributes.EFFECT_LEVEL_INFERIOR));
                            game.view().appendCurrentActionLogDetail(
                                    "Attached Shadow of the Beast" + (superior ? " [PRO]" : " [pro]"));
                        }))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 15. 101746 Shadow Twin (Remediated)
    // =========================================================================

    /**
     * Builds {@code Shadow Twin} ({@code 101746}): {@code [obt]} {@code (D)} 1 normal damage to
     * ready minion or retainer (via {@code inflictNonCombatDamage}); {@code [OBT]} also attaches
     * if target minion survives in play ({@code -1} stealth, burns at controller's next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowTwin(String id) {
        BiPredicate<Game, View> targetFilter = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && ((isMinion().test(g, v) && isReady().test(g, v))
                || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE)));
        return CardBuilder.create(id)
                .name("Shadow Twin")
                .type(CardTypes.ACTION)
                .disciplines("obt")
                .bloodCost(1)
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(shadowTwinMode(false, vampireWith("obt"), targetFilter))
                .gameAction(shadowTwinMode(true, vampireWithSuperior("obt"), targetFilter))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (src.isInPlay() && !src.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, src)
                                    && Objects.equals(src.controllerId(), game.view().activePlayerId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            }
                        })));
    }

    private static GameActionDefinitionBuilder shadowTwinMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<Game, View> targetFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(t -> targetFilter.test(game, t))
                                .ifPresent(target -> {
                                    MinionActionResolvers.inflictNonCombatDamage(
                                            game, action.actingMinion(), target, 1, false);
                                    boolean survived = target.isInPlay() && !target.isAnyContested()
                                            && isMinion().test(game, target)
                                            && (isVampire().test(game, target)
                                            || target.optionalInteger(Attributes.LIFE, 0) > 0);
                                    if (superior && survived) {
                                        ActionCardHelpers.attachActionCardToView(game, action, target,
                                                c -> c.set(Attributes.CONTROLLER, action.actingPlayerId()));
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a ready minion or retainer to take 1 damage")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.IN_PLAY)
                        .candidates(av -> av.game().views()
                                .filter(v -> targetFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(targetFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 16. 101747 Shadowed Eyes
    // =========================================================================

    /**
     * Builds {@code Shadowed Eyes} ({@code 101747}): 1 blood {@code +1} stealth {@code (D)} attach
     * to ready ally or in-play younger vampire ({@code -2} intercept, cannot perform directed
     * actions, cannot use ranged strikes); any minion may burn as a {@code +1} stealth undirected
     * action (+1 blood/life at {@code [AUS][OBT]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowedEyes(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> {
            if (actor == null || v == null || actor.game() == null || v.isAnyContested()) {
                return false;
            }
            Game g = actor.game();
            if (isAlly().test(g, v) && isReady().test(g, v)) {
                return true;
            }
            Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (r == Region.READY || r == Region.TORPOR)
                    && isVampire().test(g, v)
                    && CardRequirements.effectiveCapacityForCardController(g, v, actor.controllerId())
                            < CardRequirements.effectiveCapacityForCardController(g, actor, actor.controllerId());
        };
        return CardBuilder.create(id)
                .name("Shadowed Eyes")
                .type(CardTypes.ACTION)
                .disciplines("aus obt")
                .bloodCost(1)
                .attributeEffect(Attributes.INTERCEPT, -2)
                .attributeEffect(Attributes.CANNOT_PERFORM_DIRECTED_ACTIONS, "true")
                .attributeEffect(Attributes.CANNOT_USE_RANGED_STRIKES, "true")
                .gameAction(shadowedEyesMode(false, vampireWithAll("aus", "obt"), targetFilter))
                .gameAction(shadowedEyesMode(true, vampireWithAllSuperior("aus", "obt"), targetFilter))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Shadowed Eyes: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (!src.isInPlay() || src.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, src)) {
                                        return;
                                    }
                                    boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            src.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                                    if (sup) {
                                        View actor = action.actingMinion();
                                        if (isVampire().test(game, actor)) {
                                            if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                        } else {
                                            int life = actor.optionalInteger(Attributes.LIFE, 0);
                                            if (life < 1) {
                                                return;
                                            }
                                            int next = life - 1;
                                            actor.set(Attributes.LIFE, next);
                                            if (next <= 0) {
                                                boolean imbued = actor.optionalCard().map(Card::isImbued).orElse(false);
                                                game.queue().push(Events.changeMinionRegion(
                                                        actor.id(),
                                                        imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                                        RegionChangeCause.ZERO_LIFE));
                                            }
                                        }
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    game.reconcile();
                                })))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !isReadyAndUnlocked().test(game, subject)) {
                                return false;
                            }
                            boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            if (!sup) {
                                return true;
                            }
                            return isVampire().test(game, subject)
                                    ? subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                    : subject.optionalInteger(Attributes.LIFE, 0) >= 1;
                        }));
    }

    private static GameActionDefinitionBuilder shadowedEyesMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<View, View> targetFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> targetFilter.test(actor, t))
                                    .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                            game, action, target, c -> c.set(Attributes.EFFECT_LEVEL,
                                                    superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                            : Attributes.EFFECT_LEVEL_INFERIOR)));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready ally or younger vampire to receive Shadowed Eyes")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> targetFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(targetFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 17. 101755 Shared Nightmare (Remediated)
    // =========================================================================

    /**
     * Builds {@code Shared Nightmare} ({@code 101755}): {@code +1} stealth undirected; choose 1
     * ({@code [chi]}) or exact 3 ({@code [CHI]}) allies or younger vampires controlled by predator
     * or prey; until end of turn they cannot block or cast votes/ballots ({@code TimedMinionRestrictions}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sharedNightmare(String id) {
        return CardBuilder.create(id)
                .name("Shared Nightmare")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(3)
                .gameAction(sharedNightmareMode(id, 1, 2, vampireWith("chi")))
                .gameAction(sharedNightmareMode(id, 3, 3, vampireWithSuperior("chi")));
    }

    private static GameActionDefinitionBuilder sharedNightmareMode(
            String id, int minCount, int maxCount, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                            for (UUID mid : ids) {
                                if (game.hasView(mid)) {
                                    View m = game.getView(mid);
                                    if (isSharedNightmareEligible(game, actor, m)) {
                                        TimedMinionRestrictions.applyAll(
                                                m,
                                                List.of(MinionRestriction.CANNOT_BLOCK,
                                                        MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS),
                                                EffectDuration.END_OF_TURN,
                                                action.actingPlayerId(),
                                                id);
                                    }
                                }
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description(maxCount == 2
                                ? "Choose one or two allies or younger vampires controlled by your predator or prey"
                                : "Choose three allies or younger vampires controlled by your predator or prey")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(minCount, maxCount)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isSharedNightmareEligible(av.game(), actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(3), (game, subject) -> game != null && subject != null
                        && game.views().filter(v -> isSharedNightmareEligible(game, subject, v)).count() >= minCount))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isSharedNightmareEligible(Game game, View actor, View v) {
        if (game == null || actor == null || v == null || v.isAnyContested()) {
            return false;
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        UUID vc = v.optionalId(Attributes.CONTROLLER).orElse(null);
        if (vc == null || vc.equals(ctrl.id())) {
            return false;
        }
        boolean isPredOrPrey = Objects.equals(ctrl.predatorId(), vc) || Objects.equals(ctrl.preyId(), vc);
        if (!isPredOrPrey) {
            return false;
        }
        if (isAlly().test(game, v) && isReady().test(game, v)) {
            return true;
        }
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (r == Region.READY || r == Region.TORPOR)
                && isVampire().test(game, v)
                && CardRequirements.effectiveCapacityForCardController(game, v, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
    }

    // =========================================================================
    // 18. 101757 Shatter the Gate
    // =========================================================================

    /**
     * Builds {@code Shatter the Gate} ({@code 101757}): Baali burn option; infernal Baali cap &ge; 9
     * {@code +1} stealth attach; 3 copies burn to place shattered counters (3 pool burn each unlock,
     * surviving caster oust per {@code [LSJ 20100206-2]}); any cap &ge; 6 vampire whose controller
     * holds the Edge may burn Edge to burn it ({@code (D)}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shatterTheGate(String id) {
        return CardBuilder.create(id)
                .name("Shatter the Gate")
                .type(CardTypes.ACTION)
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan("Baali")
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    View actor = action.actingMinion();
                                    List<View> copies = actor.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && !att.isAnyContested()
                                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .toList();
                                    if (copies.size() >= 3) {
                                        for (int i = 0; i < 3; i++) {
                                            StandardGameActions.burnPermanentToAshHeap(game, copies.get(i));
                                        }
                                        UUID actorCtrlId = action.actingPlayerId();
                                        for (PlayerView pv : game.view().players()) {
                                            if (!pv.isOusted() && !pv.id().equals(actorCtrlId)
                                                    && pv.optionalInteger(Attributes.SHATTERED_COUNTERS, 0) == 0) {
                                                pv.set(Attributes.SHATTERED_COUNTERS, 1);
                                            }
                                        }
                                        game.view().appendCurrentActionLogDetail(
                                                "Burned 3 Shatter the Gate copies; placed shattered counters on all other Methuselahs");
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(vampireOfClan(Clan.BAALI), isInfernal(), hasMinCapacity(9)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Shatter the Gate: Burn the Edge to Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (!src.isInPlay() || src.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, src)) {
                                        return;
                                    }
                                    if (!game.view().edgeHolderId().map(action.actingPlayerId()::equals).orElse(false)) {
                                        return;
                                    }
                                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    game.reconcile();
                                })))
                        .assignable(allOf(isVampire(), hasMinCapacity(6)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false)));
    }

    // =========================================================================
    // 19. 101759 Shattering
    // =========================================================================

    /**
     * Builds {@code Shattering} ({@code 101759}): Anarch 1 blood choice: {@code [chi]} {@code +1}
     * stealth {@code (D)} resolution peek &amp; discard from target Methuselah's hand;
     * {@code [dem]} {@code +2} stealth undirected burn Event; {@code [pro]} {@code (D)} 2
     * unpreventable normal damage to a ready minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shattering(String id) {
        BiPredicate<Game, View> inPlayEvent = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && v.optionalCard().map(c -> "Event".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
        BiPredicate<Game, View> readyMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReady().test(g, v);
        return CardBuilder.create(id)
                .name("Shattering")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("chi dem pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView target = action.targetPlayer()
                                            .filter(p -> !p.isOusted())
                                            .orElse(null);
                                    if (target == null || target.hand().isEmpty()) {
                                        return;
                                    }
                                    action.actingPlayer().set(Attributes.PEEKED_HAND_PLAYER_ID, target.id());
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SHATTERING_DISCARD, action.actingPlayerId(), action.actingPlayerId(),
                                            action.id(), Map.of(Attributes.TARGET_PLAYER, target.id().toString()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose another Methuselah whose hand to view and discard from")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(1), (game, s) -> game != null && s != null
                                && game.view().players().stream()
                                .anyMatch(p -> !p.isOusted() && !p.id().equals(s.controllerId()))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(e -> inPlayEvent.test(game, e))
                                        .ifPresent(ev -> StandardGameActions.burnPermanentToAshHeap(game, ev))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an Event card in play to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inPlayEvent.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(inPlayEvent)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMinion.test(game, t))
                                        .ifPresent(target -> MinionActionResolvers.inflictNonCombatDamage(
                                                game, action.actingMinion(), target, 2, false))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion)
                                .withDescription("Choose a ready minion to take 2 unpreventable damage"))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(readyMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SHATTERING_DISCARD)
                        .name("Shattering: Discard Card from Target Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from the target Methuselah's hand to discard")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    UUID tpId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    if (tpId == null || !av.game().hasView(tpId)) {
                                        return List.of();
                                    }
                                    return av.game().view().player(tpId).hand().stream()
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID tpId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            UUID cid = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (tpId != null && cid != null && game.hasView(tpId) && game.hasView(cid)) {
                                StandardGameActions.discardCardFromHandWithoutDraw(game, tpId, cid);
                            }
                            game.view().player(av.controllerId()).set(Attributes.PEEKED_HAND_PLAYER_ID, (UUID) null);
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 20. 101761 Shattering Crescendo
    // =========================================================================

    /**
     * Builds {@code Shattering Crescendo} ({@code 101761}): 1 blood; {@code [pro]} {@code (D)} 1
     * damage to ready ally or retainer; {@code [mel]}/{@code [MEL]} {@code (D)} requires 2nd copy
     * in hand ({@code [LSJ 20100823]}), discards it at resolution to inflict 2/3 unpreventable
     * damage to 1–2 ready minions controlled by a single Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shatteringCrescendo(String id) {
        BiPredicate<Game, View> allyOrRetainer = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && ((isAlly().test(g, v) && isReady().test(g, v))
                || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE)));
        return CardBuilder.create(id)
                .name("Shattering Crescendo")
                .type(CardTypes.ACTION)
                .disciplines("mel pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> allyOrRetainer.test(game, t))
                                        .ifPresent(target -> MinionActionResolvers.inflictNonCombatDamage(
                                                game, action.actingMinion(), target, 1, false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a ready ally or retainer to take 1 damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> allyOrRetainer.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("pro"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(allyOrRetainer)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(shatteringCrescendoMelMode(id, 2, vampireWith("mel")))
                .gameAction(shatteringCrescendoMelMode(id, 3, vampireWithSuperior("mel")));
    }

    private static GameActionDefinitionBuilder shatteringCrescendoMelMode(
            String id, int damage, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> readyMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReady().test(g, v);
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            CardView secondCopy = ctrl.hand().stream()
                                    .filter(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null))
                                            && !action.sourceCardId().map(c.id()::equals).orElse(false))
                                    .findFirst()
                                    .orElse(null);
                            if (secondCopy == null) {
                                return; // fizzle if 2nd copy is no longer in hand
                            }
                            StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), secondCopy.id());
                            List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                            for (UUID tid : targets) {
                                if (game.hasView(tid)) {
                                    View target = game.getView(tid);
                                    if (readyMinion.test(game, target)) {
                                        MinionActionResolvers.inflictNonCombatDamage(
                                                game, action.actingMinion(), target, damage, false);
                                    }
                                }
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description("Choose 1 or 2 ready minions controlled by a single Methuselah")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 2)
                        .candidates(av -> av.game().views()
                                .filter(v -> readyMinion.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .validator((av, ids) -> {
                            if (ids == null || ids.isEmpty() || ids.size() > 2) {
                                return false;
                            }
                            Set<UUID> ctrls = new LinkedHashSet<>();
                            for (UUID mid : ids) {
                                if (!av.game().hasView(mid)) {
                                    return false;
                                }
                                View m = av.game().getView(mid);
                                if (!readyMinion.test(av.game(), m) || m.controllerId() == null) {
                                    return false;
                                }
                                ctrls.add(m.controllerId());
                            }
                            return ctrls.size() == 1;
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(readyMinion)))
                .usable(StandardGameActions.handProviderUsable())
                .usable((game, provider, subject) -> provider != null && subject != null
                        && game.view().player(subject.controllerId()).hand().stream()
                        .anyMatch(c -> id.equals(c.optionalString(Attributes.CARD_ID).orElse(null))
                                && !c.id().equals(provider.id())))
                .evaluate((game, av) -> {
                    List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                            av.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                    if (!ids.isEmpty() && game.hasView(ids.getFirst())) {
                        game.getView(ids.getFirst()).optionalId(Attributes.CONTROLLER)
                                .ifPresent(c -> av.set(Attributes.TARGET_PLAYER, c));
                    }
                });
    }
}
