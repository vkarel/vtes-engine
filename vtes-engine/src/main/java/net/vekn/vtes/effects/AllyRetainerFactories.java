package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 10 Retainers (20 cards) and Allies (28 cards).
 */
public final class AllyRetainerFactories {

    private static final String ALLY_TYPE = "Ally";
    private static final String RETAINER_TYPE = "Retainer";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

    private AllyRetainerFactories() {
    }

    // =========================================================================
    // Part A: 20 Retainers
    // =========================================================================

    /**
     * Builds {@code Corpse Balloon} ({@code 100427}): Ghoul with 1 life, {@code [vic]};
     * {@code [vic]} 1 optional maneuver round 1 if employer blocks a directed action;
     * {@code [VIC]} as above and +1 intercept during directed actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder corpseBalloon(String id) {
        AttributeEffect supIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public String effectLevel() {
                return Attributes.EFFECT_LEVEL_SUPERIOR;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 intercept from Corpse Balloon");
            }
        };
        return CardBuilder.create(id)
                .name("Corpse Balloon")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .life(1)
                .disciplines("vic")
                .attributeEffect(supIntercept)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                        && cv.round() == 1
                                        && cv.isDefendingMinion(minion.id())
                                        && game.view().currentAction()
                                                .map(a -> a.isDirected()
                                                        && a.blockingMinion()
                                                                .map(b -> minion.id().equals(b.id()))
                                                                .orElse(false))
                                                .orElse(false))
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("vic"), isReadyAndUnlocked()))
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("vic"), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Corpse Minion} ({@code 100428}): Tremere, 1 pool, Ghoul with 1 life;
     * employer vampire may burn X blood to get +X intercept for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder corpseMinion(String id) {
        return CardBuilder.create(id)
                .name("Corpse Minion")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .clan("Tremere")
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan("Tremere"), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Corpse Minion: Burn X Blood for +X Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> {
                                    int x = effect.optionalInteger(Attributes.COUNTERS, 0);
                                    if (x > 0) {
                                        effect.subject().ifPresent(s -> StandardGameActions.payBlood(s, x));
                                        action.set(Attributes.INTERCEPT,
                                                action.optionalInteger(Attributes.INTERCEPT, 0) + x);
                                    }
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.COUNTERS)
                                .min(1)
                                .max(av -> av.subject()
                                        .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isVampire(), canGainIntercept(), canPayBlood(1)))
                        .usable(providerAttachedToSubject()));
    }

    /**
     * Builds {@code Elephant Guardian} ({@code 100626}): Laibon, 1 blood, Animal with 3 life,
     * max 1/minion; when in combat with an acting minion, inflicts 2 close-range damage during
     * strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elephantGuardian(String id) {
        return CardBuilder.create(id)
                .name("Elephant Guardian")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .bloodCost(1)
                .life(3)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 2, true, true, false))
                .gameAction(employRetainerAction(1, 0, 3, null, vampireOfSect(Sect.LAIBON),
                        allOf(readyWithBlood(1), doesNotHaveAttachedCard(id))));
    }

    /**
     * Builds {@code Faithful Servant} ({@code 100692}): 2 blood, Mortal with 1 life; if employer
     * vampire is in torpor, gains 1 blood at the beginning of their minion phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder faithfulServant(String id) {
        return CardBuilder.create(id)
                .name("Faithful Servant")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .bloodCost(2)
                .life(1)
                .gameAction(employRetainerAction(2, 0, 1, null, isVampire(), readyWithBlood(2)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":torpor_blood")
                        .name("Faithful Servant: +1 Blood in Torpor")
                        .onPhaseBegin(Phase.MINION)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ret -> ret.isInPlay() && !ret.isContested())
                                .flatMap(ret -> ret.optionalId(Attributes.ATTACHED_TO))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(emp -> isVampire().test(game, emp)
                                        && emp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .ifPresent(emp -> StandardGameActions.gainBloodCapped(emp, 1))));
    }

    /**
     * Builds {@code Giuseppe, Gravedigger} ({@code 100833}): Giovanni, unique mortal with 1 life;
     * employer gets +1 stealth during actions requiring Necromancy.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giuseppeGravedigger(String id) {
        return CardBuilder.create(id)
                .name("Giuseppe, Gravedigger")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .clan("Giovanni")
                .unique()
                .life(1)
                .attributeEffect(stealthForDisciplineAction(Disciplines.NECROMANCY, "Giuseppe, Gravedigger"))
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan("Giovanni"), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Hatch the Viper} ({@code 100891}): {@code [pro][ser]}, 1 blood, 1 life;
     * employer can prevent 1 damage each combat; inflicts 1 ({@code [pro][ser]}) or 2
     * ({@code [PRO][SER]}) close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hatchTheViper(String id) {
        return CardBuilder.create(id)
                .name("Hatch the Viper")
                .type(RETAINER_TYPE)
                .disciplines("pro ser")
                .bloodCost(1)
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.range() != CombatRange.CLOSE) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            int dmg = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    source.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 1;
                            effect.subjectId().ifPresent(ownerMinionId -> {
                                if (combat.isCombatant(ownerMinionId)) {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(ownerMinionId))
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(dmg)
                                            .build());
                                }
                            });
                        }))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWithAll("pro", "ser"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithAllSuperior("pro", "ser"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Jackal} ({@code 101017}): {@code [ani]}, 1 blood, Animal with 1 life;
     * if your prey controls a ready Ministry or Banu Haqim, employer gets +1 ({@code [ani]}) or
     * +2 ({@code [ANI]}) stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jackal(String id) {
        return CardBuilder.create(id)
                .name("Jackal")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .disciplines("ani")
                .bloodCost(1)
                .life(1)
                .attributeEffect(jackalStealth(Attributes.EFFECT_LEVEL_INFERIOR, 1))
                .attributeEffect(jackalStealth(Attributes.EFFECT_LEVEL_SUPERIOR, 2))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Jackie Therman} ({@code 101018}): Unique mortal with 1 life; employer gets
     * 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jackieTherman(String id) {
        return CardBuilder.create(id)
                .name("Jackie Therman")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .unique()
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, null, isMinion(), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Malajit Chandramouli} ({@code 101148}): non-Camarilla vampire, unique mortal
     * with 1 life, 1 pool; employer may lock him for +1 stealth; if that action is blocked, burn him.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malajitChandramouli(String id) {
        String burnOnBlockId = id + ":burn_on_block";
        return CardBuilder.create(id)
                .name("Malajit Chandramouli")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .unique()
                .poolCost(1)
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(burnOnBlockId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(emp ->
                                emp.attachedViews().stream()
                                        .filter(v -> v.isInPlay()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(mal -> StandardGameActions.burnPermanentToAshHeap(game, mal)))))
                .gameAction(employRetainerAction(0, 1, 1, null,
                        allOf(isVampire(), hasNotSect(Sect.CAMARILLA)), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Malajit Chandramouli: Lock for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Malajit Chandramouli")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, burnOnBlockId)))
                        .assignable(isVampire())
                        .usable(allOf(isVampire(), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(mal -> mal.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Marijava Ghoul} ({@code 101164}): 2 blood, Ghoul with 2 life; employer gets
     * +1 stealth when attempting an action requiring Presence.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder marijavaGhoul(String id) {
        return CardBuilder.create(id)
                .name("Marijava Ghoul")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .bloodCost(2)
                .life(2)
                .attributeEffect(stealthForDisciplineAction(Disciplines.PRESENCE, "Marijava Ghoul"))
                .gameAction(employRetainerAction(2, 0, 2, null, isVampire(), readyWithBlood(2)));
    }

    /**
     * Builds {@code Omael Kuman} ({@code 101320}): Banu Haqim, unique ghoul with 1 life, 1 pool;
     * employer can burn 1 blood before range is determined during round 1 to set range.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder omaelKuman(String id) {
        BiPredicate<Game, View> round1BeforeRange = allOf(
                isCombatant(), inCombatStep(CombatStep.BEFORE_RANGE), canPayBlood(1),
                (game, s) -> game != null && game.view().currentCombat().map(c -> c.round() == 1).orElse(false));
        return CardBuilder.create(id)
                .name("Omael Kuman")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .clan("Banu Haqim")
                .unique()
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan("Banu Haqim"), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_close")
                        .name("Omael Kuman: Burn 1 Blood to Set Range Close")
                        .combat(CombatEffectDefinition.builder(id + ":close")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    combat.setRangeBeforeDetermine(s.id(), CombatRange.CLOSE, null);
                                })))
                        .assignable(isVampire())
                        .usable(round1BeforeRange)
                        .usable(providerAttachedToSubject()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_long")
                        .name("Omael Kuman: Burn 1 Blood to Set Range Long")
                        .combat(CombatEffectDefinition.builder(id + ":long")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    combat.setRangeBeforeDetermine(s.id(), CombatRange.LONG, null);
                                })))
                        .assignable(isVampire())
                        .usable(round1BeforeRange)
                        .usable(providerAttachedToSubject()));
    }

    /**
     * Builds {@code Razor Bat} ({@code 101556}): Gargoyle, 2 pool, Gargoyle creature with 2 life;
     * employer gets +1 intercept and inflicts 1R damage during initial strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder razorBat(String id) {
        return CardBuilder.create(id)
                .name("Razor Bat")
                .type(RETAINER_TYPE)
                .subtype("Gargoyle creature")
                .clan("Gargoyle")
                .poolCost(2)
                .life(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, false, false, false))
                .gameAction(employRetainerAction(0, 2, 2, null, vampireOfClan("Gargoyle"), readyWithPool(2)));
    }

    /**
     * Builds {@code Resplendent Protector} ({@code 101612}): Toreador, Mortal with 1 life;
     * employer may prevent 1 damage each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder resplendentProtector(String id) {
        return CardBuilder.create(id)
                .name("Resplendent Protector")
                .type(RETAINER_TYPE)
                .subtype("Mortal")
                .clan("Toreador")
                .life(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan("Toreador"), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Robert Carter} ({@code 101644}): 1 blood, Unique ghoul with 1 life; +2 bleed;
     * during controller's unlock phase employer burns 1 blood or Carter is burned.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder robertCarter(String id) {
        return CardBuilder.create(id)
                .name("Robert Carter")
                .type(RETAINER_TYPE)
                .subtype("Ghoul")
                .unique()
                .bloodCost(1)
                .life(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(employRetainerAction(1, 0, 1, null, isVampire(), readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":upkeep")
                        .name("Robert Carter: Unlock Phase Upkeep")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ret -> ret.isInPlay() && !ret.isContested())
                                .ifPresent(ret -> {
                                    View emp = ret.optionalId(Attributes.ATTACHED_TO)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (emp != null && emp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(emp, 1);
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, ret);
                                    }
                                })));
    }

    /**
     * Builds {@code Shade} ({@code 101734}): {@code [obt]}, 1 blood, Demon with 2 ({@code [obt]})
     * or 3 ({@code [OBT]}) life; inflicts 1 close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shade(String id) {
        return CardBuilder.create(id)
                .name("Shade")
                .type(RETAINER_TYPE)
                .subtype("Demon")
                .disciplines("obt")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Shaman} ({@code 101750}): Laibon, 1 blood, Unique mage with 2 life; +1
     * intercept; when acting, employer can shuffle Shaman into owner's library for +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shaman(String id) {
        return CardBuilder.create(id)
                .name("Shaman")
                .type(RETAINER_TYPE)
                .subtype("Mage")
                .unique()
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(1, 0, 2, null, vampireOfSect(Sect.LAIBON), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Shaman: Shuffle Into Library for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shaman"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(vampireOfSect(Sect.LAIBON), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.provider().ifPresent(shaman -> shuffleIntoOwnerLibrary(game, shaman))));
    }

    /**
     * Builds {@code Stone Dog} ({@code 101873}): Gargoyle, 3 pool, Gargoyle creature with 4 life;
     * employer can enter combat with another Methuselah's ready minion as a D action; inflicts
     * 1 close-range damage during strike resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stoneDog(String id) {
        BiPredicate<Game, View> otherPlayerReadyMinion = (game, v) -> isMinion().test(game, v)
                && isReady().test(game, v);
        return CardBuilder.create(id)
                .name("Stone Dog")
                .type(RETAINER_TYPE)
                .subtype("Gargoyle creature")
                .clan("Gargoyle")
                .poolCost(3)
                .life(4)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(0, 3, 4, null, vampireOfClan("Gargoyle"), readyWithPool(3)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Stone Dog: Enter Combat")
                        .action(ActionDefinition.builder(id + ":rush")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID ctrl = av.subject().map(View::controllerId).orElse(null);
                                    return av.game().views()
                                            .filter(v -> otherPlayerReadyMinion.test(av.game(), v))
                                            .filter(v -> ctrl == null || !ctrl.equals(v.controllerId()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireOfClan("Gargoyle"))
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> otherPlayerReadyMinion.test(game, v)
                                        && !s.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject()));
    }

    /**
     * Builds {@code Vengeful Spirit} ({@code 102107}): Harbinger of Skulls, 1 blood, Wraith with
     * 2 life; employer gets +1 bleed; inflicts 1 close-range damage during strike resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vengefulSpirit(String id) {
        return CardBuilder.create(id)
                .name("Vengeful Spirit")
                .type(RETAINER_TYPE)
                .subtype("Wraith")
                .clan("Harbinger of Skulls")
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan("Harbinger of Skulls"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Wolf Companion} ({@code 102191}): {@code [ani]}, 1 blood, Animal with 2
     * ({@code [ani]}) or 3 ({@code [ANI]}) life; inflicts 1 close-range damage during strike
     * resolution each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wolfCompanion(String id) {
        return CardBuilder.create(id)
                .name("Wolf Companion")
                .type(RETAINER_TYPE)
                .subtype("Animal")
                .disciplines("ani")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Zombie} ({@code 102210}): Giovanni, 1 blood, Zombie with 2 life; inflicts 1
     * close-range damage during strike resolution; employer vampire can burn Zombie as a +1 stealth
     * action to gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zombie(String id) {
        return CardBuilder.create(id)
                .name("Zombie")
                .type(RETAINER_TYPE)
                .subtype("Zombie")
                .clan("Giovanni")
                .bloodCost(1)
                .life(2)
                .combatEffect(retainerCombatDamage(id + ":strike", id, 1, true, false, false))
                .gameAction(employRetainerAction(1, 0, 2, null, vampireOfClan("Giovanni"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":consume")
                        .name("Zombie: Burn to Gain 2 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":consume")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(emp ->
                                        action.optionalId(Attributes.PROVIDER)
                                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(z -> {
                                                    StandardGameActions.burnPermanentToAshHeap(game, z);
                                                    StandardGameActions.gainBloodCapped(emp, 2);
                                                }))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                        .usable(providerAttachedToSubject()));
    }

    // =========================================================================
    // Part B: 28 Allies
    // =========================================================================

    /**
     * Builds {@code Arcanum Investigator} ({@code 100083}): 2 pool, 2L/1S/0B; D action to burn an
     * equipment on a minion controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder arcanumInvestigator(String id) {
        BiPredicate<Game, View> predOrPreyEquip = (game, v) -> isEquipmentView(v)
                && v.isInPlay()
                && v.optionalId(Attributes.ATTACHED_TO).filter(game::hasView).isPresent();
        return allyBase(id, "Arcanum Investigator", "Mortal", 2, 1, 0, false, null, 0, 2,
                isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_equip")
                        .name("Arcanum Investigator: Burn Predator/Prey Equipment")
                        .action(ActionDefinition.builder(id + ":burn_equip")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    PlayerView ctrl = av.game().view().player(s.controllerId());
                                    UUID predId = ctrl.predator().id();
                                    UUID preyId = ctrl.prey().id();
                                    return av.game().views()
                                            .filter(v -> predOrPreyEquip.test(av.game(), v))
                                            .filter(v -> {
                                                UUID hostCtrl = av.game()
                                                        .getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                        .controllerId();
                                                return hostCtrl.equals(predId) || hostCtrl.equals(preyId);
                                            })
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    PlayerView ctrl = game.view().player(s.controllerId());
                                    UUID predId = ctrl.predator().id();
                                    UUID preyId = ctrl.prey().id();
                                    return game.views().anyMatch(v -> predOrPreyEquip.test(game, v)
                                            && (game.getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                    .controllerId().equals(predId)
                                                    || game.getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                            .controllerId().equals(preyId)));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Arms Dealer} ({@code 100090}): Brujah, 1L/1S/0B; +1 stealth action to search
     * library for a weapon and move it to hand (shuffle afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armsDealer(String id) {
        return allyBase(id, "Arms Dealer", "Mortal", 1, 1, 0, false, "Brujah", 0, 0,
                vampireOfClan("Brujah"), isReadyAndUnlocked())
                .gameAction(GameActionDefinitionBuilder.create(id + ":find_weapon")
                        .name("Arms Dealer: Search Library for Weapon")
                        .action(ActionDefinition.builder(id + ":find_weapon")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(ally -> {
                                    PlayerView ctrl = game.view().player(ally.controllerId());
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(w -> {
                                                w.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                            });
                                    ctrl.shuffle(ctrl.library());
                                    game.reconcile();
                                })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> av.subject().map(s -> av.game().view().player(s.controllerId())
                                        .library().stream()
                                        .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.view().player(s.controllerId()).library().stream()
                                        .anyMatch(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Asanbonsam Ghoul} ({@code 100103}): Tzimisce, 2 blood, 3L/2S/0B; +1 intercept
     * during directed actions; if it blocks a directed action, sets round 1 range to close.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder asanbonsamGhoul(String id) {
        AttributeEffect directedIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 intercept from Asanbonsam Ghoul");
            }
        };
        return allyBase(id, "Asanbonsam Ghoul", "Ghoul", 3, 2, 0, false, "Tzimisce", 2, 0,
                vampireOfClan("Tzimisce"), readyWithBlood(2))
                .attributeEffect(directedIntercept)
                .combatEffect(CombatEffectDefinition.builder(id + ":set_close")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                            boolean blockedDirected = combat.round() == 1
                                    && combat.isDefendingMinion(subId)
                                    && game.view().currentAction()
                                            .map(a -> a.isDirected()
                                                    && a.blockingMinion()
                                                            .map(b -> subId.equals(b.id()))
                                                            .orElse(false))
                                            .orElse(false);
                            if (blockedDirected) {
                                combat.setRangeBeforeDetermine(subId, CombatRange.CLOSE, null);
                            }
                        })));
    }

    /**
     * Builds {@code Black Spiral Buddy} ({@code 100170}): Gangrel antitribu, 4 pool, 3L/1S/0B;
     * aggravated hand strikes; once each combat gets 1 limited additional strike; unlock phase
     * heal 1 life if below 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackSpiralBuddy(String id) {
        return allyBase(id, "Black Spiral Buddy", "Werewolf", 3, 1, 0, false, "Gangrel antitribu", 0, 4,
                vampireOfClan("Gangrel antitribu"), readyWithPool(4))
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_strike")
                        .name("Black Spiral Buddy: Gain Additional Strike (Limited)")
                        .combat(CombatEffectDefinition.builder(id + ":add_strike_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    combat.markCombatUsedAction(subId + ":" + id);
                                    if (combat.canGainLimitedAdditionalStrike(subId)) {
                                        combat.addLimitedAdditionalStrike(subId);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isCombatant(), (game, s) -> game.view().currentCombat()
                                .map(c -> !c.hasCombatUsedAction(s.id() + ":" + id)
                                        && c.canGainLimitedAdditionalStrike(s.id()))
                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    /**
     * Builds {@code The Bruisers} ({@code 100259}): Brujah antitribu, unique, 3 pool, 2L/2S/0B;
     * D action to burn a location controlled by your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBruisers(String id) {
        return allyBase(id, "The Bruisers", "Mortal", 2, 2, 0, true, "Brujah antitribu", 0, 3,
                vampireOfClan("Brujah antitribu"), readyWithPool(3))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("The Bruisers: Burn Prey Location")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && isLocationView(v)
                                                    && preyId.equals(v.controllerId()))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> v.isInPlay() && isLocationView(v)
                                            && preyId.equals(v.controllerId()));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Escaped Mental Patient} ({@code 100661}): Malkavian antitribu, 2 pool, 1L/1S/0B;
     * D enter combat; can strike hand strike +1 aggravated, burning himself at end of combat if resolved.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder escapedMentalPatient(String id) {
        return allyBase(id, "Escaped Mental Patient", "Mortal", 1, 1, 0, false, "Malkavian antitribu", 0, 2,
                vampireOfClan("Malkavian antitribu"), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":agg_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(StrikeDefinition.builder(id + ":agg_strike", StrikeKind.SPECIAL)
                                .allowedRanges(CLOSE_ONLY)
                                .bonusDamage(1)
                                .damageType(DamageType.AGGRAVATED)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (source != null) {
                                        source.set(Attributes.COUNTERS, 1);
                                    }
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                    if (dmg > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .damageType(DamageType.AGGRAVATED)
                                                .initialAmount(dmg)
                                                .build());
                                    }
                                })
                                .build())
                        .onCombatEnd((game, combat, eff) -> {
                            if (eff.optionalInteger(Attributes.COUNTERS, 0) > 0) {
                                eff.subjectId().ifPresent(subId -> combat.recordPendingRegionChange(
                                        new PendingRegionChange(subId, Region.ASH_HEAP,
                                                RegionChangeCause.CARD_EFFECT)));
                            }
                        }))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0));
    }

    /**
     * Builds {@code Felix "Fix" Hessian} ({@code 100719}): Giovanni, unique wraith, 2 pool,
     * 2L/1S/1B; +1 stealth D action costing 1 pool to burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder felixFixHessian(String id) {
        return allyBase(id, "Felix \"Fix\" Hessian", "Wraith", 2, 1, 1, true, "Giovanni", 0, 2,
                vampireOfClan("Giovanni"), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Felix \"Fix\" Hessian: Burn Location (+1 Stealth, 1 Pool)")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payPool(game,
                                            game.view().player(action.actingPlayerId()), 1);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && isLocationView(v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), readyWithPool(1),
                                (game, s) -> game.views().anyMatch(v -> v.isInPlay() && isLocationView(v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Gargoyle Slave} ({@code 100808}): Tremere antitribu, 3 pool, 3L/2S/0B;
     * cannot use ranged weapons; prevent 1 damage each combat; if below 3 life, +1 stealth action
     * to gain 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gargoyleSlave(String id) {
        return allyBase(id, "Gargoyle Slave", null, 3, 2, 0, false, "Tremere antitribu", 0, 3,
                vampireOfClan("Tremere antitribu"), readyWithPool(3))
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (!eff.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.empty();
                            }
                            UUID wId = candidate.weaponCardId();
                            if (wId != null && game.hasView(wId)) {
                                boolean ranged = game.getView(wId).optionalCard()
                                        .flatMap(Card::weaponDefinition)
                                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                        .orElse(false);
                                if (ranged) {
                                    return Optional.of("Gargoyle Slave cannot use ranged weapons");
                                }
                            }
                            return Optional.empty();
                        })
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":heal")
                        .name("Gargoyle Slave: Gain 1 Life (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":heal")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(ally -> {
                                    int life = ally.optionalInteger(Attributes.LIFE, 0);
                                    if (life < 3) {
                                        ally.set(Attributes.LIFE, life + 1);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) < 3))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Gregory Winter} ({@code 100855}): Unique ghoul, 2 pool, 4L/1S/1B; +1 stealth D
     * action to steal 1 blood (becoming life) from another Methuselah's vampire; D action to burn a
     * vampire in torpor for +2 life; unlock phase burn 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gregoryWinter(String id) {
        return allyBase(id, "Gregory Winter", "Ghoul", 4, 1, 1, true, null, 0, 2,
                isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("Gregory Winter: Steal 1 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":steal_blood")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(ally ->
                                        action.targetMinion().ifPresent(target -> {
                                            int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                            if (cur > 0) {
                                                target.set(Attributes.BLOOD, cur - 1);
                                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                            }
                                        }))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && !s.controllerId().equals(v.controllerId())
                                                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && !s.controllerId().equals(v.controllerId())
                                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(burnTorporVampireAction(id + ":burn_torpor", "Gregory Winter: Burn Torpor Vampire (+2 Life)", 2))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":decay")
                        .name("Gregory Winter: Unlock Phase Burn 1 Life")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> ally.isInPlay() && !ally.isContested())
                                .ifPresent(ally -> {
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })));
    }

    /**
     * Builds {@code Gypsies} ({@code 100875}): Gangrel, unique, banned, 3 pool, 1L/1S/1B;
     * +1 stealth on each of their actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gypsies(String id) {
        return allyBase(id, "Gypsies", "Mortal", 1, 1, 1, true, "Gangrel", 0, 3,
                vampireOfClan("Gangrel"), readyWithPool(3))
                .banned()
                .attributeEffect(Attributes.STEALTH, 1);
    }

    /**
     * Builds {@code Harzomatuili} ({@code 100890}): Cardinal or Regent, unique werewolf, 5 pool,
     * 4L/2S/0B; 1 maneuver/combat; aggravated hand strikes; once per directed action burn 1 life
     * for +1 intercept; unlock phase heal 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder harzomatuili(String id) {
        return allyBase(id, "Harzomatuili", "Werewolf", 4, 2, 0, true, null, 0, 5,
                vampireWithTitle(Title.CARDINAL, Title.REGENT), readyWithPool(5))
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage())
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Harzomatuili: Burn 1 Life for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Harzomatuili")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    action.set(Attributes.COUNTERS, 1);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isBlockingMinion(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentAction()
                                                .map(a -> a.isDirected() && a.optionalInteger(Attributes.COUNTERS, 0) == 0)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    /**
     * Builds {@code Impundulu} ({@code 100966}): Unique demon, 3 blood, 1L/1S/0B; Flight, 1
     * maneuver/combat, 1R strike, +1 stealth D action to steal 1 blood or life from a minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder impundulu(String id) {
        return allyBase(id, "Impundulu", "Demon", 1, 1, 0, true, null, 3, 0,
                isVampire(), readyWithBlood(3))
                .disciplines("fli")
                .combatEffect(allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(stealBloodOrLifeAction(id + ":steal", "Impundulu: Steal 1 Blood/Life (+1 Stealth)", false));
    }

    /**
     * Builds {@code Leonardo, Mortician} ({@code 101094}): Giovanni, unique mortal, 1 pool,
     * 2L/1S/0B; +1 stealth action to add 1 blood to a ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leonardoMortician(String id) {
        return allyBase(id, "Leonardo, Mortician", "Mortal", 2, 1, 0, true, "Giovanni", 0, 1,
                vampireOfClan("Giovanni"), readyWithPool(1))
                .gameAction(addBloodToVampireAction(id + ":add_blood",
                        "Leonardo, Mortician: Add 1 Blood to Ready Vampire (+1 Stealth)", 1, false));
    }

    /**
     * Builds {@code Mehemet of the Ahl-i-Batin} ({@code 101194}): Unique mage, 3 pool, 2L/0S/0B;
     * 2R strike; D action to burn 1 blood and a Master: Discipline card on a vampire controlled by prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mehemetAhlIBatin(String id) {
        return allyBase(id, "Mehemet of the Ahl-i-Batin", "Mage", 2, 0, 0, true, null, 0, 3,
                isMinion(), readyWithPool(3))
                .combatEffect(allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .gameAction(GameActionDefinitionBuilder.create(id + ":strip_disc")
                        .name("Mehemet: Burn 1 Blood and Master Discipline on Prey Vampire")
                        .action(ActionDefinition.builder(id + ":strip_disc")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(disc -> {
                                            View vamp = disc.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, disc);
                                            if (vamp != null) {
                                                int blood = vamp.optionalInteger(Attributes.BLOOD, 0);
                                                if (blood > 0) {
                                                    vamp.set(Attributes.BLOOD, blood - 1);
                                                }
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && isMasterDisciplineCard(v))
                                            .filter(v -> v.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(av.game()::hasView)
                                                    .map(av.game()::getView)
                                                    .map(emp -> isVampire().test(av.game(), emp)
                                                            && preyId.equals(emp.controllerId()))
                                                    .orElse(false))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> v.isInPlay() && isMasterDisciplineCard(v)
                                            && v.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .map(emp -> isVampire().test(game, emp)
                                                            && preyId.equals(emp.controllerId()))
                                                    .orElse(false));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Muddled Vampire Hunter} ({@code 101250}): Malkavian, unique mortal, 2 pool,
     * 1L/4S/0B; strikes with first strike; D action to enter combat with another Methuselah's vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder muddledVampireHunter(String id) {
        return allyBase(id, "Muddled Vampire Hunter", "Mortal", 1, 4, 0, true, "Malkavian", 0, 2,
                vampireOfClan("Malkavian"), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":first_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0));
    }

    /**
     * Builds {@code Order of Hermes Cabal} ({@code 101329}): Unique mage, 4 pool, 2L/0S/1B;
     * 1R aggravated strike; D action to enter combat with any Tremere controlled by another Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder orderOfHermesCabal(String id) {
        return allyBase(id, "Order of Hermes Cabal", "Mage", 2, 0, 1, true, null, 0, 4,
                isMinion(), readyWithPool(4))
                .combatEffect(allyCombatKit(id, 1, DamageType.AGGRAVATED, false, null))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, hasClan("Tremere"), 0, 0));
    }

    /**
     * Builds {@code Outcast Mage} ({@code 101337}): Tremere, 3 pool, 2L/0S/1B; 2R strike;
     * 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outcastMage(String id) {
        return allyBase(id, "Outcast Mage", "Mage", 2, 0, 1, false, "Tremere", 0, 3,
                vampireOfClan("Tremere"), readyWithPool(3))
                .combatEffect(allyCombatKit(id, 2, DamageType.NORMAL, true, null));
    }

    /**
     * Builds {@code Political Antagonist} ({@code 101412}): Ventrue antitribu, 2 pool, 1L/1S/1B;
     * during a political action, lock to give a Ventrue antitribu +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalAntagonist(String id) {
        return allyBase(id, "Political Antagonist", "Mortal", 1, 1, 1, false, "Ventrue antitribu", 0, 2,
                vampireOfClan("Ventrue antitribu"), readyWithPool(2))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Political Antagonist: Lock for Ventrue antitribu +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Political Antagonist"))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(vampireOfClan("Ventrue antitribu"), isBlockingMinion(),
                                (game, s) -> game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.POLITICAL
                                                || a.definition().referendumDefinitionId().isPresent())
                                        .orElse(false)))
                        .usable(providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Procurer} ({@code 101491}): 2 blood, Ghoul, 1L/1S/0B; +2 stealth action to
     * move 1 blood from the blood bank to a ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder procurer(String id) {
        return allyBase(id, "Procurer", "Ghoul", 1, 1, 0, false, null, 2, 0,
                isVampire(), readyWithBlood(2))
                .gameAction(addBloodToVampireAction(id + ":add_blood",
                        "Procurer: Add 1 Blood to Controlled Vampire (+2 Stealth)", 2, true));
    }

    /**
     * Builds {@code Qetu the Evil Doer} ({@code 101527}): Ministry, unique mummy, 3 pool, 3L/1S/2B;
     * 1 optional press to end combat each combat; if burned, shuffle her into her owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder qetuTheEvilDoer(String id) {
        return allyBase(id, "Qetu the Evil Doer", "Mummy", 3, 1, 2, true, "Ministry", 0, 3,
                vampireOfClan("Ministry"), readyWithPool(3))
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.END)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":shuffle_on_burn")
                        .name("Qetu the Evil Doer: Shuffle Into Library When Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                                return;
                            }
                            trigger.source(game).ifPresent(qetu -> shuffleIntoOwnerLibrary(game, qetu));
                        }));
    }

    /**
     * Builds {@code Renegade Garou} ({@code 101602}): Gangrel, 5 pool, 3L/2S/0B; 1 limited
     * additional strike each round + 1 maneuver/combat + +1 stealth D enter combat + unlock heal 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder renegadeGarou(String id) {
        return allyBase(id, "Renegade Garou", "Werewolf", 3, 2, 0, false, "Gangrel", 0, 5,
                vampireOfClan("Gangrel"), readyWithPool(5))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_strike")
                        .name("Renegade Garou: Gain Additional Strike (Limited)")
                        .combat(CombatEffectDefinition.builder(id + ":add_strike_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)))
                        .assignable(isAlly())
                        .usable(allOf(isCombatant(), (game, s) -> game.view().currentCombat()
                                .map(c -> c.canGainLimitedAdditionalStrike(s.id()))
                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 1))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    /**
     * Builds {@code Rom Gypsy} ({@code 101650}): Ravnos, banned, 3 pool, 2L/0S/0B; 1R strike;
     * 1 maneuver/combat; lock to give a Ravnos you control +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder romGypsy(String id) {
        return allyBase(id, "Rom Gypsy", "Mortal", 2, 0, 0, false, "Ravnos", 0, 3,
                vampireOfClan("Ravnos"), readyWithPool(3))
                .banned()
                .combatEffect(allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Rom Gypsy: Lock for Ravnos +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Rom Gypsy"))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(vampireOfClan("Ravnos"), isActingMinion()))
                        .usable(providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Scapelli, The Family "Mechanic"} ({@code 101687}): Giovanni, unique mortal,
     * 3 pool, 3L/0S/1B; 2R strike; once each combat press to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scapelliMechanic(String id) {
        return allyBase(id, "Scapelli, The Family \"Mechanic\"", "Mortal", 3, 0, 1, true, "Giovanni", 0, 3,
                vampireOfClan("Giovanni"), readyWithPool(3))
                .combatEffect(allyCombatKit(id, 2, DamageType.NORMAL, false, PressDirection.CONTINUE));
    }

    /**
     * Builds {@code The Slashers} ({@code 101799}): Brujah, unique mortal, 1 pool, 3L/0S/0B;
     * 1R strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSlashers(String id) {
        return allyBase(id, "The Slashers", "Mortal", 3, 0, 0, true, "Brujah", 0, 1,
                vampireOfClan("Brujah"), readyWithPool(1))
                .combatEffect(allyCombatKit(id, 1, DamageType.NORMAL, false, null));
    }

    /**
     * Builds {@code Succubus} ({@code 101892}): Tremere antitribu, Demon, 4 pool, 3L/1S/0B;
     * aggravated hand strikes; +1 stealth D action to steal 1 blood or life; once each turn burn 1
     * life for +1 bleed for current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder succubus(String id) {
        return allyBase(id, "Succubus", "Demon", 3, 1, 0, false, "Tremere antitribu", 0, 4,
                vampireOfClan("Tremere antitribu"), readyWithPool(4))
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage())
                .gameAction(stealBloodOrLifeAction(id + ":steal", "Succubus: Steal 1 Blood/Life (+1 Stealth)", false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Succubus: Burn 1 Life for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Succubus")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    ally.markUsedThisTurn(id + ":bleed");
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isActingMinion(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && !s.isUsedThisTurn(id + ":bleed")
                                        && game.view().currentAction()
                                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    /**
     * Builds {@code Survivalist} ({@code 101910}): Brujah antitribu, 2 pool, 1L/0S/0B; 2R strike;
     * lock to give a Brujah antitribu you control 1 maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder survivalist(String id) {
        return allyBase(id, "Survivalist", "Mortal", 1, 0, 0, false, "Brujah antitribu", 0, 2,
                vampireOfClan("Brujah antitribu"), readyWithPool(2))
                .combatEffect(allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":grant_maneuver")
                        .name("Survivalist: Lock for Brujah antitribu 1 Maneuver")
                        .combat(CombatEffectDefinition.builder(id + ":man_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(vampireOfClan("Brujah antitribu"), isCombatant()))
                        .usable(providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code ECTU Operative} ({@code 102237}): 2 pool, 3L/1S/0B; 1R strike; 1 optional
     * maneuver each combat; D action to burn a vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ectuOperative(String id) {
        return allyBase(id, "ECTU Operative", "Mortal", 3, 1, 0, false, null, 0, 2,
                isMinion(), readyWithPool(2))
                .combatEffect(allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(burnTorporVampireAction(id + ":burn_torpor", "ECTU Operative: Burn Torpor Vampire", 0));
    }

    /**
     * Builds {@code Cãoera} ({@code 102372}): Nosferatu, unique animal, 2 pool, 2L/2S/0B;
     * +1 stealth D action to steal 1 blood or life from another Methuselah's minion; +1 bleed for
     * each life above 2; 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder caoera(String id) {
        AttributeEffect lifeBleed = new AttributeEffect() {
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
                int extra = host != null ? Math.max(0, host.optionalInteger(Attributes.LIFE, 0) - 2) : 0;
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + extra), "Cãoera (+" + extra + " bleed)");
            }
        };
        return allyBase(id, "Cãoera", "Animal", 2, 2, 0, true, "Nosferatu", 0, 2,
                vampireOfClan("Nosferatu"), readyWithPool(2))
                .attributeEffect(lifeBleed)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(stealBloodOrLifeAction(id + ":steal", "Cãoera: Steal 1 Blood/Life (+1 Stealth)", true));
    }

    // =========================================================================
    // Shared Composable Helpers
    // =========================================================================

    private static CardBuilder allyBase(
            String id,
            String name,
            String subtype,
            int life,
            int strength,
            int bleed,
            boolean unique,
            String clan,
            int bloodCost,
            int poolCost,
            BiPredicate<Game, View> recruitAssignable,
            BiPredicate<Game, View> recruitUsable) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(ALLY_TYPE)
                .life(life)
                .strength(strength)
                .bleed(bleed);
        if (subtype != null) {
            b.subtype(subtype);
        }
        if (unique) {
            b.unique();
        }
        if (clan != null) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        return b.gameAction(GameActionDefinitionBuilder.create()
                .action(StandardGameActions.recruitAllyActionDefinition(bloodCost, poolCost, false))
                .assignable(recruitAssignable)
                .usable(recruitUsable)
                .usable(StandardGameActions.handProviderUsable()));
    }

    private static GameActionDefinitionBuilder employRetainerAction(
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                game, action, bloodCost, poolCost, life, effectLevel)))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

    private static CombatEffectDefinition.Builder retainerCombatDamage(
            String defId,
            String cardId,
            int damage,
            boolean closeOnly,
            boolean vsActingOnly,
            boolean aggravated) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .onStrikeResolve((game, combat, effect) -> {
                    if (closeOnly && combat.range() != CombatRange.CLOSE) {
                        return;
                    }
                    View source = effect.sourceCardId()
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (source == null || !source.isInPlay() || source.isContested()) {
                        return;
                    }
                    effect.subjectId().ifPresent(ownerMinionId -> {
                        if (!combat.isCombatant(ownerMinionId)) {
                            return;
                        }
                        if (vsActingOnly && !combat.isDefendingMinion(ownerMinionId)) {
                            return;
                        }
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(ownerMinionId))
                                .sourceKind(DamageSourceKind.RETAINER)
                                .sourceEntityId(source.id())
                                .sourceCardId(cardId)
                                .damageType(aggravated ? DamageType.AGGRAVATED : DamageType.NORMAL)
                                .initialAmount(damage)
                                .build());
                    });
                });
    }

    private static CombatEffectDefinition.Builder allyCombatKit(
            String id,
            int rangedDamage,
            DamageType damageType,
            boolean withManeuver,
            PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id + ":combat")
                .duration(CombatEffectDuration.COMBAT);
        if (rangedDamage > 0) {
            b.strikeDefinition(StrikeDefinition.builder(id + ":strike", StrikeKind.SPECIAL)
                    .allowedRanges(BOTH_RANGES)
                    .fixedDamage(rangedDamage)
                    .damageType(damageType)
                    .resolver((game, combat, striker, source, declared, opposing) -> {
                        if (opposing.kind() == StrikeKind.DODGE) {
                            return;
                        }
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .damageType(damageType)
                                .initialAmount(rangedDamage)
                                .build());
                    })
                    .build());
        }
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b;
    }

    private static GameActionDefinitionBuilder stealBloodOrLifeAction(
            String actionId, String name, boolean otherPlayerOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(ally ->
                                action.targetMinion().ifPresent(target -> {
                                    if (isVampire().test(game, target)) {
                                        int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                        if (cur > 0) {
                                            target.set(Attributes.BLOOD, cur - 1);
                                            ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                        }
                                    } else if (isAlly().test(game, target)) {
                                        int cur = target.optionalInteger(Attributes.LIFE, 0);
                                        if (cur > 0) {
                                            int rem = cur - 1;
                                            target.set(Attributes.LIFE, rem);
                                            ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                            if (rem <= 0) {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            }
                                        }
                                    }
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(s -> av.game().views()
                                .filter(v -> isMinion().test(av.game(), v) && isReady().test(av.game(), v)
                                        && !s.id().equals(v.id())
                                        && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isMinion().test(game, v) && isReady().test(game, v)
                                && !s.id().equals(v.id())
                                && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

    private static GameActionDefinitionBuilder burnTorporVampireAction(String actionId, String name, int gainLife) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            StandardGameActions.burnPermanentToAshHeap(game, target);
                            if (gainLife > 0) {
                                action.actingMinion().ifPresent(ally ->
                                        ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + gainLife));
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> isVampire().test(av.game(), v)
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

    private static GameActionDefinitionBuilder addBloodToVampireAction(
            String actionId, String name, int stealth, boolean controlledOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(vamp -> StandardGameActions.gainBloodCapped(vamp, 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(s -> av.game().views()
                                .filter(v -> isVampire().test(av.game(), v) && isReady().test(av.game(), v)
                                        && (!controlledOnly || s.controllerId().equals(v.controllerId())))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v) && isReady().test(game, v)
                                && (!controlledOnly || s.controllerId().equals(v.controllerId())))))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

    private static AttributeEffect stealthForDisciplineAction(String disciplineName, String sourceName) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public boolean test(View host) {
                if (host == null) {
                    return false;
                }
                return host.game().view().currentAction()
                        .filter(a -> host.id().equals(a.actingMinionId()))
                        .flatMap(ActionView::sourceCard)
                        .flatMap(View::optionalCard)
                        .map(c -> c.get(disciplineName) != null)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 stealth from " + sourceName);
            }
        };
    }

    private static AttributeEffect jackalStealth(String level, int bonus) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public String effectLevel() {
                return level;
            }

            @Override
            public boolean test(View host) {
                if (host == null) {
                    return false;
                }
                UUID preyId = host.game().view().player(host.controllerId()).prey().id();
                return host.game().views().anyMatch(v -> preyId.equals(v.controllerId())
                        && isReady().test(host.game(), v)
                        && (hasClan("Ministry").test(host.game(), v)
                                || hasClan("Banu Haqim").test(host.game(), v)));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + bonus), "+" + bonus + " stealth from Jackal");
            }
        };
    }

    private static void shuffleIntoOwnerLibrary(Game game, View card) {
        UUID attachedTo = card.optionalId(Attributes.ATTACHED_TO).orElse(null);
        if (attachedTo != null && game.hasView(attachedTo)) {
            game.getView(attachedTo).detachView(card);
        }
        PlayerView owner = game.view().player(card.ownerId());
        card.set(Attributes.CONTROLLER, owner.id());
        card.set(Attributes.LOCKED, false);
        card.moveTo(Region.LIBRARY);
        owner.reconcile();
        owner.shuffle(owner.library());
        game.reconcile();
    }

    private static GameActionDefinitionBuilder.ProviderPredicate providerSameControllerAsSubject() {
        return (game, provider, subject) -> provider != null && subject != null
                && provider.isInPlay() && !provider.isContested()
                && provider.controllerId().equals(subject.controllerId());
    }

    private static BiPredicate<Game, View> doesNotHaveAttachedCard(String cardId) {
        return (game, s) -> s != null && s.attachedViews().stream()
                .noneMatch(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean isEquipmentView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Equipment"))
                .orElse(false);
    }

    private static boolean isLocationView(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                .orElse(false);
    }

    private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.DISCIPLINE_MASTER)))
                .orElse(false);
    }
}
