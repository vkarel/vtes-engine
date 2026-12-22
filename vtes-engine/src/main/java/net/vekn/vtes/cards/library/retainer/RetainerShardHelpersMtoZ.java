package net.vekn.vtes.cards.library.retainer;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToInPlaySubject;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.RETAINER_TYPE;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_ANIMAL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_CHANGELING;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_DEMON;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_GARGOYLE_CREATURE;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_GHOUL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_MAGE;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_MORTAL;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_WRAITH;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.SUBTYPE_ZOMBIE;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.conditionalHostDelta;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.employOnAnyMinion;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.employRetainerAction;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.isActiveReadyRetainer;
import static net.vekn.vtes.cards.library.retainer.RetainerCardHelpers.stealthForDisciplineAction;

/**
 * Standard Retainer library card registrations for alphabetical range M–Z (27 cards:
 * {@code Marijava Ghoul} {@code 101164} through {@code Zombie} {@code 102210}).
 */
public final class RetainerShardHelpersMtoZ {

    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_GARGOYLE = "Gargoyle";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_HARBINGER_OF_SKULLS = "Harbinger of Skulls";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String OPTION_BURN_BLOOD = "BURN_BLOOD";
    private static final String OPTION_BURN_CARTER = "BURN_CARTER";

    private RetainerShardHelpersMtoZ() {
    }

    /**
     * Registers all 27 Retainer cards in alphabetical range M–Z into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card ID
     */
    public static void register(Map<String, Card> cards) {
        add(cards, marijavaGhoul("101164"));
        add(cards, masquer("101182"));
        add(cards, mrWinthrop("101249"));
        add(cards, murderOfCrows("101254"));
        add(cards, narSheptha("101264"));
        add(cards, omaelKuman("101320"));
        add(cards, owlCompanion("101340"));
        add(cards, priestessOfSekhmet("101484"));
        add(cards, raptor("101545"));
        add(cards, ravenSpy("101550"));
        add(cards, razorBat("101556"));
        add(cards, redcapWilder("101576"));
        add(cards, resplendentProtector("101612"));
        add(cards, revenant("101628"));
        add(cards, robertCarter("101644"));
        add(cards, shade("101734"));
        add(cards, shaman("101750"));
        add(cards, spiritualProtector("101853"));
        add(cards, stoneDog("101873"));
        add(cards, swarm("101914"));
        add(cards, szlachtaAssistant("102360"));
        add(cards, szlachtaBodyguard("102361"));
        add(cards, tashaMorgan("101943"));
        add(cards, twistedBloodhound("102344"));
        add(cards, vengefulSpirit("102107"));
        add(cards, wolfCompanion("102191"));
        add(cards, zombie("102210"));
    }

    /**
     * Builds {@code Marijava Ghoul} ({@code 101164}): 2 blood, Ghoul with 2 life; the minion with
     * this retainer gets +1 stealth when attempting an action requiring Presence.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder marijavaGhoul(String id) {
        return CardBuilder.create(id)
                .name("Marijava Ghoul")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .bloodCost(2)
                .life(2)
                .attributeEffect(stealthForDisciplineAction(Disciplines.PRESENCE, "Marijava Ghoul"))
                .gameAction(employRetainerAction(2, 0, 2, null, isMinion(), readyWithBlood(2)));
    }

    /**
     * Builds {@code Masquer} ({@code 101182}): {@code [nec]} Wraith Retainer, cost 1 blood, 1 life
     * ({@code [NEC]} 2 life). Immune to non-aggravated damage, +1 intercept to employer, and
     * controller may burn Masquer while holding impulse during a block attempt where stealth
     * exceeds intercept to give any blocking minion +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masquer(String id) {
        return CardBuilder.create(id)
                .name("Masquer")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .disciplines("nec")
                .bloodCost(1)
                .life(1)
                .superiorLife(2)
                .immuneToNonAggravated()
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("nec"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("nec"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_intercept")
                        .name("Masquer: Burn for +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                noActiveGameAction(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasImpulse()))
                        .usable((game, provider, subject) -> isActiveReadyRetainer(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().currentAction()
                                        .filter(a -> a.blockingMinionId().isPresent()
                                                && a.stealth() > a.intercept())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Mr. Winthrop} ({@code 101249}): Unique mortal with 1 life; employer gets +1
     * intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mrWinthrop(String id) {
        return CardBuilder.create(id)
                .name("Mr. Winthrop")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .unique()
                .life(1)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(0, 0, 1, null, isMinion(), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Murder of Crows} ({@code 101254}): {@code [ani]} Animal Retainer, cost 1 blood,
     * 1 life ({@code [ANI]} 2 life); inflicts 1R damage on the opposing minion each round of combat
     * during normal strike resolution via pre-strike retainer damage snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder murderOfCrows(String id) {
        return CardBuilder.create(id)
                .name("Murder of Crows")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .bloodCost(1)
                .life(1)
                .superiorLife(2)
                .retainerCombatDamage(1, false)
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Nar-Sheptha} ({@code 101264}): Banu Haqim unique wraith Retainer, cost 1 pool,
     * 1 life. While this vampire is in combat, controller gets +2 hand size (dynamic global effect)
     * and opposing minion is considered the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder narSheptha(String id) {
        return CardBuilder.create(id)
                .name("Nar-Sheptha")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .unique()
                .clan(CLAN_BANU_HAQIM)
                .poolCost(1)
                .life(1)
                .attributeEffect(LibraryActionModifiers.narShepthaCombatHandSizeBonus())
                .gameAction(employRetainerAction(0, 1, 1, null,
                        vampireOfClan(Clan.BANU_HAQIM), readyWithPool(1)));
    }

    /**
     * Builds {@code Omael Kuman} ({@code 101320}): Banu Haqim unique ghoul with 1 life, 1 pool;
     * employer can burn 1 blood before range is determined during round 1 to set range (blocked if
     * range has already been set this round per {@code [RTR 19970630]} and {@code [PIB 20120214]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder omaelKuman(String id) {
        BiPredicate<Game, View> round1BeforeRange = allOf(
                isCombatant(),
                inCombatStep(CombatStep.BEFORE_RANGE),
                canPayBlood(1),
                (game, s) -> game != null && game.view().currentCombat()
                        .map(c -> c.round() == 1 && !c.isRangeSetThisRound())
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Omael Kuman")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan(CLAN_BANU_HAQIM)
                .unique()
                .poolCost(1)
                .life(1)
                .gameAction(employRetainerAction(0, 1, 1, null,
                        vampireOfClan(Clan.BANU_HAQIM), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_close")
                        .name("Omael Kuman: Burn 1 Blood to Set Range Close")
                        .inPlayProvidedAbility()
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
                        .inPlayProvidedAbility()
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
     * Builds {@code Owl Companion} ({@code 101340}): {@code [ani]} Animal Retainer, free, 1 life
     * ({@code [ANI]} 2 life); while employer is in combat, opposing minion's controller plays with
     * an open hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder owlCompanion(String id) {
        return CardBuilder.create(id)
                .name("Owl Companion")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .life(1)
                .superiorLife(2)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.OPEN_OPPONENT_HAND_IN_COMBAT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current.alter("true", "Owl Companion");
                    }
                })
                .gameAction(employRetainerAction(0, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), isReadyAndUnlocked()))
                .gameAction(employRetainerAction(0, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Priestess of Sekhmet} ({@code 101484}): Ministry mortal Retainer, cost 1 blood,
     * 1 life (max 1 per minion). This Ministry gets +1 bleed against a Methuselah who controls a
     * ready Camarilla vampire; while employer is bleeding, Camarilla vampires get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder priestessOfSekhmet(String id) {
        BiPredicate<Game, View> noPriestessYet = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay()
                                && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));

        return CardBuilder.create(id)
                .name("Priestess of Sekhmet")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .clan(CLAN_MINISTRY)
                .bloodCost(1)
                .life(1)
                .maxOnePerMinion()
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
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (host == null || host.game() == null
                                || !hasClan(Clan.MINISTRY).test(host.game(), host)) {
                            return current;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.BLEED
                                || !host.id().equals(action.actingMinionId())) {
                            return current;
                        }
                        UUID targetPlayerId = action.effectiveTargetPlayerId().orElse(null);
                        if (targetPlayerId == null) {
                            return current;
                        }
                        boolean targetControlsCam = host.game().views().anyMatch(v -> !v.isAnyContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && vampireOfSect(Sect.CAMARILLA).test(host.game(), v));
                        if (!targetControlsCam) {
                            return current;
                        }
                        int cur = current.value() != null && !current.value().isBlank()
                                ? Integer.parseInt(current.value())
                                : 0;
                        return current.alter(Integer.toString(cur + 1), "+1 bleed from Priestess of Sekhmet");
                    }
                })
                .actionModifier(new ActionModifier() {
                    @Override
                    public int actorInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (action == null || actor == null || source == null
                                || action.actionKind() != ActionKind.BLEED
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return isVampire().test(game, blocker)
                                && hasSect(Sect.CAMARILLA).test(game, blocker)
                                ? -1
                                : 0;
                    }
                })
                .gameAction(employRetainerAction(1, 0, 1, null,
                        vampireOfClan(Clan.MINISTRY), allOf(readyWithBlood(1), noPriestessYet)));
    }

    /**
     * Builds {@code Raptor} ({@code 101545}): {@code [ani]} Animal Retainer, cost 2 blood, 1 life;
     * +1 intercept to employer, and at {@code [ANI]} opposing minion's controller gets -1 hand size
     * while employer is in combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder raptor(String id) {
        return CardBuilder.create(id)
                .name("Raptor")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .bloodCost(2)
                .life(1)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .attributeEffect(LibraryActionModifiers.raptorOpposingHandSizePenalty())
                .gameAction(employRetainerAction(2, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(2)))
                .gameAction(employRetainerAction(2, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(2)));
    }

    /**
     * Builds {@code Raven Spy} ({@code 101550}): {@code [ani]} Animal Retainer, cost 1 blood, 1
     * life ({@code [ANI]} 2 life); employer gets +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ravenSpy(String id) {
        return CardBuilder.create(id)
                .name("Raven Spy")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .bloodCost(1)
                .life(1)
                .superiorLife(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Razor Bat} ({@code 101556}): Gargoyle, 2 pool, Gargoyle creature with 2 life;
     * Gargoyle host gets +1 intercept and inflicts 1R damage during initial strike resolution each
     * round via pre-strike snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder razorBat(String id) {
        return CardBuilder.create(id)
                .name("Razor Bat")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GARGOYLE_CREATURE)
                .clan(CLAN_GARGOYLE)
                .poolCost(2)
                .life(2)
                .attributeEffect(conditionalHostDelta(
                        Attributes.INTERCEPT, 1, "+1 intercept from Razor Bat", hasClan(Clan.GARGOYLE)))
                .retainerCombatDamage(1, false, 0, CLAN_GARGOYLE, false)
                .gameAction(employRetainerAction(0, 2, 2, null,
                        vampireOfClan(Clan.GARGOYLE), readyWithPool(2)));
    }

    /**
     * Builds {@code Redcap Wilder} ({@code 101576}): {@code [myt]} Changeling Retainer, cost 2
     * blood ({@code [MYT]} 1 blood via {@code bloodCostDelta(-1)}), 2 life. Vampires with capacity
     * less than 7 must burn 1 blood to attempt to block the employer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redcapWilder(String id) {
        return CardBuilder.create(id)
                .name("Redcap Wilder")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_CHANGELING)
                .disciplines("myt")
                .bloodCost(2)
                .life(2)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodCost(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (actor == null || source == null
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() < 7
                                ? 1
                                : 0;
                    }
                })
                .gameAction(employRetainerAction(2, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("myt"), readyWithBlood(2)))
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("myt"), readyWithBlood(1))
                        .bloodCostDelta(-1));
    }

    /**
     * Builds {@code Resplendent Protector} ({@code 101612}): Toreador, Mortal with 1 life;
     * employer may prevent 1 damage each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder resplendentProtector(String id) {
        return CardBuilder.create(id)
                .name("Resplendent Protector")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .clan(CLAN_TOREADOR)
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
                .gameAction(employRetainerAction(0, 0, 1, null,
                        vampireOfClan(Clan.TOREADOR), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Revenant} ({@code 101628}): Tzimisce, Ghoul with 2 life, cost 1 blood; the
     * employer gets +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revenant(String id) {
        return CardBuilder.create(id)
                .name("Revenant")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan(CLAN_TZIMISCE)
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan(Clan.TZIMISCE), readyWithBlood(1)));
    }

    /**
     * Builds {@code Robert Carter} ({@code 101644}): 1 blood, Unique ghoul with 1 life; the vampire
     * with this retainer gets +2 bleed; mandatory unlock-phase choice for employer to burn 1 blood
     * or burn Robert Carter.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder robertCarter(String id) {
        String unlockId = id + ":unlock";
        return CardBuilder.create(id)
                .name("Robert Carter")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .unique()
                .bloodCost(1)
                .life(1)
                .attributeEffect(conditionalHostDelta(
                        Attributes.BLEED_AMOUNT, 2, "+2 bleed from Robert Carter", isVampire()))
                .gameAction(employRetainerAction(1, 0, 1, null, isMinion(), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockId)
                        .name("Robert Carter: Burn 1 Blood or Burn Robert Carter")
                        .use()
                        .mandatory()
                        .inPlayProvidedAbility()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether Robert Carter's employer burns 1 blood"
                                        + " or Robert Carter is burned")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>(2);
                                    boolean canPay = av.provider()
                                            .flatMap(View::attachedTo)
                                            .map(emp -> emp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .orElse(false);
                                    if (canPay) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                OPTION_BURN_BLOOD, "Employer burns 1 blood"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPTION_BURN_CARTER, "Burn Robert Carter"));
                                    return items;
                                })
                                .build())
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveReadyRetainer(game, provider)
                                && !provider.isUsedThisTurn(unlockId)
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(carter -> {
                            carter.markUsedThisTurn(unlockId);
                            String choice = av.optionalString(Attributes.OPTION).orElse(OPTION_BURN_CARTER);
                            View emp = carter.attachedTo().orElse(null);
                            if (OPTION_BURN_BLOOD.equals(choice)
                                    && emp != null
                                    && emp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(emp, 1);
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, carter);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Shade} ({@code 101734}): {@code [obt]} Demon Retainer, cost 1 blood, 2 life
     * ({@code [OBT]} 3 life); inflicts 1 close-range damage during normal strike resolution each
     * round via pre-strike snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shade(String id) {
        return CardBuilder.create(id)
                .name("Shade")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_DEMON)
                .disciplines("obt")
                .bloodCost(1)
                .life(2)
                .superiorLife(3)
                .retainerCombatDamage(1, true)
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Shaman} ({@code 101750}): Laibon, 1 blood, Unique mage with 2 life; this Laibon
     * gets +1 intercept; when acting, this Laibon can shuffle Shaman into owner's library for +1
     * stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shaman(String id) {
        return CardBuilder.create(id)
                .name("Shaman")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MAGE)
                .sect(Sect.LAIBON)
                .unique()
                .bloodCost(1)
                .life(2)
                .attributeEffect(conditionalHostDelta(
                        Attributes.INTERCEPT, 1, "+1 intercept from Shaman", hasSect(Sect.LAIBON)))
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfSect(Sect.LAIBON), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Shaman: Shuffle Into Library for +1 Stealth")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shaman"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(vampireOfSect(Sect.LAIBON), isActingMinion()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.provider().ifPresent(
                                shaman -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, shaman))));
    }

    /**
     * Builds {@code Spiritual Protector} ({@code 101853}): Giovanni unique wraith Retainer, cost
     * 3 blood, 1 life. Immune to non-aggravated damage; minions blocking or blocked by employer
     * cannot use equipment during the resulting combat (enforced dynamically across all equipment
     * in {@code CombatStateSupport#isEquipmentForbidden}, exempting retainers per
     * {@code [RTR 19960112]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritualProtector(String id) {
        return CardBuilder.create(id)
                .name("Spiritual Protector")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .unique()
                .clan(CLAN_GIOVANNI)
                .bloodCost(3)
                .life(1)
                .immuneToNonAggravated()
                .gameAction(employRetainerAction(3, 0, 1, null,
                        vampireOfClan(Clan.GIOVANNI), readyWithBlood(3)));
    }

    /**
     * Builds {@code Stone Dog} ({@code 101873}): Gargoyle, 3 pool, Gargoyle creature with 4 life;
     * Gargoyle employer can enter combat with another Methuselah's ready minion as a D action;
     * inflicts 1 close-range damage during initial strike resolution each round via pre-strike
     * snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stoneDog(String id) {
        BiPredicate<Game, View> otherPlayerReadyMinion = (game, v) -> !v.isAnyContested()
                && isMinion().test(game, v)
                && isReady().test(game, v);
        return CardBuilder.create(id)
                .name("Stone Dog")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GARGOYLE_CREATURE)
                .clan(CLAN_GARGOYLE)
                .poolCost(3)
                .life(4)
                .retainerCombatDamage(1, true, 0, CLAN_GARGOYLE, false)
                .gameAction(employRetainerAction(0, 3, 4, null,
                        vampireOfClan(Clan.GARGOYLE), readyWithPool(3)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Stone Dog: Enter Combat")
                        .action(ActionDefinition.builder(id + ":rush")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by another Methuselah"
                                        + " to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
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
                        .assignable(vampireOfClan(Clan.GARGOYLE))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(
                                        v -> otherPlayerReadyMinion.test(game, v)
                                                && !s.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject()));
    }

    /**
     * Builds {@code Swarm} ({@code 101914}): Laibon animal Retainer, cost 1 blood, 1 life, max 1
     * per minion, torpor-active. Put on any ready minion (+1 stealth D action if controlled by
     * another Methuselah); if blocked, attaches immediately to the acting minion before the
     * {@code ACTION_BLOCKED} window with no cost paid ({@code [ANK 20220116]}). During host's
     * unlock phase, burns 1 life if above 1 life, otherwise steals 1 blood/life (sending 0-life
     * Imbued hosts to {@link Region#INCAPACITATED}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swarm(String id) {
        String unlockId = id + ":unlock";
        ActionDefinition.BlockedHandler onBlocked = (game, action, blocker) -> {
            View actor = action.actingMinion();
            action.sourceCard().ifPresent(swarm -> {
                if (actor == null
                        || !actor.isInPlay()
                        || actor.isAnyContested()
                        || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, swarm, actor)) {
                    if (swarm.region() != Region.ASH_HEAP && swarm.region() != Region.REMOVED) {
                        StandardGameActions.burnPermanentToAshHeap(game, swarm);
                    }
                    return;
                }
                swarm.set(Attributes.CONTROLLER, actor.controllerId());
                swarm.set(Attributes.LIFE, 1);
                swarm.set(Attributes.STARTING_LIFE, 1);
                swarm.moveTo(Region.IN_PLAY);
                actor.attachView(swarm);
                game.checkContest(swarm);
                GameEventHandler.dispatchTriggersNow(
                        game, TriggerContext.of(TriggerType.CARD_ENTER_PLAY, swarm.id()));
                game.reconcile();
            });
        };

        return CardBuilder.create(id)
                .name("Swarm")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .sect(Sect.LAIBON)
                .bloodCost(1)
                .life(1)
                .maxOnePerMinion()
                .retainerTorporActive()
                .gameAction(employOnAnyMinion(id, 1, vampireOfSect(Sect.LAIBON), readyWithBlood(1), onBlocked))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockId)
                        .name("Swarm: Burn 1 Life or Steal 1 Blood/Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && !provider.isUsedThisTurn(unlockId)
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && subject.id().equals(host.controllerId())
                                                && providerAttachedToInPlaySubject().test(game, provider, host))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(swarm -> {
                            swarm.markUsedThisTurn(unlockId);
                            View host = swarm.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()) {
                                return;
                            }
                            int life = swarm.optionalInteger(Attributes.LIFE, 1);
                            if (life > 1) {
                                swarm.set(Attributes.LIFE, life - 1);
                            } else {
                                boolean hostIsVamp = isVampire().test(game, host);
                                String attr = hostIsVamp ? Attributes.BLOOD : Attributes.LIFE;
                                int cur = host.optionalInteger(attr, 0);
                                if (cur >= 1) {
                                    host.set(attr, cur - 1);
                                    swarm.set(Attributes.LIFE, life + 1);
                                    if (!hostIsVamp && cur - 1 <= 0) {
                                        if (isImbued().test(game, host)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                                        } else {
                                            StandardGameActions.burnPermanentToAshHeap(game, host);
                                        }
                                    }
                                }
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Szlachta Assistant} ({@code 102360}): Tzimisce Ghoul Retainer, free, 2 life.
     * Employer can burn this retainer to reduce the cost of a ghoul ally requiring a Tzimisce they
     * recruit by 2 blood or pool (registered both as an {@link CostModifier.AlternateCostSource}
     * for announcement affordability and as a {@code PAY_COST} alternate payment action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder szlachtaAssistant(String id) {
        return CardBuilder.create(id)
                .name("Szlachta Assistant")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan(CLAN_TZIMISCE)
                .life(2)
                .alternateCostSource(szlachtaAssistantAlternateCostSource(id))
                .gameAction(employRetainerAction(0, 0, 2, null,
                        vampireOfClan(Clan.TZIMISCE), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_cost")
                        .name("Szlachta Assistant: Reduce Ghoul Ally Cost (-2)")
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || game.view().currentWindow() != GameWindow.PAY_COST) {
                                return false;
                            }
                            GameActionView payCost = CardCostCalculator.findActivePayCostView(game).orElse(null);
                            if (payCost == null) {
                                return false;
                            }
                            UUID employerId = provider.attachedToId().orElse(null);
                            UUID payingMinionId = payCost.optionalId(Attributes.COST_PAYING_MINION).orElse(null);
                            if (employerId == null || !employerId.equals(payingMinionId)) {
                                return false;
                            }
                            ActionView targetAction = payCost.optionalId(Attributes.COST_TARGET_ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElse(null);
                            if (targetAction != null && targetAction.actionKind() != ActionKind.RECRUIT) {
                                return false;
                            }
                            Card sourceCard = payCost.optionalId(Attributes.COST_SOURCE_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .flatMap(View::optionalCard)
                                    .orElse(null);
                            if (!isTzimisceGhoulAlly(sourceCard)) {
                                return false;
                            }
                            return payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0
                                    || payCost.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0;
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            GameActionView payCost = CardCostCalculator.findActivePayCostView(game).orElse(null);
                            if (!(provider instanceof CardView cv) || payCost == null) {
                                return;
                            }
                            int remBlood = payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
                            int remPool = payCost.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int reduceBlood = Math.min(2, remBlood);
                            int reducePool = Math.min(2 - reduceBlood, remPool);
                            StandardGameActions.burnPermanentToAshHeap(game, cv);
                            CardCostCalculator.reduceRemainingCost(game, reduceBlood, reducePool);
                        }));
    }

    private static boolean isTzimisceGhoulAlly(Card card) {
        return card != null
                && card.isAlly()
                && card.hasSubtype(SUBTYPE_GHOUL)
                && CLAN_TZIMISCE.equalsIgnoreCase(card.get(Card.CLAN));
    }

    private static CostModifier.AlternateCostSource szlachtaAssistantAlternateCostSource(String cardId) {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                if (context == null
                        || context.game() == null
                        || context.payingMinion() == null
                        || context.actionType() != GameActionType.ACTION
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || !isTzimisceGhoulAlly(context.card())) {
                    return 0;
                }
                Game game = context.game();
                if (context.gameActionDefinition() != null) {
                    Optional<ActionDefinition> actionDef = game.actionDefinitions()
                            .findById(context.gameActionDefinition().id());
                    if (actionDef.isPresent() && actionDef.get().actionKind() != ActionKind.RECRUIT) {
                        return 0;
                    }
                }
                View minion = context.payingMinion();
                long attachedCount = minion.attachedViews().stream()
                        .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && isActiveReadyRetainer(game, v))
                        .count();
                if (attachedCount <= 0) {
                    return 0;
                }
                long totalInPlay = game.views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v)
                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
                if (totalInPlay <= 0) {
                    return 0;
                }
                long totalBudget = attachedCount * 2L;
                return totalBudget >= totalInPlay ? (int) (totalBudget / totalInPlay) : 1;
            }
        };
    }

    /**
     * Builds {@code Szlachta Bodyguard} ({@code 102361}): Tzimisce Ghoul Retainer, cost 1 blood,
     * 2 life. Employer can lock it to prevent 1 damage in combat (choosing packet if multiple
     * eligible packets exist); controller can burn it to fail an action directed at a minion they
     * control (forbidden during {@link ActionState#BLOCK_ATTEMPT} per {@code [ANK 20260316]} and
     * resolved via {@link ActionView#failFromEffect()} so NRA applies per {@code [ANK 20211015]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder szlachtaBodyguard(String id) {
        return CardBuilder.create(id)
                .name("Szlachta Bodyguard")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .clan(CLAN_TZIMISCE)
                .bloodCost(1)
                .life(2)
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan(Clan.TZIMISCE), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent")
                        .name("Szlachta Bodyguard: Lock to Prevent 1 Damage")
                        .use()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a damage packet to prevent 1 damage from")
                                .options(av -> szlachtaBodyguardEligiblePackets(av.game(), av.provider().orElse(null))
                                        .stream()
                                        .map(p -> new ArgumentPromptSpec.OptionItem(
                                                Integer.toString(p.packetId()),
                                                formatDamagePacketLabel(p)))
                                        .toList())
                                .build()
                                .when(av -> szlachtaBodyguardEligiblePackets(
                                        av.game(), av.provider().orElse(null)).size() > 1))
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                noActiveGameAction(),
                                hasCombatImpulse()))
                        .usable((game, provider, subject) -> isActiveReadyRetainer(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !szlachtaBodyguardEligiblePackets(game, provider).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            List<DamagePacket> eligible = szlachtaBodyguardEligiblePackets(game, provider);
                            if (combat == null || eligible.isEmpty()) {
                                return;
                            }
                            DamagePacket targetPkt = av.optionalString(Attributes.OPTION)
                                    .flatMap(raw -> findPacketById(eligible, raw))
                                    .orElse(eligible.getFirst());
                            provider.set(Attributes.LOCKED, true);
                            combat.applyExternalPrevention(targetPkt.packetId(), 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Szlachta Bodyguard: Burn to Fail Directed Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> {
                            if (!isActiveReadyRetainer(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(ActionView::isDirected)
                                    .filter(a -> a.state() == ActionState.MODIFY_ACTION
                                            || a.state() == ActionState.SELECT_BLOCKERS)
                                    .filter(a -> isActionDirectedAtControlledMinion(game, a, subject.id()))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (!(provider instanceof CardView cv)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, cv);
                            game.view().currentAction().ifPresent(ActionView::failFromEffect);
                        }));
    }

    private static List<DamagePacket> szlachtaBodyguardEligiblePackets(Game game, View provider) {
        if (game == null || provider == null) {
            return List.of();
        }
        UUID employerId = provider.attachedToId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (employerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return List.of();
        }
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && p.onlyPreventableByDisciplines() == null
                        && !p.onlyEquipmentOrStrikePreventable()
                        && employerId.equals(p.targetMinionId()))
                .toList();
    }

    private static Optional<DamagePacket> findPacketById(List<DamagePacket> packets, String rawId) {
        try {
            int chosenId = Integer.parseInt(rawId.trim());
            return packets.stream().filter(p -> p.packetId() == chosenId).findFirst();
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    private static String formatDamagePacketLabel(DamagePacket packet) {
        String kind = packet.damageType() == DamageType.AGGRAVATED ? "aggravated" : "normal";
        return packet.remaining() + " " + kind + " damage (#" + packet.packetId() + ")";
    }

    private static boolean isActionDirectedAtControlledMinion(Game game, ActionView action, UUID controllerId) {
        Optional<View> target = action.targetMinion()
                .or(() -> action.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> isMinion().test(game, v)));
        return target.map(tm -> controllerId.equals(tm.controllerId())).orElse(false);
    }

    /**
     * Builds {@code Tasha Morgan} ({@code 101943}): Unique mortal with 1 life; employer gets +1
     * bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tashaMorgan(String id) {
        return CardBuilder.create(id)
                .name("Tasha Morgan")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_MORTAL)
                .unique()
                .life(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(employRetainerAction(0, 0, 1, null, isMinion(), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Twisted Bloodhound} ({@code 102344}): Path of Caine Ghoul Retainer, cost 1
     * pool, 3 life; employer can enter combat with a ready uncontested minion controlled by another
     * Methuselah as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder twistedBloodhound(String id) {
        BiPredicate<Game, View> eligibleTarget = (game, v) -> !v.isAnyContested()
                && isReady().test(game, v);
        return CardBuilder.create(id)
                .name("Twisted Bloodhound")
                .type(RETAINER_TYPE)
                .path("Caine")
                .subtype(SUBTYPE_GHOUL)
                .poolCost(1)
                .life(3)
                .gameAction(employRetainerAction(0, 1, 3, null,
                        allOf(isVampire(), hasPath("Caine")), readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Twisted Bloodhound: Enter Combat")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(eligibleTarget))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(
                                        v -> isMinion().test(game, v)
                                                && eligibleTarget.test(game, v)
                                                && !s.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject()));
    }

    /**
     * Builds {@code Vengeful Spirit} ({@code 102107}): Harbinger of Skulls, 1 blood, Wraith with
     * 2 life; employer gets +1 bleed; inflicts 1 close-range damage during normal strike resolution
     * via pre-strike snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vengefulSpirit(String id) {
        return CardBuilder.create(id)
                .name("Vengeful Spirit")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .clan(CLAN_HARBINGER_OF_SKULLS)
                .bloodCost(1)
                .life(2)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .retainerCombatDamage(1, true)
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan(Clan.HARBINGER_OF_SKULLS), readyWithBlood(1)));
    }

    /**
     * Builds {@code Wolf Companion} ({@code 102191}): {@code [ani]} Animal Retainer, cost 1 blood,
     * 2 life ({@code [ANI]} 3 life); inflicts 1 close-range damage during strike resolution each
     * round via pre-strike snapshotting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wolfCompanion(String id) {
        return CardBuilder.create(id)
                .name("Wolf Companion")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ANIMAL)
                .disciplines("ani")
                .bloodCost(1)
                .life(2)
                .superiorLife(3)
                .retainerCombatDamage(1, true)
                .gameAction(employRetainerAction(1, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ani"), readyWithBlood(1)))
                .gameAction(employRetainerAction(1, 0, 3, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ani"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Zombie} ({@code 102210}): Giovanni, 1 blood, Zombie with 2 life; inflicts 1
     * close-range damage during normal strike resolution via pre-strike snapshotting; employer
     * vampire can burn Zombie as a +1 stealth action to gain 2 blood (verifying Zombie is still in
     * play, uncontested, unsuppressed, and attached to the acting vampire at resolution).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder zombie(String id) {
        return CardBuilder.create(id)
                .name("Zombie")
                .type(RETAINER_TYPE)
                .subtype(SUBTYPE_ZOMBIE)
                .clan(CLAN_GIOVANNI)
                .bloodCost(1)
                .life(2)
                .retainerCombatDamage(1, true)
                .gameAction(employRetainerAction(1, 0, 2, null,
                        vampireOfClan(Clan.GIOVANNI), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":consume")
                        .name("Zombie: Burn to Gain 2 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":consume")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View emp = action.actingMinion();
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(z -> z.isInPlay()
                                                    && !z.isAnyContested()
                                                    && !CombatModifier.isPermanentSuppressed(game, z)
                                                    && z.attachedToId().map(emp.id()::equals).orElse(false))
                                            .ifPresent(z -> {
                                                StandardGameActions.burnPermanentToAshHeap(game, z);
                                                StandardGameActions.gainBloodCapped(emp, 2);
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerAttachedToSubject()));
    }
}
