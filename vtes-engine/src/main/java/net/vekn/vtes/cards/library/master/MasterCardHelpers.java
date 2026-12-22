package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Master library cards.
 */
public final class MasterCardHelpers {

    private MasterCardHelpers() {
    }

    static final String CLAN_BANU_HAQIM = "Banu Haqim";

    static final String CLAN_BRUJAH = "Brujah";

    static final String CLAN_DAUGHTER = "Daughter of Cacophony";

    static final String CLAN_MALKAVIAN = "Malkavian";

    static final String CLAN_SAMEDI = "Samedi";

    static final String CLAN_TOREADOR_ANTITRIBU = "Toreador antitribu";

    static final String CLAN_TREMERE = "Tremere";

    static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";

    static final String CLAN_VENTRUE = "Ventrue";

    static final String MASTER_TYPE = "Master";

    static final List<ArgumentPromptSpec.OptionItem> VAMPIRE_DISCIPLINE_OPTIONS = List.of(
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

    /**
     * Creates a standard Discipline Master play action allowing placement on any in-play
     * uncontested vampire (ready or in torpor, including {@code EntityType.CARD} vampires) that
     * does not already have {@code discipline} at superior level (evaluated independently of
     * discipline-usage prohibitions), optionally further restricted by {@code extraTargetFilter}.
     *
     * @param discipline        the discipline name or 3-letter code granted by this card
     * @param extraTargetFilter optional additional host predicate (e.g. {@code Abombwe} Laibon or {@code [pro]})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder disciplineMaster(
            String discipline, BiPredicate<Game, View> extraTargetFilter) {
        Objects.requireNonNull(discipline, "Discipline is null");
        String canonical = net.vekn.vtes.cards.DisciplineHelper.toDiscipline(discipline);
        BiPredicate<Game, View> validTarget = (game, v) -> {
            if (game == null || v == null || !v.isInPlay() || v.isAnyContested() || !isVampire().test(game, v)) {
                return false;
            }
            Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
            if (r != Region.READY && r != Region.TORPOR) {
                return false;
            }
            DisciplineLevel level = v.enumValue(canonical, DisciplineLevel.class, DisciplineLevel.NONE).value();
            if (level == DisciplineLevel.SUPERIOR) {
                return false;
            }
            return extraTargetFilter == null || extraTargetFilter.test(game, v);
        };
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        existsViewMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire to receive " + canonical)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> validTarget.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.provider()
                            .filter(v -> v.type() == EntityType.CARD)
                            .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD))
                            .orElseThrow(() -> net.vekn.vtes.exceptions.TraceContext.of(actionView, "disciplineMaster")
                                    .noSuchElement("Subject is missing for discipline master action")
                                    .build());
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    View targetMinion = game.getView(targetId);
                    if (!validTarget.test(game, targetMinion)) {
                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    UUID prevCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                    UUID hostCtrlId = targetMinion.optionalId(Attributes.CONTROLLER).orElse(prevCtrlId);
                    if (hostCtrlId != null && !hostCtrlId.equals(prevCtrlId)) {
                        card.set(Attributes.CONTROLLER, hostCtrlId);
                    }
                    card.moveTo(Region.IN_PLAY);
                    if (card.providedAttributeEffects(targetMinion).isEmpty()) {
                        String sourceName = card.optionalCard().map(Card::name).orElse(null);
                        StandardGameActions.disciplineMasterEffects(discipline, sourceName)
                                .forEach(card::addAttributeEffect);
                    }
                    targetMinion.attachView(card);
                    if (hostCtrlId != null && !hostCtrlId.equals(prevCtrlId)) {
                        if (prevCtrlId != null && game.hasView(prevCtrlId)) {
                            game.view().player(prevCtrlId).reconcile();
                        }
                        if (game.hasView(hostCtrlId)) {
                            game.view().player(hostCtrlId).reconcile();
                        }
                    }
                });
    }

    static AttributeEffect actionScopedStrengthEffect(String cardId, String cardName) {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean test(View provider, View host) {
                if (provider == null || host == null || provider.game() == null) {
                    return false;
                }
                if (!cardId.equals(provider.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return false;
                }
                ActionView action = provider.game().view().currentAction().orElse(null);
                if (action == null) {
                    return false;
                }
                String attrKey = "counterBuffStrength:" + cardId + ":" + host.id();
                if (action.optionalInteger(attrKey, 0) > 0) {
                    return true;
                }
                String key = action.id() + ":" + host.id();
                return key.equals(provider.optionalString(Attributes.OPTION).orElse(""))
                        && provider.optionalInteger(Attributes.AMOUNT, 0) > 0;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                ActionView action = provider != null && provider.game() != null
                        ? provider.game().view().currentAction().orElse(null)
                        : null;
                int bonus = 0;
                if (action != null && host != null) {
                    bonus = action.optionalInteger("counterBuffStrength:" + cardId + ":" + host.id(), 0);
                }
                if (bonus <= 0 && provider != null) {
                    bonus = provider.optionalInteger(Attributes.AMOUNT, 0);
                }
                if (bonus <= 0) {
                    return current;
                }
                int base = Conversions.toInteger(current.value());
                return current.alter(String.valueOf(base + bonus), "+" + bonus + " strength from " + cardName);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }
        };
    }

    static void addBloodUpToCapacity(View minion, int amount) {
        if (amount <= 0) {
            return;
        }
        int cur = minion.optionalInteger(Attributes.BLOOD, 0);
        int cap = capacityOf(minion);
        int next = cap > 0 ? Math.min(cap, cur + amount) : cur + amount;
        minion.set(Attributes.BLOOD, Math.max(cur, next));
    }

    static void applyTopLibraryOrder(PlayerView ctrl, List<CardView> orderedTop) {
        List<Integer> topIndices = orderedTop.stream()
                .map(c -> c.optionalInteger(Attributes.INDEX, 0))
                .sorted(Comparator.naturalOrder())
                .toList();
        for (int i = 0; i < orderedTop.size() && i < topIndices.size(); i++) {
            orderedTop.get(i).set(Attributes.INDEX, topIndices.get(i));
        }
        ctrl.reconcile();
    }

    static void applyUnpreventableDamage(Game game, View target, int amount) {
        if (amount <= 0 || target == null) {
            return;
        }
        if (isVampire().test(game, target)) {
            int cur = target.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                    game.queue().push(Events.changeMinionRegion(
                            target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                }
            }
        } else {
            int curLife = target.optionalInteger(Attributes.LIFE, 0);
            int remaining = Math.max(0, curLife - amount);
            target.set(Attributes.LIFE, remaining);
            if (remaining <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
        }
    }

    static void applyUnpreventableNormalDamage(Game game, View vampire, int amount) {
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(vampire, amount);
        } else {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

    static GameActionDefinitionBuilder attachMasterToControlledMinion(
            String cardId,
            int poolCost,
            String requiredClan,
            BiPredicate<Game, View> targetFilter,
            int maxCopies) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        if (requiredClan != null) {
            builder.usable(controlsReadyClan(parseClanOrThrow(requiredClan)));
        }
        builder.usable((game, s) -> s instanceof PlayerView p && game.views()
                .anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                        && p.id().equals(v.controllerId())
                        && targetFilter.test(game, v)
                        && (maxCopies <= 0 || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies)));
        return builder
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a minion you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested()
                                        && av.controllerId().equals(v.controllerId())
                                        && targetFilter.test(av.game(), v)
                                        && (maxCopies <= 0
                                        || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView).map(game::getView)
                        .filter(host -> host.isInPlay() && !host.isAnyContested()
                                && av.controllerId().equals(host.controllerId())
                                && targetFilter.test(game, host)
                                && (maxCopies <= 0 || MasterLocationActions.countAttachedCards(host, cardId) < maxCopies))
                        .ifPresentOrElse(
                                host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                () -> StandardGameActions.discardPlayedMasterCard(game, av)));
    }

    static GameActionDefinitionBuilder attachMasterToMinion(
            BiPredicate<Game, View> hostFilter,
            boolean controlledOnly) {
        BiPredicate<Game, View> safeFilter = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && hostFilter.test(g, v);
        return GameActionDefinitionBuilder.create()
                .master()
                .usable(controlledOnly ? controlsMinionMatching(safeFilter) : existsViewMatching(safeFilter))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a target minion")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            Game g = av.game();
                            UUID ctrlId = av.controllerId();
                            return g.views()
                                    .filter(v -> safeFilter.test(g, v))
                                    .filter(v -> !controlledOnly
                                            || ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    View target = game.hasView(targetId) ? game.getView(targetId) : null;
                    if (target == null || !safeFilter.test(game, target)
                            || (controlledOnly && !av.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null)))) {
                        StandardGameActions.discardPlayedMasterCard(game, av);
                        return;
                    }
                    StandardGameActions.putPlayedMasterInPlay(game, av, target);
                    game.reconcile();
                });
    }

    static GameActionDefinitionBuilder attachMasterToMinionAction(
            int poolCost,
            BiPredicate<Game, View> extraReq,
            BiPredicate<Game, View> targetFilter,
            Consumer<CardView> customizer) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create().master();
        BiPredicate<Game, View> hasTarget = (game, s) -> game.views()
                .anyMatch(v -> v.isInPlay() && !v.isAnyContested() && targetFilter.test(game, v));
        if (poolCost > 0) {
            b.usable(canPayCardPool(poolCost));
        }
        BiPredicate<Game, View> usable = extraReq != null ? allOf(hasTarget, extraReq) : hasTarget;
        return b.usable(usable)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a target minion")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && targetFilter.test(av.game(), v))
                                .map(View::id).toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView_Wave21(game, tid))
                        .filter(target -> target.isInPlay() && !target.isAnyContested() && targetFilter.test(game, target))
                        .ifPresentOrElse(
                                target -> attachMasterToView(game, av, target, customizer),
                                () -> StandardGameActions.discardPlayedMasterCard(game, av)));
    }

    static void attachMasterToView(
            Game game, GameActionView av, View host, Consumer<CardView> customizer) {
        av.provider().or(av::subject).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                card.set(Attributes.CONTROLLER, av.controllerId());
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.checkContest(card);
                card.syncProvidedGameActions();
                game.reconcile();
            }
        });
    }

    static GameActionDefinitionBuilder attachToAnyMinionAction(
            int poolCost, BiPredicate<Game, View> targetPred, BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayCardPool(poolCost));
        }
        if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b.usable((game, subject) -> game.views()
                        .anyMatch(v -> v.isInPlay() && !v.isAnyContested() && targetPred.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a target minion")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView(game, tid))
                        .filter(host -> host.isInPlay() && !host.isAnyContested() && targetPred.test(game, host))
                        .ifPresentOrElse(
                                host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                () -> StandardGameActions.discardPlayedMasterCard(game, av)));
    }

    static AttributeEffect booleanTrueEffect(String attributeName, String description) {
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

    static GameActionDefinitionBuilder burnMasterAsAction(
            String cardId, String cardName, int stealth, boolean directed) {
        return burnMasterAsAction(cardId, cardName, stealth, directed, isMinion());
    }

    static GameActionDefinitionBuilder burnMasterAsAction(
            String cardId, String cardName, int stealth, boolean directed, BiPredicate<Game, View> actorFilter) {
        return GameActionDefinitionBuilder.create(cardId + ":burn")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(directed)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider));
    }

    static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            int bloodCost,
            boolean burnsLocation,
            boolean requiresTitled,
            String requiredClan,
            Sect... requiredSects) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> {
                    View card = action.optionalId(Attributes.SOURCE_CARD)
                            .or(() -> action.optionalId(Attributes.PROVIDER))
                            .filter(game::hasView).map(game::getView)
                            .filter(c -> c.isInPlay() && !c.isAnyContested())
                            .orElse(null);
                    if (card == null) {
                        return;
                    }
                    if (bloodCost > 0) {
                        if (action.actingMinion().optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
                            return;
                        }
                        StandardGameActions.payBlood(action.actingMinion(), bloodCost);
                    }
                    StandardGameActions.burnPermanentToAshHeap(game, card);
                });
        if (burnsLocation) {
            ad.burnsLocation(true);
        }
        if (requiresTitled) {
            ad.requiresTitled(true);
        }
        if (requiredClan != null && !requiredClan.isBlank()) {
            ad.requiredClans(requiredClan);
        }
        if (requiredSects != null && requiredSects.length > 0) {
            ad.requiredSects(requiredSects);
        }
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), actorFilter));
        if (bloodCost > 0) {
            builder.usable(canPayBlood(bloodCost));
        }
        return builder.usable((game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null);
    }

    static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            int bloodCost) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View card = action.optionalId(Attributes.SOURCE_CARD)
                                    .or(() -> action.optionalId(Attributes.PROVIDER))
                                    .filter(game::hasView).map(game::getView)
                                    .filter(c -> c.isInPlay() && !c.isAnyContested())
                                    .orElse(null);
                            if (card == null) {
                                return;
                            }
                            if (bloodCost > 0) {
                                if (action.actingMinion().optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
                                    return;
                                }
                                StandardGameActions.payBlood(action.actingMinion(), bloodCost);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        }))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()));
        if (bloodCost > 0) {
            builder.usable(canPayBlood(bloodCost));
        }
        return builder.usable((game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null);
    }

    static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            int bloodCost,
            java.util.function.ToIntBiFunction<Game, ActionView> dynamicStealth) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> {
                    View card = action.optionalId(Attributes.SOURCE_CARD)
                            .or(() -> action.optionalId(Attributes.PROVIDER))
                            .flatMap(cid -> findView(game, cid))
                            .filter(c -> c.isInPlay() && !c.isAnyContested())
                            .orElse(null);
                    if (card == null) {
                        return;
                    }
                    if (bloodCost > 0) {
                        if (action.actingMinion().optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
                            return;
                        }
                        StandardGameActions.payBlood(action.actingMinion(), bloodCost);
                    }
                    StandardGameActions.burnPermanentToAshHeap(game, card);
                });
        if (dynamicStealth != null) {
            ad.baseStealth(dynamicStealth);
        }
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()));
        if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        }
        return b.usable((game, provider, subject) -> provider != null
                && provider.isInPlay() && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null);
    }

    static void burnPool(Game game, PlayerView player, int amount) {
        if (player != null && amount > 0) {
            int next = Math.max(0, player.pool() - amount);
            player.set(Attributes.POOL, next);
            if (next == 0) {
                game.queue().push(Events.playerOusted(player.id()));
            }
        }
    }

    static int capacityOf(View v) {
        return v.integerValue(Attributes.CAPACITY, 0).value();
    }

    static CardBuilder chosenVampireContract(
            String id,
            String name,
            String clanReq,
            boolean trifle,
            boolean burnOption,
            BiPredicate<Game, View> chosenFilter,
            BiPredicate<Game, View> hostFilter,
            boolean forbidSameController) {
        return chosenVampireContract(
                id, name, clanReq, trifle, burnOption, chosenFilter, hostFilter, forbidSameController, clanReq);
    }

    static CardBuilder chosenVampireContract(
            String id,
            String name,
            String clanReq,
            boolean trifle,
            boolean burnOption,
            BiPredicate<Game, View> chosenFilter,
            BiPredicate<Game, View> hostFilter,
            boolean forbidSameController,
            String actionRequiredClan) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .subtype("Contract");
        if (trifle) {
            cb.trifle();
        }
        if (clanReq != null) {
            cb.clan(clanReq);
        }
        if (burnOption) {
            cb.burnOption();
        }
        GameActionDefinitionBuilder play = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (clanReq != null) {
            play.usable(controlsReadyClan(parseClanOrThrow(clanReq)));
        }
        play.usable((game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested() && chosenFilter.test(game, v))
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                        && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(game, v)
                        && hostFilter.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose the target vampire to receive " + name)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested()
                                        && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(av.game(), v)
                                        && hostFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                        .description("Choose the vampire who may enter combat via " + name)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && chosenFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    View host = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(tid -> findView(game, tid))
                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                    && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(game, v)
                                    && hostFilter.test(game, v))
                            .orElse(null);
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                    if (host != null) {
                        StandardGameActions.putPlayedMasterInPlay(game, av, host);
                        if (chosenId != null) {
                            av.provider().or(av::subject)
                                    .ifPresent(card -> card.set(Attributes.OPTION, chosenId.toString()));
                        }
                    } else {
                        StandardGameActions.discardPlayedMasterCard(game, av);
                    }
                });
        return cb.gameAction(play)
                .providedGameAction(contractEnterCombatAction(
                        id + ":enter_combat",
                        name + ": Enter Combat",
                        chosenFilter,
                        true,
                        forbidSameController,
                        actionRequiredClan));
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
        Clan requiredClan = parseClanOrThrow(clan);
        return CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .clan(clan)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                controlsReadyClan(requiredClan),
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
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v) && hasClan(requiredClan).test(game, v))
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

    static boolean containsToken(String csv, String token) {
        if (csv == null || csv.isBlank()) {
            return false;
        }
        for (String part : csv.split(",")) {
            if (token.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    static GameActionDefinitionBuilder contractEnterCombatAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            boolean requireChosenMatch,
            boolean forbidSameController) {
        return contractEnterCombatAction(
                actionId, actionName, actorFilter, requireChosenMatch, forbidSameController, null);
    }

    static GameActionDefinitionBuilder contractEnterCombatAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            boolean requireChosenMatch,
            boolean forbidSameController,
            String requiredClan) {
        return contractEnterCombatAction(
                actionId, actionName, actorFilter, requireChosenMatch, forbidSameController, requiredClan, new Sect[0]);
    }

    static GameActionDefinitionBuilder contractEnterCombatAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> actorFilter,
            boolean requireChosenMatch,
            boolean forbidSameController,
            String requiredClan,
            Sect... requiredSects) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .enterCombat()
                .baseStealth(1)
                .resolveAction(StandardGameActions::resolveEnterCombatAction);
        if (requiredClan != null && !requiredClan.isBlank()) {
            ad.requiredClans(requiredClan);
        }
        if (requiredSects != null && requiredSects.length > 0) {
            ad.requiredSects(requiredSects);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null) {
                        return false;
                    }
                    if (requireChosenMatch) {
                        String chosen = provider.optionalString(Attributes.OPTION).orElse("");
                        if (!subject.id().toString().equals(chosen)) {
                            return false;
                        }
                    }
                    View host = provider.optionalId(Attributes.ATTACHED_TO).flatMap(h -> findView(game, h)).orElse(null);
                    if (host == null || !isReady().test(game, host) || host.isAnyContested()
                            || host.id().equals(subject.id())
                            || isMinionImmuneToOtherPlayerAction(subject.controllerId(), host)) {
                        return false;
                    }
                    return !forbidSameController || !Objects.equals(host.controllerId(), subject.controllerId());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose the contracted minion to enter combat with")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .flatMap(p -> p.optionalId(Attributes.ATTACHED_TO))
                                .filter(hid -> findView(av.game(), hid)
                                        .filter(h -> isReady().test(av.game(), h) && !h.isAnyContested()
                                                && !isMinionImmuneToOtherPlayerAction(av.controllerId(), h))
                                        .isPresent())
                                .map(List::of)
                                .orElse(List.of()))
                        .build());
    }

    static GameActionDefinitionBuilder counterBuffAction(
            String actionId, String actionName, BiPredicate<Game, View> targetFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), hasActiveAction()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && subject instanceof PlayerView player
                        && player.id().equals(provider.controllerId())
                        && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                        && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                        && targetFilter.test(game, v)))
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BLEED", "+1 bleed"),
                                new ArgumentPromptSpec.OptionItem("STRENGTH", "+1 strength")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && targetFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                    int rem = card.optionalInteger(Attributes.BLOOD, 0);
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (rem <= 0 || action == null) {
                        return;
                    }
                    String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                    if ("STRENGTH".equals(mode)) {
                        av.optionalId(Attributes.TARGET_MINION).ifPresent(targetId -> {
                            String key = action.id() + ":" + targetId;
                            int prev = key.equals(card.optionalString(Attributes.OPTION).orElse(""))
                                    ? card.optionalInteger(Attributes.AMOUNT, 0)
                                    : 0;
                            card.set(Attributes.OPTION, key);
                            card.set(Attributes.AMOUNT, prev + 1);
                        });
                    } else {
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                    if (rem - 1 <= 0) {
                        card.set(Attributes.BLOOD, 0);
                        StandardGameActions.burnPermanentToAshHeap(game, card);
                    } else {
                        card.set(Attributes.BLOOD, rem - 1);
                    }
                }));
    }

    static List<UUID> cryptMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).crypt().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    static void discardOneChosenOrFirst(Game game, PlayerView ctrl, UUID chosenId) {
        CardView target = chosenId != null
                ? findCardView(game, chosenId)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                .orElse(null)
                : null;
        if (target == null && !ctrl.hand().isEmpty()) {
            target = ctrl.hand().getFirst();
        }
        if (target != null) {
            ctrl.discardCard(target);
        }
    }

    static AttributeEffect dynamicChosenDisciplineEffect(String cardName) {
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

    static Optional<View> findActionSource(Game game, ActionView action) {
        return action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .flatMap(cid -> findView_Wave21(game, cid));
    }

    static Optional<CardView> findCardView(Game game, UUID id) {
        return findView(game, id).filter(CardView.class::isInstance).map(CardView.class::cast);
    }

    static Optional<View> findView(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    static Optional<View> findView_Wave21(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    static void gainPool(PlayerView player, int amount) {
        Objects.requireNonNull(player, "player is null");
        if (amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    static List<UUID> handIds(Game game, UUID playerId) {
        return game.view().player(playerId).hand().stream().map(View::id).toList();
    }

    static BiPredicate<Game, View> hasActiveBloodHunt() {
        return (game, s) -> game.view().currentReferendum()
                .map(r -> StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(r.definition().id()))
                .orElse(false);
    }

    /**
     * Tests whether {@code c}'s type string contains {@code expectedType} (handling multi-type cards).
     *
     * @param c            static card definition
     * @param expectedType expected card type token
     * @return {@code true} when {@code c} has {@code expectedType}
     */
    public static boolean hasCardType(Card c, String expectedType) {
        if (c == null || expectedType == null) {
            return false;
        }
        String type = c.get(Card.TYPE);
        return type != null && type.toLowerCase().contains(expectedType.toLowerCase());
    }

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
    static CardBuilder investmentMaster(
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
                .investment()
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood();
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (requiredClan != null && !requiredClan.isBlank()) {
            b.clan(requiredClan);
        }
        BiPredicate<Game, View> usable = (game, subject) -> true;
        if (requiredClan != null && !requiredClan.isBlank()) {
            usable = allOf(usable, controlsReadyClan(parseClanOrThrow(requiredClan)));
        }
        GameActionDefinitionBuilder playBuilder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(usable);
        if (poolCost > 0) {
            playBuilder.usable(canPayCardPool(poolCost));
        }
        return b.gameAction(playBuilder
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
     * Burns all other in-play Watchtower Master cards ({@code 102155}, {@code 102156}, {@code 102158})
     * whenever {@code incomingWatchtower} enters play.
     *
     * @param game               the current game instance
     * @param incomingWatchtower the newly entering Watchtower card view, may be {@code null}
     */
    static void burnOtherWatchtowers(Game game, View incomingWatchtower) {
        if (game == null) {
            return;
        }
        UUID incomingId = incomingWatchtower != null ? incomingWatchtower.id() : null;
        game.views()
                .filter(v -> v.isInPlay()
                        && (incomingId == null || !incomingId.equals(v.id()))
                        && isWatchtowerCard(v))
                .toList()
                .forEach(wt -> StandardGameActions.burnPermanentToAshHeap(game, wt));
    }

    /**
     * Returns whether {@code view} is a Watchtower Master card ({@code 102155}, {@code 102156},
     * or {@code 102158}).
     *
     * @param view entity view to inspect
     * @return {@code true} if {@code view} is a Watchtower card
     */
    static boolean isWatchtowerCard(View view) {
        if (view == null) {
            return false;
        }
        String cid = view.optionalString(Attributes.CARD_ID).orElse(null);
        return "102155".equals(cid) || "102156".equals(cid) || "102158".equals(cid);
    }

    static boolean isMinionLibraryCard(Card c) {
        if (c == null || c.isVampire() || c.isImbued()) {
            return false;
        }
        String type = c.get(Card.TYPE);
        return type != null && !"Master".equalsIgnoreCase(type) && !"Event".equalsIgnoreCase(type);
    }

    static List<UUID> libraryMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).library().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    static void markPlayedOncePerGame(Game game, String cardId) {
        String token = "m:" + cardId;
        String encoded = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!containsToken(encoded, token)) {
            game.view().set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

    static CardBuilder masterCard(
            String id,
            String name,
            String clan,
            int poolCost,
            boolean unique,
            boolean location,
            boolean burnOption,
            boolean trophy) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE);
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (unique) {
            b.unique();
        }
        if (location) {
            b.location();
        }
        if (burnOption) {
            b.burnOption();
        }
        if (trophy) {
            b.trophy();
        }
        return b;
    }

    static void moveToBottomOfLibrary(PlayerView ctrl, CardView card) {
        int maxIdx = ctrl.library().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .max()
                .orElse(-1);
        card.moveTo(Region.LIBRARY);
        card.set(Attributes.INDEX, maxIdx + 1);
        ctrl.reconcile();
    }

    static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isBlank()) {
                try {
                    out.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // ignore invalid token
                }
            }
        }
        return out;
    }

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
                    if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean pathActive = ctx.game().views()
                            .anyMatch(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(ctx.game(), v)
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!pathActive) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean matchesDiscipline;
                    if (ctx.gameActionDefinition() != null
                            && !ctx.gameActionDefinition().requiredDisciplines().isEmpty()) {
                        matchesDiscipline = ctx.gameActionDefinition().requiredDisciplines().stream()
                                .map(DisciplineHelper::toDiscipline)
                                .anyMatch(discName::equalsIgnoreCase);
                    } else {
                        matchesDiscipline = ctx.card().get(discName) != null;
                    }
                    if (!matchesDiscipline) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View payer = ctx.payingMinion();
                    if (!hasClan(parseClanOrThrow(clan)).test(ctx.game(), payer)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (slaveOnly && !isSlave().test(ctx.game(), payer)) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return CostModifier.CostDelta.blood(-1);
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan(parseClanOrThrow(clan)))
                        .usable(canPayCardPool(1))
                        .evaluate((game, av) -> StandardGameActions.putPlayedMasterInPlay(
                                game, av, game.view().player(av.controllerId()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn " + name)
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View path = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(p -> p.isInPlay() && !p.isAnyContested())
                                            .orElse(null);
                                    if (path == null) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, path);
                                    View actor = action.actingMinion();
                                    if (isVampire().test(game, actor)) {
                                        applyUnpreventableNormalDamage(game, actor, 1);
                                    }
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null));
    }

    static UUID playerIdOf(View subject) {
        return subject instanceof PlayerView ? subject.id() : subject.controllerId();
    }

    static Optional<PlayerView> preyOf(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(game.view().player(playerId).prey());
    }

    static GameActionDefinitionBuilder putInPlayMasterAction(
            int poolCost, BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            b.usable(canPayCardPool(poolCost));
        }
        if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b.evaluate((game, av) -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
        });
    }

    static GameActionDefinitionBuilder putInPlayMasterAction_Wave21(int poolCost, BiPredicate<Game, View> extraReq) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create().master();
        if (poolCost > 0) {
            b.usable(canPayCardPool(poolCost));
        }
        if (extraReq != null) {
            b.usable(extraReq);
        }
        return b.evaluate((game, av) -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
        });
    }

    static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> readyVampires(av.game()).stream().map(View::id).toList())
                .build();
    }

    static List<View> readyVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v) && isVampire().test(game, v))
                .toList();
    }

    static GameActionDefinitionBuilder referendumBurnMasterAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter) {
        return referendumBurnMasterAction(actionId, actionName, callerFilter, false);
    }

    static GameActionDefinitionBuilder referendumBurnMasterAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter,
            boolean requiresTitled) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .actionKind(ActionKind.POLITICAL)
                .baseStealth(1)
                .directed(false)
                .referendumDefinitionId(actionId + ":ref");
        if (requiresTitled) {
            ad.requiresTitled(true);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null);
    }

    static ReferendumDefinition referendumBurnMasterDef(String refId, int controllerBonusVotes) {
        ReferendumDefinition.Builder b = ReferendumDefinition.builder(refId)
                .resolvePassed((game, ref) -> ref.action()
                        .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        if (controllerBonusVotes > 0) {
            b.onStart((game, ref) -> ref.action()
                    .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD).or(() -> a.optionalId(Attributes.PROVIDER)))
                    .filter(game::hasView).map(game::getView)
                    .ifPresent(card -> ref.addPlayerBonusVotes(card.controllerId(), controllerBonusVotes)));
        }
        return b.build();
    }

    static List<CardView> reorderSubset(List<CardView> original, List<UUID> requestedOrder) {
        List<CardView> result = new ArrayList<>();
        for (UUID uid : requestedOrder) {
            original.stream().filter(c -> c.id().equals(uid)).findFirst().ifPresent(c -> {
                if (result.stream().noneMatch(r -> r.id().equals(c.id()))) {
                    result.add(c);
                }
            });
        }
        for (CardView c : original) {
            if (result.stream().noneMatch(r -> r.id().equals(c.id()))) {
                result.add(c);
            }
        }
        return result;
    }

    static boolean requiresDiscipline(Card c, String disciplineName) {
        if (c == null || disciplineName == null) {
            return false;
        }
        String val = c.get(disciplineName);
        return val != null && !val.isBlank();
    }

    static CardBuilder searchCryptToUncontrolledMaster(
            String id,
            String name,
            int poolCost,
            Predicate<Card> cryptFilter,
            int initialBlood) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE);
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder play = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            play.usable(canPayCardPool(poolCost));
        }
        return cb.gameAction(play
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a matching vampire from your crypt (or none to fail to find)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .selections(0, 1)
                        .candidates(av -> cryptMatching(av.game(), av.controllerId(), cryptFilter))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findCardView(game, cid))
                            .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                                    && ctrl.id().equals(vamp.controllerId())
                                    && vamp.optionalCard().map(cryptFilter::test).orElse(false))
                            .ifPresent(vamp -> {
                                vamp.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                vamp.moveTo(Region.UNCONTROLLED);
                                if (initialBlood > 0) {
                                    vamp.set(Attributes.BLOOD, vamp.optionalInteger(Attributes.BLOOD, 0) + initialBlood);
                                }
                                String revealedName = vamp.optionalCard().map(Card::name).orElse("vampire");
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "Revealed " + revealedName + " to all players");
                                ctrl.reconcile();
                            });
                    ctrl.shuffle(ctrl.crypt());
                    StandardGameActions.discardPlayedMasterCard(game, av);
                }));
    }

    static CardBuilder transferBetweenReadyVampiresLocation(
            String id,
            String name,
            boolean unique,
            int poolCost,
            BiPredicate<Game, View> vampFilter,
            boolean masterPhaseOnly,
            boolean allowRetainers) {
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .location();
        if (unique) {
            cb.unique();
        }
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder use = GameActionDefinitionBuilder.create(id + ":transfer")
                .name(name + ": Move Blood or Attached Card Between Ready Vampires")
                .use()
                .assignable(isPlayer());
        if (masterPhaseOnly) {
            use.usable(allOf(
                    isPlayer(),
                    inPhase(Phase.MASTER),
                    inWindow(GameWindow.MASTER_PHASE),
                    isActivePlayer(),
                    (game, subject) -> game != null && game.view().currentGameAction().isEmpty()));
        } else {
            use.usable(allOf(
                    isPlayer(),
                    not(hasActiveAction()),
                    (game, subject) -> game != null
                            && game.view().currentCombat().isEmpty()
                            && game.view().currentReferendum().isEmpty()
                            && game.view().currentGameAction().isEmpty()
                            && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            && game.view().currentWindow() != GameWindow.PAY_COST));
        }
        return cb.gameAction(StandardGameActions.locationPlay(poolCost, null))
                .providedGameAction(use
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && game.views().filter(v -> subject.id().equals(v.controllerId())
                                && isReady().test(game, v)
                                && !v.isAnyContested()
                                && vampFilter.test(game, v)).count() >= 2)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the first ready vampire (blood source)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested()
                                                && vampFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose the second ready vampire (blood destination)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && !v.isAnyContested()
                                                    && vampFilter.test(av.game(), v)
                                                    && !v.id().equals(srcId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of blood to move from the first vampire to the second")
                                .min(av -> 0)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose equipment" + (allowRetainers ? " or retainers" : "")
                                        + " on either vampire to move to the other")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 20)
                                .candidates(av -> {
                                    View src = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(sid -> findView(av.game(), sid)).orElse(null);
                                    View dst = av.optionalId(Attributes.TARGET_MINION_2)
                                            .flatMap(did -> findView(av.game(), did)).orElse(null);
                                    if (src == null || dst == null) {
                                        return List.of();
                                    }
                                    java.util.Set<UUID> srcIds = src.attachedViews().stream()
                                            .map(View::id).collect(java.util.stream.Collectors.toSet());
                                    java.util.Set<UUID> dstIds = dst.attachedViews().stream()
                                            .map(View::id).collect(java.util.stream.Collectors.toSet());
                                    List<UUID> result = new ArrayList<>();
                                    for (View att : src.attachedViews()) {
                                        if (att.isInPlay() && !att.isAnyContested()
                                                && att.optionalCard().map(c -> hasCardType(c, "Equipment")
                                                || (allowRetainers && hasCardType(c, "Retainer"))).orElse(false)
                                                && net.vekn.vtes.cards.library.LibraryCardSupport
                                                .canReceiveEquipmentOrRetainer(av.game(), att, dst, dstIds)) {
                                            result.add(att.id());
                                        }
                                    }
                                    for (View att : dst.attachedViews()) {
                                        if (att.isInPlay() && !att.isAnyContested()
                                                && att.optionalCard().map(c -> hasCardType(c, "Equipment")
                                                || (allowRetainers && hasCardType(c, "Retainer"))).orElse(false)
                                                && net.vekn.vtes.cards.library.LibraryCardSupport
                                                .canReceiveEquipmentOrRetainer(av.game(), att, src, srcIds)) {
                                            result.add(att.id());
                                        }
                                    }
                                    return result;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!loc.isInPlay() || loc.isAnyContested()
                                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, loc)
                                    || loc.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            View src = av.optionalId(Attributes.TARGET_MINION).flatMap(i -> findView(game, i)).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).flatMap(i -> findView(game, i)).orElse(null);
                            if (src == null || dst == null || src.id().equals(dst.id())
                                    || !av.controllerId().equals(src.controllerId())
                                    || !av.controllerId().equals(dst.controllerId())
                                    || !isReady().test(game, src) || !isReady().test(game, dst)
                                    || src.isAnyContested() || dst.isAnyContested()) {
                                return;
                            }
                            int bloodMove = Math.min(src.optionalInteger(Attributes.BLOOD, 0),
                                    Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
                            List<UUID> transferIds = parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            java.util.Set<UUID> selectedSet = new java.util.HashSet<>(transferIds);
                            List<View> srcToDst = new ArrayList<>();
                            List<View> dstToSrc = new ArrayList<>();
                            for (UUID cid : transferIds) {
                                View att = findView(game, cid).orElse(null);
                                if (att == null || !att.isInPlay() || att.isAnyContested()) {
                                    continue;
                                }
                                boolean validType = att.optionalCard()
                                        .map(c -> hasCardType(c, "Equipment")
                                                || (allowRetainers && hasCardType(c, "Retainer")))
                                        .orElse(false);
                                if (!validType) {
                                    continue;
                                }
                                if (att.attachedToId().map(src.id()::equals).orElse(false)) {
                                    if (net.vekn.vtes.cards.library.LibraryCardSupport
                                            .canReceiveEquipmentOrRetainer(game, att, dst, selectedSet)) {
                                        srcToDst.add(att);
                                    }
                                } else if (att.attachedToId().map(dst.id()::equals).orElse(false)) {
                                    if (net.vekn.vtes.cards.library.LibraryCardSupport
                                            .canReceiveEquipmentOrRetainer(game, att, src, selectedSet)) {
                                        dstToSrc.add(att);
                                    }
                                }
                            }
                            if (bloodMove <= 0 && srcToDst.isEmpty() && dstToSrc.isEmpty()) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            if (bloodMove > 0) {
                                StandardGameActions.payBlood(src, bloodMove);
                                StandardGameActions.gainBloodCapped(dst, bloodMove);
                            }
                            // Detach simultaneously first so bidirectional Vehicle-for-Vehicle swaps succeed cleanly.
                            for (View att : srcToDst) {
                                src.detachView(att);
                            }
                            for (View att : dstToSrc) {
                                dst.detachView(att);
                            }
                            for (View att : srcToDst) {
                                net.vekn.vtes.cards.library.LibraryCardSupport.transferEquipmentOrRetainer(
                                        game, att, dst);
                            }
                            for (View att : dstToSrc) {
                                net.vekn.vtes.cards.library.LibraryCardSupport.transferEquipmentOrRetainer(
                                        game, att, src);
                            }
                            game.reconcile();
                        })));
    }

    static CardBuilder uncontrolledBloodLocation(
            String id,
            String name,
            String requiredClan,
            int poolCost,
            String targetClan,
            Sect targetSect,
            boolean influencePhaseOnly) {
        Clan parsedTargetClan = targetClan != null ? parseClanOrThrow(targetClan) : null;
        BiPredicate<Game, View> targetPred = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && (parsedTargetClan == null || hasClan(parsedTargetClan).test(game, v))
                && (targetSect == null || hasSect(targetSect).test(game, v));
        CardBuilder cb = CardBuilder.create(id)
                .name(name)
                .type(MASTER_TYPE)
                .unique()
                .location();
        if (requiredClan != null) {
            cb.clan(requiredClan);
        }
        if (poolCost > 0) {
            cb.poolCost(poolCost);
        }
        GameActionDefinitionBuilder useBuilder = GameActionDefinitionBuilder.create(id + ":add_blood")
                .name(name + ": Add 1 Blood to Uncontrolled")
                .use()
                .assignable(isPlayer());
        if (influencePhaseOnly) {
            useBuilder.usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                    isActivePlayer(), (game, subject) -> game != null && game.view().currentGameAction().isEmpty()));
        } else {
            useBuilder.usable(allOf(isPlayer(), (game, subject) -> game != null
                    && game.view().currentGameAction().isEmpty()
                    && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                    && game.view().currentWindow() != GameWindow.PAY_COST));
        }
        return cb
                .gameAction(StandardGameActions.locationPlay(
                        poolCost, requiredClan != null ? controlsReadyClan(parseClanOrThrow(requiredClan)) : null))
                .providedGameAction(useBuilder
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                && targetPred.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in your uncontrolled region")
                                .entityTypes(EntityType.CARD, EntityType.UNCONTROLLED, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && targetPred.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!loc.isInPlay() || loc.isAnyContested()
                                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, loc)
                                    || loc.optionalBoolean(Attributes.LOCKED, false)
                                    || !av.controllerId().equals(loc.controllerId())) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> av.controllerId().equals(v.controllerId()) && targetPred.test(game, v))
                                    .ifPresent(v -> {
                                        loc.set(Attributes.LOCKED, true);
                                        v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    });
                        })));
    }

    static List<UUID> uncontrolledClanVampires(Game game, UUID controllerId, String clan) {
        Clan requiredClan = parseClanOrThrow(clan);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v) && hasClan(requiredClan).test(game, v))
                .map(View::id)
                .toList();
    }

    static Clan parseClanOrThrow(String clan) {
        return Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
    }

    static List<UUID> uncontrolledMatching(Game game, UUID playerId, Predicate<View> pred) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && pred.test(v))
                .map(View::id)
                .toList();
    }

    static boolean unlockedControlledByPlayer(View provider, View subject) {
        return provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    static GameActionDefinitionBuilder.ProviderPredicate unlockedLocationControlledByPlayer() {
        return (game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    static boolean wasPlayedOncePerGame(Game game, String cardId) {
        String encoded = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        return containsToken(encoded, "m:" + cardId);
    }

    /**
     * Moves the played Master card into play attached to {@code target}, transferring
     * {@link Attributes#CONTROLLER} to {@code target}'s controller when attaching to another
     * Methuselah's minion, checking contests, syncing provided game actions, and reconciling
     * affected controllers.
     *
     * @param game   active game
     * @param av     resolving master game action view
     * @param target host minion view
     * @return the attached in-play Master card view, or {@code null} if missing
     */
    public static View attachMasterTransferringController(Game game, GameActionView av, View target) {
        View card = av.provider()
                .or(() -> av.optionalId(Attributes.PLAYED_FROM_HAND_CARD).flatMap(cid -> findView(game, cid)))
                .orElse(null);
        if (card == null || target == null) {
            return null;
        }
        UUID prevCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(av.controllerId());
        UUID hostCtrlId = target.optionalId(Attributes.CONTROLLER).orElse(prevCtrlId);
        if (hostCtrlId != null && !hostCtrlId.equals(prevCtrlId)) {
            card.set(Attributes.CONTROLLER, hostCtrlId);
        }
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        game.checkContest(card);
        card.syncProvidedGameActions();
        if (prevCtrlId != null && game.hasView(prevCtrlId)) {
            game.view().player(prevCtrlId).reconcile();
        }
        if (hostCtrlId != null && !hostCtrlId.equals(prevCtrlId) && game.hasView(hostCtrlId)) {
            game.view().player(hostCtrlId).reconcile();
        }
        return card;
    }

    static GameActionDefinitionBuilder withdrawInvestmentBloodToPool(String id, String name) {
        return GameActionDefinitionBuilder.create(id + ":withdraw")
                .name(name + ": Move 1 Blood to Pool")
                .master()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                    if (!card.isInPlay()
                            || card.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, card)
                            || card.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                        return;
                    }
                    PlayerView player = game.view().player(av.controllerId());
                    int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                    player.set(Attributes.POOL, player.pool() + 1);
                    if (remaining <= 0) {
                        card.set(Attributes.BLOOD, 0);
                        StandardGameActions.burnPermanentToAshHeap(game, card);
                    } else {
                        card.set(Attributes.BLOOD, remaining);
                    }
                    game.reconcile();
                }));
    }
}
