package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.effects.standard.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (40 cards, alphabetical: {@code Panacea} through
 * {@code Putrescent Sustenance}).
 */
public final class ActionCardsP {

    private ActionCardsP() {
    }

    /**
     * Registers part 1 of ActionCardsP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, panacea("101348"));
        add(cards, ActionShard6StubHelpersPaToPo.pandorasWhisper("101349"));
        add(cards, passion("101356"));
        add(cards, patagia("101357"));
        add(cards, ActionShard6StubHelpersPaToPo.pathOfTheScorchedHeart("101371"));
        add(cards, patronage("101375"));
        add(cards, patshiv("101376"));
        add(cards, ActionShard6StubHelpersPaToPo.persistentEcho("101392"));
        add(cards, ActionShard6StubHelpersPaToPo.petraResonance("101396"));
        add(cards, phantasmagoria("102358"));
        add(cards, ActionShard6StubHelpersPaToPo.phobia("101399"));
        add(cards, ActionShard6StubHelpersPaToPo.pillarsFall("102333"));
        add(cards, pitOfContemplation("102291"));
        add(cards, platinumProtocol("102232"));
        add(cards, poisonTheWellOfLife("101407"));
        add(cards, ActionShard6StubHelpersPaToPo.politicalStruggle("101418"));
        add(cards, ActionShard6StubHelpersPaToPo.thePortrait("101422"));
        add(cards, possession("101423"));
        add(cards, ActionShard6StubHelpersPaToPo.potioMartyrium("101425"));
        add(cards, praetorianBacker("101446"));
        add(cards, ActionShard6StubHelpersPrToPu.precision("101474"));
        add(cards, precognizantMobility("101476"));
        add(cards, ActionShard6StubHelpersPrToPu.pressingFlesh("101481"));
        add(cards, preternaturalStrength("101483"));
        add(cards, principiaDiscordia("101486"));
        add(cards, priorityShift("101488"));
        add(cards, prisonOfTheMind("101489"));
        add(cards, propaganda("101495"));
        add(cards, psychicProjection("101509"));
        add(cards, psychicVeil("101510"));
        add(cards, ActionShard6StubHelpersPrToPu.psychophagia("102302"));
        add(cards, ActionShard6StubHelpersPrToPu.publicEnemy("101512"));
        add(cards, publicTrust("101513"));
        add(cards, pulseOfTheCanaille("101517"));
        add(cards, punish("101518"));
    }

    /**
     * Registers part 2 of ActionCardsP (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, puppetMaster("101215"));
        add(cards, purification("101521"));
        add(cards, purityOfTheBeast("101522"));
        add(cards, ActionShard6StubHelpersPrToPu.putrescentServitude("101526"));
        add(cards, putrescentSustenance("102335"));
    }

    private static List<View> alliesAndRetainersInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> (isAlly().test(game, v) && isReady().test(game, v))
                        || v.optionalCard()
                                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER))
                                .orElse(false))
                .toList();
    }

    private static List<UUID> ashHeapVampireIds(Game game, UUID playerId, boolean excludeSelfContest) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> !excludeSelfContest || !game.wouldSelfContest(playerId, c))
                .map(View::id)
                .toList();
    }

    private static boolean cardRequiresAnyDiscipline(Card card, Set<String> disciplines) {
        for (String d : disciplines) {
            String fullName = DisciplineHelper.toDiscipline(d.toLowerCase());
            String val = fullName != null ? card.get(fullName) : card.get(d);
            if (val != null && !val.isBlank()) {
                return true;
            }
        }
        return false;
    }

    private static EntityChoiceArgument controlledReadyMinionArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                && av.controllerId().equals(v.controllerId())
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static boolean currentActionRequiresAnyDiscipline(Game game, Set<String> disciplines) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        List<String> used = action.effectDisciplines();
        if (!used.isEmpty()) {
            for (String d : disciplines) {
                if (used.contains(d.toLowerCase())) {
                    return true;
                }
            }
            return false;
        }
        return action.sourceCard()
                .flatMap(View::optionalCard)
                .map(c -> cardRequiresAnyDiscipline(c, disciplines))
                .orElse(false);
    }

    private static boolean hasAnyWoundedAlly(Game game) {
        return game.views().anyMatch(v -> ActionCardHelpers.isDamagedAlly(game, v));
    }

    private static void healAllyLife(View ally, int amount) {
        int starting = ActionCardHelpers.allyStartingLife(ally);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

    /**
     * Builds {@code Panacea} ({@code 101348}): +1 stealth; {@code [aus]} burn 1 blood (unreducible,
     * {@code [ANK 20210226]}) to unlock a younger vampire (already-unlocked targets legal per
     * {@code [LSJ 20010514]}); {@code [obe]} add 1 life to a damaged ally; {@code [OBE]} as
     * {@code [obe]} and unlock that ally during next discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder panacea(String id) {
        BiPredicate<View, View> youngerReadyVamp = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        return ActionCardHelpers.actionCard(id, "Panacea", "obe aus", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null || !youngerReadyVamp.test(actor, target)) {
                                        return;
                                    }
                                    if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    target.set(Attributes.LOCKED, false);
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(youngerReadyVamp))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (g, s) -> s != null && s.optionalInteger(Attributes.BLOOD, 0) >= 1,
                                LibraryCardSupport.existsActorScopedView(youngerReadyVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(panaceaObeAction(damagedAlly, false))
                .gameAction(panaceaObeAction(damagedAlly, true));
    }

    private static GameActionDefinitionBuilder panaceaObeAction(
            BiPredicate<Game, View> damagedAlly, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(ally -> ally.isInPlay() && !ally.isAnyContested()
                                        && isReady().test(game, ally) && isAlly().test(game, ally))
                                .ifPresent(ally -> {
                                    healAllyLife(ally, 1);
                                    if (superior) {
                                        ally.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                                    }
                                })))
                .argument(LibraryCardSupport.inPlayMinionArgument(damagedAlly))
                .assignable(superior ? vampireWithSuperior("obe") : vampireWith("obe"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly)))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Passion} ({@code 101356}): {@code [dem]} Ⓓ lock a minion controlled by your
     * prey; {@code [DEM]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder passion(String id) {
        BiPredicate<View, View> preyMinion = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && ActionCardHelpers.isControlledByPrey(actor, v);
        return ActionCardHelpers.actionCard(id, "Passion", "dem", null, 0, 0, false)
                .gameAction(passionAction(preyMinion, 0, vampireWith("dem")))
                .gameAction(passionAction(preyMinion, 1, vampireWithSuperior("dem")));
    }

    private static GameActionDefinitionBuilder passionAction(
            BiPredicate<View, View> preyMinion, int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.isInPlay() && !t.isAnyContested()
                                        && isReady().test(game, t) && isMinion().test(game, t))
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(LibraryCardSupport.actorScopedMinionArgument(preyMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(preyMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Patagia: Flaps Allowing Limited Flight} ({@code 101357}): 1 blood, +1 stealth,
     * Nosferatu, max 1 per minion; attach to acting Nosferatu granting an optional free maneuver
     * each combat and an independent once-per-combat 1-blood activation for {@code [FLIGHT]} this
     * round usable during any combat step ({@code [ANK 20221021]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patagia(String id) {
        return ActionCardHelpers.actionCard(id, "Patagia: Flaps Allowing Limited Flight", null, "Nosferatu", 1, 0, false, false)
                .maxOnePerMinion()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    if (!a.isInPlay() || a.isAnyContested()
                                            || !isReady().test(game, a)
                                            || !notHasAttachedCard(id).test(game, a)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, a, a.controllerId(), null);
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":flight")
                        .name("Patagia: Burn 1 Blood for Flight This Round")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                    || provider.isUsedInCombat("flight")
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null && combat.isCombatant(subject.id());
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subj -> {
                            if (subj.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(subj, 1);
                            provider.markUsedInCombat("flight");
                            int round = game.view().currentCombat().map(CombatView::round).orElse(1);
                            subj.set(Attributes.PATAGIA_FLIGHT_ROUND, round);
                            game.reconcile();
                        }))));
    }

    /**
     * Builds {@code Patronage} ({@code 101375}): Toreador antitribu, 1 pool, +1 stealth action;
     * unlock a younger Toreador antitribu and this acting vampire. Playable at most once per turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patronage(String id) {
        BiPredicate<View, View> youngerTorAnti = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasClan(Clan.TOREADOR_ANTITRIBU).test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);
        return ActionCardHelpers.actionCard(id, "Patronage", null, "Toreador antitribu", 0, 1, false)
                .oncePerTurn()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                    && isReady().test(game, v)
                                                    && isVampire().test(game, v)
                                                    && hasClan(Clan.TOREADOR_ANTITRIBU).test(game, v))
                                            .ifPresent(v -> v.set(Attributes.LOCKED, false));
                                    if (actor.isInPlay() && !actor.isAnyContested() && isReady().test(game, actor)) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(youngerTorAnti))
                        .assignable(vampireOfClan(Clan.TOREADOR_ANTITRIBU))
                        .usable(allOf(
                                readyWithPool(1),
                                LibraryCardSupport.existsActorScopedView(youngerTorAnti)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Patshiv} ({@code 101376}): Ravnos, +1 stealth action; each ready unlocked
     * Ravnos gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patshiv(String id) {
        return ActionCardHelpers.actionCard(id, "Patshiv", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                && isUnlocked().test(game, v) && hasClan(Clan.RAVNOS).test(game, v))
                                        .toList()
                                        .forEach(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Phantasmagoria} ({@code 102358}): Ravnos, {@code [pre]}, 1 blood, +1 stealth
     * action; attach to any ready minion (-1 stealth; at {@code [PRE]} burns 1 blood/life when
     * blocked before {@code ACTION_BLOCKED} effects); any vampire may burn it as an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder phantasmagoria(String id) {
        return CardBuilder.create(id)
                .name("Phantasmagoria")
                .type(CardTypes.ACTION)
                .clan("Ravnos")
                .disciplines("pre")
                .bloodCost(1)
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolvePhantasmagoriaAction(game, action, false)))
                        .argument(StandardGameActions.attachToAnyMinionTargetArgument())
                        .assignable(allOf(vampireWith("pre"), hasClan(Clan.RAVNOS)))
                        .usable(allOf(readyWithBlood(1), StandardGameActions.hasAnyReadyMinion()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolvePhantasmagoriaAction(game, action, true)))
                        .argument(StandardGameActions.attachToAnyMinionTargetArgument())
                        .assignable(allOf(vampireWithSuperior("pre"), hasClan(Clan.RAVNOS)))
                        .usable(allOf(readyWithBlood(1), StandardGameActions.hasAnyReadyMinion()))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(StandardGameActions.burnInPlayCardAction(id));
    }

    /**
     * Builds {@code Pit of Contemplation} ({@code 102291}): Hecata, unique, +1 stealth action;
     * enters play with 1 counter and survives zero counters; controlled Hecata may add a counter at
     * +1 stealth; during controller's unlock phase may burn to move a ready vampire of capacity
     * less than counters controlled by predator or prey to uncontrolled; any vampire may burn it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pitOfContemplation(String id) {
        return CardBuilder.create(id)
                .name("Pit of Contemplation")
                .type(CardTypes.ACTION)
                .clan("Hecata")
                .unique()
                .survivesZeroCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.IN_PLAY);
                                    card.set(Attributes.COUNTERS, 1);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                })))
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Pit of Contemplation: Add 1 Counter")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":add_counter")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(Clan.HECATA)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, v))
                                        .ifPresent(card -> {
                                            card.set(Attributes.COUNTERS,
                                                    card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_banish")
                        .name("Pit of Contemplation: Burn to Move Vampire to Uncontrolled")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !provider.controllerId().equals(subject.id())
                                    || !inPhase(Phase.UNLOCK).test(game, subject)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                    || !isActivePlayer().test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return !pitOfContemplationBanishTargets(game, provider).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire controlled by your predator or prey")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .map(p -> pitOfContemplationBanishTargets(av.game(), p))
                                        .orElse(List.of()))
                                .selections(1, 1)
                                .build())
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> p.isInPlay() && !p.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, p))
                                .ifPresent(provider -> {
                                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (targetId == null || !game.hasView(targetId)) {
                                        return;
                                    }
                                    View target = game.getView(targetId);
                                    if (pitOfContemplationBanishTargets(game, provider).contains(targetId)) {
                                        StandardGameActions.moveVampireToUncontrolled(game, target);
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, provider);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Pit of Contemplation: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            game.reconcile();
                                        })))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            av.set(Attributes.TARGET_CARD, provider.id());
                            if (!provider.controllerId().equals(av.controllerId())) {
                                av.set(Attributes.TARGET_PLAYER, provider.controllerId());
                            }
                        }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)));
    }

    private static List<UUID> pitOfContemplationBanishTargets(Game game, View provider) {
        int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
        if (counters <= 0) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(provider.controllerId());
        UUID predId = ctrl.predatorId();
        UUID preyId = ctrl.preyId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && (Objects.equals(predId, v.controllerId()) || Objects.equals(preyId, v.controllerId()))
                        && v.integerValue(Attributes.CAPACITY, 0).value() < counters)
                .map(View::id)
                .toList();
    }

    /**
     * Builds {@code The Platinum Protocol} ({@code 102232}): Anarch multi-discipline bleed action
     * ({@code [obf]} +1 stealth, {@code [pre]} +1 bleed, {@code [pro]} put corruption counter on
     * a ready vampire controlled by the target Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder platinumProtocol(String id) {
        return CardBuilder.create(id)
                .name("The Platinum Protocol")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("obf pre pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseBleed((game, action) -> action.effectDisciplines().contains("pre") ? 1 : 0)
                                .baseStealth((game, action) -> action.effectDisciplines().contains("obf") ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolvePlatinumProtocolAction(
                                                game, action, action.effectDisciplines().contains("pro"))))
                        .argument(OptionChoiceArgument.multiDiscipline("obf", "pre", "pro"))
                        .assignable(allOf(vampireWithAny("obf", "pre", "pro"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Poison the Well of Life} ({@code 101407}): +1 stealth; {@code [qui]} Ⓓ burn a
     * hunting ground (undirected if self-controlled per {@code [LSJ 20090324]}); {@code [QUI]} Ⓓ
     * burn all hunting grounds controlled by other Methuselahs (directed at each such Methuselah
     * per {@code [RTR 20081119]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder poisonTheWellOfLife(String id) {
        BiPredicate<Game, View> isHuntingGround = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalCard().map(Card::isHuntingGround).orElse(false);
        return ActionCardHelpers.actionCard(id, "Poison the Well of Life", "qui", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .burnsLocation()
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .argument(ActionCardHelpers.inPlayCardArgument(isHuntingGround))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isHuntingGround)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .burnsLocation()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID actorCtrl = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> isHuntingGround.test(game, v))
                                            .filter(v -> !actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .toList()
                                            .forEach(hg -> StandardGameActions.burnPermanentToAshHeap(game, hg));
                                    game.reconcile();
                                }))
                        .evaluate((game, av) -> {
                            UUID actorCtrl = av.controllerId();
                            String targetPlayers = game.views()
                                    .filter(v -> isHuntingGround.test(game, v))
                                    .map(v -> v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    .filter(cid -> cid != null && !actorCtrl.equals(cid))
                                    .distinct()
                                    .map(UUID::toString)
                                    .collect(Collectors.joining(","));
                            if (!targetPlayers.isEmpty()) {
                                av.set(Attributes.TARGET_PLAYERS, targetPlayers);
                            }
                        })
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isHuntingGround.test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Possession} ({@code 101423}): 2 blood; {@code [nec]} move a vampire from your
     * ash heap to uncontrolled region; {@code [NEC]} move a vampire from your ash heap to ready
     * region with 1 blood (cannot self-contest).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder possession(String id) {
        return ActionCardHelpers.actionCard(id, "Possession", "nec", null, 2, false, false)
                .gameAction(possessionAction(false))
                .gameAction(possessionAction(true));
    }

    private static GameActionDefinitionBuilder possessionAction(boolean superior) {
        ActionDefinition.Builder actionDef = ActionDefinition.builder()
                .directed(false)
                .allowsAshHeapTarget();
        if (superior) {
            actionDef.putsVampireInPlay();
        }
        actionDef.resolveAction((game, action) -> {
            UUID ctrlId = action.actingPlayerId();
            action.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrlId.equals(vamp.ownerId())
                            && vamp.optionalCard().map(Card::isVampire).orElse(false))
                    .ifPresent(vamp -> {
                        if (superior && game.wouldSelfContest(ctrlId, vamp)) {
                            return;
                        }
                        vamp.set(Attributes.CONTROLLER, ctrlId);
                        vamp.set(Attributes.LOCKED, false);
                        if (superior) {
                            vamp.set(Attributes.BLOOD, 1);
                            vamp.set(Attributes.INDEX, 0);
                            vamp.moveTo(Region.READY);
                            game.checkContest(vamp);
                            vamp.syncProvidedGameActions();
                            game.view().fireTriggersNow(TriggerContext.of(
                                    TriggerType.CARD_ENTER_PLAY, vamp.id()));
                        } else {
                            vamp.set(Attributes.BLOOD, 0);
                            vamp.set(Attributes.INDEX, 0);
                            vamp.moveTo(Region.UNCONTROLLED);
                        }
                        game.reconcile();
                    });
        });
        return GameActionDefinitionBuilder.create()
                .action(actionDef)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId(), superior))
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(readyWithBlood(2),
                        (game, s) -> !ashHeapVampireIds(game, s.controllerId(), superior).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Praetorian Backer} ({@code 101446}): 1 pool, +1 stealth, Seraph, Unique Title;
     * attach to a non-Black Hand Sabbat vampire with capacity &gt; 6 to grant Cardinal title via
     * passive attribute effect (burns if no ready Seraph remains or host loses Cardinal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder praetorianBacker(String id) {
        BiPredicate<Game, View> eligibleTarget = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && vampireOfSect(Sect.SABBAT).test(game, v)
                && !isBlackHand().test(game, v)
                && ActionCardHelpers.capacityOf(v) > 6;
        return ActionCardHelpers.actionCard(id, "Praetorian Backer", null, null, 0, 1, true, false)
                .subtype("Title")
                .attributeEffect(Attributes.TITLE, Title.CARDINAL)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView(game, tid))
                                        .filter(target -> eligibleTarget.test(game, target))
                                        .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, target, action.actingPlayerId(), null))))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(readyWithPool(1),
                                (game, s) -> game.views().anyMatch(v -> eligibleTarget.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v))
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Precognizant Mobility} ({@code 101476}): 1 blood, +1 stealth; {@code [aus]}
     * unlock a younger vampire or ally; {@code [AUS]} unlock any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder precognizantMobility(String id) {
        BiPredicate<View, View> lockedYoungerOrAlly = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v)
                                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor)));
        BiPredicate<Game, View> anyLockedVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && isLocked().test(game, v);
        return ActionCardHelpers.actionCard(id, "Precognizant Mobility", "aus", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                    && isReady().test(game, v)
                                                    && (isAlly().test(game, v)
                                                            || (isVampire().test(game, v)
                                                                    && ActionCardHelpers.capacityOf(v)
                                                                            < ActionCardHelpers.capacityOf(actor))))
                                            .ifPresent(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(lockedYoungerOrAlly))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1),
                                ActionCardHelpers.existsActorScopedAnyView(lockedYoungerOrAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && isReady().test(game, v) && isVampire().test(game, v))
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> anyLockedVamp.test(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(anyLockedVamp)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Preternatural Strength} ({@code 101483}): 1 blood, +2 stealth, max 1 per
     * minion; {@code [pot]} +1 strength; {@code [POT]} +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder preternaturalStrength(String id) {
        return CardBuilder.create(id)
                .name("Preternatural Strength")
                .type(CardTypes.ACTION)
                .disciplines("pot")
                .bloodCost(1)
                .maxOnePerMinion()
                .attributeEffect(Attributes.STRENGTH, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                .attributeEffect(Attributes.STRENGTH, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> resolvePreternaturalStrength(
                                        game, action, Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(readyWithBlood(1), (game, subject) -> !hasAttachedCardId(subject, id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> resolvePreternaturalStrength(
                                        game, action, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyWithBlood(1), (game, subject) -> !hasAttachedCardId(subject, id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Principia Discordia} ({@code 101486}): +1 stealth, Anarch; {@code [aus]} Ⓓ burn
     * non-location equipment ({@code [LSJ 20080114]}); {@code [qui]} Ⓓ burn 1 blood from another
     * ready unlocked vampire &amp; lock it (fizzles if locked at resolution per
     * {@code [ANK 20210124]}); {@code [ser]} Ⓓ steal 1 blood from another ready vampire (0-blood
     * target legal per {@code [RTR 20010711]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder principiaDiscordia(String id) {
        BiPredicate<Game, View> nonLocEquip = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ActionCardHelpers.isNonLocationEquipment(v);
        BiPredicate<View, View> otherUnlockedVamp = (actor, target) -> target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && isVampire().test(actor.game(), target)
                && isReady().test(actor.game(), target)
                && isUnlocked().test(actor.game(), target);
        BiPredicate<View, View> otherReadyVamp = (actor, target) -> target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && isVampire().test(actor.game(), target)
                && isReady().test(actor.game(), target);
        return ActionCardHelpers.actionCard(id, "Principia Discordia", "aus qui ser", 0)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .argument(ActionCardHelpers.inPlayCardArgument(nonLocEquip))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(nonLocEquip)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> target.isInPlay() && !target.isAnyContested()
                                                && isReady().test(game, target)
                                                && isUnlocked().test(game, target)
                                                && isVampire().test(game, target))
                                        .ifPresent(target -> {
                                            if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                            }
                                            target.set(Attributes.LOCKED, true);
                                        })))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherUnlockedVamp))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsOtherReadyMinion(otherUnlockedVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> target.isInPlay() && !target.isAnyContested()
                                                && isReady().test(game, target)
                                                && isVampire().test(game, target))
                                        .ifPresent(target -> {
                                            View actor = action.actingMinion();
                                            if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                                StandardGameActions.gainBloodCapped(actor, 1);
                                            }
                                        })))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherReadyVamp))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsOtherReadyMinion(otherReadyVamp)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Priority Shift} ({@code 101488}): +1 stealth, requires ready titled non-Red
     * List vampire; choose a Red List minion — it is no longer Red List (and any attached
     * {@code Trumped-Up Charges} burns).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder priorityShift(String id) {
        BiPredicate<Game, View> redListMinion = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isMinion().test(game, v)
                && isReady().test(game, v)
                && isRedList().test(game, v);
        return CardBuilder.create(id)
                .name("Priority Shift")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(m -> m.isInPlay() && !m.isAnyContested()
                                                && isReady().test(game, m) && isMinion().test(game, m))
                                        .ifPresent(m -> {
                                            m.set(Attributes.RED_LIST_REMOVED_OVERRIDE, true);
                                            m.set(Card.RED_LIST, Boolean.FALSE.toString());
                                            m.set(Attributes.RED_LIST_MARKED_BY, (String) null);
                                            m.attachedViews().stream()
                                                    .filter(att -> "102042".equals(
                                                            att.optionalString(Attributes.CARD_ID).orElse(null)))
                                                    .toList()
                                                    .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
                                            m.syncProvidedGameActions();
                                            game.reconcile();
                                        })))
                        .argument(ActionCardHelpers.filteredMinionArgument(redListMinion))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(redListMinion)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Prison of the Mind} ({@code 101489}): 3 blood, max 1 per minion; {@code [dem]}
     * +1 stealth Ⓓ burn an ally or retainer; {@code [DEM]} Ⓓ attach to a vampire (-1 stealth,
     * -2 intercept; burn with three +1 stealth actions).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder prisonOfTheMind(String id) {
        BiPredicate<Game, View> eligibleVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && notHasAttachedCard(id).test(game, v);
        return ActionCardHelpers.actionCard(id, "Prison of the Mind", "dem", null, 3, 0, false, false)
                .maxOnePerMinion()
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Prison of the Mind (-1 stealth)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, -2, "Prison of the Mind (-2 intercept)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .filter(t -> t.isInPlay() && !t.isAnyContested())
                                        .ifPresent(t -> {
                                            if (isAlly().test(game, t)) {
                                                if (isReady().test(game, t)) {
                                                    game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                                                            t.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                                }
                                            } else {
                                                StandardGameActions.burnPermanentToAshHeap(game, t);
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(3), (game, s) -> !alliesAndRetainersInPlay(game).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> alliesAndRetainersInPlay(av.game()).stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView(game, tid))
                                        .filter(t -> eligibleVamp.test(game, t))
                                        .ifPresent(t -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, t, action.actingPlayerId(),
                                                card -> card.set(Attributes.COUNTERS, 3)))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(3), existsViewMatching(eligibleVamp)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleVamp.test(av.game(), v))
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":chip_burn")
                        .name("Prison of the Mind: Progress Toward Burning (3 Actions)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":chip_burn")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(card -> card.isInPlay() && !card.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, card))
                                        .ifPresent(card -> {
                                            int remaining = card.optionalInteger(Attributes.COUNTERS, 3) - 1;
                                            if (remaining <= 0) {
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            } else {
                                                card.set(Attributes.COUNTERS, remaining);
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    /**
     * Builds {@code Propaganda} ({@code 101495}): 2 blood; {@code [pre]} bleed at +1 bleed, titled
     * vampires cannot block; {@code [PRE]} as above and if successful, lock up to two younger
     * vampires controlled by the target Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder propaganda(String id) {
        return CardBuilder.create(id)
                .name("Propaganda")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolvePropagandaSuperiorAction))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Psychic Projection} ({@code 101509}): +1 stealth; {@code [aus]} attach to
     * controlled minion (+2 intercept until controller's next unlock phase); {@code [AUS]} put in
     * play (all controlled minions get +1 intercept until controller's next unlock phase). Burned
     * via mandatory unlock-phase action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychicProjection(String id) {
        return ActionCardHelpers.actionCard(id, "Psychic Projection", "aus", null, 0, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 2, "Psychic Projection (+2 intercept)",
                        Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.INTERCEPT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(provider.game(), provider)
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                || !Objects.equals(provider.controllerId(), host.controllerId())
                                || !isMinion().test(provider.game(), host)) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 1), "Psychic Projection (+1 intercept)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView(game, tid))
                                        .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                && isReady().test(game, t)
                                                && isMinion().test(game, t)
                                                && action.actingPlayerId().equals(t.controllerId()))
                                        .ifPresent(t -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, t, action.actingPlayerId(),
                                                card -> card.set(Attributes.EFFECT_LEVEL,
                                                        Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .assignable(vampireWith("aus"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(controlledReadyMinionArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    card.moveTo(Region.IN_PLAY);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Psychic Projection: Burn During Unlock Phase")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Psychic Veil} ({@code 101510}): 1 blood; resolves to ash heap (never stays in
     * play); {@code [obf]} all your vampires' actions are at +1 stealth this turn; {@code [OBF]}
     * all your minions' actions are at +1 stealth this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychicVeil(String id) {
        return ActionCardHelpers.actionCard(id, "Psychic Veil", "obf", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.set(Attributes.PLAYER_VAMPIRES_STEALTH_THIS_TURN,
                                            ctrl.optionalInteger(Attributes.PLAYER_VAMPIRES_STEALTH_THIS_TURN, 0) + 1);
                                    game.reconcile();
                                }))
                        .assignable(vampireWith("obf"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.set(Attributes.PLAYER_MINIONS_STEALTH_THIS_TURN,
                                            ctrl.optionalInteger(Attributes.PLAYER_MINIONS_STEALTH_THIS_TURN, 0) + 1);
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Public Trust} ({@code 101513}): 1 blood; {@code [pre]} bleed at +2 bleed;
     * {@code [PRE]} bleed at +2 bleed and if successful, move 1 blood from blood bank to an
     * uncontrolled vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder publicTrust(String id) {
        return CardBuilder.create(id)
                .name("Public Trust")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (resolveBleedAction(game, action) >= 1) {
                                        addBloodToUncontrolledTarget(action, 1);
                                    }
                                }))
                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD, isVampire())
                                .withTargetActionLabel(StandardGameActions.addBloodTargetActionLabel(1)))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(readyWithBlood(1), hasUncontrolledVampireMatching(isVampire())))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Pulse of the Canaille} ({@code 101517}): 3 blood, +1 stealth, max 1 per
     * minion; {@code [aus]} look at all Methuselahs' hands for the remainder of the turn;
     * {@code [AUS]} attach to acting vampire (+2 bleed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pulseOfTheCanaille(String id) {
        return CardBuilder.create(id)
                .name("Pulse of the Canaille")
                .type(CardTypes.ACTION)
                .disciplines("aus")
                .bloodCost(3)
                .maxOnePerMinion()
                .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingPlayer().set(Attributes.PEEK_ALL_HANDS_THIS_TURN, true);
                                    game.reconcile();
                                }))
                        .assignable(vampireWith("aus"))
                        .usable(readyWithBlood(3))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!actor.isInPlay() || actor.isAnyContested()
                                            || !isReady().test(game, actor)
                                            || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(),
                                            c -> c.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR));
                                }))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyWithBlood(3), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Punish} ({@code 101518}): {@code [red]} Imbued Action / Combat — {@code [ACTION]}
     * +1 stealth directed action attaching this card to a vampire (still controlled by acting
     * player) preventing it from gaining blood and burning during controller's next unlock phase;
     * {@code [COMBAT]} hand strike at strength damage that attaches this card to the opposing
     * vampire with the same effect.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder punish(String id) {
        StrikeDefinition combatStrike = StrikeDefinition.builder(id + ":strike", StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    if (opp == null || (opposing != null && opposing.kind() == StrikeKind.DODGE)) {
                        return;
                    }
                    int amount = Math.max(0,
                            combat.effectiveStrength(striker.id()) + combat.handStrikeDamageBonus(striker.id()));
                    DamageType dmgType = combat.handStrikeDamageType(striker.id());
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(opp.id())
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(dmgType)
                                .initialAmount(amount)
                                .fromHandStrike(true)
                                .build());
                    }
                    if (opp.isInPlay() && !opp.isAnyContested() && isVampire().test(game, opp)) {
                        View punishCard = source instanceof CombatEffectView cev
                                ? cev.optionalId(Attributes.SOURCE_CARD).filter(game::hasView).map(game::getView).orElse(null)
                                : source;
                        if (punishCard != null) {
                            punishCard.set(Attributes.CONTROLLER, striker.controllerId());
                            punishCard.moveTo(Region.IN_PLAY);
                            opp.attachView(punishCard);
                            game.checkContest(punishCard);
                            punishCard.syncProvidedGameActions();
                            game.view().fireTriggersNow(TriggerContext.of(
                                    TriggerType.CARD_ENTER_PLAY, punishCard.id()));
                            game.reconcile();
                        }
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Punish")
                .type("Action / Combat")
                .disciplines("red")
                .attributeEffect(Attributes.CANNOT_GAIN_BLOOD, "true")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Punish")
                        .action(ActionDefinition.builder(id)
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null || !target.isInPlay() || target.isAnyContested()
                                            || !isVampire().test(game, target)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, target, action.actingPlayerId(), null);
                                    game.view().appendCurrentActionLogDetail(
                                            "Punish attached to "
                                                    + target.optionalCard().map(Card::name).orElse("vampire")
                                                    + " (cannot gain blood)");
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(imbuedWith("red"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(allOf(isVampire(), (g, v) -> v.isInPlay() && !v.isAnyContested())))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Punish (Combat Strike)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(combatStrike))
                        .assignable(imbuedWith("red"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.opposingMinionId(subject.id()))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(opp -> opp.isInPlay() && !opp.isAnyContested()
                                                && isVampire().test(game, opp))
                                        .isPresent()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Punish: Burn During Unlock Phase")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Puppet Master} ({@code 101215}): 2 blood; {@code [dom]} bleed at +2 bleed;
     * {@code [DOM]} lock a younger ready vampire and attach this card (does not unlock as normal;
     * during controller's next minion phase, burn to unlock and take control until end of turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder puppetMaster(String id) {
        BiPredicate<View, View> youngerReadyVamp = (actor, target) -> {
            if (actor == null || target == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!target.isInPlay() || target.isAnyContested()
                    || !isVampire().test(game, target)
                    || !isReady().test(game, target)) {
                return false;
            }
            int targetCap = CardRequirements.effectiveCapacityForCardController(game, target, actor.controllerId());
            int actorCap = CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
            return targetCap < actorCap;
        };
        return CardBuilder.create(id)
                .name("Puppet Master")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .bloodCost(2)
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .trigger(TriggerDefinitionBuilder.create(id + ":arm_take_control")
                        .name("Puppet Master: Arm Take Control")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, v)
                                        && !v.optionalBoolean(Attributes.PUPPET_MASTER_ARMED, false))
                                .ifPresent(v -> v.set(Attributes.PUPPET_MASTER_ARMED, true))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(t -> youngerReadyVamp.test(actor, t))
                                            .orElse(null);
                                    if (target == null) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, target, action.actingPlayerId(),
                                            card -> card.set(Attributes.PUPPET_MASTER_ARMED, false));
                                    target.set(Attributes.LOCKED, true);
                                    game.reconcile();
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerReadyVamp))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(readyWithBlood(2),
                                ActionCardHelpers.existsActorScopedAnyView(youngerReadyVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":take_control")
                        .name("Puppet Master: Burn to Unlock and Take Control")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.optionalBoolean(Attributes.PUPPET_MASTER_ARMED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.id())
                                && inPhase(Phase.MINION).test(game, subject)
                                && inWindow(GameWindow.MINION_PHASE_ACTION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && provider.attachedTo().isPresent())
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> p.isInPlay() && !p.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, p))
                                .ifPresent(provider -> {
                                    View target = provider.attachedTo().orElse(null);
                                    if (target == null) {
                                        return;
                                    }
                                    UUID newControllerId = actionView.controllerId();
                                    provider.set(Attributes.PUPPET_MASTER_ARMED, (String) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, provider);
                                    target.set(Attributes.LOCKED, false);
                                    UUID prevControllerId = target.controllerId();
                                    if (!newControllerId.equals(prevControllerId)) {
                                        if (target.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()) {
                                            target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevControllerId);
                                        }
                                        target.set(Attributes.TEMPORARY_CONTROL_STEALER, newControllerId);
                                        target.set(Attributes.CONTROLLER, newControllerId);
                                    }
                                    game.checkContest(target);
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Purification} ({@code 101521}): {@code [qui]} {@code [ACTION]} +1 stealth, add
     * 1 life to an ally below starting life; {@code [QUI]} {@code [REACTION]} during an action
     * requiring {@code [dom]} or {@code [pre]} directed at a minion you control (only before
     * resolution per {@code [ANK 20260316]} / {@code [LSJ 20041022]}), action fails.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder purification(String id) {
        return CardBuilder.create(id)
                .name("Purification")
                .type(CardTypes.ACTION_REACTION)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(ally -> ally.isInPlay() && !ally.isAnyContested()
                                                && isReady().test(game, ally) && isAlly().test(game, ally))
                                        .ifPresent(ally -> healAllyLife(ally, 1))))
                        .argument(woundedAllyChoice())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyWoundedAlly(game)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(
                                isReadyToReact(),
                                hasActiveAction(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                (game, subject) -> ActionCardHelpers.isActionDirectedAtControlledMinion(game, subject)
                                        && currentActionRequiresAnyDiscipline(game, Set.of("dom", "pre"))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Purity of the Beast} ({@code 101522}): +1 stealth Ⓓ enter combat with an ally
     * controlled by your prey; acting vampire gets +2 strength in that combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder purityOfTheBeast(String id) {
        BiPredicate<View, View> preyAlly = (actor, target) -> isAlly().test(actor.game(), target)
                && ActionCardHelpers.isControlledByPrey(actor, target);
        return ActionCardHelpers.actionCard(id, "Purity of the Beast", null, 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 2, "Purity of the Beast: +2 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(preyAlly))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(preyAlly)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Putrescent Sustenance} ({@code 102335}): Path of Death and the Soul, +1
     * stealth action; split into 4 modes ({@code [obl]}, {@code [tha]}, {@code [OBL]},
     * {@code [THA]}) so only the single discipline used is recorded ({@code [LSJ 20011204-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder putrescentSustenance(String id) {
        return CardBuilder.create(id)
                .name("Putrescent Sustenance")
                .type(CardTypes.ACTION)
                .path("Death and the Soul")
                .disciplines("obl tha")
                .gameAction(putrescentSustenanceMode("obl", false, 2))
                .gameAction(putrescentSustenanceMode("tha", false, 2))
                .gameAction(putrescentSustenanceMode("obl", true, 3))
                .gameAction(putrescentSustenanceMode("tha", true, 3));
    }

    private static GameActionDefinitionBuilder putrescentSustenanceMode(
            String discipline, boolean superior, int amount) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions
                                .resolvePutrescentSustenanceAction(game, action, amount)))
                .argument(StandardGameActions.allyInAnyAshHeapTargetArgument())
                .argument(StandardGameActions.putrescentBeneficiaryTargetArgument())
                .assignable(allOf(
                        superior ? vampireWithSuperior(discipline) : vampireWith(discipline),
                        hasPath("Death and the Soul")))
                .usable(allOf(isReadyAndUnlocked(), StandardGameActions.hasAllyInAnyAshHeap()))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static EntityChoiceArgument woundedAllyChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> ActionCardHelpers.isDamagedAlly(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }
}
