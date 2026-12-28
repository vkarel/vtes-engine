package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations and remediations for Action Cards Shard 8, Slice 2
 * ({@code 101762} <em>Sheepdog</em> through {@code 101834} <em>Soul Painting</em>).
 */
public final class ActionShard8StubHelpersSheToSou {

    private static final String SHEPHERDS_INNOCENCE_ATTACH = "101765:attach";
    private static final String SHROUD_OF_DECAY_REMOVE = "102295:remove";
    private static final String SIBYLS_TONGUE_SEARCH = "101777:search";
    private static final String SIPHON_RECOVER = "101784:recover";
    private static final String SLEIGHT_OF_HAND_EQUIP = "101806:equip";

    private ActionShard8StubHelpersSheToSou() {
    }

    // =========================================================================
    // 21. 101762 Sheepdog (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sheepdog} ({@code 101762}): undirected 0-stealth vampire action; acting
     * vampire gains 4 blood, attaches this card, does not unlock as normal ({@code [LSJ 20050114]}),
     * and burns during controller's unlock phase ({@code StandardTriggers.burnSheepdogAfterNormalUnlock}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sheepdog(String id) {
        return CardBuilder.create(id)
                .name("Sheepdog")
                .type(CardTypes.ACTION)
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay() && !actor.isAnyContested()) {
                                        StandardGameActions.gainBloodCapped(actor, 4);
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 22. 101763 Shell Break
    // =========================================================================

    /**
     * Builds {@code Shell Break} ({@code 101763}): Giovanni {@code (D)} attach to unique
     * non-wraith, non-zombie ready minion; when host burns, becomes a 2-life non-agg-immune wraith
     * retainer on the acting Giovanni granting {@code +1} bleed and {@code +1} intercept
     * ({@code [LSJ 20010627]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shellBreak(String id) {
        BiPredicate<Game, View> eligibleTarget = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v)
                && isReady().test(g, v)
                && Game.isEffectivelyUniqueView(v)
                && !CardRequirements.isWraith(v)
                && !v.optionalCard().map(c -> c.hasSubtype(CardSubtypes.ZOMBIE)).orElse(false)
                && notHasAttachedCard(id).test(g, v);
        return CardBuilder.create(id)
                .name("Shell Break")
                .type(CardTypes.ACTION)
                .clan("Giovanni")
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        return isActiveShellBreakRetainer(game, source, actingMinion) ? 1 : 0;
                    }

                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        return isActiveShellBreakRetainer(game, source, blocker) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> eligibleTarget.test(game, t))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target, c -> {
                                                    c.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                    c.set(Attributes.ACTING_MINION, action.actingMinionId());
                                                }))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(eligibleTarget)
                                .withDescription("Choose a unique ready non-wraith, non-zombie minion to receive Shell Break"))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(eligibleTarget)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isActiveShellBreakRetainer(Game game, View source, View bearer) {
        return source != null && bearer != null
                && CardTypes.RETAINER.equalsIgnoreCase(source.get(Card.TYPE))
                && source.attachedToId().map(bearer.id()::equals).orElse(false)
                && isReady().test(game, bearer);
    }

    // =========================================================================
    // 23. 101765 Shepherd's Innocence
    // =========================================================================

    /**
     * Builds {@code Shepherd's Innocence} ({@code 101765}): 2 blood {@code +1} stealth;
     * {@code [ani]} {@code (D)} steal an in-play card requiring {@code [ani]} (reattaching
     * equipment/retainers onto a controlled vampire); {@code [ANI]} multi-target {@code (D)} steal
     * all in-play cards requiring {@code [ani]} including own retainers/equipment ({@code [LSJ 20080803-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shepherdsInnocence(String id) {
        BiPredicate<Game, View> aniCard = (g, v) -> CardRequirements.requiresDisciplineInPlay(v, "ani");
        return CardBuilder.create(id)
                .name("Shepherd's Innocence")
                .type(CardTypes.ACTION)
                .disciplines("ani")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(v -> aniCard.test(game, v))
                                            .ifPresent(card -> stealAniCards(game, action, List.of(card)));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an in-play card requiring Animalism to take control of")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.IN_PLAY, Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> aniCard.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("ani"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(aniCard)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && !action.targetPlayerIds().isEmpty())
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    List<View> allAni = game.views()
                                            .filter(v -> aniCard.test(game, v))
                                            .toList();
                                    if (!allAni.isEmpty()) {
                                        stealAniCards(game, action, allAni);
                                    }
                                }))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(aniCard)))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            UUID actorCtrl = av.controllerId();
                            Set<UUID> otherCtrls = new LinkedHashSet<>();
                            game.views()
                                    .filter(v -> aniCard.test(game, v))
                                    .map(v -> v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    .filter(c -> c != null && !c.equals(actorCtrl))
                                    .forEach(otherCtrls::add);
                            if (!otherCtrls.isEmpty()) {
                                av.set(Attributes.TARGET_PLAYERS, String.join(",",
                                        otherCtrls.stream().map(UUID::toString).toList()));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SHEPHERDS_INNOCENCE_ATTACH)
                        .name("Shepherd's Innocence: Place Equipment or Retainer on Controlled Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to receive the Animalism card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID ctrlId = av.controllerId();
                                    View card = av.optionalId(Attributes.TARGET_CARD)
                                            .filter(av.game()::hasView).map(av.game()::getView).orElse(null);
                                    return av.game().views()
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(av.game(), v)
                                                    && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                                    && !v.isAnyContested()
                                                    && (card == null
                                                    || LibraryCardSupport.canReceiveEquipmentOrRetainer(av.game(), card, v)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View card = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (card != null && host != null) {
                                LibraryCardSupport.transferEquipmentOrRetainer(game, card, host);
                            }
                            List<UUID> remaining = new ArrayList<>(ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.OPTION).orElse(null)));
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            if (!remaining.isEmpty()) {
                                UUID nextId = remaining.removeFirst();
                                promptOrAutoAttachAniCard(game, av.controllerId(), parentId, nextId, remaining);
                            } else {
                                ActionShard8StubHelpersSaToSh.resumeParentAction(game, parentId);
                            }
                        }));
    }

    private static void stealAniCards(Game game, ActionView action, List<View> cards) {
        PlayerView ctrl = action.actingPlayer();
        List<UUID> toAttach = new ArrayList<>();
        for (View card : cards) {
            if (!card.isInPlay() || card.isAnyContested()) {
                continue;
            }
            String type = card.optionalCard().map(c -> c.get(Card.TYPE)).orElse("");
            boolean isEquipOrRet = (type != null && (type.contains("Equipment") || type.contains("Retainer")))
                    && !card.optionalCard().map(Card::isLocation).orElse(false);
            if (isEquipOrRet) {
                toAttach.add(card.id());
            } else if (isAlly().test(game, card)) {
                MinionActionResolvers.transferAllyControl(game, card, ctrl);
            } else {
                MinionActionResolvers.transferPermanentControl(game, card, ctrl);
            }
        }
        game.reconcile();
        if (!toAttach.isEmpty()) {
            UUID first = toAttach.removeFirst();
            promptOrAutoAttachAniCard(game, ctrl.id(), action.id(), first, toAttach);
        }
    }

    private static void promptOrAutoAttachAniCard(
            Game game, UUID ctrlId, UUID parentId, UUID cardId, List<UUID> remaining) {
        while (cardId != null) {
            if (!game.hasView(cardId)) {
                cardId = remaining.isEmpty() ? null : remaining.removeFirst();
                continue;
            }
            View card = game.getView(cardId);
            List<View> eligibleHosts = game.views()
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isVampire().test(game, v)
                            && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && !v.isAnyContested()
                            && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, card, v))
                    .toList();
            if (eligibleHosts.isEmpty()) {
                StandardGameActions.burnPermanentToAshHeap(game, card);
                cardId = remaining.isEmpty() ? null : remaining.removeFirst();
            } else if (eligibleHosts.size() == 1) {
                LibraryCardSupport.transferEquipmentOrRetainer(game, card, eligibleHosts.getFirst());
                cardId = remaining.isEmpty() ? null : remaining.removeFirst();
            } else {
                String remCsv = String.join(",", remaining.stream().map(UUID::toString).toList());
                StandardGameActions.openFollowUpPrompt(
                        game, SHEPHERDS_INNOCENCE_ATTACH, ctrlId, ctrlId, parentId,
                        Map.of(Attributes.TARGET_CARD, cardId.toString(), Attributes.OPTION, remCsv));
                return;
            }
        }
        game.reconcile();
    }

    // =========================================================================
    // 25. 102295 Shroud of Decay (Remediated)
    // =========================================================================

    /**
     * Builds {@code Shroud of Decay} ({@code 102295}): {@code [obl]} bleed +1 with discard;
     * {@code [OBL]} directed at prey ({@code TARGET_PLAYER = prey}) choosing 7 cards in prey's ash
     * heap to remove ({@code [LSJ 20090710]}) and burning 3 prey pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shroudOfDecay(String id) {
        return CardBuilder.create(id)
                .name("Shroud of Decay")
                .type(CardTypes.ACTION)
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveShroudOfDecayInferior))
                        .assignable(vampireWith("obl"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveShroudOfDecaySuperior))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                StandardGameActions.hasPreySevenAshHeapCards()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, prey.id());
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SHROUD_OF_DECAY_REMOVE)
                        .name("Shroud of Decay: Remove 7 Cards from Prey's Ash Heap")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 7 cards in your prey's ash heap to remove from the game")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(7, 7)
                                .candidates(av -> {
                                    UUID preyId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    if (preyId == null || !av.game().hasView(preyId)) {
                                        return List.of();
                                    }
                                    return av.game().view().player(preyId).ashHeap().stream()
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID preyId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (preyId != null && game.hasView(preyId)) {
                                PlayerView prey = game.view().player(preyId);
                                List<UUID> chosen = ActionCardHelpers.parseUuidCsv(
                                        av.optionalString(Attributes.TARGET_CARD).orElse(null));
                                List<View> valid = new ArrayList<>();
                                for (UUID cid : chosen) {
                                    if (game.hasView(cid)) {
                                        View c = game.getView(cid);
                                        if (c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && preyId.equals(c.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                            valid.add(c);
                                        }
                                    }
                                }
                                if (valid.size() == 7) {
                                    for (View c : valid) {
                                        c.moveTo(Region.REMOVED);
                                    }
                                    prey.reconcile();
                                    StandardGameActions.payPool(game, prey, 3);
                                }
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 26. 101777 Sibyl's Tongue
    // =========================================================================

    /**
     * Builds {@code Sibyl's Tongue} ({@code 101777}): Malkavian antitribu {@code +1} stealth
     * undirected; blood cost X = copies of Sibyl's Tongue in acting player's ash heap; at
     * resolution choose a card by name, search library, reveal, move to hand, shuffle, discard down.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sibylsTongue(String id) {
        return CardBuilder.create(id)
                .name("Sibyl's Tongue")
                .type(CardTypes.ACTION)
                .clan("Malkavian antitribu")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> countInAshHeap(
                                        game, action.actingPlayerId(), id))
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl.library().isEmpty()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SIBYLS_TONGUE_SEARCH, ctrl.id(), ctrl.id(), action.id());
                                }))
                        .assignable(vampireOfClan(Clan.MALKAVIAN_ANTITRIBU))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> game != null && subject != null
                                && subject.optionalInteger(Attributes.BLOOD, 0)
                                        >= countInAshHeap(game, subject.controllerId(), id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SIBYLS_TONGUE_SEARCH)
                        .name("Sibyl's Tongue: Name and Search Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a card name to search for in your library")
                                .options(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    Map<String, String> names = new LinkedHashMap<>();
                                    for (CardView c : ctrl.library()) {
                                        c.optionalCard().ifPresent(card -> names.putIfAbsent(card.name(), card.name()));
                                    }
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    names.keySet().forEach(n -> items.add(new ArgumentPromptSpec.OptionItem(n, n)));
                                    items.add(new ArgumentPromptSpec.OptionItem("NONE", "Fail to find"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            String chosenName = av.optionalString(Attributes.OPTION).orElse("NONE");
                            if (!"NONE".equalsIgnoreCase(chosenName)) {
                                ctrl.library().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> chosenName.equalsIgnoreCase(card.name()))
                                                .orElse(false))
                                        .findFirst()
                                        .ifPresent(found -> {
                                            game.view().set(Attributes.LAST_REVEALED_CARD, chosenName);
                                            found.moveTo(Region.HAND);
                                            game.view().appendCurrentActionLogDetail(
                                                    "Revealed and moved " + chosenName + " to hand");
                                        });
                            }
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static int countInAshHeap(Game game, UUID playerId, String cardId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return 0;
        }
        return (int) game.view().player(playerId).ashHeap().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    // =========================================================================
    // 27. 101784 Siphon
    // =========================================================================

    /**
     * Builds {@code Siphon} ({@code 101784}): once per turn, {@code +1} stealth undirected; steal
     * 1 blood from any number of younger torpor vampires (or any torpor vampires if a Gehenna event
     * is in play; 0-blood legal {@code [RTR 20010711]}); if Giovanni, recover up to that many cards
     * from ash heap ({@code [PIB 20110725]}) and discard down.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder siphon(String id) {
        return CardBuilder.create(id)
                .name("Siphon")
                .type(CardTypes.ACTION)
                .oncePerTurn()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                                    int stolen = 0;
                                    for (UUID tid : targets) {
                                        if (!game.hasView(tid)) {
                                            continue;
                                        }
                                        View v = game.getView(tid);
                                        if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                                || v.isAnyContested()) {
                                            continue; // [ANK 20210124]
                                        }
                                        int b = v.optionalInteger(Attributes.BLOOD, 0);
                                        if (b >= 1) {
                                            StandardGameActions.payBlood(v, 1);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                            stolen++;
                                        }
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    if (stolen > 0
                                            && hasClan(Clan.GIOVANNI).test(game, actor)
                                            && !ctrl.ashHeap().isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, SIPHON_RECOVER, ctrl.id(), ctrl.id(), action.id(),
                                                Map.of(Attributes.AMOUNT, Integer.toString(stolen)));
                                    }
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose one or more eligible vampires in torpor to siphon blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .selections(1, Integer.MAX_VALUE)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isSiphonTarget(av.game(), actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> game != null && subject != null
                                && game.views().anyMatch(v -> isSiphonTarget(game, subject, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SIPHON_RECOVER)
                        .name("Siphon: Move Cards from Ash Heap to Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose cards from your ash heap to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, Integer.MAX_VALUE)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .map(View::id)
                                        .toList())
                                .validator((av, ids) -> {
                                    int max = av.optionalInteger(Attributes.AMOUNT, 0);
                                    return ids != null && ids.size() <= max;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int max = av.optionalInteger(Attributes.AMOUNT, 0);
                            List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(null));
                            int moved = 0;
                            for (UUID cid : ids) {
                                if (moved >= max) {
                                    break;
                                }
                                if (game.hasView(cid)) {
                                    View c = game.getView(cid);
                                    if (c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                            && ctrl.id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                        c.moveTo(Region.HAND);
                                        moved++;
                                    }
                                }
                            }
                            ctrl.reconcile();
                            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static boolean isSiphonTarget(Game game, View actor, View v) {
        if (game == null || actor == null || v == null || v.isAnyContested()
                || v.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                || !isVampire().test(game, v)) {
            return false;
        }
        boolean gehenna = game.views().anyMatch(e -> e.isInPlay() && !e.isAnyContested()
                && e.optionalCard().map(c -> c.isGehenna() && "Event".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false));
        if (gehenna) {
            return true;
        }
        return CardRequirements.effectiveCapacityForCardController(game, v, actor.controllerId())
                < CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
    }

    // =========================================================================
    // 28. 101787 Sires Command, Childer Inherit (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sires Command, Childer Inherit} ({@code 101787}): Laibon mode steals 1 blood
     * from any other in-play Laibon (ready or torpor, dynamic {@code (D)}); Magaji mode steals 1
     * blood from each of two ready same-clan same-controller Laibon (dynamic {@code (D)} via
     * {@code TARGET_MINIONS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder siresCommandChilderInherit(String id) {
        BiPredicate<View, View> otherLaibon = (actor, v) -> actor != null && v != null
                && !v.id().equals(actor.id())
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                && isVampire().test(actor.game(), v)
                && hasSect(net.vekn.vtes.enums.Sect.LAIBON).test(actor.game(), v);
        BiPredicate<Game, View> readyLaibon = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(g, v) && isVampire().test(g, v)
                && hasSect(net.vekn.vtes.enums.Sect.LAIBON).test(g, v);
        return CardBuilder.create(id)
                .name("Sires Command, Childer Inherit")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> otherLaibon.test(actor, t))
                                            .ifPresent(target -> {
                                                if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                    StandardGameActions.payBlood(target, 1);
                                                    StandardGameActions.gainBloodCapped(actor, 1);
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another Laibon in play to steal 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> otherLaibon.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireOfSect(net.vekn.vtes.enums.Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(otherLaibon)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> {
                                    if (action == null) {
                                        return false;
                                    }
                                    List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                                    return ids.stream().anyMatch(tid -> game.hasView(tid)
                                            && !action.actingPlayerId().equals(
                                                    game.getView(tid).optionalId(Attributes.CONTROLLER).orElse(null)));
                                })
                                .resolveAction((game, action) -> {
                                    List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                                    if (ids.size() != 2 || !game.hasView(ids.get(0)) || !game.hasView(ids.get(1))) {
                                        return;
                                    }
                                    View a = game.getView(ids.get(0));
                                    View b = game.getView(ids.get(1));
                                    if (!isValidLaibonPair(game, a, b)) {
                                        return;
                                    }
                                    a.set(Attributes.LOCKED, true);
                                    b.set(Attributes.LOCKED, true);
                                    game.view().appendCurrentActionLogDetail("Locked two ready Laibon of the same clan");
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose two ready Laibon of the same clan controlled by the same Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(2, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyLaibon.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .validator((av, ids) -> {
                                    if (ids == null || ids.size() != 2 || ids.get(0).equals(ids.get(1))
                                            || !av.game().hasView(ids.get(0)) || !av.game().hasView(ids.get(1))) {
                                        return false;
                                    }
                                    return isValidLaibonPair(av.game(),
                                            av.game().getView(ids.get(0)), av.game().getView(ids.get(1)));
                                })
                                .build())
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> hasValidLaibonPair(game)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isValidLaibonPair(Game game, View a, View b) {
        if (a == null || b == null || a.id().equals(b.id())
                || !a.isInPlay() || a.isAnyContested() || !isReady().test(game, a)
                || !b.isInPlay() || b.isAnyContested() || !isReady().test(game, b)
                || !isVampire().test(game, a) || !isVampire().test(game, b)
                || !hasSect(net.vekn.vtes.enums.Sect.LAIBON).test(game, a)
                || !hasSect(net.vekn.vtes.enums.Sect.LAIBON).test(game, b)
                || !Objects.equals(a.controllerId(), b.controllerId())) {
            return false;
        }
        Clan clanA = evaluatedClan(a).orElse(null);
        return clanA != null && hasClan(clanA).test(game, b);
    }

    private static boolean hasValidLaibonPair(Game game) {
        if (game == null) {
            return false;
        }
        List<View> ready = game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v) && isVampire().test(game, v)
                        && hasSect(net.vekn.vtes.enums.Sect.LAIBON).test(game, v))
                .toList();
        for (int i = 0; i < ready.size(); i++) {
            for (int j = i + 1; j < ready.size(); j++) {
                if (isValidLaibonPair(game, ready.get(i), ready.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // 29. 101788 Sixth Tradition: Destruction
    // =========================================================================

    /**
     * Builds {@code Sixth Tradition: Destruction} ({@code 101788}): Prince/Justicar {@code +1}
     * stealth {@code (D)} burn an in-play vampire that committed diablerie since acting player's
     * last turn ({@code Attributes.RECENT_DIABLERIE_VAMPIRES}, {@code [LSJ 20020429]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sixthTraditionDestruction(String id) {
        BiPredicate<View, View> diableristTarget = (actor, v) -> isRecentDiableristInPlay(actor, v, true);
        return CardBuilder.create(id)
                .name("Sixth Tradition: Destruction")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> diableristTarget.test(actor, t))
                                            .ifPresent(target -> game.queue().push(Events.changeMinionRegion(
                                                    target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire that committed diablerie since your last turn to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> diableristTarget.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(diableristTarget)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isRecentDiableristInPlay(View actor, View target, boolean allowTorpor) {
        if (actor == null || target == null || actor.game() == null || target.isAnyContested()) {
            return false;
        }
        Game game = actor.game();
        Region r = target.optionalEnum(Attributes.REGION, Region.class, null);
        if (r != Region.READY && (!allowTorpor || r != Region.TORPOR)) {
            return false;
        }
        if (!isVampire().test(game, target)) {
            return false;
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        List<UUID> recent = ActionCardHelpers.parseUuidCsv(
                ctrl.optionalString(Attributes.RECENT_DIABLERIE_VAMPIRES).orElse(null));
        return recent.contains(target.id());
    }

    // =========================================================================
    // 30. 101789 Skaald
    // =========================================================================

    /**
     * Builds {@code Skaald} ({@code 101789}): unique Gangrel non-titled cap &ge; 5 {@code +1}
     * stealth attach &amp; unlock; grants {@code +2} votes in referendums called by a Gangrel;
     * older non-titled Gangrel may steal at {@code +1} stealth {@code (D)} ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder skaald(String id) {
        return CardBuilder.create(id)
                .name("Skaald")
                .type(CardTypes.ACTION)
                .unique()
                .clan("Gangrel")
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (game == null || referendum == null || source == null || minion == null
                                || !source.attachedToId().map(minion.id()::equals).orElse(false)
                                || !hasClan(Clan.GANGREL).test(game, minion)
                                || !isNonTitled().test(game, minion)) {
                            return 0;
                        }
                        View caller = referendum.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .orElse(null);
                        return caller != null && hasClan(Clan.GANGREL).test(game, caller) ? 2 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))
                        .assignable(allOf(vampireOfClan(Clan.GANGREL), isNonTitled(), hasMinCapacity(5)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Skaald: Steal")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":steal")
                                .baseStealth(1)
                                .directed(true)
                                .requiredClan("Gangrel")
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    View actor = action.actingMinion();
                                    View oldHost = src.attachedTo().orElse(null);
                                    if (!src.isInPlay() || src.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, src)
                                            || oldHost == null) {
                                        return;
                                    }
                                    if (CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId())
                                            <= CardRequirements.effectiveCapacityForCardController(game, oldHost, actor.controllerId())) {
                                        return;
                                    }
                                    oldHost.detachView(src);
                                    src.set(Attributes.CONTROLLER, actor.controllerId());
                                    actor.attachView(src);
                                    src.syncProvidedGameActions();
                                    game.reconcile();
                                })))
                        .assignable(allOf(vampireOfClan(Clan.GANGREL), isNonTitled()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || subject == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !isReadyAndUnlocked().test(game, subject)) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || host.id().equals(subject.id())) {
                                return false;
                            }
                            return CardRequirements.effectiveCapacityForCardController(game, subject, subject.controllerId())
                                    > CardRequirements.effectiveCapacityForCardController(game, host, subject.controllerId());
                        }));
    }

    // =========================================================================
    // 33. 101803 Sleep of Reason (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sleep of Reason} ({@code 101803}): 2 blood; {@code [dem]} younger ready vampire
     * with &le;1 blood goes to torpor; {@code [DEM]} any ready vampire with &le;1 blood (including
     * self undirected); strictly revalidated at resolution ({@code [LSJ 20090514]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sleepOfReason(String id) {
        BiPredicate<View, View> youngerLow = (actor, v) -> actor != null && v != null
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v) && isReady().test(actor.game(), v)
                && v.optionalInteger(Attributes.BLOOD, 0) <= 1
                && CardRequirements.effectiveCapacityForCardController(actor.game(), v, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId());
        BiPredicate<View, View> anyLow = (actor, v) -> actor != null && v != null
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v) && isReady().test(actor.game(), v)
                && v.optionalInteger(Attributes.BLOOD, 0) <= 1;
        return CardBuilder.create(id)
                .name("Sleep of Reason")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .bloodCost(2)
                .gameAction(sleepOfReasonMode(vampireWith("dem"), youngerLow,
                        "Choose a younger ready vampire with 1 or fewer blood to send to torpor"))
                .gameAction(sleepOfReasonMode(vampireWithSuperior("dem"), anyLow,
                        "Choose a ready vampire with 1 or fewer blood to send to torpor"));
    }

    private static GameActionDefinitionBuilder sleepOfReasonMode(
            BiPredicate<Game, View> assignable, BiPredicate<View, View> filter, String description) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> filter.test(actor, t))
                                    .ifPresent(target -> game.queue().push(Events.changeMinionRegion(
                                            target.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)));
                        }))
                .argument(ActionCardHelpers.actorScopedMinionArgument(filter)
                        .withDescription(description))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsActorScopedView(filter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 34. 101806 Sleight of Hand (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sleight of Hand} ({@code 101806}): {@code +1} stealth {@code (D)} another
     * Methuselah; privately look at hand, discard all equipment (without draw); {@code [CHI]}
     * optionally equip 1 of the discarded non-location equipment cards onto acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sleightOfHand(String id) {
        return CardBuilder.create(id)
                .name("Sleight of Hand")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .gameAction(sleightOfHandMode(false, vampireWith("chi")))
                .gameAction(sleightOfHandMode(true, vampireWithSuperior("chi")))
                .providedGameAction(GameActionDefinitionBuilder.create(SLEIGHT_OF_HAND_EQUIP)
                        .name("Sleight of Hand: Optionally Equip Discarded Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a discarded non-location equipment to equip (or leave empty to decline)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> ActionCardHelpers.parseUuidCsv(
                                        av.optionalString(Attributes.OPTION).orElse(null)))
                                .build())
                        .evaluate((game, av) -> {
                            UUID eqId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            UUID actorId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                            if (eqId != null && actorId != null && game.hasView(eqId) && game.hasView(actorId)) {
                                View eq = game.getView(eqId);
                                View actor = game.getView(actorId);
                                if (eq.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && actor.isInPlay() && !actor.isAnyContested()
                                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, actor)) {
                                    eq.set(Attributes.CONTROLLER, actor.controllerId());
                                    eq.moveTo(Region.IN_PLAY);
                                    actor.attachView(eq);
                                    game.checkContest(eq);
                                    eq.syncProvidedGameActions();
                                    game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                                            net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, eq.id()));
                                    game.reconcile();
                                }
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder sleightOfHandMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView target = action.targetPlayer().filter(p -> !p.isOusted()).orElse(null);
                            if (target == null) {
                                return;
                            }
                            action.actingPlayer().set(Attributes.PEEKED_HAND_PLAYER_ID, target.id());
                            List<CardView> equips = target.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> card.get(Card.TYPE) != null
                                                    && card.get(Card.TYPE).contains("Equipment"))
                                            .orElse(false))
                                    .toList();
                            List<UUID> equippable = new ArrayList<>();
                            List<String> discardedNames = new ArrayList<>();
                            View actor = action.actingMinion();
                            for (CardView eq : equips) {
                                discardedNames.add(eq.optionalCard().map(Card::name).orElse("equipment"));
                                StandardGameActions.discardCardFromHandWithoutDraw(game, target.id(), eq.id());
                                boolean nonLoc = eq.optionalCard().map(c -> !c.isLocation()).orElse(false);
                                if (superior && nonLoc
                                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, actor)) {
                                    equippable.add(eq.id());
                                }
                            }
                            if (!discardedNames.isEmpty()) {
                                game.view().appendCurrentActionLogDetail(
                                        "Discarded equipment: " + String.join(", ", discardedNames));
                            }
                            if (superior && !equippable.isEmpty()) {
                                String csv = String.join(",", equippable.stream().map(UUID::toString).toList());
                                StandardGameActions.openFollowUpPrompt(
                                        game, SLEIGHT_OF_HAND_EQUIP, action.actingPlayerId(), action.actingPlayerId(),
                                        action.id(), Map.of(
                                                Attributes.ACTING_MINION, actor.id().toString(),
                                                Attributes.OPTION, csv));
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose another Methuselah whose hand to inspect")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.game().view().players().stream()
                                .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), (game, s) -> game != null && s != null
                        && game.view().players().stream()
                        .anyMatch(p -> !p.isOusted() && !p.id().equals(s.controllerId()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 37. 101826 Song of Pan
    // =========================================================================

    /**
     * Builds {@code Song of Pan} ({@code 101826}): unique Kiasyd 1 pool {@code +1} stealth
     * undirected unlock &amp; enter play; all Kiasyd and changeling allies get {@code +1} bleed;
     * at controller's discard phase burns and deals 1 unpreventable damage to each controlled
     * Kiasyd or changeling ally that did not successfully bleed this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder songOfPan(String id) {
        return CardBuilder.create(id)
                .name("Song of Pan")
                .type(CardTypes.ACTION)
                .unique()
                .clan("Kiasyd")
                .poolCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        return isKiasydOrChangeling(game, actingMinion) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                }))
                        .assignable(vampireOfClan(Clan.KIASYD))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)
                                    || !Objects.equals(src.controllerId(), game.view().activePlayerId())) {
                                return;
                            }
                            UUID ctrlId = src.controllerId();
                            StandardGameActions.burnPermanentToAshHeap(game, src);
                            game.views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isReady().test(game, v)
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isKiasydOrChangeling(game, v)
                                            && !v.optionalBoolean(Attributes.SUCCESSFULLY_BLED_THIS_TURN, false))
                                    .toList()
                                    .forEach(v -> MinionActionResolvers.inflictNonCombatDamage(game, src, v, 1, false));
                            game.reconcile();
                        })));
    }

    private static boolean isKiasydOrChangeling(Game game, View v) {
        if (game == null || v == null) {
            return false;
        }
        return (isVampire().test(game, v) && hasClan(Clan.KIASYD).test(game, v))
                || (isAlly().test(game, v) && v.optionalCard().map(c -> c.hasSubtype(CardSubtypes.CHANGELING)).orElse(false));
    }

    // =========================================================================
    // 38. 101828 Songs of the Distant Vitae
    // =========================================================================

    /**
     * Builds {@code Songs of the Distant Vitae} ({@code 101828}): {@code +1} stealth {@code (D)};
     * {@code [qui]} send a ready vampire that committed diablerie since acting player's last turn
     * to torpor and burn 2 blood; {@code [QUI]} bleed with dynamic {@code +1} bleed if target
     * Methuselah controls a vampire that successfully gained blood hunting since acting player's
     * last turn ({@code [LSJ 20050720-2]}, {@code [LSJ 20020429]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder songsOfTheDistantVitae(String id) {
        BiPredicate<View, View> readyDiablerist = (actor, v) -> isRecentDiableristInPlay(actor, v, false);
        return CardBuilder.create(id)
                .name("Songs of the Distant Vitae")
                .type(CardTypes.ACTION)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> readyDiablerist.test(actor, t))
                                            .ifPresent(target -> {
                                                ActionCardHelpers.burnUpToBlood(target, 2);
                                                game.queue().push(Events.changeMinionRegion(
                                                        target.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(readyDiablerist)
                                .withDescription("Choose a ready vampire that committed diablerie since your last turn"))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(readyDiablerist)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (action == null || source == null || targetPlayer == null
                                || !action.sourceCardId().map(source.id()::equals).orElse(false)
                                || !(id + "_2").equals(action.definition().id())) {
                            return 0;
                        }
                        List<UUID> hunted = ActionCardHelpers.parseUuidCsv(
                                action.actingPlayer().optionalString(Attributes.RECENT_SUCCESSFUL_HUNT_VAMPIRES).orElse(null));
                        if (hunted.isEmpty()) {
                            return 0;
                        }
                        boolean targetControlsHunter = game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && targetPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && hunted.contains(v.id()));
                        return targetControlsHunter ? 1 : 0;
                    }
                });
    }

    // =========================================================================
    // 39. 101830 Soul Decoration
    // =========================================================================

    /**
     * Builds {@code Soul Decoration} ({@code 101830}): {@code +1} stealth; {@code [obf][vic]}
     * {@code (D)} bleed; {@code [OBF][VIC]} attach to actor allowing reusable {@code CANCEL_WINDOW}
     * cancellation of cards requiring {@code [aus]} played during bearer's action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulDecoration(String id) {
        return CardBuilder.create(id)
                .name("Soul Decoration")
                .type(CardTypes.ACTION)
                .disciplines("obf vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAll("obf", "vic"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireWithAllSuperior("obf", "vic"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_aus")
                        .name("Soul Decoration: Cancel Auspex Card")
                        .inPlayProvidedAbility()
                        .use()
                        .cancelWindow()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || subject == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            if (game.view().currentAction()
                                    .filter(a -> subject.id().equals(a.actingMinionId()))
                                    .isEmpty()) {
                                return false;
                            }
                            GameActionView pending = game.view().currentGameAction().orElse(null);
                            if (pending == null) {
                                return false;
                            }
                            Card playedCard = LibraryCardSupport.cancelWindowCard(pending).orElse(null);
                            return playedCard != null
                                    && CardRequirements.cardRequiresDiscipline(playedCard, pending.definition(), "aus");
                        })
                        .evaluate((game, av) -> av.cancelParent()));
    }

    // =========================================================================
    // 40. 101831 Soul Feasting (Remediated)
    // =========================================================================

    /**
     * Builds {@code Soul Feasting} ({@code 101831}): hunt action (dynamic {@code (D)} when burning
     * another Methuselah's wraith); optionally burns an in-play wraith for {@code +3} hunt blood
     * via {@code StandardGameActions.resolveHuntBloodGain}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulFeasting(String id) {
        return CardBuilder.create(id)
                .name("Soul Feasting")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .gameAction(soulFeastingMode(0, 0, vampireWith("nec")))
                .gameAction(soulFeastingMode(1, 1, vampireWithSuperior("nec")));
    }

    private static GameActionDefinitionBuilder soulFeastingMode(
            int stealth, int extraHunt, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .hunt()
                        .baseStealth(stealth)
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_CARD))
                        .resolveAction((game, action) -> {
                            int bonus = extraHunt;
                            View wraith = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && CardRequirements.isWraith(v))
                                    .orElse(null);
                            if (wraith != null) {
                                StandardGameActions.burnPermanentToAshHeap(game, wraith);
                                bonus += 3;
                            }
                            net.vekn.vtes.effects.standard.StandardMinionLifecycleActions.resolveHuntBloodGain(
                                    game, action, action.huntAmount() + bonus);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play Wraith (optional) to burn for +3 hunt blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.IN_PLAY)
                        .selections(0, 1)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && CardRequirements.isWraith(v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 41. 101833 Soul of the Earth
    // =========================================================================

    /**
     * Builds {@code Soul of the Earth} ({@code 101833}): Tremere / Tremere antitribu {@code +1}
     * stealth dynamic {@code (D)} attach to ready slave Gargoyle; host may burn it during
     * {@code PAY_COST} (or {@code Piper} per {@code [ANK 20210928]}) to reduce the blood/pool cost
     * of a Gargoyle ally or retainer by up to 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulOfTheEarth(String id) {
        BiPredicate<Game, View> slaveGargoyle = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v)
                && hasClan(Clan.GARGOYLE).test(g, v) && isSlave().test(g, v);
        return CardBuilder.create(id)
                .name("Soul of the Earth")
                .type(CardTypes.ACTION)
                .clan("Tremere / Tremere antitribu")
                .alternateCostSource(new CostModifier.AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostModifier.CostContext context, int poolCost) {
                        return 0;
                    }

                    @Override
                    public int availablePoolContribution(CostModifier.CostContext context, int bloodCost) {
                        return 0;
                    }

                    @Override
                    public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                        if (context == null || context.payingMinion() == null || context.card() == null) {
                            return -1;
                        }
                        if (!isGargoyleAllyOrRetainer(context.card())) {
                            return -1;
                        }
                        boolean attached = context.payingMinion().attachedViews().stream()
                                .anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(context.game(), att)
                                        && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                        return attached ? 3 : -1;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> slaveGargoyle.test(game, t))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target, null))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(slaveGargoyle)
                                .withDescription("Choose a ready slave Gargoyle to receive Soul of the Earth"))
                        .assignable(allOf(isVampire(), hasAnyClan(Clan.TREMERE, Clan.TREMERE_ANTITRIBU)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(slaveGargoyle)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_discount")
                        .name("Soul of the Earth: Burn for -3 Cost")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)
                                    || game.view().currentWindow() != GameWindow.PAY_COST) {
                                return false;
                            }
                            GameActionView payView = game.view().currentGameAction().orElse(null);
                            if (payView == null
                                    || !payView.optionalId(Attributes.COST_PAYING_MINION)
                                    .map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            int rem = payView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0)
                                    + payView.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            if (rem <= 0) {
                                return false;
                            }
                            Card paidCard = payView.optionalId(Attributes.COST_SOURCE_CARD)
                                    .filter(game::hasView)
                                    .flatMap(cid -> game.getView(cid).optionalCard())
                                    .orElse(null);
                            return paidCard != null && isGargoyleAllyOrRetainer(paidCard);
                        })
                        .evaluate((game, av) -> {
                            View src = av.provider().orElse(null);
                            GameActionView payView = av.parent();
                            if (src == null || payView == null) {
                                return;
                            }
                            int budget = 3;
                            int remBlood = payView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
                            int bDrop = Math.min(budget, remBlood);
                            if (bDrop > 0) {
                                payView.set(Attributes.BLOOD_COST_REMAINING, remBlood - bDrop);
                                budget -= bDrop;
                            }
                            int remPool = payView.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int pDrop = Math.min(budget, remPool);
                            if (pDrop > 0) {
                                payView.set(Attributes.POOL_COST_REMAINING, remPool - pDrop);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, src);
                            game.reconcile();
                        }));
    }

    private static boolean isGargoyleAllyOrRetainer(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        boolean allyOrRet = card.isAlly() || (type != null && type.contains("Retainer"));
        return allyOrRet && "Gargoyle".equalsIgnoreCase(card.get(Card.CLAN));
    }

    // =========================================================================
    // 42. 101834 Soul Painting
    // =========================================================================

    /**
     * Builds {@code Soul Painting} ({@code 101834}): {@code maxOnePerMinion}, 1 blood {@code +1}
     * stealth {@code (D)} attach to ready vampire; blocking vampires get {@code +1} intercept
     * (requiring actual {@code [aus]} at {@code [aus][pre]}, any vampire at {@code [AUS][PRE]});
     * attached vampire may burn it as a 0-stealth 1-blood action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulPainting(String id) {
        BiPredicate<Game, View> targetVamp = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v) && notHasAttachedCard(id).test(g, v);
        return CardBuilder.create(id)
                .name("Soul Painting")
                .type(CardTypes.ACTION)
                .disciplines("aus pre")
                .bloodCost(1)
                .maxOnePerMinion()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (source == null || actor == null || blocker == null
                                || !source.attachedToId().map(actor.id()::equals).orElse(false)
                                || !isVampire().test(game, blocker)) {
                            return 0;
                        }
                        boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                source.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                        return (sup || hasActualDiscipline("aus").test(game, blocker)) ? 1 : 0;
                    }
                })
                .gameAction(soulPaintingMode(false, vampireWithAll("aus", "pre"), targetVamp))
                .gameAction(soulPaintingMode(true, vampireWithAllSuperior("aus", "pre"), targetVamp))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Soul Painting: Burn (1 Blood)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    View actor = action.actingMinion();
                                    if (!src.isInPlay() || src.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, src)
                                            || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    game.reconcile();
                                })))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && readyWithBlood(1).test(game, subject)));
    }

    private static GameActionDefinitionBuilder soulPaintingMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<Game, View> targetVamp) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetVamp.test(game, t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> c.set(Attributes.EFFECT_LEVEL,
                                                superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                        : Attributes.EFFECT_LEVEL_INFERIOR)))))
                .argument(ActionCardHelpers.inPlayMinionArgument(targetVamp)
                        .withDescription("Choose a ready vampire to receive Soul Painting"))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(targetVamp)))
                .usable(StandardGameActions.handProviderUsable());
    }
}
