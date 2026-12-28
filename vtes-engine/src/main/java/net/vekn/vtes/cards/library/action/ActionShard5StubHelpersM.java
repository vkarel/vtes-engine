package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 5 M-prefix cards ({@code 101138} through {@code 101258}).
 */
public final class ActionShard5StubHelpersM {

    private static final String MADMANS_QUILL_ID = "101138";
    private static final String MARK_OF_DAMNATION_ID = "101166";
    private static final String MASOCHISM_ID = "101180";
    private static final String MIND_OF_A_KILLER_ID = "101213";
    private static final String MINOR_CURSE_ID = "101220";
    private static final String MONOMANCY_ID = "101241";
    private static final String MURICIAS_CALL_CHOOSE = "101255:choose_retainer";

    private static final Set<Clan> MOZAMBIQUE_UNLOCK_CLANS = EnumSet.of(
            Clan.AKUNANSE,
            Clan.GURUHI,
            Clan.ISHTARRI,
            Clan.OSEBO,
            Clan.BANU_HAQIM,
            Clan.MINISTRY,
            Clan.RAVNOS,
            Clan.LASOMBRA,
            Clan.TZIMISCE,
            Clan.HARBINGER_OF_SKULLS,
            Clan.SALUBRI_ANTITRIBU);

    private ActionShard5StubHelpersM() {
    }

    // =========================================================================
    // 1. 101138 Madman's Quill
    // =========================================================================

    /**
     * Builds {@code Madman's Quill} ({@code 101138}): 1 blood; {@code [aus][dem]} Ⓓ bleed with
     * {@code +2} bleed; {@code [AUS][DEM]} Ⓓ attach to a ready minion controlled by prey (not
     * usable if a Madman's Quill is already on any minion controlled by prey); vampires with
     * {@code [dem]} get {@code +1} bleed against the attached minion's controller; any vampire can
     * burn this card as an undirected action costing 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder madmansQuill(String id) {
        return CardBuilder.create(id)
                .name("Madman's Quill")
                .type(CardTypes.ACTION)
                .disciplines("aus dem")
                .bloodCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (game == null || source == null || actingMinion == null || targetPlayer == null) {
                            return 0;
                        }
                        Optional<View> hostOpt = source.attachedTo();
                        if (hostOpt.isEmpty() || !targetPlayer.id().equals(hostOpt.get().controllerId())) {
                            return 0;
                        }
                        return vampireWith("dem").test(game, actingMinion) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAll("aus", "dem"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (prey == null || prey.isOusted()
                                            || preyHasMadmansQuill(game, prey.id())) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(t -> isReady().test(game, t)
                                                    && isMinion().test(game, t)
                                                    && !t.isAnyContested()
                                                    && prey.id().equals(t.controllerId()))
                                            .ifPresent(target -> attachCardWithEnterPlay(
                                                    game, action, target, action.actingPlayerId(), null));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by your prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyReadyMinionIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireWithAllSuperior("aus", "dem"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> {
                                    if (game == null || s == null) {
                                        return false;
                                    }
                                    PlayerView prey = game.view().player(s.controllerId()).prey();
                                    return prey != null && !prey.isOusted()
                                            && !preyHasMadmansQuill(game, prey.id())
                                            && !preyReadyMinionIds(game, s.controllerId()).isEmpty();
                                }))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Madman's Quill")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .variableBloodCost((game, action) -> 2)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    private static boolean preyHasMadmansQuill(Game game, UUID preyId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && preyId.equals(v.controllerId())
                && isMinion().test(game, v)
                && v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && MADMANS_QUILL_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

    private static List<UUID> preyReadyMinionIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && prey.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 2. 101166 Mark of Damnation
    // =========================================================================

    /**
     * Builds {@code Mark of Damnation} ({@code 101166}): 1 blood; {@code [ser]} Ⓓ attach to a
     * ready vampire controlled by prey (any opposing minion in combat gets {@code +1} strength and
     * 1 optional press to continue combat; attached vampire may burn this card as an undirected
     * action); {@code [SER]} opposing minions get {@code +2} strength instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder markOfDamnation(String id) {
        return CardBuilder.create(id)
                .name("Mark of Damnation")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .bloodCost(1)
                .combatModifier(new CombatModifier() {
                    @Override
                    public int strengthDelta(
                            Game game, CombatView combat, View source, View minion, View opponent) {
                        if (source == null || opponent == null) {
                            return 0;
                        }
                        if (!source.attachedToId().map(opponent.id()::equals).orElse(false)) {
                            return 0;
                        }
                        boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                source.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                        return sup ? 2 : 1;
                    }
                })
                .gameAction(markOfDamnationPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("ser")))
                .gameAction(markOfDamnationPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("ser")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Mark of Damnation")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    private static GameActionDefinitionBuilder markOfDamnationPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView prey = action.actingPlayer().prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            action.targetMinion()
                                    .filter(t -> isReady().test(game, t)
                                            && isVampire().test(game, t)
                                            && !t.isAnyContested()
                                            && prey.id().equals(t.controllerId()))
                                    .ifPresent(target -> attachCardWithEnterPlay(
                                            game, action, target, action.actingPlayerId(),
                                            c -> c.setEffectLevel(level)));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire controlled by your prey")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> preyReadyVampireIds(av.game(), av.controllerId()))
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        readyWithBlood(1),
                        (game, s) -> game != null && s != null
                                && !preyReadyVampireIds(game, s.controllerId()).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<UUID> preyReadyVampireIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && prey.id().equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 3. 101180 Masochism
    // =========================================================================

    /**
     * Builds {@code Masochism} ({@code 101180}): {@code +1} stealth; {@code [for]} attach to
     * acting vampire (gain 1 rush counter per point of combat or non-combat damage inflicted,
     * capped at capacity; remove X rush counters when playing a card to reduce its blood cost by
     * X); {@code [FOR]} also gain 1 additional rush counter at the end of any round of combat in
     * which the vampire takes damage ({@code [RTR 20030519]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masochism(String id) {
        return CardBuilder.create(id)
                .name("Masochism")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .usesCounters()
                .survivesZeroCounters()
                .alternateCostSource(new CostModifier.AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                        if (context == null || context.payingMinion() == null || context.card() == null) {
                            return 0;
                        }
                        int cap = Math.max(0, context.payingMinion().integerValue(Attributes.CAPACITY, 0).value());
                        return context.payingMinion().attachedViews().stream()
                                .filter(att -> att.isInPlay()
                                        && !att.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(context.game(), att)
                                        && MASOCHISM_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(att -> Math.min(att.optionalInteger(Attributes.COUNTERS, 0), cap))
                                .sum();
                    }
                })
                .gameAction(masochismPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("for")))
                .gameAction(masochismPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("for")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_blood")
                        .name("Masochism: Remove Rush Counters for Blood Cost")
                        .inPlayProvidedAbility()
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            if (host == null) {
                                return false;
                            }
                            int cap = Math.max(0, host.integerValue(Attributes.CAPACITY, 0).value());
                            int counters = Math.min(provider.optionalInteger(Attributes.COUNTERS, 0), cap);
                            if (counters <= 0) {
                                return false;
                            }
                            return CardCostCalculator.findActivePayCostView(game)
                                    .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                                    .filter(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD).isPresent())
                                    .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                            .map(host.id()::equals)
                                            .orElse(false))
                                    .isPresent();
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many Masochism rush counters to remove")
                                .min(av -> 1)
                                .max(av -> {
                                    int counters = av.provider()
                                            .map(p -> {
                                                int cap = p.attachedTo()
                                                        .map(h -> Math.max(0, h.integerValue(Attributes.CAPACITY, 0).value()))
                                                        .orElse(0);
                                                return Math.min(p.optionalInteger(Attributes.COUNTERS, 0), cap);
                                            })
                                            .orElse(0);
                                    int rem = CardCostCalculator.findActivePayCostView(av.game())
                                            .map(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0))
                                            .orElse(0);
                                    return Math.max(1, Math.min(counters, rem));
                                })
                                .unit("rush counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            int cap = provider.attachedTo()
                                    .map(h -> Math.max(0, h.integerValue(Attributes.CAPACITY, 0).value()))
                                    .orElse(0);
                            int counters = Math.min(provider.optionalInteger(Attributes.COUNTERS, 0), cap);
                            int amt = av.optionalInteger(Attributes.AMOUNT, 0);
                            if (amt <= 0 || amt > counters) {
                                return;
                            }
                            provider.set(Attributes.COUNTERS, counters - amt);
                            CardCostCalculator.reduceRemainingCost(game, amt, 0);
                        })));
    }

    private static GameActionDefinitionBuilder masochismPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> attachCardWithEnterPlay(
                                game, action, action.actingMinion(), action.actingPlayerId(),
                                c -> {
                                    c.setEffectLevel(level);
                                    c.set(Attributes.COUNTERS, 0);
                                })))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 4. 101213 Mind of a Killer
    // =========================================================================

    /**
     * Builds {@code Mind of a Killer} ({@code 101213}): {@code +1} stealth; {@code [dem]} Ⓓ
     * attach to a ready minion ({@code +1} strength; burn after combat ends; during host's discard
     * phase burn this card and inflict 2 unpreventable environmental damage on another ready minion
     * controlled by host's controller); {@code [DEM]} also lock attached minion after burning.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mindOfAKiller(String id) {
        return CardBuilder.create(id)
                .name("Mind of a Killer")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Mind of a Killer (+1 strength)"))
                .gameAction(mindOfAKillerPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("dem")))
                .gameAction(mindOfAKillerPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("dem")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_burn")
                        .name("Mind of a Killer: Burn and Inflict 2 Damage")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> isMindOfAKillerDiscardActive(game, provider, subject)
                                && !otherReadyMinionsOfHostController(game, provider).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready minion you control to take 2 unpreventable environmental damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .map(p -> otherReadyMinionsOfHostController(av.game(), p))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            View host = card.attachedTo().orElse(null);
                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    card.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            if (target != null && isReady().test(game, target) && isMinion().test(game, target)) {
                                MinionActionResolvers.inflictNonCombatDamage(game, card, target, 2, false);
                            }
                            if (superior && host != null && host.isInPlay()) {
                                host.set(Attributes.LOCKED, true);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_burn_no_other")
                        .name("Mind of a Killer: Burn")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> isMindOfAKillerDiscardActive(game, provider, subject)
                                && otherReadyMinionsOfHostController(game, provider).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            View host = card.attachedTo().orElse(null);
                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    card.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            if (superior && host != null && host.isInPlay()) {
                                host.set(Attributes.LOCKED, true);
                            }
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder mindOfAKillerPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> isReady().test(game, t)
                                        && isMinion().test(game, t)
                                        && !t.isAnyContested())
                                .ifPresent(target -> attachCardWithEnterPlay(
                                        game, action, target, target.controllerId(),
                                        c -> c.setEffectLevel(level)))))
                .argument(ActionCardHelpers.anyReadyMinionArg())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(allOf(isReady(), isMinion()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isMindOfAKillerDiscardActive(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay()
                || provider.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, provider)) {
            return false;
        }
        View host = provider.attachedTo().orElse(null);
        return host != null
                && host.isInPlay()
                && subject.id().equals(host.controllerId());
    }

    private static List<UUID> otherReadyMinionsOfHostController(Game game, View provider) {
        View host = provider.attachedTo().orElse(null);
        if (host == null) {
            return List.of();
        }
        UUID ctrlId = host.controllerId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && !v.id().equals(host.id())
                        && ctrlId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 5. 101220 Minor Curse
    // =========================================================================

    /**
     * Builds {@code Minor Curse} ({@code 101220}): {@code +1} stealth, burn option; {@code [mal]}
     * Ⓓ attach to any ready minion (cards played by this minion are not replaced until the end of
     * the action); {@code [MAL]} cards are not replaced until the discard phase of that turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder minorCurse(String id) {
        return CardBuilder.create(id)
                .name("Minor Curse")
                .type(CardTypes.ACTION)
                .disciplines("mal")
                .burnOption()
                .gameAction(minorCursePlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("mal")))
                .gameAction(minorCursePlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("mal")));
    }

    private static GameActionDefinitionBuilder minorCursePlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> isReady().test(game, t)
                                        && isMinion().test(game, t)
                                        && !t.isAnyContested())
                                .ifPresent(target -> attachCardWithEnterPlay(
                                        game, action, target, action.actingPlayerId(),
                                        c -> c.setEffectLevel(level)))))
                .argument(ActionCardHelpers.anyReadyMinionArg())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(allOf(isReady(), isMinion()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 6. 101241 Monomancy
    // =========================================================================

    /**
     * Builds {@code Monomancy} ({@code 101241}): Sabbat, {@code +1} stealth Ⓓ enter combat with a
     * ready Sabbat vampire controlled by another Methuselah; during round 1 before range is chosen
     * that vampire may end combat and attach Monomancy ({@code -1} bleed); does not attach if
     * combat ended via another effect ({@code [RTR 20020501]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder monomancy(String id) {
        BiPredicate<Game, View> readySabbatVamp = allOf(isReady(), isVampire(), hasSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Monomancy")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, -1, "Monomancy (-1 bleed)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null
                                            || !readySabbatVamp.test(game, target)
                                            || target.isAnyContested()
                                            || action.actingPlayerId().equals(target.controllerId())) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                    game.view().currentCombat().ifPresent(combat -> {
                                        combat.set(Attributes.MONOMANCY_TARGET_ID, target.id());
                                        action.sourceCard().ifPresent(card -> {
                                            combat.set(Attributes.MONOMANCY_SOURCE_CARD_ID, card.id());
                                            card.syncProvidedGameActions();
                                        });
                                        game.reconcile();
                                    });
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(readySabbatVamp)
                                .withDescription("Choose a ready Sabbat vampire controlled by another Methuselah"))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !s.controllerId().equals(v.controllerId())
                                        && readySabbatVamp.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Monomancy: End Combat and Attach (-1 Bleed)")
                        .allowOutOfPlayProvider()
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null || provider.isInPlay()) {
                                return false;
                            }
                            return game.view().currentCombat()
                                    .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                    .filter(c -> c.optionalId(Attributes.MONOMANCY_SOURCE_CARD_ID)
                                            .map(provider.id()::equals)
                                            .orElse(false))
                                    .flatMap(c -> c.optionalId(Attributes.MONOMANCY_TARGET_ID))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && subject.id().equals(v.controllerId()))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> game.view().currentCombat()
                                .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> c.optionalId(Attributes.MONOMANCY_SOURCE_CARD_ID)
                                        .map(card.id()::equals)
                                        .orElse(false))
                                .ifPresent(combat -> {
                                    View target = combat.optionalId(Attributes.MONOMANCY_TARGET_ID)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (target == null || !target.isInPlay()) {
                                        return;
                                    }
                                    combat.endCombatViaEndOfRound();
                                    card.set(Attributes.CONTROLLER, target.controllerId());
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.reconcile();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                }))));
    }

    // =========================================================================
    // 7. 101247 Movement of the Slow Body
    // =========================================================================

    /**
     * Builds {@code Movement of the Slow Body} ({@code 101247}): {@code +2} stealth torpor-only
     * action usable by a locked vampire in torpor (if blocked, no combat occurs and blocking
     * vampire may diablerize the acting vampire; leaving torpor before resolution fizzles as
     * successful per {@code [ANK 20220218]}); {@code [pro]} unlock; {@code [PRO]} unlock and gain
     * 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder movementOfTheSlowBody(String id) {
        return CardBuilder.create(id)
                .name("Movement of the Slow Body")
                .type(CardTypes.ACTION)
                .disciplines("pro")
                .gameAction(movementOfSlowBodyMode(false, vampireWith("pro")))
                .gameAction(movementOfSlowBodyMode(true, vampireWithSuperior("pro")));
    }

    private static GameActionDefinitionBuilder movementOfSlowBodyMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(2)
                        .directed(false)
                        .requiredActorRegion(Region.TORPOR)
                        .skipsCombatOnBlock(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                                return;
                            }
                            actor.set(Attributes.LOCKED, false);
                            if (superior) {
                                StandardGameActions.gainBloodCapped(actor, 1);
                            }
                            game.reconcile();
                        }))
                .assignable(assignable)
                .usable(allOf(isInTorpor(), isLocked()))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 8. 101248 Mozambique Allure
    // =========================================================================

    /**
     * Builds {@code Mozambique Allure} ({@code 101248}): {@code +1} stealth, requires Laibon or
     * non-titled vampire; if Laibon draw 1 crypt card (unusable if crypt empty
     * {@code [LSJ 20070411-2]}); otherwise become Laibon and unlock if one of the 11 listed clans.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mozambiqueAllure(String id) {
        return CardBuilder.create(id)
                .name("Mozambique Allure")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    PlayerView ctrl = action.actingPlayer();
                                    if (hasSect(Sect.LAIBON).test(game, actor)) {
                                        if (!ctrl.crypt().isEmpty()) {
                                            ctrl.drawCryptCard();
                                            ctrl.reconcile();
                                        }
                                    } else {
                                        actor.set(Attributes.SECT, Sect.LAIBON.name());
                                        boolean unlocks = evaluatedClan(actor)
                                                .map(MOZAMBIQUE_UNLOCK_CLANS::contains)
                                                .orElse(false);
                                        if (unlocks) {
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                    }
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), anyOf(hasSect(Sect.LAIBON), isNonTitled())))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> {
                                    if (game == null || s == null) {
                                        return false;
                                    }
                                    if (hasSect(Sect.LAIBON).test(game, s)) {
                                        return !game.view().player(s.controllerId()).crypt().isEmpty();
                                    }
                                    return true;
                                }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 9. 101255 Muricia's Call
    // =========================================================================

    /**
     * Builds {@code Muricia's Call} ({@code 101255}): {@code +1} stealth employ retainer action
     * ({@code [TOM 19960130]}); search library at resolution for an Animalism retainer, employ it
     * paying cost as normal, shuffle library; {@code [ani][spi]} {@code +1} life;
     * {@code [ANI][SPI]} also unlock acting vampire at end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder muriciasCall(String id) {
        return CardBuilder.create(id)
                .name("Muricia's Call")
                .type(CardTypes.ACTION)
                .disciplines("ani spi")
                .gameAction(muriciasCallMode(0, false, vampireWith("ani")))
                .gameAction(muriciasCallMode(1, false, vampireWithAll("ani", "spi")))
                .gameAction(muriciasCallMode(1, true, vampireWithAllSuperior("ani", "spi")))
                .providedGameAction(GameActionDefinitionBuilder.create(MURICIAS_CALL_CHOOSE)
                        .name("Muricia's Call: Choose Animalism Retainer")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an Animalism retainer from your library to employ (or skip)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    View actor = av.optionalId(Attributes.ACTING_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    return ctrl.library().stream()
                                            .filter(c -> isEligibleAnimalismRetainer(
                                                    av.game(), actor, c, GameActionType.ACTION))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate(ActionShard5StubHelpersM::resolveMuriciasCallChoice));
    }

    private static GameActionDefinitionBuilder muriciasCallMode(
            int bonusLife, boolean unlockEndOfTurn, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EMPLOY)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            View actor = action.actingMinion();
                            if (unlockEndOfTurn) {
                                actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                            }
                            boolean hasCandidates = ctrl.library().stream()
                                    .anyMatch(c -> isEligibleAnimalismRetainer(
                                            game, actor, c, GameActionType.ACTION));
                            if (hasCandidates) {
                                StandardGameActions.openFollowUpPrompt(
                                        game,
                                        MURICIAS_CALL_CHOOSE,
                                        ctrl.id(),
                                        ctrl.id(),
                                        action.id(),
                                        Map.of(
                                                Attributes.ACTING_MINION, actor.id().toString(),
                                                Attributes.AMOUNT, String.valueOf(bonusLife)));
                            } else {
                                ctrl.shuffle(ctrl.library());
                                game.reconcile();
                            }
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static void resolveMuriciasCallChoice(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View actor = av.optionalId(Attributes.ACTING_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        int bonusLife = av.optionalInteger(Attributes.AMOUNT, 0);
        if (actor != null && isReady().test(game, actor)) {
            av.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                    .filter(v -> ctrl.id().equals(v.ownerId()))
                    .filter(v -> isEligibleAnimalismRetainer(game, actor, v, GameActionType.ACTION))
                    .ifPresent(retainer -> employRetainerOnMinion(
                            game, ctrl, actor, retainer, bonusLife, GameActionType.ACTION));
        }
        ctrl.shuffle(ctrl.library());
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(parent -> {
                    parent.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().pushFirst(Events.resolveAction(parent.id()));
                });
        game.reconcile();
    }

    /**
     * Checks whether {@code candidate} is a Retainer requiring Animalism that {@code actor} can
     * legally employ and afford under the given {@code costType} ({@link GameActionType#ACTION}
     * for action-based employment such as {@code Muricia's Call}, or {@link GameActionType#USE}
     * for non-action employment such as {@code Nosferatu Bestial} per {@code [LSJ 20090115-1]}).
     *
     * @param game      current game instance
     * @param actor     employing minion view
     * @param candidate candidate retainer card view
     * @param costType  cost context type (action vs non-action use)
     * @return {@code true} if {@code actor} meets requirements and can afford {@code candidate}
     */
    static boolean isEligibleAnimalismRetainer(
            Game game, View actor, View candidate, GameActionType costType) {
        if (game == null || actor == null || candidate == null) {
            return false;
        }
        Card card = candidate.optionalCard().orElse(null);
        if (card == null || !CardTypes.RETAINER.equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        if (!requiresAnimalism(game, card)) {
            return false;
        }
        if (!LibraryCardSupport.canReceiveEquipmentOrRetainer(game, candidate, actor)) {
            return false;
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || game.wouldSelfContest(ctrl.id(), candidate)) {
            return false;
        }
        List<GameActionDefinition> defs = card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .toList();
        GameActionDefinition chosenDef = null;
        if (!defs.isEmpty()) {
            chosenDef = defs.stream()
                    .filter(def -> def.isAssignable(game, actor))
                    .findFirst()
                    .orElse(null);
            if (chosenDef == null) {
                return false;
            }
        }
        int printedBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        game, card, candidate, costType, actor, ctrl, null,
                        printedBlood, printedPool, 0, 0, 0, 0, chosenDef));
        int availBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        return availBlood >= eff.bloodCost() && ctrl.pool() >= eff.poolCost();
    }

    /**
     * Pays the effective cost of {@code retainer}, sets its discipline level and life (with
     * optional {@code bonusLife}), attaches it to {@code actor}, checks contesting, syncs
     * provided actions, and fires {@link TriggerType#CARD_ENTER_PLAY}.
     *
     * @param game      current game instance
     * @param ctrl      controlling player view
     * @param actor     employing minion view
     * @param retainer  retainer card view to put in play
     * @param bonusLife additional starting life (e.g. {@code 1} for {@code Muricia's Call [ani][spi]})
     * @param costType  cost context type ({@link GameActionType#ACTION} or {@link GameActionType#USE})
     */
    static void employRetainerOnMinion(
            Game game,
            PlayerView ctrl,
            View actor,
            View retainer,
            int bonusLife,
            GameActionType costType) {
        Card card = retainer.optionalCard().orElse(null);
        if (card == null) {
            return;
        }
        List<GameActionDefinition> defs = card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .toList();
        GameActionDefinition chosenDef = defs.stream()
                .filter(def -> def.isAssignable(game, actor))
                .findFirst()
                .orElse(null);
        int printedBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        game, card, retainer, costType, actor, ctrl, null,
                        printedBlood, printedPool, 0, 0, 0, 0, chosenDef));
        if (eff.bloodCost() > 0) {
            StandardGameActions.payBlood(actor, eff.bloodCost());
        }
        if (eff.poolCost() > 0) {
            StandardGameActions.payPool(game, ctrl, eff.poolCost());
            net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
        }
        // [LSJ 20080803]: set discipline effect level based on actor's disciplines
        boolean hasSupMode = card.gameActions(game)
                .anyMatch(def -> !def.requiredDisciplines().isEmpty()
                        && def.requiredDisciplines().stream()
                                .anyMatch(d -> d.equals(d.toUpperCase(Locale.ROOT)))
                        && def.isAssignable(game, actor));
        boolean hasDiscMode = card.gameActions(game)
                .anyMatch(def -> !def.requiredDisciplines().isEmpty());
        if (hasDiscMode) {
            retainer.setEffectLevel(hasSupMode
                    ? Attributes.EFFECT_LEVEL_SUPERIOR
                    : Attributes.EFFECT_LEVEL_INFERIOR);
        }
        int baseLife = CardCostCalculator.parsePrintedCost(card, Card.LIFE);
        if (hasSupMode) {
            int supLife = CardCostCalculator.parsePrintedCost(card, Attributes.SUPERIOR_LIFE);
            if (supLife > 0) {
                baseLife = supLife;
            }
        }
        int totalLife = Math.max(1, baseLife) + Math.max(0, bonusLife);
        retainer.set(Attributes.LIFE, totalLife);
        retainer.set(Attributes.STARTING_LIFE, totalLife);
        retainer.set(Attributes.CONTROLLER, ctrl.id());
        StandardCardFollowUpActions.applyPreContestEquipEffects(game, ctrl, retainer);
        retainer.moveTo(Region.IN_PLAY);
        actor.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        ctrl.reconcile();
        game.reconcile();
        game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, retainer.id()));
    }

    private static boolean requiresAnimalism(Game game, Card card) {
        if (card.get(Disciplines.ANIMALISM) != null) {
            return true;
        }
        return card.gameActions(game).anyMatch(def -> def.requiredDisciplines().stream()
                .anyMatch(d -> "ani".equalsIgnoreCase(d) || Disciplines.ANIMALISM.equalsIgnoreCase(d)));
    }

    // =========================================================================
    // 10. 101257 Muse of Flame
    // =========================================================================

    /**
     * Builds {@code Muse of Flame} ({@code 101257}): Imbued {@code [ven]}, {@code +2} stealth Ⓓ
     * targeting prey; if successful, randomly choose a ready monster controlled by prey and enter
     * combat with it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder museOfFlame(String id) {
        return CardBuilder.create(id)
                .name("Muse of Flame")
                .type(CardTypes.ACTION)
                .disciplines("ven")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    List<View> monsters = preyReadyMonsters(game, prey.id());
                                    if (monsters.isEmpty()) {
                                        return;
                                    }
                                    View chosen = monsters.size() == 1
                                            ? monsters.getFirst()
                                            : monsters.get(ThreadLocalRandom.current().nextInt(monsters.size()));
                                    action.set(Attributes.TARGET_MINION, chosen.id());
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .evaluate((game, av) -> {
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, prey.id());
                            }
                        })
                        .assignable(imbuedWith("ven"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> {
                                    if (game == null || s == null) {
                                        return false;
                                    }
                                    PlayerView prey = game.view().player(s.controllerId()).prey();
                                    return prey != null && !prey.isOusted()
                                            && !preyReadyMonsters(game, prey.id()).isEmpty();
                                }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static List<View> preyReadyMonsters(Game game, UUID preyId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && preyId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMonster().test(game, v))
                .toList();
    }

    // =========================================================================
    // 11. 101258 Mustajib
    // =========================================================================

    /**
     * Builds {@code Mustajib} ({@code 101258}): {@code +1} stealth undirected action requiring a
     * ready Black Hand vampire; attach to a younger non-Black Hand Sabbat vampire who performed a
     * successful action this turn and unlock it; the Sabbat vampire with this card is Black Hand
     * ({@code [LSJ 20070322]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mustajib(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && hasSect(Sect.SABBAT).test(actor.game(), v)
                && !isBlackHand().test(actor.game(), v)
                && v.optionalBoolean(Attributes.PERFORMED_SUCCESSFUL_ACTION_THIS_TURN, false)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        return CardBuilder.create(id)
                .name("Mustajib")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> targetFilter.test(actor, t))
                                            .ifPresent(target -> {
                                                attachCardWithEnterPlay(
                                                        game, action, target, target.controllerId(), null);
                                                target.set(Attributes.LOCKED, false);
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter)
                                .withDescription("Choose a younger non-Black Hand Sabbat vampire who performed a successful action this turn"))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // Shared Helper
    // =========================================================================

    /**
     * Moves the played action card to {@link Region#IN_PLAY}, attaches it to {@code host}, sets
     * {@code controllerId}, checks contesting, syncs provided actions, reconciles, and fires
     * {@link TriggerType#CARD_ENTER_PLAY}.
     *
     * @param game         current game instance
     * @param action       resolving action view
     * @param host         host minion view
     * @param controllerId controller UUID for the attached permanent
     * @param customizer   optional card customizer executed before syncing actions
     */
    static void attachCardWithEnterPlay(
            Game game,
            ActionView action,
            View host,
            UUID controllerId,
            java.util.function.Consumer<CardView> customizer) {
        ActionCardHelpers.findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.set(Attributes.CONTROLLER, controllerId);
                card.moveTo(Region.IN_PLAY);
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.checkContest(card);
                card.syncProvidedGameActions();
                game.reconcile();
                game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
            }
        });
    }
}
