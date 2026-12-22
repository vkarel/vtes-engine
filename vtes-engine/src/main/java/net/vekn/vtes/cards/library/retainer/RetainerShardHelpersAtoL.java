package net.vekn.vtes.cards.library.retainer;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notAnyContested;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToInPlaySubject;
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
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.RETAINER_TYPE;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_ANIMAL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_CHANGELING;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_DEMON;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_GHOUL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_MORTAL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_WRAITH;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.activePreyOfController;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.conditionalHostDelta;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.eligibleEmployOnAnyMinionTargets;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.employOnAnyMinion;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.employRetainerAction;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.isActiveReadyRetainer;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.stealthForDisciplineAction;

/**
 * Retainer library card registrations for the first half of the alphabetical catalog
 * (27 cards: {@code Camarilla Vitae Slave} ({@code 100286}) through
 * {@code Malajit Chandramouli} ({@code 101148})).
 */
public final class RetainerShardHelpersAtoL {

    private static final String OPTION_DAMAGE = "DAMAGE";
    private static final String OPTION_ILOMBA_FIRST = "ILOMBA_FIRST";
    private static final String OPTION_HOST_FIRST = "HOST_FIRST";

    private RetainerShardHelpersAtoL() {
    }

    /**
     * Registers all 27 Retainer cards from {@code Camarilla Vitae Slave} ({@code 100286}) through
     * {@code Malajit Chandramouli} ({@code 101148}) into {@code cards}.
     *
     * @param cards destination card map keyed by KRCG card ID, must not be null
     */
    public static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, camarillaVitaeSlave("100286"));
        add(cards, chariggerTheAxe("100331"));
        add(cards, charnasTheImp("100335"));
        add(cards, childlingMuse("100338"));
        add(cards, corpseBalloon("100427"));
        add(cards, corpseMinion("100428"));
        add(cards, cryptsSons("100476"));
        add(cards, dhabiRevenant("100484"));
        add(cards, dogPack("100568"));
        add(cards, dreadMastiff("102317"));
        add(cards, dumaRafiki("100593"));
        add(cards, elephantGuardian("100626"));
        add(cards, faithfulServant("100692"));
        add(cards, feralHound("102249"));
        add(cards, fortuneTeller("100776"));
        add(cards, ghoulEscort("100817"));
        add(cards, ghoulMessenger("100818"));
        add(cards, ghoulRetainer("100819"));
        add(cards, giuseppeGravedigger("100833"));
        add(cards, hatchTheViper("100891"));
        add(cards, homunculus("100932"));
        add(cards, ilomba("100956"));
        add(cards, infernalFamiliar("100978"));
        add(cards, jsSimmonsEsq("101015"));
        add(cards, jackal("101017"));
        add(cards, jackieTherman("101018"));
        add(cards, malajitChandramouli("101148"));
    }

    /**
     * 1. {@code Camarilla Vitae Slave} ({@code 100286}): Lasombra, 2 blood, 1 life, no subtype
     * ({@code [ANK 20230308]}). +1 capacity; during controller's master phase, may elevate an
     * inferior Discipline on the ready uncontested employer to superior until next master phase
     * (multi-copy safe via comma-separated {@link Attributes#VITAE_SLAVE_BOOSTED_DISCIPLINE}).
     */
    private static CardBuilder camarillaVitaeSlave(String id) {
        String usageKey = id + ":boost";
        return CardBuilder.create(id)
                .name("Camarilla Vitae Slave")
                .type(RETAINER_TYPE)
                .clan("Lasombra")
                .bloodCost(2)
                .life(1)
                .attributeEffect(deltaEffect(Attributes.CAPACITY, 1, "+1 capacity from Camarilla Vitae Slave"))
                .gameAction(employRetainerAction(2, 0, 1, null, vampireOfClan(Clan.LASOMBRA), readyWithBlood(2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":boost_discipline")
                        .name("Camarilla Vitae Slave: Boost Inferior Discipline")
                        .use()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose an inferior Discipline to boost to superior")
                                .options(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .map(host -> inferiorDisciplinesOf(host).stream()
                                                .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActiveReadyRetainer(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MASTER).test(game, subject)
                                && inWindow(GameWindow.MASTER_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && noActiveGameAction().test(game, subject)
                                && !provider.isUsedThisTurn(usageKey)
                                && provider.attachedTo()
                                .filter(host -> !inferiorDisciplinesOf(host).isEmpty())
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider ->
                                provider.attachedTo().ifPresent(host -> {
                                    String disc = av.optionalString(Attributes.OPTION).orElse(null);
                                    if (disc != null && !disc.isBlank()) {
                                        appendBoostedDiscipline(host, disc.trim());
                                        provider.markUsedThisTurn(usageKey);
                                    }
                                }))));
    }

    /**
     * 2. {@code Charigger, The Axe} ({@code 100331}): Giovanni, unique Wraith, 1 life.
     * Exiles prey's burning minions for soul counters; Giovanni employer gets +1 stealth when
     * hunting and +1 bleed per soul counter.
     */
    private static CardBuilder chariggerTheAxe(String id) {
        return CardBuilder.create(id)
                .name("Charigger, The Axe")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .unique()
                .clan("Giovanni")
                .life(1)
                .exilePreyBurnedMinionForCounter()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null || host.game() == null
                                || !hasClan(Clan.GIOVANNI).test(host.game(), host)) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.HUNT
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        int cur = parseIntOrZero(value.value());
                        return value.alter(Integer.toString(cur + 1), "+1 hunt stealth from Charigger, The Axe");
                    }
                })
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (provider == null || host == null || host.game() == null
                                || !hasClan(Clan.GIOVANNI).test(host.game(), host)) {
                            return value;
                        }
                        int souls = provider.optionalInteger(Attributes.COUNTERS, 0);
                        if (souls <= 0) {
                            return value;
                        }
                        int cur = parseIntOrZero(value.value());
                        return value.alter(Integer.toString(cur + souls),
                                "+" + souls + " bleed from Charigger, The Axe");
                    }
                })
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan(Clan.GIOVANNI), isReadyAndUnlocked()));
    }

    /**
     * 3. {@code Charnas the Imp} ({@code 100335}): Tremere, unique Demon, 1 blood, 1 life, active
     * in torpor. Employs on any ready minion (+1 stealth directed if another Methuselah's minion).
     * Mandatory unlock-phase 1 damage to employer; optional reattach when employer is about to burn.
     */
    private static CardBuilder charnasTheImp(String id) {
        String unlockDamageId = id + ":unlock_damage";
        return CardBuilder.create(id)
                .name("Charnas the Imp")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_DEMON)
                .clan("Tremere")
                .bloodCost(1)
                .life(1)
                .unique()
                .retainerTorporActive()
                .gameAction(employOnAnyMinion(id, 1, vampireOfClan(Clan.TREMERE), readyWithBlood(1), null))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockDamageId)
                        .name("Charnas the Imp: Deal 1 Damage to Employer")
                        .use()
                        .mandatory()
                        .assignable(isMinion())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable(providerAttachedToInPlaySubject())
                        .usable((game, provider, subject) -> provider != null
                                && !provider.isUsedThisTurn(unlockDamageId))
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                            provider.markUsedThisTurn(unlockDamageId);
                            actionView.subject().ifPresent(employer ->
                                    MinionActionResolvers.inflictNonCombatDamage(
                                            game, provider, employer, 1, false));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reattach")
                        .name("Charnas the Imp: Choose New Employer")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to move Charnas the Imp onto (or decline to burn)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> eligibleEmployOnAnyMinionTargets(av.game(), resolveCharnasView(av)))
                                .build())
                        .evaluate((game, av) -> {
                            View charnas = resolveCharnasView(av);
                            if (charnas == null || !charnas.isInPlay()) {
                                return;
                            }
                            UUID targetId = parseOptionalUuid(
                                    av.optionalString(Attributes.TARGET_MINION).orElse(null));
                            View target = targetId != null && game.hasView(targetId)
                                    ? game.getView(targetId)
                                    : null;
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()
                                    || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, charnas, target)) {
                                StandardGameActions.burnPermanentToAshHeap(game, charnas);
                                game.reconcile();
                                return;
                            }
                            UUID oldCtrlId = charnas.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID newCtrlId = target.controllerId();
                            charnas.set(Attributes.CONTROLLER, newCtrlId);
                            target.attachView(charnas);
                            game.checkContest(charnas);
                            if (oldCtrlId != null && game.hasView(oldCtrlId)) {
                                game.view().player(oldCtrlId).reconcile();
                            }
                            if (newCtrlId != null && !newCtrlId.equals(oldCtrlId) && game.hasView(newCtrlId)) {
                                game.view().player(newCtrlId).reconcile();
                            }
                            game.reconcile();
                        }));
    }

    /**
     * 4. {@code Childling Muse} ({@code 100338}): Malkavian, Changeling, 1 pool, 1 life; +1 bleed
     * for Malkavian employer.
     */
    private static CardBuilder childlingMuse(String id) {
        return CardBuilder.create(id)
                .name("Childling Muse")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_CHANGELING)
                .clan("Malkavian")
                .poolCost(1)
                .life(1)
                .attributeEffect(conditionalHostDelta(
                        Attributes.BLEED_AMOUNT, 1, "+1 bleed from Childling Muse", hasClan(Clan.MALKAVIAN)))
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan(Clan.MALKAVIAN), readyWithPool(1)));
    }

    /**
     * 5. {@code Corpse Balloon} ({@code 100427}): {@code [vic]}/{@code [VIC]}, Ghoul, 1 life;
     * optional maneuver round 1 if employer blocks a directed action; {@code [VIC]} +1 intercept
     * during directed actions (preserving {@link Value} provenance via {@link Value#alter}).
     */
    private static CardBuilder corpseBalloon(String id) {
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
                return host != null && host.game() != null && host.game().view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = parseIntOrZero(current.value());
                return current.alter(Integer.toString(cur + 1), "+1 intercept from Corpse Balloon");
            }
        };
        return CardBuilder.create(id)
                .name("Corpse Balloon")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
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
     * 6. {@code Corpse Minion} ({@code 100428}): Tremere, Ghoul, 1 pool, 1 life; employer vampire
     * may burn X blood to get +X intercept for the current action ({@code [TOM 19960109]}).
     */
    private static CardBuilder corpseMinion(String id) {
        return CardBuilder.create(id)
                .name("Corpse Minion")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan("Tremere")
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null, vampireOfClan(Clan.TREMERE), readyWithPool(1)))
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
                                .description("Choose how much blood to burn for intercept")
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
     * 7. {@code Crypt's Sons} ({@code 100476}): Anarch, unique Mortal, 1 pool, 3 life, 1R retainer
     * combat damage. When blocked, the Anarch may burn 1 life from Crypt's Sons to lock the blocker
     * and continue the action as if unblocked without firing {@code BLOCK_FAILED}
     * ({@code [ANK 20190116]}).
     */
    private static CardBuilder cryptsSons(String id) {
        return CardBuilder.create(id)
                .name("Crypt's Sons")
                .type(RETAINER_TYPE)
                .sect(Sect.ANARCH)
                .subtype(SUBTYPE_MORTAL)
                .life(3)
                .unique()
                .poolCost(1)
                .retainerCombatDamage(1, false)
                .gameAction(employRetainerAction(0, 1, 3, null, vampireOfSect(Sect.ANARCH), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_block")
                        .name("Crypt's Sons: Burn 1 Life to Cancel Block")
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                vampireOfSect(Sect.ANARCH),
                                isActingMinion(),
                                inActionState(ActionState.ACTION_BLOCKED),
                                hasImpulse(),
                                isReady(),
                                notAnyContested(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(providerAttachedToSubject())
                        .usable((game, provider, subject) -> provider != null
                                && provider.optionalInteger(Attributes.LIFE, 0) >= 1)
                        .evaluate((game, av) -> av.provider().ifPresent(retainer -> {
                            int remaining = retainer.optionalInteger(Attributes.LIFE, 0) - 1;
                            if (remaining > 0) {
                                retainer.set(Attributes.LIFE, remaining);
                            } else {
                                retainer.set(Attributes.LIFE, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, retainer);
                            }
                            game.view().currentAction().ifPresent(action -> {
                                action.blockingMinion()
                                        .ifPresent(blocker -> blocker.set(Attributes.LOCKED, true));
                                action.cancelBlockAndContinueWithoutBlockFailed();
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned 1 life from Crypt's Sons to lock blocker and continue");
                            });
                        })));
    }

    /**
     * 8. {@code D'habi Revenant} ({@code 100484}): Baali, Ghoul ({@code [ANK 20200203-2]}),
     * 2 life, burn option; +1 bleed for Baali employer.
     */
    private static CardBuilder dhabiRevenant(String id) {
        return CardBuilder.create(id)
                .name("D'habi Revenant")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan("Baali")
                .life(2)
                .burnOption()
                .attributeEffect(conditionalHostDelta(
                        Attributes.BLEED_AMOUNT, 1, "+1 bleed from D'habi Revenant", hasClan(Clan.BAALI)))
                .gameAction(employRetainerAction(0, 0, 2, null, vampireOfClan(Clan.BAALI), isReadyAndUnlocked()));
    }

    /**
     * 9. {@code Dog Pack} ({@code 100568}): Gangrel, Animal, 2 pool, 1 life; minions in combat
     * with employer cannot strike: combat ends ({@code [ANK 20190412]}).
     */
    private static CardBuilder dogPack(String id) {
        return CardBuilder.create(id)
                .name("Dog Pack")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .life(1)
                .clan("Gangrel")
                .poolCost(2)
                .combatModifier(LibraryActionModifiers.dogPackNegateCombatEnds())
                .gameAction(employRetainerAction(0, 2, 1, null, vampireOfClan(Clan.GANGREL), readyWithPool(2)));
    }

    /**
     * 10. {@code Dread Mastiff} ({@code 102317}): Path of Caine, {@code [ani]}/{@code [ANI]},
     * Animal, 1 blood, 2 life; 1 close-range retainer combat damage each round; {@code [ANI]}
     * grants 1 continuous optional press each combat via {@link PressGrant}.
     */
    private static CardBuilder dreadMastiff(String id) {
        return CardBuilder.create(id)
                .name("Dread Mastiff")
                .type(RETAINER_TYPE)
                .path("Caine")
                .subtype(SUBTYPE_ANIMAL)
                .life(2)
                .disciplines("ani")
                .bloodCost(1)
                .retainerCombatDamage(1, true)
                .combatEffect(CombatEffectDefinition.builder(id + ":press_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combat, minion, src) -> src != null
                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .build()))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        allOf(vampireWith("ani"), hasPath("Caine")), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        allOf(vampireWithSuperior("ani"), hasPath("Caine")), readyWithBlood(1)));
    }

    /**
     * 11. {@code Duma Rafiki} ({@code 100593}): Akunanse, Animal, 1 blood, 2 life.
     * Pre-strike snapshotted resolution is handled by {@code CombatView.resolveDumaRafikiStrike};
     * {@code 100593:choose_mode} lets the controller choose between burning an opposing weapon or
     * dealing 1 damage during close-range strike selection.
     */
    private static CardBuilder dumaRafiki(String id) {
        return CardBuilder.create(id)
                .name("Duma Rafiki")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .clan("Akunanse")
                .bloodCost(1)
                .life(2)
                .gameAction(employRetainerAction(1, 0, 2, null, vampireOfClan(Clan.AKUNANSE), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_mode")
                        .name("Duma Rafiki: Choose Weapon to Burn or 1 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !noActiveGameAction().test(game, subject)
                                    || !notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)
                                    .test(game, subject)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID hostId = provider.attachedToId().orElse(null);
                            if (combat == null || hostId == null
                                    || combat.range() != CombatRange.CLOSE
                                    || (combat.step() != CombatStep.CHOOSE_STRIKES
                                    && combat.step() != CombatStep.BEFORE_STRIKES)
                                    || !combat.isCombatant(hostId)) {
                                return false;
                            }
                            return !opposingWeaponsForDumaRafiki(game, combat, hostId).isEmpty();
                        })
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether Duma Rafiki burns an opposing weapon or inflicts 1 damage")
                                .options(av -> {
                                    Game game = av.game();
                                    View duma = av.provider().orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    UUID hostId = duma != null ? duma.attachedToId().orElse(null) : null;
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPTION_DAMAGE, "Inflict 1 damage on the opposing minion"));
                                    if (combat != null && hostId != null && combat.isCombatant(hostId)) {
                                        for (View weapon : opposingWeaponsForDumaRafiki(game, combat, hostId)) {
                                            items.add(new ArgumentPromptSpec.OptionItem(
                                                    weapon.id().toString(),
                                                    "Burn " + cardDisplayName(weapon)));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(duma -> {
                            String opt = av.optionalString(Attributes.OPTION).orElse(null);
                            if (opt != null && !opt.isBlank()) {
                                duma.set(Attributes.DUMA_RAFIKI_CHOICE, opt.trim());
                            }
                        })));
    }

    /**
     * 12. {@code Elephant Guardian} ({@code 100626}): Laibon, Animal, 1 blood, 3 life, max 1 per
     * minion; pre-strike snapshotted 2 close-range damage vs. acting minion only.
     */
    private static CardBuilder elephantGuardian(String id) {
        return CardBuilder.create(id)
                .name("Elephant Guardian")
                .type(RETAINER_TYPE)
                .sect(Sect.LAIBON)
                .subtype(SUBTYPE_ANIMAL)
                .bloodCost(1)
                .life(3)
                .maxOnePerMinion()
                .retainerCombatDamage(2, true, 0, null, true)
                .gameAction(employRetainerAction(1, 0, 3, null, vampireOfSect(Sect.LAIBON),
                        allOf(readyWithBlood(1), doesNotHaveAttachedCard(id))));
    }

    /**
     * 13. {@code Faithful Servant} ({@code 100692}): Mortal, 2 blood, 1 life, active in torpor;
     * if employer vampire is in torpor (uncontested), gains 1 blood at start of minion phase.
     */
    private static CardBuilder faithfulServant(String id) {
        return CardBuilder.create(id)
                .name("Faithful Servant")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .bloodCost(2)
                .life(1)
                .retainerTorporActive()
                .gameAction(employRetainerAction(2, 0, 1, null, isVampire(), readyWithBlood(2)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":torpor_blood")
                        .name("Faithful Servant: +1 Blood in Torpor")
                        .onPhaseBegin(Phase.MINION)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ret -> ret.isInPlay()
                                        && !ret.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, ret))
                                .flatMap(ret -> ret.optionalId(Attributes.ATTACHED_TO))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(emp -> isVampire().test(game, emp)
                                        && !emp.isAnyContested()
                                        && emp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .ifPresent(emp -> StandardGameActions.gainBloodCapped(emp, 1))));
    }

    /**
     * 14. {@code Feral Hound} ({@code 102249}): Ravnos, {@code [ani]}/{@code [ANI]}, Animal, free,
     * 1 life. {@code [ani]} unlocks vampire next discard phase; {@code [ANI]} unlocks after action
     * resolution. Lock Feral Hound during a block attempt where stealth exceeds intercept for +1
     * intercept, resetting {@link Attributes#CONSECUTIVE_PASSES}.
     */
    private static CardBuilder feralHound(String id) {
        return CardBuilder.create(id)
                .name("Feral Hound")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .clan("Ravnos")
                .disciplines("ani")
                .life(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EMPLOY)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 0, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR);
                                    if (action.sourceCard().map(View::isInPlay).orElse(false)) {
                                        action.actingMinion().set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                                    }
                                }))
                        .assignable(allOf(vampireWith("ani"), hasClan(Clan.RAVNOS)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EMPLOY)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 0, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    if (action.sourceCard().map(View::isInPlay).orElse(false)) {
                                        action.actingMinion().set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("ani"), hasClan(Clan.RAVNOS)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Feral Hound: Lock for +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !hasImpulse().test(game, subject)
                                    || !noActiveGameAction().test(game, subject)
                                    || !notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)
                                    .test(game, subject)) {
                                return false;
                            }
                            UUID bearerId = provider.attachedToId().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            return bearerId != null
                                    && action != null
                                    && action.state() == ActionState.BLOCK_ATTEMPT
                                    && bearerId.equals(action.blockingMinionId().orElse(null))
                                    && action.stealth() > action.intercept();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            ActionView action = game.view().mandatoryCurrentAction();
                            if (action != null && !provider.optionalBoolean(Attributes.LOCKED, false)) {
                                provider.set(Attributes.LOCKED, true);
                                action.set(Attributes.INTERCEPT,
                                        action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            }
                        })));
    }

    /**
     * 15. {@code Fortune Teller} ({@code 100776}): Ravnos, Mortal, 1 blood, 1 life; during
     * controller's minion phase (once per turn per copy, while host is ready and uncontested),
     * look at one random card in prey's hand.
     */
    private static CardBuilder fortuneTeller(String id) {
        String usageKey = id + ":peek";
        return CardBuilder.create(id)
                .name("Fortune Teller")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .clan("Ravnos")
                .bloodCost(1)
                .life(1)
                .gameAction(employRetainerAction(1, 0, 1, null, vampireOfClan(Clan.RAVNOS), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(usageKey)
                        .name("Fortune Teller: Look at Random Card in Prey's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActiveReadyRetainer(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MINION).test(game, subject)
                                && inWindow(GameWindow.MINION_PHASE_ACTION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && noActiveGameAction().test(game, subject)
                                && !provider.isUsedThisTurn(usageKey)
                                && activePreyOfController(game, provider)
                                .filter(p -> !p.hand().isEmpty())
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider ->
                                activePreyOfController(game, provider).ifPresent(prey -> {
                                    List<CardView> preyHand = prey.hand();
                                    if (preyHand.isEmpty()) {
                                        return;
                                    }
                                    CardView picked = preyHand.get(
                                            ThreadLocalRandom.current().nextInt(preyHand.size()));
                                    game.view().set(Attributes.LAST_REVEALED_CARD, picked.id());
                                    provider.markUsedThisTurn(usageKey);
                                }))));
    }

    /**
     * 16. {@code Ghoul Escort} ({@code 100817}): Ghoul, free, 4 life; when blocked (and combat
     * would occur), employer vampire may burn Ghoul Escort and unlock instead of entering combat
     * while leaving the blocker locked and firing {@code BLOCK_SUCCEEDED}.
     */
    private static CardBuilder ghoulEscort(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Escort")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(4)
                .gameAction(employRetainerAction(0, 0, 4, null, isVampire(), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":escape")
                        .name("Ghoul Escort: Burn to Unlock and Avoid Combat")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isVampire(),
                                isActingMinion(),
                                inActionState(ActionState.ACTION_BLOCKED),
                                hasImpulse(),
                                isReady(),
                                notAnyContested(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(providerAttachedToSubject())
                        .usable((game, provider, subject) -> game.view().currentAction()
                                .filter(a -> !a.definition().skipsCombatOnBlock()
                                        && !a.optionalBoolean(Attributes.SKIP_COMBAT_ON_BLOCK, false))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            ActionView action = game.view().mandatoryCurrentAction();
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            if (host != null) {
                                host.set(Attributes.LOCKED, false);
                            }
                            if (action != null) {
                                action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                action.set(Attributes.ACTION_OUTCOME, ActionOutcome.BLOCKED);
                                action.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
                                action.set("actionBlockedWindowDone", true);
                                game.queue().push(Events.resolveAction(action.id()));
                            }
                            game.reconcile();
                        }));
    }

    /**
     * 17. {@code Ghoul Messenger} ({@code 100818}): Laibon, Ghoul, free, 1 life. Employer may move
     * it to another ready uncontested vampire (+1 stealth; directed if different controller): on
     * success, recipient gains 1 blood and actor unlocks at EOT; if blocked, skips combat, burns
     * Messenger, and sets {@link Attributes#SKIPS_BLOCKER_LOCK_ON_BLOCK} pre-window
     * ({@code [ANK 20220116]}) without unlocking an already-locked woken blocker.
     */
    private static CardBuilder ghoulMessenger(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Messenger")
                .type(RETAINER_TYPE)
                .sect(Sect.LAIBON)
                .subtype(SUBTYPE_GHOUL)
                .life(1)
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":deliver")
                        .name("Ghoul Messenger: Deliver to Another Ready Vampire")
                        .action(ActionDefinition.builder(id + ":deliver")
                                .baseStealth(1)
                                .skipsCombatOnBlock(true)
                                .onBlocked((game, action, blocker) -> {
                                    action.set(Attributes.SKIPS_BLOCKER_LOCK_ON_BLOCK, true);
                                    action.sourceCard()
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    game.reconcile();
                                })
                                .directed((game, action) -> action != null
                                        && action.targetMinion()
                                        .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    View messenger = action.sourceCard().orElse(null);
                                    if (actor == null
                                            || target == null
                                            || messenger == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || target.isAnyContested()
                                            || !isVampire().test(game, target)
                                            || !messenger.isInPlay()
                                            || messenger.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, messenger)
                                            || !messenger.attachedToId().map(actor.id()::equals).orElse(false)
                                            || !LibraryCardSupport.canReceiveEquipmentOrRetainer(
                                            game, messenger, target)) {
                                        return;
                                    }
                                    UUID oldCtrlId = messenger.optionalId(Attributes.CONTROLLER).orElse(null);
                                    UUID newCtrlId = target.controllerId();
                                    messenger.attachedTo().ifPresent(prev -> prev.detachView(messenger));
                                    messenger.set(Attributes.CONTROLLER, newCtrlId);
                                    target.attachView(messenger);
                                    StandardGameActions.gainBloodCapped(target, 1);
                                    actor.set(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, true);
                                    if (oldCtrlId != null && game.hasView(oldCtrlId)) {
                                        game.view().player(oldCtrlId).reconcile();
                                    }
                                    if (newCtrlId != null && !newCtrlId.equals(oldCtrlId) && game.hasView(newCtrlId)) {
                                        game.view().player(newCtrlId).reconcile();
                                    }
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready vampire to receive Ghoul Messenger")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleGhoulMessengerTargets(
                                        av.game(), av.provider().orElse(null), av.subjectId().orElse(null)))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                notAnyContested(),
                                noActiveGameAction()))
                        .usable(providerAttachedToSubject())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && !eligibleGhoulMessengerTargets(game, provider, subject.id()).isEmpty()));
    }

    /**
     * 18. {@code Ghoul Retainer} ({@code 100819}): Ghoul, 2 pool, 2 life, 1 strength.
     * Pre-strike snapshotted resolution is handled by {@code CombatView.resolveGhoulRetainerStrike}
     * ({@code [LSJ 20080210]}); {@code 100819:choose_strike} lets the controller choose between
     * an unused in-range weapon or 1 close-range damage.
     */
    private static CardBuilder ghoulRetainer(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Retainer")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .poolCost(2)
                .life(2)
                .strength(1)
                .gameAction(employRetainerAction(0, 2, 2, null, isMinion(), readyWithPool(2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_strike")
                        .name("Ghoul Retainer: Choose Weapon or 1 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !noActiveGameAction().test(game, subject)
                                    || !notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)
                                    .test(game, subject)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            View host = provider.attachedTo().orElse(null);
                            if (combat == null || host == null
                                    || (combat.step() != CombatStep.CHOOSE_STRIKES
                                    && combat.step() != CombatStep.BEFORE_STRIKES)
                                    || !combat.isCombatant(host.id())) {
                                return false;
                            }
                            return !eligibleGhoulRetainerWeapons(game, combat, host).isEmpty();
                        })
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether Ghoul Retainer uses an unused weapon or inflicts 1 damage")
                                .options(av -> {
                                    Game game = av.game();
                                    View ret = av.provider().orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    View host = ret != null ? ret.attachedTo().orElse(null) : null;
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPTION_DAMAGE, "Inflict 1 damage at close range"));
                                    if (combat != null && host != null && combat.isCombatant(host.id())) {
                                        for (View weapon : eligibleGhoulRetainerWeapons(game, combat, host)) {
                                            items.add(new ArgumentPromptSpec.OptionItem(
                                                    weapon.id().toString(),
                                                    "Use " + cardDisplayName(weapon)));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(ret -> {
                            String opt = av.optionalString(Attributes.OPTION).orElse(null);
                            if (opt != null && !opt.isBlank()) {
                                ret.set(Attributes.GHOUL_RETAINER_CHOICE, opt.trim());
                            }
                        })));
    }

    /**
     * 19. {@code Giuseppe, Gravedigger} ({@code 100833}): Giovanni, unique Mortal, free, 1 life;
     * +1 stealth during actions requiring Necromancy.
     */
    private static CardBuilder giuseppeGravedigger(String id) {
        return CardBuilder.create(id)
                .name("Giuseppe, Gravedigger")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .clan("Giovanni")
                .unique()
                .life(1)
                .attributeEffect(stealthForDisciplineAction(Disciplines.NECROMANCY, "Giuseppe, Gravedigger"))
                .gameAction(employRetainerAction(0, 0, 1, null, vampireOfClan(Clan.GIOVANNI), isReadyAndUnlocked()));
    }

    /**
     * 20. {@code Hatch the Viper} ({@code 100891}): {@code [pro][ser]}/{@code [PRO][SER]}, 1 blood,
     * 1 life; pre-strike snapshotted 1 ({@code [pro][ser]}) or 2 ({@code [PRO][SER]}) close-range
     * retainer combat damage + once-per-combat 1-damage prevention.
     */
    private static CardBuilder hatchTheViper(String id) {
        return CardBuilder.create(id)
                .name("Hatch the Viper")
                .type(RETAINER_TYPE)
                .disciplines("pro ser")
                .bloodCost(1)
                .life(1)
                .retainerCombatDamage(1, true, 2, null, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWithAll("pro", "ser"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithAllSuperior("pro", "ser"), readyWithBlood(1)));
    }

    /**
     * 21. {@code Homunculus} ({@code 100932}): {@code [pro]}/{@code [PRO]}, free, 1 life (2 at
     * superior); during any Methuselah's unlock phase, employer may burn 1 blood to unlock.
     */
    private static CardBuilder homunculus(String id) {
        return CardBuilder.create(id)
                .name("Homunculus")
                .type(RETAINER_TYPE)
                .disciplines("pro")
                .life(1)
                .superiorLife(2)
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("pro"), isReadyAndUnlocked()))
                .gameAction(employRetainerAction(0, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("pro"), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Homunculus: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction(),
                                isReady(),
                                isLocked(),
                                canPayBlood(1)))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.subject().ifPresent(employer -> {
                            StandardGameActions.payBlood(employer, 1);
                            employer.set(Attributes.LOCKED, false);
                            game.reconcile();
                        })));
    }

    /**
     * 22. {@code Ilomba} ({@code 100956}): Laibon, Animal, free, 1 life, max 1 per minion.
     * Redirects life/burn losses to employer; provides optional {@code 100956:damage_order} during
     * simultaneous damage resolution ({@code [LSJ 20090617-2]}).
     */
    private static CardBuilder ilomba(String id) {
        return CardBuilder.create(id)
                .name("Ilomba")
                .type(RETAINER_TYPE)
                .sect(Sect.LAIBON)
                .subtype(SUBTYPE_ANIMAL)
                .life(1)
                .maxOnePerMinion()
                .hostTakesRetainerLoss()
                .gameAction(employOnAnyMinion(id, 1, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked(), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":damage_order")
                        .name("Ilomba: Choose Simultaneous Damage Resolution Order")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !noActiveGameAction().test(game, subject)
                                    || !notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)
                                    .test(game, subject)) {
                                return false;
                            }
                            UUID hostId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (hostId == null || combat == null
                                    || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                return false;
                            }
                            boolean hasIlombaPacket = combat.pendingDamagePackets().stream()
                                    .anyMatch(p -> p.remaining() > 0 && provider.id().equals(p.targetMinionId()));
                            boolean hasHostPacket = combat.pendingDamagePackets().stream()
                                    .anyMatch(p -> p.remaining() > 0 && hostId.equals(p.targetMinionId()));
                            return hasIlombaPacket && hasHostPacket;
                        })
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to resolve damage to Ilomba or its employer first")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_ILOMBA_FIRST, "Resolve damage to Ilomba first"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_HOST_FIRST, "Resolve damage to the employer first")))
                                .build())
                        .evaluate((game, av) -> game.view().currentCombat().ifPresent(combat -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse(OPTION_ILOMBA_FIRST);
                            combat.set(Attributes.ILOMBA_DAMAGE_ORDER, choice);
                        })));
    }

    /**
     * 23. {@code Infernal Familiar} ({@code 100978}): {@code [tha]}, Demon, 2 blood, 2 life.
     * Registers follow-up action {@code 100978:choose_familiar} when a vampire controls 2+ active
     * Infernal Familiars ({@code [RTR 20020501]} / {@code [LSJ 20100517]}).
     */
    private static CardBuilder infernalFamiliar(String id) {
        return CardBuilder.create(id)
                .name("Infernal Familiar")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_DEMON)
                .disciplines("tha")
                .bloodCost(2)
                .life(2)
                .gameAction(employRetainerAction(2, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("tha"), readyWithBlood(2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_familiar")
                        .name("Infernal Familiar: Choose Familiar for Investment Counter")
                        .use()
                        .assignable(isVampire())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose which Infernal Familiar receives the investment counter")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> CardRequirements.activeInfernalFamiliars(av.game(), s).stream()
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            View vampire = av.subject().orElse(null);
                            UUID familiarId = parseOptionalUuid(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(null));
                            if (vampire == null || familiarId == null || !game.hasView(familiarId)) {
                                return;
                            }
                            View familiar = game.getView(familiarId);
                            int nextCounters = familiar.optionalInteger(Attributes.COUNTERS, 0) + 1;
                            familiar.set(Attributes.COUNTERS, nextCounters);
                            int capacity = vampire.integerValue(Attributes.CAPACITY, 0).value();
                            if (nextCounters > capacity) {
                                StandardGameActions.burnPermanentToAshHeap(game, vampire);
                            }
                            game.reconcile();
                        }));
    }

    /**
     * 24. {@code J. S. Simmons, Esq.} ({@code 101015}): Unique Mortal, free, 1 life; +1 bleed.
     */
    private static CardBuilder jsSimmonsEsq(String id) {
        return CardBuilder.create(id)
                .name("J. S. Simmons, Esq.")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .unique()
                .life(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(employRetainerAction(0, 0, 1, null, isMinion(), isReadyAndUnlocked()));
    }

    /**
     * 25. {@code Jackal} ({@code 101017}): {@code [ani]}/{@code [ANI]}, Animal, 1 blood, 1 life;
     * if your prey controls a ready uncontested Ministry or Banu Haqim, employer gets +1
     * ({@code [ani]}) or +2 ({@code [ANI]}) stealth.
     */
    private static CardBuilder jackal(String id) {
        return CardBuilder.create(id)
                .name("Jackal")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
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
     * 26. {@code Jackie Therman} ({@code 101018}): Unique Mortal, free, 1 life; 1 optional maneuver
     * each combat.
     */
    private static CardBuilder jackieTherman(String id) {
        return CardBuilder.create(id)
                .name("Jackie Therman")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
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
     * 27. {@code Malajit Chandramouli} ({@code 101148}): non-Camarilla vampire, unique Mortal,
     * 1 pool, 1 life; employer may lock him for +1 stealth; if that action is blocked, burn him
     * immediately before the {@code ACTION_BLOCKED} modifier window ({@code [ANK 20220116]}).
     */
    private static CardBuilder malajitChandramouli(String id) {
        return CardBuilder.create(id)
                .name("Malajit Chandramouli")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .unique()
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null,
                        allOf(isVampire(), hasNotSect(Sect.CAMARILLA)), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Malajit Chandramouli: Lock for +1 Stealth")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Malajit Chandramouli")
                                .onBlockedBeforeCombat((game, action, eff) -> eff
                                        .optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(mal -> StandardGameActions.burnPermanentToAshHeap(game, mal))))
                        .assignable(isMinion())
                        .usable(allOf(isMinion(), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(mal -> mal.set(Attributes.LOCKED, true))));
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private static AttributeEffect deltaEffect(String attribute, int delta, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                int current = parseIntOrZero(value.value());
                return value.alter(Integer.toString(current + delta), description);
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
                if (host == null || host.game() == null || host.controllerId() == null
                        || !host.game().hasView(host.controllerId())) {
                    return false;
                }
                Game game = host.game();
                PlayerView ctrl = game.view().player(host.controllerId());
                if (ctrl == null || ctrl.isOusted()) {
                    return false;
                }
                PlayerView prey = ctrl.prey();
                if (prey == null || prey.isOusted()) {
                    return false;
                }
                UUID preyId = prey.id();
                return game.views().anyMatch(v -> preyId.equals(v.controllerId())
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && (hasClan(Clan.MINISTRY).test(game, v)
                        || hasClan(Clan.BANU_HAQIM).test(game, v)));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = parseIntOrZero(current.value());
                return current.alter(Integer.toString(cur + bonus), "+" + bonus + " stealth from Jackal");
            }
        };
    }

    private static BiPredicate<Game, View> doesNotHaveAttachedCard(String cardId) {
        return (game, s) -> s != null && s.attachedViews().stream()
                .noneMatch(v -> v.isInPlay() && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static List<String> inferiorDisciplinesOf(View vampire) {
        if (vampire == null) {
            return List.of();
        }
        return Disciplines.ALL.stream()
                .filter(d -> CardRequirements.effectiveDisciplineLevel(vampire, d) == DisciplineLevel.INFERIOR)
                .toList();
    }

    private static void appendBoostedDiscipline(View host, String disc) {
        String existing = host.optionalString(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE).orElse("");
        Set<String> items = new LinkedHashSet<>();
        if (!existing.isBlank()) {
            Arrays.stream(existing.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(items::add);
        }
        items.add(disc);
        host.set(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE, String.join(",", items));
    }

    private static View resolveCharnasView(GameActionView av) {
        if (av == null || av.game() == null) {
            return null;
        }
        return av.provider()
                .or(() -> av.optionalId(Attributes.ACTION)
                        .filter(av.game()::hasView)
                        .map(av.game()::getView))
                .orElse(null);
    }

    private static List<UUID> eligibleGhoulMessengerTargets(Game game, View messenger, UUID actorId) {
        if (game == null || messenger == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && (actorId == null || !actorId.equals(v.id()))
                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, messenger, v))
                .map(View::id)
                .toList();
    }

    private static List<View> opposingWeaponsForDumaRafiki(Game game, CombatView combat, UUID hostId) {
        UUID oppId = combat.opposingMinionId(hostId);
        if (oppId == null || !game.hasView(oppId)) {
            return List.of();
        }
        View opp = game.getView(oppId);
        return opp.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }

    private static List<View> eligibleGhoulRetainerWeapons(Game game, CombatView combat, View employer) {
        if (employer.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || employer.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return List.of();
        }
        String roundMarker = combat.id() + ":" + combat.round();
        return employer.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && !att.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                        && !combat.hasUsedWeaponThisRound(att.id())
                        && !roundMarker.equals(
                                att.optionalString(Attributes.RETAINER_USED_WEAPON_ROUND).orElse(null))
                        && !combat.isWeaponIdSuppressedThisRound(att.id())
                        && att.optionalCard().flatMap(Card::weaponDefinition)
                        .filter(w -> !w.oncePerCombat() || !combat.hasUsedWeaponThisCombat(att.id()))
                        .filter(w -> combat.round() >= w.minRound())
                        .filter(w -> w.strike().usableAt(combat.range()))
                        .isPresent())
                .toList();
    }

    private static String cardDisplayName(View view) {
        return view.optionalCard()
                .map(c -> c.get(Card.NAME))
                .filter(n -> n != null && !n.isBlank())
                .orElse("weapon");
    }

    private static UUID parseOptionalUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static int parseIntOrZero(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw.trim());
    }
}
