package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11B.
 * <p>
 * Covers 20 Group 2 vampires:
 * <ul>
 *   <li>{@code 200135} Arika (prey's unlock phase: prey pays 1 pool or burns each location — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200155} Aziz, Dammar of Istanbul (status counter when opposing vampire burned in combat; +1 vote per counter — via {@link ReferendumModifier})</li>
 *   <li>{@code 200162} Bajazet al-Nasir (once/combat burn 1 blood for aggravated hand strikes this round)</li>
 *   <li>{@code 200170} Barry (+1 strength vs ally or younger vampire — via {@link VampireCombatRules})</li>
 *   <li>{@code 200172} Bartholomew (if unlocked at start of controller's turn, +1 pool — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200173} Basil (older vampires get +1 strength in combat with Basil — via {@link VampireCombatRules})</li>
 *   <li>{@code 200179} Beast, The Leatherface of Detroit (cannot play action cards or have equipment/retainers via {@link VampireActionRules}; D action enter combat with any other Methuselah's ready minion)</li>
 *   <li>{@code 200199} Bindusara, Historian of the Kindred (action search library for Arcane Library / Elder Library / Fragment of the Book of Nod, put in play paying cost, shuffle)</li>
 *   <li>{@code 200206} Blanche Hill (once/turn unlock after successfully hunting)</li>
 *   <li>{@code 200210} Blythe Candeleria (-1 strength vs Malkavian — via {@link VampireCombatRules})</li>
 *   <li>{@code 200220} Bronwen (once/combat strike: dodge)</li>
 *   <li>{@code 200232} Cailean (before range, set range for the round and skip Determine Range)</li>
 *   <li>{@code 200235} Calebros, The Martyr (older Camarilla vampire controlled by another Methuselah may steal Prince of New York title as D action Calebros cannot block)</li>
 *   <li>{@code 200245} Carlotta Giovanni (+1 stealth action costing 1 blood to exchange 1 card in hand for 1 library card in ash heap)</li>
 *   <li>{@code 200258} Céleste, The Voice of a Secret (+1 bleed vs controller of ready Toreador; -1 intercept on bleed — via {@link VampireActionRules})</li>
 *   <li>{@code 200272} Christanius Lionel, The Mad Chronicler (+1 hand size while ready — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200273} Christine Boscacci (-1 intercept on bleed — via {@link VampireActionRules})</li>
 *   <li>{@code 200275} Cicatriz (+1 discard phase action while ready — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200289} Constanza Vinti (+2 bleed vs controller of ready Ventrue — via {@link VampireActionRules})</li>
 *   <li>{@code 200291} Cornelius Ottavio (+1 additional bleed vs controller of ready non-Camarilla vampire — via {@link VampireActionRules})</li>
 * </ul>
 */
public final class VampireWave11BFactories {

    /** Optional serialized boolean on a location indicating prey prefers burning it over paying 1 pool to {@code Arika}. */
    public static final String ARIKA_PREFER_BURN = "arikaPreferBurn";

    /** Serialized integer counting status counters placed on {@code Aziz} ({@code 200155}). */
    public static final String AZIZ_STATUS_COUNTERS = "azizStatusCounters";

    /** Serialized combat-round marker for {@code Bajazet al-Nasir} ({@code 200162}) aggravated hand strikes. */
    public static final String BAJAZET_AGG_ROUND = "bajazetAggRound";

    /** Argument key storing the ash-heap library card chosen by {@code Carlotta Giovanni} ({@code 200245}). */
    public static final String CARLOTTA_ASH_CARD = "carlottaAshCard";

    /** Action ID for stealing the Prince of New York title from {@code Calebros} ({@code 200235}). */
    public static final String CALEBROS_STEAL_TITLE_ACTION = "200235:steal_prince_ny";

    private static final String BAJAZET_USED_COMBAT = "bajazetUsedCombat";
    private static final String CAILEAN_USED_ROUND = "caileanUsedRound";
    private static final Set<String> BINDUSARA_LIBRARY_IDS = Set.of("100081", "100620", "100785");

    private VampireWave11BFactories() {
    }

    /**
     * Builds the once-per-combat aggravated-hand-strike ability of {@code Bajazet al-Nasir}
     * ({@code 200162}): burn 1 blood to make his hand strikes aggravated for the current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder bajazetAggHandStrike() {
        return GameActionDefinitionBuilder.create("200162:agg_hand_strike")
                .name("Bajazet: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.isCombatant(provider.id())
                            && (combat.step() == CombatStep.BEFORE_STRIKES
                                    || combat.step() == CombatStep.CHOOSE_STRIKES)
                            && !combat.id().toString().equals(
                                    provider.optionalString(BAJAZET_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(bajazet -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (bajazet.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(bajazet, 1);
                                bajazet.set(BAJAZET_USED_COMBAT, combat.id().toString());
                                combat.attachEffect(
                                        StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                        bajazet.id(),
                                        bajazet.id(),
                                        bajazet.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
    }

    /**
     * Builds the directed enter-combat action of {@code Beast, The Leatherface of Detroit}
     * ({@code 200179}): enter combat with any ready minion controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder beastEnterCombatAny() {
        String actionId = "200179:enter_combat_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Beast: Enter Combat with Any Ready Minion Controlled by Another Methuselah")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> findOtherPlayerReadyMinions(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherPlayerReadyMinions(game, actor).isEmpty()));
    }

    private static List<UUID> findOtherPlayerReadyMinions(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId == null || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the library-search action of {@code Bindusara, Historian of the Kindred}
     * ({@code 200199}): search controller's library for {@code Arcane Library}, {@code Elder
     * Library}, or {@code Fragment of the Book of Nod}, put it in play paying its normal pool
     * cost, and shuffle the library afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder bindusaraSearchLibraryMaster() {
        String actionId = "200199:search_library_master";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Bindusara: Search Library for Arcane Library / Elder Library / Fragment of the Book of Nod")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            action.targetCard()
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                    .ifPresent(found -> {
                                        Card def = found.optionalCard().orElse(null);
                                        int poolCost = def != null
                                                ? CardCostCalculator.parsePrintedCost(def, Card.POOL_COST)
                                                : 0;
                                        if (ctrl.pool() >= poolCost) {
                                            if (poolCost > 0) {
                                                StandardGameActions.payPool(game, ctrl, poolCost);
                                            }
                                            found.moveTo(Region.IN_PLAY);
                                            found.syncProvidedGameActions();
                                            ctrl.reconcile();
                                        }
                                    });
                            if (!ctrl.library().isEmpty()) {
                                ctrl.shuffle(ctrl.library());
                                ctrl.reconcile();
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> findAffordableBindusaraTargets(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !findAffordableBindusaraTargets(game, actor.controllerId()).isEmpty()));
    }

    private static List<UUID> findAffordableBindusaraTargets(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        int pool = ctrl.pool();
        return ctrl.library().stream()
                .filter(c -> c.optionalString(Attributes.CARD_ID)
                        .map(BINDUSARA_LIBRARY_IDS::contains)
                        .orElse(false))
                .filter(c -> CardCostCalculator.parsePrintedCost(c.card(), Card.POOL_COST) <= pool)
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the once-per-turn post-hunt unlock ability of {@code Blanche Hill} ({@code 200206}):
     * during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful hunt action
     * performed by Blanche, her controller may unlock her.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder blancheHuntUnlock() {
        String actionId = "200206:hunt_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Blanche Hill: Unlock After Successfully Hunting (Once/Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.HUNT
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    return action.state() == ActionState.POST_ACTION
                            || game.view().currentWindow() == GameWindow.POST_ACTION;
                })
                .evaluate((game, av) -> av.provider().ifPresent(blanche -> {
                    blanche.set(Attributes.LOCKED, false);
                    blanche.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

    /**
     * Builds the once-per-combat innate dodge strike of {@code Bronwen} ({@code 200220}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder bronwenDodgeCombatEffect() {
        return CombatEffectDefinition.builder("200220:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder("200220:dodge", StrikeKind.DODGE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

    /**
     * Builds the pre-range setting ability of {@code Cailean} ({@code 200232}): each round of
     * combat before range is determined, set range to {@code CLOSE} or {@code LONG} and skip the
     * Determine Range step.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder caileanSetRange() {
        return GameActionDefinitionBuilder.create("200232:set_range")
                .name("Cailean: Set Combat Range Before Determine Range")
                .use()
                .allowOutOfTurn()
                .argument(OptionChoiceArgument.builder(Attributes.COMBAT_RANGE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose combat range (Close or Long)")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(CombatRange.CLOSE.name(), "Close"),
                                new ArgumentPromptSpec.OptionItem(CombatRange.LONG.name(), "Long")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || combat.step() != CombatStep.BEFORE_RANGE
                            || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    String roundKey = combat.id() + ":" + combat.round();
                    return !roundKey.equals(provider.optionalString(CAILEAN_USED_ROUND).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(cailean -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            CombatRange range = av.optionalString(Attributes.COMBAT_RANGE)
                                    .map(CombatRange::valueOf)
                                    .orElse(CombatRange.CLOSE);
                            cailean.set(CAILEAN_USED_ROUND, combat.id() + ":" + combat.round());
                            combat.setRangeBeforeDetermine(cailean.id(), range, null);
                        })));
    }

    /**
     * Builds the title-stealing directed action provided by {@code Calebros, The Martyr}
     * ({@code 200235}): while Calebros is Prince of New York, any older Camarilla vampire
     * controlled by another Methuselah may steal the Prince of New York title from him as a
     * directed action Calebros cannot block.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder calebrosStealPrinceTitle() {
        return GameActionDefinitionBuilder.create(CALEBROS_STEAL_TITLE_ACTION)
                .name("Calebros: Older Camarilla Vampire Steals Prince of New York Title")
                .action(ActionDefinition.builder(CALEBROS_STEAL_TITLE_ACTION)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor ->
                                action.sourceCard()
                                        .or(() -> action.optionalId(Attributes.PROVIDER)
                                                .filter(game::hasView)
                                                .map(game::getView))
                                        .ifPresent(calebros -> {
                                            if (calebros.enumValue(Attributes.TITLE, Title.class, null).value()
                                                    == Title.PRINCE) {
                                                String city = calebros.optionalString(Attributes.CITY)
                                                        .orElse("New York");
                                                calebros.set(Attributes.TITLE, "");
                                                calebros.set(Attributes.CITY, "");
                                                calebros.set(Attributes.CONTESTED_TITLE, (String) null);
                                                actor.set(Attributes.TITLE, Title.PRINCE);
                                                actor.set(Attributes.CITY, city);
                                                game.reconcile();
                                            }
                                        }))))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            || provider.enumValue(Attributes.TITLE, Title.class, null).value() != Title.PRINCE
                            || !"New York".equalsIgnoreCase(provider.optionalString(Attributes.CITY).orElse(""))
                            || subject == null
                            || subject.id().equals(provider.id())
                            || provider.controllerId().equals(subject.controllerId())) {
                        return false;
                    }
                    return CardRequirements.isVampire().test(game, subject)
                            && subject.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA
                            && subject.integerValue(Attributes.CAPACITY, 0).value()
                                    > provider.integerValue(Attributes.CAPACITY, 0).value();
                });
    }

    /**
     * Builds the hand/ash-heap exchange action of {@code Carlotta Giovanni} ({@code 200245}):
     * {@code +1} stealth action costing 1 blood to exchange 1 card from controller's hand for 1
     * library card in controller's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder carlottaExchangeHandAsh() {
        String actionId = "200245:exchange_hand_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Carlotta Giovanni: Exchange 1 Card in Hand for 1 Library Card in Ash Heap (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            View handCard = action.targetCard().orElse(null);
                            View ashCard = action.optionalId(CARLOTTA_ASH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (handCard == null || ashCard == null
                                    || handCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                                    || ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, ctrl.hand().size());
                            ashCard.moveTo(Region.HAND);
                            ctrl.reconcile();
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            return ctrl != null ? ctrl.hand().stream().map(CardView::id).toList() : List.of();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(CARLOTTA_ASH_CARD)
                        .description("Choose a library card from your ash heap to return to hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> findLibraryCardsInAshHeap(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null
                                    && !ctrl.hand().isEmpty()
                                    && !findLibraryCardsInAshHeap(game, actor.controllerId()).isEmpty();
                        }));
    }

    private static List<UUID> findLibraryCardsInAshHeap(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(CardView::id)
                .toList();
    }
}
