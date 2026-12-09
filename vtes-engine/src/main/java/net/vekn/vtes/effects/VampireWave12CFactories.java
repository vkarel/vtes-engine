package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 Part 2 vampire special-text abilities introduced in Wave 12C.
 * <p>
 * Covers 28 Group 2 Part 2 vampires:
 * <ul>
 *   <li>{@code 200844} Little Tailor of Prague (allies and retainers requiring Tzimisce or [vic] cost -1 blood or pool)</li>
 *   <li>{@code 200898} Magdelena Schaefer (strike cards requiring [tha] cost +1 blood)</li>
 *   <li>{@code 200910} Marcellus (while ready, political actions cost Nosferatu +1 blood)</li>
 *   <li>{@code 201022} Murat (combat cards requiring [ser] cost Ministries +1 blood when in combat with Murat)</li>
 *   <li>{@code 201042} Nefertiti (+1 stealth D action costing 1 blood: put 1 corruption counter on a minion controlled by prey)</li>
 *   <li>{@code 201121} Philip van Vermeer IV (plays cards requiring Ventrue as if Ventrue via {@link CardRequirements})</li>
 *   <li>{@code 201127} Pochtli (+1 stealth action: move up to 2 library cards from ash heap to library and shuffle)</li>
 *   <li>{@code 201152} Rafaele Giovanni (D action: bleed controller's predator)</li>
 *   <li>{@code 201175} Regina Giovanni, The Right Hand of Augustus (allies and retainers cost Regina -1 blood or pool)</li>
 *   <li>{@code 201182} Reverend Blackwood (damaging [tha] strikes inflict +1 damage via {@link VampireCombatRules})</li>
 *   <li>{@code 201184} Rex, The Necronomist (combat cards cost Rex +1 blood)</li>
 *   <li>{@code 201190} Rigby, Crusade Vanguard (failed block vs Sabbat vampire moves 1 blood to predator's bishop via {@link VampireActionRules})</li>
 *   <li>{@code 201236} Saqqaf, Keeper of the Grand Temple of Set (once/turn gain 1 pool after successful [ser] action via {@link VampireActionRules})</li>
 *   <li>{@code 201237} Sarah Brando (-1 stealth directed at controller of a ready bishop or archbishop via {@link VampireActionRules})</li>
 *   <li>{@code 201259} Sela (after becoming an archbishop, each ready bishop controlled by prey burns 1 blood via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201310} Spiridonas (once/turn burn X+2 blood for +X bleed on current action)</li>
 *   <li>{@code 201311} Spleen, Georgio Gutterpunk (if blocked by an older vampire, burns 1 blood before block resolution via {@link VampireActionRules})</li>
 *   <li>{@code 201331} Synesios (burn 1 pool after playing an OOT master for +1 master action next turn; cannot use [cel] cards via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201355} Tereza Rostas (D action costing 2 blood: steal the Edge)</li>
 *   <li>{@code 201367} Thomas Steed, The Angry (+1 stealth action: search library for melee weapon to hand, discard down, shuffle)</li>
 *   <li>{@code 201412} Unre, Keeper of Golgotha (opposing minion burned in combat adds trap counter via {@link VampireLifecycleRules}; +1 intercept per trap counter via {@link VampireActionRules})</li>
 *   <li>{@code 201413} Ur-Shulgi, The Shepherd (unlock phase search library for Tajdid and move to hand)</li>
 *   <li>{@code 201439} Victor Gerard (plays cards requiring Camarilla, and while Baron also Prince, via {@link CardRequirements})</li>
 *   <li>{@code 201473} Wolf Valentine (1 optional press to continue combat vs Tremere)</li>
 *   <li>{@code 201488} Yong-Sun, Harmonist (D action: burn top card of prey's crypt)</li>
 *   <li>{@code 201489} Yong-Sun, Harmonist (ADV) (+X bleed where X = vampires in target Methuselah's ash heap via {@link VampireActionRules})</li>
 *   <li>{@code 201495} Yusuf, Scribe of Alamut (after successful equip of Banu Haqim equipment, unlock during discard phase)</li>
 *   <li>{@code 201500} Zahir, Hand of the Silsila (+1 stealth action: search library for a contract card to hand, discard down, shuffle)</li>
 * </ul>
 */
public final class VampireWave12CFactories {

    /** KRCG card ID for {@code Tajdid} ({@code Ur-Shulgi} {@code 201413}). */
    public static final String CARD_TAJDID = "101927";

    /** Argument key storing first ash-heap library card chosen by {@code Pochtli} ({@code 201127}). */
    public static final String POCHTLI_CARD_1 = "pochtliCard1";

    /** Argument key storing optional second ash-heap library card chosen by {@code Pochtli} ({@code 201127}). */
    public static final String POCHTLI_CARD_2 = "pochtliCard2";

    /** Boolean flag marking that {@code Sela} ({@code 201259}) already fired her becoming-archbishop trigger. */
    public static final String SELA_ARCHBISHOP_FIRED = "selaArchbishopFired";

    /** Boolean flag on {@code Saqqaf} ({@code 201236}) tracking once-per-turn Serpentis pool gain. */
    public static final String SAQQAF_POOL_USED = "saqqafPoolUsed";

    /** Boolean flag on {@code Synesios} ({@code 201331}) arming the OOT master 1-pool bonus master-action prompt. */
    public static final String SYNESIOS_OOT_READY = "synesiosOotReady";

    /** Minion integer counter storing trap counters on {@code Unre, Keeper of Golgotha} ({@code 201412}). */
    public static final String UNRE_TRAP_COUNTERS = "unreTrapCounters";

    /** Boolean flag on {@code Yusuf, Scribe of Alamut} ({@code 201495}) arming discard-phase unlock. */
    public static final String YUSUF_UNLOCK_READY = "yusufUnlockReady";

    /** Argument key for library card searched by {@code Thomas Steed} / {@code Ur-Shulgi} / {@code Zahir}. */
    public static final String SEARCH_LIBRARY_CARD = "searchLibraryCard";

    private VampireWave12CFactories() {
    }

    /**
     * Cost modifier for {@code Little Tailor of Prague} ({@code 200844}): allies and retainers
     * requiring a Tzimisce or Vicissitude ({@code [vic]}) cost the Tailor 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier littleTailorCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200844".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card c = ctx.card();
            String type = c.get(Card.TYPE);
            if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean reqTzim = "Tzimisce".equalsIgnoreCase(c.get(Card.CLAN));
            boolean reqVic = c.get(Disciplines.VICISSITUDE) != null && !c.get(Disciplines.VICISSITUDE).isBlank();
            if (!reqTzim && !reqVic) {
                return CostModifier.CostDelta.ZERO;
            }
            return minusOneBloodOrPool(ctx);
        };
    }

    /**
     * Cost modifier for {@code Magdelena Schaefer} ({@code 200898}): strike cards requiring Blood
     * Sorcery ({@code [tha]}) cost Magdalena 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier magdelenaThaStrikeSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200898".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card c = ctx.card();
            if (!"Combat".equalsIgnoreCase(c.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (c.get(Disciplines.BLOOD_SORCERY) == null || c.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isStrikeCard = ctx.game() != null && c.gameActions(ctx.game())
                    .anyMatch(ga -> ga.combatEffectDefinition()
                            .flatMap(CombatEffectDefinition::strikeDefinition)
                            .isPresent());
            return isStrikeCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Cost modifier for {@code Marcellus} ({@code 200910}): while Marcellus is ready, political
     * actions cost Nosferatu 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier marcellusNosferatuPoliticalSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Political Action".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!CardRequirements.hasClan("Nosferatu").test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean marcellusReady = ctx.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && "200910".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return marcellusReady ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Cost modifier for {@code Murat} ({@code 201022}): combat cards requiring Serpentis
     * ({@code [ser]}) cost Ministries 1 additional blood when in combat with Murat.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier muratSerpentisCombatSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.card().get(Disciplines.SERPENTIS) == null || ctx.card().get(Disciplines.SERPENTIS).isBlank()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!CardRequirements.hasClan("Ministry").test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            CombatView combat = ctx.game().view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
            if (oppId != null && ctx.game().hasView(oppId)) {
                View opp = ctx.game().getView(oppId);
                if (!opp.isContested() && "201022".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostModifier.CostDelta.blood(1);
                }
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Cost modifier for {@code Regina Giovanni, The Right Hand of Augustus} ({@code 201175}):
     * allies and retainers cost Regina 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier reginaGiovanniAllyRetainerDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201175".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
                return CostModifier.CostDelta.ZERO;
            }
            return minusOneBloodOrPool(ctx);
        };
    }

    /**
     * Cost modifier for {@code Rex, The Necronomist} ({@code 201184}): combat cards cost Rex
     * {@code +1} blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier rexCombatSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201184".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return (ctx.actionType() == GameActionType.COMBAT || "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)))
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    private static CostModifier.CostDelta minusOneBloodOrPool(CostModifier.CostContext ctx) {
        if (ctx.baseBloodCost() > 0) {
            return CostModifier.CostDelta.blood(-1);
        }
        if (ctx.basePoolCost() > 0) {
            return CostModifier.CostDelta.pool(-1);
        }
        return CostModifier.CostDelta.ZERO;
    }

    /**
     * Builds the {@code +1} stealth directed action of {@code Nefertiti} ({@code 201042}): cost 1
     * blood; put 1 corruption counter on a minion controlled by your prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nefertitiCorruptionAction() {
        return GameActionDefinitionBuilder.create("201042:put_corruption_counter")
                .name("Nefertiti: Put 1 Corruption Counter on Prey's Minion (+1 Stealth D, 1 Blood)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View nefertiti = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (nefertiti == null || target == null || !target.isInPlay()
                                    || nefertiti.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(nefertiti, 1);
                            StandardGameActions.addCorruptionCounter(target, nefertiti.controllerId(), 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(n -> findPreyReadyMinions(av.game(), n))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && !findPreyReadyMinions(game, subject).isEmpty()));
    }

    private static List<UUID> findPreyReadyMinions(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code +1} stealth action of {@code Pochtli} ({@code 201127}): move up to two
     * library cards from controller's ash heap to controller's library (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pochtliAshToLibrary() {
        return GameActionDefinitionBuilder.create("201127:ash_to_library")
                .name("Pochtli: Move Up to 2 Library Cards from Ash Heap to Library (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View pochtli = action.actingMinion().orElse(null);
                            if (pochtli == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(pochtli.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            for (String key : List.of(POCHTLI_CARD_1, POCHTLI_CARD_2)) {
                                action.optionalId(key)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.ASH_HEAP)
                                        .ifPresent(c -> {
                                            c.moveTo(Region.LIBRARY);
                                            c.set(Attributes.INDEX, ctrl.library().size());
                                        });
                            }
                            shuffleLibrary(ctrl);
                        }))
                .argument(EntityChoiceArgument.builder(POCHTLI_CARD_1)
                        .description("Choose a library card from your ash heap to shuffle into your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(p -> findAshHeapLibraryCards(av.game(), p, null))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(POCHTLI_CARD_2)
                        .description("Choose a second library card from your ash heap to shuffle into your library (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID first = av.optionalId(POCHTLI_CARD_1).orElse(null);
                            return av.subject()
                                    .map(p -> findAshHeapLibraryCards(av.game(), p, first))
                                    .orElse(List.of());
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findAshHeapLibraryCards(game, subject, null).isEmpty()));
    }

    private static List<UUID> findAshHeapLibraryCards(Game game, View actor, UUID excludeId) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(c -> excludeId == null || !excludeId.equals(c.id()))
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the directed bleed-predator action of {@code Rafaele Giovanni} ({@code 201152}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rafaeleBleedPredator() {
        return GameActionDefinitionBuilder.create("201152:bleed_predator")
                .name("Rafaele Giovanni: Bleed Your Predator (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .bleed(0)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(r -> {
                                    PlayerView ctrl = av.game().view().player(r.controllerId());
                                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                                    return (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id()))
                                            ? List.of(pred.id())
                                            : List.<UUID>of();
                                })
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id());
                        }));
    }

    /**
     * Builds the once-per-turn bleed boost ability of {@code Spiridonas} ({@code 201310}): burn
     * {@code X+2} blood to get {@code +X} bleed for the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder spiridonasBurnForBleed() {
        String actionId = "201310:burn_for_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Spiridonas: Burn X+2 Blood for +X Bleed")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0) - 2))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.isUsedThisTurn(actionId)
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 3) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            return act != null
                                    && subject.id().equals(act.actingMinionId())
                                    && act.actionKind() == net.vekn.vtes.enums.ActionKind.BLEED;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(spir -> {
                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                    int cost = x + 2;
                    if (x < 1 || spir.optionalInteger(Attributes.BLOOD, 0) < cost) {
                        return;
                    }
                    StandardGameActions.payBlood(spir, cost);
                    game.view().currentAction().ifPresent(act -> act.set(
                            Attributes.BLEED_AMOUNT,
                            act.optionalInteger(Attributes.BLEED_AMOUNT, 0) + x));
                    spir.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the out-of-turn master bonus ability of {@code Synesios} ({@code 201331}): after
     * controller plays an out-of-turn master card, burn 1 pool to gain {@code +1} master phase
     * action at the start of controller's next master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder synesiosOotBonusMasterAction() {
        return GameActionDefinitionBuilder.create("201331:oot_bonus_master_action")
                .name("Synesios: Burn 1 Pool for +1 Master Action Next Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(SYNESIOS_OOT_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(syn -> {
                    PlayerView ctrl = game.view().player(syn.controllerId());
                    if (ctrl == null || ctrl.pool() < 1) {
                        return;
                    }
                    StandardGameActions.payPool(game, ctrl, 1);
                    ctrl.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN,
                            ctrl.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0) + 1);
                    syn.set(SYNESIOS_OOT_READY, (String) null);
                }));
    }

    /**
     * Builds the directed action of {@code Tereza Rostas} ({@code 201355}): cost 2 blood; steal
     * the Edge from another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder terezaStealEdge() {
        return GameActionDefinitionBuilder.create("201355:steal_edge")
                .name("Tereza Rostas: Steal the Edge (D, 2 Blood)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View tereza = action.actingMinion().orElse(null);
                            if (tereza == null || tereza.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            StandardGameActions.payBlood(tereza, 2);
                            game.view().set(Attributes.EDGE_HOLDER, tereza.controllerId());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(t -> findOtherEdgeHolder(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && !findOtherEdgeHolder(game, subject).isEmpty()));
    }

    private static List<UUID> findOtherEdgeHolder(Game game, View tereza) {
        UUID holder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
        if (holder == null || holder.equals(tereza.controllerId())) {
            return List.of();
        }
        return List.of(holder);
    }

    /**
     * Builds the {@code +1} stealth library-search action of {@code Thomas Steed, The Angry}
     * ({@code 201367}): search library for a melee weapon, move to hand, discard down, shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder thomasSteedSearchMeleeWeapon() {
        return librarySearchToHandAction(
                "201367:search_melee_weapon",
                "Thomas Steed: Search Library for Melee Weapon (+1 Stealth)",
                c -> c.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false));
    }

    /**
     * Builds the unlock-phase library-search ability of {@code Ur-Shulgi, The Shepherd}
     * ({@code 201413}): if ready during controller's unlock phase, search library for a card named
     * {@code Tajdid} ({@code 101927}), reveal it, and move it to hand (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder urShulgiSearchTajdid() {
        String actionId = "201413:search_tajdid";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ur-Shulgi: Search Library for Tajdid")
                .use()
                .argument(EntityChoiceArgument.builder(SEARCH_LIBRARY_CARD)
                        .description("Choose a Tajdid card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(u -> findLibraryCardsMatching(av.game(), u.controllerId(),
                                        c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null))))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findLibraryCardsMatching(game, provider.controllerId(),
                                c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                .isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ur -> av.optionalId(SEARCH_LIBRARY_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(ur.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            moveLibraryCardToHandAndShuffle(ctrl, card);
                            ur.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the conditional press-to-continue ability of {@code Wolf Valentine} ({@code 201473}):
     * 1 optional press per combat, only usable to continue combat, when in combat with a Tremere.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wolfValentineTremerePress() {
        String actionId = "201473:tremere_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Wolf Valentine: 1 Optional Press to Continue vs Tremere")
                .combat(CombatEffectDefinition.builder("201473:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201473:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedInCombat(actionId)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.PRESS) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && hasClan("Tremere").test(game, game.getView(oppId));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(w -> w.markUsedInCombat(actionId)));
    }

    /**
     * Builds the directed action of {@code Yong-Sun, Harmonist} ({@code 201488}): burn the top
     * card of your prey's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder yongSunBurnPreyCrypt() {
        return GameActionDefinitionBuilder.create("201488:burn_prey_crypt")
                .name("Yong-Sun: Burn Top Card of Prey's Crypt (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetPlayerId()
                                .map(game.view()::player)
                                .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                                .ifPresent(prey -> {
                                    CardView top = prey.crypt().stream()
                                            .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                            .orElse(prey.crypt().getFirst());
                                    top.moveTo(Region.ASH_HEAP);
                                    prey.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(y -> findPreyWithNonEmptyCrypt(av.game(), y))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyWithNonEmptyCrypt(game, subject).isEmpty()));
    }

    private static List<UUID> findPreyWithNonEmptyCrypt(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        return (prey != null && !prey.isOusted() && !prey.crypt().isEmpty())
                ? List.of(prey.id())
                : List.of();
    }

    /**
     * Builds the discard-phase unlock ability of {@code Yusuf, Scribe of Alamut} ({@code 201495}):
     * if Yusuf performed a successful action to equip an equipment requiring a Banu Haqim this
     * turn, he can unlock during controller's discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder yusufDiscardUnlock() {
        return GameActionDefinitionBuilder.create("201495:discard_unlock")
                .name("Yusuf: Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(YUSUF_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(yusuf -> {
                    yusuf.set(Attributes.LOCKED, false);
                    yusuf.set(YUSUF_UNLOCK_READY, (String) null);
                }));
    }

    /**
     * Builds the {@code +1} stealth library-search action of {@code Zahir, Hand of the Silsila}
     * ({@code 201500}): search library for a contract card, reveal it, move to hand, discard down,
     * and shuffle afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder zahirSearchContract() {
        return librarySearchToHandAction(
                "201500:search_contract",
                "Zahir: Search Library for Contract Card (+1 Stealth)",
                VampireWave12CFactories::isContractLibraryCard);
    }

    private static boolean isContractLibraryCard(CardView c) {
        String cid = c.optionalString(Attributes.CARD_ID).orElse(null);
        if (cid != null && VampireWave11GFactories.CONTRACT_CARD_IDS.contains(cid)) {
            return true;
        }
        Card card = c.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub != null && sub.toLowerCase(Locale.ROOT).contains("contract")) {
            return true;
        }
        String name = card.name();
        return name != null && name.toLowerCase(Locale.ROOT).contains("contract");
    }

    private static GameActionDefinitionBuilder librarySearchToHandAction(
            String actionId,
            String actionName,
            java.util.function.Predicate<CardView> matcher) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            View found = action.optionalId(SEARCH_LIBRARY_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (actor == null || found == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            moveLibraryCardToHandAndShuffle(ctrl, found);
                            if (ctrl.hand().size() > ctrl.handSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(SEARCH_LIBRARY_CARD)
                        .description("Choose a matching card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject()
                                .map(a -> findLibraryCardsMatching(av.game(), a.controllerId(), matcher))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findLibraryCardsMatching(game, subject.controllerId(), matcher).isEmpty()));
    }

    private static List<UUID> findLibraryCardsMatching(
            Game game, UUID playerId, java.util.function.Predicate<CardView> matcher) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(matcher)
                .map(View::id)
                .toList();
    }

    private static void moveLibraryCardToHandAndShuffle(PlayerView ctrl, View card) {
        int nextHandIndex = ctrl.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        card.moveTo(Region.HAND);
        card.set(Attributes.INDEX, nextHandIndex);
        shuffleLibrary(ctrl);
    }

    private static void shuffleLibrary(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.library());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }
}
