package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations of the E-range Action Shard 3 stubs and follow-up helpers
 * ({@code Edge Vitiation}, {@code Emergency Rations}, {@code Enrage}, {@code Epiphany},
 * {@code Erosion}, {@code Esprit de Corps}, {@code The Eternal Mask}, {@code Ex Nihilo}).
 */
public final class ActionShard3StubHelpersE {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionShard3StubHelpersE() {
    }

    // =========================================================================
    // 1. 100614 Edge Vitiation
    // =========================================================================

    /**
     * Builds {@code Edge Vitiation} ({@code 100614}): {@code [ser]} +1 stealth D burn 1 pool from
     * prey who has the Edge and burn the Edge; {@code [SER]} +1 stealth undirected put in play
     * (predator bleeding you awards you the Edge instead; any minion can burn as a D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder edgeVitiation(String id) {
        return CardBuilder.create(id)
                .name("Edge Vitiation")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView actorPlayer = action.actingPlayer();
                                    PlayerView prey = actorPlayer.prey();
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    if (!game.view().edgeHolderId().map(prey.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    StandardGameActions.payPool(game, prey, 1);
                                    game.view().clearEdge();
                                    net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
                                }))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, ctrl.prey().id());
                            }
                        })
                        .assignable(vampireWith("ser"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            return prey != null && !prey.isOusted()
                                    && game.view().edgeHolderId().map(prey.id()::equals).orElse(false);
                        })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.IN_PLAY);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                })))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Edge Vitiation: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    // =========================================================================
    // 2. 100637 Emergency Rations
    // =========================================================================

    /**
     * Builds {@code Emergency Rations} ({@code 100637}): Nagaraja, +1 stealth undirected action
     * removing a mortal ally or mortal retainer from any ash heap ({@code [LSJ 20010627]},
     * {@code [ANK 20200420-3]}), attaching to acting Nagaraja (max 1); during unlock phase, may
     * burn to fill this ready Nagaraja to capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder emergencyRations(String id) {
        BiPredicate<Game, View> mortalAshHeapTarget = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && v.optionalCard().map(c -> {
                    String type = c.get(Card.TYPE);
                    boolean allyOrRetainer = type != null
                            && (type.contains(CardTypes.ALLY) || type.contains(CardTypes.RETAINER));
                    return allyOrRetainer && c.hasSubtype(CardSubtypes.MORTAL);
                }).orElse(false);

        return CardBuilder.create(id)
                .name("Emergency Rations")
                .type(CardTypes.ACTION)
                .clan("Nagaraja")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetCard().orElse(null);
                                    if (actor == null || target == null || !mortalAshHeapTarget.test(game, target)) {
                                        return;
                                    }
                                    target.moveTo(Region.REMOVED);
                                    target.optionalId(Attributes.OWNER)
                                            .map(game.view()::player)
                                            .ifPresent(PlayerView::reconcile);
                                    if (notHasAttachedCard(id).test(game, actor)) {
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a mortal ally or mortal retainer in any ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> mortalAshHeapTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.NAGARAJA))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                notHasAttachedCard(id),
                                (game, s) -> game != null && game.views().anyMatch(v -> mortalAshHeapTarget.test(game, v)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fill_blood")
                        .name("Emergency Rations: Burn to Fill Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                isReady(),
                                hasClan(Clan.NAGARAJA),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            if (provider == null || host == null || !provider.isInPlay() || provider.isAnyContested()) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            int cap = host.integerValue(Attributes.CAPACITY, 0).value();
                            int blood = host.optionalInteger(Attributes.BLOOD, 0);
                            if (cap > blood) {
                                StandardGameActions.gainBloodCapped(host, cap - blood);
                            }
                        }));
    }

    // =========================================================================
    // 3. 100647 Enrage
    // =========================================================================

    /**
     * Builds {@code Enrage} ({@code 100647}): Frenzy, {@code [pre]} +1 stealth put on a ready
     * controlled vampire (+1 strength, may enter combat with any minion as a D action, burn at end
     * of turn); {@code [PRE]} +1 stealth D put on any ready vampire (must burn 2 blood after cancel
     * window to attempt non-hunt/non-enter-combat actions per {@code [ANK 20180327]}
     * {@code [LSJ 20090208]}, burn after resolving any action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enrage(String id) {
        BiPredicate<Game, View> readyOtherMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Enrage")
                .type(CardTypes.ACTION)
                .frenzy()
                .disciplines("pre")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "+1 strength from Enrage [pre]", Attributes.EFFECT_LEVEL_INFERIOR))
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (source == null || actingMinion == null
                                || !source.attachedToId().map(actingMinion.id()::equals).orElse(false)
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                source.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                            return Optional.empty();
                        }
                        ActionKind kind = resolveActionKind(game, actionDefId);
                        if (kind == ActionKind.HUNT || kind == ActionKind.ENTER_COMBAT) {
                            return Optional.empty();
                        }
                        if (actingMinion.optionalInteger(Attributes.BLOOD, 0) < 2) {
                            return Optional.of("Enrage [PRE] requires burning 2 blood to attempt this action");
                        }
                        return Optional.empty();
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> isReady().test(game, t)
                                                && !t.isAnyContested()
                                                && action.actingPlayerId().equals(t.controllerId()))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target,
                                                c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> isReady().test(game, t) && !t.isAnyContested())
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target,
                                                c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose any ready vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Enrage: Enter Combat")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(readyOtherMinion))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> readyOtherMinion.test(game, v)
                                && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static ActionKind resolveActionKind(Game game, String actionDefId) {
        if (StandardGameActions.HUNT.equals(actionDefId)) {
            return ActionKind.HUNT;
        }
        if (game != null && actionDefId != null && game.actionDefinitions() != null) {
            return game.actionDefinitions().findById(actionDefId)
                    .map(ActionDefinition::actionKind)
                    .orElse(ActionKind.OTHER);
        }
        return ActionKind.OTHER;
    }

    // =========================================================================
    // 4. 100655 Epiphany (Multi-Copy Choice Follow-Up)
    // =========================================================================

    /**
     * Builds the optional follow-up prompt allowing the acting player to choose which advanced
     * version copy (across crypt, uncontrolled region, or ash heap) to merge when multiple copies
     * exist during {@code Epiphany} ({@code 100655}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder epiphanyChoosePartnerPrompt() {
        return GameActionDefinitionBuilder.create("100655:choose_partner")
                .name("Choose Vampire Version to Merge")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a matching vampire copy to merge (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT, Region.UNCONTROLLED, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> av.optionalId(Attributes.ACTION)
                                .filter(av.game()::hasView)
                                .map(id -> av.game().getView(id, ActionView.class))
                                .map(a -> LibraryCardSupport.parseUuidCsv(
                                        a.optionalString(Attributes.MERGE_CANDIDATES)
                                                .or(() -> a.optionalString("epiphanyCandidates"))
                                                .orElse("")))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> {
                    ActionView parent = av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .orElse(null);
                    if (parent != null) {
                        View actor = parent.actingMinion();
                        av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(partner -> StandardMinionLifecycleActions.performVampireMerge(
                                        game, actor, partner));
                        parent.actingPlayer().shuffle(parent.actingPlayer().crypt());
                        parent.set(Attributes.FOLLOWUP_DONE, true);
                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                    }
                });
    }

    // =========================================================================
    // 5. 100658 Erosion
    // =========================================================================

    /**
     * Builds {@code Erosion} ({@code 100658}): 1 blood, +1 stealth D action attached to another
     * Methuselah's minion; resets base strength to 0 (preserving inherent/attached modifiers per
     * {@code [LSJ 19971211-2]}), forbids melee weapons; host can burn as +1 stealth ({@code [qui]})
     * or 0 stealth ({@code [QUI]}) action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder erosion(String id) {
        BiPredicate<Game, View> targetPred = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Erosion")
                .type(CardTypes.ACTION)
                .disciplines("qui")
                .bloodCost(1)
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<Integer> baseStrengthReset(
                            Game game, CombatView combat, View source, View minion) {
                        if (source != null && minion != null
                                && source.attachedToId().map(minion.id()::equals).orElse(false)) {
                            return Optional.of(0);
                        }
                        return Optional.empty();
                    }

                    @Override
                    public boolean isMeleeWeaponForbidden(
                            Game game, CombatView combat, View source, View minion) {
                        return source != null && minion != null
                                && source.attachedToId().map(minion.id()::equals).orElse(false);
                    }
                })
                .gameAction(erosionPlayMode(id, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("qui"), targetPred))
                .gameAction(erosionPlayMode(id, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("qui"), targetPred))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Erosion: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .baseStealth((game, action) -> action.sourceCard()
                                        .filter(c -> Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                                c.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                        .isPresent() ? 1 : 0)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    private static GameActionDefinitionBuilder erosionPlayMode(
            String id, String level, BiPredicate<Game, View> assignable, BiPredicate<Game, View> targetPred) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetPred.test(game, t)
                                        && !action.actingPlayerId().equals(t.controllerId()))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> c.setEffectLevel(level)))))
                .argument(StandardGameActions.otherControllerMinionTargetArgument(targetPred))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        readyWithBlood(1),
                        (game, s) -> game != null && s != null && game.views().anyMatch(
                                v -> targetPred.test(game, v)
                                        && !s.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    // =========================================================================
    // 6. 100663 Esprit de Corps
    // =========================================================================

    /**
     * Builds {@code Esprit de Corps} ({@code 100663}): Unique, +1 stealth, {@code [pot][pre]} put
     * in play and unlock acting vampire (minions you control get +1 strength; burn during your
     * unlock phase); {@code [POT][PRE]} as above and may burn to cancel an action card requiring
     * {@code [dem]}, {@code [dom]}, or {@code [pre]} targeting you or a card you control as it is
     * played ({@code [ANK 20200813-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder espritDeCorps(String id) {
        return CardBuilder.create(id)
                .name("Esprit de Corps")
                .type(CardTypes.ACTION)
                .unique()
                .disciplines("pot pre")
                .attributeEffect(espritDeCorpsStrengthEffect())
                .gameAction(espritDeCorpsPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWithAll("pot", "pre")))
                .gameAction(espritDeCorpsPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithAllSuperior("pot", "pre")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Esprit de Corps: Burn")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn();
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_action")
                        .name("Esprit de Corps: Burn to Cancel [dem]/[dom]/[pre] Action")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && hasPriority().test(game, subject)
                                && isDemDomPreActionCardTargetingPlayer(game, subject.id()))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            av.cancelParent();
                        }));
    }

    private static AttributeEffect espritDeCorpsStrengthEffect() {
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
                Game game = provider.game();
                return provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && Objects.equals(provider.controllerId(), host.controllerId())
                        && host.isInPlay()
                        && !host.isAnyContested()
                        && isMinion().test(game, host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int base = Conversions.toInteger(current.value());
                return current.alter(String.valueOf(base + 1), "+1 strength from Esprit de Corps");
            }
        };
    }

    private static GameActionDefinitionBuilder espritDeCorpsPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor != null && actor.isInPlay()) {
                                actor.set(Attributes.LOCKED, false);
                            }
                            action.sourceCard().ifPresent(card -> {
                                card.setEffectLevel(level);
                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                card.moveTo(Region.IN_PLAY);
                                game.checkContest(card);
                                card.syncProvidedGameActions();
                                action.actingPlayer().reconcile();
                                game.reconcile();
                            });
                        }))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(isReadyAndUnlocked());
    }

    private static boolean isDemDomPreActionCardTargetingPlayer(Game game, UUID defenderPlayerId) {
        GameActionView current = game.view().currentGameAction().orElse(null);
        if (current == null || defenderPlayerId == null) {
            return false;
        }
        GameActionDefinition def = current.definition();
        if (def.type() != GameActionType.ACTION) {
            return false;
        }
        // Must be a played card (not a non-card innate/in-play ability)
        View cardView = current.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                .or(() -> current.optionalId(Attributes.PROVIDER))
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (cardView == null || cardView.optionalCard().isEmpty()) {
            return false;
        }
        Card card = cardView.optionalCard().get();
        String cardType = card.get(Card.TYPE);
        boolean isActionCard = cardType != null
                && (cardType.contains("Action") || cardType.contains("Political Action")
                || cardType.contains("Ally") || cardType.contains("Equipment") || cardType.contains("Retainer"))
                && !cardType.contains("Action Modifier");
        if (!isActionCard) {
            return false;
        }
        // Check played mode disciplines (honoring [LSJ 20011204-3] multi-discipline rule)
        List<String> reqDiscs = def.requiredDisciplines();
        boolean requiresDemDomPre = reqDiscs != null && reqDiscs.stream().anyMatch(d ->
                "dem".equalsIgnoreCase(d) || Disciplines.DEMENTATION.equalsIgnoreCase(d)
                        || "dom".equalsIgnoreCase(d) || Disciplines.DOMINATE.equalsIgnoreCase(d)
                        || "pre".equalsIgnoreCase(d) || Disciplines.PRESENCE.equalsIgnoreCase(d));
        if (!requiresDemDomPre) {
            return false;
        }
        // Check explicit targets
        if (current.optionalId(Attributes.TARGET_PLAYER).map(defenderPlayerId::equals).orElse(false)) {
            return true;
        }
        for (String attr : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            UUID tid = current.optionalId(attr).orElse(null);
            if (tid != null && game.hasView(tid)) {
                View targetView = game.getView(tid);
                if (defenderPlayerId.equals(targetView.id())
                        || defenderPlayerId.equals(targetView.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return true;
                }
            }
        }
        String multiRaw = current.optionalString(Attributes.TARGET_MINIONS).orElse("");
        for (UUID tid : LibraryCardSupport.parseUuidCsv(multiRaw)) {
            if (game.hasView(tid)
                    && defenderPlayerId.equals(game.getView(tid).optionalId(Attributes.CONTROLLER).orElse(null))) {
                return true;
            }
        }
        // Implicit bleed target = acting player's prey
        boolean isBleed = game.actionDefinitions().findById(def.id())
                .map(ad -> ad.actionKind() == ActionKind.BLEED)
                .orElse(false);
        if (isBleed && current.optionalId(Attributes.TARGET_PLAYER).isEmpty()) {
            PlayerView actorCtrl = game.view().player(current.controllerId());
            if (actorCtrl != null && actorCtrl.prey() != null && defenderPlayerId.equals(actorCtrl.prey().id())) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // 7. 100665 The Eternal Mask
    // =========================================================================

    /**
     * Builds {@code The Eternal Mask} ({@code 100665}): 1 blood, +1 stealth; {@code [ser]} D bleed
     * with +1 bleed; {@code [SER]} undirected ({@code [LSJ 20010627]}), put on acting vampire and
     * move a unique vampire from any ash heap to ready region with any amount of blood from acting
     * vampire; attached minion cannot act, block, play reactions, or vote; may burn both during any
     * unlock phase while brought-back vampire has never left play ({@code [LSJ 20040726]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEternalMask(String id) {
        String moveBloodPromptId = id + ":move_blood";
        BiPredicate<Game, View> ashHeapUniqueVampire = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && isVampire().test(game, v)
                && v.optionalCard().map(Card::isUnique).orElse(false);

        return CardBuilder.create(id)
                .name("The Eternal Mask")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .bloodCost(1)
                .attributeEffect(booleanFlagEffect(Attributes.CANNOT_ACT, "Cannot act (The Eternal Mask)"))
                .attributeEffect(booleanFlagEffect(Attributes.CANNOT_BLOCK, "Cannot block (The Eternal Mask)"))
                .attributeEffect(booleanFlagEffect(
                        Attributes.CANNOT_PLAY_REACTION_CARDS, "Cannot play reaction cards (The Eternal Mask)"))
                .attributeEffect(booleanFlagEffect(
                        Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, "Cannot cast votes or ballots (The Eternal Mask)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("ser"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    View target = action.targetCard().orElse(null);
                                    if (actor == null || target == null || !ashHeapUniqueVampire.test(game, target)) {
                                        return;
                                    }
                                    if (game.wouldSelfContest(action.actingPlayerId(), target)) {
                                        return;
                                    }
                                    target.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    target.set(Attributes.BLOOD, 0);
                                    target.set(Attributes.LOCKED, false);
                                    target.moveTo(Region.READY);
                                    game.checkContest(target);
                                    ActionCardHelpers.attachActionCardToView(game, action, actor,
                                            c -> c.set(Attributes.ETERNAL_MASK_TARGET_VAMPIRE, target.id()));
                                    action.actingPlayer().reconcile();
                                    target.optionalId(Attributes.OWNER)
                                            .map(game.view()::player)
                                            .ifPresent(PlayerView::reconcile);
                                    game.reconcile();
                                    if (actor.optionalInteger(Attributes.BLOOD, 0) > 0
                                            && target.isInPlay()
                                            && !target.isAnyContested()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, moveBloodPromptId,
                                                action.actingPlayerId(), actor.id(), action.id(),
                                                Map.of(Attributes.TARGET_MINION, target.id().toString()));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a unique vampire in any ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> ashHeapUniqueVampire.test(av.game(), v)
                                                && !av.game().wouldSelfContest(av.controllerId(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("ser"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> game != null && s != null && game.views().anyMatch(
                                        v -> ashHeapUniqueVampire.test(game, v)
                                                && !game.wouldSelfContest(s.controllerId(), v)))))
                .providedGameAction(GameActionDefinitionBuilder.create(moveBloodPromptId)
                        .name("The Eternal Mask: Move Blood to Returned Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to move from the acting vampire")
                                .min(0)
                                .max(av -> av.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            int amt = av.optionalInteger(Attributes.AMOUNT, 0);
                            View actor = av.subject().orElse(null);
                            View returned = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (amt > 0 && actor != null && returned != null && returned.isInPlay()) {
                                int actual = Math.min(amt, actor.optionalInteger(Attributes.BLOOD, 0));
                                if (actual > 0) {
                                    StandardGameActions.payBlood(actor, actual);
                                    StandardGameActions.gainBloodCapped(returned, actual);
                                }
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("The Eternal Mask: Burn Mask and Returned Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ETERNAL_MASK_TARGET_VAMPIRE)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(mask -> {
                            View target = mask.optionalId(Attributes.ETERNAL_MASK_TARGET_VAMPIRE)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .orElse(null);
                            StandardGameActions.burnPermanentToAshHeap(game, mask);
                            if (target != null && target.isInPlay()) {
                                StandardGameActions.burnPermanentToAshHeap(game, target);
                            }
                        })));
    }

    // =========================================================================
    // 8. 100669 Ex Nihilo
    // =========================================================================

    /**
     * Builds {@code Ex Nihilo} ({@code 100669}): 1 blood, +1 stealth, put on acting vampire
     * (+1 stealth, inflicts no combat damage, immune to non-aggravated damage {@code [LSJ 20040120]},
     * cannot gain blood {@code [ANK 20221019-2]}, mandatory master-phase burn 1 blood or burn
     * vampire {@code [ANK 20220503]}, optional unlock-phase burn during your unlock {@code [nec]}
     * or any Methuselah's unlock {@code [NEC]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder exNihilo(String id) {
        return CardBuilder.create(id)
                .name("Ex Nihilo")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .bloodCost(1)
                .attributeEffect(Attributes.STEALTH, 1)
                .attributeEffect(booleanFlagEffect(
                        Attributes.IMMUNE_TO_NON_AGGRAVATED, "Immune to non-aggravated damage (Ex Nihilo)"))
                .attributeEffect(booleanFlagEffect(
                        Attributes.CANNOT_GAIN_BLOOD, "Cannot gain blood (Ex Nihilo)"))
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isImmuneToDamage(
                            Game game, CombatView combat, View source, DamagePacket packet, View target) {
                        return source != null && packet != null
                                && packet.sourceEntityId() != null
                                && source.attachedToId().map(packet.sourceEntityId()::equals).orElse(false);
                    }

                    @Override
                    public int incomingPostCombatDamageDelta(
                            Game game, CombatView combat, View source, View attacker, View target) {
                        if (source != null && attacker != null
                                && source.attachedToId().map(attacker.id()::equals).orElse(false)) {
                            return -999;
                        }
                        return 0;
                    }
                })
                .gameAction(exNihiloPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("nec")))
                .gameAction(exNihiloPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("nec")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":master_upkeep")
                        .name("Ex Nihilo: Burn 1 Blood or Burn Vampire")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("master_upkeep")
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.attachedTo().filter(View::isInPlay).isPresent())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether the vampire burns 1 blood or is burned")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View host = av.provider().flatMap(View::attachedTo).orElse(null);
                                    if (host != null && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        items.add(new ArgumentPromptSpec.OptionItem("BURN_BLOOD", "Burn 1 blood"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem("BURN_VAMPIRE", "Burn this vampire"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn("master_upkeep");
                            View host = card.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()) {
                                return;
                            }
                            String choice = av.optionalString(Attributes.OPTION).orElse("BURN_VAMPIRE");
                            if ("BURN_BLOOD".equalsIgnoreCase(choice)
                                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(host, 1);
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, host);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Ex Nihilo: Burn")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && (Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                || isActivePlayer().test(game, subject)))
                        .evaluate((game, av) -> av.provider().ifPresent(
                                card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    private static GameActionDefinitionBuilder exNihiloPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> ActionCardHelpers.attachActionCardToView(
                                game, action, action.actingMinion(), c -> c.setEffectLevel(level))))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(readyWithBlood(1));
    }

    static AttributeEffect booleanFlagEffect(String attribute, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current.alter("true", description);
            }
        };
    }
}
