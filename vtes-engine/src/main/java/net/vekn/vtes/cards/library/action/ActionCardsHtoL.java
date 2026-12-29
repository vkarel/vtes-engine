package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Standard Action library card registrations (51 cards, alphabetical H–L).
 */
public final class ActionCardsHtoL {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionCardsHtoL() {
    }

    /**
     * Registers part 1 of ActionCardsHtoL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, haqimsLawLeadership("100885"));

        add(cards, CardBuilder.create("100886")
                .name("Harass")
                .type(CardTypes.ACTION)
                .combatEffect(CombatEffectDefinition.builder("100886:press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("100886:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "100886:press"))
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    boolean eligible = target != null
                                            && !target.isAnyContested()
                                            && isReady().test(game, target)
                                            && (isLocked().test(game, target)
                                            || (isVampire().test(game, target)
                                            && target.integerValue(Attributes.BLOOD, 0).value() <= 3));
                                    if (!eligible) {
                                        game.view().appendCurrentActionLogDetail(
                                                "Harass fizzles (target is no longer locked or a vampire with 3 or fewer blood)");
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isMinion().test(game, v)
                                        && isReady().test(game, v)
                                        && !subject.controllerId().equals(v.controllerId())
                                        && (isLocked().test(game, v)
                                        || (isVampire().test(game, v)
                                        && v.integerValue(Attributes.BLOOD, 0).value() <= 3)))))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(
                                        isReady(),
                                        NOT_ANY_CONTESTED,
                                        (g, v) -> isLocked().test(g, v)
                                                || (isVampire().test(g, v)
                                                && v.integerValue(Attributes.BLOOD, 0).value() <= 3))))));

        add(cards, harmony("100888"));

        add(cards, harvestRites("100889"));

        add(cards, ActionShard4StubHelpersHtoK.hatchling("100892"));

        add(cards, haunt("100893"));

        add(cards, theHaunting("100894"));

        add(cards, havenHunting("100896"));

        add(cards, healingTouch("100901"));

        add(cards, heartOfDarkness("100902"));

        add(cards, CardBuilder.create("100904")
                .name("Heart of the City")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .bloodCost(2)
                .maxOnePerMinion()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                .gameAction(attachSelfWithMaxOneCheck("100904", 1, 2,
                        Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("pre")))
                .gameAction(attachSelfWithMaxOneCheck("100904", 1, 2,
                        Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("pre"))));

        add(cards, heroicMight("100913"));

        add(cards, hiddenPathways("100917"));

        add(cards, hiveMind("100931"));

        add(cards, horseshoes("100937"));

        add(cards, ActionShard4StubHelpersHtoK.hourglassOfTheMind("100941"));

        add(cards, CardBuilder.create("102228")
                .name("Hunter's Mark")
                .type(CardTypes.ACTION)
                .disciplines("cel tha")
                .combatEffect(CombatEffectDefinition.builder("102228:press")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder("102228:no_sce_round1")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                            if (combat.round() == 1
                                    && candidate.kind() == StrikeKind.COMBAT_ENDS
                                    && effect.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.of(
                                        "Hunter's Mark [CEL][THA] forbids Strike: Combat Ends during round 1");
                            }
                            return Optional.empty();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Hunter's Mark [cel][tha]")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "102228:press")))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), NOT_ANY_CONTESTED)))
                        .assignable(vampireWithAll("cel", "tha"))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherControllerReadyMinion(isMinion())))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Hunter's Mark [CEL][THA]")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "102228:press"))
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION,
                                        "102228:no_sce_round1")))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), NOT_ANY_CONTESTED)))
                        .assignable(vampireWithAllSuperior("cel", "tha"))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherControllerReadyMinion(isMinion())))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102356")
                .name("Hunting the Beast")
                .type(CardTypes.ACTION)
                .clan("Salubri")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isVampire(), isReady(), NOT_ANY_CONTESTED)))
                        .assignable(allOf(vampireWith("aus"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherControllerReadyMinion(isVampire())))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    action.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                })
                                .onPostCombat((game, combat, parentAction) -> {
                                    if (combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)) {
                                        return;
                                    }
                                    if (!Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            parentAction.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                                        return;
                                    }
                                    View actingVamp = parentAction.actingMinion();
                                    if (actingVamp == null || !combat.isCombatant(actingVamp.id())) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(actingVamp.id());
                                    if (oppId == null || !game.hasView(oppId)) {
                                        return;
                                    }
                                    View opposingVamp = game.getView(oppId);
                                    boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !actingVamp.isAnyContested();
                                    boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                    if (actingReady && !opposingReady) {
                                        UUID actorPlayerId = parentAction.actingPlayerId();
                                        boolean hasUncontrolledSalubri = game.views()
                                                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                        && hasClan(Clan.SALUBRI).test(game, v));
                                        if (hasUncontrolledSalubri) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game,
                                                    StandardGameActions.HUNTING_THE_BEAST_ADD_BLOOD,
                                                    actorPlayerId,
                                                    actorPlayerId,
                                                    parentAction.id());
                                        }
                                    }
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isVampire(), isReady(), NOT_ANY_CONTESTED)))
                        .assignable(allOf(vampireWithSuperior("aus"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherControllerReadyMinion(isVampire())))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, illegalism("100952"));

        add(cards, ActionShard4StubHelpersHtoK.illusoryResources("100955"));

        add(cards, ActionShard4StubHelpersHtoK.imperialDecree("100961"));

        add(cards, ActionShard4StubHelpersHtoK.inquisition("100988"));

        add(cards, insideDirt("100990"));

        add(cards, CardBuilder.create("100999")
                .name("Intimidation")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, jackOfBothSides("101016"));

        add(cards, jarTheSoul("101021"));

        add(cards, CardBuilder.create("101028")
                .name("Judgment: Camarilla Segregation")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                            game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                        })))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("101028:unlock_burn")
                        .name("Judgment: Camarilla Segregation (Burn 1 Pool)")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && subject != null
                                        && !controlledNonCamarillaVampireIds(game, subject.id()).isEmpty()))
                        .usable((game, provider, subject) -> providerInPlay().test(game, provider, subject)
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && providerNotUsedThisTurn("101028:unlock_burn").test(game, provider, subject))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)) {
                                return;
                            }
                            provider.markUsedThisTurn("101028:unlock_burn");
                            if (av.controller() instanceof PlayerView player
                                    && !controlledNonCamarillaVampireIds(game, player.id()).isEmpty()) {
                                StandardGameActions.payPool(game, player, 1);
                                GameEventHandler.enqueueCheckGameState(game);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create("101028:burn")
                        .name("Judgment: Camarilla Segregation (Burn Non-Camarilla Vampire)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && subject != null
                                        && !controlledNonCamarillaVampireIds(game, subject.id()).isEmpty()))
                        .usable((game, provider, subject) -> providerInPlay().test(game, provider, subject)
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-Camarilla vampire you control to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> controlledNonCamarillaVampireIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)) {
                                return;
                            }
                            UUID vampId = av.mandatoryId(Attributes.TARGET_MINION);
                            if (!controlledNonCamarillaVampireIds(game, av.controllerId()).contains(vampId)) {
                                return;
                            }
                            View vamp = game.getView(vampId);
                            vamp.burn(Region.ASH_HEAP);
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                        })));

        add(cards, ActionShard4StubHelpersHtoK.judgmentDeathToTheBrujah("101029"));

        add(cards, kaymakliBarrier("101034"));

        add(cards, CardBuilder.create("101041")
                .name("Keystone Kine")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("cel nec obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseBleed((game, action) -> action.effectDisciplines().contains("nec") ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> MinionActionResolvers.resolveKeystoneKineAction(
                                        game,
                                        action,
                                        action.effectDisciplines().contains("cel"),
                                        action.effectDisciplines().contains("obf"))))
                        .argument(OptionChoiceArgument.multiDiscipline("cel", "nec", "obf"))
                        .assignable(allOf(
                                vampireWithAny("cel", "nec", "obf"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101043")
                .name("Khabar: Glory")
                .type(CardTypes.ACTION)
                .clan("Banu Haqim")
                .unique()
                .predatorOustPoolBonus(4, false)
                .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, false))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.moveTo(Region.IN_PLAY);
                                        actor.attachView(card);
                                        game.checkContest(card);
                                        card.syncProvidedGameActions();
                                        actor.set(Attributes.LOCKED, false);
                                        game.reconcile();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                    });
                                }))
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && !game.view().optionalBoolean(
                                        Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN, false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("101043:unlock_burn")
                        .name("Khabar: Glory (Burn During Unlock Phase)")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> providerControlledBySubject().test(game, provider, subject)
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .evaluate((game, av) -> av.provider()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(card -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                }))));

        add(cards, khabarLoyalty("101045"));

        add(cards, ActionShard4StubHelpersHtoK.khazarsDiary("101046"));

        add(cards, kindredIntelligence("101050"));

        add(cards, CardBuilder.create("101055")
                .name("Kindred Spirits")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (resolveBleedAction(game, action) >= 1) {
                                        gainActingPlayerPool(action, 1);
                                    }
                                }))
                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                        .assignable(vampireWith("dem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (resolveBleedAction(game, action) >= 1) {
                                        gainActingPlayerPool(action, 1);
                                    }
                                }))
                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));
    }

    /**
     * Registers part 2 of ActionCardsHtoL (16 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, ActionShard4StubHelpersHtoK.kissOfLachesis("101061"));

        add(cards, ActionShard4StubHelpersHtoK.leech("101083"));

        add(cards, CardBuilder.create("101085")
                .name("Legacy")
                .type(CardTypes.ACTION)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveLegacyAction))
                        .assignable(allOf(isVampire(), isAdvanced(), not(isMerged())))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101089")
                .name("Legal Manipulations")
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
                                        gainActingPlayerPool(action, 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, legendOfTheLeopard("101090"));

        add(cards, ActionShard4StubHelpersL.legion("101092"));

        add(cards, libertyClubIntrigue("101101"));

        add(cards, ActionShard4StubHelpersL.lifelessTongues("101105"));

        add(cards, CardBuilder.create("102229")
                .name("Line Brawl")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("cel pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> StandardGameActions.resolveStealPoolAction(
                                        game, action, 1)))
                        .argument(StandardGameActions.otherMethuselahTargetArgument())
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), NOT_ANY_CONTESTED)))
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherControllerReadyMinion(isMinion())))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, littleMountainCemetery("101113"));

        add(cards, ActionShard4StubHelpersL.lock("101118"));

        add(cards, ActionShard4StubHelpersL.lokisGift("101119"));

        add(cards, ActionShard4StubHelpersL.lordOfSerenity("101123"));

        add(cards, loss("101124"));

        add(cards, ActionShard4StubHelpersL.lunaticEruption("101132"));

        add(cards, lureOfTheSerpent("101134"));
    }

    private static BiPredicate<Game, View> existsOtherControllerReadyMinion(BiPredicate<Game, View> predicate) {
        return (game, subject) -> game != null && subject != null
                && game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && !subject.controllerId().equals(v.controllerId())
                && predicate.test(game, v));
    }

    private static GameActionDefinitionBuilder attachSelfWithMaxOneCheck(
            String cardId, int stealth, int bloodCost, String level, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> base = bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked();
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor == null || !notHasAttachedCard(cardId).test(game, actor)) {
                                return;
                            }
                            action.sourceCard().ifPresent(c -> c.setEffectLevel(level));
                            ActionCardHelpers.attachPlayedActionToActor(game, action);
                            action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                        }))
                .assignable(assignable)
                .usable(allOf(base, notHasAttachedCard(cardId)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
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

    private static CardBuilder haqimsLawLeadership(String id) {
        return ActionCardHelpers.actionCard(id, "Haqim's Law: Leadership", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<View> readyAssamites = game.views()
                                            .filter(v -> isVampire().test(game, v)
                                                    && isReady().test(game, v)
                                                    && !v.isAnyContested()
                                                    && hasClan(Clan.BANU_HAQIM).test(game, v))
                                            .toList();
                                    int maxCap = readyAssamites.stream()
                                            .mapToInt(LibraryCardSupport::capacityOf)
                                            .max()
                                            .orElse(-1);
                                    if (maxCap < 0) {
                                        return;
                                    }
                                    readyAssamites.stream()
                                            .filter(v -> LibraryCardSupport.capacityOf(v) == maxCap)
                                            .map(View::controllerId)
                                            .distinct()
                                            .map(game.view()::player)
                                            .filter(p -> p != null && !p.isOusted())
                                            .forEach(p -> ActionCardHelpers.gainPool(p, 2));
                                }))
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder harmony(String id) {
        return ActionCardHelpers.actionCard(id, "Harmony", null, "Daughter of Cacophony", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnChoirsForPreyPoolLoss(
                                        game, action, 3)))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, ctrl.prey().id());
                            }
                        })
                        .assignable(vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder harvestRites(String id) {
        return ActionCardHelpers.actionCard(id, "Harvest Rites", null, null, 1, 0, false, false)
                .sect(Sect.SABBAT)
                .maxOnePerMinion()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int huntDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (source == null || actingMinion == null
                                || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(game, source)
                                || source.isUsedThisTurn(id + ":hunt")) {
                            return 0;
                        }
                        return source.attachedToId().map(actingMinion.id()::equals).orElse(false) ? 1 : 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":hunt_used")
                        .name("Harvest Rites: Mark Once-Per-Turn Bonus Used")
                        .onHuntResolved()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src)
                                        && !src.isUsedThisTurn(id + ":hunt"))
                                .ifPresent(src -> src.markUsedThisTurn(id + ":hunt"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor == null || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, actor, card -> {
                                    });
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder haunt(String id) {
        BiPredicate<View, View> ownLoc = (actor, v) -> v.isInPlay() && !v.isAnyContested()
                && isLocationPermanent().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        BiPredicate<Game, View> nonGiovanniLoc = (game, v) -> v.isInPlay() && !v.isAnyContested()
                && isLocationPermanent().test(game, v)
                && !v.optionalCard().map(c -> "Giovanni".equalsIgnoreCase(c.get(Card.CLAN))).orElse(false);
        return ActionCardHelpers.actionCard(id, "Haunt", "nec", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(loc -> ownLoc.test(actor, loc))
                                            .ifPresent(loc -> action.sourceCard().ifPresent(card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.moveTo(Region.IN_PLAY);
                                                loc.attachView(card);
                                                card.syncProvidedGameActions();
                                                action.actingPlayer().reconcile();
                                                game.reconcile();
                                                game.view().fireTriggersNow(
                                                        TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                            }));
                                }))
                        .argument(actorScopedCardArgument(ownLoc))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(ownLoc)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action == null || action.targetCard()
                                        .map(loc -> !action.actingPlayerId().equals(loc.controllerId()))
                                        .orElse(true))
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(loc -> nonGiovanniLoc.test(game, loc))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(ActionCardHelpers.inPlayCardArgument_Wave16(nonGiovanniLoc))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(nonGiovanniLoc)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Haunt: Burn to Make Action Directed at Location Fail")
                        .use()
                        .allowOutOfTurn()
                        .inPlayProvidedAbility()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (game == null || subject == null
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !act.isDirected() || act.blockingMinionId().isPresent()) {
                                return false;
                            }
                            // [ANK 20260316] [LSJ 20041022]: Cannot be used while a block is being
                            // attempted or has already succeeded.
                            ActionState st = act.state();
                            return st == ActionState.MODIFY_ACTION || st == ActionState.SELECT_BLOCKERS;
                        })
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            UUID locId = provider.attachedToId().orElse(null);
                            ActionView act = game.view().currentAction().orElse(null);
                            if (locId == null || act == null) {
                                return false;
                            }
                            return act.targetCardId().map(locId::equals).orElse(false)
                                    || act.sourceCardId().map(locId::equals).orElse(false);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView act = game.view().currentAction().orElse(null);
                            if (provider == null || act == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || act.blockingMinionId().isPresent()) {
                                return;
                            }
                            ActionState st = act.state();
                            if (st != ActionState.MODIFY_ACTION && st != ActionState.SELECT_BLOCKERS) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            // [ANK 20221205] [ANK 20211015] [LSJ 20070219]: Action fails (NRA applies,
                            // post-action modifiers/reactions remain usable, not considered blocked).
                            act.failFromEffect();
                        }));
    }

    private static CardBuilder havenHunting(String id) {
        return ActionCardHelpers.actionCard(id, "Haven Hunting", null, null, 0, 0, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recombat")
                        .name("Haven Hunting: Burn to Start Another Combat")
                        .use()
                        .allowOutOfTurn()
                        .inPlayProvidedAbility()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                isReady(),
                                isCombatant(),
                                hasCombatImpulse(),
                                StandardGameActions::canQueueCombatAtEndOfCombat,
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && Objects.equals(provider.controllerId(), subject.controllerId()))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || subject == null || combat == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !StandardGameActions.canQueueCombatAtEndOfCombat(game, subject)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            StandardGameActions.queueNextCombatFromEndOfCombat(game, combat);
                        }));
    }

    private static CardBuilder healingTouch(String id) {
        BiPredicate<View, View> youngerControlledLocked = (actor, target) -> isVampire().test(actor.game(), target)
                && isReady().test(actor.game(), target)
                && !target.isAnyContested()
                && isLocked().test(actor.game(), target)
                && actor.controllerId().equals(target.controllerId())
                && target.integerValue(Attributes.CAPACITY, 0).value()
                < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor(), NOT_ANY_CONTESTED);
        return ActionCardHelpers.actionCard(id, "Healing Touch", "obe cel", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> youngerControlledLocked.test(actor, t))
                                            .ifPresent(t -> t.set(Attributes.LOCKED, false));
                                }))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(youngerControlledLocked))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsOtherReadyMinion(youngerControlledLocked)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(ally -> damagedAlly.test(game, ally))
                                        .ifPresent(ally -> {
                                            int amount = Math.min(2, Math.max(1, action.optionalInteger(Attributes.AMOUNT, 2)));
                                            ActionCardHelpers.healAllyLife(ally, amount);
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much life to add to the ally (1 or 2)")
                                .min(1)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(ally -> Math.max(1, Math.min(2,
                                                ActionCardHelpers.allyStartingLife(ally)
                                                        - ally.optionalInteger(Attributes.LIFE, 0))))
                                        .orElse(2))
                                .unit("life")
                                .build())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(damagedAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(ActionCardHelpers.rescueTorporAction(1, 1, vampireWithSuperior("obe"), torporVamp)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder heartOfDarkness(String id) {
        return ActionCardHelpers.actionCard(id, "Heart of Darkness", "ser", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":agg_normal")
                        .duration(CombatEffectDuration.COMBAT)
                        .treatAggravatedAsNormal(true))
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent1")
                        .duration(CombatEffectDuration.COMBAT)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("ser"), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("ser"), false))
                .providedGameAction(MinionActionResolvers.burnInPlayCardAction(id));
    }

    private static CardBuilder heroicMight(String id) {
        return CardBuilder.create(id)
                .name("Heroic Might")
                .type(CardTypes.ACTION)
                .disciplines("pot")
                .bloodCost(3)
                .maxOnePerMinion()
                .attributeEffect(Attributes.STRENGTH, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                .attributeEffect(Attributes.STRENGTH, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (notHasAttachedCard(id).test(game, action.actingMinion())) {
                                        StandardGameActions.resolveAttachHeroicMight(game, action, false);
                                        action.sourceCard().ifPresent(c -> {
                                            c.syncProvidedGameActions();
                                            game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id()));
                                        });
                                    }
                                }))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(readyWithBlood(3), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (notHasAttachedCard(id).test(game, action.actingMinion())) {
                                        StandardGameActions.resolveAttachHeroicMight(game, action, true);
                                        action.sourceCard().ifPresent(c -> {
                                            c.syncProvidedGameActions();
                                            game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id()));
                                        });
                                    }
                                }))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyWithBlood(3), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .name("Heroic Might (Enter Torpor)")
                        .type(TriggerType.MINION_ENTER_TORPOR)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_equipment")
                        .name("Heroic Might: Burn Equipment")
                        .disciplines(List.of("pot"))
                        .combat(CombatEffectDefinition.builder(id + ":burn_equipment")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition
                                        .builder(id + ":burn_equipment", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opponent = game.getView(combat.opposingMinionId(striker.id()));
                                            UUID chosenId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                                            View eq = null;
                                            if (chosenId != null && game.hasView(chosenId)) {
                                                View candidate = game.getView(chosenId);
                                                if (candidate.isInPlay() && !candidate.isAnyContested()
                                                        && ActionCardHelpers.isEquipment(candidate)
                                                        && candidate.attachedToId().map(opponent.id()::equals).orElse(false)) {
                                                    eq = candidate;
                                                }
                                            }
                                            if (eq == null) {
                                                eq = opponent.attachedViews().stream()
                                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                                && ActionCardHelpers.isEquipment(v))
                                                        .findFirst()
                                                        .orElse(null);
                                            }
                                            if (eq != null) {
                                                StandardGameActions.burnPermanentToAshHeap(game, eq);
                                            }
                                        })
                                        .build()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment on the opposing minion to burn")
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> {
                                    View striker = av.subject().orElse(null);
                                    CombatView combat = av.game().view().currentCombat().orElse(null);
                                    if (striker == null || combat == null || !combat.isCombatant(striker.id())) {
                                        return List.of();
                                    }
                                    View opp = av.game().getView(combat.opposingMinionId(striker.id()));
                                    return opp.attachedViews().stream()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                    && ActionCardHelpers.isEquipment(v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((g, s) -> g != null && s != null && g.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                        && c.isCombatant(s.id())
                                        && c.range() == CombatRange.CLOSE)
                                .map(c -> g.getView(c.opposingMinionId(s.id())))
                                .map(opp -> opp.attachedViews().stream()
                                        .anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                                && ActionCardHelpers.isEquipment(v)))
                                .orElse(false))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":2r")
                        .name("Heroic Might: 2R Damage")
                        .disciplines(List.of("pot"))
                        .combat(CombatEffectDefinition.builder(id + ":2r")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        id + ":2r", StrikeKind.SPECIAL, 2,
                                        DamageType.NORMAL,
                                        EnumSet.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(isVampire())
                        .usable((g, s) -> g != null && s != null && g.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES && c.isCombatant(s.id()))
                                .isPresent())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))));
    }

    private static CardBuilder hiddenPathways(String id) {
        BiPredicate<Game, View> notControlsHiddenPathways = (game, subject) -> game != null && subject != null
                && game.views().noneMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        return ActionCardHelpers.actionCard(id, "Hidden Pathways", "obf", null, 1, 0, false, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action == null || source == null || actingMinion == null
                                || !action.isDirected()
                                || action.definition().actionKind() == ActionKind.BLEED) {
                            return 0;
                        }
                        UUID ctrlId = source.optionalId(Attributes.CONTROLLER).orElse(null);
                        if (ctrlId == null || !ctrlId.equals(actingMinion.controllerId())) {
                            return 0;
                        }
                        PlayerView ctrl = game.view().player(ctrlId);
                        PlayerView prey = ctrl != null ? ctrl.prey() : null;
                        if (prey == null || prey.isOusted()) {
                            return 0;
                        }
                        UUID targetPlayerId = ActionModifier.resolveDirectedTargetPlayerId(action);
                        return prey.id().equals(targetPlayerId) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (notControlsHiddenPathways.test(game, action.actingMinion())) {
                                        ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                        action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                    }
                                }))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(readyWithBlood(1), notControlsHiddenPathways))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (notControlsHiddenPathways.test(game, action.actingMinion())) {
                                        ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                        action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                    }
                                }))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(readyWithBlood(1), notControlsHiddenPathways))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(ActionCardHelpers.burnCardAsDirectedAction(id, "Hidden Pathways"));
    }

    private static CardBuilder hiveMind(String id) {
        return ActionCardHelpers.actionCard(id, "Hive Mind", "san", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    game.view().set(Attributes.HIVE_MIND_INF_PLAYED_THIS_TURN, true);
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(bb -> isOtherReadyCircleBloodBrotherAnyController(game, actor, bb))
                                            .ifPresent(bb -> bb.set(Attributes.LOCKED, false));
                                }))
                        .evaluate((game, av) -> game.view().set(Attributes.HIVE_MIND_INF_PLAYED_THIS_TURN, true))
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> game != null
                                        && !game.view().optionalBoolean(Attributes.HIVE_MIND_INF_PLAYED_THIS_TURN, false)
                                        && !otherReadyCircleBloodBrothersAnyController(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready Blood Brother of the same circle to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> otherReadyCircleBloodBrothersAnyController(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                    && action.actingPlayerId().equals(unc.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && hasClan(Clan.BLOOD_BROTHER).test(game, unc)
                                                    && ActionModifier.sameBloodBrotherCircleForSanguinus(actor, unc))
                                            .ifPresent(unc -> ActionCardHelpers.addBlood(unc, 3));
                                }))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !uncontrolledCircleBloodBrothers(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled Blood Brother of the same circle")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> uncontrolledCircleBloodBrothers(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    private static boolean isOtherReadyCircleBloodBrotherAnyController(Game game, View subject, View candidate) {
        return subject != null && candidate != null
                && candidate.isInPlay()
                && !candidate.isAnyContested()
                && !candidate.id().equals(subject.id())
                && isReady().test(game, candidate)
                && hasClan(Clan.BLOOD_BROTHER).test(game, candidate)
                && ActionModifier.sameBloodBrotherCircleForSanguinus(subject, candidate);
    }

    private static List<View> otherReadyCircleBloodBrothersAnyController(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isOtherReadyCircleBloodBrotherAnyController(game, subject, v))
                .toList();
    }

    private static CardBuilder horseshoes(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return ActionCardHelpers.actionCard(id, "Horseshoes", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMinion.test(game, t))
                                        .ifPresent(t -> MinionActionResolvers.inflictNonCombatDamage(
                                                game, action.actingMinion(), t, 1, false))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMinion.test(game, t))
                                        .ifPresent(t -> MinionActionResolvers.inflictNonCombatDamage(
                                                game, action.actingMinion(), t, 2, false))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder illegalism(String id) {
        return ActionCardHelpers.actionCard(id, "Illegalism", "cel chi pre", null, 0, 0, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseBleed((game, action) -> action.effectDisciplines().contains("pre") ? 1 : 0)
                                .baseStealth((game, action) -> action.effectDisciplines().contains("chi") ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = StandardGameActions.resolveBleedAction(game, action);
                                    boolean successful = dealt > 0
                                            || action.optionalBoolean(
                                            Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
                                    View actor = action.actingMinion();
                                    if (successful
                                            && action.effectDisciplines().contains("cel")
                                            && actor != null
                                            && isReady().test(game, actor)) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .argument(OptionChoiceArgument.multiDiscipline("cel", "chi", "pre"))
                        .assignable(allOf(vampireWithAny("cel", "chi", "pre"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder insideDirt(String id) {
        BiPredicate<Game, View> otherPlayerVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v);
        return ActionCardHelpers.actionCard(id, "Inside Dirt", null, "Nosferatu antitribu", 0, 0, false)
                // Mode 1: Burn the Edge to burn 3 blood from another Methuselah's vampire (ready or torpor)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Inside Dirt: Burn 3 Blood from Another Methuselah's Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    game.view().clearEdge();
                                    action.targetMinion()
                                            .filter(v -> otherPlayerVamp.test(game, v)
                                                    && !ctrl.id().equals(v.controllerId()))
                                            .ifPresent(v -> ActionCardHelpers.burnUpToBlood(v, 3));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by another Methuselah to burn 3 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> otherPlayerVamp.test(av.game(), v)
                                                && !av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.hasTheEdge(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> otherPlayerVamp.test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()))
                // Mode 2: Burn the Edge to burn 3 pool from your prey
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Inside Dirt: Burn 3 Pool from Your Prey")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    game.view().clearEdge();
                                    PlayerView prey = ctrl.prey();
                                    if (prey != null && !prey.isOusted()) {
                                        StandardGameActions.payPool(game, prey, 3);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    }
                                }))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, ctrl.prey().id());
                            }
                        })
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.hasTheEdge(),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(subject.controllerId());
                                    return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                                }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder jackOfBothSides(String id) {
        return ActionCardHelpers.actionCard(id, "Jack of Both Sides", null, null, 1, 0, false, false)
                .gameAction(jackOfBothSidesMode(CardTypes.EQUIPMENT, ActionKind.EQUIP,
                        "Jack of Both Sides: Equip from Hand",
                        "Choose an equipment card from your hand to equip"))
                .gameAction(jackOfBothSidesMode(CardTypes.RETAINER, ActionKind.EMPLOY,
                        "Jack of Both Sides: Employ Retainer from Hand",
                        "Choose a retainer card from your hand to employ"));
    }

    private static GameActionDefinitionBuilder jackOfBothSidesMode(
            String requiredType, ActionKind actionKind, String label, String promptDesc) {
        return GameActionDefinitionBuilder.create()
                .name(label)
                .action(ActionDefinition.builder()
                        .actionKind(actionKind)
                        .baseStealth(2)
                        .directed(false)
                        .resolveAction((game, action) -> ActionCardHelpers.equipOrEmployFromHand(
                                game, action, 1, 2)))
                .assignable(isVampire())
                .usable(allOf(
                        readyWithBlood(1),
                        (game, s) -> !eligibleHandCardsForJackOfBothSides(game, s, requiredType).isEmpty()))
                .usable(StandardGameActions.handProviderUsable())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description(promptDesc)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(s -> eligibleHandCardsForJackOfBothSides(av.game(), s, requiredType).stream()
                                        .map(View::id).toList())
                                .orElse(List.of()))
                        .build());
    }

    private static List<CardView> eligibleHandCardsForJackOfBothSides(
            Game game, View actor, String requiredType) {
        if (game == null || actor == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int availBlood = Math.max(0, actor.optionalInteger(Attributes.BLOOD, 0) - 1);
        int availPool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    if (t == null || !t.contains(requiredType)) {
                        return false;
                    }
                    if (game.wouldSelfContest(ctrl.id(), c)
                            || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, c, actor)) {
                        return false;
                    }
                    // [ANK 20180817] [LSJ 20100303] [LSJ 20100725]: Card requirements apply
                    List<net.vekn.vtes.effects.definitions.GameActionDefinition> cardActions =
                            card.gameActions(game).toList();
                    if (!cardActions.isEmpty()
                            && cardActions.stream().noneMatch(ga -> ga.isAssignable(game, actor))) {
                        return false;
                    }
                    int rawPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    int rawBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                    boolean poolDiscountOk = Math.max(0, rawPool - 1) <= availPool && rawBlood <= availBlood;
                    boolean bloodDiscountOk = rawPool <= availPool && Math.max(0, rawBlood - 2) <= availBlood;
                    return poolDiscountOk || bloodDiscountOk;
                }).orElse(false))
                .toList();
    }

    private static CardBuilder jarTheSoul(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return ActionCardHelpers.actionCard(id, "Jar the Soul", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMinion.test(game, t))
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMinion.test(game, t))
                                        .ifPresent(t -> {
                                            t.set(Attributes.LOCKED, true);
                                            if (isVampire().test(game, t)) {
                                                ActionCardHelpers.burnUpToBlood(t, 1);
                                            } else {
                                                int life = Math.max(0, t.optionalInteger(Attributes.LIFE, 0) - 1);
                                                t.set(Attributes.LIFE, life);
                                                if (life <= 0) {
                                                    Region dest = isImbued().test(game, t)
                                                            ? Region.INCAPACITATED
                                                            : Region.ASH_HEAP;
                                                    game.queue().push(Events.changeMinionRegion(
                                                            t.id(), dest, RegionChangeCause.ZERO_LIFE));
                                                }
                                            }
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyMinion))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyMinion)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder kaymakliBarrier(String id) {
        return ActionCardHelpers.actionCard(id, "Kaymakli Barrier", null, null, 0, 1, true, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (action == null || source == null || candidateBlocker == null) {
                            return false;
                        }
                        return !action.isDirected()
                                && source.attachedToId().map(candidateBlocker.id()::equals).orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> isVampire().test(game, t)
                                                    && isReady().test(game, t)
                                                    && !t.isAnyContested()
                                                    && ActionCardHelpers.capacityOf(t) < ActionCardHelpers.capacityOf(actor))
                                            .ifPresent(target -> {
                                                ActionCardHelpers.attachActionCardToView(game, action, target,
                                                        card -> card.set(Attributes.CONTROLLER, action.actingPlayerId()));
                                                action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                        TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                            });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                readyWithPool(1),
                                (game, s) -> !ActionCardHelpers.youngerReadyVampires(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(ActionCardHelpers.youngerReadyVampireArg()));
    }

    private static CardBuilder khabarLoyalty(String id) {
        return ActionCardHelpers.actionCard(id, "Khabar: Loyalty", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                    && action.actingPlayerId().equals(unc.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && hasClan(Clan.BANU_HAQIM).test(game, unc)
                                                    && LibraryCardSupport.capacityOf(unc) < LibraryCardSupport.capacityOf(actor))
                                            .ifPresent(unc -> StandardGameActions.addBloodToUncontrolledTarget(action, 2));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger Banu Haqim in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> LibraryCardSupport.youngerUncontrolledClanIds(
                                        av.game(), av.subject().orElse(null), Clan.BANU_HAQIM))
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> !LibraryCardSupport.youngerUncontrolledClanIds(
                                        game, subject, Clan.BANU_HAQIM).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder kindredIntelligence(String id) {
        return ActionCardHelpers.actionCard(id, "Kindred Intelligence", null, "Nosferatu", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingPlayer().drawCryptCard();
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> !game.view().player(subject.controllerId()).crypt().isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder legendOfTheLeopard(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(actor.game(), v)
                && (isVampire().test(actor.game(), v)
                || (isAlly().test(actor.game(), v)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)))
                && CryptCardHelpers.isControlledByPredatorOrPrey(actor, v);
        return ActionCardHelpers.actionCard(id, "Legend of the Leopard", null, "Osebo", 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> targetFilter.test(actor, t))
                                            .ifPresent(target -> {
                                                if (isAlly().test(game, target)) {
                                                    MinionActionResolvers.transferAllyControl(
                                                            game, target, action.actingPlayer());
                                                } else {
                                                    MinionActionResolvers.inflictNonCombatDamage(
                                                            game, actor, target, 1, false);
                                                }
                                            });
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(targetFilter))
                        .assignable(vampireOfClan(Clan.OSEBO))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder libertyClubIntrigue(String id) {
        BiPredicate<Game, View> smallAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && !v.isAnyContested()
                && hasSect(Sect.ANARCH).test(game, v)
                && ActionCardHelpers.capacityOf(v) <= 5;
        return CardBuilder.create(id)
                .name("Liberty Club Intrigue")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    for (UUID tid : ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        if (game.hasView(tid)) {
                                            View v = game.getView(tid);
                                            if (smallAnarch.test(game, v)) {
                                                v.set(Attributes.LOCKED, true);
                                                v.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            }
                                        }
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose up to two ready Anarch vampires with capacity 5 or less")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> smallAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(smallAnarch)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder littleMountainCemetery(String id) {
        return ActionCardHelpers.actionCard(id, "Little Mountain Cemetery", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                    for (UUID uncId : LibraryCardSupport.youngerUncontrolledClanIds(
                                            game, actor, Clan.SAMEDI)) {
                                        if (game.hasView(uncId)) {
                                            View unc = game.getView(uncId);
                                            unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.SAMEDI))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder loss(String id) {
        BiPredicate<View, View> targetOnPredOrPreyMinion = (actor, v) -> {
            if (!v.isInPlay() || v.isAnyContested()) {
                return false;
            }
            if (!ActionCardHelpers.isEquipment(v) && !isLocationPermanent().test(actor.game(), v)) {
                return false;
            }
            return v.optionalId(Attributes.ATTACHED_TO)
                    .filter(actor.game()::hasView)
                    .map(actor.game()::getView)
                    .filter(host -> isMinion().test(actor.game(), host)
                            && isReady().test(actor.game(), host)
                            && !host.isAnyContested()
                            && CryptCardHelpers.isControlledByPredatorOrPrey(actor, host))
                    .isPresent();
        };
        return ActionCardHelpers.actionCard(id, "Loss", "qui", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardHelpers::burnTargetCard))
                        .argument(ActionCardHelpers.actorScopedCardArgument(targetOnPredOrPreyMinion))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(targetOnPredOrPreyMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder lureOfTheSerpent(String id) {
        BiPredicate<View, View> otherVampRetainer = (actor, v) -> v.isInPlay()
                && !v.isAnyContested()
                && ActionCardHelpers.isRetainer(v)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), v, actor)
                && v.attachedToId()
                .filter(hid -> !hid.equals(actor.id()))
                .filter(actor.game()::hasView)
                .map(actor.game()::getView)
                .filter(host -> isVampire().test(actor.game(), host)
                        && isReady().test(actor.game(), host)
                        && !host.isAnyContested())
                .isPresent();
        BiPredicate<View, View> otherPlayerAlly = (actor, v) -> v.isInPlay()
                && !v.isAnyContested()
                && isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId())
                && !actor.game().wouldSelfContest(actor.controllerId(), v);
        return ActionCardHelpers.actionCard(id, "Lure of the Serpent", "ser", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(ret -> otherVampRetainer.test(actor, ret))
                                            .ifPresent(ret -> LibraryCardSupport.transferEquipmentOrRetainer(
                                                    game, ret, actor));
                                }))
                        .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(otherVampRetainer))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(otherVampRetainer)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(ally -> otherPlayerAlly.test(actor, ally))
                                            .ifPresent(ally -> MinionActionResolvers.transferAllyControl(
                                                    game, ally, action.actingPlayer()));
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(otherPlayerAlly))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(otherPlayerAlly)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder theHaunting(String id) {
        BiPredicate<Game, View> targetMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED, notHasAttachedCard(id));
        return ActionCardHelpers.actionCard(id, "The Haunting", "dem", null, 0, false, false)
                .maxOnePerMinion()
                .gameAction(theHauntingAction(targetMinion, 0, vampireWith("dem")))
                .gameAction(theHauntingAction(targetMinion, 1, vampireWithSuperior("dem")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("The Haunting: Burn 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject != null
                                && provider.attachedToId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)) {
                                return;
                            }
                            src.markUsedThisTurn(id + ":unlock_burn");
                            src.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(host -> {
                                        if (isVampire().test(game, host)) {
                                            ActionCardHelpers.burnUpToBlood(host, 1);
                                        } else {
                                            int life = Math.max(0, host.optionalInteger(Attributes.LIFE, 0) - 1);
                                            host.set(Attributes.LIFE, life);
                                            if (life <= 0) {
                                                Region dest = isImbued().test(game, host)
                                                        ? Region.INCAPACITATED
                                                        : Region.ASH_HEAP;
                                                game.queue().push(Events.changeMinionRegion(
                                                        host.id(), dest, RegionChangeCause.ZERO_LIFE));
                                            }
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
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetMinion.test(game, t))
                                .ifPresent(target -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, target.controllerId());
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                }))))
                .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(targetMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<View> uncontrolledCircleBloodBrothers(Game game, View subject) {
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> hasClan(Clan.BLOOD_BROTHER).test(game, v)
                        && ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .map(v -> (View) v)
                .toList();
    }
}
