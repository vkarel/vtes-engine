package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasGehennaEventInPlay;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 9C Group 5 crypt vampires (20 special-text Group 5
 * vampires).
 */
public final class VampireWave9CFactories {

    private static final String LUNA_USED_REF_KEY = "usedRef:200885";

    private VampireWave9CFactories() {
    }

    /**
     * Builds the innate ranged steal strike of {@code Lord Leopold Valdemar} ({@code 201517}):
     * strike, ranged: steal 2 blood or life (becoming blood).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder leopoldRangedStealStrike() {
        return CombatEffectDefinition.builder("201517:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("201517:steal_2", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (isVampire().test(game, opp)) {
                                int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    opp.set(Attributes.BLOOD, opp.optionalInteger(Attributes.BLOOD, 0) - stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            } else {
                                int currentLife = opp.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, currentLife);
                                if (stolen > 0) {
                                    int remaining = currentLife - stolen;
                                    if (remaining <= 0) {
                                        opp.burn(Region.ASH_HEAP);
                                    } else {
                                        opp.set(Attributes.LIFE, remaining);
                                    }
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds the polling-step vote-boost ability of {@code Luna Giovanni} ({@code 200885}):
     * once per referendum during polling (even while locked), remove X political action cards
     * from any ash heaps from the game to gain +X votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lunaRemovePoliticalForVotes() {
        String actionId = "200885:remove_pol_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Luna Giovanni: Remove Political Cards from Ash Heaps for +X Votes")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 99)
                        .candidates(av -> politicalCardsInAnyAshHeap(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !hasActiveReferendum().test(game, provider)
                            || !inReferendumState(ReferendumState.POLLING).test(game, provider)) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.id().toString().equals(provider.optionalString(LUNA_USED_REF_KEY).orElse(null))) {
                        return false;
                    }
                    return !politicalCardsInAnyAshHeap(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(luna -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            List<UUID> chosenIds = parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            int removed = 0;
                            for (UUID cid : chosenIds) {
                                if (game.hasView(cid)) {
                                    View card = game.getView(cid);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                            && isPoliticalActionCard(card)) {
                                        card.moveTo(Region.REMOVED);
                                        removed++;
                                    }
                                }
                            }
                            if (removed > 0) {
                                luna.set(LUNA_USED_REF_KEY, ref.id().toString());
                                ref.addMinionBonusVotes(luna.id(), removed);
                                game.reconcile();
                            }
                        })));
    }

    private static List<UUID> politicalCardsInAnyAshHeap(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(VampireWave9CFactories::isPoliticalActionCard)
                .map(View::id)
                .toList();
    }

    private static boolean isPoliticalActionCard(View v) {
        return v.optionalCard()
                .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Builds the political action of {@code Montecalme} ({@code 201007}): call a referendum to
     * burn any location as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder montecalmeBurnLocationPolitical() {
        String actionId = "201007:burn_location_ref";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Montecalme: Call Referendum to Burn Any Location (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("201007:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(View::isInPlay)
                                        .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(loc -> {
                                    loc.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views()
                                .anyMatch(v -> v.isInPlay()
                                        && v.optionalCard().map(Card::isLocation).orElse(false))));
    }

    /**
     * Builds the reaction blood surcharge {@link CostModifier} of {@code Nergal (ADV)}
     * ({@code 201049}): while Nergal is acting, reaction cards cost +1 blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier nergalReactionSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.actionType() != GameActionType.REACTION) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean nergalActing = ctx.game().view().currentAction()
                    .flatMap(ActionView::actingMinion)
                    .filter(actor -> !actor.isContested())
                    .filter(actor -> "201049".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            return nergalActing ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the unlock-phase removal ability of {@code Philippe de Marseilles} ({@code 201122}):
     * if there are any Gehenna cards in play during your unlock phase, remove Philippe from the
     * game to gain 6 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder philippeRemoveForPool() {
        String actionId = "201122:gehenna_remove_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Philippe de Marseilles: Remove from Game for 6 Pool (Gehenna in Play)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && hasGehennaEventInPlay().test(game, provider))
                .evaluate((game, av) -> av.provider().ifPresent(philippe -> {
                    PlayerView ctrl = game.view().player(philippe.controllerId());
                    philippe.burn(Region.REMOVED);
                    ctrl.set(Attributes.POOL, ctrl.optionalInteger(Attributes.POOL, 0) + 6);
                    game.reconcile();
                }));
    }

    /**
     * Builds a conditional {@code +1 strength} {@link AttributeEffect} in combat when the
     * opposing minion matches {@code opponentPredicate} (used by {@code Rathmere},
     * {@code Righteous Endeavor}, and {@code Sheva Carr}).
     *
     * @param description       human-readable bonus explanation
     * @param opponentPredicate predicate tested against {@code (game, opposingMinion)}
     * @return dynamic {@link AttributeEffect} on {@link Attributes#STRENGTH}
     */
    public static AttributeEffect conditionalCombatStrengthBonus(
            String description, BiPredicate<Game, View> opponentPredicate) {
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
                if (host == null || host.isContested() || host.game() == null) {
                    return current;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return current;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return current;
                }
                View opp = host.game().getView(oppId);
                if (!opponentPredicate.test(host.game(), opp)) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), description);
            }
        };
    }

    /**
     * Builds the {@code +1 strength} vs Sabbat vampire effect of {@code Rathmere}
     * ({@code 201168}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    public static AttributeEffect rathmereStrengthEffect() {
        return conditionalCombatStrengthBonus(
                "+1 strength from Rathmere (vs Sabbat vampire)",
                (game, opp) -> isVampire().test(game, opp) && hasSect(Sect.SABBAT).test(game, opp));
    }

    /**
     * Builds the {@code +1 strength} vs infernal minion effect of {@code Righteous Endeavor}
     * ({@code 201191}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    public static AttributeEffect righteousEndeavorStrengthEffect() {
        return conditionalCombatStrengthBonus(
                "+1 strength from Righteous Endeavor (vs infernal minion)",
                (game, opp) -> isInfernal().test(game, opp));
    }

    /**
     * Builds the {@code +1 strength} vs Lasombra effect of {@code Sheva Carr} ({@code 201283}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    public static AttributeEffect shevaCarrStrengthEffect() {
        return conditionalCombatStrengthBonus(
                "+1 strength from Sheva Carr (vs Lasombra)",
                (game, opp) -> hasClan("Lasombra").test(game, opp));
    }

    /**
     * Builds the discard-phase multi-discard ability of {@code Ruxandra} ({@code 201214}): spend
     * 1 discard phase action and lock Ruxandra (even in torpor) to discard any number of cards at
     * once and replace them.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ruxandraMultiDiscard() {
        String actionId = "201214:multi_discard";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ruxandra: Lock and Spend Discard Action to Discard Any Number of Cards")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 99)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.DISCARD).test(game, subject)
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1 && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ruxandra -> {
                    PlayerView ctrl = game.view().player(ruxandra.controllerId());
                    int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                    if (remaining < 1) {
                        return;
                    }
                    List<UUID> chosenIds = parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    List<CardView> toDiscard = new ArrayList<>();
                    for (UUID cid : chosenIds) {
                        if (game.hasView(cid)) {
                            CardView card = game.getView(cid, CardView.class);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && ctrl.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                toDiscard.add(card);
                            }
                        }
                    }
                    if (!toDiscard.isEmpty()) {
                        ruxandra.set(Attributes.LOCKED, true);
                        ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                        for (CardView card : toDiscard) {
                            ctrl.discardCard(card);
                        }
                        int draws = Math.min(toDiscard.size(), ctrl.library().size());
                        if (draws > 0) {
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                        }
                    }
                }));
    }

    /**
     * Builds the discard-phase unlock ability of {@code Saul Meira} ({@code 201247}): during your
     * discard phase, burn 1 blood to unlock another ready Black Hand vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulMeiraDiscardUnlock() {
        String actionId = "201247:discard_unlock_bh";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Saul Meira: Burn 1 Blood to Unlock Another Ready Black Hand Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(saul -> av.game().views()
                                .filter(v -> isLockedOtherBlackHandVampire(av.game(), saul, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isLockedOtherBlackHandVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(saul -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(saul, 1);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

    private static boolean isLockedOtherBlackHandVampire(Game game, View saul, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(saul.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && CardRequirements.isBlackHand().test(game, v);
    }

    /**
     * Builds the round-1 optional press combat effect of {@code Shaggydog} ({@code 201271}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder shaggydogFirstRoundPress() {
        return CombatEffectDefinition.builder("201271:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201271:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1)
                        .build());
    }

    /**
     * Builds the lock-for-bleed ability of {@code Sheela Na Gig} ({@code 201279}): during a bleed
     * action, lock Sheela (even in torpor) to give an acting Tremere antitribu you control
     * +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sheelaLockForBleed() {
        String actionId = "201279:lock_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sheela Na Gig: Lock to Give Acting Tremere antitribu +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVED
                            || action.state() == ActionState.IN_COMBAT) {
                        return false;
                    }
                    return action.actingMinion()
                            .filter(actor -> provider.controllerId()
                                    .equals(actor.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(actor -> hasClan("Tremere antitribu").test(game, actor))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sheela -> game.view().currentAction()
                        .ifPresent(action -> {
                            sheela.set(Attributes.LOCKED, true);
                            action.set(Attributes.BLEED_AMOUNT,
                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        })));
    }

    private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            UUID id = Conversions.toId(token.trim());
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }
}
