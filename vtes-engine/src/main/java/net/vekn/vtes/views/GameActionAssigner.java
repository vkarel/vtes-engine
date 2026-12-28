package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.GameActionMap;

import java.util.*;

/**
 * Package-private collaborator owned by {@link View} via composition to manage
 * the view's {@link GameActionMap}, intrinsic/card action assignment, and
 * push/pull synchronization of provided game actions across in-play entities.
 */
final class GameActionAssigner {

    private static final Set<String> GLOBAL_ATTACHED_PROVIDED_ACTIONS = Set.of(
            "100017:burn",
            "100101:burn",
            "100109:burn",
            "100158:burn_ref",
            "100167:move",
            "100197:burn",
            "100202:enter_combat",
            "100245:burn",
            "100299:stealth",
            "100300:burn_directed",
            "100346:steal",
            "100355:enter_combat",
            "100375:move_blood",
            "100416:burn",
            "100420:enter_combat",
            "100436:rush",
            "100436:burn",
            "100512:burn_self",
            "100514:burn_directed",
            "100527:unlock",
            "100527:move",
            "100546:enter_combat",
            "100562:burn_directed",
            "100566:burn_directed",
            "100654:yield_title",
            "100676:steal_pool",
            "100676:burn",
            "100880:enter_combat",
            "100884:enter_combat",
            "100894:burn",
            "burn_in_play:100894",
            "100897:enter_combat",
            "100902:burn",
            "burn_in_play:100902",
            "100940:move",
            "101054:unlock_choice",
            "101069:burn_ref",
            "101076:burn",
            "101084:burn_next_unlock",
            "101091:burn",
            "101105:burn",
            "101123:burn",
            "101132:burn",
            "101138:burn",
            "101152:burn",
            "101183:burn_next_unlock",
            "101195:bleed",
            "101212:burn",
            "101308:burn",
            "101311:unlock_choice",
            "101369:burn",
            "101372:unlock_upkeep",
            "101384:burn",
            "101418:enter_combat",
            "101487:enter_combat",
            "101489:chip_burn",
            "101587:enter_combat",
            "101627:burn",
            "101647:enter_combat",
            "101654:burn_on_unlock",
            "101666:burn_ref",
            "101710:cancel_action",
            "101713:burn",
            "101732:steal",
            "101733:burn",
            "101747:burn",
            "101749:enter_combat",
            "101757:burn",
            "101789:steal",
            "101822:unlock_choice",
            "101865:burn",
            "101872:burn",
            "101915:peek_libraries",
            "101933:burn_master",
            "101952:burn_ref",
            "burn_in_play:101984",
            "100084:burn_referendum",
            "101191:destroy",
            "102003:enter_combat",
            "102006:burn_edge",
            "102006:transfer",
            "102009:unlock_gain_blood",
            "102025:burn",
            "102042:burn_ref",
            "102055:enter_combat",
            "102056:upkeep",
            "102101:enter_combat",
            "102102:rush",
            "102145:enter_combat",
            "102148:rush",
            "102158:cancel_gehenna",
            "102198:burn",
            "burn_in_play:102358");

    private final View owner;
    private final GameActionMap gameActions = GameActionMap.create();

    /**
     * Constructs a game-action assigner for the given owning view.
     *
     * @param owner the owning view
     */
    GameActionAssigner(View owner) {
        this.owner = owner;
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * the owning view.
     *
     * @return list of assigned game action definitions
     */
    List<GameActionDefinition> gameActions() {
        if (owner.isAnyContested()) {
            return gameActionEntries().stream()
                    .map(GameActionMap.GameActionEntry::definition)
                    .toList();
        }
        return gameActions.values();
    }

    /**
     * Returns an unmodifiable list of assigned game action entries preserving their
     * originating provider entity UUID alongside each definition.
     *
     * @return list of provider-action entries assigned to the owning view
     */
    List<GameActionMap.GameActionEntry> gameActionEntries() {
        List<GameActionMap.GameActionEntry> base = gameActions.entries();
        Game game = owner.game();
        if (!owner.isAnyContested() || game == null || game.gameActionDefinitions() == null) {
            return base;
        }
        List<GameActionMap.GameActionEntry> combined = new ArrayList<>(base);
        addContestedStandardAction(combined, StandardGameActions.PAY_PERMANENT_CONTEST);
        addContestedStandardAction(combined, StandardGameActions.YIELD_PERMANENT_CONTEST);
        return Collections.unmodifiableList(combined);
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * the owning view that are usable in the current game state.
     *
     * @return list of usable game action definitions
     */
    List<GameActionDefinition> usableGameActions() {
        Game game = owner.game();
        return gameActionEntries().stream()
                .filter(entry -> entry.definition().isUsable(game, resolveActionProvider(entry.providerId()), owner))
                .map(GameActionMap.GameActionEntry::definition)
                .toList();
    }

    /**
     * Removes all game actions assigned to the owning view by the specified
     * provider entity UUID.
     *
     * @param providerId the UUID of the provider entity, must not be null
     */
    void removeFrom(UUID providerId) {
        TraceContext.of(owner, "removeGameActionsFrom")
                .argument("providerId", providerId)
                .requireNonNull(providerId, "Provider ID is null");
        gameActions.removeByProvider(providerId);
    }

    /**
     * Adds a single game action definition from the specified provider UUID to this
     * assigner's map.
     *
     * @param providerId the provider entity UUID
     * @param definition the game action definition
     */
    void add(UUID providerId, GameActionDefinition definition) {
        gameActions.add(providerId, definition);
    }

    /**
     * Synchronizes game actions provided by the owning view to eligible targets and
     * game actions received by the owning view from active in-play providers.
     */
    void syncProvided() {
        assignProvided();
        receiveProvided();
    }

    /**
     * Revokes all game actions provided by the owning view across all other views
     * in the game.
     */
    void revokeProvided() {
        Game game = owner.game();
        if (!hasGameViews(game)) {
            return;
        }
        UUID ownerId = owner.id();
        for (View view : game.views().toList()) {
            if (!view.id().equals(ownerId)) {
                view.removeGameActionsFrom(ownerId);
            }
        }
    }

    /**
     * Assigns self-owned card, merged-card, and intrinsic game actions to the
     * owning view.
     */
    void assignSelf() {
        Game game = owner.game();
        if (game == null || game.gameActionDefinitions() == null) {
            return;
        }
        UUID ownerId = owner.id();
        gameActions.removeByProvider(ownerId);
        owner.optionalCard().ifPresent(card -> card.gameActions(game)
                .filter(def -> def.isAssignable(game, owner))
                .forEach(def -> gameActions.add(ownerId, def)));
        owner.optionalMergedCard().ifPresent(mergedCard -> mergedCard.gameActions(game)
                .filter(def -> def.isAssignable(game, owner))
                .forEach(def -> gameActions.add(ownerId, def)));
        for (String actionId : owner.intrinsicGameActionIds()) {
            game.gameActionDefinitions().findById(actionId)
                    .filter(def -> def.isAssignable(game, owner))
                    .ifPresent(def -> gameActions.add(ownerId, def));
        }
        if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game, owner)) {
            Set<String> alreadyAssigned = new HashSet<>();
            for (GameActionMap.GameActionEntry entry : gameActions.entries()) {
                if (ownerId.equals(entry.providerId())) {
                    alreadyAssigned.add(entry.definition().id());
                }
            }
            for (String vampActionId : List.of(
                    net.vekn.vtes.effects.standard.StandardGameActions.HUNT,
                    net.vekn.vtes.effects.standard.StandardGameActions.GO_ANARCH,
                    net.vekn.vtes.effects.standard.StandardGameActions.RESCUE,
                    net.vekn.vtes.effects.standard.StandardGameActions.RESCUE_SELF,
                    net.vekn.vtes.effects.standard.StandardGameActions.DIABLERIE,
                    net.vekn.vtes.effects.standard.StandardGameActions.CAST_VOTES,
                    net.vekn.vtes.effects.standard.StandardGameActions.CAST_BALLOT,
                    net.vekn.vtes.effects.standard.StandardGameActions.PAY_TITLE_CONTEST,
                    net.vekn.vtes.effects.standard.StandardGameActions.YIELD_TITLE_CONTEST)) {
                if (alreadyAssigned.add(vampActionId)) {
                    game.gameActionDefinitions()
                            .findById(vampActionId)
                            .filter(def -> def.isAssignable(game, owner))
                            .ifPresent(def -> gameActions.add(ownerId, def));
                }
            }
            if (owner.optionalInteger(Attributes.DUAL_FORM_EXTRA_UNLOCK, 0) > 0
                    && alreadyAssigned.add(net.vekn.vtes.cards.library.action.ActionShard2StubHelpersD.DUAL_FORM_UNLOCK_AGAIN)) {
                game.gameActionDefinitions()
                        .findById(net.vekn.vtes.cards.library.action.ActionShard2StubHelpersD.DUAL_FORM_UNLOCK_AGAIN)
                        .filter(def -> def.isAssignable(game, owner))
                        .ifPresent(def -> gameActions.add(ownerId, def));
            }
            if (owner.optionalBoolean(Attributes.FIENDISH_TONGUE_UNLOCK_READY, false)
                    && alreadyAssigned.add(StandardGameActions.FIENDISH_TONGUE_UNLOCK)) {
                game.gameActionDefinitions()
                        .findById(StandardGameActions.FIENDISH_TONGUE_UNLOCK)
                        .filter(def -> def.isAssignable(game, owner))
                        .ifPresent(def -> gameActions.add(ownerId, def));
            }
            if (owner.optionalBoolean(Attributes.PORTRAIT_BLEED_PENDING, false)
                    && alreadyAssigned.add(net.vekn.vtes.cards.library.action.ActionShard6StubHelpersPaToPo.PORTRAIT_BLEED)) {
                game.gameActionDefinitions()
                        .findById(net.vekn.vtes.cards.library.action.ActionShard6StubHelpersPaToPo.PORTRAIT_BLEED)
                        .filter(def -> def.isAssignable(game, owner))
                        .ifPresent(def -> gameActions.add(ownerId, def));
            }
            if (net.vekn.vtes.cards.CardRequirements.isSlave().test(game, owner)
                    && alreadyAssigned.add(net.vekn.vtes.effects.standard.StandardGameActions.SLAVE_INTERCEPT_COMBAT)) {
                game.gameActionDefinitions()
                        .findById(net.vekn.vtes.effects.standard.StandardGameActions.SLAVE_INTERCEPT_COMBAT)
                        .filter(def -> def.isAssignable(game, owner))
                        .ifPresent(def -> gameActions.add(ownerId, def));
            }
        }
        if (owner.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)) {
            game.gameActionDefinitions()
                    .findById("101845:mummy_rush")
                    .filter(def -> def.isAssignable(game, owner))
                    .ifPresent(def -> gameActions.add(ownerId, def));
        }
    }

    /**
     * Pushes provided game actions from the owning view to eligible target views.
     */
    void assignProvided() {
        Game game = owner.game();
        if (!hasGameViews(game)) {
            return;
        }
        revokeProvided();
        boolean providerActiveInPlay = isProviderActiveInPlay(game, owner);
        List<GameActionDefinition> provided = new ArrayList<>();
        owner.optionalCard().ifPresent(card -> card.providedGameActions(game).forEach(provided::add));
        owner.optionalMergedCard().ifPresent(mergedCard -> mergedCard.providedGameActions(game).forEach(provided::add));
        if (providerActiveInPlay && net.vekn.vtes.cards.CardRequirements.isRedList().test(game, owner)) {
            addUniqueProvidedDef(game, provided, net.vekn.vtes.effects.standard.StandardGameActions.RED_LIST_MARK);
            addUniqueProvidedDef(game, provided, net.vekn.vtes.effects.standard.StandardGameActions.RED_LIST_ENTER_COMBAT);
        }
        if (!providerActiveInPlay) {
            provided.removeIf(def -> !def.allowOutOfPlayProvider());
        }
        if (provided.isEmpty()) {
            return;
        }
        UUID ownerId = owner.id();
        if (!providerActiveInPlay) {
            for (View target : game.views().toList()) {
                if (target.type() == EntityType.PLAYER && target.canReceiveProvidedGameActions()) {
                    provided.stream()
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActionAssigner().add(ownerId, def));
                }
            }
            return;
        }
        Optional<UUID> hostId = owner.attachedToId();
        boolean attachedToNonPlayer = isAttachedToNonPlayer(game, hostId);
        if (attachedToNonPlayer) {
            Set<UUID> ancestorHosts = collectAncestorHostIds(game, owner);
            for (View target : game.views().toList()) {
                if (!target.canReceiveProvidedGameActions() || target.id().equals(ownerId)) {
                    continue;
                }
                if (ancestorHosts.contains(target.id()) || target.type() == EntityType.PLAYER) {
                    provided.stream()
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActionAssigner().add(ownerId, def));
                } else {
                    provided.stream()
                            .filter(def -> isGlobalAttachedProvidedAction(def.id()))
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActionAssigner().add(ownerId, def));
                }
            }
        } else if (!requiresAttachment(owner)) {
            for (View target : game.views().toList()) {
                if (!target.id().equals(ownerId) && target.canReceiveProvidedGameActions()) {
                    provided.stream()
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActionAssigner().add(ownerId, def));
                }
            }
        }
    }

    /**
     * Pulls provided game actions from active in-play provider views onto the
     * owning view.
     */
    void receiveProvided() {
        Game game = owner.game();
        if (!hasGameViews(game) || game.gameActionDefinitions() == null) {
            return;
        }
        UUID ownerId = owner.id();
        gameActions.removeExternalProviders(ownerId);
        if (!owner.canReceiveProvidedGameActions()) {
            return;
        }
        for (View provider : game.views().toList()) {
            if (provider.id().equals(ownerId) || !hasPotentialProvidedActions(game, provider)) {
                continue;
            }
            boolean providerActiveInPlay = isProviderActiveInPlay(game, provider);
            if (!providerActiveInPlay) {
                if (owner.type() != EntityType.PLAYER) {
                    continue;
                }
                provider.optionalCard().ifPresent(card -> card.providedGameActions(game)
                        .filter(GameActionDefinition::allowOutOfPlayProvider)
                        .filter(def -> def.isAssignable(game, owner))
                        .forEach(def -> gameActions.add(provider.id(), def)));
                provider.optionalMergedCard().ifPresent(mergedCard -> mergedCard.providedGameActions(game)
                        .filter(GameActionDefinition::allowOutOfPlayProvider)
                        .filter(def -> def.isAssignable(game, owner))
                        .forEach(def -> gameActions.add(provider.id(), def)));
                continue;
            }
            Optional<UUID> attachedTarget = provider.attachedToId();
            boolean attachedToNonPlayer = isAttachedToNonPlayer(game, attachedTarget);
            boolean applies = attachedToNonPlayer
                    ? (collectAncestorHostIds(game, provider).contains(ownerId) || owner.type() == EntityType.PLAYER)
                    : !requiresAttachment(provider);
            provider.optionalCard().ifPresent(card -> card.providedGameActions(game)
                    .filter(def -> applies
                            || (attachedToNonPlayer && isGlobalAttachedProvidedAction(def.id())))
                    .filter(def -> def.isAssignable(game, owner))
                    .forEach(def -> gameActions.add(provider.id(), def)));
            provider.optionalMergedCard().ifPresent(mergedCard -> mergedCard.providedGameActions(game)
                    .filter(def -> applies
                            || (attachedToNonPlayer && isGlobalAttachedProvidedAction(def.id())))
                    .filter(def -> def.isAssignable(game, owner))
                    .forEach(def -> gameActions.add(provider.id(), def)));
            if (applies && net.vekn.vtes.cards.CardRequirements.isRedList().test(game, provider)) {
                for (String rlId : List.of(
                        net.vekn.vtes.effects.standard.StandardGameActions.RED_LIST_MARK,
                        net.vekn.vtes.effects.standard.StandardGameActions.RED_LIST_ENTER_COMBAT)) {
                    game.gameActionDefinitions().findById(rlId)
                            .filter(def -> def.isAssignable(game, owner))
                            .ifPresent(def -> gameActions.add(provider.id(), def));
                }
            }
            if (owner.type() == EntityType.PLAYER
                    && provider.optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS, 0) > 0) {
                game.gameActionDefinitions().findById("100851:pathos_decay")
                        .filter(def -> def.isAssignable(game, owner))
                        .ifPresent(def -> gameActions.add(provider.id(), def));
            }
        }
    }

    private static void addUniqueProvidedDef(Game game, List<GameActionDefinition> target, String actionId) {
        if (target.stream().anyMatch(def -> actionId.equals(def.id()))) {
            return;
        }
        game.gameActionDefinitions().findById(actionId).ifPresent(target::add);
    }

    /**
     * Refreshes self and provided game actions for the owning view.
     */
    private static Set<UUID> collectAncestorHostIds(Game game, View provider) {
        Set<UUID> hosts = new LinkedHashSet<>();
        UUID current = provider.attachedToId().orElse(null);
        while (current != null && hosts.add(current)) {
            if (!game.hasView(current)) {
                break;
            }
            View hostView = game.getView(current);
            if (hostView.type() == EntityType.PLAYER) {
                break;
            }
            current = hostView.attachedToId().orElse(null);
        }
        return hosts;
    }

    void refresh() {
        assignSelf();
        syncProvided();
    }

    /**
     * Refreshes game actions for the owning view and its attached host, if any.
     */
    void refreshAffected() {
        refresh();
        Game game = owner.game();
        if (hasGameViews(game)) {
            owner.attachedToId()
                    .flatMap(hostId -> game.views().filter(v -> v.id().equals(hostId)).findFirst())
                    .ifPresent(host -> host.gameActionAssigner().refresh());
        }
    }

    private void addContestedStandardAction(List<GameActionMap.GameActionEntry> target, String actionId) {
        if (target.stream().anyMatch(e -> actionId.equals(e.definition().id()))) {
            return;
        }
        owner.game().gameActionDefinitions().findById(actionId)
                .ifPresent(def -> target.add(new GameActionMap.GameActionEntry(owner.id(), def)));
    }

    private View resolveActionProvider(UUID providerId) {
        Game game = owner.game();
        if (providerId == null || providerId.equals(owner.id()) || !hasGameViews(game)) {
            return owner;
        }
        return game.views()
                .filter(v -> providerId.equals(v.id()))
                .findFirst()
                .orElse(owner);
    }

    private static boolean hasGameViews(Game game) {
        return game != null && game.views() != null;
    }

    private static boolean isAttachedToNonPlayer(Game game, Optional<UUID> hostId) {
        return hostId.isPresent()
                && game.views()
                .filter(target -> target.id().equals(hostId.get()))
                .findFirst()
                .map(target -> target.type() != EntityType.PLAYER)
                .orElse(true);
    }

    private static boolean requiresAttachment(View view) {
        return view.optionalCard()
                .map(card -> {
                    String cardType = card.get(Card.TYPE);
                    return "Equipment".equals(cardType) || "Retainer".equals(cardType);
                })
                .orElse(false);
    }

    private static boolean hasPotentialProvidedActions(Game game, View provider) {
        Card primary = provider.optionalCard().orElse(null);
        if (primary != null && !primary.providedGameActionIds().isEmpty()) {
            return true;
        }
        Card merged = provider.optionalMergedCard().orElse(null);
        if (merged != null && !merged.providedGameActionIds().isEmpty()) {
            return true;
        }
        return provider.isInPlay()
                && (net.vekn.vtes.cards.CardRequirements.isRedList().test(game, provider)
                || provider.optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS, 0) > 0);
    }

    private static boolean isProviderActiveInPlay(Game game, View provider) {
        if (!provider.isInPlay()
                || provider.isAnyContested()
                || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)) {
            return false;
        }
        Card card = provider.optionalCard().orElse(null);
        if (card != null && "Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
            View host = provider.attachedTo().orElse(null);
            if (host != null) {
                if (host.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                    return false;
                }
                if (!card.isRetainerTorporActive()
                        && host.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class, null)
                        == net.vekn.vtes.enums.Region.TORPOR) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isGlobalAttachedProvidedAction(String defId) {
        return defId != null
                && (GLOBAL_ATTACHED_PROVIDED_ACTIONS.contains(defId)
                || defId.startsWith("fee_stake_burn:"));
    }
}
