package net.vekn.vtes.effects;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 8C Group 6 (V5) crypt vampires ({@code 200015}–{@code 200891}).
 */
public final class VampireWave8CFactories {

    private VampireWave8CFactories() {
    }

    /**
     * Builds the unlock ability of {@code Alabástrom} ({@code 200039}): once during controller's
     * turn while Alabástrom is ready, unlock another ready Gargoyle controlled by controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alabastromUnlockGargoyle() {
        String actionId = "200039:unlock_gargoyle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alab\u00e1strom: Unlock Another Ready Gargoyle")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(al -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(al.id()))
                                .filter(v -> al.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> hasClan("Gargoyle").test(av.game(), v))
                                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && hasClan("Gargoyle").test(game, v)
                                && v.optionalBoolean(Attributes.LOCKED, false)))
                .evaluate((game, av) -> av.provider().ifPresent(al -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            target.set(Attributes.LOCKED, false);
                            al.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the combat hand-peek ability of {@code Alcoan} ({@code 200042}): in round 1 before
     * range against an ally or younger vampire, look at opposing controller's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alcoanPeekOpposingHand() {
        String actionId = "200042:peek_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alcoan: Look at Opposing Controller's Hand")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> !c.id().toString().equals(
                                        provider.optionalString("usedCombat:" + actionId).orElse(null)))
                                .filter(c -> {
                                    UUID oppId = c.opposingMinionId(provider.id());
                                    if (oppId == null || !game.hasView(oppId)) {
                                        return false;
                                    }
                                    View opp = game.getView(oppId);
                                    boolean validTarget = isAlly().test(game, opp)
                                            || (isVampire().test(game, opp)
                                                    && opp.integerValue(Attributes.CAPACITY, 0).value()
                                                            < provider.integerValue(Attributes.CAPACITY, 0).value());
                                    return validTarget && !game.view().player(opp.controllerId()).hand().isEmpty();
                                })
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(alcoan -> game.view().currentCombat()
                        .ifPresent(c -> {
                            UUID oppId = c.opposingMinionId(alcoan.id());
                            if (oppId != null && game.hasView(oppId)) {
                                List<CardView> oppHand = game.view().player(game.getView(oppId).controllerId()).hand();
                                if (!oppHand.isEmpty()) {
                                    game.view().set(Attributes.LAST_REVEALED_CARD, oppHand.getFirst().id());
                                }
                                alcoan.set("usedCombat:" + actionId, c.id().toString());
                            }
                        })));
    }

    /**
     * Builds the bleed-boost ability of {@code Anu Diptinatpa} ({@code 200119}): during any bleed
     * action (before resolution), Anu can burn 1 blood to give the acting minion +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder anuBleedBoost() {
        String actionId = "200119:bleed_boost";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anu Diptinatpa: Burn 1 Blood to Give Acting Minion +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> a.state() != ActionState.RESOLVED
                                        && a.state() != ActionState.IN_COMBAT)
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(anu -> game.view().currentAction()
                        .ifPresent(action -> {
                            StandardGameActions.payBlood(anu, 1);
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            anu.set("usedAction:" + actionId, action.id().toString());
                        })));
    }

    /**
     * Builds the post-hunt blood-redirect ability of {@code Azrael} ({@code 200156}): after Azrael
     * hunts, move 1 of the blood he gained to another vampire you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder azraelHuntRedirect() {
        return GameActionDefinitionBuilder.create("200156:hunt_redirect")
                .name("Azrael: Move 1 Hunt Blood to Another Controlled Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(az -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(az.id()))
                                .filter(v -> az.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.AZRAEL_HUNT_REDIRECT_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(az -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            az.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, (String) null);
                            StandardGameActions.payBlood(az, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                        })));
    }

    /**
     * Builds the innate press-to-end restriction of {@code Azrael} ({@code 200156}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder azraelNoPressToEnd() {
        return CombatEffectDefinition.builder("200156:no_end_press")
                .duration(CombatEffectDuration.COMBAT)
                .pressToEndForbidden(true);
    }

    /**
     * Builds the leave-ready trigger of {@code Bez Dunsirn} ({@code 200195}): after Bez leaves the
     * ready region, controller discards 2 cards at random.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition bezLeaveReadyDiscardTrigger() {
        return TriggerDefinitionBuilder.create("200195:leave_ready_discard")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(bez -> {
                    PlayerView ctrl = game.view().player(bez.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    for (int i = 0; i < 2; i++) {
                        List<CardView> hand = ctrl.hand();
                        if (hand.isEmpty()) {
                            break;
                        }
                        CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                        victim.moveTo(Region.ASH_HEAP);
                        ctrl.reconcile();
                    }
                }))
                .build();
    }

    /**
     * Builds the Gargoyle card cost discount of {@code Chalcedony} ({@code 200264}): cards
     * requiring a Gargoyle cost Chalcedony 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier chalcedonyGargoyleDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200264".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Gargoyle".equalsIgnoreCase(ctx.card().get(Card.CLAN))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the Ally/Retainer Necromancy/Giovanni cost discount of {@code Dr. Oliver Genet}
     * ({@code 200382}): allies and retainers requiring Necromancy or Giovanni cost Oliver 1 fewer
     * blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier oliverGenetDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200382".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if (type == null || (!type.contains("Ally") && !type.contains("Retainer"))) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean matchesNec = ctx.card().get(Disciplines.NECROMANCY) != null
                    && !ctx.card().get(Disciplines.NECROMANCY).isBlank();
            boolean matchesGio = "Giovanni".equalsIgnoreCase(ctx.card().get(Card.CLAN));
            if (!matchesNec && !matchesGio) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the enter-combat action of {@code Ghede} ({@code 200512}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ghedeRush() {
        return VampireAbilityFactories.enterCombatAction(
                "200512", "Ghede: Enter Combat with a Minion", 0, 0, (actor, cand) -> true);
    }

    /**
     * Builds the Serpentis combat blood discount of {@code Ghede} ({@code 200512}): combat cards
     * requiring Serpentis cost him 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier ghedeSerpentisCombatDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200512".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            boolean isCombat = type != null && type.contains("Combat");
            boolean requiresSer = ctx.card().get(Disciplines.SERPENTIS) != null
                    && !ctx.card().get(Disciplines.SERPENTIS).isBlank();
            return (isCombat && requiresSer)
                    ? CostModifier.CostDelta.blood(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the location-binding ability of {@code Grotesque} ({@code 200541}): choose a
     * controlled location not chosen for another Grotesque; checked on game-state check so
     * Grotesque is removed from the game if controller no longer controls that location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder grotesqueBindLocation() {
        return GameActionDefinitionBuilder.create("200541:bind_location")
                .name("Grotesque: Bind to Controlled Location")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(g -> {
                            List<UUID> claimed = av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> "200541".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> !v.id().equals(g.id()))
                                    .flatMap(v -> v.optionalId(Attributes.GROTESQUE_LOCATION).stream())
                                    .toList();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> g.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalCard()
                                            .map(Card::isLocation)
                                            .orElse(false))
                                    .filter(v -> !claimed.contains(v.id()))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalId(Attributes.GROTESQUE_LOCATION).isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(g -> {
                    UUID chosen = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (chosen != null && game.hasView(chosen)) {
                        g.set(Attributes.GROTESQUE_LOCATION, chosen);
                    } else {
                        g.burn(Region.REMOVED);
                        game.reconcile();
                    }
                }));
    }

    /**
     * Builds the bleed-boost ability of {@code Hillanvale} ({@code 200598}): during her bleed
     * action, burn 1 blood and discard a card requiring Melpominee for +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder hillanvaleDiscardMelForBleed() {
        String actionId = "200598:discard_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hillanvale: Burn 1 Blood and Discard [mel] Card for +1 Bleed")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(h -> av.game().view()
                                .player(h.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.MELPOMINEE) != null
                                                && !card.get(Disciplines.MELPOMINEE).isBlank())
                                        .orElse(false))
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
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.state() != ActionState.RESOLVED && a.state() != ActionState.IN_COMBAT)
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.MELPOMINEE) != null
                                                && !card.get(Disciplines.MELPOMINEE).isBlank())
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(h -> {
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                game.view().player(h.controllerId()).reconcile();
                            });
                    StandardGameActions.payBlood(h, 1);
                    game.view().currentAction().ifPresent(action -> {
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        h.set("usedAction:" + actionId, action.id().toString());
                    });
                }));
    }

    /**
     * Builds the once-per-round combat aggravated hand-strike ability of {@code Jean Lisle}
     * ({@code 200685}): burn 1 blood to make hand strikes aggravated for that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jeanLisleAggHand() {
        String actionId = "200685:agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jean Lisle: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .variableBloodCost((game, av) -> 1)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                || c.step() == CombatStep.DETERMINE_RANGE
                                                || c.step() == CombatStep.BEFORE_STRIKES
                                                || c.step() == CombatStep.CHOOSE_STRIKES
                                                || c.step() == CombatStep.RESOLVE_STRIKES)
                                        .filter(c -> !(c.id() + ":" + c.round()).equals(
                                                subject.optionalString("usedRound:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedRound:" + actionId, c.id() + ":" + c.round()))));
    }

    /**
     * Builds the torpor-steal action of {@code Josette} ({@code 200725}): Ⓓ action costing 2 blood
     * to take control of a vampire in torpor (stays in torpor).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder josetteStealTorporVampire() {
        return GameActionDefinitionBuilder.create("200725:steal_torpor")
                .name("Josette: Steal a Vampire in Torpor (2 Blood)")
                .action(ActionDefinition.builder("200725:steal_torpor")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 2));
                            action.targetMinion().ifPresent(target -> {
                                target.set(Attributes.CONTROLLER, action.actingPlayerId());
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && isVampire().test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    /**
     * Builds the burn-equipment-or-location action of {@code Karmenita Yoryari} ({@code 200756}):
     * Ⓓ action costing 1 blood to burn an equipment or a location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder karmenitaBurnEquipmentOrLocation() {
        return GameActionDefinitionBuilder.create("200756:burn_equip_loc")
                .name("Karmenita Yoryari: Burn an Equipment or Location (1 Blood)")
                .action(ActionDefinition.builder("200756:burn_equip_loc")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                            action.targetCard().ifPresent(target -> {
                                target.burn(Region.ASH_HEAP);
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> isEquipmentOrLocation(v))
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && isEquipmentOrLocation(v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    private static boolean isEquipmentOrLocation(View v) {
        return v.optionalCard()
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return (type != null && type.contains("Equipment")) || c.isLocation();
                })
                .orElse(false);
    }

    /**
     * Builds the draw-cards action of {@code La Viuda Blanca} ({@code 200801}): +1 stealth action
     * to draw up to 2 cards (discarding down afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder laViudaDrawTwoAction() {
        return GameActionDefinitionBuilder.create("200801:draw_cards")
                .name("La Viuda Blanca: Draw Up to 2 Cards (+1 Stealth)")
                .action(ActionDefinition.builder("200801:draw_cards")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(player -> {
                            int count = "1".equals(action.optionalString(Attributes.OPTION).orElse("2")) ? 1 : 2;
                            for (int i = 0; i < count && !player.library().isEmpty(); i++) {
                                CardView top = player.library().getFirst();
                                top.set(Attributes.INDEX, player.hand().size());
                                top.moveTo(Region.HAND);
                                player.reconcile();
                            }
                        })))
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("2", "Draw 2 cards"),
                                new ArgumentPromptSpec.OptionItem("1", "Draw 1 card")))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, s) -> s != null && !game.view().player(s.controllerId()).library().isEmpty()));
    }

    /**
     * Builds the unlock-phase blood-gain ability of {@code Lupo Giovanni} ({@code 200888}): if
     * Lupo is ready during controller's unlock phase, another ready Giovanni you control gains
     * 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lupoUnlockGiovanniBlood() {
        String actionId = "200888:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lupo Giovanni: Another Ready Controlled Giovanni Gains 1 Blood")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(lupo -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(lupo.id()))
                                .filter(v -> lupo.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> hasClan("Giovanni").test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && hasClan("Giovanni").test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(lupo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.gainBloodCapped(target, 1);
                            lupo.markUsedThisTurn(actionId);
                        })));
    }
}
