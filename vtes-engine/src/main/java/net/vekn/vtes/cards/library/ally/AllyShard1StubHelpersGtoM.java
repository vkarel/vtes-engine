package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Ally Shard 1 registrations for cards {@code 100875} ({@code Gypsies}) through
 * {@code 102386} ({@code Mulher de Branco}) — 22 Ally library cards.
 */
public final class AllyShard1StubHelpersGtoM {

    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";
    private static final String SUBTYPE_WRAITH = "Wraith";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_DEMON = "Demon";
    private static final String SUBTYPE_CHANGELING = "Changeling";
    private static final String SUBTYPE_MUMMY = "Mummy";
    private static final String SUBTYPE_MAGE = "Mage";
    private static final String SUBTYPE_OPERATION_ANTIGEN = "Operation Antigen";

    private static final String CARD_ID_INFERNAL_SERVITOR = "100981";
    private static final String CARD_ID_MARIJAVA_THUGGEE = "101165";
    private static final String CARD_ID_MULHER_DE_BRANCO = "102386";

    private static final String MULHER_ENTER_PLAY_HANDLED = "mulherEnterPlayHandled";

    private AllyShard1StubHelpersGtoM() {
    }

    /**
     * Registers all 22 Ally library cards from {@code 100875} ({@code Gypsies}) through
     * {@code 102386} ({@code Mulher de Branco}).
     *
     * @param cards destination card registry keyed by KRCG card ID
     */
    public static void registerAll(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, gypsies("100875"));
        add(cards, harzomatuili("100890"));
        add(cards, heartrender("102327"));
        add(cards, hellhound("100911"));
        add(cards, heraldOfTopheth("100912"));
        add(cards, hexaped("100914"));
        add(cards, highTop("100929"));
        add(cards, iara("102382"));
        add(cards, impundulu("100966"));
        add(cards, infernalServitor(CARD_ID_INFERNAL_SERVITOR));
        add(cards, informant("100983"));
        add(cards, kherebutu("101047"));
        add(cards, theKnights("101063"));
        add(cards, leonardoMortician("101094"));
        add(cards, loyalStreetGang("101129"));
        add(cards, marijavaThuggee(CARD_ID_MARIJAVA_THUGGEE));
        add(cards, mehemetAhlIBatin("101194"));
        add(cards, memberOfTheEntourage("101197"));
        add(cards, michaelHarrisTheIncinerator("102239"));
        add(cards, moiseKasavubu("101231"));
        add(cards, muddledVampireHunter("101250"));
        add(cards, mulherDeBranco(CARD_ID_MULHER_DE_BRANCO));
    }

    // =========================================================================
    // 1. 100875 — Gypsies
    // =========================================================================

    private static CardBuilder gypsies(String id) {
        return AllyCardHelpers.allyBase(id, "Gypsies", SUBTYPE_MORTAL, 1, 1, 1, true, Clan.GANGREL, 0, 3,
                        vampireOfClan(Clan.GANGREL), readyWithPool(3))
                .banned()
                .attributeEffect(Attributes.STEALTH, 1);
    }

    // =========================================================================
    // 2. 100890 — Harzomatuili
    // =========================================================================

    private static CardBuilder harzomatuili(String id) {
        BiPredicate<Game, View> controlsReadyCardinalOrRegent = (game, s) -> s != null
                && controlsReadyVampireMatching(game, s.controllerId(), hasAnyTitle(Title.CARDINAL, Title.REGENT));
        return AllyCardHelpers.allyBase(id, "Harzomatuili", SUBTYPE_WEREWOLF, 4, 2, 0, true, null, 0, 5,
                        isMinion(), allOf(readyWithPool(5), controlsReadyCardinalOrRegent))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Harzomatuili: Burn 1 Life for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Harzomatuili")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    if (!isActiveInPlayAlly(game, ally)) {
                                        return;
                                    }
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    action.set(Attributes.HARZOMATUILI_USED, true);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isBlockingMinion(),
                                (game, s) -> isActiveInPlayAlly(game, s)
                                        && s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentAction()
                                        .map(a -> a.isDirected()
                                                && !a.optionalBoolean(Attributes.HARZOMATUILI_USED, false))
                                        .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    // =========================================================================
    // 3. 102327 — Heartrender
    // =========================================================================

    private static CardBuilder heartrender(String id) {
        return CardBuilder.create(id)
                .name("Heartrender")
                .type(AllyCardHelpers.ALLY_TYPE)
                .path("Death and the Soul")
                .subtype(SUBTYPE_WRAITH)
                .life(1)
                .strength(1)
                .bleed(1)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_ally_or_retainer")
                        .name("Heartrender: Remove from Game to Burn Ally or Retainer")
                        .action(ActionDefinition.builder(id + ":burn_ally_or_retainer")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View heartrender = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, heartrender)) {
                                        return;
                                    }
                                    View target = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(t -> isEligibleHeartrenderTarget(heartrender, t))
                                            .orElse(null);
                                    if (target == null) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, target);
                                    game.queue().push(Events.changeMinionRegion(
                                            heartrender.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-wraith non-zombie ally or retainer to burn")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(target -> isEligibleHeartrenderTarget(actor, target))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, actor) -> game.views()
                                        .anyMatch(target -> isEligibleHeartrenderTarget(actor, target))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isEligibleHeartrenderTarget(View actor, View target) {
        if (actor == null || target == null || target.id().equals(actor.id())
                || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        return target.optionalCard()
                .map(c -> (c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        && !StandardGameActions.isWraithOrZombieCard(c))
                .orElse(false);
    }

    // =========================================================================
    // 4. 100911 — Hellhound
    // =========================================================================

    private static CardBuilder hellhound(String id) {
        return AllyCardHelpers.allyBase(id, "Hellhound", SUBTYPE_GHOUL, 2, 1, 0, false, null, 0, 2,
                        isMinion(), readyWithPool(2))
                .cannotAct()
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    // =========================================================================
    // 5. 100912 — Herald of Topheth
    // =========================================================================

    private static CardBuilder heraldOfTopheth(String id) {
        return AllyCardHelpers.allyBase(id, "Herald of Topheth", SUBTYPE_DEMON, 5, 3, 1, false, Clan.BAALI, 0, 3,
                        vampireOfClan(Clan.BAALI), readyWithPool(3))
                .infernal()
                .attributeEffect(flightAttributeEffect("Herald of Topheth"))
                .playDisciplineCardsAsVampire("dai,pot,pre", 5)
                .gameAction(net.vekn.vtes.effects.standard.StandardCardFollowUpActions
                        .allyEnterCombatAction(false, null, 0, 0, true))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    // =========================================================================
    // 6. 100914 — Hexaped
    // =========================================================================

    private static CardBuilder hexaped(String id) {
        return AllyCardHelpers.allyBase(id, "Hexaped", null, 3, 1, 0, false, Clan.TREMERE_ANTITRIBU, 0, 1,
                        vampireOfClan(Clan.TREMERE_ANTITRIBU), readyWithPool(1))
                .gameAction(GameActionDefinitionBuilder.create(id + ":link_counter")
                        .name("Hexaped: Give Link Counter (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":link_counter")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View hexaped = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, hexaped)) {
                                        return;
                                    }
                                    PlayerView targetPlayer = action.targetPlayer()
                                            .filter(p -> !p.isOusted())
                                            .orElse(null);
                                    if (targetPlayer == null) {
                                        return;
                                    }
                                    hexaped.optionalId(Attributes.RECRUITED_BY_MINION).ifPresent(recruiterId -> {
                                        String existing = targetPlayer
                                                .optionalString(Attributes.HEXAPED_LINK_RECRUITER)
                                                .orElse("");
                                        String updated = existing.isBlank()
                                                ? recruiterId.toString()
                                                : existing + "," + recruiterId;
                                        targetPlayer.set(Attributes.HEXAPED_LINK_RECRUITER, updated);
                                    });
                                    game.queue().push(Events.changeMinionRegion(
                                            hexaped.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah to receive a link counter")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.view().players().stream().anyMatch(p -> !p.isOusted())))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    // =========================================================================
    // 7. 100929 — High Top
    // =========================================================================

    private static CardBuilder highTop(String id) {
        return AllyCardHelpers.allyBase(id, "High Top", SUBTYPE_WEREWOLF, 3, 1, 0, true, Clan.AHRIMANE, 0, 4,
                        vampireOfClan(Clan.AHRIMANE), readyWithPool(4))
                .intercept(1)
                .playDisciplineCardsAsVampire("cel", 4)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

    // =========================================================================
    // 8. 102382 — Iara
    // =========================================================================

    private static CardBuilder iara(String id) {
        String interceptEffectId = id + ":minus_intercept";
        return AllyCardHelpers.allyBase(id, "Iara", SUBTYPE_CHANGELING, 3, 1, 1, true, Clan.MALKAVIAN, 0, 2,
                        vampireOfClan(Clan.MALKAVIAN), readyWithPool(2))
                .actionEffectDefinition(ActionEffectDefinition.modifier(interceptEffectId)
                        .conditionalDelta(
                                Attributes.INTERCEPT,
                                -1,
                                "-1 intercept from Iara",
                                StandardGameActions.currentBlockAttemptActive())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create(id + ":redirect")
                        .name("Iara: Lock for -1 Intercept and Redirect Block")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isAlly())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                hasImpulse(),
                                (game, iara) -> isIaraUsableOnCurrentAction(game, iara)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(iara -> {
                            if (!isIaraUsableOnCurrentAction(game, iara)
                                    || iara.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            iara.set(Attributes.LOCKED, true);
                            ActionEffectView.builder(game)
                                    .actionId(action.id())
                                    .actionEffectDefinitionId(interceptEffectId)
                                    .cardId(id)
                                    .effectKind(GameActionType.MODIFIER)
                                    .subjectId(iara.id())
                                    .effectPlayerId(iara.controllerId())
                                    .blockAttempt(action.blockAttempt())
                                    .index(action.attachedEffects().size())
                                    .attribute(Attributes.SOURCE_CARD, iara.id().toString())
                                    .build();
                            action.set(Attributes.IARA_REDIRECT_COMBAT, iara.id());
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            action.reconcile();
                            game.reconcile();
                        })));
    }

    private static boolean isIaraUsableOnCurrentAction(Game game, View iara) {
        if (!isActiveInPlayAlly(game, iara)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null && iara.controllerId().equals(actor.controllerId());
    }

    // =========================================================================
    // 9. 100966 — Impundulu
    // =========================================================================

    private static CardBuilder impundulu(String id) {
        return AllyCardHelpers.allyBase(id, "Impundulu", SUBTYPE_DEMON, 1, 1, 0, true, null, 3, 0,
                        isVampire(), readyWithBlood(3))
                .attributeEffect(flightAttributeEffect("Impundulu"))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(
                        id + ":steal", "Impundulu: Steal 1 Blood/Life (+1 Stealth)", false));
    }

    // =========================================================================
    // 10. 100981 — Infernal Servitor
    // =========================================================================

    private static CardBuilder infernalServitor(String id) {
        return CardBuilder.create(id)
                .name("Infernal Servitor")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_DEMON)
                .life(2)
                .strength(1)
                .bleed(3)
                .unique()
                .disciplines("dai")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 0, 1, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_INFERIOR);
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, (String) null);
                                        removeInfernalServitorIfNoInfernalVampire(game, card);
                                    });
                                }))
                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 0, 1, true,
                                            null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, "dai,obf");
                                        removeInfernalServitorIfNoInfernalVampire(game, card);
                                    });
                                }))
                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":check_infernal_leave_play")
                        .name("Infernal Servitor: Remove If Controller Controls No Infernal Vampires (Leave Play)")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(servitor -> removeInfernalServitorIfNoInfernalVampire(game, servitor))))
                .trigger(TriggerDefinitionBuilder.create(id + ":check_infernal_burned")
                        .name("Infernal Servitor: Remove If Controller Controls No Infernal Vampires (Burned)")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(servitor -> removeInfernalServitorIfNoInfernalVampire(game, servitor))))
                .trigger(TriggerDefinitionBuilder.create(id + ":check_infernal_leave_ready")
                        .name("Infernal Servitor: Remove If Controller Controls No Infernal Vampires (Leave Ready)")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(servitor -> removeInfernalServitorIfNoInfernalVampire(game, servitor))))
                .trigger(TriggerDefinitionBuilder.create(id + ":check_infernal_unlock")
                        .name("Infernal Servitor: Remove If Controller Controls No Infernal Vampires (Unlock)")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(servitor -> removeInfernalServitorIfNoInfernalVampire(game, servitor))))
                .trigger(TriggerDefinitionBuilder.create(id + ":check_infernal_action_resolved")
                        .name("Infernal Servitor: Remove If Controller Controls No Infernal Vampires (Action Resolved)")
                        .onActionResolved()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(servitor -> removeInfernalServitorIfNoInfernalVampire(game, servitor))));
    }

    private static void removeInfernalServitorIfNoInfernalVampire(Game game, View servitor) {
        if (!isActiveInPlayAlly(game, servitor)) {
            return;
        }
        UUID ctrlId = servitor.controllerId();
        boolean hasInfernalVamp = game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && isInfernal().test(game, v));
        if (!hasInfernalVamp) {
            game.queue().push(Events.changeMinionRegion(
                    servitor.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
        }
    }

    // =========================================================================
    // 11. 100983 — Informant
    // =========================================================================

    private static CardBuilder informant(String id) {
        return AllyCardHelpers.allyBase(id, "Informant", SUBTYPE_MORTAL, 1, 0, 0, false, Clan.ISHTARRI, 0, 0,
                        vampireOfClan(Clan.ISHTARRI), isReadyAndUnlocked())
                .cannotAct()
                .cannotBlock()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_hand")
                        .name("Informant: Look at Controller's Hand")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW)))
                        .usable((game, provider, subject) -> isActiveInPlayAlly(game, provider)
                                && subject instanceof PlayerView viewer
                                && !viewer.isOusted()
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.isUsedThisTurn(id + ":peek:" + viewer.id())
                                && controlsReadyVampireMatching(game, viewer.id(), hasClan(Clan.ISHTARRI)))
                        .evaluate((game, av) -> av.provider().ifPresent(informant -> {
                            if (!isActiveInPlayAlly(game, informant)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(informant.controllerId());
                            UUID viewerId = av.controllerId();
                            informant.markUsedThisTurn(id + ":peek:" + viewerId);
                            informant.set(Attributes.OPTION, "peek:" + ctrl.id() + ":" + ctrl.hand().size());
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "looked at controller's hand (" + ctrl.hand().size() + " cards)");
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":transfer_to_predator")
                        .name("Informant: Predator Takes Control During Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> isActiveInPlayAlly(game, v))
                                .ifPresent(informant -> {
                                    PlayerView ctrl = game.view().player(informant.controllerId());
                                    PlayerView pred = ctrl.predator();
                                    if (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())) {
                                        informant.set(Attributes.CONTROLLER, pred.id());
                                        ctrl.reconcile();
                                        pred.reconcile();
                                        game.reconcile();
                                    }
                                })));
    }

    // =========================================================================
    // 12. 101047 — Kherebutu
    // =========================================================================

    private static CardBuilder kherebutu(String id) {
        return AllyCardHelpers.allyBase(id, "Kherebutu", SUBTYPE_MUMMY, 3, 3, 2, true, Clan.MINISTRY, 0, 5,
                        vampireOfClan(Clan.MINISTRY), readyWithPool(5))
                .playDisciplineCardsAsVampire("nec", 3)
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_tremere")
                        .name("Kherebutu: Burn Self and Prey's Tremere (Capacity 4 or Less)")
                        .action(ActionDefinition.builder(id + ":burn_tremere")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View kherebutu = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, kherebutu)) {
                                        return;
                                    }
                                    UUID preyId = game.view().player(kherebutu.controllerId()).prey().id();
                                    View target = action.targetMinion()
                                            .filter(v -> isEligibleKherebutuTarget(game, preyId, v))
                                            .orElse(null);
                                    if (target == null) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, target);
                                    StandardGameActions.burnPermanentToAshHeap(game, kherebutu);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tremere with capacity 4 or less controlled by your prey to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> isEligibleKherebutuTarget(av.game(), preyId, v))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> isEligibleKherebutuTarget(game, preyId, v));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":shuffle_on_burn")
                        .name("Kherebutu: Shuffle Into Library When Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                                return;
                            }
                            trigger.source(game)
                                    .ifPresent(kherebutu -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, kherebutu));
                        }));
    }

    private static boolean isEligibleKherebutuTarget(Game game, UUID preyId, View target) {
        if (target == null || preyId == null || target.isAnyContested()) {
            return false;
        }
        Region reg = target.optionalEnum(Attributes.REGION, Region.class, null);
        return (reg == Region.READY || reg == Region.TORPOR)
                && preyId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, target)
                && hasClan(Clan.TREMERE).test(game, target)
                && target.integerValue(Attributes.CAPACITY, 0).value() <= 4;
    }

    // =========================================================================
    // 13. 101063 — The Knights
    // =========================================================================

    private static CardBuilder theKnights(String id) {
        return AllyCardHelpers.allyBase(id, "The Knights", SUBTYPE_MORTAL, 2, 2, 0, true, Clan.BRUJAH, 0, 1,
                vampireOfClan(Clan.BRUJAH), readyWithPool(1));
    }

    // =========================================================================
    // 14. 101094 — Leonardo, Mortician
    // =========================================================================

    private static CardBuilder leonardoMortician(String id) {
        return AllyCardHelpers.allyBase(id, "Leonardo, Mortician", SUBTYPE_MORTAL, 2, 1, 0, true, Clan.GIOVANNI, 0, 1,
                        vampireOfClan(Clan.GIOVANNI), readyWithPool(1))
                .gameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Leonardo, Mortician: Add 1 Blood to Ready Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":add_blood")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View leonardo = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, leonardo)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> isReady().test(game, v)
                                                    && !v.isAnyContested()
                                                    && isVampire().test(game, v))
                                            .ifPresent(vamp -> StandardGameActions.gainBloodCapped(vamp, 1));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to add 1 blood to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && isReady().test(game, v)
                                        && !v.isAnyContested())))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    // =========================================================================
    // 15. 101129 — Loyal Street Gang
    // =========================================================================

    private static CardBuilder loyalStreetGang(String id) {
        return AllyCardHelpers.allyBase(id, "Loyal Street Gang", SUBTYPE_MORTAL, 2, 1, 0, false, Clan.BRUJAH, 0, 1,
                vampireOfClan(Clan.BRUJAH), readyWithPool(1));
    }

    // =========================================================================
    // 16. 101165 — Marijava Thuggee
    // =========================================================================

    private static CardBuilder marijavaThuggee(String id) {
        BiPredicate<Game, View> controlsReadyBlackHand = (game, s) -> s != null
                && controlsReadyVampireMatching(game, s.controllerId(), isBlackHand());
        return AllyCardHelpers.allyBase(id, "Marijava Thuggee", SUBTYPE_GHOUL, 3, 1, 1, false, null, 0, 2,
                        isMinion(), allOf(readyWithPool(2), controlsReadyBlackHand))
                .playDisciplineCardsAsVampire("obf", 0)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inflict_damage")
                        .name("Marijava Thuggee: Inflict 1 Damage on Ready Vampire")
                        .action(ActionDefinition.builder(id + ":inflict_damage")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View thuggee = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, thuggee)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> isReady().test(game, v)
                                                    && !v.isAnyContested()
                                                    && isVampire().test(game, v))
                                            .ifPresent(target -> LibraryCardSupport.applyUnpreventableDamage(
                                                    game, target, 1));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to inflict 1 damage on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isReady().test(game, v)
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_excess_lock")
                        .name("Marijava Thuggee: Lock All Thuggees If More Thuggees Than Black Hand Vampires")
                        .onPhaseBegin(Phase.UNLOCK)
                        .priority(TriggerPriority.AFTER_STANDARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> isActiveInPlayAlly(game, v))
                                .ifPresent(thuggee -> {
                                    UUID ctrlId = thuggee.controllerId();
                                    List<View> thuggees = game.views()
                                            .filter(v -> v.isInPlay()
                                                    && !v.isAnyContested()
                                                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && CARD_ID_MARIJAVA_THUGGEE.equals(
                                                            v.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .toList();
                                    long blackHandVamps = game.views()
                                            .filter(v -> v.isInPlay()
                                                    && !v.isAnyContested()
                                                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(game, v)
                                                    && isBlackHand().test(game, v))
                                            .count();
                                    if (thuggees.size() > blackHandVamps) {
                                        for (View t : thuggees) {
                                            t.set(Attributes.LOCKED, true);
                                        }
                                        game.reconcile();
                                    }
                                })));
    }

    // =========================================================================
    // 17. 101194 — Mehemet of the Ahl-i-Batin
    // =========================================================================

    private static CardBuilder mehemetAhlIBatin(String id) {
        return AllyCardHelpers.allyBase(id, "Mehemet of the Ahl-i-Batin", SUBTYPE_MAGE, 2, 0, 0, true, null, 0, 3,
                        isMinion(), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .gameAction(GameActionDefinitionBuilder.create(id + ":strip_disc")
                        .name("Mehemet: Burn 1 Blood and Master Discipline on Prey Vampire")
                        .action(ActionDefinition.builder(id + ":strip_disc")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View mehemet = action.actingMinion();
                                    if (!isActiveInPlayAlly(game, mehemet)) {
                                        return;
                                    }
                                    UUID preyId = game.view().player(mehemet.controllerId()).prey().id();
                                    View disc = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(v -> isEligibleMehemetTarget(game, preyId, v))
                                            .orElse(null);
                                    if (disc == null) {
                                        return;
                                    }
                                    View vamp = disc.optionalId(Attributes.ATTACHED_TO)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    StandardGameActions.burnPermanentToAshHeap(game, disc);
                                    if (vamp != null && vamp.isInPlay()) {
                                        int blood = vamp.optionalInteger(Attributes.BLOOD, 0);
                                        if (blood > 0) {
                                            StandardGameActions.payBlood(vamp, 1);
                                        }
                                    }
                                }))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            UUID preyId = game.view().player(s.controllerId()).prey().id();
                            av.set(Attributes.TARGET_PLAYER, preyId);
                        }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Discipline card on a vampire controlled by your prey to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> isEligibleMehemetTarget(av.game(), preyId, v))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> isEligibleMehemetTarget(game, preyId, v));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isEligibleMehemetTarget(Game game, UUID preyId, View disc) {
        if (disc == null || preyId == null || !disc.isInPlay() || disc.isAnyContested()
                || !isMasterDisciplineCard(disc)) {
            return false;
        }
        return disc.optionalId(Attributes.ATTACHED_TO)
                .filter(game::hasView)
                .map(game::getView)
                .map(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && isVampire().test(game, host)
                        && preyId.equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                .orElse(false);
    }

    // =========================================================================
    // 18. 101197 — Member of the Entourage
    // =========================================================================

    private static CardBuilder memberOfTheEntourage(String id) {
        return AllyCardHelpers.allyBase(
                        id, "Member of the Entourage", SUBTYPE_MORTAL, 2, 0, 0, false,
                        Clan.DAUGHTER_OF_CACOPHONY, 0, 0,
                        vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY), isReadyAndUnlocked())
                .cannotAct()
                .gameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Member of the Entourage: Burn 1 Life for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Member of the Entourage")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    if (!isActiveInPlayAlly(game, ally)) {
                                        return;
                                    }
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isBlockingMinion(),
                                (game, s) -> isActiveInPlayAlly(game, s)
                                        && s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentAction()
                                        .map(a -> a.isDirected()
                                                && a.effectiveTargetPlayerId()
                                                .map(s.controllerId()::equals)
                                                .orElse(false))
                                        .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    // =========================================================================
    // 19. 102239 — Michael Harris, the Incinerator
    // =========================================================================

    private static CardBuilder michaelHarrisTheIncinerator(String id) {
        String chooseEquipId = id + ":choose_equip";
        String rangeKey = id + ":set_range";

        GameActionDefinition chooseEquipPrompt = GameActionDefinitionBuilder.create(chooseEquipId)
                .name("Michael Harris: Choose Equipment from Library")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment card from your library to equip (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(av -> {
                            View michael = av.subject().orElse(null);
                            if (michael == null || !(av.controller() instanceof PlayerView ctrl)) {
                                return List.of();
                            }
                            return eligibleEquipmentFromRegions(av.game(), michael, ctrl, true, false);
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = av.controller().as(PlayerView.class);
                    View michael = av.subject().orElse(null);
                    if (michael != null && isActiveInPlayAlly(game, michael)) {
                        av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(eq -> eq instanceof CardView cv
                                        && isEligibleSearchEquipment(game, michael, ctrl, cv, true, false))
                                .ifPresent(eq -> attachSearchedEquipment(game, michael, ctrl, eq));
                    }
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                    game.reconcile();
                    finishFollowUpAction(game, av);
                })
                .build();

        return AllyCardHelpers.allyBase(id, "Michael Harris, the Incinerator", SUBTYPE_MORTAL,
                        3, 1, 1, true, null, 0, 3, isMinion(), readyWithPool(3))
                .subtype(SUBTYPE_OPERATION_ANTIGEN)
                .providedGameAction(chooseEquipPrompt)
                .gameAction(GameActionDefinitionBuilder.create(id + ":equip_library")
                        .name("Michael Harris: Search Library for Equipment (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":equip_library")
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View michael = action.actingMinion();
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!isActiveInPlayAlly(game, michael) || ctrl.isOusted()) {
                                        return;
                                    }
                                    Optional<View> directCard = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView);
                                    if (directCard.isPresent()) {
                                        View eq = directCard.get();
                                        if (eq instanceof CardView cv
                                                && isEligibleSearchEquipment(game, michael, ctrl, cv, true, false)) {
                                            attachSearchedEquipment(game, michael, ctrl, eq);
                                        }
                                        ctrl.reconcile();
                                        ctrl.shuffle(ctrl.library());
                                        game.reconcile();
                                        return;
                                    }
                                    if (eligibleEquipmentFromRegions(game, michael, ctrl, true, false).isEmpty()) {
                                        ctrl.reconcile();
                                        ctrl.shuffle(ctrl.library());
                                        game.reconcile();
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, chooseEquipId, ctrl.id(), michael.id(), action.id());
                                }))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, michael) -> !michael.booleanValue(
                                                Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                                        && !game.view().player(michael.controllerId()).library().isEmpty()))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(rangeKey)
                        .name("Michael Harris: Burn 1 Pool to Set Range")
                        .use()
                        .allowOutOfTurn()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.COMBAT_RANGE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose combat range (Close or Long)")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(CombatRange.CLOSE.name(), "Close"),
                                        new ArgumentPromptSpec.OptionItem(CombatRange.LONG.name(), "Long")))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                isCombatant(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                inCombatStep(CombatStep.BEFORE_RANGE),
                                hasCombatImpulse(),
                                (game, michael) -> isMichaelRangeSetUsable(game, michael, rangeKey)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(michael -> {
                            if (!isMichaelRangeSetUsable(game, michael, rangeKey)) {
                                return;
                            }
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            PlayerView ctrl = game.view().player(michael.controllerId());
                            StandardGameActions.payPool(game, ctrl, 1);
                            CombatRange range = av.optionalString(Attributes.COMBAT_RANGE)
                                    .map(CombatRange::valueOf)
                                    .orElse(CombatRange.CLOSE);
                            michael.markUsedInCombatRound(rangeKey);
                            combat.setRangeBeforeDetermine(michael.id(), range, null);
                        })));
    }

    private static boolean isMichaelRangeSetUsable(Game game, View michael, String rangeKey) {
        if (!isActiveInPlayAlly(game, michael) || michael.isUsedInCombatRound(rangeKey)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(michael.id());
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        if (!isVampire().test(game, opp)) {
            return false;
        }
        PlayerView ctrl = game.view().player(michael.controllerId());
        return !ctrl.isOusted() && ctrl.pool() >= 1;
    }

    // =========================================================================
    // 20. 101231 — Moise Kasavubu
    // =========================================================================

    private static CardBuilder moiseKasavubu(String id) {
        String chooseEquipId = id + ":choose_equip";
        BiPredicate<Game, View> controlsReadyImbued = (game, s) -> s != null
                && controlsReadyImbued(game, s.controllerId());

        GameActionDefinition chooseEquipPrompt = GameActionDefinitionBuilder.create(chooseEquipId)
                .name("Moise Kasavubu: Choose Equipment for Ready Imbued")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment card from your library or hand to move to the chosen imbued (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> {
                            View imbued = av.subject().orElse(null);
                            if (imbued == null || !(av.controller() instanceof PlayerView ctrl)) {
                                return List.of();
                            }
                            return eligibleEquipmentFromRegions(av.game(), imbued, ctrl, true, true);
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = av.controller().as(PlayerView.class);
                    View imbued = av.subject().orElse(null);
                    boolean shuffleLibrary = true;
                    if (imbued != null && isReady().test(game, imbued) && !imbued.isAnyContested()
                            && isImbued().test(game, imbued)
                            && ctrl.id().equals(imbued.controllerId())) {
                        Optional<View> chosenOpt = av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView);
                        if (chosenOpt.isPresent()
                                && chosenOpt.get() instanceof CardView cv
                                && isEligibleSearchEquipment(game, imbued, ctrl, cv, true, true)) {
                            Region sourceRegion = cv.optionalEnum(Attributes.REGION, Region.class, null);
                            shuffleLibrary = sourceRegion == Region.LIBRARY;
                            attachSearchedEquipment(game, imbued, ctrl, cv);
                        }
                    }
                    ctrl.reconcile();
                    if (shuffleLibrary) {
                        ctrl.shuffle(ctrl.library());
                    }
                    game.reconcile();
                    finishFollowUpAction(game, av);
                })
                .build();

        return AllyCardHelpers.allyBase(id, "Moise Kasavubu", SUBTYPE_MORTAL, 1, 0, 0, true, null, 0, 2,
                        isMinion(), allOf(readyWithPool(2), controlsReadyImbued))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .providedGameAction(chooseEquipPrompt)
                .gameAction(GameActionDefinitionBuilder.create(id + ":equip_imbued")
                        .name("Moise Kasavubu: Search Library or Hand for Equipment (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":equip_imbued")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View moise = action.actingMinion();
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!isActiveInPlayAlly(game, moise) || ctrl.isOusted()) {
                                        return;
                                    }
                                    View imbued = action.targetMinion()
                                            .filter(v -> isReady().test(game, v)
                                                    && !v.isAnyContested()
                                                    && isImbued().test(game, v)
                                                    && ctrl.id().equals(v.controllerId()))
                                            .orElse(null);
                                    if (imbued == null) {
                                        return;
                                    }
                                    Optional<View> directCard = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView);
                                    if (directCard.isPresent()) {
                                        View eq = directCard.get();
                                        boolean fromLib = eq.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.LIBRARY;
                                        if (eq instanceof CardView cv
                                                && isEligibleSearchEquipment(game, imbued, ctrl, cv, true, true)) {
                                            attachSearchedEquipment(game, imbued, ctrl, eq);
                                        }
                                        ctrl.reconcile();
                                        if (fromLib) {
                                            ctrl.shuffle(ctrl.library());
                                        }
                                        game.reconcile();
                                        return;
                                    }
                                    if (eligibleEquipmentFromRegions(game, imbued, ctrl, true, true).isEmpty()) {
                                        ctrl.reconcile();
                                        ctrl.shuffle(ctrl.library());
                                        game.reconcile();
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, chooseEquipId, ctrl.id(), imbued.id(), action.id());
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready imbued you control to receive the equipment")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && isImbued().test(av.game(), v)
                                                && s.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                controlsReadyImbued))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    // =========================================================================
    // 21. 101250 — Muddled Vampire Hunter
    // =========================================================================

    private static CardBuilder muddledVampireHunter(String id) {
        return AllyCardHelpers.allyBase(id, "Muddled Vampire Hunter", SUBTYPE_MORTAL, 1, 4, 0, true,
                        Clan.MALKAVIAN, 0, 2, vampireOfClan(Clan.MALKAVIAN), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":first_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0));
    }

    // =========================================================================
    // 22. 102386 — Mulher de Branco
    // =========================================================================

    private static CardBuilder mulherDeBranco(String id) {
        String enterPlayRemoveId = id + ":enter_play_remove";

        GameActionDefinition enterPlayPrompt = GameActionDefinitionBuilder.create(enterPlayRemoveId)
                .name("Mulher de Branco: Remove 3 Ash Heap Cards or Burn Self")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose 3 cards from your ash heap to remove from the game (or choose none to burn Mulher de Branco)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 3)
                        .candidates(av -> av.controller() instanceof PlayerView player
                                ? player.ashHeap().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = av.controller().as(PlayerView.class);
                    Set<UUID> uniqueChosen = new LinkedHashSet<>(LibraryCardSupport.parseUuidCsv(
                            av.optionalString(Attributes.TARGET_CARD).orElse("")));
                    List<View> validCards = new ArrayList<>();
                    for (UUID cardId : uniqueChosen) {
                        if (game.hasView(cardId)) {
                            View card = game.getView(cardId);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    && player.id().equals(card.ownerId())) {
                                validCards.add(card);
                            }
                        }
                    }
                    if (validCards.size() == 3) {
                        for (View card : validCards) {
                            card.moveTo(Region.REMOVED);
                        }
                        player.reconcile();
                        game.reconcile();
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "removed 3 cards from ash heap");
                    } else {
                        av.subject().filter(View::isInPlay).ifPresent(mulher -> {
                            StandardGameActions.burnPermanentToAshHeap(game, mulher);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Mulher de Branco");
                        });
                    }
                    finishFollowUpAction(game, av);
                })
                .build();

        return CardBuilder.create(id)
                .name("Mulher de Branco")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_WRAITH)
                .life(1)
                .strength(0)
                .bleed(0)
                .unique()
                .clan("Hecata")
                .providedGameAction(enterPlayPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.RECRUIT)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    StandardGameActions.resolveRecruitAllyAction(
                                            game, action, 0, 0, false, null, null, null, null);
                                    action.sourceCard().ifPresent(mulher -> triggerMulherEnterPlay(
                                            game, mulher, action.actingPlayerId(), action.id(), enterPlayRemoveId));
                                }))
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":post_bleed_damage")
                        .name("Mulher de Branco: Shuffle Into Library to Inflict 2 Damage")
                        .use()
                        .allowOutOfTurn()
                        .postActionUse()
                        .assignable(isAlly())
                        .usable(allOf(
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                inActionState(ActionState.POST_ACTION),
                                hasImpulse(),
                                AllyShard1StubHelpersGtoM::isMulherPostBleedUsable))
                        .usable(StandardGameActions.inPlaySelfProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(mulher -> {
                            if (!isMulherPostBleedUsable(game, mulher)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            View actor = action != null ? action.actingMinion() : null;
                            mulher.set(MULHER_ENTER_PLAY_HANDLED, (String) null);
                            LibraryCardSupport.shuffleIntoOwnerLibrary(game, mulher);
                            if (actor != null && actor.isInPlay() && !actor.isAnyContested()) {
                                LibraryCardSupport.applyUnpreventableDamage(game, actor, 2);
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play_check")
                        .name("Mulher de Branco: Enter-Play Ash Heap Removal Check")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay()
                                        && !v.optionalBoolean(MULHER_ENTER_PLAY_HANDLED, false))
                                .ifPresent(mulher -> triggerMulherEnterPlay(
                                        game, mulher, mulher.controllerId(), null, enterPlayRemoveId))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                        .name("Mulher de Branco: Reset Enter-Play Marker on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(mulher -> mulher.set(MULHER_ENTER_PLAY_HANDLED, (String) null))));
    }

    private static void triggerMulherEnterPlay(
            Game game, View mulher, UUID controllerId, UUID parentActionId, String promptId) {
        if (mulher == null || !mulher.isInPlay()) {
            return;
        }
        mulher.set(MULHER_ENTER_PLAY_HANDLED, true);
        PlayerView player = game.view().player(controllerId);
        if (player.ashHeap().size() < 3) {
            StandardGameActions.burnPermanentToAshHeap(game, mulher);
            game.view().appendCurrentActionLogDetail(
                    "burned Mulher de Branco (fewer than 3 cards in ash heap)");
            return;
        }
        StandardGameActions.openFollowUpPrompt(game, promptId, controllerId, mulher.id(), parentActionId);
    }

    private static boolean isMulherPostBleedUsable(Game game, View mulher) {
        if (!isActiveInPlayAlly(game, mulher)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.POST_ACTION
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                || action.actionKind() != ActionKind.BLEED
                || action.bleedAmount() < 1) {
            return false;
        }
        if (!action.effectiveTargetPlayerId().map(mulher.controllerId()::equals).orElse(false)) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null && actor.isInPlay() && !actor.isAnyContested();
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static boolean isActiveInPlayAlly(Game game, View ally) {
        return ally != null
                && ally.isInPlay()
                && !ally.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, ally);
    }

    private static AttributeEffect flightAttributeEffect(String cardName) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Disciplines.FLIGHT;
            }

            @Override
            public boolean test(View host) {
                return host != null
                        && host.isInPlay()
                        && !host.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(host.game(), host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                String val = current != null ? current.value() : null;
                if (val == null || val.isBlank() || "NONE".equalsIgnoreCase(val)) {
                    return current != null
                            ? current.alter(DisciplineLevel.INFERIOR.name(), "Flight from " + cardName)
                            : Value.of(DisciplineLevel.INFERIOR.name(), "Flight from " + cardName);
                }
                return current;
            }
        };
    }

    private static boolean controlsReadyVampireMatching(
            Game game, UUID controllerId, BiPredicate<Game, View> predicate) {
        if (game == null || controllerId == null || predicate == null) {
            return false;
        }
        return game.views().anyMatch(v -> isReady().test(game, v)
                && !v.isAnyContested()
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && predicate.test(game, v));
    }

    private static boolean controlsReadyImbued(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.views().anyMatch(v -> isReady().test(game, v)
                && !v.isAnyContested()
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isImbued().test(game, v));
    }

    private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> c.isDisciplineMaster() || StandardGameActions.isDisciplineCard(v))
                .orElse(false);
    }

    private static List<UUID> eligibleEquipmentFromRegions(
            Game game, View recipient, PlayerView ctrl, boolean includeLibrary, boolean includeHand) {
        List<UUID> result = new ArrayList<>();
        if (includeLibrary) {
            for (CardView cv : ctrl.library()) {
                if (isEligibleSearchEquipment(game, recipient, ctrl, cv, true, false)) {
                    result.add(cv.id());
                }
            }
        }
        if (includeHand) {
            for (CardView cv : ctrl.hand()) {
                if (isEligibleSearchEquipment(game, recipient, ctrl, cv, false, true)) {
                    result.add(cv.id());
                }
            }
        }
        return result;
    }

    private static boolean isEligibleSearchEquipment(
            Game game, View recipient, PlayerView ctrl, CardView cv,
            boolean allowLibrary, boolean allowHand) {
        if (cv == null || recipient == null || ctrl == null) {
            return false;
        }
        Region reg = cv.optionalEnum(Attributes.REGION, Region.class, null);
        boolean validRegion = (allowLibrary && reg == Region.LIBRARY) || (allowHand && reg == Region.HAND);
        if (!validRegion || !ctrl.id().equals(cv.ownerId())) {
            return false;
        }
        Card card = cv.optionalCard().orElse(null);
        if (card == null
                || !LibraryCardSupport.hasCardType(card, LibraryCardSupport.EQUIPMENT_TYPE)
                || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, cv, recipient)) {
            return false;
        }
        boolean meetsReqs = card.gameActions(game)
                .anyMatch(def -> def.type() == GameActionType.ACTION && def.isAssignable(game, recipient));
        if (!meetsReqs) {
            return false;
        }
        CardCostCalculator.EffectiveCost eff = computeEquipCost(game, card, cv, recipient, ctrl);
        if (ctrl.pool() < eff.poolCost()) {
            return false;
        }
        if (eff.bloodCost() > 0) {
            return isVampire().test(game, recipient)
                    && recipient.optionalInteger(Attributes.BLOOD, 0) >= eff.bloodCost();
        }
        return true;
    }

    private static void attachSearchedEquipment(Game game, View recipient, PlayerView ctrl, View eq) {
        Card card = eq.optionalCard().orElse(null);
        if (card == null) {
            return;
        }
        CardCostCalculator.EffectiveCost eff = computeEquipCost(game, card, eq, recipient, ctrl);
        if (eff.poolCost() > 0) {
            StandardGameActions.payPool(game, ctrl, eff.poolCost());
        }
        if (eff.bloodCost() > 0) {
            StandardGameActions.payBlood(recipient, eff.bloodCost());
        }
        eq.moveTo(Region.IN_PLAY);
        eq.set(Attributes.CONTROLLER, ctrl.id());
        recipient.attachView(eq);
        StandardCardFollowUpActions.applyPreContestEquipEffects(game, ctrl, eq);
        game.checkContest(eq);
        eq.syncProvidedGameActions();
    }

    private static CardCostCalculator.EffectiveCost computeEquipCost(
            Game game, Card card, View cardView, View recipient, PlayerView ctrl) {
        int printedBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                game, card, cardView, GameActionType.ACTION, recipient, ctrl, null,
                printedBlood, printedPool, 0, 0));
    }

    private static void finishFollowUpAction(Game game, View av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .ifPresent(action -> {
                    action.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().push(Events.resolveAction(action.id()));
                });
    }
}
