package net.vekn.vtes.cards.library.master;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSlave;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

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
                String key = action.id() + ":" + host.id();
                return key.equals(provider.optionalString(Attributes.OPTION).orElse(""))
                        && provider.optionalInteger(Attributes.AMOUNT, 0) > 0;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                int bonus = provider.optionalInteger(Attributes.AMOUNT, 0);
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
        if (amount <= 0) {
            return;
        }
        int cur = target.optionalInteger(Attributes.BLOOD, 0);
        if (cur >= amount) {
            StandardGameActions.payBlood(target, amount);
        } else {
            target.set(Attributes.BLOOD, 0);
            if (isVampire().test(game, target)) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            } else {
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
            builder.usable(canPayPool(poolCost));
        }
        if (requiredClan != null) {
            builder.usable(controlsReadyClan(requiredClan));
        }
        builder.usable((game, s) -> s instanceof PlayerView p && game.views()
                .anyMatch(v -> p.id().equals(v.controllerId())
                        && targetFilter.test(game, v)
                        && (maxCopies <= 0 || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies)));
        return builder
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && targetFilter.test(av.game(), v)
                                        && (maxCopies <= 0
                                                || MasterLocationActions.countAttachedCards(v, cardId) < maxCopies))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView).map(game::getView)
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
    }

static GameActionDefinitionBuilder attachMasterToMinion(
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

static GameActionDefinitionBuilder attachMasterToMinionAction(
            int poolCost,
            BiPredicate<Game, View> extraReq,
            BiPredicate<Game, View> targetFilter,
            Consumer<CardView> customizer) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create().master();
        BiPredicate<Game, View> hasTarget = (game, s) -> game.views()
                .anyMatch(v -> v.isInPlay() && !v.isContested() && targetFilter.test(game, v));
        BiPredicate<Game, View> usable = poolCost > 0 ? allOf(canPayPool(poolCost), hasTarget) : hasTarget;
        if (extraReq != null) {
            usable = allOf(usable, extraReq);
        }
        return b.usable(usable)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && targetFilter.test(av.game(), v))
                                .map(View::id).toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView_Wave21(game, tid))
                        .ifPresent(target -> attachMasterToView(game, av, target, customizer)));
    }

static void attachMasterToView(
            Game game, GameActionView av, View host, Consumer<CardView> customizer) {
        av.provider().ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                card.set(Attributes.CONTROLLER, av.controllerId());
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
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
            b.usable(canPayPool(poolCost));
        }
        if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b.usable((game, subject) -> game.views()
                        .anyMatch(v -> v.isInPlay() && !v.isContested() && targetPred.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host)));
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
        return GameActionDefinitionBuilder.create(cardId + ":burn")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(directed)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .assignable(isMinion())
                .usable(isReadyAndUnlocked())
                .usable((game, provider, subject) -> provider != null && provider.isInPlay());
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
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(action.actingMinion(), bloodCost);
                            }
                            action.optionalId(Attributes.SOURCE_CARD)
                                    .or(() -> action.optionalId(Attributes.PROVIDER))
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()));
        if (bloodCost > 0) {
            builder.usable(canPayBlood(bloodCost));
        }
        return builder.usable((game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isContested()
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
                    if (bloodCost > 0) {
                        StandardGameActions.payBlood(action.actingMinion(), bloodCost);
                    }
                    action.optionalId(Attributes.SOURCE_CARD)
                            .or(() -> action.optionalId(Attributes.PROVIDER))
                            .flatMap(cid -> findView(game, cid))
                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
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
                && provider.isInPlay() && !provider.isContested() && subject != null);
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
            play.usable(controlsReadyClan(clanReq));
        }
        play.usable((game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && chosenFilter.test(game, v))
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(game, v)
                                && hostFilter.test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested()
                                        && net.vekn.vtes.cards.CardRequirements.canReceiveContract().test(av.game(), v)
                                        && hostFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && chosenFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    View host = av.optionalId(Attributes.TARGET_MINION).flatMap(tid -> findView(game, tid)).orElse(null);
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                    if (host != null) {
                        StandardGameActions.putPlayedMasterInPlay(game, av, host);
                        if (chosenId != null) {
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, chosenId.toString()));
                        }
                    }
                });
        return cb.gameAction(play)
                .providedGameAction(contractEnterCombatAction(
                        id + ":enter_combat",
                        name + ": Enter Combat",
                        chosenFilter,
                        true,
                        forbidSameController));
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
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .enterCombat()
                        .baseStealth(1)
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested() || subject == null) {
                        return false;
                    }
                    if (requireChosenMatch) {
                        String chosen = provider.optionalString(Attributes.OPTION).orElse("");
                        if (!subject.id().toString().equals(chosen)) {
                            return false;
                        }
                    }
                    View host = provider.optionalId(Attributes.ATTACHED_TO).flatMap(h -> findView(game, h)).orElse(null);
                    if (host == null || !isReady().test(game, host) || host.id().equals(subject.id())) {
                        return false;
                    }
                    return !forbidSameController || !Objects.equals(host.controllerId(), subject.controllerId());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .flatMap(p -> p.optionalId(Attributes.ATTACHED_TO))
                                .filter(hid -> findView(av.game(), hid)
                                        .filter(h -> isReady().test(av.game(), h))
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
                        .regions(Region.READY)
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
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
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

static boolean hasCardType(Card c, String expectedType) {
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
                                            .map(game::getView)
                                            .ifPresent(path -> {
                                                path.moveTo(Region.ASH_HEAP);
                                                game.reconcile();
                                            });
                                    View actor = action.actingMinion();
                                    if (isVampire().test(game, actor)) {
                                        applyUnpreventableNormalDamage(game, actor, 1);
                                    }
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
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
            b.usable(canPayPool(poolCost));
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
        BiPredicate<Game, View> usable = poolCost > 0 ? canPayPool(poolCost) : null;
        if (extraReq != null) {
            usable = usable != null ? allOf(usable, extraReq) : extraReq;
        }
        if (usable != null) {
            b.usable(usable);
        }
        return b.evaluate((game, av) -> av.provider().ifPresent(card -> {
            if (card instanceof CardView cv) {
                cv.moveTo(Region.IN_PLAY);
                cv.set(Attributes.CONTROLLER, av.controllerId());
                cv.set(Attributes.ATTACHED_TO, av.controllerId());
                game.reconcile();
            }
        }));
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
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v) && isVampire().test(game, v))
                .toList();
    }

static GameActionDefinitionBuilder referendumBurnMasterAction(
            String actionId,
            String actionName,
            BiPredicate<Game, View> callerFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.POLITICAL)
                        .baseStealth(1)
                        .directed(false)
                        .referendumDefinitionId(actionId + ":ref"))
                .assignable(callerFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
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
            play.usable(canPayPool(poolCost));
        }
        return cb.gameAction(play
                .usable((game, subject) -> subject instanceof PlayerView p
                        && !cryptMatching(game, p.id(), cryptFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> cryptMatching(av.game(), av.controllerId(), cryptFilter))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findCardView(game, cid))
                            .ifPresent(vamp -> {
                                vamp.moveTo(Region.UNCONTROLLED);
                                if (initialBlood > 0) {
                                    vamp.set(Attributes.BLOOD, vamp.optionalInteger(Attributes.BLOOD, 0) + initialBlood);
                                }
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
            use.usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()));
        } else {
            use.usable(allOf(isPlayer(), not(hasActiveAction())));
        }
        return cb.gameAction(StandardGameActions.locationPlay(poolCost, null))
                .providedGameAction(use
                        .usable((game, provider, subject) -> unlockedControlledByPlayer(provider, subject)
                                && game.views().filter(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampFilter.test(game, v)).count() >= 2)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && vampFilter.test(av.game(), v)
                                                    && !v.id().equals(srcId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 0)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> findView(av.game(), sid))
                                        .map(src -> src.attachedViews().stream()
                                                .filter(att -> att.optionalCard()
                                                        .map(c -> hasCardType(c, "Equipment")
                                                                || (allowRetainers && hasCardType(c, "Retainer")))
                                                        .orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            View src = av.optionalId(Attributes.TARGET_MINION).flatMap(i -> findView(game, i)).orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2).flatMap(i -> findView(game, i)).orElse(null);
                            if (src == null || dst == null || src.id().equals(dst.id())) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            int bloodMove = Math.min(src.optionalInteger(Attributes.BLOOD, 0),
                                    Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
                            if (bloodMove > 0) {
                                StandardGameActions.payBlood(src, bloodMove);
                                StandardGameActions.gainBloodCapped(dst, bloodMove);
                            }
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(att -> {
                                        att.set(Attributes.ATTACHED_TO, dst.id());
                                        game.reconcile();
                                    });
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
        BiPredicate<Game, View> targetPred = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && (targetClan == null || hasClan(targetClan).test(game, v))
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
            useBuilder.usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()));
        } else {
            useBuilder.usable(isPlayer());
        }
        return cb
                .gameAction(StandardGameActions.locationPlay(
                        poolCost, requiredClan != null ? controlsReadyClan(requiredClan) : null))
                .providedGameAction(useBuilder
                        .usable((game, provider, subject) -> unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && targetPred.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && targetPred.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(v -> {
                                    loc.set(Attributes.LOCKED, true);
                                    v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1);
                                }))));
    }

static List<UUID> uncontrolledClanVampires(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v) && hasClan(clan).test(game, v))
                .map(View::id)
                .toList();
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
                && !provider.isContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

static GameActionDefinitionBuilder.ProviderPredicate unlockedLocationControlledByPlayer() {
        return (game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

static boolean wasPlayedOncePerGame(Game game, String cardId) {
        String encoded = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        return containsToken(encoded, "m:" + cardId);
    }

static GameActionDefinitionBuilder withdrawInvestmentBloodToPool(String id, String name) {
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
}
