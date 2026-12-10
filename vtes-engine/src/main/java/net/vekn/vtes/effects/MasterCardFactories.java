package net.vekn.vtes.effects;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSlave;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 6 keyword-structured Master cards:
 * Clan/Discipline Paths, Investments, Trophies, Hunting Grounds, Discipline/Trifle buffs,
 * and iconic one-shot Masters.
 */
public final class MasterCardFactories {

    private static final String MASTER_TYPE = "Master";

    private static final List<ArgumentPromptSpec.OptionItem> VAMPIRE_DISCIPLINE_OPTIONS = List.of(
            Disciplines.ABOMBWE, Disciplines.ANIMALISM, Disciplines.AUSPEX, Disciplines.BLOOD_SORCERY,
            Disciplines.CELERITY, Disciplines.CHIMERSTRY, Disciplines.DAIMOINON, Disciplines.DEMENTATION,
            Disciplines.DOMINATE, Disciplines.FORTITUDE, Disciplines.MELPOMINEE, Disciplines.MYTHERCERIA,
            Disciplines.NECROMANCY, Disciplines.OBEAH, Disciplines.OBFUSCATE, Disciplines.OBLIVION,
            Disciplines.OBTENEBRATION, Disciplines.POTENCE, Disciplines.PRESENCE, Disciplines.PROTEAN,
            Disciplines.QUIETUS, Disciplines.SANGUINUS, Disciplines.SERPENTIS, Disciplines.SPIRITUS,
            Disciplines.TEMPORIS, Disciplines.THANATOSIS, Disciplines.VALEREN, Disciplines.VICISSITUDE,
            Disciplines.VISCERATIKA)
            .stream()
            .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
            .toList();

    private MasterCardFactories() {
    }

    // -------------------------------------------------------------------------
    // Group A: Clan/Discipline Cost-Reduction Paths (10 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds a unique Clan/Discipline Path master card (cost 1 pool, requires ready clan vampire):
     * cards requiring {@code disciplineCode} cost vampires of {@code clan} (and slave only when
     * {@code slaveOnly} is {@code true}) 1 fewer blood; any minion may burn this card as a directed
     * action that inflicts 1 unpreventable environmental damage on acting vampires.
     *
     * @param id             KRCG card identifier
     * @param name           printed card name
     * @param clan           required and discounted clan name
     * @param disciplineCode 3-letter discipline code (e.g. {@code "qui"})
     * @param slaveOnly      {@code true} for {@code The Path of Service} (slave Gargoyles only)
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathCostReductionMaster(
            String id,
            String name,
            String clan,
            String disciplineCode,
            boolean slaveOnly) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(clan, "Clan is null");
        Objects.requireNonNull(disciplineCode, "Discipline code is null");
        String discName = DisciplineHelper.toDiscipline(disciplineCode);
        return CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .unique()
                .clan(clan)
                .poolCost(1)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean pathActive = ctx.game().views()
                            .anyMatch(v -> v.isInPlay()
                                    && !v.isContested()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!pathActive) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (ctx.card().get(discName) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View payer = ctx.payingMinion();
                    if (!hasClan(clan).test(ctx.game(), payer)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (slaveOnly && !isSlave().test(ctx.game(), payer)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return CostModifier.CostDelta.blood(-1);
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), controlsReadyClan(clan)))
                        .evaluate((game, av) -> StandardGameActions.putPlayedMasterInPlay(
                                game, av, game.view().player(av.controllerId()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn " + name)
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(pid -> game.views().filter(v -> pid.equals(v.id())).findFirst())
                                            .ifPresent(path -> {
                                                path.moveTo(Region.ASH_HEAP);
                                                game.reconcile();
                                            });
                                    action.actingMinion()
                                            .filter(actor -> isVampire().test(game, actor))
                                            .ifPresent(actor -> applyUnpreventableNormalDamage(game, actor, 1));
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null));
    }

    // -------------------------------------------------------------------------
    // Group B: Investments (4 unfinished cards + Swiss Cut hook)
    // -------------------------------------------------------------------------

    /**
     * Builds a standard Investment master card that enters play with blood determined by
     * {@code initialBloodSupplier}, provides a master phase action to move 1 blood to pool,
     * and burns when its last blood counter is removed.
     *
     * @param id                   KRCG card identifier
     * @param name                 printed card name
     * @param poolCost             printed pool cost
     * @param requiredClan         optional required clan, or {@code null}
     * @param initialBloodSupplier computes starting blood when played
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder investmentMaster(
            String id,
            String name,
            int poolCost,
            String requiredClan,
            BiFunction<Game, GameActionView, Integer> initialBloodSupplier) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(initialBloodSupplier, "initialBloodSupplier is null");
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .investment();
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (requiredClan != null && !requiredClan.isBlank()) {
            b.clan(requiredClan);
        }
        BiPredicate<Game, View> usable = (game, subject) -> true;
        if (poolCost > 0) {
            usable = allOf(usable, canPayPool(poolCost));
        }
        if (requiredClan != null && !requiredClan.isBlank()) {
            usable = allOf(usable, controlsReadyClan(requiredClan));
        }
        return b.gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(usable)
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            int blood = Math.max(0, initialBloodSupplier.apply(game, av));
                            if (blood <= 0) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                            } else {
                                StandardGameActions.putPlayedMasterInPlay(game, av, player);
                                av.provider().ifPresent(card -> card.set(Attributes.BLOOD, blood));
                            }
                            game.reconcile();
                        }))
                .providedGameAction(withdrawInvestmentBloodToPool(id, name));
    }

    /**
     * Builds {@code Protracted Investment} ({@code 101502}): cost 2 pool, enters with 5 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder protractedInvestment(String id) {
        return investmentMaster(id, "Protracted Investment", 2, null, (game, av) -> 5);
    }

    /**
     * Builds {@code Short-Term Investment} ({@code 101769}): cost 1 pool, enters with 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shortTermInvestment(String id) {
        return investmentMaster(id, "Short-Term Investment", 1, null, (game, av) -> 3);
    }

    /**
     * Builds {@code Ventrue Investment} ({@code 102110}): requires Ventrue antitribu; enters with
     * 1 blood per Ventrue antitribu you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ventrueInvestment(String id) {
        return investmentMaster(id, "Ventrue Investment", 0, "Ventrue antitribu", (game, av) -> {
            UUID ctrlId = av.controllerId();
            return (int) game.views()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> isVampire().test(game, v) && hasClan("Ventrue antitribu").test(game, v))
                    .count();
        });
    }

    /**
     * Builds {@code Swiss Cut} ({@code 101917}): unique investment, Giovanni; enters with 2 blood;
     * master action moves 1 blood to your pool or to a ready Giovanni you control; gains 1 blood
     * whenever any Methuselah plays an investment card; burns when it has no blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swissCut(String id) {
        return CardBuilder.create(id)
                .name("Swiss Cut")
                .type(MASTER_TYPE)
                .unique()
                .investment()
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan("Giovanni"))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            av.provider().ifPresent(card -> card.set(Attributes.BLOOD, 2));
                            game.reconcile();
                        }))
                .providedGameAction(withdrawInvestmentBloodToPool(id, "Swiss Cut"))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":withdraw_giovanni")
                        .name("Swiss Cut: Move 1 Blood to Ready Giovanni")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && controlsReadyClan("Giovanni").test(game, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID ctrlId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(g, v) && hasClan("Giovanni").test(g, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            StandardGameActions.gainBloodCapped(target, 1);
                            if (remaining <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                card.moveTo(Region.ASH_HEAP);
                            } else {
                                card.set(Attributes.BLOOD, remaining);
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":investment_played")
                        .name("Swiss Cut: +1 Blood When Investment Played")
                        .onCardPlayed()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .ifPresent(swissCut -> {
                                    UUID playedEntityId = context.subjectId();
                                    String actionId = context.actionId().orElse(null);
                                    Card playedCard = context.sourceCardDefId()
                                            .map(defId -> game.cards().byId(defId))
                                            .orElse(null);
                                    if (playedEntityId == null
                                            || playedEntityId.equals(swissCut.id())
                                            || playedCard == null
                                            || !playedCard.isInvestment()
                                            || actionId == null
                                            || !playedCard.gameActionIds().contains(actionId)) {
                                        return;
                                    }
                                    swissCut.set(Attributes.BLOOD,
                                            swissCut.optionalInteger(Attributes.BLOOD, 0) + 1);
                                })));
    }

    // -------------------------------------------------------------------------
    // Group C: Trophies (6 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Trophy: Domain} ({@code 102031}): +1 intercept; once each action, attached
     * vampire can burn 1 blood to unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyDomain(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Domain")
                .type(MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_block")
                        .name("Trophy: Domain: Burn 1 Blood to Unlock and Block")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> {
                                    effect.subject().ifPresent(vamp -> {
                                        StandardGameActions.payBlood(vamp, 1);
                                        vamp.set(Attributes.LOCKED, false);
                                    });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .map(a -> !a.id().toString().equals(
                                                provider.optionalString("usedAction:" + id).orElse(null)))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> game.view().currentAction()
                                .ifPresent(a -> provider.set("usedAction:" + id, a.id().toString())))));
    }

    /**
     * Builds {@code Trophy: Hunting Ground} ({@code 102032}): Trophy, Hunting ground; during your
     * unlock phase, the attached vampire gains 2 blood from the blood bank (max 1 HG/turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyHuntingGround(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Hunting Ground")
                .type(MASTER_TYPE)
                .trophy()
                .huntingGround()
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Trophy: Hunting Ground: Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && subject != null
                                && subject.isInPlay()
                                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false)
                                && subject.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(host -> {
                            provider.set(Attributes.HUNTING_GROUND_USED, 1);
                            host.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(host, 2);
                        }))));
    }

    /**
     * Builds {@code Trophy: Library} ({@code 102033}): controller of attached vampire gets +2 hand size
     * (enforced in {@link PlayerView#handSize()}); max 2 per vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyLibrary(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Library")
                .type(MASTER_TYPE)
                .trophy()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.HAND_SIZE;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || !(host instanceof PlayerView target)) {
                            return current;
                        }
                        boolean attachedToControlled = provider.optionalId(Attributes.ATTACHED_TO)
                                .filter(provider.game()::hasView)
                                .map(provider.game()::getView)
                                .filter(h -> h.isInPlay() && !h.isContested())
                                .map(h -> target.id().equals(h.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .orElse(false);
                        if (!attachedToControlled) {
                            return current;
                        }
                        int base = current.value() != null && !current.value().isBlank()
                                ? Integer.parseInt(current.value())
                                : 0;
                        return current.alter(Integer.toString(base + 2), "Trophy: Library");
                    }
                })
                .gameAction(playUnattachedTrophy(0));
    }

    /**
     * Builds {@code Trophy: No Questions} ({@code 102034}): enters with 2 counters; when attached
     * vampire announces an action, may burn a counter to make the action unblockable; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyNoQuestions(String id) {
        return CardBuilder.create(id)
                .name("Trophy: No Questions")
                .type(MASTER_TYPE)
                .trophy()
                .gameAction(playUnattachedTrophy(2))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unblockable")
                        .name("Trophy: No Questions: Burn Counter for Unblockable")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> true))
                        .assignable(isVampire())
                        .usable(allOf(isActingMinion(), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.COUNTERS, 2) > 0
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(trophy -> {
                            int remaining = trophy.optionalInteger(Attributes.COUNTERS, 2) - 1;
                            if (remaining <= 0) {
                                trophy.set(Attributes.COUNTERS, 0);
                                trophy.moveTo(Region.ASH_HEAP);
                            } else {
                                trophy.set(Attributes.COUNTERS, remaining);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Trophy: Revered} ({@code 102037}): attached vampire gets +2 bleed; max 1 per vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyRevered(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Revered")
                .type(MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(playUnattachedTrophy(0));
    }

    /**
     * Builds {@code Trophy: Safe Passage} ({@code 102038}): while attached vampire is ready, cannot be
     * targeted by other Methuselahs' actions (enforced in {@link net.vekn.vtes.cards.CardRequirements#isBlockedByTargetingImmunity}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophySafePassage(String id) {
        return CardBuilder.create(id)
                .name("Trophy: Safe Passage")
                .type(MASTER_TYPE)
                .trophy()
                .hostImmuneToOtherPlayerActions(true)
                .gameAction(playUnattachedTrophy(0));
    }

    // -------------------------------------------------------------------------
    // Group D: Hunting Ground Locations (2 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Gurchon Hall} ({@code 100871}): unique location, cost 3 pool, requires ready
     * Cardinal or Regent, Hunting ground; during your unlock phase, move 1 blood to each of the
     * two oldest ready vampires you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gurchonHall(String id) {
        BiPredicate<Game, View> req = controlsMinionMatching(
                allOf(isReady(), vampireWithTitle(Title.CARDINAL, Title.REGENT)));
        return CardBuilder.create(id)
                .name("Gurchon Hall")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(3)
                .gameAction(MasterLocationActions.huntingGroundPlay(3, req))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Gurchon Hall: Move 1 Blood to Two Oldest Ready Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !eligibleOldestReadyVampires(game, subject.id()).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID ctrlId = av.controllerId();
                            List<View> targets = eligibleOldestReadyVampires(game, ctrlId);
                            if (targets.isEmpty()) {
                                return;
                            }
                            provider.set(Attributes.HUNTING_GROUND_USED, 1);
                            for (View v : targets) {
                                v.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                                StandardGameActions.gainBloodCapped(v, 1);
                            }
                        })));
    }

    /**
     * Builds {@code Kingston Penitentiary, Ontario} ({@code 101060}): unique location, cost 4 pool,
     * Hunting ground; during your unlock phase move 1 blood to a ready vampire you control; any other
     * Methuselah may give you 1 pool during their unlock phase to lock this card and move 1 blood to
     * a ready vampire they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kingstonPenitentiary(String id) {
        return CardBuilder.create(id)
                .name("Kingston Penitentiary, Ontario")
                .type(MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(4)
                .gameAction(MasterLocationActions.huntingGroundPlay(4, null))
                .providedGameAction(MasterLocationActions.huntingGroundGainBlood())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rent")
                        .name("Kingston Penitentiary: Pay 1 Pool to Controller for 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, v)
                                        && v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID activeId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(g, v))
                                            .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView payer = game.view().player(av.controllerId());
                            PlayerView owner = game.view().player(provider.controllerId());
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            StandardGameActions.payPool(game, payer, 1);
                            owner.set(Attributes.POOL, owner.pool() + 1);
                            provider.set(Attributes.LOCKED, true);
                            target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                        })));
    }

    // -------------------------------------------------------------------------
    // Group E: Discipline, Trifle, Clan Buff & One-Shot Masters (15 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Agent of Power} ({@code 100025}): unique, Master: Discipline, Trifle; put on a
     * vampire you control and choose a Discipline to gain +1 level; burns during your discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder agentOfPower(String id) {
        return CardBuilder.create(id)
                .name("Agent of Power")
                .type(MASTER_TYPE)
                .unique()
                .disciplineMaster()
                .trifle()
                .attributeEffect(dynamicChosenDisciplineEffect("Agent of Power"))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .effect((game, trigger, context) -> {
                            UUID activeId = game.view().activePlayerId();
                            game.views()
                                    .filter(v -> v.isInPlay()
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> Objects.equals(
                                            activeId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .toList()
                                    .forEach(card -> {
                                        card.moveTo(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsMinionMatching(allOf(isVampire(), anyOf(isReady(), isInTorpor()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledVampiresInPlay(av.game(), av.controllerId()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(VAMPIRE_DISCIPLINE_OPTIONS)
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Spontaneous Power} ({@code 101855}): unique master, cost 2 pool, counts as
     * Master: Discipline; put on any vampire and choose a Discipline to gain +1 level.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spontaneousPower(String id) {
        return CardBuilder.create(id)
                .name("Spontaneous Power")
                .type(MASTER_TYPE)
                .unique()
                .disciplineMaster()
                .poolCost(2)
                .attributeEffect(dynamicChosenDisciplineEffect("Spontaneous Power"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                canPayPool(2),
                                existsViewMatching(allOf(isVampire(), anyOf(isReady(), isInTorpor())))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(VAMPIRE_DISCIPLINE_OPTIONS)
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Ancestor Spirit} ({@code 100061}): unique master; put on a Laibon with capacity
     * above 4; gets +1 bleed and +1 vote in any referendum he or she calls (enforced in
     * {@link net.vekn.vtes.views.ReferendumView}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ancestorSpirit(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(), hasSect(Sect.LAIBON), hasMinCapacity(5), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Ancestor Spirit")
                .type(MASTER_TYPE)
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, net.vekn.vtes.views.ReferendumView referendum,
                            View source, View minion) {
                        return referendum.callingMinionId().map(minion.id()::equals).orElse(false)
                                && source.optionalId(Attributes.ATTACHED_TO).map(minion.id()::equals).orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(attachMasterToMinion(validHost, false));
    }

    /**
     * Builds {@code Bay and Howl} ({@code 100143}) or {@code Convergence} ({@code 100421}):
     * move 1 blood from each ready vampire of {@code clan} you control to a vampire of {@code clan}
     * in your uncontrolled region.
     *
     * @param id   KRCG card identifier
     * @param name printed card name
     * @param clan required clan name
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clanBloodToUncontrolledMaster(String id, String name, String clan) {
        return CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .clan(clan)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                controlsReadyClan(clan),
                                (game, subject) -> !uncontrolledClanVampires(game, subject.id(), clan).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledClanVampires(av.game(), av.controllerId(), clan))
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                            int moved = 0;
                            for (View v : game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v) && hasClan(clan).test(game, v))
                                    .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .toList()) {
                                StandardGameActions.payBlood(v, 1);
                                moved++;
                            }
                            if (moved > 0) {
                                StandardGameActions.gainBlood(target, moved);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Blood Buff} ({@code 100196}): Trifle, Blood Brother; put on a ready Blood Brother
     * you control for +1 level of Sanguinus {@code [san]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodBuff(String id) {
        BiPredicate<Game, View> validHost = allOf(isVampire(), hasClan("Blood Brother"), isReady());
        return CardBuilder.create(id)
                .name("Blood Buff")
                .type(MASTER_TYPE)
                .trifle()
                .clan("Blood Brother")
                .disciplineEffect("san")
                .gameAction(attachMasterToMinion(validHost, true));
    }

    /**
     * Builds {@code Cadet} ({@code 100275}): Trifle; put on a non-Black Hand Sabbat vampire in your
     * uncontrolled region (max 1 Cadet); while controlled, that vampire is Black Hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cadet(String id) {
        return CardBuilder.create(id)
                .name("Cadet")
                .type(MASTER_TYPE)
                .trifle()
                .attributeEffect(booleanTrueEffect(Card.BLACK_HAND, "Black Hand from Cadet"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, subject) -> !eligibleCadetTargets(game, subject.id(), id).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> eligibleCadetTargets(av.game(), av.controllerId(), id))
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Carnivale} ({@code 100299}): unique master; put on a ready Toreador; you may burn
     * this card to give this Toreador +1 stealth for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carnivale(String id) {
        BiPredicate<Game, View> validHost = allOf(isVampire(), hasClan("Toreador"), isReady());
        return CardBuilder.create(id)
                .name("Carnivale")
                .type(MASTER_TYPE)
                .unique()
                .gameAction(attachMasterToMinion(validHost, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Carnivale: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Carnivale"))
                        .assignable(allOf(isVampire(), hasClan("Toreador")))
                        .usable(allOf(isReady(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.moveTo(Region.ASH_HEAP);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Deal with the Devil} ({@code 100506}): discard your hand and draw a new one;
     * do not replace this card until after you discard your hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dealWithTheDevil(String id) {
        return CardBuilder.create(id)
                .name("Deal with the Devil")
                .type(MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<CardView> toDiscard = List.copyOf(player.hand());
                            for (CardView card : toDiscard) {
                                card.moveTo(Region.ASH_HEAP);
                            }
                            player.reconcile();
                        }));
    }

    /**
     * Builds {@code Feral Spirit} ({@code 100721}): put on a Gangrel or Gangrel antitribu you control;
     * becomes Ahrimane and Sabbat, gains +1 level of Spiritus {@code [spi]}, and becomes sterile.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder feralSpirit(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                anyOf(hasClan("Gangrel"), hasClan("Gangrel antitribu")),
                anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Feral Spirit")
                .type(MASTER_TYPE)
                .attributeEffect(stringOverrideEffect(Attributes.CLAN, "Ahrimane", "Clan Ahrimane from Feral Spirit"))
                .attributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.SABBAT, "Sabbat from Feral Spirit"))
                .disciplineEffect("spi")
                .attributeEffect(booleanTrueEffect(Card.STERILE, "Sterile from Feral Spirit"))
                .gameAction(attachMasterToMinion(validHost, true));
    }

    /**
     * Builds {@code Framing an Ancient Grudge} ({@code 100787}): Ventrue antitribu; choose a Prince
     * or Primogen (free), or burn 3 pool to choose a Justicar; the chosen vampire loses his or her title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder framingAnAncientGrudge(String id) {
        return CardBuilder.create(id)
                .name("Framing an Ancient Grudge")
                .type(MASTER_TYPE)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                controlsReadyClan("Ventrue antitribu"),
                                (game, subject) -> !eligibleFramingTargets(game, subject.id()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleFramingTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            Title title = target.enumValue(Attributes.TITLE, Title.class, null).value();
                            if (title == Title.JUSTICAR) {
                                StandardGameActions.payPool(game, game.view().player(av.controllerId()), 3);
                            }
                            target.set(Attributes.TITLE, "");
                            target.set(Attributes.CONTESTED_TITLE, (String) null);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Infamous Warlock} ({@code 100976}): put on a Tremere antitribu with a title;
     * cannot cast votes or ballots (enforced in {@link net.vekn.vtes.views.ReferendumView}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infamousWarlock(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(), hasClan("Tremere antitribu"), isTitled(), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Infamous Warlock")
                .type(MASTER_TYPE)
                .gameAction(attachMasterToMinion(validHost, false));
    }

    /**
     * Builds a Trifle sect-change master ({@code Into the Fire} {@code 101000} -> Sabbat;
     * {@code Out of the Frying Pan} {@code 101336} -> Camarilla).
     *
     * @param id              KRCG card identifier
     * @param name            printed card name
     * @param targetFilter    additional filter on controlled ready vampire
     * @param destinationSect new sect assigned to the chosen vampire
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sectChangeTrifleMaster(
            String id,
            String name,
            BiPredicate<Game, View> targetFilter,
            Sect destinationSect) {
        BiPredicate<Game, View> fullFilter = allOf(isVampire(), isReady(), targetFilter);
        return CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsMinionMatching(fullFilter))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    Game g = av.game();
                                    UUID ctrlId = av.controllerId();
                                    return g.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> fullFilter.test(g, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            target.set(Attributes.SECT, destinationSect.name());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Into the Fire} ({@code 101000}): Trifle; choose ready non-Sabbat vampire you
     * control -> becomes Sabbat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder intoTheFire(String id) {
        return sectChangeTrifleMaster(id, "Into the Fire", hasNotSect(Sect.SABBAT), Sect.SABBAT);
    }

    /**
     * Builds {@code Out of the Frying Pan} ({@code 101336}): Trifle; choose ready Sabbat vampire you
     * control -> becomes Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outOfTheFryingPan(String id) {
        return sectChangeTrifleMaster(id, "Out of the Frying Pan", hasSect(Sect.SABBAT), Sect.CAMARILLA);
    }

    /**
     * Builds {@code Sense Vibrations} ({@code 101719}): Trifle; put on a Laibon with Auspex
     * {@code [aus]} (max 1 per vampire); lock during a referendum for +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseVibrations(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                hasSect(Sect.LAIBON),
                hasDiscipline("aus"),
                anyOf(isReady(), isInTorpor()),
                (game, v) -> v.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay() && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
        return CardBuilder.create(id)
                .name("Sense Vibrations")
                .type(MASTER_TYPE)
                .trifle()
                .gameAction(attachMasterToMinion(validHost, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Sense Vibrations: Lock for +1 Vote")
                        .use()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON), hasDiscipline("aus")))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            p.set(Attributes.LOCKED, true);
                            av.subject().ifPresent(laibon -> game.view().currentReferendum()
                                    .ifPresent(ref -> ref.addMinionBonusVotes(laibon.id(), 1)));
                        })));
    }

    // -------------------------------------------------------------------------
    // Shared Helpers
    // -------------------------------------------------------------------------

    private static GameActionDefinitionBuilder withdrawInvestmentBloodToPool(String id, String name) {
        return GameActionDefinitionBuilder.create(id + ":withdraw")
                .name(name + ": Move 1 Blood to Pool")
                .master()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                    PlayerView player = game.view().player(av.controllerId());
                    int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                    player.set(Attributes.POOL, player.pool() + 1);
                    if (remaining <= 0) {
                        card.set(Attributes.BLOOD, 0);
                        card.moveTo(Region.ASH_HEAP);
                    } else {
                        card.set(Attributes.BLOOD, remaining);
                    }
                    game.reconcile();
                }));
    }

    private static GameActionDefinitionBuilder playUnattachedTrophy(int initialCounters) {
        return GameActionDefinitionBuilder.create()
                .master()
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    StandardGameActions.putPlayedMasterInPlay(game, av, player);
                    if (initialCounters > 0) {
                        av.provider().ifPresent(card -> card.set(Attributes.COUNTERS, initialCounters));
                    }
                    game.reconcile();
                });
    }

    private static GameActionDefinitionBuilder attachMasterToMinion(
            BiPredicate<Game, View> hostFilter,
            boolean controlledOnly) {
        return GameActionDefinitionBuilder.create()
                .master()
                .usable(controlledOnly ? controlsMinionMatching(hostFilter) : existsViewMatching(hostFilter))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            Game g = av.game();
                            UUID ctrlId = av.controllerId();
                            return g.views()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .filter(v -> !controlledOnly
                                            || ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> hostFilter.test(g, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    StandardGameActions.putPlayedMasterInPlay(game, av, target);
                    game.reconcile();
                });
    }

    private static List<UUID> controlledVampiresInPlay(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> uncontrolledClanVampires(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v) && hasClan(clan).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleCadetTargets(Game game, UUID controllerId, String cardId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v)
                        && hasSect(Sect.SABBAT).test(game, v)
                        && not(isBlackHand()).test(game, v))
                .filter(v -> v.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay() && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleFramingTargets(Game game, UUID controllerId) {
        boolean canAffordJusticar = game.view().player(controllerId).pool() >= 3;
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> {
                    Title t = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    return t == Title.PRINCE || t == Title.PRIMOGEN || (canAffordJusticar && t == Title.JUSTICAR);
                })
                .map(View::id)
                .toList();
    }

    private static List<View> eligibleOldestReadyVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                .sorted(Comparator.comparingInt((View v) -> v.integerValue(Attributes.CAPACITY, 0).value()).reversed())
                .limit(2)
                .toList();
    }

    private static void applyUnpreventableNormalDamage(Game game, View vampire, int amount) {
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(vampire, amount);
        } else {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

    private static AttributeEffect dynamicChosenDisciplineEffect(String cardName) {
        return new AttributeEffect() {
            @Override
            public boolean appliesTo(String attribute, View provider, View host) {
                return provider != null
                        && attribute != null
                        && attribute.equals(provider.optionalString(Attributes.OPTION).orElse(null))
                        && test(provider, host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                DisciplineLevel cur = null;
                if (current != null && current.value() != null && !current.value().isBlank()) {
                    cur = Conversions.toEnum(current.value(), DisciplineLevel.class);
                }
                DisciplineLevel next = cur != null ? cur.addLevel() : DisciplineLevel.INFERIOR;
                String desc = "+1 discipline level from " + cardName;
                return current != null ? current.alter(next.name(), desc) : Value.of(next.name(), desc);
            }
        };
    }

    private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter("true", description) : Value.of("true", description);
            }
        };
    }

    private static AttributeEffect stringOverrideEffect(String attributeName, String newValue, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(newValue, description) : Value.of(newValue, description);
            }
        };
    }
}
