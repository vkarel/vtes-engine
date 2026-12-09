package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 16 Minion Action cards (52 cards across
 * {@code StandardCardsActionsPart1}, {@code Part2}, and {@code Part3}): bleed/block-restricted
 * actions, crypt/ash-heap recruitment and recursion, permanent/hand disruption, and persistent
 * minion/location attachments.
 */
public final class ActionWave16Factories {

    private static final String ACTION_TYPE = "Action";
    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String REACTION_TYPE = "Reaction";
    private static final String CHOIR_CARD_ID = "100345";

    private ActionWave16Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsActionsPart1 (17 cards)
    // =========================================================================

    /**
     * Builds {@code Black Hand Ritual} ({@code 100168}): +1 stealth, requires ready Black Hand
     * vampire; unlock a younger ready Black Hand vampire OR D burn any Gehenna card in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackHandRitual(String id) {
        BiPredicate<Game, View> bhVamp = allOf(isVampire(), isBlackHand());
        BiPredicate<View, View> youngerLockedBh = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v)
                && capacityOf(v) < capacityOf(actor);
        BiPredicate<Game, View> gehennaInPlay = (game, v) -> v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isGehenna).orElse(false);
        return CardBuilder.create(id)
                .name("Black Hand Ritual")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(actorScopedMinionArgument(youngerLockedBh))
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(youngerLockedBh))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .argument(inPlayCardArgument(gehennaInPlay))
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(gehennaInPlay))));
    }

    /**
     * Builds {@code Black Metamorphosis} ({@code 100169}): 2 blood, +1 stealth, max 1 per vampire;
     * {@code [obt]} attach for 1 limited additional strike each round; {@code [OBT]} also grants
     * 1 optional press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackMetamorphosis(String id) {
        return actionCard(id, "Black Metamorphosis", "obt", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":inf_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(combat::canGainLimitedAdditionalStrike)
                                .ifPresent(combat::addLimitedAdditionalStrike)))
                .combatEffect(CombatEffectDefinition.builder(id + ":sup_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .limitedAdditionalStrike(true)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(combat::canGainLimitedAdditionalStrike)
                                .ifPresent(combat::addLimitedAdditionalStrike)))
                .gameAction(attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), true))
                .gameAction(attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), true));
    }

    /**
     * Builds {@code Bloodwork} ({@code 100225}): requires ready Black Hand vampire; D bleed at +1
     * bleed (excess above 2 ignored); +1 stealth if target Methuselah controls a ready Sabbat
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodwork(String id) {
        return CardBuilder.create(id)
                .name("Bloodwork")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .baseStealth((game, action) -> {
                                    UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
                                    if (targetPid == null) {
                                        return 0;
                                    }
                                    boolean hasSabbat = game.views().anyMatch(v -> isVampire().test(game, v)
                                            && isReady().test(game, v)
                                            && hasSect(Sect.SABBAT).test(game, v)
                                            && targetPid.equals(v.controllerId()));
                                    return hasSabbat ? 1 : 0;
                                })
                                .resolveAction((game, action) -> {
                                    capBleedAmount(action, 2);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Brick Laying} ({@code 100253}): {@code [pot]} D lock an ally or younger
     * vampire; {@code [POT]} as above and inflict 1 damage on that minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brickLaying(String id) {
        BiPredicate<View, View> allyOrYounger = (actor, v) -> isReady().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v) && capacityOf(v) < capacityOf(actor)));
        return actionCard(id, "Brick Laying", "pot", null, 0, false, false)
                .gameAction(brickLayingAction(allyOrYounger, false))
                .gameAction(brickLayingAction(allyOrYounger, true));
    }

    private static GameActionDefinitionBuilder brickLayingAction(
            BiPredicate<View, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            target.set(Attributes.LOCKED, true);
                            if (superior) {
                                inflictDamage(game, target, 1);
                            }
                        })))
                .argument(actorScopedMinionArgument(targetFilter))
                .assignable(superior ? vampireWithSuperior("pot") : vampireWith("pot"))
                .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(targetFilter)));
    }

    /**
     * Builds {@code Cat Burglary} ({@code 100305}): +1 stealth; {@code [cel]} D bleed (excess
     * above 1 ignored); {@code [CEL]} D bleed any Methuselah (excess above 1 ignored).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder catBurglary(String id) {
        return actionCard(id, "Cat Burglary", "cel", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    capBleedAmount(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    capBleedAmount(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .argument(otherActivePlayerArgument())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Choir} ({@code 100345}): +1 stealth; {@code [mel]} put in play (burn during
     * controller's influence phase); {@code [MEL]} D prey burns 2 pool for each other copy of
     * Choir you control and burn all those copies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder choir(String id) {
        return actionCard(id, "Choir", "mel", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(MinionActionResolvers::putPlayedActionCardInPlay))
                        .assignable(vampireWith("mel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnChoirsForPreyPoolLoss(game, action, 2)))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":influence_burn")
                        .name("Choir: Burn in Influence Phase")
                        .onPhaseBegin(Phase.INFLUENCE)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Clan Impersonation} ({@code 100353}): 2 blood, +1 stealth; choose a clan and
     * attach to acting vampire (considered that clan instead of original); bearer can burn as an
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clanImpersonation(String id) {
        return actionCard(id, "Clan Impersonation", null, null, 2, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CLAN;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null) {
                            return current;
                        }
                        String override = host.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(a -> a.optionalString(Attributes.CLAN).orElse(null))
                                .filter(Objects::nonNull)
                                .findFirst()
                                .orElse(null);
                        return override != null
                                ? current.alter(override, "Clan Impersonation (" + override + ")")
                                : current;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    String clan = action.optionalString(Attributes.CLAN).orElse(null);
                                    action.sourceCard().ifPresent(card -> {
                                        if (clan != null) {
                                            card.set(Attributes.CLAN, clan);
                                        }
                                    });
                                    attachPlayedActionToActor(game, action);
                                }))
                        .argument(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                        .assignable(isVampire())
                        .usable(readyWithBlood(2)))
                .providedGameAction(burnAttachedSelfAction(id, "Clan Impersonation", 0));
    }

    /**
     * Builds {@code Clotho's Gift} ({@code 100365}): 1 blood, +1 stealth; {@code [obf]} draw 1
     * card from crypt; {@code [tem]} add 2 blood to younger uncontrolled vampire; {@code [TEM]}
     * attach locked to acting vampire (during minion phase, lock this card and burn 1 blood to
     * unlock bearer).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clothosGift(String id) {
        return actionCard(id, "Clotho's Gift", "tem obf", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    if (!ctrl.crypt().isEmpty()) {
                                        ctrl.crypt().getFirst().moveTo(Region.UNCONTROLLED);
                                        ctrl.reconcile();
                                    }
                                })))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> youngerUncontrolledIds(av.game(), av.subject().orElse(null), null))
                                .build())
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !youngerUncontrolledIds(game, s, null).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(card -> card.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Clotho's Gift: Lock & Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.MINION
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            av.subject().ifPresent(bearer -> {
                                StandardGameActions.payBlood(bearer, 1);
                                bearer.set(Attributes.LOCKED, false);
                            });
                        }));
    }

    /**
     * Builds {@code Command the Legion} ({@code 100384}): X blood; {@code [dom]} lock X-1 allies
     * or younger vampires; {@code [DOM]} up to one target may be same age or older.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder commandTheLegion(String id) {
        return CardBuilder.create(id)
                .name("Command the Legion")
                .type(ACTION_TYPE)
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(commandTheLegionAction(false))
                .gameAction(commandTheLegionAction(true));
    }

    private static GameActionDefinitionBuilder commandTheLegionAction(boolean superior) {
        BiPredicate<View, View> candidateFilter = (actor, v) -> isReady().test(actor.game(), v)
                && !v.id().equals(actor.id())
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v)
                                && (superior || capacityOf(v) < capacityOf(actor))));
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> {
                            List<UUID> targets = parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            int cost = targets.size() + 1;
                            action.actingMinion().ifPresent(a -> burnUpToBlood(a, cost));
                            for (UUID tid : targets) {
                                findView(game, tid).ifPresent(t -> t.set(Attributes.LOCKED, true));
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .entityTypes(EntityType.CARD)
                        .selections(1, 10)
                        .maxSelections(av -> av.subject()
                                .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0) - 1))
                                .orElse(1))
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> candidateFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .validator((av, chosen) -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null || chosen.size() + 1 > actor.optionalInteger(Attributes.BLOOD, 0)) {
                                return false;
                            }
                            if (!superior) {
                                return true;
                            }
                            long olderCount = chosen.stream()
                                    .map(tid -> findView(av.game(), tid).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(v -> isVampire().test(av.game(), v) && capacityOf(v) >= capacityOf(actor))
                                    .count();
                            return olderCount <= 1;
                        })
                        .build())
                .assignable(superior ? vampireWithSuperior("dom") : vampireWith("dom"))
                .usable(allOf(readyWithBlood(2), existsActorScopedView(candidateFilter)));
    }

    /**
     * Builds {@code Cryptic Mission} ({@code 100477}): +1 stealth; {@code [tha]} D burn 1 blood on
     * a vampire or inflict 1 unpreventable damage to an ally or retainer; {@code [THA]} as above
     * and acting vampire gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crypticMission(String id) {
        BiPredicate<Game, View> validTarget = (game, v) -> v.isInPlay() && !v.isContested()
                && ((isVampire().test(game, v) && isReady().test(game, v))
                        || (isAlly().test(game, v) && isReady().test(game, v))
                        || isRetainer(v));
        return actionCard(id, "Cryptic Mission", "tha", null, 0, false, false)
                .gameAction(crypticMissionAction(validTarget, false))
                .gameAction(crypticMissionAction(validTarget, true));
    }

    private static GameActionDefinitionBuilder crypticMissionAction(
            BiPredicate<Game, View> validTarget, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(target -> {
                                        if (isVampire().test(game, target)) {
                                            burnUpToBlood(target, 1);
                                        } else if (isRetainer(target)) {
                                            damageRetainer(game, target, 1);
                                        } else {
                                            inflictDamage(game, target, 1);
                                        }
                                    });
                            if (superior) {
                                action.actingMinion().ifPresent(a -> StandardGameActions.gainBloodCapped(a, 1));
                            }
                        }))
                .argument(inPlayCardArgument(validTarget))
                .assignable(superior ? vampireWithSuperior("tha") : vampireWith("tha"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(validTarget)));
    }

    /**
     * Builds {@code Cull the Herd} ({@code 100479}): 1 blood, +1 stealth; D look at another
     * Methuselah's hand, discard all ally and retainer cards from it, and acting vampire gains 1
     * blood per discarded card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cullTheHerd(String id) {
        return actionCard(id, "Cull the Herd", null, null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(target -> {
                                            int discarded = 0;
                                            for (CardView card : List.copyOf(target.hand())) {
                                                boolean allyOrRet = card.optionalCard()
                                                        .map(c -> c.isAlly() || RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                                                        .orElse(false);
                                                if (allyOrRet) {
                                                    card.moveTo(Region.ASH_HEAP);
                                                    discarded++;
                                                }
                                            }
                                            target.reconcile();
                                            if (discarded > 0) {
                                                int gained = discarded;
                                                action.actingMinion()
                                                        .ifPresent(a -> StandardGameActions.gainBloodCapped(a, gained));
                                            }
                                        })))
                        .argument(otherActivePlayerArgument())
                        .assignable(isVampire())
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Defender of the Haven} ({@code 100517}): Tremere / Tremere antitribu, 1 blood,
     * +1 stealth, max 1 per Gargoyle; attach to a Gargoyle with capacity > 4 for {@code +2}
     * intercept against directed actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder defenderOfTheHaven(String id) {
        BiPredicate<Game, View> bigGargoyle = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && hasClan("Gargoyle").test(game, v)
                && capacityOf(v) > 4
                && notHasAttachedCard(id).test(game, v);
        return CardBuilder.create(id)
                .name("Defender of the Haven")
                .type(ACTION_TYPE)
                .clan("Tremere / Tremere antitribu")
                .bloodCost(1)
                .attributeEffect(Attributes.INTERCEPT, 2, host -> host != null
                        && host.game().view().currentAction()
                                .filter(ActionView::isDirected)
                                .isPresent())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(garg -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            garg.attachView(card);
                                            action.actingPlayer().ifPresent(PlayerView::reconcile);
                                        }))))
                        .argument(inPlayMinionArgument(bigGargoyle))
                        .assignable(anyOf(vampireOfClan("Tremere"), vampireOfClan("Tremere antitribu")))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(bigGargoyle))));
    }

    /**
     * Builds {@code Despiral} ({@code 100530}): Ishtarri, 1 blood, +1 stealth; attach to acting
     * Ishtarri with 1 counter (+X bleed where X = counters); bearer may add a counter as a +1
     * stealth action costing X blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder despiral(String id) {
        return actionCard(id, "Despiral", null, "Ishtarri", 1, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null) {
                            return current;
                        }
                        int bonus = host.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                .sum();
                        if (bonus <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + bonus), "Despiral (+" + bonus + " bleed)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(card -> card.set(Attributes.BLOOD, 1));
                                }))
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Despiral: Add Counter")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> actor
                                        .attachedViews().stream()
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(card -> {
                                            int x = card.optionalInteger(Attributes.BLOOD, 0);
                                            if (actor.optionalInteger(Attributes.BLOOD, 0) >= x) {
                                                burnUpToBlood(actor, x);
                                                card.set(Attributes.BLOOD, x + 1);
                                            }
                                        }))))
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && subject.optionalInteger(Attributes.BLOOD, 0)
                                        >= provider.optionalInteger(Attributes.BLOOD, 0)));
    }

    /**
     * Builds {@code Disciple of Lazarus} ({@code 100552}): Harbinger of Skulls, +1 stealth; add 2
     * blood to a younger Harbinger of Skulls in uncontrolled region OR search crypt for a
     * Harbinger of Skulls and move them to uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder discipleOfLazarus(String id) {
        return actionCard(id, "Disciple of Lazarus", null, "Harbinger of Skulls", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> youngerUncontrolledIds(
                                        av.game(), av.subject().orElse(null), "Harbinger of Skulls"))
                                .build())
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !youngerUncontrolledIds(game, s, "Harbinger of Skulls").isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> {
                                            card.moveTo(Region.UNCONTROLLED);
                                            action.actingPlayer().ifPresent(PlayerView::reconcile);
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> cryptMatchingIds(av.game(), av.controllerId(),
                                        c -> "Harbinger of Skulls".equalsIgnoreCase(c.get(Card.CLAN))))
                                .build())
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !cryptMatchingIds(game, s.controllerId(),
                                        c -> "Harbinger of Skulls".equalsIgnoreCase(c.get(Card.CLAN))).isEmpty())));
    }

    /**
     * Builds {@code Edged Illusion} ({@code 100615}): 2 blood; {@code [chi]} D lock a ready minion
     * and inflict 1 unpreventable damage; {@code [CHI]} D choose any Methuselah and inflict 1
     * unpreventable damage on each ready minion they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder edgedIllusion(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        return actionCard(id, "Edged Illusion", "chi", null, 2, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    inflictDamage(game, target, 1);
                                })))
                        .argument(inPlayMinionArgument(readyMinion))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .ifPresent(pid -> game.views()
                                                .filter(v -> readyMinion.test(game, v) && pid.equals(v.controllerId()))
                                                .toList()
                                                .forEach(m -> inflictDamage(game, m, 1)))))
                        .argument(anyActivePlayerArgument())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(2)));
    }

    /**
     * Builds {@code Emergency Powers} ({@code 100635}): burn option, unique, +1 stealth, requires
     * ready Seraph; attach to acting Seraph for {@code +X} votes where X is the number of Gehenna
     * cards in play (burns if 0 Gehenna in play).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder emergencyPowers(String id) {
        return actionCard(id, "Emergency Powers", null, null, 0, true, true)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null || host.game() == null) {
                            return current;
                        }
                        int gehenna = countGehennaInPlay(host.game());
                        if (gehenna <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + gehenna),
                                "Emergency Powers (+" + gehenna + " votes)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (countGehennaInPlay(game) > 0) {
                                        attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Enticement} ({@code 100650}): {@code [ser]} D burn the Edge to burn 2 pool
     * from prey (your minions cannot bleed rest of turn); {@code [SER]} burn 3 pool from prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enticement(String id) {
        return actionCard(id, "Enticement", "ser", null, 0, false, false)
                .gameAction(enticementAction(2, vampireWith("ser")))
                .gameAction(enticementAction(3, vampireWithSuperior("ser")));
    }

    private static GameActionDefinitionBuilder enticementAction(int poolBurn, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                            if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                return;
                            }
                            game.view().clearEdge();
                            if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                StandardGameActions.payPool(game, ctrl.prey(), poolBurn);
                            }
                            game.views()
                                    .filter(v -> isMinion().test(game, v) && isReady().test(game, v)
                                            && ctrl.id().equals(v.controllerId()))
                                    .forEach(m -> m.markUsedThisTurn("bleed_action"));
                        })))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), hasTheEdge()));
    }

    // =========================================================================
    // Part 2: StandardCardsActionsPart2 (17 cards)
    // =========================================================================

    /**
     * Builds {@code Gear Up} ({@code 100813}): 1 blood, +1 stealth, requires Anarch; {@code [nec]}
     * unlock & move a card from ash heap to hand; {@code [pre]} unlock & +1 stealth until end of
     * turn; {@code [vic]} unlock & +1 strength until next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gearUp(String id) {
        return actionCard(id, "Gear Up", "nec pre vic", null, 1, false, false)
                .sect(Sect.ANARCH)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, 1, "Gear Up (+1 stealth)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Gear Up (+1 strength)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.HAND);
                                                action.actingPlayer().ifPresent(PlayerView::reconcile);
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).ashHeap().isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR));
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR));
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_expire")
                        .name("Gear Up [pre]: Expire at End of Turn")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Attributes.EFFECT_LEVEL_INFERIOR
                                        .equals(src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_expire")
                        .name("Gear Up [vic]: Expire at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .filter(src -> Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Harmony} ({@code 100888}): Daughter of Cacophony, +1 stealth; D prey burns 3
     * pool for each {@code Choir} you control and burn all those copies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder harmony(String id) {
        return actionCard(id, "Harmony", null, "Daughter of Cacophony", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnChoirsForPreyPoolLoss(game, action, 3)))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Haunt} ({@code 100893}): 1 blood, +1 stealth; {@code [nec]} attach to a
     * location you control (max 1 per location); {@code [NEC]} D burn a location that does not
     * require Giovanni.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haunt(String id) {
        BiPredicate<View, View> ownLoc = (actor, v) -> v.isInPlay() && !v.isContested()
                && isLocationPermanent().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        BiPredicate<Game, View> nonGiovanniLoc = (game, v) -> v.isInPlay() && !v.isContested()
                && isLocationPermanent().test(game, v)
                && !v.optionalCard().map(c -> "Giovanni".equalsIgnoreCase(c.get(Card.CLAN))).orElse(false);
        return actionCard(id, "Haunt", "nec", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(loc -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            loc.attachView(card);
                                            action.actingPlayer().ifPresent(PlayerView::reconcile);
                                        }))))
                        .argument(actorScopedCardArgument(ownLoc))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(ownLoc))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(inPlayCardArgument(nonGiovanniLoc))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(nonGiovanniLoc))));
    }

    /**
     * Builds {@code Heart of Darkness} ({@code 100902}): 2 blood; {@code [ser]} attach to acting
     * vampire (treats aggravated damage as normal; any minion can burn as D action); {@code [SER]}
     * also prevents 1 damage each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heartOfDarkness(String id) {
        return actionCard(id, "Heart of Darkness", "ser", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .treatAggravatedAsNormal(true)
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ser"), false))
                .gameAction(attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ser"), false))
                .providedGameAction(MinionActionResolvers.burnInPlayCardAction(id));
    }

    /**
     * Builds {@code Liberty Club Intrigue} ({@code 101101}): +1 stealth, requires ready titled
     * non-Anarch vampire; choose 1..2 ready Anarch vampires with capacity &le; 5 -> lock them with
     * {@code SKIP_NEXT_UNLOCK}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder libertyClubIntrigue(String id) {
        BiPredicate<Game, View> smallAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.ANARCH).test(game, v)
                && capacityOf(v) <= 5;
        return CardBuilder.create(id)
                .name("Liberty Club Intrigue")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    for (UUID tid : parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        findView(game, tid).ifPresent(v -> {
                                            v.set(Attributes.LOCKED, true);
                                            v.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                        });
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> smallAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(smallAnarch))));
    }

    /**
     * Builds {@code Marked Territory} ({@code 101170}): Gangrel antitribu, +2 stealth, max 1 per
     * vampire; attach to acting vampire and unlock; burn for {@code +2} intercept during an action
     * directed at controller or controller's card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder markedTerritory(String id) {
        return actionCard(id, "Marked Territory", null, "Gangrel antitribu", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireOfClan("Gangrel antitribu"))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Marked Territory: Burn for +2 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Marked Territory (+2 intercept)")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .filter(a -> a.effectiveTargetPlayerId()
                                                .map(subject.controllerId()::equals)
                                                .orElse(false))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Martial Ritus} ({@code 101173}): 1 blood, +1 stealth, requires ready Sabbat
     * vampire; attach to a younger Sabbat vampire ({@code +1} strength) and unlock acting vampire;
     * burn during controller's next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder martialRitus(String id) {
        BiPredicate<View, View> youngerSabbat = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v)
                && capacityOf(v) < capacityOf(actor);
        return actionCard(id, "Martial Ritus", null, null, 1, false, false)
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.targetMinion().ifPresent(target -> action.sourceCard().ifPresent(card -> {
                                        card.moveTo(Region.IN_PLAY);
                                        target.attachView(card);
                                        action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    }));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .argument(actorScopedMinionArgument(youngerSabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(youngerSabbat))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Martial Ritus: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Memory's Fading Glimpse} ({@code 101200}): 3 blood; {@code [obf]} D move an
     * uncontrolled minion from prey's uncontrolled region to bottom of crypt and move all its
     * blood to prey's pool; {@code [OBF]} move 1 of its blood to acting vampire instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder memorysFadingGlimpse(String id) {
        return actionCard(id, "Memory's Fading Glimpse", "obf", null, 3, false, false)
                .gameAction(memorysFadingAction(false))
                .gameAction(memorysFadingAction(true));
    }

    private static GameActionDefinitionBuilder memorysFadingAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(unc -> {
                                    PlayerView prey = action.actingPlayer().map(PlayerView::prey).orElse(null);
                                    int blood = unc.optionalInteger(Attributes.BLOOD, 0);
                                    unc.set(Attributes.BLOOD, 0);
                                    int toPrey = blood;
                                    if (superior && blood > 0) {
                                        action.actingMinion().ifPresent(a -> StandardGameActions.gainBloodCapped(a, 1));
                                        toPrey = blood - 1;
                                    }
                                    if (prey != null) {
                                        gainPool(prey, toPrey);
                                        unc.set(Attributes.INDEX, prey.crypt().size());
                                        unc.moveTo(Region.CRYPT);
                                        prey.reconcile();
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> preyUncontrolledIds(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("obf") : vampireWith("obf"))
                .usable(allOf(readyWithBlood(3),
                        (game, s) -> !preyUncontrolledIds(game, s.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Mesu Bedshet} ({@code 101206}): Ministry, 1 blood, +1 stealth; reveal top card
     * of crypt; if Ministry, move to uncontrolled and add 2 blood if younger; else shuffle crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mesuBedshet(String id) {
        return actionCard(id, "Mesu Bedshet", null, "Ministry", 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView top = ctrl.crypt().getFirst();
                                    boolean isMinistry = top.optionalCard()
                                            .map(c -> "Ministry".equalsIgnoreCase(c.get(Card.CLAN)))
                                            .orElse(false);
                                    if (isMinistry) {
                                        top.moveTo(Region.UNCONTROLLED);
                                        int actorCap = action.actingMinion().map(ActionWave16Factories::capacityOf).orElse(0);
                                        if (capacityOf(top) < actorCap) {
                                            top.set(Attributes.BLOOD, top.optionalInteger(Attributes.BLOOD, 0) + 2);
                                        }
                                        ctrl.reconcile();
                                    } else {
                                        ctrl.shuffle(ctrl.crypt());
                                    }
                                })))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty())));
    }

    /**
     * Builds {@code New Moon Sigil} ({@code 101281}): 2 blood, burn option, +1 stealth, max 1 per
     * vampire; {@code [spi]} attach to a vampire you control for 1 optional maneuver each combat;
     * {@code [SPI]} also allows burning 2 blood for +1 stealth during an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder newMoonSigil(String id) {
        BiPredicate<View, View> ownVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        return actionCard(id, "New Moon Sigil", "spi", null, 2, false, true)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(attachToTargetWithLevelAction(ownVamp, 1, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("spi")))
                .gameAction(attachToTargetWithLevelAction(ownVamp, 1, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("spi")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("New Moon Sigil: Burn 2 Blood for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.STEALTH, 1, "New Moon Sigil (+1 stealth)")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2))));
    }

    /**
     * Builds {@code Of Noble Blood} ({@code 101315}): 1 blood, +1 stealth, requires ready
     * Primogen, Title; attach to a non-titled non-Caitiff Camarilla vampire with capacity > 5 to
     * represent Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ofNobleBlood(String id) {
        BiPredicate<Game, View> targetVamp = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && isNonTitled().test(game, v)
                && !hasClan("Caitiff").test(game, v)
                && capacityOf(v) > 5;
        return actionCard(id, "Of Noble Blood", null, null, 1, false, false)
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            v.attachView(card);
                                            action.actingPlayer().ifPresent(PlayerView::reconcile);
                                        }))))
                        .argument(inPlayMinionArgument(targetVamp))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(targetVamp))));
    }

    /**
     * Builds {@code Possession} ({@code 101423}): 2 blood; {@code [nec]} move a vampire from your
     * ash heap to uncontrolled region; {@code [NEC]} move a vampire from your ash heap to ready
     * region with 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder possession(String id) {
        return actionCard(id, "Possession", "nec", null, 2, false, false)
                .gameAction(possessionAction(false))
                .gameAction(possessionAction(true));
    }

    private static GameActionDefinitionBuilder possessionAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(vamp -> {
                                    vamp.set(Attributes.LOCKED, false);
                                    if (superior) {
                                        vamp.set(Attributes.BLOOD, 1);
                                        vamp.moveTo(Region.READY);
                                        game.checkContest(vamp);
                                    } else {
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.moveTo(Region.UNCONTROLLED);
                                    }
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(readyWithBlood(2),
                        (game, s) -> !ashHeapVampireIds(game, s.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Precognizant Mobility} ({@code 101476}): 1 blood, +1 stealth; {@code [aus]}
     * unlock a younger vampire or ally; {@code [AUS]} unlock any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder precognizantMobility(String id) {
        BiPredicate<View, View> lockedYoungerOrAlly = (actor, v) -> isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v) && capacityOf(v) < capacityOf(actor)));
        BiPredicate<Game, View> anyLockedVamp = allOf(isVampire(), isReady(), isLocked());
        return actionCard(id, "Precognizant Mobility", "aus", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(actorScopedMinionArgument(lockedYoungerOrAlly))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(lockedYoungerOrAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(inPlayMinionArgument(anyLockedVamp))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(anyLockedVamp))));
    }

    /**
     * Builds {@code Priority Shift} ({@code 101488}): +1 stealth, requires ready titled non-Red
     * List vampire; choose a Red List minion -> no longer Red List.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder priorityShift(String id) {
        BiPredicate<Game, View> redListMinion = allOf(isMinion(), isReady(), isRedList());
        return CardBuilder.create(id)
                .name("Priority Shift")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Card.RED_LIST, Boolean.FALSE.toString()))))
                        .argument(inPlayMinionArgument(redListMinion))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(redListMinion))));
    }

    /**
     * Builds {@code Rampage} ({@code 101539}): {@code [pot]} D burn any location (if you control
     * it, +1 stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rampage(String id) {
        BiPredicate<Game, View> anyLocation = (game, v) -> v.isInPlay()
                && !v.isContested()
                && isLocationPermanent().test(game, v);
        return actionCard(id, "Rampage", "pot", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .baseStealth((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .filter(loc -> action.actingPlayerId().equals(loc.controllerId()))
                                        .isPresent() ? 1 : 0)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(inPlayCardArgument(anyLocation))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(anyLocation))));
    }

    /**
     * Builds {@code Recruiting Party} ({@code 101568}): Ventrue antitribu; each Ventrue antitribu
     * in your uncontrolled region gains 1 blood from the bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recruitingParty(String id) {
        return actionCard(id, "Recruiting Party", null, "Ventrue antitribu", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> ctrl
                                        .uncontrolled().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Ventrue antitribu".equalsIgnoreCase(card.get(Card.CLAN)))
                                                .orElse(false))
                                        .forEach(c -> c.set(Attributes.BLOOD, c.optionalInteger(Attributes.BLOOD, 0) + 1)))))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Recruitment Exercise} ({@code 101570}): +1 stealth, requires Black Hand
     * vampire; move top card from crypt to uncontrolled; add 1 blood if it is a Black Hand
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recruitmentExercise(String id) {
        return CardBuilder.create(id)
                .name("Recruitment Exercise")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView top = ctrl.crypt().getFirst();
                                    top.moveTo(Region.UNCONTROLLED);
                                    if (isBlackHand().test(game, top)) {
                                        top.set(Attributes.BLOOD, top.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                    ctrl.reconcile();
                                })))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty())));
    }

    // =========================================================================
    // Part 3: StandardCardsActionsPart3 (18 cards)
    // =========================================================================

    /**
     * Builds {@code The Embrace} ({@code 100633}): 2 blood, +1 stealth, requires non-sterile
     * vampire; enters play as a 1-capacity non-unique vampire of same clan and sect as acting
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEmbrace(String id) {
        return CardBuilder.create(id)
                .name("The Embrace")
                .type(ACTION_TYPE)
                .capacity(1)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String clan = actor.get(Card.CLAN);
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, sect.name());
                                    if (clan != null && !clan.isBlank()) {
                                        card.set(Attributes.CLAN, clan);
                                    }
                                    card.moveTo(Region.READY);
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code The Haunting} ({@code 100894}): max 1 per minion; {@code [dem]} D attach to a
     * minion (burns 1 blood/life during their unlock phase; any minion can burn as an action);
     * {@code [DEM]} +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theHaunting(String id) {
        BiPredicate<Game, View> targetMinion = allOf(isMinion(), isReady(), notHasAttachedCard(id));
        return actionCard(id, "The Haunting", "dem", null, 0, false, false)
                .gameAction(theHauntingAction(targetMinion, 0, vampireWith("dem")))
                .gameAction(theHauntingAction(targetMinion, 1, vampireWithSuperior("dem")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("The Haunting: Burn 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable(allOf(
                                net.vekn.vtes.cards.CardRequirements.isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject != null
                                && provider.attachedToId()
                                        .flatMap(hid -> findView(game, hid))
                                        .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            src.attachedToId()
                                    .flatMap(hid -> findView(game, hid))
                                    .ifPresent(host -> {
                                        if (isAlly().test(game, host)) {
                                            inflictDamage(game, host, 1);
                                        } else {
                                            burnUpToBlood(host, 1);
                                        }
                                    });
                            game.reconcile();
                        })))
                .providedGameAction(MinionActionResolvers.burnInPlayCardAction(id));
    }

    private static GameActionDefinitionBuilder theHauntingAction(
            BiPredicate<Game, View> targetMinion, int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> action
                                .sourceCard().ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                }))))
                .argument(inPlayMinionArgument(targetMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetMinion)));
    }

    /**
     * Builds {@code Restructure} ({@code 101615}): 1 blood; {@code [dem]} D attach to an ally
     * (does not unlock as normal; controller can burn 1 pool during unlock to unlock);
     * {@code [DEM]} D steal an ally controlled by another Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder restructure(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isAlly(), isReady());
        BiPredicate<View, View> oppAlly = (actor, v) -> isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return actionCard(id, "Restructure", "dem", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                                    ally.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    action.sourceCard().ifPresent(card -> {
                                        card.moveTo(Region.IN_PLAY);
                                        ally.attachView(card);
                                        action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    });
                                })))
                        .argument(inPlayMinionArgument(readyAlly))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(readyAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> action
                                        .targetMinion()
                                        .ifPresent(ally -> MinionActionResolvers.transferAllyControl(game, ally, ctrl)))))
                        .argument(actorScopedMinionArgument(oppAlly))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(oppAlly))));
    }

    /**
     * Builds {@code Rumble} ({@code 101661}): requires Sabbat vampire; D enter combat with a ready
     * minion controlled by another Methuselah (+1 hand size during combat; burn 1 pool if acting
     * vampire is not ready at end of combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rumble(String id) {
        BiPredicate<View, View> otherMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return CardBuilder.create(id)
                .name("Rumble")
                .type(ACTION_TYPE)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            PlayerView p = game.view().player(s.controllerId());
                            p.set(Attributes.HAND_SIZE, p.optionalInteger(Attributes.HAND_SIZE, 7) + 1);
                        }))
                        .onCombatEnd((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            PlayerView p = game.view().player(s.controllerId());
                            p.set(Attributes.HAND_SIZE, Math.max(0, p.optionalInteger(Attributes.HAND_SIZE, 7) - 1));
                            boolean notReady = !isReady().test(game, s) || combat.pendingRegionChange(s.id()).isPresent();
                            if (notReady) {
                                StandardGameActions.payPool(game, p, 1);
                            }
                        })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":combat"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(actorScopedMinionArgument(otherMinion))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(otherMinion))));
    }

    /**
     * Builds {@code Scrounging} ({@code 101700}): +1 stealth; look at top 3 cards of library, move
     * up to 2 to hand, shuffle library afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scrounging(String id) {
        return CardBuilder.create(id)
                .name("Scrounging")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    for (UUID cid : parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                        findView(game, cid)
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                        && ctrl.id().equals(c.controllerId()))
                                                .ifPresent(c -> c.moveTo(Region.HAND));
                                    }
                                    ctrl.reconcile();
                                    ctrl.shuffle(ctrl.library());
                                })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().player(s.controllerId()).library().isEmpty())));
    }

    /**
     * Builds {@code Shadow of the Beast} ({@code 101740}): 1 blood, max 1 per vampire;
     * {@code [pro]} attach for 1 optional maneuver each combat; {@code [PRO]} also grants 1
     * optional press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowOfTheBeast(String id) {
        return actionCard(id, "Shadow of the Beast", "pro", null, 1, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(attachSelfWithLevelAction(id, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("pro"), true))
                .gameAction(attachSelfWithLevelAction(id, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("pro"), true));
    }

    /**
     * Builds {@code Shadow Twin} ({@code 101746}): +1 stealth; {@code [obt]} D inflict 1
     * unpreventable damage on any minion or retainer; {@code [OBT]} as above and attach to target
     * minion ({@code -1} stealth, burns during controller's unlock phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowTwin(String id) {
        BiPredicate<Game, View> targetFilter = (game, v) -> v.isInPlay() && !v.isContested()
                && ((isMinion().test(game, v) && isReady().test(game, v)) || isRetainer(v));
        return actionCard(id, "Shadow Twin", "obt", null, 0, false, false)
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(shadowTwinAction(targetFilter, false))
                .gameAction(shadowTwinAction(targetFilter, true))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Shadow Twin: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static GameActionDefinitionBuilder shadowTwinAction(
            BiPredicate<Game, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(target -> {
                                    if (isRetainer(target)) {
                                        damageRetainer(game, target, 1);
                                    } else {
                                        inflictDamage(game, target, 1);
                                        if (superior) {
                                            action.sourceCard().ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                target.attachView(card);
                                                action.actingPlayer().ifPresent(PlayerView::reconcile);
                                            });
                                        }
                                    }
                                })))
                .argument(inPlayCardArgument(targetFilter))
                .assignable(superior ? vampireWithSuperior("obt") : vampireWith("obt"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetFilter)));
    }

    /**
     * Builds {@code Sheepdog} ({@code 101762}): acting vampire gains 4 blood, attach to acting
     * vampire with {@code SKIP_NEXT_UNLOCK}; burns during controller's unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sheepdog(String id) {
        return CardBuilder.create(id)
                .name("Sheepdog")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> {
                                        StandardGameActions.gainBloodCapped(actor, 4);
                                        actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Sheepdog: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Sires Command, Childer Inherit} ({@code 101787}): +1 stealth, requires ready
     * Laibon; move 1 blood from bank to any other ready Laibon, OR (if Magaji) D lock two ready
     * Laibon of the same clan and same controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder siresCommandChilderInherit(String id) {
        BiPredicate<View, View> otherLaibon = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v);
        BiPredicate<Game, View> readyLaibon = allOf(isVampire(), isReady(), hasSect(Sect.LAIBON));
        return CardBuilder.create(id)
                .name("Sires Command, Childer Inherit")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .argument(actorScopedMinionArgument(otherLaibon))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(otherLaibon))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    for (UUID tid : parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        findView(game, tid).ifPresent(v -> v.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(2, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyLaibon.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .validator((av, chosen) -> {
                                    if (chosen.size() != 2) {
                                        return false;
                                    }
                                    View a = findView(av.game(), chosen.get(0)).orElse(null);
                                    View b = findView(av.game(), chosen.get(1)).orElse(null);
                                    if (a == null || b == null) {
                                        return false;
                                    }
                                    String clanA = a.get(Card.CLAN);
                                    String clanB = b.get(Card.CLAN);
                                    return Objects.equals(a.controllerId(), b.controllerId())
                                            && clanA != null && clanA.equalsIgnoreCase(clanB);
                                })
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWithTitle(Title.MAGAJI)))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Sleight of Hand} ({@code 101806}): 1 blood; {@code [chi]} D discard all
     * equipment cards from another Methuselah's hand; {@code [CHI]} as above and equip one of the
     * discarded non-location equipment cards onto acting vampire (ignore requirements & cost).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sleightOfHand(String id) {
        return actionCard(id, "Sleight of Hand", "chi", null, 1, false, false)
                .gameAction(sleightOfHandAction(false))
                .gameAction(sleightOfHandAction(true));
    }

    private static GameActionDefinitionBuilder sleightOfHandAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                .map(pid -> game.view().player(pid))
                                .ifPresent(target -> {
                                    CardView stolen = null;
                                    for (CardView card : List.copyOf(target.hand())) {
                                        boolean isEq = card.optionalCard()
                                                .map(c -> EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false);
                                        if (isEq) {
                                            boolean nonLoc = card.optionalCard()
                                                    .map(c -> !Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                    .orElse(false);
                                            if (superior && stolen == null && nonLoc) {
                                                stolen = card;
                                            } else {
                                                card.moveTo(Region.ASH_HEAP);
                                            }
                                        }
                                    }
                                    if (stolen != null) {
                                        CardView toEquip = stolen;
                                        action.actingMinion().ifPresent(actor -> {
                                            toEquip.set(Attributes.CONTROLLER, actor.controllerId());
                                            toEquip.moveTo(Region.IN_PLAY);
                                            actor.attachView(toEquip);
                                            game.checkContest(toEquip);
                                        });
                                        action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    }
                                    target.reconcile();
                                })))
                .argument(otherActivePlayerArgument())
                .assignable(superior ? vampireWithSuperior("chi") : vampireWith("chi"))
                .usable(readyWithBlood(1));
    }

    /**
     * Builds {@code Soul Scan} ({@code 101835}): 1 blood, +1 stealth; {@code [aus]} search crypt
     * for younger vampire without Obfuscate and move to uncontrolled; {@code [AUS]} up to basic
     * Obfuscate allowed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulScan(String id) {
        return actionCard(id, "Soul Scan", "aus", null, 1, false, false)
                .gameAction(soulScanAction(false))
                .gameAction(soulScanAction(true));
    }

    private static GameActionDefinitionBuilder soulScanAction(boolean superior) {
        BiPredicate<View, Card> cryptFilter = (actor, c) -> {
            if (!c.isVampire()) {
                return false;
            }
            int cap = parseCardInt(c, Card.CAPACITY);
            if (cap >= capacityOf(actor)) {
                return false;
            }
            String obf = c.get(Disciplines.OBFUSCATE);
            if (!superior) {
                return obf == null;
            }
            return obf == null || !DisciplineLevel.SUPERIOR.name().equalsIgnoreCase(obf);
        };
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(card -> {
                                    card.moveTo(Region.UNCONTROLLED);
                                    action.actingPlayer().ifPresent(p -> {
                                        p.reconcile();
                                        p.shuffle(p.crypt());
                                    });
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return cryptMatchingIds(av.game(), av.controllerId(), c -> cryptFilter.test(actor, c));
                        })
                        .build())
                .assignable(superior ? vampireWithSuperior("aus") : vampireWith("aus"))
                .usable(allOf(readyWithBlood(1), (game, s) ->
                        !cryptMatchingIds(game, s.controllerId(), c -> cryptFilter.test(s, c)).isEmpty()));
    }

    /**
     * Builds {@code Speed of Thought} ({@code 101844}): 1 blood; {@code [cel]} D bleed (excess
     * above 1 ignored; minions without {@code [cel]} cannot block); {@code [CEL]} minions without
     * {@code [CEL]} cannot block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder speedOfThought(String id) {
        String infEffId = id + ":inf_block";
        String supEffId = id + ":sup_block";
        return actionCard(id, "Speed of Thought", "cel", null, 1, false, false)
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(infEffId)
                        .forbidsBlock((game, action, eff, cand) -> !hasDiscipline("cel").test(game, cand))
                        .build())
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(supEffId)
                        .forbidsBlock((game, action, eff, cand) -> !hasSuperiorDiscipline("cel").test(game, cand))
                        .build())
                .gameAction(speedOfThoughtAction(infEffId, false))
                .gameAction(speedOfThoughtAction(supEffId, true));
    }

    private static GameActionDefinitionBuilder speedOfThoughtAction(String effDefId, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .bleed()
                        .directed(true)
                        .baseStealth((game, action) -> {
                            attachActionModifierOnce(game, action, effDefId);
                            return 0;
                        })
                        .resolveAction((game, action) -> {
                            capBleedAmount(action, 1);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .assignable(superior ? vampireWithSuperior("cel") : vampireWith("cel"))
                .usable(readyWithBlood(1));
    }

    /**
     * Builds {@code Summon Soul} ({@code 101898}): +1 stealth; {@code [nec]} acting vampire gains
     * 2 blood; {@code [NEC]} remove this card from game and shuffle 1..2 library cards from your
     * ash heap into your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonSoul(String id) {
        return actionCard(id, "Summon Soul", "nec", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> StandardGameActions.gainBloodCapped(a, 2))))
                        .assignable(vampireWith("nec"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.moveTo(Region.REMOVED));
                                    action.actingPlayer().ifPresent(ctrl -> {
                                        for (UUID cid : parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                            findView(game, cid)
                                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                            && ctrl.id().equals(c.controllerId()))
                                                    .ifPresent(c -> c.moveTo(Region.LIBRARY));
                                        }
                                        ctrl.reconcile();
                                        ctrl.shuffle(ctrl.library());
                                    });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !ashHeapLibraryCardIds(game, s.controllerId()).isEmpty())));
    }

    /**
     * Builds {@code Summon the Serpent} ({@code 101901}): Ministry, 2 blood, +1 stealth; search
     * crypt for a vampire with Serpentis and move them to uncontrolled region with 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonTheSerpent(String id) {
        return actionCard(id, "Summon the Serpent", null, "Ministry", 2, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> {
                                            card.moveTo(Region.UNCONTROLLED);
                                            card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + 1);
                                            action.actingPlayer().ifPresent(p -> {
                                                p.reconcile();
                                                p.shuffle(p.crypt());
                                            });
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> cryptMatchingIds(av.game(), av.controllerId(),
                                        c -> c.isVampire() && c.get(Disciplines.SERPENTIS) != null))
                                .build())
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !cryptMatchingIds(game, s.controllerId(),
                                        c -> c.isVampire() && c.get(Disciplines.SERPENTIS) != null).isEmpty())));
    }

    /**
     * Builds {@code Suspension of Disbelief} ({@code 101911}): {@code [chi]} D bleed +1 bleed;
     * {@code [CHI]} as above and reaction cards played during this action cost 1 additional blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder suspensionOfDisbelief(String id) {
        String surchargeId = id + ":surcharge";
        return actionCard(id, "Suspension of Disbelief", "chi", null, 0, false, false)
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(surchargeId)
                        .costModifier(ctx -> {
                            if (ctx != null && ctx.card() != null
                                    && REACTION_TYPE.equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                                return CostModifier.CostDelta.blood(1);
                            }
                            return CostModifier.CostDelta.ZERO;
                        })
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("chi"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .baseStealth((game, action) -> {
                                    attachActionModifierOnce(game, action, surchargeId);
                                    return 0;
                                })
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Vaticination} ({@code 102093}): True Brujah, burn option, +3 stealth; D choose
     * any card from any Methuselah's hand and discard it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vaticination(String id) {
        return actionCard(id, "Vaticination", null, "True Brujah", 0, false, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> {
                                            UUID ownerId = card.controllerId();
                                            card.moveTo(Region.ASH_HEAP);
                                            game.view().player(ownerId).reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .flatMap(p -> p.hand().stream())
                                        .filter(c -> av.providerId().map(pid -> !pid.equals(c.id())).orElse(true))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan("True Brujah"))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> game.view().players().stream()
                                .filter(p -> !p.isOusted())
                                .anyMatch(p -> !p.hand().isEmpty()))));
    }

    /**
     * Builds {@code Well-Marked} ({@code 102172}): 1 blood, +1 stealth, requires Laibon, max 1 per
     * minion; attach to acting Laibon (if capacity &ge; 5, unlock); once each combat prevent 1
     * non-aggravated strike damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wellMarked(String id) {
        return actionCard(id, "Well-Marked", null, null, 1, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> {
                                        if (capacityOf(actor) >= 5) {
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                    });
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Wise Spider} ({@code 102187}): Akunanse, 1 blood, +1 stealth, max 1 per
     * vampire; attach to acting Akunanse, unlock at end of turn, and grant {@code +1} hand size
     * while ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wiseSpider(String id) {
        return actionCard(id, "Wise Spider", null, "Akunanse", 1, false, false)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.UNLOCK_AT_END_OF_TURN, true));
                                }))
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder actionCard(
            String id, String name, String disciplines, String clan, int bloodCost,
            boolean unique, boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(ACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (unique) {
            b.unique();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    private static GameActionDefinitionBuilder attachSelfWithLevelAction(
            String cardId, int stealth, int bloodCost, String level,
            BiPredicate<Game, View> assignable, boolean maxOne) {
        BiPredicate<Game, View> base = bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked();
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            action.sourceCard().ifPresent(c -> c.setEffectLevel(level));
                            attachPlayedActionToActor(game, action);
                        }))
                .assignable(assignable)
                .usable(maxOne ? allOf(base, notHasAttachedCard(cardId)) : base);
    }

    private static GameActionDefinitionBuilder attachToTargetWithLevelAction(
            BiPredicate<View, View> targetFilter, int stealth, int bloodCost, String level,
            BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> base = bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked();
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> action
                                .sourceCard().ifPresent(card -> {
                                    card.setEffectLevel(level);
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                }))))
                .argument(actorScopedMinionArgument(targetFilter))
                .assignable(assignable)
                .usable(allOf(base, existsActorScopedView(targetFilter)));
    }

    private static void attachPlayedActionToActor(Game game, ActionView action) {
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = actorOpt.get();
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
    }

    private static GameActionDefinitionBuilder burnAttachedSelfAction(String cardId, String cardName, int stealth) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_self")
                .name(cardName + ": Burn Card")
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> actor.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .findFirst()
                                .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c)))))
                .assignable(isVampire())
                .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject));
    }

    private static void burnChoirsForPreyPoolLoss(Game game, ActionView action, int poolPerChoir) {
        PlayerView ctrl = action.actingPlayer().orElse(null);
        if (ctrl == null) {
            return;
        }
        UUID selfSourceId = action.sourceCard().map(View::id).orElse(null);
        List<View> choirs = game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && CHOIR_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && ctrl.id().equals(v.controllerId())
                        && !v.id().equals(selfSourceId))
                .toList();
        int totalLoss = choirs.size() * poolPerChoir;
        if (totalLoss > 0 && ctrl.prey() != null && !ctrl.prey().isOusted()) {
            StandardGameActions.payPool(game, ctrl.prey(), totalLoss);
        }
        for (View choir : choirs) {
            StandardGameActions.burnPermanentToAshHeap(game, choir);
        }
    }

    private static void capBleedAmount(ActionView action, int maxBleed) {
        int bleed = action.bleedAmount();
        if (bleed > maxBleed) {
            action.set(Attributes.BLEED_AMOUNT,
                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - (bleed - maxBleed));
        }
    }

    private static void attachActionModifierOnce(Game game, ActionView action, String effDefId) {
        if (game == null || action == null || effDefId == null) {
            return;
        }
        boolean exists = action.attachedEffects().stream()
                .anyMatch(e -> effDefId.equals(e.definition().id()));
        if (!exists) {
            ActionEffectView.builder(game)
                    .actionId(action.id())
                    .actionEffectDefinitionId(effDefId)
                    .effectKind(GameActionType.MODIFIER)
                    .index(action.attachedEffects().size())
                    .build();
            action.reconcile();
        }
    }

    private static boolean isAttachedReadyBearer(Game game, View provider, View subject) {
        return game != null
                && provider != null && provider.isInPlay() && !provider.isContested()
                && subject != null && isReady().test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    private static boolean isAttachedReadyUnlockedBearer(Game game, View provider, View subject) {
        return isAttachedReadyBearer(game, provider, subject) && isReadyAndUnlocked().test(game, subject);
    }

    private static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

    private static void damageRetainer(Game game, View ret, int dmg) {
        int remaining = ret.optionalInteger(Attributes.LIFE, 0) - dmg;
        if (remaining <= 0) {
            StandardGameActions.burnPermanentToAshHeap(game, ret);
        } else {
            ret.set(Attributes.LIFE, remaining);
        }
    }

    private static void inflictDamage(Game game, View target, int amount) {
        if (isAlly().test(game, target)) {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

    private static void burnUpToBlood(View vampire, int amount) {
        int available = vampire.optionalInteger(Attributes.BLOOD, 0);
        int burn = Math.min(amount, available);
        if (burn > 0) {
            StandardGameActions.payBlood(vampire, burn);
        }
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    private static int parseCardInt(Card c, String attr) {
        String raw = c.get(attr);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static int countGehennaInPlay(Game game) {
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    private static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static List<UUID> ashHeapVampireIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> ashHeapLibraryCardIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isVampire()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> youngerUncontrolledIds(Game game, View actor, String clan) {
        if (game == null || actor == null) {
            return List.of();
        }
        int actorCap = capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> clan == null || hasClan(clan).test(game, c))
                .filter(c -> capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> preyUncontrolledIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.uncontrolled().stream().map(View::id).toList();
    }

    private static List<UUID> cryptMatchingIds(
            Game game, UUID playerId, java.util.function.Predicate<Card> filter) {
        return game.view().player(playerId).crypt().stream()
                .filter(c -> c.optionalCard().map(filter::test).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    result.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore invalid UUID token
                }
            }
        }
        return result;
    }

    private static EntityChoiceArgument inPlayMinionArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument inPlayCardArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument actorScopedMinionArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument anyActivePlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted())
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument otherActivePlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, actor) -> game != null && actor != null
                && game.views().anyMatch(v -> filter.test(actor, v));
    }
}
