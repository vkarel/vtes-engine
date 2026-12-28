package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 6 Pr–Pu cards ({@code 101481}, {@code 101512},
 * {@code 101526}), plus resolution-time follow-up prompts for {@code Precision} ({@code 101474})
 * and {@code Psychophagia} ({@code 102302}).
 */
public final class ActionShard6StubHelpersPrToPu {

    private static final String PRECISION_BURN_BLOOD = "101474:burn_blood";
    private static final String PSYCHOPHAGIA_CHOOSE = "102302:choose_mode";

    private ActionShard6StubHelpersPrToPu() {
    }

    // =========================================================================
    // 1. 101474 Precision (Remediated: Card-Name Selection + Optional [CEL] Prompt)
    // =========================================================================

    /**
     * Builds {@code Precision} ({@code 101474}): {@code +1} stealth Ⓓ targeting prey; choose a
     * card by name at declaration (never exposing prey's private hand); on resolution prey discards
     * 1 copy of the named card if in hand (via {@code discardCardFromHandWithoutDraw}); at
     * {@code [CEL]}, if discarded and actor has blood, opens an optional follow-up prompt to burn
     * 1 blood and burn 1 of prey's pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder precision(String id) {
        return ActionCardHelpers.actionCard(id, "Precision", "cel", null, 0, 0, false, false)
                .gameAction(precisionPlayMode(false, vampireWith("cel")))
                .gameAction(precisionPlayMode(true, vampireWithSuperior("cel")))
                .providedGameAction(GameActionDefinitionBuilder.create(PRECISION_BURN_BLOOD)
                        .name("Precision: Burn 1 Blood to Burn 1 Prey Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to burn 1 of your prey's pool")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("BURN", "Burn 1 blood to burn 1 prey pool"),
                                        new ArgumentPromptSpec.OptionItem("DECLINE", "Do not burn blood")))
                                .build())
                        .evaluate((game, av) -> {
                            if ("BURN".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                View actor = av.optionalId(Attributes.ACTING_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .orElse(null);
                                PlayerView prey = game.view().player(av.controllerId()).prey();
                                if (actor != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1
                                        && prey != null && !prey.isOusted()) {
                                    StandardGameActions.payBlood(actor, 1);
                                    StandardGameActions.payPool(game, prey, 1);
                                }
                            }
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder precisionPlayMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView prey = action.actingPlayer().prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            String chosenName = action.optionalString(Attributes.OPTION).orElse("");
                            if (chosenName.isBlank()) {
                                return;
                            }
                            Optional<CardView> match = prey.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> chosenName.equalsIgnoreCase(card.name())
                                                    || chosenName.equals(card.id()))
                                            .orElse(false))
                                    .findFirst();
                            if (match.isPresent()) {
                                StandardGameActions.discardCardFromHandWithoutDraw(game, prey.id(), match.get().id());
                                game.view().appendCurrentActionLogDetail(
                                        "Prey discarded " + match.get().optionalCard().map(Card::name).orElse(chosenName));
                                View actor = action.actingMinion();
                                if (superior && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game,
                                            PRECISION_BURN_BLOOD,
                                            action.actingPlayerId(),
                                            action.actingPlayerId(),
                                            action.id(),
                                            Map.of(Attributes.ACTING_MINION, actor.id().toString()));
                                }
                            }
                        }))
                .evaluate((game, av) -> {
                    PlayerView prey = game.view().player(av.controllerId()).prey();
                    if (prey != null && !prey.isOusted()) {
                        av.set(Attributes.TARGET_PLAYER, prey.id());
                    }
                })
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a library card name to discard from your prey's hand")
                        .options(av -> av.game().cards().all().stream()
                                .filter(c -> !c.isCrypt())
                                .map(Card::name)
                                .filter(n -> n != null && !n.isBlank())
                                .distinct()
                                .sorted(Comparator.naturalOrder())
                                .map(name -> new ArgumentPromptSpec.OptionItem(name, name))
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, s) -> {
                            if (game == null || s == null) {
                                return false;
                            }
                            PlayerView prey = game.view().player(s.controllerId()).prey();
                            return prey != null && !prey.isOusted();
                        }))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 2. 101481 Pressing Flesh
    // =========================================================================

    /**
     * Builds {@code Pressing Flesh} ({@code 101481}): {@code +1} stealth undirected
     * {@code .allowsAshHeapTarget()} ({@code [LSJ 20010627]}); move a burned-from-play printed Ally
     * or Imbued ({@code [LSJ 20100325-2]}) from any ash heap into {@link Region#READY} under your
     * control (starting life + {@code [THN]} {@code +1}, can act this turn {@code [LSJ 20100204]});
     * becomes a Zombie Ally ({@code [LSJ 20100211]}), {@code -1} bleed, cannot gain life, and plays
     * cards requiring basic {@code [for]} as an Independent vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pressingFlesh(String id) {
        return CardBuilder.create(id)
                .name("Pressing Flesh")
                .type(CardTypes.ACTION)
                .disciplines("thn")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, -1, "Pressing Flesh (-1 bleed)"))
                .attributeEffect(Attributes.CANNOT_GAIN_LIFE, "true")
                .gameAction(pressingFleshMode(false, vampireWith("thn")))
                .gameAction(pressingFleshMode(true, vampireWithSuperior("thn")));
    }

    private static GameActionDefinitionBuilder pressingFleshMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .allowsAshHeapTarget()
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            View sourceCard = action.sourceCard().orElse(null);
                            if (sourceCard == null) {
                                return;
                            }
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isEligiblePressingFleshTarget(game, ctrl.id(), v))
                                    .ifPresent(corpse -> {
                                        Card card = corpse.optionalCard().orElse(null);
                                        if (card == null) {
                                            return;
                                        }
                                        int printedLife = CardCostCalculator.parsePrintedCost(card, Card.LIFE);
                                        int totalLife = Math.max(0, printedLife) + (superior ? 1 : 0);
                                        if (totalLife <= 0 && printedLife == 0) {
                                            // [LSJ 20100204]: X = 0 (at [THN], 0 + 1 = 1 life; at [thn], 0 life -> burns)
                                            totalLife = 0;
                                        }
                                        corpse.set(Attributes.CONTROLLER, ctrl.id());
                                        corpse.set(Attributes.LOCKED, false);
                                        corpse.set(Card.SUBTYPE, CardSubtypes.ZOMBIE);
                                        if (card.isImbued()) {
                                            corpse.set(Attributes.IMBUED_CONVERTED_TO_ALLY, true);
                                        }
                                        corpse.set(Attributes.LIFE, totalLife);
                                        corpse.set(Attributes.STARTING_LIFE, totalLife);
                                        corpse.set(Attributes.PLAY_AS_VAMPIRE_SECT, Sect.INDEPENDENT.name());
                                        corpse.moveTo(Region.READY);
                                        sourceCard.set(Attributes.CONTROLLER, ctrl.id());
                                        sourceCard.moveTo(Region.IN_PLAY);
                                        corpse.attachView(sourceCard);
                                        game.checkContest(corpse);
                                        game.checkContest(sourceCard);
                                        corpse.syncProvidedGameActions();
                                        sourceCard.syncProvidedGameActions();
                                        game.reconcile();
                                        game.view().fireTriggersNow(TriggerContext.of(
                                                TriggerType.CARD_ENTER_PLAY, corpse.id()));
                                        game.view().fireTriggersNow(TriggerContext.of(
                                                TriggerType.CARD_ENTER_PLAY, sourceCard.id()));
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a burned ally or imbued from any ash heap to raise as a Zombie")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.game().views()
                                .filter(v -> isEligiblePressingFleshTarget(av.game(), av.controllerId(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, s) -> game != null && s != null && game.views().anyMatch(
                                v -> isEligiblePressingFleshTarget(game, s.controllerId(), v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isEligiblePressingFleshTarget(Game game, UUID controllerId, View candidate) {
        if (game == null || controllerId == null || candidate == null) {
            return false;
        }
        if (candidate.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        if (!candidate.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)) {
            return false;
        }
        // [LSJ 20100325-2]: Only printed Allies or Imbued (not non-ally cards burned while representing an ally).
        boolean printedAllyOrImbued = candidate.optionalCard()
                .map(c -> c.isAlly() || c.isImbued())
                .orElse(false);
        return printedAllyOrImbued && !game.wouldSelfContest(controllerId, candidate);
    }

    // =========================================================================
    // 3. 102302 Psychophagia (Remediated: Full Hunt Pipeline + Resolution Choice)
    // =========================================================================

    /**
     * Builds {@code Psychophagia} ({@code 102302}): Hecata, {@code +1} stealth hunt action; remove
     * an ally in any ash heap from the game and choose at resolution to gain 3 blood OR gain 2
     * blood and unlock (using the full hunt pipeline so disease counters, hunt modifiers,
     * blood-gain prevention, and hunt triggers all apply).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psychophagia(String id) {
        return CardBuilder.create(id)
                .name("Psychophagia")
                .type(CardTypes.ACTION)
                .clan("Hecata")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    actor.markUsedThisTurn(id);
                                    Optional<View> allyOpt = action.targetCard()
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && c.optionalCard().map(Card::isAlly).orElse(false));
                                    if (allyOpt.isEmpty()) {
                                        return;
                                    }
                                    View ally = allyOpt.get();
                                    UUID ownerId = ally.optionalId(Attributes.OWNER).orElse(null);
                                    ally.moveTo(Region.REMOVED);
                                    if (ownerId != null) {
                                        game.view().player(ownerId).reconcile();
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, PSYCHOPHAGIA_CHOOSE, action.actingPlayerId(),
                                            action.actingPlayerId(), action.id());
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally card in any ash heap to remove from the game")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && v.optionalCard().map(Card::isAlly).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && subject != null
                                        && !subject.isUsedThisTurn(id)
                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && v.optionalCard().map(Card::isAlly).orElse(false))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(PSYCHOPHAGIA_CHOOSE)
                        .name("Psychophagia: Choose Blood Gain or Unlock")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to gain 3 blood or gain 2 blood and unlock")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("GAIN_3", "Gain 3 blood"),
                                        new ArgumentPromptSpec.OptionItem("GAIN_2_UNLOCK", "Gain 2 blood and unlock")))
                                .build())
                        .evaluate((game, av) -> {
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            if (parentId != null && game.hasView(parentId)) {
                                ActionView parent = game.getView(parentId, ActionView.class);
                                View actor = parent.actingMinion();
                                int huntBonus = Math.max(0, parent.huntAmount() - 1);
                                String mode = av.optionalString(Attributes.OPTION).orElse("GAIN_3");
                                if ("GAIN_2_UNLOCK".equalsIgnoreCase(mode)) {
                                    StandardMinionLifecycleActions.resolveHuntBloodGain(game, parent, 2 + huntBonus);
                                    actor.set(Attributes.LOCKED, false);
                                    game.view().appendCurrentActionLogDetail("unlocked via Psychophagia");
                                } else {
                                    StandardMinionLifecycleActions.resolveHuntBloodGain(game, parent, 3 + huntBonus);
                                }
                            }
                            resumeParentAction(game, parentId);
                        }));
    }

    // =========================================================================
    // 4. 101512 Public Enemy
    // =========================================================================

    /**
     * Builds {@code Public Enemy} ({@code 101512}): {@code +1} stealth dynamic-directed action
     * ({@code [LSJ 20090324]}) requiring a ready non-Anarch, non-Red-List vampire; marks a ready
     * non-titled non-Red-List minion as Red List if Infernal, Anarch, or having bled for
     * {@code >= 3} pool since acting Methuselah's last turn ({@code [LSJ 20020429]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder publicEnemy(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> {
            if (actor == null || v == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!v.isInPlay() || v.isAnyContested()
                    || !isReady().test(game, v)
                    || !isMinion().test(game, v)
                    || isTitled().test(game, v)
                    || isRedList().test(game, v)) {
                return false;
            }
            if (isInfernal().test(game, v) || hasSect(Sect.ANARCH).test(game, v)) {
                return true;
            }
            PlayerView ctrl = game.view().player(actor.controllerId());
            return hasBledFor3SinceLastTurn(ctrl, v.id());
        };
        return CardBuilder.create(id)
                .name("Public Enemy")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> targetFilter.test(actor, t))
                                            .ifPresent(target -> {
                                                target.set(Attributes.RED_LIST_REMOVED_OVERRIDE, (String) null);
                                                target.set(Card.RED_LIST, Boolean.TRUE.toString());
                                                target.syncProvidedGameActions();
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter)
                                .withDescription("Choose a ready non-titled Infernal, Anarch, or 3+ bleeder minion to mark Red List"))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), not(isRedList())))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean hasBledFor3SinceLastTurn(PlayerView ctrl, UUID minionId) {
        if (ctrl == null || minionId == null) {
            return false;
        }
        String raw = ctrl.optionalString(Attributes.BLED_FOR_3_SINCE_LAST_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String needle = minionId.toString();
        for (String tok : raw.split(",")) {
            if (needle.equals(tok.trim())) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // 5. 101526 Putrescent Servitude
    // =========================================================================

    /**
     * Builds {@code Putrescent Servitude} ({@code 101526}): 1 blood, {@code +1} stealth;
     * {@code [thn]} move a mortal or ghoul retainer you control to this vampire (ignoring
     * requirements {@code [TOM 19960226-1]}) OR attach to a mortal or ghoul ally you control
     * ({@code +1} life, plays cards requiring basic {@code [pot]} as a vampire per
     * {@code [ANK 20180111]}); {@code [THN]} as {@code [thn]} targeting any mortal or ghoul
     * retainer/ally (taking control if another Methuselah's, dynamic directed
     * {@code [LSJ 20090324]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder putrescentServitude(String id) {
        return CardBuilder.create(id)
                .name("Putrescent Servitude")
                .type(CardTypes.ACTION)
                .disciplines("thn")
                .bloodCost(1)
                .gameAction(putrescentServitudeMode(false, vampireWith("thn")))
                .gameAction(putrescentServitudeMode(true, vampireWithSuperior("thn")));
    }

    private static GameActionDefinitionBuilder putrescentServitudeMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        BiPredicate<View, View> targetFilter = (actor, v) -> isMortalOrGhoulTarget(actor, v, superior);
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed((game, action) -> superior && action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_CARD))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(t -> isMortalOrGhoulTarget(actor, t, superior))
                                    .ifPresent(target -> {
                                        boolean isRet = target.optionalCard()
                                                .map(c -> c.get(Card.TYPE) != null
                                                        && c.get(Card.TYPE).contains(CardTypes.RETAINER))
                                                .orElse(false);
                                        if (isRet) {
                                            // [TOM 19960226-1]: Requirements do not apply when moving/stealing in-play retainer.
                                            LibraryCardSupport.transferEquipmentOrRetainer(game, target, actor);
                                        } else {
                                            if (superior && !action.actingPlayerId().equals(target.controllerId())) {
                                                MinionActionResolvers.transferPermanentControl(
                                                        game, target, action.actingPlayer());
                                            }
                                            target.set(Attributes.LIFE, target.optionalInteger(Attributes.LIFE, 0) + 1);
                                            ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, action.actingPlayerId(), null);
                                        }
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description(superior
                                ? "Choose any mortal or ghoul retainer or ally"
                                : "Choose a mortal or ghoul retainer or ally you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.IN_PLAY)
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
                .usable(allOf(
                        readyWithBlood(1),
                        (game, s) -> game != null && s != null
                                && game.views().anyMatch(v -> targetFilter.test(s, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isMortalOrGhoulTarget(View actor, View target, boolean anyController) {
        if (actor == null || target == null || actor.game() == null
                || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        Game game = actor.game();
        if (!anyController && !actor.controllerId().equals(target.controllerId())) {
            return false;
        }
        boolean isRetainer = target.optionalCard()
                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER))
                .orElse(false);
        if (isRetainer) {
            // Cannot move retainer already attached to the same vampire
            if (target.attachedToId().map(actor.id()::equals).orElse(false)) {
                return false;
            }
            return hasMortalOrGhoulSubtype(target);
        }
        if (isAlly().test(game, target) && !isImbued().test(game, target) && isReady().test(game, target)) {
            return hasMortalOrGhoulSubtype(target)
                    || target.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        }
        return false;
    }

    private static boolean hasMortalOrGhoulSubtype(View v) {
        String dyn = v.optionalString(Card.SUBTYPE).orElse(null);
        if (dyn != null && !dyn.isBlank()) {
            for (String tok : dyn.split(",")) {
                String t = tok.trim();
                if (CardSubtypes.MORTAL.equalsIgnoreCase(t) || CardSubtypes.GHOUL.equalsIgnoreCase(t)) {
                    return true;
                }
            }
        }
        return v.optionalCard()
                .map(c -> c.hasSubtype(CardSubtypes.MORTAL) || c.hasSubtype(CardSubtypes.GHOUL))
                .orElse(false);
    }

    private static void resumeParentAction(Game game, UUID parentActionId) {
        if (parentActionId != null && game.hasView(parentActionId)) {
            View parent = game.getView(parentActionId);
            parent.set(Attributes.FOLLOWUP_DONE, true);
            game.queue().pushFirst(Events.resolveAction(parent.id()));
        }
        game.reconcile();
    }
}
