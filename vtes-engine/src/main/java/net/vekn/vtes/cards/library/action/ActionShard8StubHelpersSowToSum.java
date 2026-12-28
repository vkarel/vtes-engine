package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.combat.CombatCardHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.DrawCause;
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
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations and remediations for Action Cards Shard 8, Slice 3
 * ({@code 101835} <em>Soul Scan</em> through {@code 101902} <em>The Summoning</em>).
 */
public final class ActionShard8StubHelpersSowToSum {

    private static final String SOUL_SCAN_SEARCH = "101835:search";
    private static final String SOWING_DISSENSION_CANCEL = "101838:cancel_combat";
    private static final String SOWING_DISSENSION_LOCK = "101838:lock";
    private static final String SPELL_OF_LIFE_BURN5 = "101845:burn_five";
    private static final String SPELL_OF_LIFE_MUMMY_RUSH = "101845:mummy_rush";
    private static final String SPIRIT_MARIONETTE_LOCK = "101848:lock_prey";
    private static final String STATUS_PERFECTUS_RUSH = "101863:rush";
    private static final String SUMMON_HISTORY_ITEM = "101897:fetch_item";
    private static final String SUMMON_HISTORY_VAMP = "101897:fetch_vamp";
    private static final String SUMMON_SERPENT_SEARCH = "101901:search";
    private static final String SUMMONING_HAND = "101902:search_hand";
    private static final String SUMMONING_DISCARD = "101902:discard";
    private static final String SUMMONING_RECRUIT = "101902:recruit";

    private ActionShard8StubHelpersSowToSum() {
    }

    // =========================================================================
    // 43. 101835 Soul Scan (Remediated)
    // =========================================================================

    /**
     * Builds {@code Soul Scan} ({@code 101835}): {@code +1} stealth undirected; resolution-time
     * crypt search for a vampire of capacity &le; 2 ({@code [aus]}) or &le; 3 ({@code [AUS]}),
     * reveal, move to uncontrolled, shuffle crypt on hit or miss.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulScan(String id) {
        return CardBuilder.create(id)
                .name("Soul Scan")
                .type(CardTypes.ACTION)
                .disciplines("aus")
                .gameAction(soulScanMode(2, vampireWith("aus")))
                .gameAction(soulScanMode(3, vampireWithSuperior("aus")))
                .providedGameAction(GameActionDefinitionBuilder.create(SOUL_SCAN_SEARCH)
                        .name("Soul Scan: Search Crypt for Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an eligible vampire from your crypt (or leave empty to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> {
                                    int maxCap = av.optionalInteger(Attributes.AMOUNT, 2);
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    return ctrl.crypt().stream()
                                            .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false)
                                                    && c.integerValue(Attributes.CAPACITY, 0).value() <= maxCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int maxCap = av.optionalInteger(Attributes.AMOUNT, 2);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                                            && ctrl.id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && c.optionalCard().map(Card::isVampire).orElse(false)
                                            && c.integerValue(Attributes.CAPACITY, 0).value() <= maxCap)
                                    .ifPresent(v -> {
                                        String name = v.optionalCard().map(Card::name).orElse("vampire");
                                        game.view().set(Attributes.LAST_REVEALED_CARD, name);
                                        v.moveTo(Region.UNCONTROLLED);
                                        game.view().appendCurrentActionLogDetail(
                                                "Revealed and moved " + name + " to uncontrolled region");
                                    });
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.crypt());
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder soulScanMode(int maxCap, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            if (ctrl.crypt().isEmpty()) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game, SOUL_SCAN_SEARCH, ctrl.id(), ctrl.id(), action.id(),
                                    Map.of(Attributes.AMOUNT, Integer.toString(maxCap)));
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 44. 101837 Sound of a Breaking Oath (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sound of a Breaking Oath} ({@code 101837}): {@code [aus][dom]} attach to own
     * ready minion (mandatory steal replacement handled in {@code GameEventHandler});
     * {@code [AUS][DOM]} reaction when an action to steal your minion succeeds (burns minion + 1
     * unpreventable normal damage to acting minion without failing the action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soundOfABreakingOath(String id) {
        BiPredicate<View, View> ownReadyMinion = (actor, v) -> actor != null && v != null
                && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(actor.game(), v) && isReady().test(actor.game(), v)
                && Objects.equals(actor.controllerId(), v.controllerId());
        return CardBuilder.create(id)
                .name("Sound of a Breaking Oath")
                .type("Action / Reaction")
                .disciplines("aus dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> ownReadyMinion.test(actor, t))
                                            .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                    game, action, target, null));
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(ownReadyMinion)
                                .withDescription("Choose a ready minion you control to receive Sound of a Breaking Oath"))
                        .assignable(vampireWithAll("aus", "dom"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(ownReadyMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .evenIfNotNeeded()
                                .onAttach((game, action, eff) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target != null && target.isInPlay() && !target.isAnyContested()) {
                                        game.queue().push(Events.changeMinionRegion(
                                                target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        MinionActionResolvers.inflictNonCombatDamage(
                                                game, target, action.actingMinion(), 1, false);
                                        action.set("actionBodyResolved", true);
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("aus", "dom"))
                        .usable(allOf(isReady(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !act.definition().stealsMinion()) {
                                return false;
                            }
                            return act.targetMinion()
                                    .filter(t -> t.isInPlay() && !t.isAnyContested()
                                            && Objects.equals(subject.controllerId(), t.controllerId()))
                                    .isPresent();
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 45. 101838 Sowing Dissension
    // =========================================================================

    /**
     * Builds {@code Sowing Dissension} ({@code 101838}): Anarch {@code (D)} all-other-Methuselahs
     * action; each other Methuselah locks a ready unlocked younger vampire; if blocked by a
     * non-titled vampire, acting anarch may burn 1 blood to cancel combat and unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sowingDissension(String id) {
        return CardBuilder.create(id)
                .name("Sowing Dissension")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .onBlocked((game, action, blocker) -> {
                                    View actor = action.actingMinion();
                                    if (blocker != null && isVampire().test(game, blocker)
                                            && isNonTitled().test(game, blocker)
                                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, SOWING_DISSENSION_CANCEL,
                                                action.actingPlayerId(), actor.id(), action.id());
                                    }
                                })
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    List<UUID> otherPlayers = clockwiseOtherPlayers(game, action.actingPlayerId());
                                    advanceSowingDissensionLocks(game, action, otherPlayers);
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SOWING_DISSENSION_CANCEL)
                        .name("Sowing Dissension: Burn 1 Blood to Cancel Combat and Unlock")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.yesNo(
                                Attributes.OPTION,
                                "Choose whether to burn 1 blood to cancel combat and unlock",
                                "Burn 1 blood (cancel combat and unlock)",
                                "Enter combat"))
                        .evaluate((game, av) -> {
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            if ("YES".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))
                                    && parentId != null && game.hasView(parentId)) {
                                ActionView parent = game.getView(parentId, ActionView.class);
                                View actor = parent.actingMinion();
                                if (actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(actor, 1);
                                    parent.set(Attributes.SOWING_DISSENSION_CANCEL_COMBAT, true);
                                }
                            }
                            if (parentId != null && game.hasView(parentId)) {
                                game.queue().push(Events.resolveAction(parentId));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SOWING_DISSENSION_LOCK)
                        .name("Sowing Dissension: Lock a Younger Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an unlocked ready younger vampire you control to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> ActionCardHelpers.parseUuidCsv(
                                        av.optionalString(Attributes.TARGET_MINIONS).orElse(null)))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(v -> v.set(Attributes.LOCKED, true));
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            List<UUID> remaining = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.OPTION).orElse(null));
                            if (parentId != null && game.hasView(parentId)) {
                                ActionView parent = game.getView(parentId, ActionView.class);
                                advanceSowingDissensionLocks(game, parent, remaining);
                            }
                        }));
    }

    private static List<UUID> clockwiseOtherPlayers(Game game, UUID actorCtrlId) {
        List<UUID> result = new ArrayList<>();
        PlayerView cur = game.view().player(actorCtrlId).prey();
        int guard = 0;
        while (cur != null && !cur.id().equals(actorCtrlId) && guard++ < 16) {
            if (!cur.isOusted()) {
                result.add(cur.id());
            }
            cur = cur.prey();
        }
        return result;
    }

    private static void advanceSowingDissensionLocks(Game game, ActionView action, List<UUID> queue) {
        View actor = action.actingMinion();
        int actorCap = CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
        List<UUID> mutable = new ArrayList<>(queue);
        while (!mutable.isEmpty()) {
            UUID pid = mutable.removeFirst();
            List<View> eligible = game.views()
                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                            && pid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isVampire().test(game, v)
                            && isReadyAndUnlocked().test(game, v)
                            && CardRequirements.effectiveCapacityForCardController(game, v, actor.controllerId()) < actorCap)
                    .toList();
            if (eligible.isEmpty()) {
                continue;
            }
            if (eligible.size() == 1) {
                eligible.getFirst().set(Attributes.LOCKED, true);
                continue;
            }
            String candCsv = String.join(",", eligible.stream().map(v -> v.id().toString()).toList());
            String remCsv = String.join(",", mutable.stream().map(UUID::toString).toList());
            StandardGameActions.openFollowUpPrompt(
                    game, SOWING_DISSENSION_LOCK, pid, pid, action.id(),
                    Map.of(Attributes.TARGET_MINIONS, candCsv, Attributes.OPTION, remCsv));
            return;
        }
        ActionShard8StubHelpersSaToSh.resumeParentAction(game, action.id());
    }

    // =========================================================================
    // 46. 101844 Speed of Thought (Remediated)
    // =========================================================================

    /**
     * Builds {@code Speed of Thought} ({@code 101844}): bleed action capped at max 1 pool burned
     * via {@code Attributes.MAX_BLEED_POOL_BURN} (honoring post-bleed bonuses); only minions with
     * actual {@code [cel]} ({@code [cel]}) or actual {@code [CEL]} ({@code [CEL]}) can block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder speedOfThought(String id) {
        return CardBuilder.create(id)
                .name("Speed of Thought")
                .type(CardTypes.ACTION)
                .disciplines("cel")
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (action == null || source == null || candidateBlocker == null
                                || !action.sourceCardId().map(source.id()::equals).orElse(false)) {
                            return false;
                        }
                        boolean sup = (id + "_2").equals(action.definition().id());
                        if (sup) {
                            return effectiveDisciplineLevel(candidateBlocker, Disciplines.CELERITY)
                                    != DisciplineLevel.SUPERIOR;
                        }
                        return !hasActualDiscipline("cel").test(game, candidateBlocker);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.set(Attributes.MAX_BLEED_POOL_BURN, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.set(Attributes.MAX_BLEED_POOL_BURN, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 47. 101845 Spell of Life
    // =========================================================================

    /**
     * Builds {@code Spell of Life} ({@code 101845}): Ministry {@code +1} stealth once per turn;
     * controller may burn 5 in-play copies table-wide ({@code [LSJ 20090428]}) to raise 0–5
     * uncontrolled vampires as unique Mummy allies (life = capacity, 2 strength, 1 bleed,
     * {@code (D)} enter combat; contesting rules in {@code Game.isSameUniqueView}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spellOfLife(String id) {
        BiPredicate<View, View> otherReadyMinion = (actor, v) -> actor != null && v != null
                && !Objects.equals(actor.controllerId(), v.controllerId())
                && isMinion().test(actor.game(), v) && isReady().test(actor.game(), v)
                && !v.isAnyContested();
        return CardBuilder.create(id)
                .name("Spell of Life")
                .type(CardTypes.ACTION)
                .clan("Ministry")
                .oncePerTurn()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) ->
                                        ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SPELL_OF_LIFE_BURN5)
                        .name("Spell of Life: Burn 5 Copies to Raise Mummies")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !player.id().equals(provider.controllerId())
                                    || !player.id().equals(game.view().activePlayerId())
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            long copies = game.views().filter(v -> v.isInPlay() && !v.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, v)
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))).count();
                            return copies >= 5;
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 5 copies of Spell of Life in play to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(5, 5)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(av.game(), v)
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose up to 5 vampires from your uncontrolled region to animate as Mummies")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 5)
                                .candidates(av -> av.game().view().player(av.controllerId()).uncontrolled().stream()
                                        .filter(v -> v.optionalCard().map(Card::isVampire).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            List<UUID> copyIds = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(null));
                            List<View> copies = copyIds.stream()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .toList();
                            if (copies.size() < 5) {
                                return;
                            }
                            for (int i = 0; i < 5; i++) {
                                StandardGameActions.burnPermanentToAshHeap(game, copies.get(i));
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> vampIds = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(null));
                            for (UUID vid : vampIds) {
                                if (!game.hasView(vid)) {
                                    continue;
                                }
                                View v = game.getView(vid);
                                if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                        || !ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        || !v.optionalCard().map(Card::isVampire).orElse(false)) {
                                    continue;
                                }
                                int cap = Math.max(1, v.integerValue(Attributes.CAPACITY, 1).value());
                                v.set(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, true);
                                v.set(Attributes.LIFE, cap);
                                v.set(Attributes.STARTING_LIFE, cap);
                                v.set(Attributes.STRENGTH, 2);
                                v.set(Attributes.BLEED_AMOUNT, 1);
                                v.set(Card.SUBTYPE, CardSubtypes.MUMMY);
                                v.set(Attributes.LOCKED, false);
                                v.moveTo(Region.READY);
                                game.checkContest(v);
                                v.syncProvidedGameActions();
                                game.view().fireTriggersNow(
                                        TriggerContext.of(TriggerType.CARD_ENTER_PLAY, v.id()));
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SPELL_OF_LIFE_MUMMY_RUSH)
                        .name("Mummy: Enter Combat")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(SPELL_OF_LIFE_MUMMY_RUSH)
                                .enterCombat()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherReadyMinion)
                                .withDescription("Choose another Methuselah's ready minion to enter combat with"))
                        .assignable((game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherReadyMinion))));
    }

    // =========================================================================
    // 48. 101847 Spirit Claws (Remediated)
    // =========================================================================

    /**
     * Builds {@code Spirit Claws} ({@code 101847}): {@code [pro]} combat (including
     * {@code RESOLVE_STRIKES} per {@code [RTR 19960112]}); {@code [pro][spi]} combat;
     * {@code [PRO][SPI]} unique undirected attach (non-unique combat modes exempted from
     * self-contest in {@code GameActionUsabilityGuards} per {@code [ANK 20180629]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritClaws(String id) {
        return CardBuilder.create(id)
                .name("Spirit Claws")
                .type("Action / Combat")
                .disciplines("pro spi")
                .unique()
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isHandStrikeAggravated(
                            Game game, CombatView combat, View source, View striker) {
                        return source != null && striker != null
                                && source.attachedToId().map(striker.id()::equals).orElse(false);
                    }

                    @Override
                    public int handStrikeDamageDelta(
                            Game game, CombatView combat, View source, View striker) {
                        return source != null && striker != null
                                && source.attachedToId().map(striker.id()::equals).orElse(false) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(vampireWith("pro"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .aggravatedHandDamage(true)
                                .attributeEffect(net.vekn.vtes.effects.NumericAttributeEffect.delta(
                                        Attributes.HAND_STRIKE_DAMAGE_BONUS, 1, "Spirit Claws"))
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(vampireWithAll("pro", "spi"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    game.view().appendCurrentActionLogDetail("Attached Spirit Claws [PRO][SPI]");
                                }))
                        .assignable(vampireWithAllSuperior("pro", "spi"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 49. 101848 Spirit Marionette
    // =========================================================================

    /**
     * Builds {@code Spirit Marionette} ({@code 101848}): {@code [dom]} bleed {@code +1};
     * {@code [obe]} bleed {@code +1} + lock prey's ready unlocked minion (even if redirected);
     * {@code [OBE]} {@code +1} stealth {@code (D)} steal ready unlocked minion until end of next
     * action (must bleed prey unless must hunt, returned in {@code GameEventHandler}, removed on
     * temporary controller oust per {@code [ANK 20181110]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritMarionette(String id) {
        BiPredicate<Game, View> readyUnlockedMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReadyAndUnlocked().test(g, v);
        return CardBuilder.create(id)
                .name("Spirit Marionette")
                .type(CardTypes.ACTION)
                .disciplines("obe dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardGameActions.resolveBleedAction(game, action);
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    List<View> preyUnlocked = game.views()
                                            .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && readyUnlockedMinion.test(game, v))
                                            .toList();
                                    if (preyUnlocked.size() == 1) {
                                        preyUnlocked.getFirst().set(Attributes.LOCKED, true);
                                    } else if (preyUnlocked.size() > 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, SPIRIT_MARIONETTE_LOCK,
                                                action.actingPlayerId(), action.actingPlayerId(), action.id(),
                                                Map.of(Attributes.TARGET_PLAYER, prey.id().toString()));
                                    }
                                }))
                        .assignable(vampireWith("obe"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .stealsMinion()
                                .resolveAction((game, action) -> {
                                    PlayerView stealer = action.actingPlayer();
                                    action.targetMinion()
                                            .filter(t -> readyUnlockedMinion.test(game, t)
                                                    && !game.wouldSelfContest(stealer.id(), t))
                                            .ifPresent(target -> {
                                                UUID origCtrl = target.controllerId();
                                                if (!stealer.id().equals(origCtrl)) {
                                                    if (isAlly().test(game, target)) {
                                                        MinionActionResolvers.transferAllyControl(game, target, stealer);
                                                    } else {
                                                        CryptCardHelpers.transferMinionControl(game, target, stealer);
                                                    }
                                                    target.set(Attributes.SPIRIT_MARIONETTE_RETURN_TO, origCtrl);
                                                    target.set(Attributes.SPIRIT_MARIONETTE_STEALER, stealer.id());
                                                    target.set("spiritMarionetteCastActionId", action.id());
                                                }
                                                target.set(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, true);
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedMinion)
                                .withDescription("Choose a ready unlocked minion to temporarily control"))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SPIRIT_MARIONETTE_LOCK)
                        .name("Spirit Marionette: Lock Prey's Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an unlocked ready minion controlled by your prey to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID preyId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    if (preyId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && readyUnlockedMinion.test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(v -> v.set(Attributes.LOCKED, true));
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 51. 101863 The Status Perfectus
    // =========================================================================

    /**
     * Builds {@code The Status Perfectus} ({@code 101863}): unique Anarch {@code +1} stealth
     * enter play; once per controller's master phase move 1 blood from a ready controlled anarch
     * to another ready anarch; when a blocking anarch finishes combat with an acting minion,
     * controller may lock this card and another ready unlocked controlled anarch to rush that
     * acting minion (who cannot strike or use strike maneuvers in round 1 per
     * {@code [LSJ 20001126]} / {@code [LSJ 19970814-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theStatusPerfectus(String id) {
        BiPredicate<Game, View> readyAnarch = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v) && hasSect(Sect.ANARCH).test(g, v);
        return CardBuilder.create(id)
                .name("The Status Perfectus")
                .type(CardTypes.ACTION)
                .unique()
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":no_strikes_r1")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (combat.round() == 1
                                    && candidate.kind() != StrikeKind.NONE
                                    && eff.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.of("The Status Perfectus forbids strikes in round 1");
                            }
                            return Optional.empty();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) ->
                                        ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("The Status Perfectus: Move 1 Blood Between Anarchs")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn()
                                    || !player.id().equals(provider.controllerId())
                                    || !inPhase(Phase.MASTER).test(game, player)
                                    || !isActivePlayer().test(game, player)
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            List<View> sources = game.views()
                                    .filter(v -> readyAnarch.test(game, v)
                                            && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .toList();
                            if (sources.isEmpty()) {
                                return false;
                            }
                            return game.views().anyMatch(d -> readyAnarch.test(game, d)
                                    && (sources.size() > 1 || !d.id().equals(sources.getFirst().id())));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready anarch you control to move 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyAnarch.test(av.game(), v)
                                                && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose another ready anarch to receive 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> readyAnarch.test(av.game(), v)
                                                    && !Objects.equals(srcId, v.id()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View src = av.optionalId(Attributes.TARGET_MINION).filter(game::hasView).map(game::getView).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).filter(game::hasView).map(game::getView).orElse(null);
                            if (src != null && dst != null && !src.id().equals(dst.id())
                                    && src.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(src, 1);
                                StandardGameActions.gainBloodCapped(dst, 1);
                                av.provider().ifPresent(View::markUsedThisTurn);
                                game.reconcile();
                            }
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":post_block_rush")
                        .name("The Status Perfectus: Rush Acting Minion After Block Combat")
                        .onCombatEnd()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)
                                    || src.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null) {
                                return;
                            }
                            View blocker = act.blockingMinion().orElse(null);
                            View actingMinion = act.actingMinion();
                            if (blocker == null || actingMinion == null
                                    || !hasSect(Sect.ANARCH).test(game, blocker)
                                    || !actingMinion.isInPlay() || actingMinion.isAnyContested()
                                    || !isReady().test(game, actingMinion)) {
                                return;
                            }
                            UUID ctrlId = src.controllerId();
                            boolean hasOther = game.views().anyMatch(v -> !v.id().equals(blocker.id())
                                    && !v.id().equals(actingMinion.id())
                                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && readyAnarch.test(game, v)
                                    && isUnlocked().test(game, v));
                            if (hasOther) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, STATUS_PERFECTUS_RUSH, ctrlId, src.id(), null,
                                        Map.of(
                                                Attributes.ACTING_MINION, actingMinion.id().toString(),
                                                Attributes.BLOCKING_MINION, blocker.id().toString()));
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(STATUS_PERFECTUS_RUSH)
                        .name("The Status Perfectus: Lock Anarch to Enter Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready unlocked anarch to enter combat (or leave empty to decline)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    UUID blockerId = av.optionalId(Attributes.BLOCKING_MINION).orElse(null);
                                    UUID actingId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> !Objects.equals(v.id(), blockerId)
                                                    && !Objects.equals(v.id(), actingId)
                                                    && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && readyAnarch.test(av.game(), v)
                                                    && isUnlocked().test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID chosenId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            UUID actingId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                            View src = av.subject().orElse(null);
                            if (chosenId == null || actingId == null || src == null
                                    || !game.hasView(chosenId) || !game.hasView(actingId)
                                    || !src.isInPlay() || src.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            View rusher = game.getView(chosenId);
                            View target = game.getView(actingId);
                            if (!isReadyAndUnlocked().test(game, rusher) || !isReady().test(game, target)) {
                                return;
                            }
                            src.set(Attributes.LOCKED, true);
                            rusher.set(Attributes.LOCKED, true);
                            CombatView combat = CombatView.createFromAction(
                                    game, null, rusher.id(), target.id(), false);
                            net.vekn.vtes.views.CombatEffectView noStrikes = net.vekn.vtes.views.CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(id + ":no_strikes_r1")
                                    .duration(CombatEffectDuration.ROUND)
                                    .usesRemaining(-1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(target.id())
                                    .cardId(id)
                                    .build();
                            combat.attachView(noStrikes);
                            combat.reconcile();
                        }));
    }

    // =========================================================================
    // 52. 101865 Steal the Mind
    // =========================================================================

    /**
     * Builds {@code Steal the Mind} ({@code 101865}): 1 blood; {@code [dom]} {@code (D)} lock a
     * ready unlocked minion; {@code [myt]}/{@code [MYT]} {@code (D)} attach to ready minion
     * (acting vampire gets {@code +2} intercept blocking host; {@code [MYT]} host gets {@code -1}
     * bleed vs acting vampire's controller; any minion may burn it as an action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stealTheMind(String id) {
        BiPredicate<Game, View> unlockedMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReadyAndUnlocked().test(g, v);
        BiPredicate<Game, View> readyMinion = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(g, v) && isReady().test(g, v);
        return CardBuilder.create(id)
                .name("Steal the Mind")
                .type(CardTypes.ACTION)
                .disciplines("myt dom")
                .bloodCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (source == null || actor == null || blocker == null
                                || !source.attachedToId().map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return source.optionalId(Attributes.ACTING_MINION)
                                .map(blocker.id()::equals)
                                .orElse(false) ? 2 : 0;
                    }

                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (source == null || actingMinion == null || targetPlayer == null
                                || !source.attachedToId().map(actingMinion.id()::equals).orElse(false)
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        source.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                            return 0;
                        }
                        UUID casterCtrl = source.optionalId(Attributes.ACTING_MINION)
                                .filter(game::hasView)
                                .map(cid -> game.getView(cid).controllerId())
                                .orElse(null);
                        return targetPlayer.id().equals(casterCtrl) ? -1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> unlockedMinion.test(game, t))
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(unlockedMinion)
                                .withDescription("Choose a ready unlocked minion to lock"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(unlockedMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(stealTheMindAttachMode(false, vampireWith("myt"), readyMinion))
                .gameAction(stealTheMindAttachMode(true, vampireWithSuperior("myt"), readyMinion))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Steal the Mind: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (src.isInPlay() && !src.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, src)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                })))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    private static GameActionDefinitionBuilder stealTheMindAttachMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<Game, View> readyMinion) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyMinion.test(game, t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> {
                                            c.set(Attributes.ACTING_MINION, action.actingMinionId());
                                            c.set(Attributes.EFFECT_LEVEL,
                                                    superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                            : Attributes.EFFECT_LEVEL_INFERIOR);
                                        }))))
                .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion)
                        .withDescription("Choose a ready minion to receive Steal the Mind"))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(readyMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 53. 101866 Stealing Years
    // =========================================================================

    /**
     * Builds {@code Stealing Years} ({@code 101866}): Anarch {@code +1} stealth
     * {@code ActionKind.DIABLERIE} targeting an older vampire in torpor (fizzles if left torpor
     * per {@code [ANK 20210124]}); attaches for {@code +1} capacity and grants every ready Anarch
     * {@code +1} vote in the resulting Blood Hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stealingYears(String id) {
        BiPredicate<View, View> olderInTorpor = (actor, v) -> actor != null && v != null
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && isVampire().test(actor.game(), v)
                && CardRequirements.effectiveCapacityForCardController(actor.game(), v, actor.controllerId())
                        > CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId());
        return CardBuilder.create(id)
                .name("Stealing Years")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .attributeEffect(Attributes.CAPACITY, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .diablerie()
                                .baseStealth(1)
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View victim = action.targetMinion()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                                    && !v.isAnyContested())
                                            .orElse(null);
                                    if (victim == null) {
                                        return; // [ANK 20210124] fizzle if left torpor
                                    }
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.set(Attributes.STEALING_YEARS_ANARCH_BONUS_VOTE, true);
                                    net.vekn.vtes.effects.standard.StandardMinionLifecycleActions.resolveDiablerieAction(
                                            game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an older vampire in torpor to diablerize")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> olderInTorpor.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(olderInTorpor)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 54. 101869 Steely Tenacity (Remediated)
    // =========================================================================

    /**
     * Builds {@code Steely Tenacity} ({@code 101869}): Anarch 3-mode card ({@code [dom]}
     * {@code +1} bleed, {@code [ani]} hand or melee weapon strike +1 dmg + optional press,
     * {@code [qui]} {@code (D)} enter combat with another player's ready minion); self-redraw
     * suppressed when canceled ({@code [LSJ 20080630]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder steelyTenacity(String id) {
        BiPredicate<View, View> otherPlayerMinion = (actor, v) -> actor != null && v != null
                && !Objects.equals(actor.controllerId(), v.controllerId())
                && isMinion().test(actor.game(), v) && isReady().test(actor.game(), v)
                && !v.isAnyContested();
        return CardBuilder.create(id)
                .name("Steely Tenacity")
                .type("Action / Combat")
                .sect(Sect.ANARCH)
                .disciplines("ani dom qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(
                                id + ":ani", 1, 1, false, PressDirection.EITHER))
                        .delayReplacementAfterCombat()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .delayReplacementAfterAction()
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherPlayerMinion)
                                .withDescription("Choose another Methuselah's ready minion to enter combat with"))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherPlayerMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":replace_self")
                        .name("Steely Tenacity: Return to Hand Instead of Replacing")
                        .optionalReplacementDraw()
                        .drawCauses(DrawCause.CARD_PLAY_REPLACEMENT)
                        .allowOutOfTurn()
                        .allowOutOfPlayProvider()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            if (provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            DrawContext ctx = player.activeDrawContext().orElse(null);
                            if (ctx == null || ctx.cause() != DrawCause.CARD_PLAY_REPLACEMENT
                                    || ctx.cancelled()
                                    || !provider.id().equals(ctx.sourceCardId())) {
                                return false;
                            }
                            return player.pool() >= 1;
                        })
                        .evaluate((game, av) -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            av.provider().ifPresent(card -> {
                                StandardGameActions.payPool(game, player, 1);
                                card.moveTo(Region.HAND);
                                player.reconcile();
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "paid 1 pool to return Steely Tenacity to hand");
                            });
                        }));
    }

    // =========================================================================
    // 55. 101895 Sudario Refraction (Remediated)
    // =========================================================================

    /**
     * Builds {@code Sudario Refraction} ({@code 101895}): Giovanni 1 pool undirected; choose 3
     * library cards in your ash heap by name ({@code [LSJ 20090722]} / {@code [ANK 20230105]}),
     * place them on top of your library, refill hand if library was empty ({@code [LSJ 20080612-2]}),
     * discard 3 cards at random, and draw back to hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sudarioRefraction(String id) {
        return CardBuilder.create(id)
                .name("Sudario Refraction")
                .type(CardTypes.ACTION)
                .clan("Giovanni")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    boolean wasLibraryEmpty = ctrl.library().isEmpty();
                                    UUID playedId = action.sourceCardId().orElse(null);
                                    List<String> chosenNames = parseChosenCardNames(
                                            game, action.optionalString(Attributes.TARGET_CARD).orElse(""));
                                    List<CardView> available = new ArrayList<>(ctrl.ashHeap().stream()
                                            .filter(c -> !Objects.equals(c.id(), playedId)
                                                    && c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                            .toList());
                                    List<CardView> matched = new ArrayList<>();
                                    for (String name : chosenNames) {
                                        for (int i = 0; i < available.size(); i++) {
                                            CardView cand = available.get(i);
                                            if (cand.optionalCard()
                                                    .map(c -> name.equalsIgnoreCase(c.name()))
                                                    .orElse(false)) {
                                                matched.add(cand);
                                                available.remove(i);
                                                break;
                                            }
                                        }
                                    }
                                    for (int i = matched.size() - 1; i >= 0; i--) {
                                        ActionCardHelpers.moveCardToTopOfLibrary(ctrl, matched.get(i));
                                    }
                                    // [LSJ 20080612-2]: if library was empty and hand < hand size, draw before discarding
                                    if (wasLibraryEmpty && ctrl.hand().size() < ctrl.effectiveHandSize()) {
                                        int need = ctrl.effectiveHandSize() - ctrl.hand().size();
                                        for (int i = 0; i < need && !ctrl.library().isEmpty(); i++) {
                                            ctrl.library().getFirst().moveTo(Region.HAND);
                                            ctrl.reconcile();
                                        }
                                    }
                                    List<CardView> hand = new ArrayList<>(ctrl.hand());
                                    Collections.shuffle(hand);
                                    int toDiscard = Math.min(3, hand.size());
                                    for (int i = 0; i < toDiscard; i++) {
                                        StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), hand.get(i).id());
                                    }
                                    ctrl.reconcile();
                                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose three library cards in your ash heap to put on top of your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(3, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(readyWithPool(1), (game, subject) -> game != null && subject != null
                                && game.view().player(subject.controllerId()).ashHeap().stream()
                                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                .count() >= 3))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static List<String> parseChosenCardNames(Game game, String raw) {
        List<String> names = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return names;
        }
        for (String tok : raw.split(",")) {
            String t = tok.trim();
            if (t.isEmpty()) {
                continue;
            }
            try {
                UUID cid = UUID.fromString(t);
                if (game.hasView(cid)) {
                    game.getView(cid).optionalCard().ifPresent(c -> names.add(c.name()));
                }
            } catch (IllegalArgumentException ignored) {
                names.add(t);
            }
        }
        return names;
    }

    // =========================================================================
    // 56. 101897 Summon History
    // =========================================================================

    /**
     * Builds {@code Summon History} ({@code 101897}): X blood ({@code [LSJ 20100314]});
     * {@code [tem]} search library/ash heap for ally/retainer/equipment costing &le; X (X-cost = 0
     * {@code [PIB 20111101]}, no reqs, inferior, can act {@code [LSJ 20100302-1]});
     * {@code [TEM]} search crypt/ash heap for non-scarce vampire cap &le; X, ready with 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonHistory(String id) {
        return CardBuilder.create(id)
                .name("Summon History")
                .type(CardTypes.ACTION)
                .disciplines("tem")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .variableBloodCost((game, action) -> Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)))
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SUMMON_HISTORY_ITEM, action.actingPlayerId(), action.actingMinionId(),
                                            action.id(), Map.of(Attributes.AMOUNT, Integer.toString(x)));
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose X blood to spend for Summon History")
                                .unit("blood")
                                .min(0)
                                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                                .build())
                        .assignable(vampireWith("tem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .putsVampireInPlay()
                                .variableBloodCost((game, action) -> Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)))
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SUMMON_HISTORY_VAMP, action.actingPlayerId(), action.actingMinionId(),
                                            action.id(), Map.of(Attributes.AMOUNT, Integer.toString(x)));
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose X blood to spend for Summon History [TEM]")
                                .unit("blood")
                                .min(0)
                                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                                .build())
                        .assignable(vampireWithSuperior("tem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMON_HISTORY_ITEM)
                        .name("Summon History: Fetch Ally, Retainer, or Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally, retainer, or equipment costing X or less (or leave empty)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY, Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> {
                                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    List<UUID> cands = new ArrayList<>();
                                    for (CardView c : ctrl.library()) {
                                        if (isSummonHistoryItemEligible(av.game(), ctrl.id(), c, x)) {
                                            cands.add(c.id());
                                        }
                                    }
                                    for (CardView c : ctrl.ashHeap()) {
                                        if (isSummonHistoryItemEligible(av.game(), ctrl.id(), c, x)) {
                                            cands.add(c.id());
                                        }
                                    }
                                    return cands;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View actor = av.subject().orElse(null);
                            int x = av.optionalInteger(Attributes.AMOUNT, 0);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> isSummonHistoryItemEligible(game, ctrl.id(), c, x))
                                    .ifPresent(card -> {
                                        Card sc = card.optionalCard().orElseThrow();
                                        if (Disciplines.ALL.stream().anyMatch(d -> sc.get(d) != null)) {
                                            card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                        }
                                        if (sc.isAlly()) {
                                            int life = ActionCardHelpers.parseInt(sc.get(Card.LIFE), 1);
                                            card.set(Attributes.LIFE, life);
                                            card.set(Attributes.STARTING_LIFE, life);
                                            card.set(Attributes.STRENGTH, ActionCardHelpers.parseInt(sc.get(Card.STRENGTH), 0));
                                            card.set(Attributes.BLEED_AMOUNT, ActionCardHelpers.parseInt(sc.get(Card.BLEED), 0));
                                            card.set(Attributes.LOCKED, false);
                                            card.moveTo(Region.READY);
                                        } else if (actor != null && actor.isInPlay()
                                                && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, card, actor)) {
                                            if (sc.get(Card.LIFE) != null) {
                                                int life = ActionCardHelpers.parseInt(sc.get(Card.LIFE), 1);
                                                card.set(Attributes.LIFE, life);
                                                card.set(Attributes.STARTING_LIFE, life);
                                            }
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                        }
                                        game.checkContest(card);
                                        card.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                    });
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMON_HISTORY_VAMP)
                        .name("Summon History: Fetch Non-Scarce Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-scarce vampire of capacity X or less from crypt or ash heap (or leave empty)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT, Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> {
                                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    List<UUID> cands = new ArrayList<>();
                                    for (CardView c : ctrl.crypt()) {
                                        if (isSummonHistoryVampEligible(av.game(), ctrl.id(), c, x)) {
                                            cands.add(c.id());
                                        }
                                    }
                                    for (CardView c : ctrl.ashHeap()) {
                                        if (isSummonHistoryVampEligible(av.game(), ctrl.id(), c, x)) {
                                            cands.add(c.id());
                                        }
                                    }
                                    return cands;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int x = av.optionalInteger(Attributes.AMOUNT, 0);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> isSummonHistoryVampEligible(game, ctrl.id(), c, x))
                                    .ifPresent(vamp -> {
                                        vamp.set(Attributes.CONTROLLER, ctrl.id());
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.set(Attributes.LOCKED, false);
                                        vamp.moveTo(Region.READY);
                                        game.checkContest(vamp);
                                        vamp.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, vamp.id()));
                                    });
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.crypt());
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static boolean isSummonHistoryItemEligible(Game game, UUID ctrlId, View c, int x) {
        if (c == null || game.wouldSelfContest(ctrlId, c)) {
            return false;
        }
        Card sc = c.optionalCard().orElse(null);
        if (sc == null || sc.isCrypt()) {
            return false;
        }
        String type = sc.get(Card.TYPE);
        boolean okType = sc.isAlly() || (type != null && (type.contains("Retainer") || type.contains("Equipment")));
        if (!okType) {
            return false;
        }
        int cost = Math.max(
                CardCostCalculator.parsePrintedCost(sc, Card.POOL_COST),
                CardCostCalculator.parsePrintedCost(sc, Card.BLOOD_COST));
        return cost <= x;
    }

    private static boolean isSummonHistoryVampEligible(Game game, UUID ctrlId, View c, int x) {
        if (c == null || game.wouldSelfContest(ctrlId, c)) {
            return false;
        }
        Card sc = c.optionalCard().orElse(null);
        if (sc == null || !sc.isVampire() || sc.isScarce()) {
            return false;
        }
        return c.integerValue(Attributes.CAPACITY, 0).value() <= x;
    }

    // =========================================================================
    // 57. 101898 Summon Soul (Remediated)
    // =========================================================================

    /**
     * Builds {@code Summon Soul} ({@code 101898}): {@code [nec]} move 1 uncontrolled vampire to
     * hand/bottom or retrieve; {@code [NEC]} shuffle up to 2 library cards (0..2, excluding crypt
     * / Imbued) from ash heap into library and remove Summon Soul from game ({@code [ANK 20170331]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonSoul(String id) {
        return CardBuilder.create(id)
                .name("Summon Soul")
                .type(CardTypes.ACTION)
                .disciplines("nec")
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
                        .assignable(vampireWith("nec"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    UUID playedId = action.sourceCardId().orElse(null);
                                    List<UUID> ids = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_CARD).orElse(null));
                                    int moved = 0;
                                    for (UUID cid : ids) {
                                        if (moved >= 2 || Objects.equals(cid, playedId) || !game.hasView(cid)) {
                                            continue;
                                        }
                                        View v = game.getView(cid);
                                        if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
                                            v.moveTo(Region.LIBRARY);
                                            moved++;
                                        }
                                    }
                                    action.sourceCard().ifPresent(src -> src.moveTo(Region.REMOVED));
                                    ctrl.reconcile();
                                    ctrl.shuffle(ctrl.library());
                                    game.view().appendCurrentActionLogDetail(
                                            "Shuffled " + moved + " library card(s) from ash heap into library; removed Summon Soul");
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose up to two library cards from your ash heap to shuffle into your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 2)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 58. 101900 Summon the Abyss (Remediated)
    // =========================================================================

    /**
     * Builds {@code Summon the Abyss} ({@code 101900}): Lasombra 1 blood {@code (D)} against prey
     * (explicitly sets {@code TARGET_PLAYER = prey} so only prey may block); burns 1 blood from
     * each of prey's ready uncontested vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonTheAbyss(String id) {
        return CardBuilder.create(id)
                .name("Summon the Abyss")
                .type(CardTypes.ACTION)
                .disciplines("obt")
                .bloodCost(2)
                .gameAction(summonTheAbyssMode(0, vampireWith("obt")))
                .gameAction(summonTheAbyssMode(1, vampireWithSuperior("obt")));
    }

    private static GameActionDefinitionBuilder summonTheAbyssMode(
            int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView target = action.targetPlayer()
                                    .orElseGet(() -> action.actingPlayer().prey());
                            if (target == null || target.isOusted()) {
                                return;
                            }
                            int affected = 0;
                            for (View v : game.views().toList()) {
                                if (v.isInPlay() && !v.isAnyContested()
                                        && target.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, v) && isReady().test(game, v)) {
                                    if (v.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(v, 1);
                                        affected++;
                                    }
                                }
                            }
                            game.view().appendCurrentActionLogDetail(
                                    "Burned 1 blood from " + affected + " of prey's ready vampires");
                            game.reconcile();
                        }))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), (game, s) -> {
                    if (game == null || s == null) {
                        return false;
                    }
                    PlayerView prey = game.view().player(s.controllerId()).prey();
                    return prey != null && !prey.isOusted();
                }))
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> {
                    PlayerView prey = game.view().player(av.controllerId()).prey();
                    if (prey != null && !prey.isOusted()) {
                        av.set(Attributes.TARGET_PLAYER, prey.id());
                    }
                });
    }

    // =========================================================================
    // 59. 101901 Summon the Serpent (Remediated)
    // =========================================================================

    /**
     * Builds {@code Summon the Serpent} ({@code 101901}): Ministry {@code +1} stealth undirected;
     * resolution-time crypt search for any vampire, reveal, move to uncontrolled, shuffle crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonTheSerpent(String id) {
        return CardBuilder.create(id)
                .name("Summon the Serpent")
                .type(CardTypes.ACTION)
                .clan("Ministry")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, SUMMON_SERPENT_SEARCH, ctrl.id(), ctrl.id(), action.id());
                                }))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMON_SERPENT_SEARCH)
                        .name("Summon the Serpent: Search Crypt for Vampire with Serpentis")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire with Serpentis from your crypt to move to your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                        .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false)
                                                && CardRequirements.effectiveDisciplineLevel(c, Disciplines.SERPENTIS)
                                                != DisciplineLevel.NONE)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                                            && ctrl.id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && c.optionalCard().map(Card::isVampire).orElse(false)
                                            && CardRequirements.effectiveDisciplineLevel(c, Disciplines.SERPENTIS)
                                            != DisciplineLevel.NONE)
                                    .ifPresent(v -> {
                                        String name = v.optionalCard().map(Card::name).orElse("vampire");
                                        game.view().set(Attributes.LAST_REVEALED_CARD, name);
                                        v.moveTo(Region.UNCONTROLLED);
                                        v.set(Attributes.BLOOD, 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "Revealed and moved " + name + " to uncontrolled region");
                                    });
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.crypt());
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 60. 101902 The Summoning
    // =========================================================================

    /**
     * Builds {@code The Summoning} ({@code 101902}): {@code +1} stealth undirected; {@code [pre]}
     * search library for ally or retainer, move to hand, shuffle, discard 1 card without draw;
     * {@code [PRE]} directly recruit an ally from library (normal reqs/cost, cannot act this turn,
     * uncancellable ally per {@code [ANK 20201229]}, not specific-ally recruit {@code [ANK 20250526]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSummoning(String id) {
        return CardBuilder.create(id)
                .name("The Summoning")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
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
                                            game, SUMMONING_HAND, ctrl.id(), ctrl.id(), action.id());
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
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
                                            game, SUMMONING_RECRUIT, ctrl.id(), action.actingMinionId(), action.id());
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMONING_HAND)
                        .name("The Summoning: Search Library for Ally or Retainer")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally or retainer from your library (or leave empty to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(sc -> sc.isAlly()
                                                        || (sc.get(Card.TYPE) != null
                                                        && sc.get(Card.TYPE).contains("Retainer")))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            boolean found = false;
                            CardView chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(CardView.class::isInstance)
                                    .map(CardView.class::cast)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                    .orElse(null);
                            if (chosen != null) {
                                String name = chosen.optionalCard().map(Card::name).orElse("card");
                                game.view().set(Attributes.LAST_REVEALED_CARD, name);
                                chosen.moveTo(Region.HAND);
                                found = true;
                            }
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            if (found && !ctrl.hand().isEmpty()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, SUMMONING_DISCARD, ctrl.id(), ctrl.id(), parentId);
                            } else {
                                ActionShard8StubHelpersSaToSh.resumeParentAction(game, parentId);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMONING_DISCARD)
                        .name("The Summoning: Discard 1 Card from Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your hand to discard without drawing")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .ifPresent(cid -> StandardGameActions.discardCardFromHandWithoutDraw(
                                            game, av.controllerId(), cid));
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(SUMMONING_RECRUIT)
                        .name("The Summoning [PRE]: Recruit Ally from Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an eligible ally from your library to recruit (or leave empty)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    View actor = av.subject().orElse(null);
                                    return ctrl.library().stream()
                                            .filter(c -> isRecruitableSummoningAlly(av.game(), ctrl, actor, c))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View actor = av.subject().orElse(null);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> isRecruitableSummoningAlly(game, ctrl, actor, c))
                                    .ifPresent(ally -> {
                                        Card sc = ally.optionalCard().orElseThrow();
                                        int pBlood = CardCostCalculator.parsePrintedCost(sc, Card.BLOOD_COST);
                                        int pPool = CardCostCalculator.parsePrintedCost(sc, Card.POOL_COST);
                                        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                                                new CostModifier.CostContext(
                                                        game, sc, ally, GameActionType.ACTION, actor, ctrl, null,
                                                        pBlood, pPool, 0, 0));
                                        if (eff.bloodCost() > 0 && actor != null) {
                                            StandardGameActions.payBlood(actor, eff.bloodCost());
                                        }
                                        if (eff.poolCost() > 0) {
                                            StandardGameActions.payPool(game, ctrl, eff.poolCost());
                                        }
                                        int life = ActionCardHelpers.parseInt(sc.get(Card.LIFE), 1);
                                        ally.set(Attributes.LIFE, life);
                                        ally.set(Attributes.STARTING_LIFE, life);
                                        ally.set(Attributes.STRENGTH, ActionCardHelpers.parseInt(sc.get(Card.STRENGTH), 0));
                                        ally.set(Attributes.BLEED_AMOUNT, ActionCardHelpers.parseInt(sc.get(Card.BLEED), 0));
                                        ally.set(Attributes.RECRUITED_POOL_COST, eff.poolCost());
                                        ally.set(Attributes.RECRUITED_BLOOD_COST, eff.bloodCost());
                                        ally.set(Attributes.LOCKED, false);
                                        ally.moveTo(Region.READY);
                                        ally.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                        game.checkContest(ally);
                                        ally.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, ally.id()));
                                    });
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static boolean isRecruitableSummoningAlly(Game game, PlayerView ctrl, View actor, View cardView) {
        if (actor == null || cardView == null || game.wouldSelfContest(ctrl.id(), cardView)) {
            return false;
        }
        Card sc = cardView.optionalCard().orElse(null);
        if (sc == null || !sc.isAlly()) {
            return false;
        }
        boolean assignable = sc.definedGameActions().stream()
                .filter(ga -> ga.type() == GameActionType.ACTION)
                .anyMatch(ga -> ga.isAssignable(game, actor));
        if (!assignable) {
            return false;
        }
        int pBlood = CardCostCalculator.parsePrintedCost(sc, Card.BLOOD_COST);
        int pPool = CardCostCalculator.parsePrintedCost(sc, Card.POOL_COST);
        return CardCostCalculator.canPayEffectiveCost(new CostModifier.CostContext(
                game, sc, cardView, GameActionType.ACTION, actor, ctrl, null, pBlood, pPool, 0, 0));
    }
}
